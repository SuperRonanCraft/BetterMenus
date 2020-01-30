package me.SuperRonanCraft.AdvancedCustomMenu.events.commands.types;

import me.SuperRonanCraft.AdvancedCustomMenu.events.commands.ACMCommand;
import org.bukkit.command.CommandSender;

public class reload implements ACMCommand {

    @Override
    public void execute(CommandSender sendi, String label, String[] args) {
        getPl().reload(sendi);
    }

    @Override
    public String getTitle() {
        return "reload";
    }

    @Override
    public void help(CommandSender sendi, String label) {
        getPl().getText().helpReload(sendi, label);
    }

    @Override
    public boolean getPerm(CommandSender sendi) {
        return getPl().getPerms().getReload(sendi);
    }
}
