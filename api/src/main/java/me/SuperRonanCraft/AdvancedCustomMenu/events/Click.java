package me.SuperRonanCraft.AdvancedCustomMenu.events;

import me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.ACM_INVENTORY_TYPE;
import me.SuperRonanCraft.AdvancedCustomMenu.references.info.LoadMenus;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.references.info.PlayerInfo;

public class Click {

    public void click(InventoryClickEvent e) {
        if (!validClick(e))
            return;
        e.setCancelled(true);
        handler(e);
    }

    private void handler(InventoryClickEvent e) {
        try {
            PlayerInfo pInfo = Main.getInstance().getPlayerInfo();
            Player p = (Player) e.getWhoClicked();
            ACM_INVENTORY_TYPE _type = Main.getInstance().getPlayerInfo().getInvType((Player) e.getWhoClicked());
            LoadMenus menu = Main.getInstance().getInvs();
            switch (_type) {
                case LOADED:
                    menu.getMenu(pInfo.getMenu(p)).getItemHandler(pInfo.getSlotCmd(p, e.getSlot())).click(e);
                    break;
                case PLUGIN:
                    menu.getPluginMenu(pInfo.getPluginMenu(p)).clickEvent(e);
                    break;
            }
        } catch (NullPointerException ex) {
            //ex.printStackTrace();
        }
    }

    private boolean validClick(InventoryClickEvent e) {
        //Not a player, or Not our inventory
        if (!(e.getWhoClicked() instanceof Player) || e.isCancelled())
            return false;
        // Item is clicked
        else if (e.getCurrentItem() == null || e.getCurrentItem().getType().equals(Material.AIR))
            return false;
        else if (e.getWhoClicked() instanceof Player) {
            // Clicks the inventory
            if (!e.getInventory().equals(Main.getInstance().getPlayerInfo().getInv((Player) e.getWhoClicked())))
                return false;
            // Clicks their own inventory
            else if (!e.getClickedInventory().equals(Main.getInstance().getPlayerInfo().getInv((Player) e
                    .getWhoClicked()))) {
                e.setCancelled(true);
                return false;
            }
        }
        return true;
    }
}
