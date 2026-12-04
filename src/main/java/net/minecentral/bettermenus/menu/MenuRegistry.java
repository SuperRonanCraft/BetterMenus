package net.minecentral.bettermenus.menu;

import java.util.Map;
import net.minecentral.bettermenus.model.MenuDefinition;

public final class MenuRegistry {
    private volatile Map<String, MenuDefinition> menus = Map.of();
    public Map<String, MenuDefinition> all() { return menus; }
    public MenuDefinition get(String id) { return menus.get(id); }
    public void replace(Map<String, MenuDefinition> validated) { menus = Map.copyOf(validated); }
}
