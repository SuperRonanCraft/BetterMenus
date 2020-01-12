package me.SuperRonanCraft.AdvancedCustomMenu.events.commands;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import org.bukkit.command.CommandSender;

public interface ACMCommand {

    //Permission needed to execute command
    boolean getPerm(CommandSender sendi);

    void execute(CommandSender sendi, String label, String[] args);

    void help(CommandSender sendi, String label);

    //Title of command (ex: "reload")
    String getTitle();

    default Main getPl() {
        return Main.getInstance();
    }
}
