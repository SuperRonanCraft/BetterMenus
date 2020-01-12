package me.SuperRonanCraft.AdvancedCustomMenu.menus.inv;

import me.SuperRonanCraft.AdvancedCustomItemAPI.player.enums.ArgumentType;
import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.Inventories;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MenuHandler {

    private int timer, titleDelay, rows;
    private String name;
    private Delays delay;
    private InventoryType invType;
    private List<String> title = new ArrayList<>();
    private Inventories inv;
    private MenuItem menuItem;
    // commands
    private Commands command;
    private List<ArgumentType> argType = new ArrayList<>();
    // Worlds
    private boolean worldsWhitelist = true;
    private List<World> worldsList = new ArrayList<>();

    public void load(String name, YamlConfiguration file, Inventories inv) {
        this.inv = inv;
        this.name = name;
        loadBasic(file);
        loadTitle(file);
        loadCommands(file);
        loadInvType(file);
        loadWorlds(file);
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

    public Commands getCommand() {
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

    List<ArgumentType> getArgTypes() {
        return argType;
    }

    protected int getRows() {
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

    private void loadBasic(YamlConfiguration file) {
        if (file.contains("Menu-Item"))
            menuItem = new MenuItem().load(file, inv.getName());
        timer = file.getInt("Auto-Close");
        titleDelay = file.getInt("Frame-Delay");
        rows = file.getInt("Rows");
    }

    private void loadTitle(YamlConfiguration file) {
        List<String> title = getSection(file, new String[]{"Title", "Menu-Name"});
        if (!title.isEmpty())
            this.title.addAll(title);
        else
            throw new NullPointerException("There is no Title or Menu-Name for the Menu " + getName());
    }

    private List<String> getSection(ConfigurationSection sec, String[] parts) {
        List<String> list = new ArrayList<>();
        for (String part : parts)
            if (sec.get(part) != null)
                if (sec.isString(part))
                    return Arrays.asList(sec.getString(part));
                else if (sec.isList(part))
                    for (Object subPart : sec.getList(part))
                        list.add(subPart.toString());
                else if (sec.isConfigurationSection(part))
                    for (String subsection : sec.getConfigurationSection(part).getKeys(false))
                        list.add(sec.getString(part + "." + subsection));
        return list;
    }

    private void loadCommands(YamlConfiguration file) {
        if (file.isString("commands")) {
            String[] cmds = file.getString("commands").split(";");
            if (cmds.length != 0)
                command = new Commands(this, cmds, file);
            else
                throw new NullPointerException();
        } else if (file.isString("commands.Name")) {
            String[] cmds = file.getString("commands.Name").split(";");
            try {
                String type = file.getString("commands.Arguments.md").toUpperCase();
                for (String t : type.trim().split(" "))
                    argType.add(ArgumentType.valueOf(t.trim().toUpperCase()));
            } catch (NullPointerException e2) {
                argType.clear();
            } catch (IllegalArgumentException e2) {
                Bukkit.getConsoleSender().sendMessage(Main.getInstance().getText().colorPre(null, "%prefix% &cLooks "
                        + "like &f" + file.getString("commands.Arguments.md") + "&c has an invalid Argument menus for " +
                        "the menu &f" + name));
                argType.clear();
            }
            command = new Commands(this, cmds, file);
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
            if (file.isList("Worlds.Whitelist")) {
                List<String> wl = file.getStringList("Worlds.Whitelist");
                wl.forEach(s -> {
                    try {
                        worldsList.add(Bukkit.getWorld(s));
                    } catch (NullPointerException e) {
                        //Nothing, world is invalid
                    }
                });
            }
            if (file.isBoolean("Worlds.IsBlacklist"))
                worldsWhitelist = !file.getBoolean("Worlds.IsBlacklist");
        }
    }
}