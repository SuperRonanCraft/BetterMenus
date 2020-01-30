package me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;

public interface ACMPluginMenu {

    void load();

    void createMenu(Player p);

    void clickEvent(InventoryClickEvent e);

    void closeEvent(InventoryCloseEvent e);

    ACMPluginMenuMessages getMessages();
}
