package net.minecentral.bettermenus.action;

import net.kyori.adventure.text.minimessage.MiniMessage;
import net.minecentral.bettermenus.model.MenuDefinition.ActionDefinition;

public final class BuiltinActions {
    private BuiltinActions() {}
    public static ActionRegistry<ActionContext> create() {
        var registry = new ActionRegistry<ActionContext>();
        registry.register("message", BuiltinActions::nonempty, (c, a) -> {
            c.player().sendMessage(MiniMessage.miniMessage().deserialize(a.value())); return true;
        });
        registry.register("player-command", a -> {
            nonempty(a);
            if (a.value().startsWith("/") || a.value().chars().anyMatch(Character::isISOControl))
                throw new IllegalArgumentException("value: use a command without slash or control characters");
        }, (c, a) -> c.player().performCommand(a.value()));
        registry.register("open-menu", a -> {
            if (!a.value().matches("[a-z0-9][a-z0-9_-]*")) throw new IllegalArgumentException("value: expected menu identifier");
        }, (c, a) -> { c.menus().open(c.player(), a.value()); return false; });
        registry.register("close-menu", a -> {
            if (!a.value().isEmpty()) throw new IllegalArgumentException("value: close-menu takes no value");
        }, (c, a) -> { c.player().closeInventory(); return false; });
        return registry;
    }
    private static void nonempty(ActionDefinition action) {
        if (action.value().isBlank()) throw new IllegalArgumentException("value: must not be blank");
    }
}
