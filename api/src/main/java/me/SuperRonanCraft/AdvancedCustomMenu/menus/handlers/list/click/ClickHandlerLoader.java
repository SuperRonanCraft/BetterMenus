package me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.list.click;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.list.activities.Arguments;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.list.activities.Commands;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.list.activities.Sounds;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.MenuHandler;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class ClickHandlerLoader {

    String[] tags = {"Click-Handlers", "commands", "click-handlers", "commands"}; //Tags we can load click-handlers with
    MenuHandler menuHandler;
    //Click menus
    HashMap<String, String> shift = new HashMap<>();
    HashMap<String, String> close = new HashMap<>();
    HashMap<String, String[]> clickType = new HashMap<>();
    //Click Requirements
    HashMap<String, List<String>> perm = new HashMap<>();
    HashMap<String, List<String>> permMsg = new HashMap<>();
    HashMap<String, Commands> commands = new HashMap<>();
    HashMap<String, Integer> exp = new HashMap<>();
    HashMap<String, List<String>> expMsg = new HashMap<>();
    HashMap<String, List<String>> items = new HashMap<>();
    HashMap<String, List<String>> itemsMsg = new HashMap<>();
    HashMap<String, Boolean> itemsTake = new HashMap<>();
    HashMap<String, List<String>> give = new HashMap<>();
    HashMap<String, List<String>> giveMsg = new HashMap<>();
    HashMap<String, Arguments> arg = new HashMap<>();
    HashMap<String, List<String>> servers = new HashMap<>();
    HashMap<String, List<String>> serversMsg = new HashMap<>();
    // Soft Depends
    //// Vault
    HashMap<String, String> price = new HashMap<>();
    HashMap<String, List<String>> priceMsg = new HashMap<>();
    //// Player points
    HashMap<String, String> points = new HashMap<>();
    HashMap<String, List<String>> pointsMsg = new HashMap<>();
    //Click events
    HashMap<String, Sounds> sounds = new HashMap<>();
    HashMap<String, Integer> delay = new HashMap<>();
    HashMap<String, List<String>> delayMsg = new HashMap<>();
    //Debug
    private String secTag; //The tag name we are working on (commands, Click-Handlers)


    ClickHandlerLoader(MenuHandler menuHandler) {
        this.menuHandler = menuHandler;
    }

    public boolean load(YamlConfiguration sec, String part, String item, String secTag) {
        this.secTag = secTag;
        boolean cmd = loadCommands(sec, part, item);
        boolean click = loadClick(sec, part, item);
        boolean close = loadClose(sec, part, item);
        boolean vault = loadVault(sec, part, item);
        boolean exp = loadExp(sec, part, item);
        boolean perm = loadPermission(sec, part, item);
        boolean delay = loadDelay(sec, part, item);
        boolean sound = loadSound(sec, part, item);
        boolean items = loadItems(sec, part, item);
        boolean give = loadGive(sec, part, item);
        boolean arg = loadArg(sec, part, item);
        boolean server = loadServer(sec, part, item);
        return cmd || click || close || vault || exp || perm || delay || sound || items || give || arg || server;
    }

    boolean isLoaded() {
        return shift.size() > 0 || close.size() > 0 || clickType.size() > 0 || perm.size() > 0 || commands.size() > 0
        || exp.size() > 0 || items.size() > 0 || give.size() > 0 || price.size() > 0 || points.size() > 0 || sounds.size() > 0 ||
        delay.size() > 0;
    }

    private boolean loadGive(YamlConfiguration sec, String part, String item) {
        try {
            List<String> items = new ArrayList<>();
            if (sec.isString(part + "Give"))
                items.add(sec.getString(part + "Give"));
            else if (sec.isList(part + "Give"))
                items.addAll(sec.getStringList(part + "Give"));
            if (!items.isEmpty()) {
                this.give.put(item, items);
                List<String> msg = sec.getStringList(part + "Give-Message");
                if (msg.isEmpty())
                    if (sec.isString(part + "Give-Message"))
                        msg.add(sec.getString(part + "Give-Message"));
                if (!msg.isEmpty()) {
                    this.giveMsg.put(item, msg);
                    debug("Give-Message", part, item, msg.size() + " Messages");
                }
                debug("Give", part, item, this.give.get(item).toString());
            }
        } catch (NullPointerException e) {
            // Nothing, no "give" or "give-Message";
        }
        return give.containsKey(item);
    }

    private boolean loadItems(YamlConfiguration sec, String part, String item) {
        try {
            List<String> items = new ArrayList<>();
            if (sec.isString(part + "Items"))
                items.add(sec.getString(part + "Items"));
            else if (sec.isList(part + "Items"))
                items.addAll(sec.getStringList(part + "Items"));
            if (!items.isEmpty()) {
                this.items.put(item, items);
                List<String> msg = sec.getStringList(part + "Items-Message");
                if (msg.isEmpty())
                    if (sec.isString(part + "Items-Message"))
                        msg.add(sec.getString(part + "Items-Message"));
                if (!msg.isEmpty()) {
                    this.itemsMsg.put(item, msg);
                    debug("Items-Message", part, item, msg.size() + " Messages");
                }
                this.itemsTake.put(item, sec.getBoolean(part + "Items-Take"));
                debug("Items", part, item, this.items.get(item).toString());
            }
        } catch (NullPointerException e) {
            // Nothing, no "Items" or "Items-Message";
        }
        return items.containsKey(item);
    }

    private boolean loadVault(YamlConfiguration sec, String part, String item) {
        try {
            String price = sec.getString(part + "Price").trim();
            if (!price.isEmpty()) {
                this.price.put(item, price);
                List<String> msg = sec.getStringList(part + "Price-Message");
                if (msg.isEmpty())
                    if (sec.isString(part + "Price-Message"))
                        msg.add(sec.getString(part + "Price-Message"));
                if (!msg.isEmpty()) {
                    this.priceMsg.put(item, msg);
                    debug("Price-Message", part, item, msg.size() + " Messages");
                }
                debug("Price", part, item, price);
            }
        } catch (NullPointerException e) {
            // Nothing, no "Price" or "Price-Message";
        }
        try {
            String points = sec.getString(part + "Points");
            if (points != null) {
                this.points.put(item, points);
                List<String> msg = sec.getStringList(part + "Points-Message");
                if (msg.isEmpty())
                    if (sec.isString(part + "Points-Message"))
                        msg.add(sec.getString(part + "Points-Message"));
                if (!msg.isEmpty()) {
                    this.pointsMsg.put(item, msg);
                    debug("Points-Message", part, item, msg.size() + " Messages");
                }
                debug("Points", part, item, points);
            }
        } catch (NullPointerException e) {
            // Nothing, no "Points" or "Points-Message";
        }
        return points.containsKey(item) || price.containsKey(item);
    }

    private boolean loadExp(YamlConfiguration sec, String part, String item) {
        try {
            if (!sec.isInt(part + "Experience"))
                throw new NumberFormatException();
            int exp = sec.getInt(part + "Experience");
            if (exp != 0) {
                this.exp.put(item, exp);
                List<String> msg = sec.getStringList(part + "Experience-Message");
                if (msg.isEmpty())
                    if (sec.isString(part + "Experience-Message"))
                        msg.add(sec.getString(part + "Experience-Message"));
                if (!msg.isEmpty()) {
                    this.expMsg.put(item, msg);
                    debug("Experience-Message", part, item, msg.size() + " Messages");
                }
                debug("Experience", part, item, String.valueOf(exp));
            }
        } catch (NullPointerException | NumberFormatException e) {
            // Nothing, no "Experience" or "Experience-Message";
            // or Invalid Exp number
        }
        return exp.containsKey(item);
    }

    private boolean loadCommands(YamlConfiguration sec, String part, String item) {
        try {
            Commands commands = new Commands(sec.getConfigurationSection(part));
            if (commands.loaded()) {
                this.commands.put(item, commands);
                debug("Commands", part, item, commands.size() + " commands");
            }
        } catch (NullPointerException e) {
            // Nothing, no "Commands"
        }
        return commands.containsKey(item);
    }

    private boolean loadClick(YamlConfiguration sec, String part, String item) {
        if (sec.contains(part + "Shift"))
            if (sec.isString(part + "Shift"))
                this.shift.put(item, sec.getString(part + "Shift").trim());
            else if (sec.isBoolean(part + "Shift"))
                this.shift.put(item, String.valueOf(sec.getBoolean(part + "Shift")).trim());
        if (sec.isString(part + "Click-Type"))
            this.clickType.put(item, sec.getString(part + "Click-Type").trim().split(","));
        if (shift.containsKey(item))
            debug("Shift", part, item, shift.get(item));
        if (clickType.containsKey(item))
            debug("Click-Type", part, item, Arrays.asList(clickType.get(item)).toString());
        return clickType.containsKey(item) || shift.containsKey(item);
    }

    private boolean loadClose(YamlConfiguration sec, String part, String item) {
        if (sec.isString(part + "Close"))
            this.close.put(item, sec.getString(part + "Close").trim());
        else if (sec.isBoolean(part + "Close"))
            this.close.put(item, String.valueOf(sec.getBoolean(part + "Close")).trim());
        return close.containsKey(item);
    }

    private boolean loadPermission(YamlConfiguration sec, String part, String item) {
        try {
            List<String> perms = new ArrayList<>();
            if (sec.isString(part + "Permission"))
                perms.add(sec.getString(part + "Permission"));
            else if (sec.isList(part + "Permission"))
                perms.addAll(sec.getStringList(part + "Permission"));
            if (!perms.isEmpty()) {
                this.perm.put(item, perms);
                List<String> msg = sec.getStringList(part + "Permission-Message");
                if (msg.isEmpty())
                    if (sec.isString(part + "Permission-Message"))
                        msg.add(sec.getString(part + "Permission-Message"));
                if (!msg.isEmpty()) {
                    this.permMsg.put(item, msg);
                    debug("Permission-Message", part, item, msg.size() + " Messages");
                }
                debug("Permission", part, item, perm.get(item).toString());
            }
        } catch (NullPointerException e) {
            // Nothing, no "Permission" or "Permission-Message"
        }
        return perm.containsKey(item);
    }

    private boolean loadDelay(YamlConfiguration sec, String part, String item) {
        try {
            int delay = sec.getInt(part + "Delay");
            if (delay != 0) {
                this.delay.put(item, delay);
                List<String> msg = sec.getStringList(part + "Delay-Message");
                if (msg.isEmpty())
                    msg.add(sec.getString(part + "Delay-Message"));
                if (!msg.isEmpty())
                    this.delayMsg.put(item, msg);
                debug("Delay", part, item, String.valueOf(delay));
            }
        } catch (NullPointerException e) {
            // Nothing, no "Delay" or "Delay-Message"
        }
        return delay.containsKey(item);
    }

    private boolean loadSound(YamlConfiguration sec, String part, String item) {
        try {
            Sounds sounds = new Sounds(sec.getConfigurationSection(part));
            if (sounds.loaded()) {
                this.sounds.put(item, sounds);
                debug("Sound", part, item, sounds.getString());
            }
        } catch (NullPointerException e) {
            // Nothing, no "Sound" or "Sound-Success" or "Sound-Failed"
        }
        return sounds.containsKey(item);
    }

    private boolean loadArg(YamlConfiguration sec, String part, String item) {
        try {
            Arguments arg = new Arguments(sec, part);
            if (arg.isLoaded()) {
                this.arg.put(item, arg);
                debug("Arguments", part, item, String.valueOf(arg.getSize()) + " argument checks");
            }
        } catch (NullPointerException e) {
            // Nothing, no "Arguments"
        }
        return arg.containsKey(item);
    }

    private boolean loadServer(YamlConfiguration sec, String part, String item) {
        try {
            List<String> server = new ArrayList<>();
            if (sec.isString(part + "Server"))
                server.add(sec.getString(part + "Server"));
            else if (sec.isList(part + "Server"))
                server.addAll(sec.getStringList(part + "Server"));
            if (!server.isEmpty()) {
                this.servers.put(item, server);
                List<String> msg = sec.getStringList(part + "Server-Message");
                if (msg.isEmpty())
                    if (sec.isString(part + "Server-Message"))
                        msg.add(sec.getString(part + "Server-Message"));
                if (!msg.isEmpty()) {
                    this.serversMsg.put(item, msg);
                    debug("Server-Message", part, item, msg.size() + " Server");
                }
                debug("Server", part, item, servers.get(item).toString());
            }
        } catch (NullPointerException e) {
            // Nothing, no "Permission" or "Permission-Message"
        }
        return servers.containsKey(item);
    }

    private void debug(String type, String part, String item, String result) {
        if (Main.getInstance().debug())
            Main.getInstance().getText().sms(Bukkit.getConsoleSender(), " - \"&o" + type + "&r\" in click handler" +
                    " \"&o" + item + "&r\" for the item \"&o" + part.substring(part.indexOf("Items.") + 6,
                    part.indexOf("." + secTag)) + "&r\", resulting in \"&o" + result + "\"");
    }
}
