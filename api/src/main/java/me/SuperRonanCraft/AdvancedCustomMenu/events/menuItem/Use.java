package me.SuperRonanCraft.AdvancedCustomMenu.events.menuItem;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.MenuItem;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.PlayerInventory;

public class Use implements Listener {

    public Use() {
        Bukkit.getPluginManager().registerEvents(this, Main.getInstance());
    }

    @EventHandler
    @SuppressWarnings("unused")
    private void playerUseEvent(PlayerInteractEvent e) {
        if (e.getItem() != null)
            for (MenuItem mItem : Main.getInstance().getListener().getItemsCheck())
                if (mItem.isPlayerMenuItem(e.getItem(), e.getPlayer())) {
                    if (mItem.getInv().allowOpen(e.getPlayer())) {
                        Inventory inv = Main.getInstance().getPlayerInfo().getInv(e.getPlayer());
                        if (inv == null || !inv.getType().equals(e.getPlayer().getOpenInventory().getType())) {
                            //System.out.println(e.getPlayer().getOpenInventory().getType());
                            mItem.getInv().createMenu(e.getPlayer());
                            e.setCancelled(true);
                        }
                    } else if (mItem.getNoPermMsg() != null && !mItem.getNoPermMsg().isEmpty()) {
                        List<String> list = mItem.getNoPermMsg();
                        for (int i = 0; i < list.size(); i++)
                            list.set(i, Main.getInstance().getText().colorPre(e.getPlayer(), list.get(i)));
                        if (!list.get(0).equals("") && list.size() != 1 || list.size() > 1)
                            Main.getInstance().getText().sms(e.getPlayer(), list);
                        //e.getPlayer().sendMessage(list.toArray(new String[0]));
                    } else
                        Main.getInstance().getText().getNoPermission(e.getPlayer());
                    break;
                }
    }
}
