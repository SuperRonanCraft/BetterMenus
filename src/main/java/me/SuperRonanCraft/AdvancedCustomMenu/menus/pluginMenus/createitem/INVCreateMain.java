package me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.createitem;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.MenuHandler;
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
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

//LIST OUT ALL POSSIBLE SETTINGS
public class INVCreateMain implements INVCreate {

    private String title;
    private HashMap<ACM_CREATE_MAIN, String> name = new HashMap<>();
    private HashMap<ACM_CREATE_MAIN, String[]> item = new HashMap<>();
    private HashMap<ACM_CREATE_MAIN, List<String>> lore = new HashMap<>();
    private ACMPluginMenuCreate pl;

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
        for (ACM_CREATE_MAIN _type : ACM_CREATE_MAIN.values())
            switch (_type) {
                case AMOUNT:
                    if (!map.containsKey(_type) || map.get(_type) == null)
                        pl.setVal(p, _type, 1);
                default:
                    break;
            }
        ((ACMPluginMenuCreate) Main.getInstance().getInvs().getPluginMenu(ACMPLUGIN_MENU_TYPE.CREATE)).inv_val.put(p, map);
    }

    public void createMenu(Player p) {
        loadDefaultSettings(p);
        Inventory inv = Main.getInstance().getPhd().createInventory(4 * 9, InventoryType.CHEST, title);
        HashMap<ACM_CREATE_MAIN, Object> map = pl.getVal(p);
        for (ACM_CREATE_MAIN _type : ACM_CREATE_MAIN.values()) {
            String _name = this.name.get(_type);
            String[] _item = Arrays.copyOf(this.item.get(_type), this.item.get(_type).length);
            List<String> _lore = new ArrayList<>(lore.get(_type));
            Object value = map.get(_type);
            for (String _l : _lore) {
                int _i = _lore.indexOf(_l);
                _lore.set(_i, _lore.get(_i).replaceAll("%current%", String.valueOf(value)));
            }
            for (int i = 0; i < _item.length; i++)
                _item[i] = _item[i].replaceAll("%current%", String.valueOf(value));

            ItemStack _itemstack = Main.getInstance().getPhd().createItem(p, _item, _name, _lore);
            if (_type == ACM_CREATE_MAIN.ITEM)
                _itemstack.setAmount((Integer) (pl.getVal(p).get(ACM_CREATE_MAIN.AMOUNT) != null ? pl.getVal(p).get(ACM_CREATE_MAIN.AMOUNT) : 1));
            inv.setItem(_type.getSlot(), _itemstack);
        }
        Main.getInstance().getPlayerInfo().setInv(p, inv, title, ACM_INVENTORY_TYPE.PLUGIN, ACMPLUGIN_MENU_TYPE.CREATE);
    }

    @Override
    public void clickEvent(InventoryClickEvent e) {
        int slot = e.getSlot();
        Player p = (Player) e.getWhoClicked();
        if (slot != ACM_CREATE_MAIN.CONFIRM.getSlot())
            for (ACM_CREATE_MAIN _type : ACM_CREATE_MAIN.values()) {
                if (_type.getInv().getInv() != null && _type.getSlot() == slot) {
                    if (_type == ACM_CREATE_MAIN.SLOT) //SELECT A INVENTORY BEFORE SLOT
                        if (pl.getVal(p).get(ACM_CREATE_MAIN.INVENTORY) == null) {
                            ((INVCreateMessages) pl.getMessages()).getInventory(p);
                            break;
                        }
                    pl.setCurrentMenu(p, _type);
                    _type.getInv().getInv().createMenu(p);
                    break;
                }
            }
        else { //CONFIRM!!!
            HashMap<ACM_CREATE_MAIN, Object> map = pl.getVal(p);
            for (ACM_CREATE_MAIN _type : ACM_CREATE_MAIN.values()) {
                if (_type != ACM_CREATE_MAIN.CONFIRM) {
                    if (!map.containsKey(_type) || map.get(_type) == null)
                        return; //INVALID
                }
            }
            createInventoryItem(map);
            ((INVCreateMessages) pl.getMessages()).getCreated(p, map.get(ACM_CREATE_MAIN.INVENTORY).toString());
            p.closeInventory();
        }
    }

    private void createInventoryItem(HashMap<ACM_CREATE_MAIN, Object> map) {
        MenuHandler menu = Main.getInstance().getInvs().getMenu(map.get(ACM_CREATE_MAIN.INVENTORY).toString());
    }
}

