package net.minecentral.bettermenus;

import java.util.Map;
import net.minecentral.bettermenus.command.HelpCommand;
import net.minecentral.bettermenus.config.Messages;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HelpCommandTest {
    @Test void helpOnlyIncludesPermittedCommands() {
        var sender = mock(CommandSender.class); var messages = mock(Messages.class);
        when(sender.hasPermission("bettermenus.use")).thenReturn(true);
        when(sender.hasPermission("bettermenus.open")).thenReturn(true);
        new HelpCommand(messages).execute(sender, "bm");
        var order = inOrder(messages);
        order.verify(messages).sendCommand(sender, "Help.Prefix", "bm");
        order.verify(messages).sendCommand(sender, "Help.Main", "bm");
        order.verify(messages).sendCommand(sender, "Help.Help", "bm");
        order.verify(messages).sendCommand(sender, "Help.Open", "bm");
        verifyNoMoreInteractions(messages);
    }
    @Test void adminSeesSeparateOtherPlayerEntry() {
        var sender = mock(CommandSender.class); var messages = mock(Messages.class);
        when(sender.hasPermission(anyString())).thenReturn(true);
        new HelpCommand(messages).execute(sender, "bettermenus");
        for (String key : new String[]{"Prefix", "Main", "Help", "List", "Open", "OpenOthers", "Reload"})
            verify(messages).sendCommand(sender, "Help." + key, "bettermenus");
    }
    @Test void commandTextSupportsColorsLiteralArgumentsAndSafeAliasSubstitution() {
        var sender = mock(CommandSender.class); var messages = new Messages();
        messages.replace(Map.of("Usage.Open", "&c/%command% open <menu> [player]"));
        messages.sendCommand(sender, "Usage.Open", "bm");
        var component = ArgumentCaptor.forClass(Component.class);
        verify(sender).sendMessage(component.capture());
        assertEquals("/bm open <menu> [player]", PlainTextComponentSerializer.plainText().serialize(component.getValue()));
        assertEquals(NamedTextColor.RED, component.getValue().color());
    }
}
