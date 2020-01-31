package me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.animation;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;

public class AnimatingTitle {

	int current = 0, size;
	Player p;

	public AnimatingTitle(Player p, int delay, List<String> title) {
		this.size = title.size();
		this.p = p;
		//tr = new TitleReflection(p);
		if (delay == 0)
			delay = 20;
		int timer = Bukkit.getScheduler().scheduleSyncRepeatingTask(Main.getInstance(), () -> {
			{
				timer();
				String str = Main.getInstance().getText().color(p, title.get(current));
				try {
					Main.getInstance().getWrapper().match().sendTitle(p, str);
					p.updateInventory();
					//tr.update(p, str);
				} catch (NoClassDefFoundError e) {
					// Nothing we can do
				}
			}
		}, delay, delay);
		Main.getInstance().getPlayerInfo().addOtherTimer(p, timer);
	}

	private void timer() {
		if (size != current + 1)
			current++;
		else
			current = 0;
	}
}
