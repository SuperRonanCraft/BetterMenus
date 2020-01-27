package me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.createitem;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.ACMPLUGIN_MENU_TYPE;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.ACMPluginMenu;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.ACM_INVENTORY_TYPE;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

//LIST OUT ALL POSSIBLE SETTINGS
public class INVCreateMain implements INVCreate {

    String title;
    HashMap<ACM_CREATE_MAIN, String> name = new HashMap<>();
    HashMap<ACM_CREATE_MAIN, String[]> item = new HashMap<>();
    HashMap<ACM_CREATE_MAIN, List<String>> lore = new HashMap<>();
    ACMPluginMenuCreate pl;

    public void load(String path, ACMPluginMenu pl) {
        this.pl = (ACMPluginMenuCreate) pl;
        ConfigurationSection _config = Main.getInstance().getFileCreation().getConfigurationSection(path);
        for (ACM_CREATE_MAIN _type : ACM_CREATE_MAIN.values()) {
            String[] _item;
            if (_type.getItem() == null)
                _item = _config.getString(_type.getPath() + ".Item").split(":");
            else
                _item = _type.getItem().split(":");
            this.item.put(_type, _item);
            List<String> _lore = _config.getStringList(_type.getPath() + ".Lore");
            this.lore.put(_type, _lore);
            String _str = _config.getString(_type.getPath() + ".Name");
            this.name.put(_type, _str);
        }
        title = _config.getString("Title");
    }

    private void loadDefaultSettings(Player p) {
        HashMap<ACM_CREATE_MAIN, Object> map = pl.getVal(p);
        if (map.isEmpty())
            for (ACM_CREATE_MAIN _type : ACM_CREATE_MAIN.values())
                switch (_type) {
                    case ITEM:
                        map.put(_type, "paper");
                        break;
                    case SLOT:
                        map.put(_type, 1);
                        break;
                    case INVENTORY:
                        map.put(_type, null);
                        break;
                }
        ((ACMPluginMenuCreate) Main.getInstance().getInvs().getPluginMenu(ACMPLUGIN_MENU_TYPE.CREATE)).inv_val.put(p, map);
    }

    public void createMenu(Player p) {
        loadDefaultSettings(p);
        Inventory inv = Main.getInstance().getPhd().createInventory(3 * 9, InventoryType.CHEST, title);
        HashMap<ACM_CREATE_MAIN, Object> map = pl.getVal(p);
        for (ACM_CREATE_MAIN _type : ACM_CREATE_MAIN.values()) {
            String _name = this.name.get(_type);
            String[] _item = this.item.get(_type);
            List<String> _lore = new ArrayList<>(lore.get(_type));
            Object value = map.get(_type);
            for (String _l : _lore) {
                int _i = _lore.indexOf(_l);
                _lore.set(_i, _lore.get(_i).replaceAll("%current%", String.valueOf(value)));
            }
            for (int i = 0; i < _item.length; i++)
                _item[i] = _item[i].replaceAll("%current%", String.valueOf(value));

            ItemStack _itemstack = Main.getInstance().getPhd().createItem(p, _item, _name, _lore);
            inv.setItem(_type.getSlot(), _itemstack);
        }
        Main.getInstance().getPlayerInfo().setInv(p, inv, title, ACM_INVENTORY_TYPE.PLUGIN, ACMPLUGIN_MENU_TYPE.CREATE);
    }

    @Override
    public void clickEvent(InventoryClickEvent e) {
        int slot = e.getSlot();
        Player p = (Player) e.getWhoClicked();
        for (ACM_CREATE_MAIN _type : ACM_CREATE_MAIN.values()) {
            if (_type.getSlot() == slot) {
                pl.setCurrentMenu(p, _type);
                _type.getInv().getInv().createMenu(p);
                break;
            }
        }
    }
}

enum ACM_CREATE_MAIN {
    INVENTORY("Inventory", 11, null, ACM_CREATEITEM_TYPE.INVENTORY),
    ITEM("Item", 13, "%current%", ACM_CREATEITEM_TYPE.ITEM),
    SLOT("Slot", 15, null, ACM_CREATEITEM_TYPE.SLOT);

    private String path;
    private int slot;
    private String item;
    private ACM_CREATEITEM_TYPE inv;

    ACM_CREATE_MAIN(String path, int slot, String item, ACM_CREATEITEM_TYPE inv) {
        this.path = path;
        this.slot = slot;
        this.item = item;
        this.inv = inv;
    }

    String getPath() {
        return path;
    }

    int getSlot() {
        return slot;
    }

    String getItem() {
        return item;
    }

    ACM_CREATEITEM_TYPE getInv() {
        return inv;
    }
}