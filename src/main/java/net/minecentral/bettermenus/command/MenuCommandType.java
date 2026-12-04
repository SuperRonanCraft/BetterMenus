package net.minecentral.bettermenus.command;

import java.util.Locale;

/** Shared permission and language metadata for dispatch, help and completion. */
public enum MenuCommandType {
    HELP("bettermenus.use", "Help"),
    LIST("bettermenus.list", "List"),
    OPEN("bettermenus.open", "Open"),
    EDITOR("bettermenus.editor", "Editor"),
    EDITORSYNC("bettermenus.editor", "EditorSync"),
    RELOAD("bettermenus.reload", "Reload");

    private final String permission;
    private final String languageKey;
    MenuCommandType(String permission, String languageKey) {
        this.permission = permission; this.languageKey = languageKey;
    }
    public String command() { return name().toLowerCase(Locale.ROOT); }
    public String permission() { return permission; }
    public String languageKey() { return languageKey; }
    public static MenuCommandType find(String command) {
        for (var type : values()) if (type.command().equalsIgnoreCase(command)) return type;
        return HELP;
    }
}
