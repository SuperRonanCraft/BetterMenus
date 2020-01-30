package me.SuperRonanCraft.AdvancedCustomMenu.events.commands.types;

import me.SuperRonanCraft.AdvancedCustomMenu.events.commands.ACMCommand;
import org.bukkit.command.CommandSender;

public class version implements ACMCommand {

    @Override
    public boolean getPerm(CommandSender sendi) {
        return true;
    }

    @Override
    public void execute(CommandSender sendi, String label, String[] args) {
        getPl().getText().sms(sendi, "%prefix% &aVersion &e#" + getPl().getDescription().getVersion());
    }

    @Override
    public String getTitle() {
        return "version";
    }

    @Override
    public void help(CommandSender sendi, String label) {
        //NONE
    }
}
