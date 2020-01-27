package me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus;

import me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.createitem.ACMPluginMenuCreate;

public enum ACMPLUGIN_MENU_TYPE {
    CREATE(new ACMPluginMenuCreate());

    private ACMPluginMenu menu;

    ACMPLUGIN_MENU_TYPE(ACMPluginMenu pluginMenu) {
        this.menu = pluginMenu;
    }

    public ACMPluginMenu getMenu() {
        return menu;
    }
}
