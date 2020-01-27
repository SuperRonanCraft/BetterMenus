package me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.createitem;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.ACMPLUGIN_MENU_TYPE;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.ACMPluginMenu;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.ACM_INVENTORY_TYPE;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;

import java.util.HashMap;
import java.util.List;

//SELECT AN ITEM
public class INVCreateItem implements INVCreate {

    String title;
    HashMap<ACM_CREATEITEM_TYPE, String[]> item = new HashMap<>();
    HashMap<ACM_CREATEITEM_TYPE, List<String>> lore = new HashMap<>();
    ACMPluginMenuCreate pl;

    public void load(String path, ACMPluginMenu pl) {

    }

    public void createMenu(Player p) {
        Inventory inv = Main.getInstance().getPhd().createInventory(3 * 9, InventoryType.CHEST, title);

        Main.getInstance().getPlayerInfo().setInv(p, inv, title, ACM_INVENTORY_TYPE.PLUGIN, ACMPLUGIN_MENU_TYPE.CREATE);
    }

    @Override
    public void clickEvent(InventoryClickEvent event) {

    }
}
