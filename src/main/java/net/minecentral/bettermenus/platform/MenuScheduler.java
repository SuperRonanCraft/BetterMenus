package net.minecentral.bettermenus.platform;

import org.bukkit.entity.Player;

/** All callbacks run on the owning player thread on Paper and Folia. */
public interface MenuScheduler {
    void nextTick(Player player, Runnable task);
    void cancelAll();
    void shutdown();
}
