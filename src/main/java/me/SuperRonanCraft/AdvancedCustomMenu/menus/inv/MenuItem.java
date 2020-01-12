package me.SuperRonanCraft.AdvancedCustomMenu.menus.inv;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import me.SuperRonanCraft.AdvancedCustomMenu.events.commands.types.item;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import me.SuperRonanCraft.AdvancedCustomItemAPI.player.enums.ItemType;
import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.Inventories;

public class MenuItem {
    private int hiddenflags, slot = 0, delay = 0;
    private String inv;
    // Item
    private String[] item;
    private String name, NBT, m = "Menu-Item.";
    private List<String> lore = new ArrayList<>(), enchants = new ArrayList<>(), noPermissionMsg;
    private ItemType type;
    // Item Data
    private HashMap<Player, ItemStack> menuPlayer = new HashMap<>();
    private boolean ignoreAmount = false, ignoreDurability = false, ignoreMeta = false, allowMove = true, allowDrop =
            true, giveNoPermission = true;

    public MenuItem load(YamlConfiguration file, String inv) {
        try {
            this.inv = inv;
            loadItem(file);
            loadNBT(file);
            loadSpecial(file);
            this.ignoreAmount = file.getBoolean(m + "Ignore-Amount");
            this.ignoreDurability = file.getBoolean(m + "Ignore-Durability");
            this.ignoreMeta = file.getBoolean(m + "Ignore-Meta");
            loadGive(file);
        } catch (NullPointerException e) {
            return null;
        }
        return this;
    }

    private int getSlot() {
        return slot;
    }

    public Inventories getInv() {
        return Main.getInstance().getInvs().getMenu(this.inv).getInv();
    }

    public boolean getAllowDrop() {
        return allowDrop;
    }

    public boolean getAllowMove() {
        return allowMove;
    }

    public boolean getGiveItemNoPerm() {
        return giveNoPermission;
    }

    public List<String> getNoPermMsg() {
        return noPermissionMsg;
    }

    public int getDelay() {
        return delay;
    }

    public ItemStack getPlayerMenuItem(Player p) {
        if (item == null)
            return null;
        ItemStack item = Main.getInstance().getPhd().createItem(p, this.item, name, lore);
        if (enchants != null)
            Main.getInstance().getPhd().addEnchants(item, enchants);
        if (NBT != null)
            Main.getInstance().getPhd().setNbt(item, this.type, NBT, p);
        if (hiddenflags != 0)
            Main.getInstance().getPhd().hideFlags(item, hiddenflags);
        menuPlayer.put(p, item);
        return item;
    }

    public boolean isPlayerMenuItem(ItemStack item, Player p) {
        ItemStack itemCom;
        if (menuPlayer.containsKey(p))
            itemCom = menuPlayer.get(p);
        else
            itemCom = getPlayerMenuItem(p);
        if (item != null) {
            if (ignoreAmount)
                itemCom.setAmount(item.getAmount());
            if (ignoreDurability)
                itemCom.setDurability(item.getDurability());
            if (ignoreMeta)
                itemCom.setItemMeta(item.getItemMeta());
        }
        return itemCom.equals(item);
    }

    private void loadItem(YamlConfiguration file) {
        this.item = file.getString(m + "Item").split(":");
        if (file.isString(m + "Name"))
            this.name = file.getString(m + "Name");
        if (file.isList(m + "Lore"))
            this.lore = file.getStringList(m + "Lore");
    }

    private void loadNBT(YamlConfiguration file) {
        if (file.contains(m + "Enchantments") && (file.isList(m + "Enchantments") || file.isString(m +
                "Enchantments"))) {
            this.enchants = file.getStringList(m + "Enchantments");
            if (this.enchants.isEmpty())
                enchants.add(file.getString(m + "Enchantments"));
        }
        if (file.contains(m + "Hide-Flag") && file.isInt(m + "Hide-Flag"))
            this.hiddenflags = file.getInt(m + "Hide-Flag");
        //NBT STUFF
        this.type = ItemType.NORMAL;
        if (file.isString(m + "Skull-Owner")) {
            this.NBT = file.getString(m + "Skull-Owner");
            this.type = ItemType.SKULL;
        }
        if (file.isString(m + "Egg-Type")) {
            this.NBT = file.getString(m + "Egg-Type");
            this.type = ItemType.MONSTER_EGG;
        }
        if (file.isString(m + "Banner-Pattern")) {
            this.NBT = file.getString(m + "Banner-Pattern");
            this.type = ItemType.BANNER;
        }
        if (file.isString(m + "Color")) {
            this.NBT = file.getString(m + "Color");
            this.type = ItemType.COLOR;
        }
    }


    private void loadSpecial(YamlConfiguration file) {
        if (file.contains(m + "Item-Move") && file.isBoolean(m + "Item-Move"))
            allowMove = file.getBoolean(m + "Item-Move");
        if (file.contains(m + "Item-Drop") && file.isBoolean(m + "Item-Drop"))
            allowDrop = file.getBoolean(m + "Item-Drop");
        // Give Permission/Message
        if (file.isBoolean(m + "Permission.Give"))
            this.giveNoPermission = file.getBoolean(m + "Permission.Give");
        // Click Permission/Message
        if (file.isList(m + "Permission.Message") || file.isString(m + "Permission.Message")) {
            List<String> list = file.getStringList(m + "Permission.Message");
            if (list.isEmpty())
                list.add(file.getString(m + "Permission.Message"));
            this.noPermissionMsg = list;
        }
    }

    private void loadGive(YamlConfiguration file) {
        this.slot = file.getInt(m + "Give-Slot");
        this.delay = file.getInt(m + "Give-Delay");
        if (file.getBoolean(m + "Give-Join"))
            Main.getInstance().getListener().addMenuItemGive(this);
        Main.getInstance().getListener().addMenuItemCheck(this);
    }

    public void giveMenuItem(Player p) {
        if (getDelay() == 0)
            give(p);
        else
            delayGive(p);
    }

    private void give(Player p) {
        int slot = getSlot();
        ItemStack item = getPlayerMenuItem(p);
        if (p.getInventory().getItem(slot) == null)
            p.getInventory().setItem(slot, item);
        else {
            ItemStack itemMove = p.getInventory().getItem(slot);
            p.getInventory().setItem(slot, item);
            p.getInventory().addItem(itemMove);
        }
    }

    private void delayGive(Player p) {
        Bukkit.getScheduler().scheduleSyncDelayedTask(Main.getInstance(), () -> {
            give(p);
        }, getDelay() * 20);
    }
}
