package me.SuperRonanCraft.AdvancedCustomMenu.events;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.MenuCmd;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import me.SuperRonanCraft.AdvancedCustomMenu.events.menuItem.Drop;
import me.SuperRonanCraft.AdvancedCustomMenu.events.menuItem.Move;
import me.SuperRonanCraft.AdvancedCustomMenu.events.menuItem.Use;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.MenuItem;
import org.bukkit.event.server.TabCompleteEvent;

public class Listener implements org.bukkit.event.Listener {
    private Close close = new Close();
    private Click click = new Click();
    private Leave leave = new Leave();
    // Menu-Item's or Updater
    private Join join = new Join();
    // Menu-Item's
    private Use use;
    private Move move;
    private Drop drop;
    private List<MenuItem> menuItemsCheck = new ArrayList<>(), menuItemsGive = new ArrayList<>();

    public void registerUpdater(boolean update) {
        join.setUpdater(update);
    }

    public void load() {
        menuItemsCheck.clear();
        menuItemsGive.clear();
    }

    @EventHandler
    @SuppressWarnings("unused")
    private void closeEvent(InventoryCloseEvent e) {
        close.close(e);
    }

    @EventHandler
    @SuppressWarnings("unused")
    private void clickEvent(InventoryClickEvent e) {
        click.click(e);
    }

    @EventHandler
    @SuppressWarnings("unused")
    private void onJoin(PlayerJoinEvent e) {
        join.onJoin(e);
    }

    @EventHandler
    @SuppressWarnings("unused")
    private void leaveEvent(PlayerQuitEvent e) {
        leave.leave(e);
    }

    public void addMenuItemCheck(MenuItem mItem) {
        if (use == null)
            use = new Use();
        if (!mItem.getAllowMove() && move == null)
            move = new Move();
        if (!mItem.getAllowDrop() && drop == null)
            drop = new Drop();
        menuItemsCheck.add(mItem);
    }

    public void addMenuItemGive(MenuItem mItem) {
        menuItemsGive.add(mItem);
    }

    public List<MenuItem> getItemsCheck() {
        return menuItemsCheck;
    }

    List<MenuItem> getItemsGive() {
        return menuItemsGive;
    }
}
