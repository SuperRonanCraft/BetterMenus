package net.minecentral.bettermenus;

import net.minecentral.bettermenus.action.BuiltinActions;
import net.minecentral.bettermenus.config.*;
import net.minecentral.bettermenus.menu.MenuRegistry;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ConfigurationTest {
    @TempDir Path directory;
    private final MenuParser parser = new MenuParser(BuiltinActions.create()::validate);
    private final ConfigurationLoader loader = new ConfigurationLoader(parser, menu -> {});
    private static final String VALID = """
            schema-version: 1
            id: test
            title: Test
            size: 9
            items:
              button:
                slots: [0, 8]
                material: STONE
                actions:
                  left:
                    - type: message
                      value: hello
            """;
    private Map<?, ?> yaml(String text) throws Exception {
        Path file = directory.resolve("test.yml"); Files.writeString(file, text); return YamlReader.read(file);
    }
    @Test void parsesSlotsAndDefaults() throws Exception {
        var menu = parser.parse(yaml(VALID), "test.yml");
        assertEquals(List.of(0, 8), menu.items().get("button").slots());
        assertEquals(1, menu.items().get("button").amount());
        assertEquals("", menu.permission());
        assertThrows(UnsupportedOperationException.class, () -> menu.items().clear());
    }
    @Test void rejectsInvalidVersionsSizesTypesSlotsAndActionsWithContext() throws Exception {
        for (String text : List.of(VALID.replace("schema-version: 1", "schema-version: 2"),
                VALID.replace("size: 9", "size: 10"), VALID.replace("size: 9", "size: '9'"),
                VALID.replace("[0, 8]", "[-1]"), VALID.replace("[0, 8]", "[9]"),
                VALID.replace("[0, 8]", "[0, 0]"), VALID.replace("[0, 8]", "[]"),
                VALID.replace("type: message", "type: unknown"), VALID.replace("slots:", "slotz:"))) {
            var input = yaml(text);
            var error = assertThrows(IllegalArgumentException.class, () -> parser.parse(input, "test.yml"));
            assertTrue(error.getMessage().contains("test.yml [menu=test]"));
        }
        var input = yaml(VALID.replace("[0, 8]", "[9]"));
        assertTrue(assertThrows(IllegalArgumentException.class, () -> parser.parse(input, "test.yml")).getMessage().contains("items.button.slots"));
    }
    @Test void rejectsOverlappingItems() throws Exception {
        var input = yaml(VALID + "  other:\n    slots: [8]\n    material: STONE\n");
        assertThrows(IllegalArgumentException.class, () -> parser.parse(input, "test.yml"));
    }
    @Test void rejectsDuplicateYamlKeysAndObjectTags() {
        assertThrows(IllegalArgumentException.class, () -> yaml("id: first\nid: second\n"));
        assertThrows(IllegalArgumentException.class, () -> yaml("!!java.net.URL [https://example.com]"));
    }
    private void defaults() throws Exception {
        Files.createDirectories(directory.resolve("lang")); Files.createDirectories(directory.resolve("menus"));
        for (String file : List.of("config.yml", "lang/en.yml", "menus/example.yml"))
            Files.copy(Path.of("src/main/resources").resolve(file), directory.resolve(file));
    }
    @Test void loadsShippedExampleAndLanguage() throws Exception {
        defaults(); var snapshot = loader.load(directory);
        assertEquals(1, snapshot.menus().size());
        assertEquals(3, snapshot.menus().get("example").items().size());
        assertTrue(snapshot.messages().containsKey("Help.Prefix"));
    }
    @Test void loadsBrowserEditorExportsWithSlotsActionsAndNavigation() throws Exception {
        defaults();
        for (String file : List.of("example.yml", "travel.yml"))
            Files.copy(Path.of("src/test/resources/editor").resolve(file), directory.resolve("menus").resolve(file), StandardCopyOption.REPLACE_EXISTING);
        var menus = loader.load(directory).menus();
        assertEquals(2, menus.size());
        var example = menus.get("example");
        assertEquals(List.of(2, 1), example.items().get("item_1").slots());
        assertEquals("Hello from the editor", example.items().get("item_1").actions().get("left").getFirst().value());
        assertEquals("travel", example.items().get("reopen").actions().get("left").getFirst().value());
        assertEquals(List.of(8), menus.get("travel").items().get("item_1").slots());
    }
    @Test void rejectsDuplicateIdsBrokenNavigationAndMalformedLanguage() throws Exception {
        defaults();
        Files.copy(directory.resolve("menus/example.yml"), directory.resolve("menus/duplicate.yml"));
        assertThrows(IllegalArgumentException.class, () -> loader.load(directory));
        Files.delete(directory.resolve("menus/duplicate.yml"));
        Files.writeString(directory.resolve("menus/example.yml"), VALID.replace("type: message", "type: open-menu").replace("value: hello", "value: missing"));
        assertThrows(IllegalArgumentException.class, () -> loader.load(directory));
        Files.delete(directory.resolve("menus/example.yml"));
        Files.writeString(directory.resolve("lang/en.yml"), "schema-version: 1\n");
        assertThrows(IllegalArgumentException.class, () -> loader.load(directory));
    }
    @Test void rejectsLanguageTraversal() throws Exception {
        defaults(); Files.writeString(directory.resolve("config.yml"), "schema-version: 1\nlanguage: ../secret.yml\n");
        assertThrows(IllegalArgumentException.class, () -> loader.load(directory));
    }
    @Test void candidateFailureLeavesRegistryIntact() throws Exception {
        defaults(); MenuRegistry registry = new MenuRegistry(); registry.replace(loader.load(directory).menus());
        var before = registry.all();
        Files.writeString(directory.resolve("menus/broken.yml"), "schema-version: [");
        assertThrows(IllegalArgumentException.class, () -> registry.replace(loader.load(directory).menus()));
        assertSame(before, registry.all());
    }

    @Test void oldLanguageFilesUseNewHelpDefaultsWithoutRewriting() throws Exception {
        defaults();
        Path file = directory.resolve("lang/en.yml");
        String old = Files.readString(file).split("# Command help")[0] + "help: 'Old help'\n";
        Files.writeString(file, old);
        var snapshot = loader.load(directory);
        assertTrue(snapshot.messages().get("Help.Open").contains("%command%"));
        assertEquals(old, Files.readString(file));
    }
    @Test void customHelpOverridesDefaultsAndMalformedValuesAreRejected() throws Exception {
        defaults();
        Path file = directory.resolve("lang/en.yml");
        String base = Files.readString(file).split("# Command help")[0];
        Files.writeString(file, base + "Help:\n  Prefix: '&aCustom help'\n");
        assertEquals("&aCustom help", loader.load(directory).messages().get("Help.Prefix"));
        Files.writeString(file, base + "Help:\n  Prefix: [wrong]\n");
        var error = assertThrows(IllegalArgumentException.class, () -> loader.load(directory));
        assertTrue(error.getMessage().contains("lang/en.yml.Help.Prefix"));
    }
}
