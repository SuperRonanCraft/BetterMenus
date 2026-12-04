package net.minecentral.bettermenus;

import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import net.minecentral.bettermenus.editor.*;
import net.minecentral.bettermenus.action.BuiltinActions;
import net.minecentral.bettermenus.config.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class MenuEditorStoreTest {
    @TempDir Path root;
    ConfigurationLoader loader = new ConfigurationLoader(new MenuParser(BuiltinActions.create()::validate), menu -> {});
    AtomicReference<ConfigurationLoader.Snapshot> active = new AtomicReference<>();
    MenuWorkspaceStore store;
    @BeforeEach void setup() throws Exception {
        Files.createDirectories(root.resolve("lang")); Files.createDirectory(root.resolve("menus"));
        for (String file : List.of("config.yml", "lang/en.yml", "menus/example.yml")) Files.copy(Path.of("src/main/resources").resolve(file), root.resolve(file));
        active.set(loader.load(root)); store = new MenuWorkspaceStore(root, loader, active::set);
    }
    Map<String, String> edited() throws Exception {
        return Map.of("travel.yml", Files.readString(Path.of("src/test/resources/editor/travel.yml")), "example.yml", Files.readString(Path.of("src/test/resources/editor/example.yml")));
    }
    @Test void appliesLinkedMenusPreservesYamlAndNonMenuFilesAndBacksUp() throws Exception {
        String before = store.snapshot(); Files.writeString(root.resolve("menus/notes.txt"), "keep");
        store.apply(MenuWorkspace.encode(edited()), before, before);
        assertEquals(2, active.get().menus().size());
        assertEquals(edited(), MenuWorkspace.read(root.resolve("menus")));
        assertEquals("keep", Files.readString(root.resolve("menus/notes.txt")));
        try (var backups = Files.list(root.resolve("editor-backups"))) { assertEquals(MenuWorkspace.parse(before), MenuWorkspace.read(backups.findFirst().orElseThrow())); }
        assertFalse(Files.exists(root.resolve("editor-pending.txt")));
    }
    @Test void rejectsChangedBaselineAndInvalidNavigationWithoutChangingActiveMenus() throws Exception {
        String before = store.snapshot(); var snapshot = active.get();
        assertThrows(Exception.class, () -> store.apply(MenuWorkspace.encode(Map.of("example.yml", edited().get("example.yml"))), before, before));
        assertSame(snapshot, active.get()); assertEquals(before, store.snapshot());
        Files.writeString(root.resolve("menus/example.yml"), Files.readString(root.resolve("menus/example.yml")) + "\n# changed\n");
        assertThrows(Exception.class, () -> store.apply(MenuWorkspace.encode(edited()), before, store.snapshot()));
        assertThrows(Exception.class, () -> store.apply(MenuWorkspace.encode(edited()), "", before));
        assertSame(snapshot, active.get());
    }
    @Test void rollbackAndStartupRecoveryRestoreOriginalFiles() throws Exception {
        String before = store.snapshot();
        var failing = new MenuWorkspaceStore(root, loader, candidate -> { if (candidate.menus().size() == 2) throw new IllegalStateException("publish failed"); });
        assertThrows(Exception.class, () -> failing.apply(MenuWorkspace.encode(edited()), before, before));
        assertEquals(before, store.snapshot());
        String id = UUID.randomUUID().toString(); Files.writeString(root.resolve("editor-pending.txt"), id);
        Files.move(root.resolve("menus"), root.resolve("editor-backups").resolve(id));
        Files.createDirectory(root.resolve("menus")); Files.writeString(root.resolve("menus/bad.yml"), "incomplete");
        MenuWorkspaceStore.recover(root); assertEquals(before, store.snapshot());
    }
    @Test void completeWorkspaceMayDeleteMenusAndRejectsPathsDuplicatesAndSymlinks() throws Exception {
        String before = store.snapshot(); store.apply("[]", before, before); assertTrue(active.get().menus().isEmpty());
        for (String name : List.of("../config.yml", "/etc/file.yml", "folder/file.yml", "bad.txt"))
            assertThrows(IllegalArgumentException.class, () -> MenuWorkspace.encode(Map.of(name, "test")));
        assertThrows(IllegalArgumentException.class, () -> MenuWorkspace.encode(Map.of("Menu.yml", "a", "menu.yml", "b")));
        Files.createSymbolicLink(root.resolve("menus/link.yml"), root.resolve("config.yml"));
        assertThrows(Exception.class, () -> store.snapshot());
    }
}
