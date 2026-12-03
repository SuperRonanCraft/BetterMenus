package net.minecentral.bettermenus.model;

import java.util.List;
import java.util.Map;

public record MenuDefinition(int schemaVersion, String id, String title, int size,
                             String permission, Map<String, ItemDefinition> items) {
    public MenuDefinition { items = Map.copyOf(items); }
    public record ItemDefinition(String id, List<Integer> slots, String material, int amount,
                                 String name, List<String> lore, Map<String, List<ActionDefinition>> actions) {
        public ItemDefinition {
            slots = List.copyOf(slots); lore = List.copyOf(lore);
            actions = actions.entrySet().stream().collect(java.util.stream.Collectors.toUnmodifiableMap(
                    Map.Entry::getKey, e -> List.copyOf(e.getValue())));
        }
    }
    public record ActionDefinition(String type, String value, String permission) {}
}
