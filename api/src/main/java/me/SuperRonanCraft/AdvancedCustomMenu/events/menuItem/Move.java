package me.SuperRonanCraft.AdvancedCustomMenu.events.menuItem;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.MenuItem;
import org.bukkit.event.inventory.InventoryCreativeEvent;

public class Move implements Listener {

	public Move() {
		Bukkit.getPluginManager().registerEvents(this, Main.getInstance());
	}

	@EventHandler
	@SuppressWarnings("unused")
	private void blockClick(InventoryClickEvent e) {
		if(!(e instanceof InventoryCreativeEvent))
		    check(e);
	}

	@EventHandler
    @SuppressWarnings("unused")
	private void blockClickCre(InventoryCreativeEvent e) {
	    check(e);
    }

    private void check(InventoryClickEvent e) {
        if (e.getClickedInventory() != null)
            if (e.getClickedInventory().equals(e.getWhoClicked().getInventory()))
                for (MenuItem mItem : Main.getInstance().getListener().getItemsCheck())
					if (!mItem.getAllowMove() && mItem.isPlayerMenuItem(e.getCurrentItem(), (Player) e.getWhoClicked())) {
						e.setCancelled(true);
						break;
					}
    }
}
