package me.SuperRonanCraft.AdvancedCustomMenu.references.sDepends;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

import net.milkbowl.vault.economy.Economy;

public class DepVault {
    private Economy e;
    private boolean checked = false;

    public void charge(Player player, int price) {
        if (!checked) {
            checked = true;
            register(); //Incase a economy plugin loads after this plugin the first time
        }
        if (e != null)
            e.withdrawPlayer(player, price).transactionSuccess();
    }

    public boolean balance(Player player, int amount) {
        return e == null || e.getBalance(player) >= amount;
    }

    public void give(Player player, int amount) {
        if (e != null)
            e.depositPlayer(player, amount);
    }

    void register() {
        try {
            if (Bukkit.getPluginManager().isPluginEnabled("Vault")) {
                RegisteredServiceProvider<Economy> rsp = Bukkit.getServicesManager().getRegistration(Economy.class);
                if (rsp == null) {
                    e = null;
                    checked = false;
                } else {
                    e = rsp.getProvider();
                    checked = true;
                }
            } else
                e = null;
        } catch (NullPointerException e) {
            //Vault but no Economy
        }
    }
}
