package me.SuperRonanCraft.AdvancedCustomMenu.events.commands.types;

import me.SuperRonanCraft.AdvancedCustomMenu.events.commands.ACMCommand;
import me.SuperRonanCraft.AdvancedCustomMenu.events.commands.ACMCommandTabable;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.MenuItem;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class item implements ACMCommand, ACMCommandTabable {

    @Override
    public boolean getPerm(CommandSender sendi) {
        return getPl().getPerms().getItem(sendi) || getPl().getPerms().getItemOther(sendi);
    }

    @Override
    public void execute(CommandSender sendi, String label, String[] args) {
        if (args.length == 1)
            usage(sendi, label);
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
            usage(sendi, label);
    }

    @Override
    public String getTitle() {
        return "item";
    }

    @Override
    public void help(CommandSender sendi, String label) {
        if (getPl().getPerms().getItemOther(sendi))
            getPl().getText().helpItemOther(sendi, label);
        else
            getPl().getText().helpItemSelf(sendi, label);
    }

    @Override
    public List<String> onTab(CommandSender sendi, String label, String[] args) {
        List<String> list = new ArrayList<>();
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
        return list;
    }

    private void usage(CommandSender sendi, String label) {
        if (getPl().getPerms().getItemOther(sendi))
            getPl().getText().usageItemOther(sendi, label);
        else
            getPl().getText().usageItemSelf(sendi, label);
    }
}
