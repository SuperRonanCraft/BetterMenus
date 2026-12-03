package net.minecentral.bettermenus;

import net.minecentral.bettermenus.action.*;
import net.minecentral.bettermenus.model.MenuDefinition.ActionDefinition;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ActionRegistryTest {
    @Test void extensionsRegisterValidateAndExecute() {
        var registry = new ActionRegistry<StringBuilder>();
        registry.register("custom", a -> { if (a.value().isEmpty()) throw new IllegalArgumentException(); },
                (context, action) -> { context.append(action.value()); return true; });
        var action = new ActionDefinition("custom", "ok", "");
        registry.validate(action);
        var context = new StringBuilder(); assertTrue(registry.execute(context, action)); assertEquals("ok", context.toString());
        assertThrows(IllegalArgumentException.class, () -> registry.register("custom", a -> {}, (c, a) -> true));
        assertThrows(IllegalArgumentException.class, () -> registry.validate(new ActionDefinition("missing", "", "")));
        assertThrows(IllegalArgumentException.class, () -> registry.validate(new ActionDefinition("custom", "", "")));
    }
    @Test void commandValidationRejectsControlCharactersAndSlash() {
        var registry = BuiltinActions.create();
        for (String value : new String[]{"/help", "help\nstop", "help\rstop", ""})
            assertThrows(IllegalArgumentException.class, () -> registry.validate(new ActionDefinition("player-command", value, "")));
        assertDoesNotThrow(() -> registry.validate(new ActionDefinition("player-command", "help", "")));
    }
}
