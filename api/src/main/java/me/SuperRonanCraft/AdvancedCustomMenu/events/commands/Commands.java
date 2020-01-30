package me.SuperRonanCraft.AdvancedCustomMenu.events.commands;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;

public class Commands {

    public void onCommand(CommandSender sendi, String label, String[] args) {
        if (!perm(getPl().getPerms().getUse(sendi), sendi))
            return;
        if (args.length != 0) {
            for (CommandList cmd : CommandList.values())
                if (cmd.getCmd().getTitle().equalsIgnoreCase(args[0])) {
                    if (perm(cmd.getCmd().getPerm(sendi), sendi))
                        cmd.getCmd().execute(sendi, label, args);
                    return;
                }
            invalid(sendi, label);
            /*if (args.length == 1 && args[0].equalsIgnoreCase(cmds[0].getTitle()))
                reload(sendi);
            else if (args[0].equalsIgnoreCase(cmds[1]))
                open(sendi, label, args);
            else if (args.length == 1 && args[0].equalsIgnoreCase(cmds[2]))
                help(sendi, label);
            else if (args[0].equalsIgnoreCase(cmds[3]))
                item(sendi, label, args);
            else if (args.length == 1 && args[0].equalsIgnoreCase(cmds[4]))
                list(sendi);
            else if (args[0].equalsIgnoreCase(cmds[5]))
                updates(sendi, label, args);
            else if (args.length == 1 && args[0].equalsIgnoreCase(cmds[6]))
                version(sendi);
            else
                invalid(sendi, label);*/
        } else
            CommandList.help.getCmd().execute(sendi, label, args);
    }

    public List<String> onTab(CommandSender sendi, String label, String[] args) {
        if (!getPl().getPerms().getUse(sendi))
            return null;
        List<String> list = new ArrayList<>();
        if (args.length == 1) { // All
            for (CommandList cmd : CommandList.values())
                if (cmd.getCmd().getTitle().startsWith(args[0].toLowerCase()) && cmd.getCmd().getPerm(sendi))
                    list.add(cmd.getCmd().getTitle());
        } else
            for (CommandList cmd : CommandList.values()) {
                ACMCommand c = cmd.getCmd();
                if (c instanceof ACMCommandTabable && cmd.getCmd().getTitle().startsWith(args[0].toLowerCase())
                        && cmd.getCmd().getPerm(sendi)) {
                    List<String> tab = ((ACMCommandTabable) c).onTab(sendi, label, args);
                    if (tab != null)
                        list.addAll(tab);
                }
            }
        /*} else if (args.length >= 2 && args[0].equalsIgnoreCase(cmds[3])) { // Item
            if (getPermof(cmds[3], sendi))
                if (args.length == 3 && getPl().getPerms().getItemOther(sendi)) {
                    int i = 0;
                    for (Player p : Bukkit.getOnlinePlayers())
                        if (i < getPl().suggestPlayersMax) {
                            if (p.getName().toLowerCase().startsWith(args[2].toLowerCase())) {
                                list.add(p.getName());
                                i++;
                            }
                        } else
                            break;
                } else if (args.length == 2 && getPl().getPerms().getItem(sendi))
                    for (String str : getPl().getInvs().getAllMenus(sendi))
                        if (str.toLowerCase().startsWith(args[1].toLowerCase()))
                            list.add(str);
        } else if (args.length == 2) {
            // Open <args>
            if (args[0].equalsIgnoreCase(cmds[1]) && getPermof(cmds[1], sendi))
                for (String str : getPl().getInvs().getAllMenus(sendi))
                    if (str.toLowerCase().startsWith(args[1].toLowerCase()))
                        list.add(str);
            // Updates <args>
            if (args[0].equalsIgnoreCase(cmds[5]) && getPermof(cmds[5], sendi))
                for (String ver : Main.getInstance().getText().getAllUpdate())
                    if (ver.startsWith(args[1]))
                        list.add(ver);
        } else if (args.length >= 3)
            if (getPermof(cmds[1], sendi))
                if (Main.getInstance().getInvs().getMenu(args[1]) != null) { // Open-Arg
                    List<String> listarg = new ArrayList<>();
                    for (String arg : args)
                        if (!arg.equals(args[0]) && !arg.equals(args[1]))
                            listarg.add(arg);
                    if (Main.getInstance().getInvs().getMenu(args[1]).getCommand() != null)
                        return Main.getInstance().getInvs().getMenu(args[1]).getCommand().tabComplete(sendi, label,
                                listarg.toArray(new String[0]));
                }*/
        return list;
    }

