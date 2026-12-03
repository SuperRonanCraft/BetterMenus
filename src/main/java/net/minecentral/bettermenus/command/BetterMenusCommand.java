package net.minecentral.bettermenus.command;

import java.util.*;
import java.util.function.BooleanSupplier;
import net.minecentral.bettermenus.config.Messages;
import net.minecentral.bettermenus.menu.*;
import org.bukkit.Server;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

public final class BetterMenusCommand implements TabExecutor {
    private final Server server;
    private final MenuRegistry registry;
    private final MenuService menus;
    private final Messages messages;
    private final BooleanSupplier reload;
    public BetterMenusCommand(Server server, MenuRegistry registry, MenuService menus, Messages messages, BooleanSupplier reload) {
        this.server = server; this.registry = registry; this.menus = menus; this.messages = messages; this.reload = reload;
    }
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String sub = args.length == 0 ? "help" : args[0].toLowerCase(Locale.ROOT);
        String permission = permission(sub);
        if (!sender.hasPermission(permission)) { messages.send(sender, "no-permission"); return true; }
        switch (sub) {
            case "help" -> messages.send(sender, "help");
            case "list" -> {
                if (args.length != 1) { messages.send(sender, "help"); break; }
                messages.send(sender, "list", String.join(", ", available(sender)));
            }
            case "reload" -> {
                if (args.length != 1) { messages.send(sender, "help"); break; }
                messages.send(sender, reload.getAsBoolean() ? "reloaded" : "reload-failed");
            }
            case "open" -> {
                if (args.length < 2 || args.length > 3) { messages.send(sender, "help"); break; }
                Player target;
                if (args.length == 3) {
                    if (!sender.hasPermission("bettermenus.open.others")) { messages.send(sender, "no-permission"); break; }
                    target = server.getPlayerExact(args[2]);
                    if (target == null) { messages.send(sender, "player-not-found"); break; }
                } else if (sender instanceof Player player) target = player;
                else { messages.send(sender, "player-only"); break; }
                if (registry.get(args[1]) == null) { messages.send(sender, "unknown-menu"); break; }
                if (menus.open(target, args[1])) messages.send(sender, "opened", args[1]);
                else messages.send(sender, "open-failed");
            }
            default -> messages.send(sender, "help");
        }
        return true;
    }
    private static String permission(String sub) {
        return switch (sub) { case "reload" -> "bettermenus.reload"; case "list" -> "bettermenus.list"; case "open" -> "bettermenus.open"; default -> "bettermenus.use"; };
    }
    private List<String> available(CommandSender sender) {
        return registry.all().values().stream().filter(m -> m.permission().isEmpty() || sender.hasPermission(m.permission())).map(m -> m.id()).sorted().toList();
    }
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        List<String> options = List.of();
        if (args.length == 1) options = List.of("help", "list", "open", "reload").stream().filter(s -> sender.hasPermission(permission(s))).toList();
        else if (args.length == 2 && args[0].equalsIgnoreCase("open") && sender.hasPermission("bettermenus.open")) options = available(sender);
        else if (args.length == 3 && args[0].equalsIgnoreCase("open") && sender.hasPermission("bettermenus.open") && sender.hasPermission("bettermenus.open.others")) options = server.getOnlinePlayers().stream().filter(p -> !(sender instanceof Player viewer) || viewer.canSee(p)).map(Player::getName).toList();
        String prefix = args.length == 0 ? "" : args[args.length - 1].toLowerCase(Locale.ROOT);
        return options.stream().filter(s -> s.toLowerCase(Locale.ROOT).startsWith(prefix)).sorted().toList();
    }
}
