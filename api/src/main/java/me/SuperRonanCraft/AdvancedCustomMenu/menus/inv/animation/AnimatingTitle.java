package me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.animation;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.references.info.reflection.TitleReflection;

public class AnimatingTitle {

	int current = 0, size;
	Player p;
	TitleReflection tr;

	public AnimatingTitle(Player p, int delay, List<String> title) {
		/*this.size = title.size();
		this.p = p;
		tr = new TitleReflection(p);
		if (delay == 0)
			delay = 20;
		int timer = Bukkit.getScheduler().scheduleSyncRepeatingTask(Main.getInstance(), new Runnable() {
			@Override
			public void run() {
				timer();
				String str = Main.getInstance().getText().color(p, title.get(current));
				try {
					tr.update(p, str);
				} catch (NoClassDefFoundError e) {
					// Nothing we can do
				}
			}
		}, delay, delay);
		Main.getInstance().getPlayerInfo().addOtherTimer(p, timer);*/
	}

	private void timer() {
		if (size != current + 1)
			current++;
		else
			current = 0;
	}
}
