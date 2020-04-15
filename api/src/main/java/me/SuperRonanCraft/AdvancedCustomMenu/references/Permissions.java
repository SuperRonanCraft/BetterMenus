package me.SuperRonanCraft.AdvancedCustomMenu.references;

import org.bukkit.command.CommandSender;

import me.SuperRonanCraft.AdvancedCustomMenu.references.sDepends.DepPerms;

public class Permissions {

    private String pre = "advancedcustommenu.";

    public boolean getOpenMenu(CommandSender sendi, String menu) {
        return perm(pre + "open." + menu, sendi);
    }

    public boolean getUse(CommandSender sendi) {
        return perm(pre + "use", sendi);
    }

    public boolean getOpenAll(CommandSender sendi) {
        return perm(pre + "open.*", sendi);
    }

    public boolean getItem(CommandSender sendi) {
        return perm(pre + "item", sendi);
    }

    public boolean getItemOther(CommandSender sendi) {
        return perm(pre + "item.other", sendi);
    }

    public boolean getList(CommandSender sendi) {
        return perm(pre + "list", sendi);
    }

    public boolean getUpdate(CommandSender sendi) {
        return perm(pre + "updater", sendi);
    }

    public boolean getReload(CommandSender sendi) {
        return perm(pre + "reload", sendi);
    }

    public boolean getInfo(CommandSender sendi) {
        return perm(pre + "info", sendi);
    }

    public boolean getCreateItem(CommandSender sendi) {
        return perm(pre + "createitem", sendi);
    }

    public boolean getEdit(CommandSender sendi) {
        return perm(pre + "edit", sendi);
    }

    private boolean perm(String str, CommandSender sendi) {
        return DepPerms.getInstance().hasPerm(str, sendi);
    }
}
