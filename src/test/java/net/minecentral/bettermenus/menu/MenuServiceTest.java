package net.minecentral.bettermenus.menu;

import java.util.*;
import net.minecentral.bettermenus.config.Messages;
import net.minecentral.bettermenus.platform.MenuScheduler;
import net.minecentral.bettermenus.model.MenuDefinition;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MenuServiceTest {
    MenuRegistry registry; MenuRenderer renderer; MenuService service; Player player;
    Inventory opened;
    Server server; InventoryView view; MenuScheduler scheduler;
    @BeforeEach void setup() {
        registry = new MenuRegistry(); renderer = mock(MenuRenderer.class); server = mock(Server.class);
        player = mock(Player.class); view = mock(InventoryView.class);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID()); when(player.isOnline()).thenReturn(true);
        when(player.getOpenInventory()).thenReturn(view); when(player.hasPermission("test.access")).thenReturn(true);
        when(view.getTopInventory()).thenAnswer(i -> opened);
        doAnswer(i -> { MenuSession s = i.getArgument(0); s.inventory(mock(Inventory.class)); return null; }).when(renderer).render(any());
        when(player.openInventory(any(Inventory.class))).thenAnswer(i -> { opened = i.getArgument(0); return view; });
        registry.replace(Map.of("test", new MenuDefinition(1, "test", "Test", 9, "test.access", Map.of())));
        scheduler = mock(MenuScheduler.class);
        service = new MenuService(registry, renderer, new Messages(), server, scheduler);
    }
    @Test void deniesAccessBeforeRendering() {
        when(player.hasPermission("test.access")).thenReturn(false);
        assertFalse(service.open(player, "test")); verifyNoInteractions(renderer);
    }
    @Test void cancelledInventoryOpenIsNotRegistered() {
        when(view.getTopInventory()).thenReturn(mock(Inventory.class));
        assertFalse(service.open(player, "test"));
    }
    @Test void rejectsReentrantOpening() {
        doAnswer(invocation -> { assertFalse(service.open(player, "test")); return null; }).when(renderer).render(any());
        service.open(player, "test"); verify(renderer, times(1)).render(any());
    }
    @Test void closesAndQuitsWithoutRemovingNewerSession() {
        // A late close event from an old inventory must not evict its replacement.
        assertTrue(service.open(player, "test"));
        var capture = org.mockito.ArgumentCaptor.forClass(MenuSession.class);
        verify(renderer).render(capture.capture()); var old = capture.getValue();
        assertTrue(service.active(player, old));
        assertTrue(service.open(player, "test")); service.closed(old);
        assertFalse(service.active(player, old));
        verify(renderer, times(2)).render(capture.capture()); var current = capture.getValue();
        assertTrue(service.active(player, current)); service.quit(player.getUniqueId());
        assertFalse(service.active(player, current));
    }
    @Test void shutdownClosesOwnedViewAndClearsState() {
        assertTrue(service.open(player, "test"));
        var capture = org.mockito.ArgumentCaptor.forClass(MenuSession.class); verify(renderer).render(capture.capture());
        when(server.getPlayer(player.getUniqueId())).thenReturn(player);
        when(server.isOwnedByCurrentRegion(player)).thenReturn(true);
        service.shutdown(); verify(player).closeInventory(); assertFalse(service.active(player, capture.getValue()));
    }

    @Test void reloadInvalidatesImmediatelyAndClosesOnOwnerThread() {
        assertTrue(service.open(player, "test"));
        var capture = org.mockito.ArgumentCaptor.forClass(MenuSession.class); verify(renderer).render(capture.capture());
        var previous = capture.getValue();
        when(server.getPlayer(player.getUniqueId())).thenReturn(player);
        registry.replace(Map.of());
        service.closeStale();
        assertFalse(service.active(player, previous));
        verify(player, never()).closeInventory();
        var queued = org.mockito.ArgumentCaptor.forClass(Runnable.class);
        verify(scheduler).nextTick(eq(player), queued.capture());
        queued.getValue().run();
        verify(player).closeInventory();
    }
    @Test void delayedReloadClosureDoesNotCloseNewerMenu() {
        assertTrue(service.open(player, "test"));
        when(server.getPlayer(player.getUniqueId())).thenReturn(player);
        registry.replace(Map.of("test", new MenuDefinition(1, "test", "New", 9, "", Map.of())));
        service.closeStale();
        var queued = org.mockito.ArgumentCaptor.forClass(Runnable.class);
        verify(scheduler).nextTick(eq(player), queued.capture());
        assertTrue(service.open(player, "test"));
        queued.getValue().run();
        verify(player, never()).closeInventory();
        var capture = org.mockito.ArgumentCaptor.forClass(MenuSession.class); verify(renderer, times(2)).render(capture.capture());
        assertTrue(service.active(player, capture.getValue()));
    }
    @Test void shutdownNeverTouchesForeignRegionInventoryOrSchedulesWork() {
        assertTrue(service.open(player, "test"));
        when(server.getPlayer(player.getUniqueId())).thenReturn(player);
        clearInvocations(player);
        service.shutdown();
        verify(player, never()).getOpenInventory();
        verify(player, never()).closeInventory();
        verifyNoInteractions(scheduler);
    }
    @Test void reloadDuringRenderingPreventsStaleOpen() {
        doAnswer(i -> {
            MenuSession session = i.getArgument(0); session.inventory(mock(Inventory.class));
            registry.replace(Map.of()); return null;
        }).when(renderer).render(any());
        assertFalse(service.open(player, "test"));
        verify(player).closeInventory();
    }
}
