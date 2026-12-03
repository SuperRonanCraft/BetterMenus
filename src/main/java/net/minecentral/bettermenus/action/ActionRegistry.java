package net.minecentral.bettermenus.action;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecentral.bettermenus.model.MenuDefinition.ActionDefinition;

/** Generic registry keeps action validation and dispatch independent of Bukkit. */
public final class ActionRegistry<C> {
    public interface Handler<C> { boolean execute(C context, ActionDefinition action); }
    private record Entry<C>(Consumer<ActionDefinition> validator, Handler<C> handler) {}
    private final Map<String, Entry<C>> entries = new HashMap<>();
    public void register(String type, Consumer<ActionDefinition> validator, Handler<C> handler) {
        if (type == null || !type.matches("[a-z][a-z0-9-]*")) throw new IllegalArgumentException("Invalid action type");
        if (entries.putIfAbsent(type, new Entry<>(Objects.requireNonNull(validator), Objects.requireNonNull(handler))) != null)
            throw new IllegalArgumentException("Duplicate action type: " + type);
    }
    public void validate(ActionDefinition action) { entry(action.type()).validator().accept(action); }
    public boolean execute(C context, ActionDefinition action) { return entry(action.type()).handler().execute(context, action); }
    private Entry<C> entry(String type) {
        var entry = entries.get(type);
        if (entry == null) throw new IllegalArgumentException("Unknown action type: " + type);
        return entry;
    }
}
