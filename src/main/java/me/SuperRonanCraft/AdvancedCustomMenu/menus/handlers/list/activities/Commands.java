package me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.list.activities;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.list.activities.microCmd.ActionBar;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.list.activities.microCmd.TellRaw;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.MenuHandler;
import me.SuperRonanCraft.AdvancedCustomMenu.references.info.enums.CommandType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.List;

public class Commands {
    private List<String> commands;

    public Commands(ConfigurationSection sec) {
        commands = sec.getStringList("Commands");
    }

    public boolean loaded() {
        return !commands.isEmpty();
    }

    public int size() {return commands.size();}

    //Cycle through all command nodes!
    public void execute(Player p) {
        for (String str : commands)
            check(p, str);
    }

    private void check(Player p, String original) {
        try {
            String cmd = original;
            cmd = Main.getInstance().getText().colorPre(p, cmd).trim();
            CommandType type = getType(original);
            //Has a delay?
            String cmdLow = cmd.toLowerCase();
            if (cmdLow.contains("{delay:") && cmd.substring(cmdLow.indexOf("{delay:")).contains
                    ("}")) {
                //ConsoleCommandSender sender =  Bukkit.getConsoleSender();
                String delayStr = cmd.substring(cmdLow.indexOf("{delay:"), cmd.indexOf("}", cmdLow.indexOf("{delay:")) + 1);
                //sender.sendMessage(delayStr);
                try {
                    long delay = Long.valueOf(delayStr.replace("{delay:", "").replaceFirst("}", "").trim());
                    cmd = cmd.replaceFirst(delayStr.replace("{", "\\{").replace("}", "\\}"), "");
                    processSync(p, cmd, getType(original)).runTaskLater(Main.getInstance(), delay);
                   // sender.sendMessage("IS a Number!");
                } catch (NumberFormatException e) {
                    sendMessage(p, cmd, type);
                    //if (isSync(menus))
                    //    run(p, cmd, menus).runTaskAsynchronously(Main.getInstance());
                    //else
                    //    force(p, cmd, menus);
                }
            }
            //No delay, just run
            else {
                sendMessage(p, cmd, type);
                //if (isSync(menus))
                //    run(p, cmd, getType(original)).runTaskAsynchronously(Main.getInstance());
                //else
                //    force(p, cmd, menus);
            }
        } catch (NullPointerException e) {
            e.printStackTrace();
            //Uhhh. What happened?
        }
    }

    private boolean isSync(CommandType type) {
        return type.equals(CommandType.BANNER) || type.equals(CommandType.GIVE);
    }

    private void sendMessage(Player p, String str, CommandType type) {
        if (isSync(type))
            processSync(p, str, type).runTask(Main.getInstance());
        else
            process(p, str, type);
    }

    private BukkitRunnable processSync(Player p, String cmd, CommandType type) throws NullPointerException {
        return new BukkitRunnable() {
            @Override
            public void run() {
                process(p, cmd, type);
            }
        };
    }

    private void process(Player p, String modified, CommandType type) {
        if (!type.equals(CommandType.NONE)) {
            String typeStr = modified.substring(0, modified.indexOf(":") + 1);
            modified = modified.replaceFirst(typeStr, "");
            switch (type) {
                case SERVER:
                    bungee(p, modified);
                    break;
                case PLAYER:
                    executeAs(p, modified);
                    break;
                case CONSOLE:
                    executeAs(Bukkit.getConsoleSender(), modified);
                    break;
                case OP:
                    op(p, modified);
                    break;
                case CHAT:
                    p.chat(modified);
                    break;
                case MESSAGE:
                    p.sendMessage(modified);
                    break;
                case BROADCAST:
                    for (Player ps : Bukkit.getOnlinePlayers())
                        ps.sendMessage(modified);
                    break;
                case GIVE:
                    p.getInventory().addItem(Main.getInstance().getPhd().createItem(p, modified.trim().split(":"),
                            null, null));
                    break;
                case BANNER:
                    banner(p, modified.trim());
                    break;
                case MENU:
                    menu(p, modified);
                    break;
                case TITLE:
                    title(p, modified, false);
                    break;
                case TITLEALL:
                    title(p, modified, true);
                    break;
                case TELLRAW:
                    tellraw(p, modified, false);
                    break;
                case TELLALLRAW:
                    tellraw(null, modified, true);
                    break;
                case ACTIONBAR:
                    actionbar(p, modified, false);
                    break;
                case ACTIONBARALL:
                    actionbar(null, modified, true);
                    break;
            }
        } else
            executeAs(p, modified.trim());
    }

