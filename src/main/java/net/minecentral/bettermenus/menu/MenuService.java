package net.minecentral.bettermenus.menu;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import net.minecentral.bettermenus.platform.MenuScheduler;
import net.minecentral.bettermenus.config.Messages;
import org.bukkit.Server;
import org.bukkit.entity.Player;

public final class MenuService {
    private final MenuRegistry registry;
    private final MenuRenderer renderer;
    private final Messages messages;
    private final Server server;
    private final MenuScheduler scheduler;
    private final Map<UUID, MenuSession> sessions = new ConcurrentHashMap<>();
    private final Set<UUID> opening = ConcurrentHashMap.newKeySet();
    public MenuService(MenuRegistry registry, MenuRenderer renderer, Messages messages, Server server, MenuScheduler scheduler) {
        this.registry = registry; this.renderer = renderer; this.messages = messages; this.server = server; this.scheduler = scheduler;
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
            // A reload may have published while this region was rendering/opening.
            if (registry.get(id) != menu) {
                close(player, session);
                return false;
            }
            return true;
        } finally { opening.remove(player.getUniqueId()); }
    }
    public static boolean allowed(Player player, String permission) { return permission.isEmpty() || player.hasPermission(permission); }
    public boolean active(Player player, MenuSession session) {
        return registry.get(session.menu().id()) == session.menu() && player.isOnline() && session.playerId().equals(player.getUniqueId())
                && sessions.get(player.getUniqueId()) == session && player.getOpenInventory().getTopInventory() == session.getInventory();
    }
    public void closed(MenuSession session) { sessions.remove(session.playerId(), session); }
    public void quit(UUID playerId) { sessions.remove(playerId); }
    /** Called after publishing a reload. Never reads another region's inventory. */
    public void closeStale() {
        for (var session : List.copyOf(sessions.values())) {
            if (registry.get(session.menu().id()) == session.menu()) continue;
            Player player = server.getPlayer(session.playerId());
            if (player != null) scheduler.nextTick(player, () -> close(player, session));
            else sessions.remove(session.playerId(), session);
        }
    }
    private void close(Player player, MenuSession session) {
        if (player.getOpenInventory().getTopInventory() == session.getInventory()) player.closeInventory();
        sessions.remove(session.playerId(), session);
    }
    /** Normal server stop disconnects Folia players before plugin disable. No tasks can be queued here. */
    public void shutdown() {
        for (var session : List.copyOf(sessions.values())) {
            Player player = server.getPlayer(session.playerId());
            if (player != null && server.isOwnedByCurrentRegion(player)) close(player, session);
        }
        sessions.clear();
        opening.clear();
    }
}
