package me.SuperRonanCraft.AdvancedCustomMenu.references.info.reflection;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class TitleReflection1_13_R1 implements Listener, TitleReflection {

	private boolean stop = false;
	private Player p;

	public TitleReflection1_13_R1(Player p) {
		this.p = p;
		Bukkit.getPluginManager().registerEvents(this, Main.getInstance());
	}

	@EventHandler
	public void close(InventoryCloseEvent e) {
		if (e.getPlayer().equals(p)) {
			stop = true;
			HandlerList.unregisterAll(this);
			e.getPlayer().closeInventory();
		}
	}

	public void update(Player p, String msg) throws NoClassDefFoundError {
		try {
			Object title = getNMSClass("IChatBaseComponent").getDeclaredClasses()[0].getMethod("a", String.class)
					.invoke(null, "{\"text\":\"" + msg + "\"}");
			Method m_Player_GetHandle = p.getClass().getMethod("getHandle");
			Object nms_EntityPlayer = m_Player_GetHandle.invoke(p);
			Field f_EntityPlayer_playerConnection = nms_EntityPlayer.getClass().getField("playerConnection");
			Object nms_PlayerConnection = f_EntityPlayer_playerConnection.get(nms_EntityPlayer);
			Field f_EntityPlayer_activeContainer = nms_EntityPlayer.getClass().getField("activeContainer");
			Object nms_Container = f_EntityPlayer_activeContainer.get(nms_EntityPlayer);
			Field fwindowId = nms_Container.getClass().getField("windowId");
			int windowId = fwindowId.getInt(nms_Container);
			Constructor<?> constructor = getNMSClass("PacketPlayOutOpenWindow").getConstructor(int.class, String.class,
					getNMSClass("IChatBaseComponent"), int.class);
			Object packet = constructor.newInstance(windowId, "minecraft:chest", title,
					p.getOpenInventory().getTopInventory().getSize());
			if (!stop) {
				sendPacket(nms_PlayerConnection, packet);
				p.updateInventory();
			}
		} catch (Exception e1) {
			/*EntityPlayer ep = ((CraftPlayer)p).getHandle();
			PacketPlayOutOpenWindow packet = new PacketPlayOutOpenWindow(ep.activeContainer.windowId, "minecraft:chest", new ChatMessage(msg), p.getOpenInventory().getTopInventory().getSize());
			ep.playerConnection.sendPacket(packet);
			ep.updateInventory(ep.activeContainer);*/
			//e1.printStackTrace();
			stop = true;
			HandlerList.unregisterAll(this);
			//p.closeInventory();
		}
	}

	private void sendPacket(Object connection, Object packet) {
		try {
			connection.getClass().getMethod("sendPacket", getNMSClass("Packet")).invoke(connection, packet);
		} catch (Exception e) {
			e.printStackTrace();
		}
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
