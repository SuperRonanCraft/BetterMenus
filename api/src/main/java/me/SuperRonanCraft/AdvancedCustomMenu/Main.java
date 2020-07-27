package me.SuperRonanCraft.AdvancedCustomMenu;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Properties;

import me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.MenuCommandRegister;
import me.SuperRonanCraft.AdvancedCustomMenu.references.sDepends.ACMVersionMatcher;
import me.SuperRonanCraft.AdvancedCustomMenu.references.web.Updater;
import me.SuperRonanCraft.AdvancedCustomMenu.references.web.CustomMetrics;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import me.SuperRonanCraft.AdvancedCustomItemAPI.references.item.Placeholders;
import me.SuperRonanCraft.AdvancedCustomMenu.events.commands.ACMCommands;
import me.SuperRonanCraft.AdvancedCustomMenu.events.Listener;
import me.SuperRonanCraft.AdvancedCustomMenu.references.Messages;
import me.SuperRonanCraft.AdvancedCustomMenu.references.Permissions;
import me.SuperRonanCraft.AdvancedCustomMenu.references.info.FileManager;
import me.SuperRonanCraft.AdvancedCustomMenu.references.info.FileManager.Files;
import me.SuperRonanCraft.AdvancedCustomMenu.references.info.LoadMenus;
import me.SuperRonanCraft.AdvancedCustomMenu.references.info.PlayerInfo;
import me.SuperRonanCraft.AdvancedCustomMenu.references.sDepends.DepEconomy;
import me.SuperRonanCraft.AdvancedCustomMenu.references.sDepends.DepPerms;
import me.SuperRonanCraft.AdvancedCustomMenu.references.sDepends.DepPlaceholderAPI;

public class Main extends JavaPlugin {

    public int suggestPlayersMax, suggestIntegerMax;
    public List<String> suggestStrings;
    private boolean forceUpdateInvs, reloadDelays, debug;
    private final FileManager fm = new FileManager();
    private final Messages text = new Messages();
    private final Permissions perms = new Permissions();
    private final ACMCommands cmd = new ACMCommands();
    private final LoadMenus invs = new LoadMenus();
    private final PlayerInfo playerInfo = new PlayerInfo();
    private final Listener listen = new Listener();
    private CustomMetrics metrics;
    private final ACMVersionMatcher wrapper = new ACMVersionMatcher();
    private static Main instance;

    public void onEnable() {
        metrics = new CustomMetrics(this);
        new Updater(this);
        instance = this;
        load();
        invs.load();
        registerEvents();
    }

    public ACMVersionMatcher getWrapper() {
        return wrapper;
    }

    public void onDisable() {
        closeInvs();
    }

    public boolean onCommand(CommandSender sendi, Command cmd, String label, String[] args) {
        this.cmd.onCommand(sendi, label, args);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sendi, Command cmd, String label, String[] args) {
        return this.cmd.onTab(sendi, label, args);
    }

    public CustomMetrics getMetrics() {
        return metrics;
    }

    public boolean forceUpdateInvs() {
        return forceUpdateInvs;
    }

    public boolean debug() {
        return debug;
    }

    public static Main getInstance() {
        return instance;
    }

    public Permissions getPerms() {
        return perms;
    }

    public Messages getText() {
        return text;
    }

    public Placeholders getPhd() {
        return me.SuperRonanCraft.AdvancedCustomItemAPI.Main.getInstance().getPhd();
    }

    public LoadMenus getInvs() {
        return invs;
    }

    public PlayerInfo getPlayerInfo() {
        return playerInfo;
    }

    public ACMCommands getCommand() {
        return cmd;
    }

    public Listener getListener() {
        return listen;
    }

    public YamlConfiguration getMsgs() {
        return fm.getFile(Files.LANGUAGE);
    }

    public FileConfiguration getConfig() {
        return fm.getFile(Files.CONFIG);
    }

    public YamlConfiguration getUpdates() {return fm.getFile(Files.UPDATES);}

    public YamlConfiguration getFileCreation() {
        return fm.getFile(Files.CREATION);
    }

    private void load() {
        loadFiles();
        registerSettings();
        registerUpdater();
        registerDependencies();
    }

    public void reload(CommandSender sendi) {
        closeInvs();
        load();
        listen.load();
        invs.reloadYamls();
        if (reloadDelays)
            reloadDelays();
        text.getReload(sendi);
    }

    private void loadFiles() {
        fm.setup(this);
    }

    private void registerEvents() {
        PluginManager pm = Bukkit.getPluginManager();
        pm.registerEvents(listen, this);
    }

    private void registerUpdater() {
        listen.registerUpdater(!getConfig().getBoolean("Settings.Disable-Updater"));
    }

    private void registerSettings() {
        forceUpdateInvs = getConfig().getBoolean("Settings.ForceUpdateInventories");
        reloadDelays = getConfig().getBoolean("Settings.ReloadDelays");
        debug = getConfig().getBoolean("Settings.Debug");
        suggestPlayersMax = getConfig().getInt("Suggestions.Player");
        suggestIntegerMax = getConfig().getInt("Suggestions.Integer");
        suggestStrings = getConfig().getStringList("Suggestions.String");
    }

    private void registerDependencies() {
        if (DepEconomy.getInstance() == null)
            new DepEconomy();
        DepEconomy.getInstance().register();
        if (DepPerms.getInstance() == null)
            new DepPerms();
        DepPerms.getInstance().register();
        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI"))
            if (DepPlaceholderAPI.getInstance() == null)
                new DepPlaceholderAPI().register();
    }

    private void closeInvs() {
        for (Player p : Bukkit.getOnlinePlayers())
            if (getPlayerInfo().playerExists(p)) {
                getText().getReloadMenu(p);
                getPlayerInfo().clear(p);
                p.closeInventory();
            }
    }

    private void reloadDelays() {
        Properties prop = new Properties();
        try {
            prop.load(new FileInputStream("plugins" + File.separator + "AdvancedCustomMenu" + File.separator +
                    "delays.properties"));
        } catch (FileNotFoundException e) {
            // No delays yet
        } catch (Exception e1) {
            e1.printStackTrace();
        }
        prop.clear();
        try {
            prop.store(new FileOutputStream("plugins" + File.separator + "AdvancedCustomMenu" + File.separator +
                    "delays.properties"), null);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        for (String inv : getInvs().getAllMenus(null))
            getInvs().getMenu(inv).getDelays().clear();
    }

    /**
     * @return Bukkit's reflection of CommandMap
     **/
    public CommandMap getMap() {
        try {
            final Field f = Bukkit.getServer().getClass().getDeclaredField("commandMap");
            f.setAccessible(true);
            return (CommandMap) f.get(Bukkit.getServer());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}