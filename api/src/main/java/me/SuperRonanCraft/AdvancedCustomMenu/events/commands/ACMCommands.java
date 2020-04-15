package me.SuperRonanCraft.AdvancedCustomMenu.events.commands;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;

public class ACMCommands {

    public void onCommand(CommandSender sendi, String label, String[] args) {
        if (!perm(getPl().getPerms().getUse(sendi), sendi))
            return;
        if (args.length != 0) {
            for (ACMCommandList cmd : ACMCommandList.values())
                if (cmd.getCmd().getTitle().equalsIgnoreCase(args[0])) {
                    if (perm(cmd.getCmd().getPerm(sendi), sendi))
                        cmd.getCmd().execute(sendi, label, args);
                    return;
                }
            invalid(sendi, label);
        } else
            ACMCommandList.help.getCmd().execute(sendi, label, args);
    }

    public List<String> onTab(CommandSender sendi, String label, String[] args) {
        if (!getPl().getPerms().getUse(sendi))
            return null;
        List<String> list = new ArrayList<>();
        if (args.length == 1) { // All
            for (ACMCommandList cmd : ACMCommandList.values())
                if (cmd.getCmd().getTitle().startsWith(args[0].toLowerCase()) && cmd.getCmd().getPerm(sendi))
                    list.add(cmd.getCmd().getTitle());
        } else
            for (ACMCommandList cmd : ACMCommandList.values()) {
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
