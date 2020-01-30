package me.SuperRonanCraft.AdvancedCustomMenu.references.info.reflection;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryCloseEvent;

public interface TitleReflection {

	@EventHandler
	void close(InventoryCloseEvent e);

	void sendTitle(Player p, String msg) throws NoClassDefFoundError;
}
