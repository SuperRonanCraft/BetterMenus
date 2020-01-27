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
import java.util.HashMap;
import java.util.List;
import java.util.Set;

//SELECT A SLOT
public class INVCreateSlot implements INVCreate {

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
        int rows = 9 * 6;
        if (pl.getVal(p).get(ACM_CREATE_MAIN.INVENTORY) != null) {
            String menu = (String) pl.getVal(p).get(ACM_CREATE_MAIN.INVENTORY);
            MenuHandler handler = Main.getInstance().getInvs().getMenu(menu);
            rows = handler.getInv().getRows();
        }
        Inventory inv = Main.getInstance().getPhd().createInventory(rows, InventoryType.CHEST, title);
        for (int i = 0; i < 9 * 6; i++) {
            String _name = name;
            String[] _item = item;
            List<String> _lore = new ArrayList<>(lore);
            _name = _name.replaceAll("%current%", String.valueOf(i));
            for (String _l : _lore) {
                int _i = _lore.indexOf(_l);
                _lore.set(_i, _lore.get(_i).replaceAll("%current%", String.valueOf(i)));
            }
            ItemStack item = Main.getInstance().getPhd().createItem(p, _item, _name, _lore);
            inv.setItem(i, item);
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
                pl.setVal(p, ACM_CREATE_MAIN.SLOT, event.getSlot());
                break;
            }
            index++;
        }
        pl.setCurrentMenu(p, null);
        pl.createMenu(p);
    }
}