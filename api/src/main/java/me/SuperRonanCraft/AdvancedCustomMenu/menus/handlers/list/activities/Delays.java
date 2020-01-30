package me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.list.activities;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.Properties;
import java.util.UUID;

import org.bukkit.entity.Player;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;

public class Delays {
    String menuName;
    String f = Main.getInstance().getDataFolder() + File.separator + "delays.properties";
    HashMap<String, HashMap<String, HashMap<UUID, Long>>> delays = new HashMap<>();
    Properties prop = new Properties();

    public Delays(String menuName) {
        this.menuName = menuName;
        load();
    }

    private void load() {
        try {
            prop.load(new FileInputStream(f));
        } catch (FileNotFoundException e) {
            store();
        } catch (Exception e1) {
            e1.printStackTrace();
        }
        for (Object parts : prop.keySet())
            if (parts.toString().startsWith(menuName + ".")) {
                String str = parts.toString();
                Long lng = Long.valueOf(prop.getProperty(str));
                if (lng - System.currentTimeMillis() < 1000) {
                    prop.remove(str);
                    store();
                    continue;
                }
                String itemID = str.split("\\.")[1];
                String index = str.split("\\.")[2];
                UUID uuid = UUID.fromString(str.split("\\.")[3]);
                addSaved(uuid, itemID, index, Long.valueOf(prop.getProperty(str)));
            }
    }

    private void store() {
        try {
            prop.store(new FileOutputStream(f), null);
            prop.load(new FileInputStream(f));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void clear() {
        delays.clear();
    }

    public Long getDelay(Player p, String itemID, String index) {
        initialize(itemID, index);
        if (delays.get(itemID).get(index).containsKey(p.getUniqueId()))
            return delays.get(itemID).get(index).get(p.getUniqueId()) - System.currentTimeMillis();
        return (long) 0;
    }

    public boolean getDelay(Player p, int delay, String itemID, String index) {
        if (delay != 0) {
            Long lng = getDelay(p, itemID, index);
            if (lng != 0) {
                if (lng > 1000)
                    return false;
                else
                    addPlayer(p.getUniqueId(), itemID, index, delay);
            } else if (lng == 0)
                addPlayer(p.getUniqueId(), itemID, index, delay);
            else {
                addPlayer(p.getUniqueId(), itemID, index, delay);
                return false;
            }
        }
        return true;
    }

    private void addPlayer(UUID uuid, String itemID, String index, int delay) {
        initialize(itemID, index);
        Long lng = System.currentTimeMillis() + (delay * 1000) + 1000;
        delays.get(itemID).get(index).put(uuid, lng);
        setPlayer(itemID, index, uuid, lng);
    }

    private void setPlayer(String itemID, String index, UUID id, Long lng) {
        load();
        prop.setProperty(menuName + "." + itemID + "." + index + "." + id, String.valueOf(lng));
        store();
    }

    private void addSaved(UUID uuid, String itemID, String index, Long lng) {
        initialize(itemID, index);
        delays.get(itemID).get(index).put(uuid, lng);
    }

    private void initialize(String itemID, String index) {
        if (!delays.containsKey(itemID))
            delays.put(itemID, new HashMap<>());
        if (!delays.get(itemID).containsKey(index))
            delays.get(itemID).put(index, new HashMap<>());
    }
}