    private CommandType getType(String cmd) {
        cmd = cmd.trim().toUpperCase();
        if (cmd.contains(":"))
            for (CommandType type : CommandType.values())
                if (cmd.startsWith(type.name() + ":"))
                    return type;
        return CommandType.NONE;
    }

    //Connect to a possible Bungee server
    private void bungee(Player p, String server) {
        register();
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(b);
        try {
            out.writeUTF("Connect");
            out.writeUTF(server.trim());
        } catch (IOException e) {
            //Empty channel? No bungee server?
        }
        p.sendPluginMessage(Main.getInstance(), "BungeeCord", b.toByteArray());
    }

    //Execute command as...
    private void executeAs(CommandSender sendi, String cmd) {
        Bukkit.dispatchCommand(sendi, cmd.trim());
    }

    //Run command as op
    private void op(Player p, String cmd) {
        boolean setop = false;
        try {
            if (!p.isOp()) {
                p.setOp(true);
                setop = true;
            }
            Bukkit.dispatchCommand(p, cmd.trim());
        } finally {
            if (setop)
                p.setOp(false);
        }
    }

    private void banner(Player p, String id) {
        /*ItemStack item = new ItemStack(Material.BANNER);
        Main.getInstance().getPhd().setBanner(item, id);
        p.getInventory().addItem(item);*/
    }

    private void menu(Player p, String cmd) {
        String menuName = cmd.trim();
        MenuHandler menu = Main.getInstance().getInvs().getMenu(menuName.split(" ")[0].trim());
        String[] args = menuName.replace(menuName.split(" ")[0], "").trim().split(" ");
        if (menu != null)
            if (menu.getCommand() != null)
                menu.getCommand().execute(p, menuName.split(" ")[0], args);
            else
                menu.getInv().createMenu(p);
        else
            Main.getInstance().getText().getNotExist(p, menuName);
    }

    @SuppressWarnings("deprecation")
    private void title(Player p, String str, boolean all) {
        str = Main.getInstance().getText().colorPre(p, str);
        String title, sub = "";
        int in = 20, stay = 20, out = 20;
        //Start
        for (String s : str.split("\\{"))
            if (s.contains("}")) {
                boolean modded = false;
                String[] mods = s.substring(0, s.indexOf("}")).replaceFirst("}", "").split(",");
                for (String st : mods)
                    if (st.contains("in:")) {
                        in = getVal(st.replace("in:", "").trim());
                        modded = true;
                    } else if (st.contains("out:")) {
                        out = getVal(st.replace("out:", "").trim());
                        modded = true;
                    } else if (st.contains("stay:")) {
                        stay = getVal(st.replace("stay:", "").trim());
                        modded = true;
                    }
                if (modded)
                    str = str.replace("{" + s.substring(0, s.indexOf("}")) + "}", "");
            }
        String[] split = str.split("/n");
        title = split[0];
        if (split.length > 1)
            sub = split[1];
        if (!all)
            try {
                p.sendTitle(title, sub, in, stay, out);
            } catch (NoSuchMethodError e) {
                p.sendTitle(title, sub);
            }
        else {
            for (Player plr : Bukkit.getOnlinePlayers())
                try {
                    plr.sendTitle(title, sub, in, stay, out);
                } catch (Exception e) {
                    plr.sendTitle(title, sub);
                }
        }
    }

    private void tellraw(Player p, String msg, boolean all) {
        if (TellRaw.getInstance() == null)
            new TellRaw();
        if (!all)
            TellRaw.getInstance().sendMsg(p, msg.trim());
        else
            TellRaw.getInstance().sendAll(msg.trim());
    }

    private void actionbar(Player p, String msg, boolean all) {
        if (ActionBar.getInstance() == null)
            new ActionBar();
        if (!all)
            ActionBar.getInstance().sendMsg(p, msg.trim());
        else
            ActionBar.getInstance().sendAll(msg.trim());
    }

    private int getVal(String s) {
        try {
            return Integer.valueOf(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    //Register Bungee protocol
    private void register() {
        Bukkit.getServer().getMessenger().registerOutgoingPluginChannel(Main.getInstance(), "BungeeCord");
    }
}
