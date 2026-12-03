package net.minecentral.bettermenus.menu;

import net.minecentral.bettermenus.model.MenuDefinition;
import net.minecentral.bettermenus.model.MenuDefinition.ItemDefinition;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class ItemFactory {
    public void validate(MenuDefinition menu) {
        for (var item : menu.items().values()) {
            Material material = Material.matchMaterial(item.material());
            if (material == null || material.isAir() || !material.isItem())
                throw new IllegalArgumentException("items." + item.id() + ".material: unknown or non-item material " + item.material());
            if (item.amount() > material.getMaxStackSize())
                throw new IllegalArgumentException("items." + item.id() + ".amount: exceeds material stack size");
        }
    }
    public ItemStack create(ItemDefinition definition) {
        ItemStack stack = new ItemStack(Material.matchMaterial(definition.material()), definition.amount());
        var meta = stack.getItemMeta();
        var mini = MiniMessage.miniMessage();
        if (!definition.name().isEmpty()) meta.displayName(mini.deserialize(definition.name()));
        meta.lore(definition.lore().stream().map(mini::deserialize).toList());
        stack.setItemMeta(meta);
        return stack;
    }
}
