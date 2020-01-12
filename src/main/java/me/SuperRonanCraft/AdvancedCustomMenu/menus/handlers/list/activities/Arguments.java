package me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.list.activities;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.events.commands.types.item;
import me.SuperRonanCraft.AdvancedCustomMenu.events.commands.types.list;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.craftbukkit.libs.jline.internal.Log;
import org.bukkit.entity.Player;

import java.util.*;

public class Arguments {

    private List<String> list = new ArrayList<>();
    private Map<String, ARG_TYPE> type = new HashMap<>();
    //private Map<String, List<String>> msg = new HashMap<>();
    private Map<String, String> input = new HashMap<>();
    private Map<String, String> output = new HashMap<>();
    private Map<String, Commands> commands = new HashMap<>();

    public Arguments(YamlConfiguration sec, String part) {
        try {
            if (sec.isConfigurationSection(part + "Arguments"))
                for (String ite : sec.getConfigurationSection(part + "Arguments").getKeys(false)) {
                    String newPart = part + "Arguments." + ite + ".";
                    if (loadArgs(sec, newPart, ite)) {
                        loadCommands(sec, newPart, ite);
                        list.add(ite);
                    }
                }
        } catch (NullPointerException e) {
            // Nothing, no "Arguments";
        }
    }

    public int getSize() {
        return list.size();
    }

    private boolean loadArgs(YamlConfiguration sec, String part, String item) {
        try {
            ARG_TYPE type = null;
            String input = null, output = null;
            try {
                if (sec.isString(part + "Type"))
                    type = ARG_TYPE.valueOf(sec.getString(part + "Type").toUpperCase());
            } catch (IllegalArgumentException e) {
                //Invalidated menus value
            }
            if (sec.isString(part + "Input"))
                input = sec.getString(part + "Input");
            else if (sec.isInt(part + "Input"))
                input = String.valueOf(sec.getInt(part + "Input"));
            if (sec.isString(part + "Output"))
                output = sec.getString(part + "Output");
            else if (sec.isInt(part + "Output"))
                output = String.valueOf(sec.getInt(part + "Output"));
            if (type != null && input != null && output != null) {
                /*List<String> msg = sec.getStringList(part + "Failed-Message");
                if (msg.isEmpty())
                    if (sec.isString(part + "Failed-Message"))
                        msg.add(sec.getString(part + "Failed-Message"));
                if (!msg.isEmpty()) {
                    this.msg.put(item, msg);
                    debug("Message", msg.size() + " Messages");
                }*/
                this.type.put(item, type);
                this.input.put(item, input);
                this.output.put(item, output);
                debug("Arguments", "Type: " + type + ", Input: " + input + ", Output: " + output);
                return true;
            } else
                System.out.println("Arguments for the path " + part + item + " is invalid/does not exist!");
        } catch (NullPointerException e) {
            // Nothing, no "Arguments";
        }
        return false;
    }

    private void loadCommands(YamlConfiguration sec, String part, String item) {
        try {
            Commands commands = new Commands(sec.getConfigurationSection(part));
            if (commands.loaded()) {
                this.commands.put(item, commands);
                debug("Commands", commands.size() + " commands");
            }
        } catch (NullPointerException e) {
            // Nothing, no "Commands"
        }
    }

    public boolean isLoaded() {
        return list.size() > 0;
    }

    public boolean execute(Player p) {
        for (String item : list)
            if (!check(p, item)) {
                if (commands.get(item) != null)
                    commands.get(item).execute(p);
                return false;
            }
        return true;
    }

    private boolean check(Player p, String item) {
        switch (type.get(item)) {
            case EQUALS: //String
                return ph(p, input.get(item)).equals(ph(p, output.get(item)));
            case EQUALSIGNORECASE: //String
                return ph(p, input.get(item)).equalsIgnoreCase(ph(p, output.get(item)));
            case GREATER: //Integer
                return getInt(ph(p, input.get(item))) > getInt(ph(p, output.get(item)));
            case LESS: //Integer
                return getInt(ph(p, input.get(item))) < getInt(ph(p, output.get(item)));
            case GREATEROREQUAL: //Integer
                return getInt(ph(p, input.get(item))) >= getInt(ph(p, output.get(item)));
            case LESSOREQUAL: //Integer
                return getInt(ph(p, input.get(item))) <= getInt(ph(p, output.get(item)));
            case CONTAINS: //String
                return ph(p, input.get(item)).contains(ph(p, output.get(item)));
            case STARTSWITH: //String
                return ph(p, input.get(item)).startsWith(ph(p, output.get(item)));
            case ENDSWITH: //String
                return ph(p, input.get(item)).endsWith(ph(p, output.get(item)));
        }
        return true;
    }

    private void debug(String type, String result) {
        if (Main.getInstance().debug())
            Main.getInstance().getText().sms(Bukkit.getConsoleSender(), "   - \"&o" + type + "&r\" resulted in \"&o" + result + "\"");
    }

    private String ph(Player p, String str) {
        return Main.getInstance().getText().color(p, str);
    }

    private Integer getInt(String str) {
        try {
            return Integer.valueOf(str);
        } catch (NumberFormatException e) {
            System.out.println("[AdvancedCustomMenu] Whoops! The value " + str + " cant be parsed to an integer!");
            return 0;
        }
    }
}

enum ARG_TYPE {
    EQUALS, EQUALSIGNORECASE, GREATER, LESS, GREATEROREQUAL, LESSOREQUAL, CONTAINS, STARTSWITH, ENDSWITH
}