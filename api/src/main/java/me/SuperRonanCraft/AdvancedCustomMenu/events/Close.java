package me.SuperRonanCraft.AdvancedCustomMenu.events;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.ACM_INVENTORY_TYPE;
import me.SuperRonanCraft.AdvancedCustomMenu.references.info.LoadMenus;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;

public class Close {

    void close(InventoryCloseEvent e) {
        Player p = (Player) e.getPlayer();
        if (Main.getInstance().getPlayerInfo().getAllTimers(p) != null)
            if (e.getInventory().equals(Main.getInstance().getPlayerInfo().getInv(p)))
                Main.getInstance().getPlayerInfo().stopPlayerTimers(p);
        if (Main.getInstance().getPlayerInfo().getInvType(p) == ACM_INVENTORY_TYPE.PLUGIN) {
            LoadMenus menu = Main.getInstance().getInvs();
            menu.getPluginMenu(Main.getInstance().getPlayerInfo().getPluginMenu(p)).closeEvent(e);
        }
        //Main.getInstance().getPlayerInfo().clear(p);
    }
}
