package net.minecentral.bettermenus;

import java.util.*;
import java.util.function.BooleanSupplier;
import net.minecentral.bettermenus.command.BetterMenusCommand;
import net.minecentral.bettermenus.config.Messages;
import net.minecentral.bettermenus.menu.*;
import net.minecentral.bettermenus.model.MenuDefinition;
import org.bukkit.Server;
import org.bukkit.command.Command;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommandTest {
    Server server; Player sender; MenuService menus; BooleanSupplier reload;
    BetterMenusCommand command; Command metadata;
    @BeforeEach void setup() {
        server = mock(Server.class); sender = mock(Player.class); menus = mock(MenuService.class);
        reload = mock(BooleanSupplier.class); metadata = mock(Command.class);
        var registry = new MenuRegistry(); registry.replace(Map.of("test", new MenuDefinition(1, "test", "Test", 9, "test.access", Map.of())));
        command = new BetterMenusCommand(server, registry, menus, new Messages(), reload);
    }
    void run(String... args) { command.onCommand(sender, metadata, "bm", args); }
    @Test void reloadRequiresItsOwnPermission() {
        when(sender.hasPermission("bettermenus.use")).thenReturn(true); run("reload"); verifyNoInteractions(reload);
        when(sender.hasPermission("bettermenus.reload")).thenReturn(true); run("reload"); verify(reload).getAsBoolean();
    }
    @Test void openingOthersRequiresAdditionalPermission() {
        when(sender.hasPermission("bettermenus.open")).thenReturn(true);
        run("open", "test", "Other"); verifyNoInteractions(menus);
        when(sender.hasPermission("bettermenus.open.others")).thenReturn(true);
        var other = mock(Player.class); when(server.getPlayerExact("Other")).thenReturn(other);
        run("open", "test", "Other"); verify(menus).open(other, "test");
    }
    @Test void selfOpenUsesSender() {
        when(sender.hasPermission("bettermenus.open")).thenReturn(true); run("open", "test"); verify(menus).open(sender, "test");
    }
    @Test void tabCompletionHidesUnauthorizedCommandsAndMenus() {
        assertTrue(command.onTabComplete(sender, metadata, "bm", new String[]{""}).isEmpty());
        when(sender.hasPermission("bettermenus.open")).thenReturn(true);
        assertEquals(List.of("open"), command.onTabComplete(sender, metadata, "bm", new String[]{""}));
        assertTrue(command.onTabComplete(sender, metadata, "bm", new String[]{"open", ""}).isEmpty());
        when(sender.hasPermission("test.access")).thenReturn(true);
        assertEquals(List.of("test"), command.onTabComplete(sender, metadata, "bm", new String[]{"open", "t"}));
    }
}
