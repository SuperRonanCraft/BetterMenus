package net.minecentral.bettermenus.platform;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public final class PaperMenuScheduler implements MenuScheduler {
    private final Plugin plugin;
    public PaperMenuScheduler(Plugin plugin) { this.plugin = plugin; }
    public void nextTick(Player player, Runnable task) {
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (plugin.isEnabled() && player.isOnline()) task.run();
        });
    }
    public void cancelAll() { plugin.getServer().getScheduler().cancelTasks(plugin); }
}
