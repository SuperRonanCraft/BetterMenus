package me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.createitem;

import me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.list.click.ClickHandler;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.ACMPluginMenu;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;

public interface INVCreate {

    void load(String path, ACMPluginMenu pl);

    void createMenu(Player p);

    void clickEvent(InventoryClickEvent e);
}
