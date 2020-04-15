package me.SuperRonanCraft.AdvancedCustomMenu.events.commands.types;

import me.SuperRonanCraft.AdvancedCustomMenu.events.commands.ACMCommand;
import me.SuperRonanCraft.AdvancedCustomMenu.events.commands.ACMCommandList;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class help implements ACMCommand {

    @Override
    public boolean getPerm(CommandSender sendi) {
        return getPl().getPerms().getUse(sendi);
    }

    @Override
    public void execute(CommandSender sendi, String label, String[] args) {
        try {
            ACMCommandList[] cmds = ACMCommandList.values();
            getPl().getText().helpPrefix(sendi, label);
            for (ACMCommandList cmd : cmds)
                if (cmd.getCmd().getPerm(sendi)) {
                    cmd.getCmd().help(sendi, label);
                    //System.out.println("HELPING WITH " + cmd.name());
                }
            getPl().getText().helpSuffix(sendi, label);
            if (!(sendi instanceof Player))
                sendi.sendMessage(getPl().getText().color(null, "&cWARNING&7: &fConsole may not be able to execute all" +
                        " of the following commands!"));
        } catch (NullPointerException e) {
            sendi.sendMessage("Whoops! Seems like the server owner didn't update their messages file! Please " +
                    "contact an admin for help!");
        }
    }

    @Override
    public String getTitle() {
        return "help";
    }

    @Override
    public void help(CommandSender sendi, String label) {
        //NOTHING
    }
}
