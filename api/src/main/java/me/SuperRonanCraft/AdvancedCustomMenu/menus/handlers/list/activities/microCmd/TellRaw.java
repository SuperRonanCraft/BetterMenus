package me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.list.activities.microCmd;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class TellRaw {
    static TellRaw instance;

    public TellRaw() {
        this.instance = this;
    }

    public static TellRaw getInstance() {
        return instance;
    }

    public void sendMsg(Player p, String msg) {
        try {
            sendPacket(getPlayerConnection(p), getPacket(msg));
        } catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException |
                NoSuchMethodException | SecurityException | NoSuchFieldException | NoClassDefFoundError e) {
            e.printStackTrace();
        }
    }

    public void sendAll(String msg) {
        for (Player p : Bukkit.getOnlinePlayers())
            sendMsg(p, msg);
    }

    private Object getPacket(String msg) throws NoClassDefFoundError {
        try {
            Object title = getNMSClass("IChatBaseComponent").getDeclaredClasses()[0].getMethod("a", String.class)
                    .invoke(null, msg);
            Constructor<?> constructor = getNMSClass("PacketPlayOutChat").getConstructor(getNMSClass
                    ("IChatBaseComponent"));
            return constructor.newInstance(title);
        } catch (Exception e1) {
            e1.printStackTrace();
        }
        return null;
    }

    private void sendPacket(Object connection, Object packet) {
        try {
            connection.getClass().getMethod("sendPacket", getNMSClass("Packet")).invoke(connection, packet);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Object getPlayerConnection(Player player) throws IllegalAccessException, IllegalArgumentException,
                                                             InvocationTargetException, NoSuchMethodException,
                                                             SecurityException, NoSuchFieldException {
        Object handle = player.getClass().getMethod("getHandle").invoke(player);
        Object playerConnection = handle.getClass().getField("playerConnection").get(handle);
        return playerConnection;
    }

    private Class<?> getNMSClass(String name) {
        String version = Bukkit.getServer().getClass().getPackage().getName().split("\\.")[3];
        try {
            return Class.forName("net.minecraft.server." + version + "." + name);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }
}
