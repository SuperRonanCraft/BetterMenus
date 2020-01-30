package me.SuperRonanCraft.AdvancedCustomMenu.events.menuItem;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerDropItemEvent;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.MenuItem;

public class Drop implements Listener {
	public Drop() {
		Bukkit.getPluginManager().registerEvents(this, Main.getInstance());
	}

	@EventHandler
	@SuppressWarnings("unused")
	private void blockDrop(PlayerDropItemEvent e) {
		for (MenuItem mItem : Main.getInstance().getListener().getItemsCheck())
			if (!mItem.getAllowDrop() && mItem.isPlayerMenuItem(e.getItemDrop().getItemStack(), e.getPlayer())) {
				e.setCancelled(true);
				return;
			}
	}
}
