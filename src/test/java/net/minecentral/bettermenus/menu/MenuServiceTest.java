package net.minecentral.bettermenus.menu;

import java.util.*;
import net.minecentral.bettermenus.config.Messages;
import net.minecentral.bettermenus.menu.*;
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
    Server server; InventoryView view;
    @BeforeEach void setup() {
        registry = new MenuRegistry(); renderer = mock(MenuRenderer.class); server = mock(Server.class);
        player = mock(Player.class); view = mock(InventoryView.class);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID()); when(player.isOnline()).thenReturn(true);
        when(player.getOpenInventory()).thenReturn(view); when(player.hasPermission("test.access")).thenReturn(true);
        when(view.getTopInventory()).thenAnswer(i -> opened);
        doAnswer(i -> { MenuSession s = i.getArgument(0); s.inventory(mock(Inventory.class)); return null; }).when(renderer).render(any());
        when(player.openInventory(any(Inventory.class))).thenAnswer(i -> { opened = i.getArgument(0); return view; });
        registry.replace(Map.of("test", new MenuDefinition(1, "test", "Test", 9, "test.access", Map.of())));
        service = new MenuService(registry, renderer, new Messages(), server);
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
        service.closeAll(); verify(player).closeInventory(); assertFalse(service.active(player, capture.getValue()));
    }
}
