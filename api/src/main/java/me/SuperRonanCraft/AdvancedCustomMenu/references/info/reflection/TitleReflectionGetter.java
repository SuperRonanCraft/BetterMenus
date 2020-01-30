package me.SuperRonanCraft.AdvancedCustomMenu.references.info.reflection;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import org.bukkit.Bukkit;

public class TitleReflectionGetter {

    private boolean validVersion() {
        String version = getVersion();
        if (version == null) {
            Main.getInstance().getLogger().info("Your server is running an invalid NMS version!");
            return false;
        }

        if (version.equals("v1_8_R1")) {
            //server is running 1.8-1.8.1 so we need to use the 1.8 R1 NMS class
            //actionbar = new Actionbar_1_8_R1();

        } else if (version.equals("v1_8_R2")) {
            //server is running 1.8.3 so we need to use the 1.8 R2 NMS class
            //actionbar = new Actionbar_1_8_R2();
        }
        return false;
    }

    private String getVersion() {
        try {
            return Bukkit.getServer().getClass().getPackage().getName().split("\\.")[3];
        } catch (ArrayIndexOutOfBoundsException e) {
            e.printStackTrace();
            return null;
        }
    }
}
