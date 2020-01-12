package me.SuperRonanCraft.AdvancedCustomMenu.events.commands.types;

import me.SuperRonanCraft.AdvancedCustomMenu.events.commands.ACMCommand;
import me.SuperRonanCraft.AdvancedCustomMenu.events.commands.ACMCommandTabable;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class open implements ACMCommand, ACMCommandTabable {

    @Override
    public boolean getPerm(CommandSender sendi) {
        return getPl().getPerms().getOpenAll(sendi) || !getPl().getInvs().getAllMenus(sendi).isEmpty();
    }

    @Override
    public void execute(CommandSender sendi, String label, String[] args) {
        if (args.length == 1)
            usage(sendi, label);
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
            usage(sendi, label);
    }

    private void usage(CommandSender sendi, String label) {
        getPl().getText().usageOpen(sendi, label);
    }

    @Override
    public String getTitle() {
        return "open";
    }

    @Override
    public void help(CommandSender sendi, String label) {
        getPl().getText().helpOpen(sendi, label);
    }

    @Override
    public List<String> onTab(CommandSender sendi, String label, String[] args) {
        List<String> list = new ArrayList<>();
        if (args.length == 2) {
            for (String str : getPl().getInvs().getAllMenus(sendi))
                if (str.toLowerCase().startsWith(args[1].toLowerCase()))
                    list.add(str);
        } else
            if (getPl().getInvs().getMenu(args[1]) != null) { // Open-Arg
                for (String arg : args)
                    if (!arg.equals(args[0]) && !arg.equals(args[1]))
                        list.add(arg);
                if (getPl().getInvs().getMenu(args[1]).getCommand() != null)
                    return getPl().getInvs().getMenu(args[1]).getCommand().tabComplete(sendi, label,
                            list.toArray(new String[0]));
            }
        return list;
    }

    private boolean isPlayer(CommandSender sendi) {
        if (sendi instanceof Player)
            return true;
        else
            sendi.sendMessage(getPl().getText().color(null, "&cWARNING&7: &fConsole is not able to execute this command!"));
        return false;
    }
}
