package net.minecentral.bettermenus.config;

import java.util.*;
import java.util.function.Consumer;
import net.minecentral.bettermenus.model.MenuDefinition;
import net.minecentral.bettermenus.model.MenuDefinition.*;

/** Strict JSON-shaped YAML parsing: no implicit string/number conversions. */
public final class MenuParser {
    private final Consumer<ActionDefinition> validateAction;
    public MenuParser(Consumer<ActionDefinition> validateAction) { this.validateAction = validateAction; }
    public MenuDefinition parse(Map<?, ?> root, String filename) {
        String id = String.valueOf(root.get("id"));
        String context = filename + " [menu=" + id + "]";
        try { return parseMenu(root); }
        catch (IllegalArgumentException e) { throw new IllegalArgumentException(context + " " + e.getMessage(), e); }
    }
    private MenuDefinition parseMenu(Map<?, ?> r) {
        keys(r, "", "schema-version", "id", "title", "size", "permission", "items");
        if (integer(r.get("schema-version"), "schema-version") != 1) fail("schema-version", "expected 1");
        String id = identifier(r.get("id"), "id");
        String title = string(r.get("title"), "title");
        int size = integer(r.get("size"), "size");
        if (size < 9 || size > 54 || size % 9 != 0) fail("size", "expected 9, 18, 27, 36, 45 or 54");
        Map<?, ?> rawItems = object(r.get("items"), "items");
        Map<String, ItemDefinition> items = new LinkedHashMap<>();
        Set<Integer> occupied = new HashSet<>();
        for (var e : rawItems.entrySet()) {
            String itemId = identifier(e.getKey(), "items key");
            String p = "items." + itemId;
            Map<?, ?> item = object(e.getValue(), p);
            keys(item, p, "slots", "material", "amount", "name", "lore", "actions");
            List<Integer> slots = new ArrayList<>();
            for (Object slot : list(item.get("slots"), p + ".slots")) {
                int n = integer(slot, p + ".slots");
                if (n < 0 || n >= size) fail(p + ".slots", "slot outside 0.." + (size - 1));
                if (!occupied.add(n)) fail(p + ".slots", "duplicate/overlapping slot " + n);
                slots.add(n);
            }
            if (slots.isEmpty()) fail(p + ".slots", "at least one slot required");
            int amount = integer(value(item, "amount", 1), p + ".amount");
            if (amount < 1 || amount > 64) fail(p + ".amount", "expected 1..64");
            List<String> lore = new ArrayList<>();
            for (Object line : list(value(item, "lore", List.of()), p + ".lore")) lore.add(string(line, p + ".lore"));
            Map<String, List<ActionDefinition>> actions = new LinkedHashMap<>();
            for (var a : object(value(item, "actions", Map.of()), p + ".actions").entrySet()) {
                String click = string(a.getKey(), p + ".actions");
                if (!Set.of("left", "right", "shift-left", "shift-right").contains(click)) fail(p + ".actions." + click, "unsupported click type");
                List<ActionDefinition> sequence = new ArrayList<>();
                for (Object raw : list(a.getValue(), p + ".actions." + click)) {
                    String ap = p + ".actions." + click + "[" + sequence.size() + "]";
                    Map<?, ?> aMap = object(raw, ap);
                    keys(aMap, ap, "type", "value", "permission");
                    ActionDefinition action = new ActionDefinition(string(aMap.get("type"), ap + ".type"),
                            string(value(aMap, "value", ""), ap + ".value"), string(value(aMap, "permission", ""), ap + ".permission"));
                    try { validateAction.accept(action); } catch (IllegalArgumentException ex) { fail(ap, ex.getMessage()); }
                    sequence.add(action);
                }
                if (sequence.size() > 32) fail(p + ".actions." + click, "maximum 32 actions");
                actions.put(click, sequence);
            }
            items.put(itemId, new ItemDefinition(itemId, slots, string(item.get("material"), p + ".material"), amount,
                    string(value(item, "name", ""), p + ".name"), lore, actions));
        }
        return new MenuDefinition(1, id, title, size, string(value(r, "permission", ""), "permission"), items);
    }
    public static Object value(Map<?, ?> map, String key, Object fallback) { return map.containsKey(key) ? map.get(key) : fallback; }
    public static Map<?, ?> object(Object v, String p) { if (!(v instanceof Map<?, ?>)) fail(p, "expected object"); return (Map<?, ?>) v; }
    public static String string(Object v, String p) { if (!(v instanceof String)) fail(p, "expected string"); return (String) v; }
    public static int integer(Object v, String p) { if (!(v instanceof Integer)) fail(p, "expected integer"); return (Integer) v; }
    private static List<?> list(Object v, String p) { if (!(v instanceof List<?>)) fail(p, "expected list"); return (List<?>) v; }
    private static String identifier(Object v, String p) { String s = string(v, p); if (!s.matches("[a-z0-9][a-z0-9_-]*")) fail(p, "expected stable lowercase identifier"); return s; }
    public static void keys(Map<?, ?> m, String p, String... allowed) { for (Object key : m.keySet()) if (!Arrays.asList(allowed).contains(key)) fail(p + "." + key, "unknown property"); }
    public static void fail(String path, String message) { throw new IllegalArgumentException(path + ": " + message); }
}
