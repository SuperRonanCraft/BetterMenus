package net.minecentral.bettermenus.menu;

import java.util.UUID;
import net.minecentral.bettermenus.model.MenuDefinition;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public final class MenuSession implements InventoryHolder {
    private final UUID playerId;
    private final MenuDefinition menu;
    private Inventory inventory;
    private boolean pending;
    public MenuSession(UUID playerId, MenuDefinition menu) { this.playerId = playerId; this.menu = menu; }
    public UUID playerId() { return playerId; }
    public MenuDefinition menu() { return menu; }
    public Inventory getInventory() { return inventory; }
    void inventory(Inventory inventory) { this.inventory = inventory; }
    public boolean queue() { if (pending) return false; pending = true; return true; }
    public void completed() { pending = false; }
}
