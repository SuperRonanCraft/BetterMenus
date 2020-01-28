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

import java.util.ArrayList;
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
        if (args.length >= 2) {
            String item = args[1];
            if (Material.getMaterial(item.toUpperCase().trim()) != null) {
                ACMPluginMenuCreate menu = ((ACMPluginMenuCreate) getPl().getInvs().getPluginMenu(ACMPLUGIN_MENU_TYPE.CREATE));
                menu.clearPlayer((Player) sendi);
                menu.setVal((Player) sendi, ACM_CREATE_MAIN.ITEM, item);
                menu.createMenu((Player) sendi);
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
        List<String> list = new ArrayList<>();
        if (args.length == 2)
            for (Material mat : Material.values()) {
                if (list.size() < 50) {
                    if (mat.name().toLowerCase().startsWith(args[1].toLowerCase()))
                        list.add(mat.name());
                } else
                    list.add("max suggestions reached, please me more specific!");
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
