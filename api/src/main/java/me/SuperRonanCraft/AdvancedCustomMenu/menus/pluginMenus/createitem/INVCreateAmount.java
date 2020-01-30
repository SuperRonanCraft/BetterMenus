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

import java.util.*;

//SELECT AN INVENTORY
public class INVCreateAmount implements INVCreate {

    private String title;
    private HashMap<ACM_CREATE_AMOUNT, String> name = new HashMap<>();
    private HashMap<ACM_CREATE_AMOUNT, String[]> item = new HashMap<>();
    private HashMap<ACM_CREATE_AMOUNT, List<String>> lore = new HashMap<>();
    private HashMap<Player, Integer> itemAmount = new HashMap<>();
    private ACMPluginMenuCreate pl;

    public void load(String path, ACMPluginMenu pl) {
        this.pl = (ACMPluginMenuCreate) pl;
        ConfigurationSection _config = Main.getInstance().getFileCreation().getConfigurationSection(path);
        for (ACM_CREATE_AMOUNT _type : ACM_CREATE_AMOUNT.values()) {
            if (_type.getPath() == null)
                continue;
            this.item.put(_type, _config.getString(_type.getPath() + ".Item").split(":"));
            this.lore.put(_type, _config.getStringList(_type.getPath() + ".Lore"));
            this.name.put(_type, _config.getString(_type.getPath() + ".Name"));
        }
        title = _config.getString("Title");
    }

    public void createMenu(Player p) {
        Inventory inv = Main.getInstance().getPhd().createInventory(3 * 9, InventoryType.CHEST, title);
        for (ACM_CREATE_AMOUNT _type : ACM_CREATE_AMOUNT.values()) {
            String[] _item_override = null;
            int _amount = 1;
            if (_type.getPath() == null) {
                if (_type == ACM_CREATE_AMOUNT.ITEM) {
                    _item_override = ((String) pl.getVal(p).get(ACM_CREATE_MAIN.ITEM)).split(":");
                    _amount = (Integer) (pl.getVal(p).get(ACM_CREATE_MAIN.AMOUNT) != null ? pl.getVal(p).get(ACM_CREATE_MAIN.AMOUNT) : 1);
                } else
                    continue;
            }
            String _name = name.getOrDefault(_type, null);
            String[] _item = _item_override == null ? Arrays.copyOf(this.item.get(_type), this.item.get(_type).length) : Arrays.copyOf(_item_override, _item_override.length);
            List<String> _lore = lore.containsKey(_type) ? new ArrayList<>(lore.getOrDefault(_type, null)) : null;
            ItemStack item = Main.getInstance().getPhd().createItem(p, _item, _name, _lore);
            item.setAmount(_amount);
            inv.setItem(_type.getSlot(), item);
        }
        Main.getInstance().getPlayerInfo().setInv(p, inv, title, ACM_INVENTORY_TYPE.PLUGIN, ACMPLUGIN_MENU_TYPE.CREATE);
    }

    @Override
    public void clickEvent(InventoryClickEvent event) {
        Player p = (Player) event.getWhoClicked();
        itemAmount.putIfAbsent(p, 1);
        Set<String> menus = Main.getInstance().getInvs().getAllMenus(p);
        boolean _stay = true;
        boolean _shift = event.isShiftClick();
        for (ACM_CREATE_AMOUNT _type : ACM_CREATE_AMOUNT.values()) {
            if (event.getSlot() == _type.getSlot()) {
                int _val = itemAmount.get(p);
                switch (_type) {
                    case REDUCE:
                        _val = _val - (_shift ? 10 : 1);
                        if (_val < 1)
                            _val = 1;
                        itemAmount.put(p, _val);
                        break;
                    case ITEM:
                        break;
                    case ADD:
                        _val = _val + (_shift ? 10 : 1);
                        if (_val > event.getCurrentItem().getMaxStackSize())
                            _val = event.getCurrentItem().getMaxStackSize();
                        itemAmount.put(p, _val);
                        break;
                    case CONFIRM:
                        _stay = false;
                        break;
                }
                pl.setVal(p, ACM_CREATE_MAIN.AMOUNT, _val);
            }
        }
        if (!_stay) {
            pl.setCurrentMenu(p, null);
            pl.createMenu(p);
        } else
            createMenu(p);
    }
}