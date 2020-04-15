package me.SuperRonanCraft.AdvancedCustomMenu.menus.inv;

import me.SuperRonanCraft.AdvancedCustomItemAPI.player.enums.ArgumentType;
import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.MenuHandler;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MenuCmd {

    private MenuHandler menu;
    private String cmdusage;
    private boolean leniant = true;
    public String cmd;
    private MenuCommandRegister commandRegister;

    public MenuCmd(MenuHandler menu, String[] cmds, YamlConfiguration file) {
        this.menu = menu;
        //loadAlias(cmds);
        loadLeniant(file);
        //loadUsage(file);
        //loadDescription(file);
        //Main.getInstance().getListener().cmd.addCommand(menu, cmds);
        try {
            Field f = null;
            f = Bukkit.getServer().getClass().getDeclaredField("commandMap");
            f.setAccessible(true);
            CommandMap commandMap = (CommandMap) f.get(Bukkit.getServer());
            commandRegister = new MenuCommandRegister(commandMap, Main.getInstance(), menu, cmds[0], cmds);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            Bukkit.getLogger().severe(e.getLocalizedMessage());
            e.printStackTrace();
            commandRegister = null;
        }
    }

    public boolean execute(CommandSender sendi, String label, String[] args) {
        if (args.length == 1 && args[0].equals(""))
            args = new String[0];
        if (!menu.allowOpen(sendi))
            Main.getInstance().getText().getNoPermission(sendi);
        else if (menu.getArgTypes().size() != 0)
            if (args.length == menu.getArgTypes().size() || (args.length >= menu.getArgTypes().size() && leniant)) {
                for (int i = 0; i < menu.getArgTypes().size(); i++) {
                    if (menu.getArgTypes().get(i).equals(ArgumentType.STRING)) {
                        if (!string(args[i]))
                            return usage(sendi);
                    } else if (menu.getArgTypes().get(i).equals(ArgumentType.INTEGER)) {
                        if (!integer(args[i]))
                            return usage(sendi);
                    } else if (menu.getArgTypes().get(i).equals(ArgumentType.PLAYER)) {
                        if (!player(args[i]))
                            return usage(sendi);
                    } else if (menu.getArgTypes().get(i).equals(ArgumentType.OFFLINE))
                        if (!offline(args[i]))
                            return usage(sendi);
                }
                if (sendi instanceof Player)
                    Main.getInstance().getPlayerInfo().setArguments((Player) sendi, args, menu.getArgTypes());
            } else
                return usage(sendi);
        else if (args.length > 0 && !leniant)
            return usage(sendi);
        if (sendi instanceof Player)
            menu.getInv().createMenu((Player) sendi);
        else
            sendi.sendMessage(Main.getInstance().getText().color(null, "&cWARNING&7: &fConsole is not able to " +
                    "execute this command!"));
        return true;
    }

    public List<String> tabComplete(CommandSender sendi, String label, String[] args) {
        if (!menu.allowOpen(sendi))
            return null;
        List<String> list = new ArrayList<>();
        if (menu.getArgTypes().size() != 0 && menu.getArgTypes().size() > args.length - 1)
            if (menu.getArgTypes().get(args.length - 1).equals(ArgumentType.PLAYER)) {
                int i = 0;
                if (!Bukkit.getOnlinePlayers().isEmpty())
                    for (Player p : Bukkit.getOnlinePlayers())
                        if (i < Main.getInstance().suggestPlayersMax) {
                            if (p.getName().toLowerCase().startsWith(args[args.length - 1].toLowerCase()))
                                list.add(p.getName());
                            i++;
                        } else
                            break;
                else
                    list.add("None-Online");
            } else if (menu.getArgTypes().get(args.length - 1).equals(ArgumentType.OFFLINE)) {
                int i = 0;
                for (OfflinePlayer p : Bukkit.getOfflinePlayers())
                    if (i < Main.getInstance().suggestPlayersMax) {
                        if (p.getName().toLowerCase().startsWith(args[args.length - 1].toLowerCase())) {
                            list.add(p.getName());
                            i++;
                        }
                    } else
                        break;
            } else if (menu.getArgTypes().get(args.length - 1).equals(ArgumentType.INTEGER))
                list.add(String.valueOf(new Random().nextInt(Main.getInstance().suggestIntegerMax)));
            else if (menu.getArgTypes().get(args.length - 1).equals(ArgumentType.STRING))
                for (String str : Main.getInstance().suggestStrings)
                    if (str.toLowerCase().startsWith(args[args.length - 1].toLowerCase()))
                        list.add(str);
        return list;
    }

    private boolean usage(CommandSender sendi) {
        sendi.sendMessage(cmdusage);
        return false;
    }

    private boolean string(String arg) {
        return !arg.isEmpty();
    }

    private boolean integer(String arg) {
        try {
            Integer.valueOf(arg);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean player(String arg) {
        try {
            return Bukkit.getPlayer(arg).isOnline();
        } catch (NullPointerException e) {
            return false;
        }
    }

    @SuppressWarnings("deprecation")
    private boolean offline(String arg) {
        return Bukkit.getOfflinePlayer(arg).getPlayer() != null;
    }

    /*@SuppressWarnings("unchecked")
    public void unregister() {
        //Bukkit.getConsoleSender().sendMessage("UNREGISTERING= " + this.getLabel());
        try {
            final Field f = Main.getInstance().getMap().getClass().getDeclaredField("knownCommands");
            f.setAccessible(true);
            Map<String, Command> cmds = (Map<String, Command>) f.get(Main.getInstance().getMap());
            cmds.get(this.getLabel()).setAliases(new ArrayList<>());
            cmds.remove(this.getLabel());
            f.set(Main.getInstance().getMap(), cmds);
        } catch (Exception e) {
            //e.printStackTrace();
        }
    }*/

    /*private void loadUsage(YamlConfiguration file) {
        // Help Usage
        if (file.isString("commands.Usage-Help"))
            this.setUsage(ChatColor.translateAlternateColorCodes('&', file.getString("commands.Usage-Help")));
        else {
            String args = "";
            if (menu.getArgTypes() != null)
                for (ArgumentType arg : menu.getArgTypes())
                    args = args + " <" + arg.toString().toLowerCase() + ">";
            this.setUsage("/" + this.getName() + args);
        }
        // Command Usage
        if (file.isString("commands.Usage-Command"))
            cmdusage = file.getString("commands.Usage-Command");
        else {
            String args = "";
            if (menu.getArgTypes() != null)
                for (ArgumentType arg : menu.getArgTypes())
                    args = args + " <" + arg.toString().toLowerCase() + ">";
            cmdusage = ChatColor.translateAlternateColorCodes('&', "&cUsage: /" + this.getName() + args);
        }
    }

    private void loadDescription(YamlConfiguration file) {
        if (file.isString("commands.Description"))
            this.setDescription(file.getString("commands.Description"));
        else
            this.setDescription("Opens the " + menu.getName() + " Menu!");
    }

    private void loadAlias(String[] cmds) {
        List<String> alias = new ArrayList<>();
        for (String cmd : cmds)
            if (!cmd.equals(this.getName()))
                alias.add(cmd.trim().toLowerCase());
        if (!alias.isEmpty())
            this.setAliases(alias);
    }*/

    private void loadLeniant(YamlConfiguration file) {
        if (file.isBoolean("commands.Leniant-Args"))
            leniant = file.getBoolean("commands.Leniant-Args");
    }

    public MenuCommandRegister commandRegister() {
        return commandRegister;
    }

}
