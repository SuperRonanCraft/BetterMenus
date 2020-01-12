package me.SuperRonanCraft.AdvancedCustomMenu.events;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;

public class Close {

    void close(InventoryCloseEvent e) {
        Player p = (Player) e.getPlayer();
        if (Main.getInstance().getPlayerInfo().getAllTimers(p) != null)
            if (e.getInventory().equals(Main.getInstance().getPlayerInfo().getInv(p)))
                Main.getInstance().getPlayerInfo().stopPlayerTimers(p);
    }
}
