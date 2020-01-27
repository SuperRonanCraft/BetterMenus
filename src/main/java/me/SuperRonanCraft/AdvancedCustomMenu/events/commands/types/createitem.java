package me.SuperRonanCraft.AdvancedCustomMenu.events.commands.types;

import me.SuperRonanCraft.AdvancedCustomMenu.events.commands.ACMCommand;
import me.SuperRonanCraft.AdvancedCustomMenu.events.commands.ACMCommandTabable;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.ACMPLUGIN_MENU_TYPE;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.createitem.ACMPluginMenuCreate;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.createitem.ACM_CREATEITEM_TYPE;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.createitem.ACM_CREATE_MAIN;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.createitem.INVCreateMessages;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class createitem implements ACMCommand, ACMCommandTabable {

    @Override
    public boolean getPerm(CommandSender sendi) {
        return getPl().getPerms().getCreateItem(sendi);
    }

    @Override
    public void execute(CommandSender sendi, String label, String[] args) {
        if (!isPlayer(sendi))
            return;

        INVCreateMessages msgs = (INVCreateMessages) getPl().getInvs().getPluginMenu(ACMPLUGIN_MENU_TYPE.CREATE).getMessages();
        if (args.length >= 1) {
            String item = args[0];
            if (Material.getMaterial(item.toUpperCase().trim()) != null) {
                ((ACMPluginMenuCreate) getPl().getInvs().getPluginMenu(ACMPLUGIN_MENU_TYPE.CREATE)).setVal((Player) sendi, ACM_CREATE_MAIN.ITEM, item);
                getPl().getInvs().getPluginMenu(ACMPLUGIN_MENU_TYPE.CREATE).createMenu((Player) sendi);
            } else {
                msgs.getInvalid(sendi, item);
            }
        } else
            msgs.getUsage(sendi, label);
    }

    @Override
    public String getTitle() {
        return "createitem";
    }

    @Override
    public void help(CommandSender sendi, String label) {
        getPl().getText().helpOpen(sendi, label);
    }

    @Override
    public List<String> onTab(CommandSender sendi, String label, String[] args) {
        return null;
    }

    private boolean isPlayer(CommandSender sendi) {
        if (sendi instanceof Player)
            return true;
        else
            sendi.sendMessage(getPl().getText().color(null, "&cWARNING&7: &fConsole is not able to execute this command!"));
        return false;
    }
}
