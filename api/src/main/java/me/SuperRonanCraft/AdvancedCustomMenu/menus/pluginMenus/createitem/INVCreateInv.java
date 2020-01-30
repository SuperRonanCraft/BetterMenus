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
import java.util.Arrays;
import java.util.List;
import java.util.Set;

//SELECT AN INVENTORY
public class INVCreateInv implements INVCreate {

    String title;
    String name;
    String[] item;
    List<String> lore;
    ACMPluginMenuCreate pl;

    public void load(String path, ACMPluginMenu pl) {
        this.pl = (ACMPluginMenuCreate) pl;
        ConfigurationSection _config = Main.getInstance().getFileCreation().getConfigurationSection(path);
        this.item = _config.getString("Item").split(":");
        this.lore = _config.getStringList("Lore");
        this.name = _config.getString("Name");
        title = _config.getString("Title");
    }

    public void createMenu(Player p) {
        Set<String> _menus = Main.getInstance().getInvs().getAllMenus(p);
        int rows = 1;
        for (int i = 0; i < 6; i++) {
            if (rows * 9 < _menus.size())
                rows++;
            else
                break;
        }
        Inventory inv = Main.getInstance().getPhd().createInventory(rows * 9, InventoryType.CHEST, title);
        int index = 0;
        for (String _menu : _menus) {
            if (index >= inv.getSize())
                break;
            String _name = name;
            String[] _item = Arrays.copyOf(this.item, this.item.length);
            List<String> _lore = new ArrayList<>(lore);
            _name = _name.replaceAll("%current%", _menu);
            for (String _l : _lore) {
                int _i = _lore.indexOf(_l);
                _lore.set(_i, _lore.get(_i).replaceAll("%current%", _menu));
            }
            ItemStack item = Main.getInstance().getPhd().createItem(p, _item, _name, _lore);
            inv.setItem(index, item);
            index++;
        }
        Main.getInstance().getPlayerInfo().setInv(p, inv, title, ACM_INVENTORY_TYPE.PLUGIN, ACMPLUGIN_MENU_TYPE.CREATE);
    }

    @Override
    public void clickEvent(InventoryClickEvent event) {
        Player p = (Player) event.getWhoClicked();
        Set<String> menus = Main.getInstance().getInvs().getAllMenus(p);
        int index = 0;
        for (String menu : menus) {
            if (event.getSlot() == index) {
                pl.setVal(p, ACM_CREATE_MAIN.INVENTORY, menu);
                pl.setVal(p, ACM_CREATE_MAIN.SLOT, null); //Must reset a new slot
                break;
            }
            index++;
        }
        pl.setCurrentMenu(p, null);
        pl.createMenu(p);
    }
}