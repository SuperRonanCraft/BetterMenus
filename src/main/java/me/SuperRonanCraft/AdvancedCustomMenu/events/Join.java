package me.SuperRonanCraft.AdvancedCustomMenu.events;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.MenuItem;
import me.SuperRonanCraft.AdvancedCustomMenu.references.web.Updater;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;

public class Join {
    private boolean updater = false;

    void onJoin(PlayerJoinEvent e) {
        if (updater)
            updater(e.getPlayer());
        if (!Main.getInstance().getListener().getItemsGive().isEmpty())
            for (MenuItem mItem : Main.getInstance().getListener().getItemsGive())
                try {
                    if (mItem.getInv().allowOpen(e.getPlayer()) || mItem.getGiveItemNoPerm()) {
                        boolean found = false;
                        for (ItemStack item : e.getPlayer().getInventory().getContents())
                            if (mItem.isPlayerMenuItem(item, e.getPlayer())) {
                                found = true;
                                break;
                            }
                        if (!found)
                            mItem.giveMenuItem(e.getPlayer());
                    }
                } catch (NullPointerException ex) {
                    ex.printStackTrace();
                    //Nothing, something went wrong
                }
    }

    public void updater(Player p) {
        try {
            Main pl = Main.getInstance();
            if (pl.getPerms().getUpdate(p))
                if (!pl.getDescription().getVersion().equals(Updater.updatedVersion) && Updater.updatedVersion != null)
                    p.sendMessage(pl.getText().color(p, "&7There is currently an update for &6AdvancedCustomMenu " +
                            "&7version &e#" + Updater.updatedVersion + " &7you have version &e#" + pl.getDescription
                            ().getVersion()));

        } catch (NoClassDefFoundError e) {
            //Uhhh
        }
    }

    public void setUpdater(boolean update) {
        updater = update;
    }
}
