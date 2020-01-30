package me.SuperRonanCraft.AdvancedCustomMenu.menus.inv;

import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public enum ACM_SECTION {
    BASIC_MENUITEM(     new String[]{"Menu-Item"},
            new ACM_SECTION_TYPE[]{ACM_SECTION_TYPE.CONFIGSECTION}, null),
    BASIC_AUTOCLOSE(    new String[]{"Auto-Close"},
            new ACM_SECTION_TYPE[]{ACM_SECTION_TYPE.STRING}, 0),
    BASIC_FRAMEDELAY(   new String[]{"Frame-Delay"},
            new ACM_SECTION_TYPE[]{ACM_SECTION_TYPE.INTEGER}, 30),
    BASIC_ROWS(         new String[]{"Rows"},
            new ACM_SECTION_TYPE[]{ACM_SECTION_TYPE.INTEGER}, 3),
    BASIC_TITLE(        new String[]{"Title", "Menu-Name"},
            new ACM_SECTION_TYPE[]{ACM_SECTION_TYPE.STRINGLIST, ACM_SECTION_TYPE.STRING}, "Custom Menu"),
    BASIC_TYPE(         new String[]{"Type"},
            new ACM_SECTION_TYPE[]{ACM_SECTION_TYPE.STRING}, "CHEST"),
    CMD_NAME(           new String[]{"Commands.Name"},
            new ACM_SECTION_TYPE[]{ACM_SECTION_TYPE.STRING}, null),
    CMD_ARGUMENTS(      new String[]{"Commands.Arguments"},
            new ACM_SECTION_TYPE[]{ACM_SECTION_TYPE.STRING}, null),
    CMD_DESCRIPTION(    new String[]{"Commands.Description"},
            new ACM_SECTION_TYPE[]{ACM_SECTION_TYPE.STRING}, null),
    CMD_LENIANT(        new String[]{"Commands.Leniant-Args"},
            new ACM_SECTION_TYPE[]{ACM_SECTION_TYPE.BOOLEAN}, false), //Should arguments all be filled in?
    CMD_USAGE_HELP(     new String[]{"Commands.Usage-Help"},
            new ACM_SECTION_TYPE[]{ACM_SECTION_TYPE.STRING}, null),
    CMD_USAGE_COMMAND(  new String[]{"Commands.Usage-Command"},
            new ACM_SECTION_TYPE[]{ACM_SECTION_TYPE.STRING}, null),
    WORLDS_WHITELIST(     new String[]{"Worlds.Whitelist"},
            new ACM_SECTION_TYPE[]{ACM_SECTION_TYPE.STRINGLIST}, null),
    WORLDS_ISBLACKLIST(     new String[]{"Worlds.IsBlacklist"},
            new ACM_SECTION_TYPE[]{ACM_SECTION_TYPE.BOOLEAN}, false);

    private String[] path;
    private ACM_SECTION_TYPE[] type;
    private Object default_value;

    ACM_SECTION(String[] path, ACM_SECTION_TYPE[] type, Object def_val) {
        this.path = path;
        this.type = type;
        this.default_value = def_val;
    }

    String[] getPath() {
        return path;
    }

    ACM_SECTION_TYPE[] getType() {
        return type;
    }

    Object getDefault() {
        return default_value;
    }
}

enum ACM_SECTION_TYPE {
    INTEGER, BOOLEAN, STRING, STRINGLIST, CONFIGSECTION
}