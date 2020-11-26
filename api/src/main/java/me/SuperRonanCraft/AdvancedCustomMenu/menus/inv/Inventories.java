package me.SuperRonanCraft.AdvancedCustomMenu.menus.inv;

import me.SuperRonanCraft.AdvancedCustomItemAPI.references.item.Placeholders;
import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.events.commands.types.item;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.Handler;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.Item;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.MenuHandler;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.animation.AnimatingItem;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.ACM_INVENTORY_TYPE;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

public class Inventories extends MenuHandler {

    private final HashMap<String, Integer> id = new HashMap<>();
    private final List<Item>item = new ArrayList<>();

    public Handler getItemHandler(String id) {
        return this.item.get(this.id.get(id)).getHandler();
    }

    public Inventories(String name, YamlConfiguration file) {
        load(name, file);
    }

    private void load(String name, YamlConfiguration file) {
        super.load(name, file, this);
        if (!enabled()) return;
        debugStart();
        for (String str : file.getConfigurationSection("Items").getKeys(false)) {
            try {
                Item item = new Item(file, "Items", str);
                if (item.enabled) {
                    id.put(str, this.item.size());
                    Handler handler = new Handler();
                    if (handler.getHandler(file, str, this))
                        item.setHandler(handler);
                    this.item.add(item);
                }
            } catch (NullPointerException e) {
                Bukkit.getConsoleSender().sendMessage(Main.getInstance().getText().colorPre(null, "%prefix% " +
                        "&cWhoops! &7Looks like the item &f" + str + " &7is invalid! &fDoes this item have a" +
                        "&aMaterial&7?"));
                return;
            }
        }
        debugEnd();
    }

    // For PlaceholderAPI
    public int getItems() {
        return item.size();
    }

    public void createMenu(Player p) {
        if (!super.allowOpen(p))
            return;
        getPl().getPlayerInfo().stopPlayerTimers(p);
        Inventory inv = getPl().getPhd().createInventory(super.getRows() * 9, super.getType(), getPl().getText().color(p,
                super.getTitle().get(0)));
        showItems(inv, p, true, true);
        getPl().getPlayerInfo().setInv(p, inv, super.getName(), ACM_INVENTORY_TYPE.LOADED, null);
        super.menuOpen(p);
    }

    public void editMenu(Player p) {
        if (!super.allowOpen(p))
            return;
        getPl().getPlayerInfo().stopPlayerTimers(p);
        Inventory inv = getPl().getPhd().createInventory(super.getRows() * 9, super.getType(), getPl().getText().color(p,
                super.getTitle().get(0)));
        showItems(inv, p, false, false);
        for (ItemStack item : inv.getStorageContents())
            if (item != null && item.getType() != Material.AIR) {
                ItemMeta meta = item.getItemMeta();
                List<String> lore = meta.getLore();
                if (lore == null)
                    lore = new ArrayList<>();
                lore.add(getPl().getText().color(p, "&a>> &d&lClick to Edit Item"));
                meta.setLore(lore);
                item.setItemMeta(meta);
            }
        getPl().getPlayerInfo().setInv(p, inv, super.getName(), ACM_INVENTORY_TYPE.LOADED, null);
        super.menuOpen(p);
    }

    private void showItems(Inventory inv, Player p, boolean enabledSlotCmd, boolean animate) {
        HashMap<Integer, Integer> priority = new HashMap<>();
        for (Item item : this.item) {
            if (item.getHandler() != null)
                if (!item.getHandler().view(p))
                    continue;
            for (String strSlot : item.getSlots(inv.getSize())) {
                try {
                    int slot = getSlot(p, inv, strSlot) - 1;
                    //No duped slots, or item has higher priority
                    if (!priority.containsKey(slot) || priority.get(slot) < item.getPriority()) {
                        priority.put(slot, item.getPriority());
                        if (animate && item.animate())
                            new AnimatingItem(p, inv, item, slot);
                        else
                            addItem(item, getPl().getPhd(), inv, p, slot);
                        if (enabledSlotCmd)
                            getPl().getPlayerInfo().addSlotCmd(p, slot, item.getId());
                    }
                } catch (Exception e) {
                    // Inventory has less slots than slots given
                    // or placeholder error
                }
            }
        }
    }

    private Main getPl() {
        return Main.getInstance();
    }

    private void addItem(Item item, Placeholders phd, Inventory inv, Player p, int slot) {
        ItemStack newitem = phd.createItem(p, item.getItem(0), item.getName(0), item.getLore(0));
        if (item.getEnchant(0) != null)
            phd.addEnchants(newitem, item.getEnchant(0));
        if (item.getNbt(0) != null)
            phd.setNbt(newitem, item.getType(0), item.getNbt(0), p);
        if (item.getHiddenflags() != 0)
            phd.hideFlags(newitem, item.getHiddenflags());
        if (item.getModelData(0) != -1)
            phd.setModelData(newitem, item.getModelData(0), p);
        inv.setItem(slot, newitem);
    }

    private Integer getSlot(Player p, Inventory inv, String slot) {
        if (slot != null)
            slot = Main.getInstance().getText().color(p, slot).toLowerCase();
        else
            slot = "{first-empty}";
        try {
            return val(slot);
        } catch (NumberFormatException e) {
            if (slot.equals("{first-empty}"))
                return inv.firstEmpty() + 1;
            else if (slot.equals("{random}"))
                return new Random().nextInt(inv.getSize()) + 1;
            else if (slot.equals("{random-empty}")) {
                List<Integer> valids = new ArrayList<>();
                for (int i = 0; i < inv.getSize(); i++)
                    if (inv.getItem(i) == null)
                        valids.add(i + 1);
                return valids.get(new Random().nextInt(valids.size()));
            } else if (slot.equals("{last-empty}")) {
                for (int i = inv.getSize() - 1; i > 0; i--)
                    if (inv.getItem(i) == null)
                        return i + 1;
            } else if (slot.contains("{random_") && slot.endsWith("}") && slot.split("_").length == 3)
                return new Random().nextInt(val(slot.split("_")[2].replace("}", "")) - val(slot.split("_")[1])) + val(slot.split("_")[1]) + 1;
            return inv.firstEmpty() + 1;
        }
    }

    private Integer val(String str) {
        return Integer.valueOf(str);
    }

    private void debugStart() {
        if (Main.getInstance().debug())
            Main.getInstance().getText().sms(Bukkit.getConsoleSender(), "The menu \"&o" + getName() + "&r\" is " +
                    "registering the following:");
    }

    private void debugEnd() {
        if (Main.getInstance().debug()) {
            Main.getInstance().getText().sms(Bukkit.getConsoleSender(), "Registered menu \"&o" + getName() + "&e\"");
            Main.getInstance().getText().sms(Bukkit.getConsoleSender(), " ");
        }
    }

    private void debugError() {
        if (Main.getInstance().debug())
            Main.getInstance().getText().sms(Bukkit.getConsoleSender(),
                    "The menu \"&o" + getName() + "&e\" had an " + "error! Please check for any incorrect " +
                            "configurations!");
    }

    public boolean enabled() {
        return super.enabled;
    }
}
