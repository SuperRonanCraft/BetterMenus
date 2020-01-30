package me.SuperRonanCraft.AdvancedCustomMenu.references.info;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.Inventories;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.ACMPLUGIN_MENU_TYPE;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.ACMPluginMenu;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.createitem.ACMPluginMenuCreate;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.MenuHandler;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.*;

public class LoadMenus {

    private HashMap<String, MenuHandler> menus = new HashMap<>();
    private HashMap<ACMPLUGIN_MENU_TYPE, ACMPluginMenu> pluginMenus = new HashMap<>();

    public void reloadYamls() {
        unregisterCommands();
        menus.clear();
        load();
    }

    @SuppressWarnings("ConstantConditions")
    public void load() {
        List<File> files = getFiles(Main.getInstance().getDataFolder() + File.separator + "menus");
        if (files == null || files.isEmpty())
            createDefaults();
        else
            for (File f : files)
                addMenus(f);
        registerCommands();
        for (ACMPLUGIN_MENU_TYPE _pmenu : ACMPLUGIN_MENU_TYPE.values()) {
            pluginMenus.put(_pmenu, _pmenu.getMenu());
            pluginMenus.get(_pmenu).load();
        }
    }

    public ACMPluginMenu getPluginMenu(ACMPLUGIN_MENU_TYPE menu) {
        return pluginMenus.get(menu);
    }

    private List<File> getFiles(String dirName) {
        File[] fList = new File(dirName).listFiles();
        if (fList == null)
            return new ArrayList<>();
        List<File> resultList = new ArrayList<>();
        for (File file : fList)
            if (file.isFile())
                resultList.add(file);
            else if (file.isDirectory())
                resultList.addAll(getFiles(file.getAbsolutePath()));
        if (Main.getInstance().debug()) {
            Main.getInstance().getText().sms(Bukkit.getConsoleSender(), "------------ AdvancedCustomMenu Debugging "
                    + "------------");
            for (File f : resultList)
                Main.getInstance().getText().sms(Bukkit.getConsoleSender(), "Menu file \"&o" + f.getName() + "&r\" " +
                        "has been recognized!");
        }
        return resultList;
    }

    public MenuHandler getMenu(String str) {
        return menus.get(str);
    }

    public Set<String> getAllMenus(CommandSender sendi) {
        Set<String> list = new HashSet<>();
        if (!(sendi instanceof Player))
            return menus.keySet();
        for (String menu : menus.keySet())
            if (menus.get(menu).allowOpen(sendi))
                list.add(menu);
        return list;
    }

    private void registerCommands() {
        for (String menus : getAllMenus(null))
            if (getMenu(menus).getCommand() != null)
                if (Main.getInstance().getMap().getCommand(getMenu(menus).getCommand().getName()) == null)
                    Main.getInstance().getMap().register(getMenu(menus).getCommand().getName(), getMenu(menus)
                            .getCommand());
    }

    private void unregisterCommands() {
        for (String menus : menus.keySet())
            if (getMenu(menus).getCommand() != null)
                getMenu(menus).getCommand().unregister();
    }

    private void createDefaults() {
        String[] list = {"Example", "Tech"};
        for (String str : list)
            Main.getInstance().saveResource("menus" + File.separator + str + ".yml", false);
        load();
    }

    @SuppressWarnings("TryWithIdenticalCatches")
    private void addMenus(File f) {
        try {
            YamlConfiguration yml = new YamlConfiguration();
            yml.load(f);
            try {
                Inventories inv = new Inventories(f.getName().replace(".yml", ""), yml);
                menus.put(inv.getName(), inv);
            } catch (NullPointerException e) {
                e.printStackTrace();
                Bukkit.getConsoleSender().sendMessage(Main.getInstance().getText().colorPre(null, "%prefix% " +
                        "&cSeems as if the file " + f.getName() + " is invalid!"));
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (InvalidConfigurationException e) {
            e.printStackTrace();
        }
    }
}
