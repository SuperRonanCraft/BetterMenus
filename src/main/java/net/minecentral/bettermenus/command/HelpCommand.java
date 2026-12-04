package net.minecentral.bettermenus.command;

import net.minecentral.bettermenus.config.Messages;
import org.bukkit.command.CommandSender;

/** Mirrors BetterRTP: header, base command and permitted subcommand entries. */
public final class HelpCommand {
    private final Messages messages;
    public HelpCommand(Messages messages) { this.messages = messages; }
    public void execute(CommandSender sender, String label) {
        messages.sendCommand(sender, "Help.Prefix", label);
        messages.sendCommand(sender, "Help.Main", label);
        for (var type : MenuCommandType.values()) {
            if (!sender.hasPermission(type.permission())) continue;
            messages.sendCommand(sender, "Help." + type.languageKey(), label);
            if (type == MenuCommandType.OPEN && sender.hasPermission("bettermenus.open.others"))
                messages.sendCommand(sender, "Help.OpenOthers", label);
        }
    }
}
