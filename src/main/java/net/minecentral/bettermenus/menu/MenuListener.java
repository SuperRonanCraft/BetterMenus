package net.minecentral.bettermenus.menu;

import java.util.List;
import java.util.logging.Logger;
import net.minecentral.bettermenus.action.*;
import net.minecentral.bettermenus.config.Messages;
import net.minecentral.bettermenus.platform.MenuScheduler;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerQuitEvent;

public final class MenuListener implements Listener {
    private final MenuService menus;
    private final MenuScheduler scheduler;
    private final ActionRegistry<ActionContext> actions;
    private final Messages messages;
    private final Logger logger;
    public MenuListener(MenuService menus, MenuScheduler scheduler, ActionRegistry<ActionContext> actions, Messages messages, Logger logger) {
        this.menus = menus; this.scheduler = scheduler; this.actions = actions; this.messages = messages; this.logger = logger;
    }
    @EventHandler(priority = EventPriority.HIGHEST)
    public void click(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof MenuSession session)) return;
        boolean alreadyCancelled = event.isCancelled();
        event.setCancelled(true); // Includes bottom, empty/outside slots, number keys, offhand and double-click.
        if (alreadyCancelled || !(event.getWhoClicked() instanceof Player player) || !menus.active(player, session)) return;
        if (event.getRawSlot() < 0 || event.getRawSlot() >= session.menu().size()) return;
        String click = switch (event.getClick()) {
            case LEFT -> "left"; case RIGHT -> "right";
            case SHIFT_LEFT -> "shift-left"; case SHIFT_RIGHT -> "shift-right";
            default -> "";
        };
        var item = session.menu().items().values().stream().filter(i -> i.slots().contains(event.getRawSlot())).findFirst().orElse(null);
        if (item == null) return;
        var sequence = item.actions().getOrDefault(click, List.of());
        if (sequence.isEmpty() || !session.queue()) return;
        scheduler.nextTick(player, () -> {
            try {
                for (var action : sequence) {
                    if (!menus.active(player, session)) break;
                    if (!MenuService.allowed(player, session.menu().permission()) || !MenuService.allowed(player, action.permission())) {
                        messages.send(player, "no-permission"); break;
                    }
                    if (!actions.execute(new ActionContext(player, menus), action)) break;
                }
            } catch (RuntimeException e) {
                logger.warning("Action failed in menu " + session.menu().id() + ", item " + item.id() + ": " + e.getMessage());
                messages.send(player, "action-failed");
            } finally { session.completed(); }
        });
    }
    @EventHandler(priority = EventPriority.HIGHEST)
    public void drag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof MenuSession) event.setCancelled(true);
    }
    @EventHandler
    public void close(InventoryCloseEvent event) {
        if (event.getInventory().getHolder() instanceof MenuSession session) menus.closed(session);
    }
    @EventHandler
    public void quit(PlayerQuitEvent event) { menus.quit(event.getPlayer().getUniqueId()); }
}
