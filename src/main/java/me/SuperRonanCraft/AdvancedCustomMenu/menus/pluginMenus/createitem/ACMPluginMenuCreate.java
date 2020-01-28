package me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.createitem;

import me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.ACMPluginMenu;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.ACMPluginMenuMessages;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;

import java.util.HashMap;

//Assistant to creating an item!
public class ACMPluginMenuCreate implements ACMPluginMenu {

    HashMap<ACM_CREATEITEM_TYPE, INVCreate> inventories = new HashMap<>();
    HashMap<Player, HashMap<ACM_CREATE_MAIN, Object>> inv_val = new HashMap<>();
    HashMap<Player, ACM_CREATE_MAIN> currentMenu = new HashMap<>();
    INVCreateMessages messages = new INVCreateMessages();

    @Override
    public void load() {
        for (ACM_CREATEITEM_TYPE _type : ACM_CREATEITEM_TYPE.values()) {
            this.inventories.put(_type, _type.getInv());
            if (_type.getInv() != null)
                this.inventories.get(_type).load(_type.getPath(), this);
        }
    }

    @Override
    public void createMenu(Player p) {
        getMenu(p).getInv().createMenu(p);
    }

    @Override
    public void clickEvent(InventoryClickEvent e) {
        Player p = (Player) e.getWhoClicked();
        ACM_CREATEITEM_TYPE type = getMenu(p);
        type.getInv().clickEvent(e);
    }

    @Override
    public void closeEvent(InventoryCloseEvent e) {
        //Player p = (Player) e.getPlayer();
        //System.out.println("Close Event!");
    }

    @Override
    public ACMPluginMenuMessages getMessages() {
        return messages;
    }

    private ACM_CREATEITEM_TYPE getMenu(Player p) {
        if (!currentMenu.containsKey(p) || currentMenu.get(p) == null) {
            return ACM_CREATEITEM_TYPE.MAIN;
        } else {
            ACM_CREATE_MAIN type = currentMenu.get(p);
            return type.getInv();
        }
    }

    public void setCurrentMenu(Player p, ACM_CREATE_MAIN type) {
        this.currentMenu.put(p, type);
    }

    public void setVal(Player p, ACM_CREATE_MAIN inv, Object val) {
        HashMap<ACM_CREATE_MAIN, Object> map = inv_val.get(p);
        if (map == null)
            map = new HashMap<>();
        map.put(inv, val);
        this.inv_val.put(p, map);
    }

    public HashMap<ACM_CREATE_MAIN, Object> getVal(Player p) {
        HashMap<ACM_CREATE_MAIN, Object> map = inv_val.get(p);
        if (map == null)
            map = new HashMap<>();
        return map;
    }

    public void clearPlayer(Player p) {
        this.currentMenu.remove(p);
        this.inv_val.remove(p);
    }
}