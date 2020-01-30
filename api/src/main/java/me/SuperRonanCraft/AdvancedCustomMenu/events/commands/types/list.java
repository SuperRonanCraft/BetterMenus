package me.SuperRonanCraft.AdvancedCustomMenu.events.commands.types;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.events.commands.ACMCommand;
import org.bukkit.command.CommandSender;

import java.util.Arrays;
import java.util.Set;

public class list implements ACMCommand {

    @Override
    public boolean getPerm(CommandSender sendi) {
        return getPl().getPerms().getList(sendi);
    }

    @Override
    public void execute(CommandSender sendi, String label, String[] args) {
        Set<String> menus = Main.getInstance().getInvs().getAllMenus(sendi);
        if (!menus.isEmpty())
            Main.getInstance().getText().getList(sendi, Arrays.toString(menus.toArray(new String[0])));
        else
            Main.getInstance().getText().getListNone(sendi);
    }

    @Override
    public String getTitle() {
        return "list";
    }

    @Override
    public void help(CommandSender sendi, String label) {
        getPl().getText().helpList(sendi, label);
    }
}
