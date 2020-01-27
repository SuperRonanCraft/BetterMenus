package me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.list.click;

import org.bukkit.event.inventory.InventoryClickEvent;

public interface ClickHandler {

    /**
     * @param event
     *         {@link InventoryClickEvent}
     **/
    void execute(InventoryClickEvent event);
}
