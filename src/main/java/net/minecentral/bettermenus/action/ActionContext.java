package net.minecentral.bettermenus.action;

import org.bukkit.entity.Player;
import net.minecentral.bettermenus.menu.MenuService;

public record ActionContext(Player player, MenuService menus) {}
