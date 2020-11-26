package me.SuperRonanCraft.AdvancedCustomMenu.menus.inv;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.references.ACMCommand;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.*;
import org.bukkit.craftbukkit.v1_13_R2.CraftServer;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import static org.bukkit.Bukkit.getServer;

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
        registerCommand(commandMap);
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
        /*try {
            Field f = null;
            f = getServer().getClass().getDeclaredField("commandMap");
            f.setAccessible(true);
            CommandMap commandMap = (CommandMap) f.get(getServer());
            commandMap.getCommand(this.getName()).unregister(this.commandMap);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            Bukkit.getLogger().severe(e.getLocalizedMessage());
            e.printStackTrace();
        }*/
        //this.unregister(this.commandMap);
        //this.commandMap.clearCommands();
        try {
            Method m = Class.forName("CraftServer").getDeclaredMethod("syncCommands");
            m.invoke(null);
        } catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            //e.printStackTrace();
        }
    }

    private Object getPrivateField(Object object, String field) throws SecurityException, NoSuchFieldException, IllegalArgumentException, IllegalAccessException {
        Class<?> clazz = object.getClass();
        Field objectField = clazz.getDeclaredField(field); // Line 283
        objectField.setAccessible(true);
        Object result = objectField.get(object);
        objectField.setAccessible(false);
        return result;
    }

    private void unRegisterPluginCommands(List<PluginCommand> cmds) {
        try {
            final SimpleCommandMap commandMap = (SimpleCommandMap) getPrivateField(getServer().getPluginManager(), "commandMap");
            final HashMap<String, Command> knownCommands = (HashMap<String, Command>) getPrivateField(commandMap, "knownCommands"); // Line 293
            final HashMap<String, PluginCommand> Y = new HashMap<>();
            for(int i = 0; i < knownCommands.values().size(); i++) {
                final PluginCommand pc = knownCommands.values().toArray()[i] instanceof PluginCommand ? (PluginCommand) knownCommands.values().toArray()[i] : null;
                if(pc != null) Y.put(pc.getPlugin().getName() + ":" + ((String) knownCommands.keySet().toArray()[i]), pc);
            }
            for(PluginCommand cmd : cmds) {
                knownCommands.remove("randompackage:" + cmd.getName());
                cmd.unregister(commandMap);
                Y.remove("RandomPackage:" + cmd.getName());
                boolean hasOtherCmd = false;
                for(int i = 0; i < Y.keySet().size(); i++) {
                    final String otherCmd = (String) Y.keySet().toArray()[i];
                    if(!otherCmd.startsWith("RandomPackage:") && otherCmd.split(":")[1].equals(cmd.getName())) { // gives the last plugin that has the cmd.getName() the command priority
                        hasOtherCmd = true;
                        knownCommands.replace(cmd.getName(), cmd, (PluginCommand) Y.values().toArray()[i]);
                    }
                }
                if(!hasOtherCmd) // removes the command completely
                    knownCommands.remove(cmd.getName());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
