package me.SuperRonanCraft.AdvancedCustomMenu.events.commands.types;

import me.SuperRonanCraft.AdvancedCustomMenu.events.commands.ACMCommand;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class info implements ACMCommand {

    @Override
    public boolean getPerm(CommandSender sendi) {
        return getPl().getPerms().getInfo(sendi);
    }

    @Override
    public void execute(CommandSender sendi, String label, String[] args) {
        if (sendi instanceof Player) {
            Player p = (Player) sendi;
            ItemStack item = p.getInventory().getItemInMainHand();
            if (item != null && !item.getType().equals(Material.AIR)) {
                List<String> msg = new ArrayList<>();
                msg.add(color("&7- &6Item Info &7-"));
                msg.add(color("&aItem: &r" + item.getType().name()));
                if (item.getDurability() != 0)
                    msg.add(color("&aDurability: &r" + item.getDurability()));
                if (!item.getItemMeta().getDisplayName().equals(""))
                    msg.add(color("&aName: &r" + item.getItemMeta().getDisplayName()));
                if (item.getItemMeta().getLore() != null) {
                    msg.add(color("&aLore: "));
                    msg.addAll(item.getItemMeta().getLore());
                }
                if (item.getItemMeta() instanceof EnchantmentStorageMeta) //IS A BOOK?
                    msg.add(color("&aEnchantments: &r" + getEnchantments(item)));
                else if (item.getItemMeta().getEnchants().size() > 0) {
                    msg.add(color("&aEnchantments: &r" + getEnchantments(item.getItemMeta().getEnchants())));
                }
                p.sendMessage(msg.toArray(new String[0]));
            } else
                p.sendMessage("No Item!");
        }
    }

    @Override
    public void help(CommandSender sendi, String label) {

    }

    @Override
    public String getTitle() {
        return "info";
    }

    @SuppressWarnings("deprecation")
    private String getEnchantments(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Enchantment, Integer> entry : ((EnchantmentStorageMeta) meta).getStoredEnchants().entrySet())
            sb.append(entry.getKey().getName()).append(" ").append(entry.getValue());
        return sb.toString();
    }

    @SuppressWarnings("deprecation")
    private String getEnchantments(Map<Enchantment, Integer> map) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Enchantment, Integer> entry : map.entrySet()) {
            if (sb.toString().equals(""))
                sb.append(entry.getKey().getName()).append(" ").append(entry.getValue());
            else
                sb.append(", ").append(entry.getKey().getName()).append(" ").append(entry.getValue());
        }
        return sb.toString();
    }

    private String color(String str) {
        return getPl().getText().color(null, str);
    }
}
