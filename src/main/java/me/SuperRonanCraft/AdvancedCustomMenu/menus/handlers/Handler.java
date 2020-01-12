package me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers;


import org.bukkit.configuration.file.YamlConfiguration;

import me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.list.view.ViewHandler;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.list.click.ClickHandler;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.MenuHandler;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;

public class Handler {
    private ClickHandler click;
    private ViewHandler view;

    public boolean getHandler(YamlConfiguration sec, String id, MenuHandler menuHandler) {
        boolean click = getClickHandler(menuHandler).load(sec, id);
        if (!click)
            this.click = null;
        boolean view = getViewHandler().load(sec, id);
        if (!view)
            this.view = null;
        return click || view;
    }

    public boolean view(Player p) {
        return view == null || view.checkPlayer(p);
    }

    public void click(InventoryClickEvent e) {
        if (click != null)
            click.execute(e);
    }

    private ClickHandler getClickHandler(MenuHandler menuHandler) {
        if (click == null)
            click = new ClickHandler(menuHandler);
        return click;
    }

    private ViewHandler getViewHandler() {
        if (view == null)
            view = new ViewHandler();
        return view;
    }
}
