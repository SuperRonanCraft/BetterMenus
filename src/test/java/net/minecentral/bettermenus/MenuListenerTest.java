package net.minecentral.bettermenus;

import java.util.*;
import java.util.logging.Logger;
import net.minecentral.bettermenus.action.*;
import net.minecentral.bettermenus.config.Messages;
import net.minecentral.bettermenus.menu.*;
import net.minecentral.bettermenus.model.MenuDefinition;
import net.minecentral.bettermenus.model.MenuDefinition.*;
import net.minecentral.bettermenus.platform.MenuScheduler;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.*;
import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MenuListenerTest {
    MenuService menus; MenuScheduler scheduler; Player player; MenuSession session;
    Inventory inventory; InventoryView view; MenuListener listener; List<String> executed;
    @BeforeEach void setup() {
        menus = mock(MenuService.class); scheduler = mock(MenuScheduler.class); player = mock(Player.class);
        inventory = mock(Inventory.class); view = mock(InventoryView.class);
        var actions = new ActionRegistry<ActionContext>(); executed = new ArrayList<>();
        actions.register("record", a -> {}, (c, a) -> { executed.add(a.value()); return true; });
        var item = new ItemDefinition("button", List.of(0), "STONE", 1, "", List.of(), Map.of("left", List.of(
                new ActionDefinition("record", "first", ""), new ActionDefinition("record", "second", "action.allowed"))));
        session = new MenuSession(UUID.randomUUID(), new MenuDefinition(1, "test", "Test", 9, "menu.allowed", Map.of("button", item)));
        when(inventory.getHolder()).thenReturn(session); when(view.getTopInventory()).thenReturn(inventory);
        when(menus.active(player, session)).thenReturn(true);
        when(player.hasPermission(anyString())).thenReturn(true);
        listener = new MenuListener(menus, scheduler, actions, new Messages(), Logger.getAnonymousLogger());
    }
    InventoryClickEvent click(int rawSlot, ClickType type) {
        var event = mock(InventoryClickEvent.class);
        when(event.getView()).thenReturn(view); when(event.getWhoClicked()).thenReturn(player);
        when(event.getRawSlot()).thenReturn(rawSlot); when(event.getClick()).thenReturn(type);
        return event;
    }
    Runnable queued() {
        var capture = ArgumentCaptor.forClass(Runnable.class);
        verify(scheduler).nextTick(eq(player), capture.capture()); return capture.getValue();
    }
    @Test void cancelsEveryClickIncludingEmptyBottomOutsideAndSwaps() {
        for (ClickType type : ClickType.values()) for (int slot : new int[]{-999, 1, 9, 35}) {
            var event = click(slot, type); listener.click(event); verify(event).setCancelled(true);
        }
        verifyNoInteractions(scheduler);
    }
    @Test void cancelsDrag() {
        var event = mock(InventoryDragEvent.class); when(event.getView()).thenReturn(view);
        listener.drag(event); verify(event).setCancelled(true);
    }
    @Test void leavesUnownedInventoriesAlone() {
        when(inventory.getHolder()).thenReturn(null);
        var event = click(0, ClickType.LEFT); listener.click(event); verify(event, never()).setCancelled(anyBoolean());
    }
    @Test void executesOrderedActionsOnceOnNextTick() {
        listener.click(click(0, ClickType.LEFT)); listener.click(click(0, ClickType.LEFT));
        assertTrue(executed.isEmpty()); queued().run(); assertEquals(List.of("first", "second"), executed);
    }
    @Test void rejectsStaleSessionBeforeExecution() {
        listener.click(click(0, ClickType.LEFT)); when(menus.active(player, session)).thenReturn(false);
        queued().run(); assertTrue(executed.isEmpty());
    }
    @Test void rechecksActionPermission() {
        listener.click(click(0, ClickType.LEFT)); when(player.hasPermission("action.allowed")).thenReturn(false);
        queued().run(); assertEquals(List.of("first"), executed);
    }
    @Test void rechecksMenuPermission() {
        listener.click(click(0, ClickType.LEFT)); when(player.hasPermission("menu.allowed")).thenReturn(false);
        queued().run(); assertTrue(executed.isEmpty());
    }
    @Test void stopsAfterSessionChanges() {
        listener.click(click(0, ClickType.LEFT)); when(menus.active(player, session)).thenReturn(true, false);
        queued().run(); assertEquals(List.of("first"), executed);
    }
    @Test void ignoresPreviouslyCancelledClicks() {
        var event = click(0, ClickType.LEFT); when(event.isCancelled()).thenReturn(true);
        listener.click(event); verifyNoInteractions(scheduler);
    }
}
