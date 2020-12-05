package me.SuperRonanCraft.AdvancedCustomMenu.menus.inv;

import me.SuperRonanCraft.AdvancedCustomItemAPI.player.enums.ArgumentType;
import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.Handler;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.list.activities.Delays;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.animation.AnimatingTitle;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.yaml.snakeyaml.Yaml;

import java.util.ArrayList;
import java.util.List;

public class MenuHandler {

    private int timer, titleDelay, rows;
    private String name;
    private Delays delay;
    private InventoryType invType;
    private final List<String> title = new ArrayList<>();
    private Inventories inv;
    private MenuItem menuItem;
    // commands
    private MenuCmd command;
    private final List<ArgumentType> argType = new ArrayList<>();
    // Worlds
    private boolean worldsWhitelist = true;
    private final List<World> worldsList = new ArrayList<>();
    public boolean enabled = true;

    public void load(String name, YamlConfiguration file, Inventories inv) {
        this.inv = inv;
        this.name = name;
        if (loadServer(file)) { //Disables the menu
            loadBasic(file);
            loadTitle(file);
            loadCommands(file);
            loadInvType(file);
            loadWorlds(file);
        } else if (Main.getInstance().debug())
            Main.getInstance().getLogger().info("Menu " + name + " was disabled! Server is different");
    }

    public MenuItem getMenuItem() {
        return menuItem;
    }

    public Handler getItemHandler(String id) {
        return inv.getItemHandler(id);
    }

    public Inventories getInv() {
        return inv;
    }

    public String getName() {
        return name;
    }

    public Boolean allowOpen(CommandSender p) {
        return getPermission(p) && getWorld(p);
    }

    private Boolean getWorld(CommandSender p) {
        if (p instanceof Player) {
            if (worldsList.isEmpty())
                return true;
            else if (worldsWhitelist)
                return worldsList.contains(((Player) p).getWorld());
            else
                return !worldsList.contains(((Player) p).getWorld());
        }
        return true;
    }

    private Boolean getPermission(CommandSender p) {
        return Main.getInstance().getPerms().getOpenMenu(p, getName()) || Main.getInstance().getPerms().getOpenAll(p);
    }

    public MenuCmd getCommand() {
        return command;
    }

    public Delays getDelays() {
        if (delay == null)
            delay = new Delays(this.name);
        return delay;
    }

    public InventoryType getType() {
        return invType;
    }

    public List<ArgumentType> getArgTypes() {
        return argType;
    }

    public int getRows() {
        return rows;
    }

    public List<String> getTitle() {
        return title;
    }

    protected void menuOpen(Player p) {
        autoClose(p);
        if (title.size() > 1)
            new AnimatingTitle(p, titleDelay, title);
    }

    private void autoClose(Player p) {
        if (timer != 0) {
            int run = Bukkit.getScheduler().scheduleSyncDelayedTask(Main.getInstance(), run(p), timer);
            Main.getInstance().getPlayerInfo().addOtherTimer(p, run);
        }
    }

    private Runnable run(Player p) {
        return () ->
            p.closeInventory();
    }

    //LOADING
    private boolean loadServer(YamlConfiguration file) {
        if (file.contains("Server")) {
            List<String> server = new ArrayList<>();
            if (file.isList("Server"))
                server = file.getStringList("Server");
            else if (file.isString("Server"))
                server.add(file.getString("Server"));
            enabled = false;
            String clientServer = Main.getInstance().getConfig().getString("Settings.Server");
            for (String ser : server) {
                if (ser.equals(clientServer)) {
                    enabled = true;
                    break;
                }
            }
        }
        return enabled;
    }

    private void loadBasic(ConfigurationSection file) {
        if (getEnumVal(ACM_SECTION.BASIC_MENUITEM, file) != null) {
            menuItem = new MenuItem().load(file, inv.getName());
            if (Main.getInstance().debug())
                Main.getInstance().getLogger().info("Menu-Item for " + inv.getName() + " was detected!");
        }
        timer = (Integer) getEnumVal(ACM_SECTION.BASIC_AUTOCLOSE, file);
        titleDelay = (Integer) getEnumVal(ACM_SECTION.BASIC_FRAMEDELAY, file);
        rows = (Integer) getEnumVal(ACM_SECTION.BASIC_ROWS, file);
    }

    private void loadTitle(ConfigurationSection file) {
        List<String> _title = getSection(file, ACM_SECTION.BASIC_TITLE.getPath());
        if (!_title.isEmpty())
            this.title.addAll(_title);
        else
            throw new NullPointerException("There is no Title or Menu-Name for the Menu " + getName());
    }

