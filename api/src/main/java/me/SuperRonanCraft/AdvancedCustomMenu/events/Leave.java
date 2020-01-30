package me.SuperRonanCraft.AdvancedCustomMenu.events;

import org.bukkit.event.player.PlayerQuitEvent;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;

class Leave {

	void leave(PlayerQuitEvent e) {
		Main.getInstance().getPlayerInfo().clear(e.getPlayer());
	}
}
