package me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.animation;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.Item;

public class AnimatingItem {

    private final Item item;
    private final Player p;
    private final Inventory inv;
    private final int slot;
    private int itemIndex, nameIndex, loreIndex, nbtIndex, typeIndex, enchantIndex, modelIndex;

    public AnimatingItem(Player p, Inventory inv, Item item, int slot) {
        this.item = item;
        this.p = p;
        this.inv = inv;
        this.slot = slot;
        start();
    }

    private ItemStack getItem() {
        ItemStack item = Main.getInstance().getPhd().createItem(p, this.item.getItem(itemIndex), this.item.getName(nameIndex), this.item.getLore(loreIndex));
        if (this.item.getEnchant(enchantIndex) != null)
            Main.getInstance().getPhd().addEnchants(item, this.item.getEnchant(enchantIndex));
        if (this.item.getNbt(nbtIndex) != null)
            Main.getInstance().getPhd().setNbt(item, this.item.getType(typeIndex), this.item.getNbt(nbtIndex), p);
        if (this.item.getHiddenflags() != 0)
            Main.getInstance().getPhd().hideFlags(item, this.item.getHiddenflags());
        if (this.item.getModelData(modelIndex) != -1)
            Main.getInstance().getPhd().setModelData(item, this.item.getModelData(modelIndex), p);
        indexUp();
        return item;
    }

    private void start() {
        if (Main.getInstance().getPlayerInfo().getSlotTimers(p) != null && Main.getInstance().getPlayerInfo()
                .getSlotTimers(p).containsKey(slot))
            Main.getInstance().getPlayerInfo().stopSlotTimer(p, slot);
        inv.setItem(slot, getItem());
        timer();
    }

    private void timer() {
        int timer = Bukkit.getScheduler().scheduleSyncRepeatingTask(Main.getInstance(), new Runnable() {
            final boolean update = Main.getInstance().forceUpdateInvs();

            @Override
            public void run() {
                inv.setItem(slot, getItem());
                if (update)
                    p.updateInventory();
            }
        }, 0, item.getDelay());
        Main.getInstance().getPlayerInfo().addSlotTimer(p, timer, slot);
    }

    private void indexUp() {
        //ITEM
        if (this.item.getItemSize() - 1 > itemIndex)
            itemIndex++;
        else
            itemIndex = 0;
        //NAME
        if (this.item.getNameSize() - 1 > nameIndex)
            nameIndex++;
        else
            nameIndex = 0;
        //LORE
        if (this.item.getLoreSize() - 1 > loreIndex)
            loreIndex++;
        else
            loreIndex = 0;
        //NBT
        if (this.item.getNbtSize() - 1 > nbtIndex)
            nbtIndex++;
        else
            nbtIndex = 0;
        //TYPE
        if (this.item.getTypeSize() - 1 > typeIndex)
            typeIndex++;
        else
            typeIndex = 0;
        //ENCHANT
        if (this.item.getEnchantSize() - 1 > enchantIndex)
            enchantIndex++;
        else
            enchantIndex = 0;
        //MODELDATA
        if (this.item.getModelSize() - 1 > modelIndex)
            modelIndex++;
        else
            modelIndex = 0;
    }
}
