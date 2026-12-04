package net.minecentral.bettermenus.command;

import java.util.*;
import java.util.function.BooleanSupplier;
import net.minecentral.bettermenus.config.Messages;
import net.minecentral.bettermenus.menu.*;
import net.minecentral.bettermenus.platform.MenuScheduler;
import org.bukkit.Server;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

public final class BetterMenusCommand implements TabExecutor {
    private final java.util.function.BiConsumer<CommandSender, String> editor;
    private final HelpCommand help;
    private final Server server;
    private final MenuRegistry registry;
    private final MenuService menus;
    private final Messages messages;
    private final BooleanSupplier reload;
    private final MenuScheduler scheduler;
    public BetterMenusCommand(Server server, MenuRegistry registry, MenuService menus, Messages messages, BooleanSupplier reload, MenuScheduler scheduler) {
        this(server, registry, menus, messages, reload, scheduler, (sender, token) -> {});
    }
    public BetterMenusCommand(Server server, MenuRegistry registry, MenuService menus, Messages messages, BooleanSupplier reload, MenuScheduler scheduler, java.util.function.BiConsumer<CommandSender, String> editor) {
        this.editor = editor;
        this.help = new HelpCommand(messages);
        this.server = server; this.registry = registry; this.menus = menus; this.messages = messages; this.reload = reload; this.scheduler = scheduler;
    }
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String sub = args.length == 0 ? "help" : args[0].toLowerCase(Locale.ROOT);
        String permission = permission(sub);
        if (!sender.hasPermission(permission)) { messages.send(sender, "no-permission"); return true; }
        switch (sub) {
            case "help" -> {
                if (args.length > 1) usage(sender, label, "Help");
                else help.execute(sender, label);
            }
            case "editor" -> {
                if (args.length != 1) usage(sender, label, "Editor");
                else editor.accept(sender, null);
            }
            case "editorsync" -> {
                if (args.length != 2) usage(sender, label, "EditorSync");
                else editor.accept(sender, args[1]);
            }
            case "list" -> {
                if (args.length != 1) { usage(sender, label, "List"); break; }
                messages.send(sender, "list", String.join(", ", available(sender)));
            }
            case "reload" -> {
                if (args.length != 1) { usage(sender, label, "Reload"); break; }
                messages.send(sender, reload.getAsBoolean() ? "reloaded" : "reload-failed");
            }
            case "open" -> {
                if (args.length < 2 || args.length > 3) { usage(sender, label, sender.hasPermission("bettermenus.open.others") ? "OpenOthers" : "Open"); break; }
                Player target;
                if (args.length == 3) {
                    if (!sender.hasPermission("bettermenus.open.others")) { messages.send(sender, "no-permission"); break; }
                    target = server.getPlayerExact(args[2]);
                    if (target == null) { messages.send(sender, "player-not-found"); break; }
                } else if (sender instanceof Player player) target = player;
                else { messages.send(sender, "player-only"); break; }
                if (registry.get(args[1]) == null) { messages.send(sender, "unknown-menu"); break; }
                String menuId = args[1];
                scheduler.nextTick(target, () -> {
                    boolean opened = menus.open(target, menuId);
                    Runnable reply = () -> messages.send(sender, opened ? "opened" : "open-failed", menuId);
                    if (sender instanceof Player requester && requester != target) scheduler.nextTick(requester, reply);
                    else reply.run();
                });
            }
            default -> help.execute(sender, label);
        }
        return true;
    }
    private static String permission(String sub) {
        return MenuCommandType.find(sub).permission();
    }
    private void usage(CommandSender sender, String label, String key) {
        messages.sendCommand(sender, "Usage." + key, label);
    }
    private List<String> available(CommandSender sender) {
        return registry.all().values().stream().filter(m -> m.permission().isEmpty() || sender.hasPermission(m.permission())).map(m -> m.id()).sorted().toList();
    }
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        List<String> options = List.of();
        if (args.length == 1) options = Arrays.stream(MenuCommandType.values()).filter(t -> sender.hasPermission(t.permission())).map(MenuCommandType::command).toList();
        else if (args.length == 2 && args[0].equalsIgnoreCase("open") && sender.hasPermission("bettermenus.open")) options = available(sender);
        else if (args.length == 3 && args[0].equalsIgnoreCase("open") && sender.hasPermission("bettermenus.open") && sender.hasPermission("bettermenus.open.others")) options = server.getOnlinePlayers().stream().filter(p -> !(sender instanceof Player viewer) || viewer.canSee(p)).map(Player::getName).toList();
        String prefix = args.length == 0 ? "" : args[args.length - 1].toLowerCase(Locale.ROOT);
        return options.stream().filter(s -> s.toLowerCase(Locale.ROOT).startsWith(prefix)).sorted().toList();
    }
}