    /*private void open(CommandSender sendi, String label, String[] args) {
        if (getPermof(cmds[1], sendi))
            if (args.length == 1)
                usage(sendi, label, "open");
            else if (args.length >= 2)
                if (getPl().getInvs().getAllMenus(sendi).contains(args[1])) {
                    if (getPl().getInvs().getMenu(args[1]).getCommand() != null)
                        getPl().getInvs().getMenu(args[1]).getCommand().execute(sendi, label, args);
                    else if (getPl().getInvs().getMenu(args[1]).allowOpen(sendi)) {
                        List<String> list = new ArrayList<>();
                        for (String arg : args)
                            if (!arg.equals(args[0]) && !arg.equals(args[1]))
                                list.add(arg);
                        if (getPl().getInvs().getMenu(args[1]).getCommand() != null)
                            getPl().getInvs().getMenu(args[1]).getCommand().execute(sendi, label,
                                    list.toArray(new String[0]));
                        else if (isPlayer(sendi))
                            getPl().getInvs().getMenu(args[1]).getInv().createMenu((Player) sendi);
                    } else
                        getPl().getText().getNotExist(sendi, args[1]);
                } else
                    getPl().getText().getNotExist(sendi, args[1]);
            else
                usage(sendi, label, "open");
        else
            getPl().getText().getNoPermission(sendi);
    }*/

    /*private void item(CommandSender sendi, String label, String[] args) {
        if (getPermof(cmds[3], sendi))
            if (args.length == 1)
                usage(sendi, label, "item");
            else if (args.length == 2 && sendi instanceof Player) {
                if (getPl().getInvs().getAllMenus(sendi).contains(args[1])) {
                    MenuItem mItem = getPl().getInvs().getMenu(args[1]).getMenuItem();
                    if (mItem != null)
                        if (((Player) sendi).getInventory().firstEmpty() != -1)
                            if (((Player) sendi).getInventory().contains(mItem.getPlayerMenuItem((Player) sendi)))
                                getPl().getText().getItemFailedAlreadySelf(sendi, args[1]);
                            else {
                                mItem.giveMenuItem((Player) sendi);
                                getPl().getText().getItemSuccessSelf(sendi, args[1]);
                            }
                        else
                            getPl().getText().getItemFailedFullSelf(sendi);
                    else
                        getPl().getText().getItemFailedMenu(sendi, args[1]);
                } else
                    getPl().getText().getNotExist(sendi, args[1]);
            } else if (args.length == 3 && getPl().getPerms().getItemOther(sendi)) {
                if (getPl().getInvs().getAllMenus(sendi).contains(args[1])) {
                    MenuItem mItem = getPl().getInvs().getMenu(args[1]).getMenuItem();
                    if (mItem != null) {
                        Player p = Bukkit.getPlayer(args[2]);
                        if (p != null) {
                            if (getPl().getInvs().getAllMenus(p).contains(args[1])) {
                                if (p.getInventory().firstEmpty() != -1)
                                    if (p.getInventory().contains(mItem.getPlayerMenuItem(p)))
                                        getPl().getText().getItemFailedAlreadyOther(sendi, p.getName(), args[1]);
                                    else {
                                        mItem.giveMenuItem(p);
                                        getPl().getText().getItemSuccessOther(p, args[1], p.getName());
                                    }
                                else
                                    getPl().getText().getItemFailedFullOther(sendi, p.getName());
                            } else
                                getPl().getText().getItemFailedPlayerPerm(sendi, args[2]);
                        } else
                            getPl().getText().getItemFailedMenu(sendi, args[1]);
                    } else
                        getPl().getText().getItemFailedPlayerExist(sendi, args[2]);
                } else
                    getPl().getText().getNotExist(sendi, args[1]);
            } else
                usage(sendi, label, "item");
        else
            getPl().getText().getNoPermission(sendi);
    }*/

    /*private void list(CommandSender sendi) {
        if (getPermof(cmds[4], sendi)) {
            Set<String> menus = Main.getInstance().getInvs().getAllMenus(sendi);
            if (!menus.isEmpty())
                Main.getInstance().getText().getList(sendi, Arrays.toString(menus.toArray(new String[0])));
            else
                Main.getInstance().getText().getListNone(sendi);
        } else
            getPl().getText().getNoPermission(sendi);
    }*/

