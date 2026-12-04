package net.minecentral.bettermenus.config;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.function.Consumer;
import net.minecentral.bettermenus.model.MenuDefinition;

public final class ConfigurationLoader {
    public record Snapshot(Map<String, MenuDefinition> menus, Map<String, String> messages) {
        public Snapshot { menus = Map.copyOf(menus); messages = Map.copyOf(messages); }
    }
    private final MenuParser parser;
    private final Consumer<MenuDefinition> validatePlatform;
    public ConfigurationLoader(MenuParser parser, Consumer<MenuDefinition> validatePlatform) {
        this.parser = parser; this.validatePlatform = validatePlatform;
    }
    public Snapshot load(Path directory) throws IOException {
        var config = YamlReader.read(directory.resolve("config.yml"));
        MenuParser.keys(config, "config.yml", "schema-version", "language");
        version(config, "config.yml");
        String language = MenuParser.string(config.get("language"), "config.yml.language");
        if (!language.matches("[a-zA-Z0-9_-]+\\.yml")) throw new IllegalArgumentException("config.yml.language: expected filename such as en.yml");
        var lang = YamlReader.read(directory.resolve("lang").resolve(language));
        version(lang, "lang/" + language);
        Map<String, String> messages = new HashMap<>();
        for (String key : List.of("no-permission", "unknown-menu", "player-only", "player-not-found", "reloaded", "reload-failed", "opened", "open-failed", "action-failed", "list"))
            messages.put(key, MenuParser.string(lang.get(key), "lang/" + language + "." + key));
        // New command entries fall back in memory; never rewrite an existing language file.
        try (var stream = Objects.requireNonNull(ConfigurationLoader.class.getResourceAsStream("/lang/en.yml"));
             var reader = new java.io.InputStreamReader(stream, java.nio.charset.StandardCharsets.UTF_8)) {
            var defaults = YamlReader.read(reader, "bundled lang/en.yml");
            for (String key : List.of("editor-invalid-token", "editor-busy", "editor-uploading", "editor-syncing", "editor-link", "editor-applied", "editor-failed"))
                messages.put(key, MenuParser.string(MenuParser.value(lang, key, defaults.get(key)), "lang/" + language + "." + key));
            loadCommandSection(lang, defaults, messages, "Help", language,
                    "Prefix", "Main", "Help", "List", "Open", "OpenOthers", "Reload", "Editor", "EditorSync");
            loadCommandSection(lang, defaults, messages, "Usage", language,
                    "Help", "List", "Open", "OpenOthers", "Reload", "Editor", "EditorSync");
        }
        Map<String, MenuDefinition> menus = new LinkedHashMap<>();
        Map<String, Path> sources = new HashMap<>();
        try (var files = Files.list(directory.resolve("menus"))) {
            for (Path file : files.filter(Files::isRegularFile).filter(p -> p.toString().endsWith(".yml") || p.toString().endsWith(".yaml")).sorted().toList()) {
                MenuDefinition menu = parser.parse(YamlReader.read(file), file.toString());
                try { validatePlatform.accept(menu); }
                catch (IllegalArgumentException e) { throw new IllegalArgumentException(file + " [menu=" + menu.id() + "] " + e.getMessage(), e); }
                sources.put(menu.id(), file);
                if (menus.putIfAbsent(menu.id(), menu) != null) throw new IllegalArgumentException(file + " id: duplicate menu " + menu.id());
            }
        }
        for (MenuDefinition menu : menus.values()) for (var item : menu.items().values())
            for (var click : item.actions().entrySet()) for (var action : click.getValue())
                if (action.type().equals("open-menu") && !menus.containsKey(action.value()))
                    throw new IllegalArgumentException(sources.get(menu.id()) + " [menu=" + menu.id() + "] items." + item.id() + ".actions." + click.getKey() + ": unknown target " + action.value());
        return new Snapshot(menus, messages);
    }
    private static void loadCommandSection(Map<?, ?> language, Map<?, ?> defaults,
            Map<String, String> messages, String section, String filename, String... keys) {
        var fallback = MenuParser.object(defaults.get(section), "bundled " + section);
        var configured = MenuParser.object(MenuParser.value(language, section, Map.of()), "lang/" + filename + "." + section);
        MenuParser.keys(configured, "lang/" + filename + "." + section, keys);
        for (String key : keys) {
            String path = section + "." + key;
            messages.put(path, MenuParser.string(MenuParser.value(configured, key, fallback.get(key)), "lang/" + filename + "." + path));
        }
    }
    private static void version(Map<?, ?> map, String file) {
        if (MenuParser.integer(map.get("schema-version"), file + ".schema-version") != 1)
            throw new IllegalArgumentException(file + ".schema-version: expected 1");
    }
}
