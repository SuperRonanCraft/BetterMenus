package net.minecentral.bettermenus.menu;

import org.bukkit.Server;
import net.kyori.adventure.text.minimessage.MiniMessage;

public final class MenuRenderer {
    private final Server server;
    private final ItemFactory items;
    public MenuRenderer(Server server, ItemFactory items) { this.server = server; this.items = items; }
    public void render(MenuSession session) {
        var menu = session.menu();
        var inventory = server.createInventory(session, menu.size(), MiniMessage.miniMessage().deserialize(menu.title()));
        session.inventory(inventory);
        for (var item : menu.items().values()) {
            var stack = items.create(item);
            for (int slot : item.slots()) inventory.setItem(slot, stack.clone());
        }
    }
}
