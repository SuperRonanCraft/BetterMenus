package me.SuperRonanCraft.AdvancedCustomMenu.menus.inv;

import me.SuperRonanCraft.AdvancedCustomMenu.references.ACMCommand;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class MenuCommandRegister extends ACMCommand {

    private CommandMap commandMap;
    private MenuHandler handler;

    public MenuCommandRegister(CommandMap commandMap, JavaPlugin plugin, MenuHandler handler, String cmd, String[] aliases) {
        super(plugin, cmd);
        addDescription("Custom command for AdvancedCustomMenu quick menu commands!");
        addUsage("/" + cmd + " [args...]");
        //addPermission("acm." + cmd);
        //addPermissionMessage("nop!");
        if (aliases != null && aliases.length > 0) {
            List<String> alias = new ArrayList<>();
            for (int i = 0; i < aliases.length; i++)
                if (!aliases[i].equalsIgnoreCase(cmd))
                    alias.add(aliases[i].trim());
            addAliases(alias.toArray(new String[0]));
        }
        this.handler = handler;
        this.commandMap = commandMap;
        registerCommand(this.commandMap);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return handler.getCommand().execute(sender, label, args);
    }

    @Override
    public List<String> tabComplete(CommandSender sendi, String label, String[] args, Location location) throws IllegalArgumentException {
        return handler.getCommand().tabComplete(sendi, label, args);
    }

    public void unregister() {
        this.unregister(this.commandMap);
    }
}
