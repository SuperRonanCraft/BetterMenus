package me.SuperRonanCraft.AdvancedCustomMenu.references.info;

import me.SuperRonanCraft.AdvancedCustomItemAPI.Main;
import me.SuperRonanCraft.AdvancedCustomItemAPI.player.enums.ArgumentType;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class PlayerInfo {
    private HashMap<Player, Inventory> inv = new HashMap<>();
    private  HashMap<Player, String> menu = new HashMap<>();
    private  HashMap<Player, HashMap<Integer, Integer>> slottimer = new HashMap<>();
    private  HashMap<Player, List<Integer>> othertimer = new HashMap<>();
    private  HashMap<Player, HashMap<Integer, String>> slotCmd = new HashMap<>();

    public Boolean playerExists(Player p) {
        if (getSlotTimers(p) != null)
            return getSlotTimers(p).size() > 0;
        return menu.containsKey(p);
    }

    public Inventory getInv(Player p) {
        return inv.get(p);
    }

    public String getMenu(Player p) {
        return menu.get(p);
    }

    public HashMap<Integer, Integer> getSlotTimers(Player p) {
        return slottimer.get(p);
    }

    public void setArguments(Player p, String[] array, List<ArgumentType> args) {
        Main.getInstance().getPlayerInfo().setArguments(p, array);
        Main.getInstance().getPlayerInfo().setArguments(p, args);
    }

    public List<Integer> getAllTimers(Player p) {
        List<Integer> list = new ArrayList<>();
        try {
            for (Integer slottimer : getSlotTimers(p).keySet())
                list.add(getSlotTimers(p).get(slottimer));
        } catch (NullPointerException e) {
            //Nothing here
        }
        try {
            list.addAll(othertimer.get(p));
        } catch (NullPointerException e) {
            //Nothing here
        }
        return list;
    }

    public String getSlotCmd(Player p, int slot) {
        return slotCmd.get(p).get(slot);
    }

    public void setInv(Player p, Inventory inv, String menu) {
        this.inv.put(p, inv);
        this.menu.put(p, menu);
        p.openInventory(inv);
    }

    public void addSlotTimer(Player player, int timer, int slot) {
        HashMap<Integer, Integer> list = new HashMap<>();
        if (this.slottimer.get(player) != null)
            list = this.slottimer.get(player);
        list.put(slot, timer);
        this.slottimer.put(player, list);
    }

    public void addOtherTimer(Player player, int timer) {
        List<Integer> list = new ArrayList<>();
        if (this.othertimer.get(player) != null)
            list = this.othertimer.get(player);
        list.add(timer);
        this.othertimer.put(player, list);
    }

    public void addSlotCmd(Player p, int slot, String id) {
        HashMap<Integer, String> hash = slotCmd.get(p);
        if (hash == null)
            hash = new HashMap<>();
        hash.put(slot, id);
        slotCmd.put(p, hash);
    }

    public void stopSlotTimer(Player p, int slot) {
        Bukkit.getScheduler().cancelTask(getSlotTimers(p).get(slot));
    }

    public void stopPlayerTimers(Player p) {
        for (int i : getAllTimers(p))
            Bukkit.getScheduler().cancelTask(i);
        slottimer.remove(p);
        othertimer.remove(p);
        menu.remove(p);
    }

    public void clear(Player p) {
        inv.remove(p);
        menu.remove(p);
        stopPlayerTimers(p);
        slotCmd.remove(p);
        Main.getInstance().getPlayerInfo().clear(p);
    }
}