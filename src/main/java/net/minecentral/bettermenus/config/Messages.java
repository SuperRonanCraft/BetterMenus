package net.minecentral.bettermenus.config;

import java.util.Map;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;

public final class Messages {
    private volatile Map<String, String> messages = Map.of();
    public void replace(Map<String, String> messages) { this.messages = Map.copyOf(messages); }
    /** BetterRTP-style command text uses & colors and literal command syntax. */
    public void sendCommand(CommandSender sender, String key, String label) {
        var text = net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacyAmpersand()
                .deserialize(messages.getOrDefault(key, key));
        sender.sendMessage(text.replaceText(builder -> builder.matchLiteral("%command%")
                .replacement(net.kyori.adventure.text.Component.text(label))));
    }
    public void send(CommandSender sender, String key) { send(sender, key, ""); }
    public void send(CommandSender sender, String key, String value) {
        sender.sendMessage(MiniMessage.miniMessage().deserialize(messages.getOrDefault(key, key), Placeholder.unparsed("value", value)));
    }
}
