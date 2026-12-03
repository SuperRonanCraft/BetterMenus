package net.minecentral.bettermenus.platform;

import org.bukkit.entity.Player;

/** Player ownership is explicit so a verified Folia adapter can be added later. */
public interface MenuScheduler {
    void nextTick(Player player, Runnable task);
    void cancelAll();
}
