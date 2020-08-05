package me.SuperRonanCraft.AdvancedCustomMenu.menus.inv;

import java.lang.reflect.Method;

public class MenuCommandRegisterNEW {

    void get() {
        try {
            Method m = Class.forName("CraftServer").getDeclaredMethod("syncCommands");
            m.invoke(null);
        }
        catch (Throwable e) {
            System.err.println(e);
        }
    }

}
