package net.minecentral.bettermenus.platform;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/** Paper and Folia both provide the public entity scheduler. */
public final class EntityMenuScheduler implements MenuScheduler {
    private final Plugin plugin;
    private final Set<Pending> pending = new HashSet<>();
    private boolean stopped;
    private static final class Pending { ScheduledTask handle; }

    public EntityMenuScheduler(Plugin plugin) { this.plugin = plugin; }

    @Override public synchronized void nextTick(Player player, Runnable task) {
        if (stopped || !plugin.isEnabled()) return;
        Pending entry = new Pending();
        pending.add(entry);
        try {
            entry.handle = player.getScheduler().run(plugin, ignored -> {
                if (take(entry) && plugin.isEnabled() && player.isOnline()) task.run();
            }, () -> take(entry));
            if (entry.handle == null) pending.remove(entry); // Already retired.
        } catch (RuntimeException e) {
            pending.remove(entry);
            throw e;
        }
    }

    private synchronized boolean take(Pending entry) { return pending.remove(entry) && !stopped; }

    @Override public synchronized void cancelAll() {
        // Never use BukkitScheduler.cancelTasks: Folia rejects that API even with no tasks.
        var cancelled = List.copyOf(pending);
        pending.clear();
        for (Pending entry : cancelled) if (entry.handle != null) entry.handle.cancel();
    }

    @Override public synchronized void shutdown() {
        stopped = true;
        cancelAll();
    }
}
