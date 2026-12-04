package net.minecentral.bettermenus;

import java.util.*;
import java.util.function.BooleanSupplier;
import net.minecentral.bettermenus.command.BetterMenusCommand;
import net.minecentral.bettermenus.config.Messages;
import net.minecentral.bettermenus.menu.*;
import net.minecentral.bettermenus.platform.MenuScheduler;
import net.minecentral.bettermenus.model.MenuDefinition;
import org.bukkit.Server;
import org.bukkit.command.Command;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommandTest {
    Server server; Player sender; MenuService menus; BooleanSupplier reload;
    BetterMenusCommand command; Command metadata; MenuScheduler scheduler; Messages messages;
    @BeforeEach void setup() {
        server = mock(Server.class); sender = mock(Player.class); menus = mock(MenuService.class);
        reload = mock(BooleanSupplier.class); metadata = mock(Command.class);
        var registry = new MenuRegistry(); registry.replace(Map.of("test", new MenuDefinition(1, "test", "Test", 9, "test.access", Map.of())));
        scheduler = mock(MenuScheduler.class);
        messages = mock(Messages.class);
        command = new BetterMenusCommand(server, registry, menus, messages, reload, scheduler);
    }
    void run(String... args) { command.onCommand(sender, metadata, "bm", args); }
    @Test void editorCommandsRequirePermissionAndValidateArguments() {
        @SuppressWarnings("unchecked") var editor = (java.util.function.BiConsumer<org.bukkit.command.CommandSender, String>) mock(java.util.function.BiConsumer.class);
        command = new BetterMenusCommand(server, new MenuRegistry(), menus, messages, reload, scheduler, editor);
        run("editor"); run("editorsync", "abcdefgh"); verifyNoInteractions(editor);
        when(sender.hasPermission("bettermenus.editor")).thenReturn(true);
        run("editor", "extra"); run("editorsync"); verifyNoInteractions(editor);
        verify(messages).sendCommand(sender, "Usage.Editor", "bm");
        verify(messages).sendCommand(sender, "Usage.EditorSync", "bm");
        run("editor"); verify(editor).accept(sender, null);
        run("editorsync", "abcdefgh"); verify(editor).accept(sender, "abcdefgh");
        assertEquals(List.of("editor", "editorsync"), command.onTabComplete(sender, metadata, "bm", new String[]{"edit"}));
    }
    @Test void reloadRequiresItsOwnPermission() {
        when(sender.hasPermission("bettermenus.use")).thenReturn(true); run("reload"); verifyNoInteractions(reload);
        when(sender.hasPermission("bettermenus.reload")).thenReturn(true); run("reload"); verify(reload).getAsBoolean();
    }
    @Test void openingOthersRequiresAdditionalPermission() {
        when(sender.hasPermission("bettermenus.open")).thenReturn(true);
        run("open", "test", "Other"); verifyNoInteractions(menus);
        when(sender.hasPermission("bettermenus.open.others")).thenReturn(true);
        var other = mock(Player.class); when(server.getPlayerExact("Other")).thenReturn(other);
        run("open", "test", "Other"); verifyNoInteractions(menus);
        var queued = org.mockito.ArgumentCaptor.forClass(Runnable.class);
        verify(scheduler).nextTick(eq(other), queued.capture()); queued.getValue().run();
        verify(menus).open(other, "test");
        verify(scheduler).nextTick(eq(sender), any());
    }
    @Test void selfOpenUsesSender() {
        when(sender.hasPermission("bettermenus.open")).thenReturn(true); run("open", "test");
        verifyNoInteractions(menus);
        var queued = org.mockito.ArgumentCaptor.forClass(Runnable.class);
        verify(scheduler).nextTick(eq(sender), queued.capture()); queued.getValue().run();
        verify(menus).open(sender, "test");
    }
    @Test void tabCompletionHidesUnauthorizedCommandsAndMenus() {
        assertTrue(command.onTabComplete(sender, metadata, "bm", new String[]{""}).isEmpty());
        when(sender.hasPermission("bettermenus.open")).thenReturn(true);
        assertEquals(List.of("open"), command.onTabComplete(sender, metadata, "bm", new String[]{""}));
        assertTrue(command.onTabComplete(sender, metadata, "bm", new String[]{"open", ""}).isEmpty());
        when(sender.hasPermission("test.access")).thenReturn(true);
        assertEquals(List.of("test"), command.onTabComplete(sender, metadata, "bm", new String[]{"open", "t"}));
    }

    @Test void rootAndHelpUseActualAlias() {
        when(sender.hasPermission("bettermenus.use")).thenReturn(true);
        run(); verify(messages).sendCommand(sender, "Help.Prefix", "bm");
        command.onCommand(sender, metadata, "bettermenus", new String[]{"help"});
        verify(messages).sendCommand(sender, "Help.Prefix", "bettermenus");
    }
    @Test void invalidArgumentsShowCommandSpecificUsage() {
        when(sender.hasPermission(anyString())).thenReturn(true);
        run("open"); verify(messages).sendCommand(sender, "Usage.OpenOthers", "bm");
        run("reload", "extra"); verify(messages).sendCommand(sender, "Usage.Reload", "bm");
        run("help", "extra"); verify(messages).sendCommand(sender, "Usage.Help", "bm");
        verifyNoInteractions(reload, menus);
    }
}
