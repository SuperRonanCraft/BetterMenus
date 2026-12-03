package net.minecentral.bettermenus.menu;

import java.util.*;
import net.minecentral.bettermenus.config.Messages;
import org.bukkit.Server;
import org.bukkit.entity.Player;

public final class MenuService {
    private final MenuRegistry registry;
    private final MenuRenderer renderer;
    private final Messages messages;
    private final Server server;
    private final Map<UUID, MenuSession> sessions = new HashMap<>();
    private final Set<UUID> opening = new HashSet<>();
    public MenuService(MenuRegistry registry, MenuRenderer renderer, Messages messages, Server server) {
        this.registry = registry; this.renderer = renderer; this.messages = messages; this.server = server;
    }
    public boolean open(Player player, String id) {
        var menu = registry.get(id);
        if (menu == null) { messages.send(player, "unknown-menu"); return false; }
        if (!allowed(player, menu.permission())) { messages.send(player, "no-permission"); return false; }
        if (!opening.add(player.getUniqueId())) return false;
        try {
            MenuSession session = new MenuSession(player.getUniqueId(), menu);
            renderer.render(session);
            player.openInventory(session.getInventory());
            if (player.getOpenInventory().getTopInventory() != session.getInventory()) return false;
            sessions.put(player.getUniqueId(), session);
            return true;
        } finally { opening.remove(player.getUniqueId()); }
    }
    public static boolean allowed(Player player, String permission) { return permission.isEmpty() || player.hasPermission(permission); }
    public boolean active(Player player, MenuSession session) {
        return player.isOnline() && session.playerId().equals(player.getUniqueId())
                && sessions.get(player.getUniqueId()) == session && player.getOpenInventory().getTopInventory() == session.getInventory();
    }
    public void closed(MenuSession session) { sessions.remove(session.playerId(), session); }
    public void quit(UUID playerId) { sessions.remove(playerId); }
    public void closeAll() {
        for (var session : List.copyOf(sessions.values())) {
            Player player = server.getPlayer(session.playerId());
            if (player != null && player.getOpenInventory().getTopInventory() == session.getInventory()) player.closeInventory();
        }
        sessions.clear();
    }
}
