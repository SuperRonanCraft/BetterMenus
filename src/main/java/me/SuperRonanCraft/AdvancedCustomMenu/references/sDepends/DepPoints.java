package me.SuperRonanCraft.AdvancedCustomMenu.references.sDepends;

import org.black_ixx.playerpoints.PlayerPoints;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class DepPoints {
    private PlayerPoints p;

    public void charge(Player player, int price) {
        if (p != null)
            p.getAPI().take(player.getUniqueId(), price);
    }

    public boolean balance(Player player, int amount) {
        return p == null || p.getAPI().look(player.getUniqueId()) >= amount;
    }

    public void give(Player player, int amount) {
        if (p != null)
            p.getAPI().give(player.getUniqueId(), amount);
    }

    /**
     * Validate that we have access to PlayerPoints
     */
    void register() {
        try {
            final Plugin plugin = Bukkit.getServer().getPluginManager().getPlugin("PlayerPoints");
            p = PlayerPoints.class.cast(plugin);
        } catch (NoClassDefFoundError e) {
            /*Nothing, no points plugin*/
        }
    }
}