    private List<String> getSection(ConfigurationSection sec, String[] parts) {
        List<String> list = new ArrayList<>();
        for (String part : parts) {
            //System.out.println(sec.get(part));
            if (sec.get(part) != null)
                if (sec.isString(part)) {
                    list.add(sec.getString(part));
                    break;
                } else if (sec.isList(part)) {
                    for (Object subPart : sec.getList(part))
                        list.add(subPart.toString());
                    break;
                } else if (sec.isConfigurationSection(part)) {
                    for (String subsection : sec.getConfigurationSection(part).getKeys(false))
                        list.add(sec.getString(part + "." + subsection));
                    break;
                }
        }
        return list;
    }

    private void loadCommands(YamlConfiguration file) {
        if (file.isString("Commands")) {
            String[] cmds = file.getString("Commands").split(";");
            if (cmds.length != 0) {
                command = new MenuCmd(this, cmds, file);
            } else
                throw new NullPointerException();
        } else if (file.isString("Commands.Name")) {
            String[] cmds = file.getString("Commands.Name").split(";");
            try {
                String type = file.getString("Commands.Arguments").toUpperCase();
                for (String t : type.trim().split(" "))
                    argType.add(ArgumentType.valueOf(t.trim().toUpperCase()));
            } catch (NullPointerException e2) {
                argType.clear();
            } catch (IllegalArgumentException e2) {
                Bukkit.getConsoleSender().sendMessage(Main.getInstance().getText().colorPre(null, "%prefix% &cLooks "
                        + "like &f" + file.getString("Commands.Arguments") + "&c has an invalid Argument menus for " +
                        "the menu &f" + name));
                argType.clear();
            }
            command = new MenuCmd(this, cmds, file);
        }
    }

    private void loadInvType(YamlConfiguration file) {
        if (file.isString("Type"))
            try {
                invType = InventoryType.valueOf(file.getString("Type").toUpperCase());
            } catch (IllegalArgumentException e) {
                Bukkit.getConsoleSender().sendMessage(Main.getInstance().getText().colorPre(null, "%prefix% &cLooks "
                        + "like &f" + file.getString("Type") + "&c is not a valid inventory menus for the menu &f" +
                        name));
                invType = InventoryType.valueOf("CHEST");
            }
        else
            invType = InventoryType.valueOf("CHEST");
    }

    private void loadWorlds(YamlConfiguration file) {
        if (file.isConfigurationSection("Worlds")) {
            Object value = getEnumVal(ACM_SECTION.WORLDS_WHITELIST, file);
            if (value != null) {
                List<String> wl = (List<String>) value;
                wl.forEach(s -> {
                    try {
                        worldsList.add(Bukkit.getWorld(s));
                    } catch (NullPointerException e) {
                        //Nothing, world is invalid
                    }
                });
            }
            value = getEnumVal(ACM_SECTION.WORLDS_ISBLACKLIST, file);
            if (value != null)
                worldsWhitelist = !((Boolean) value);
        }
    }

    private Object getEnumVal(ACM_SECTION sec, ConfigurationSection config) {
        Object _value = null;
        for (int _path_i = 0; _path_i < sec.getPath().length; _path_i++)
            for (int _type_i = 0; _type_i < sec.getType().length; _type_i++)
                if (getEnumSecType(sec, _type_i, _path_i, config)) {
                    switch (sec.getType()[_type_i]) {
                        case STRING:
                            _value = config.getString(sec.getPath()[_path_i]); break;
                        case BOOLEAN:
                            _value = config.getBoolean(sec.getPath()[_path_i]); break;
                        case INTEGER:
                            _value = config.getInt(sec.getPath()[_path_i]); break;
                        case STRINGLIST:
                            _value = config.getList(sec.getPath()[_path_i]); break;
                        case CONFIGSECTION:
                            _value = config.isConfigurationSection(sec.getPath()[_path_i]); break;
                    }
                }
        if (_value == null)
            _value = sec.getDefault();
        return _value;
    }

    private boolean getEnumSecType(ACM_SECTION sec, int path_index, int type_index, ConfigurationSection config) {
        switch (sec.getType()[type_index]) {
            case STRING:
                return config.isString(sec.getPath()[path_index]);
            case BOOLEAN:
                return config.isBoolean(sec.getPath()[path_index]);
            case INTEGER:
                return config.isInt(sec.getPath()[path_index]);
            case STRINGLIST:
                return config.isList(sec.getPath()[path_index]);
            case CONFIGSECTION:
                return config.isConfigurationSection(sec.getPath()[path_index]);
        }
        return false;
    }

    public void unload() { //Unload this menus commands
        if (command != null)
            command.commandRegister().unregister();
    }
}