    /*private void updates(CommandSender sendi, String label, String[] args) {
        if (getPermof(cmds[5], sendi)) {
            String version = getPl().getDescription().getVersion().replaceAll("\\.", "-");
            if (args.length == 2)
                version = args[1];
            else if (args.length > 2) {
                help(sendi, label);
                return;
            }
            List<String> update = Main.getInstance().getText().getLastUpdate(version);
            if (update != null && !update.isEmpty()) {
                update.add(0, "&6" + Main.getInstance().getName() + " &fversion #" + version + "...");
                update.forEach(s -> update.set(update.indexOf(s), updateTypes(s)));
                Main.getInstance().getText().sms(sendi, update);
            } else
                Main.getInstance().getText().sms(sendi,
                        "%prefix% &cNo update patch note available for version #" + version);
        } else
            getPl().getText().getNoPermission(sendi);
    }

    private String updateTypes(String str) {
        if (str.contains("- Fixed -"))
            return str.replaceFirst("- Fixed -", "&7- &6Fixed &7- &f");
        else if (str.contains("- Added -"))
            return str.replaceFirst("- Added -", "&7- &aAdded &7- &f");
        else if (str.contains("- Changed -"))
            return str.replaceFirst("- Changed -", "&7- &eChanged &7- &f");
        else if (str.contains("- Info -"))
            return str.replaceFirst("- Info -", "&7- &bInfo &7- &f");
        else if (str.contains("- Wiki -"))
            return str.replaceFirst("- Wiki -", "&7- &dWiki &7- &f");
        else if (str.contains("- Code -"))
            return str.replaceFirst("- Code -", "&7- &9Code &7- &f");
        else if (str.contains("- Hot Fix -"))
            return str.replaceFirst("- Hot Fix -", "&7- &cHot Fix &7- &f");
        else if (str.contains("- Updated -"))
            return str.replaceFirst("- Updated -", "&7- &2Updated &7- &f");
        else
            return str;
    }

    private void version(CommandSender sendi) {
        Main.getInstance().getText().sms(sendi, "%prefix% &aVersion &e#" + getPl().getDescription().getVersion());
    }*/

    //GENERAL

    /*private void usage(CommandSender sendi, String label, String menus) {
        if (menus.equalsIgnoreCase(cmds[1]))
            getPl().getText().usageOpen(sendi, label);
        else if (menus.equalsIgnoreCase(cmds[3]))
            if (getPl().getPerms().getItemOther(sendi))
                getPl().getText().usageItemOther(sendi, label);
            else
                getPl().getText().usageItemSelf(sendi, label);
    }*/

    /*private void help(CommandSender sendi, String label) {
        try {
            if (!(sendi instanceof Player))
                sendi.sendMessage(getPl().getText().color(null, "&cWARNING&7: &fConsole may not be able to execute all" +
                        " of the following commands!"));
            getPl().getText().helpPrefix(sendi, label);
            if (getPermof(cmds[0], sendi))
                getPl().getText().helpReload(sendi, label);
            if (getPermof(cmds[1], sendi))
                getPl().getText().helpOpen(sendi, label);
            if (getPermof(cmds[3], sendi))
                if (getPl().getPerms().getItemOther(sendi))
                    getPl().getText().helpItemOther(sendi, label);
                else
                    getPl().getText().helpItemSelf(sendi, label);
            if (getPermof(cmds[4], sendi))
                getPl().getText().helpList(sendi, label);
            if (getPermof(cmds[5], sendi))
                getPl().getText().helpUpdater(sendi, label);
            getPl().getText().helpSuffix(sendi, label);
        } catch (NullPointerException e) {
            sendi.sendMessage("Whoops! Seems like the server owner didn't update their messages file! Please " +
                    "contact an admin for help!");
        }
    }*/

    /*private static boolean getPermof(String str, CommandSender sendi) {
        if (str.equals(cmds[0]))
            return getPl().getPerms().getReload(sendi);
        else if (str.equals(cmds[1])) {
            return getPl().getPerms().getOpenAll(sendi) || !getPl().getInvs().getAllMenus(sendi).isEmpty();
        } else if (str.equals(cmds[2]))
            return getPl().getPerms().getUse(sendi);
        else if (str.equals(cmds[3]))
            return getPl().getPerms().getItem(sendi) || getPl().getPerms().getItemOther(sendi);
        else if (str.equals(cmds[4]))
            return getPl().getPerms().getList(sendi);
        else if (str.equals(cmds[5]))
            return getPl().getPerms().getUpdate(sendi);
        return false;
    }*/

    private boolean perm(Boolean perm, CommandSender sendi) {
        if (!perm) {
            Main.getInstance().getText().getNoPermission(sendi);
            return false;
        }
        return true;
    }

    private void invalid(CommandSender sendi, String label) {
        getPl().getText().getInvalid(sendi, label);
    }

    private static Main getPl() {
        return Main.getInstance();
    }
}
