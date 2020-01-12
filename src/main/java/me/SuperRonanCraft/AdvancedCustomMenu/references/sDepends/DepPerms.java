package me.SuperRonanCraft.AdvancedCustomMenu.references.sDepends;

import org.bukkit.command.CommandSender;
import org.bukkit.plugin.RegisteredServiceProvider;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import net.milkbowl.vault.permission.Permission;

public class DepPerms {
    public Permission p = null;
    private static DepPerms instance;

    public DepPerms() {
        instance = this;
    }

    public static DepPerms getInstance() {
        return instance;
    }

    public boolean hasPerm(String perm, CommandSender sendi) {
        if (p != null)
            return p.has(sendi, perm);
        return sendi.hasPermission(perm);
    }

    public void register() {
        try {
            if (Main.getInstance().getServer().getPluginManager().isPluginEnabled("Vault")) {
                RegisteredServiceProvider<Permission> permissionProvider = Main.getInstance().getServer()
                        .getServicesManager().getRegistration(net.milkbowl.vault.permission.Permission.class);
                p = permissionProvider.getProvider();
            } else
                p = null;
        } catch (NullPointerException e) {
            //Vault but no Perms
        }
    }
}
