package me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.list.view;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.list.activities.Arguments;
import me.SuperRonanCraft.AdvancedCustomMenu.references.sDepends.DepEconomy;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class ViewHandler {
    private String
            bal,
            points;
    private List<String>
            perm = new ArrayList<>(),
            world = new ArrayList<>(),
            server = new ArrayList<>();
    private Arguments
            arg = null;

    public boolean load(YamlConfiguration sec, String id) {
        String part = "Items." + id + ".View-Handlers";
        try {
            if (!sec.isConfigurationSection(part))
                return false;
        } catch (NullPointerException e) {
            return false;
        }
        try {
            if (sec.isList(part + ".Permission"))
                this.perm = sec.getStringList(part + ".Permission");
            else if (sec.isString(part + ".Permission"))
                this.perm.add(sec.getString(part + ".Permission"));
        } catch (NullPointerException e) {
            // Nothing, no "Permission"
        }
        try {
            this.bal = sec.getString(part + ".Price");
        } catch (NullPointerException e) {
            // Nothing, no "Price"
        }
        try {
            this.points = sec.getString(part + ".Points");
        } catch (NullPointerException e) {
            // Nothing, no "Points"
        }
        try {
            if (sec.isList(part + ".World"))
                this.world = sec.getStringList(part + ".World");
            else if (sec.isString(part + ".World"))
                this.world.add(sec.getString(part + ".World"));
        } catch (NullPointerException e) {
            // Nothing, no "World"
        }
        try {
            if (sec.isList(part + ".Server"))
                this.server = sec.getStringList(part + ".Server");
            else if (sec.isString(part + ".Server"))
                this.server.add(sec.getString(part + ".Server"));
        } catch (NullPointerException e) {
            // Nothing, no "Server"
        }
        try {
            Arguments arg = new Arguments(sec, part + ".");
            if (arg.isLoaded()) {
                this.arg = arg;
                //debug("Arguments.md", part, item, String.valueOf(arg.getSize()) + " argument checks");
            }
        } catch (NullPointerException e) {
            // Nothing, no "Arguments.md"
        }
        return isLoaded();
    }

    public boolean checkPlayer(Player p) {
        Main.getInstance().getMetrics().addHandler();
        return isLoaded() && check(p);
    }

    private boolean check(Player p) {
        //System.out.println("Checking player! " + (arg != null));
        return checkPrice(p) && checkPoints(p) && checkPerm(p) && checkWorld(p) && arg(p);
    }

    private boolean checkPerm(Player p) {
        if (!this.perm.isEmpty())
            for (String permission : this.perm) {
                String perm = Main.getInstance().getText().color(p, permission.trim());
                if (perm.startsWith("-")) {
                    if (p.hasPermission(perm.replaceFirst("-", "")))
                        return false;
                } else if (!p.hasPermission(perm))
                    return false;
            }
        return true;
    }

    private boolean checkPrice(Player p) {
        return bal == null || DepEconomy.getInstance().getVault().balance(p, getVal(p, Main.getInstance().getText()
                .color(p, this.bal)));
    }

    private boolean checkPoints(Player p) {
        return points == null || DepEconomy.getInstance().getPoints().balance(p, getVal(p, Main.getInstance().getText()
                .color(p, this.points)));
    }

    private boolean checkWorld(Player p) {
        if (!this.world.isEmpty())
            for (String world : this.world) {
                String w = Main.getInstance().getText().color(p, world.trim());
                if (w.startsWith("-")) {
                    if (p.getWorld().getName().equalsIgnoreCase(w.replaceFirst("-", "")))
                        return false;
                } else if (!p.getWorld().getName().equalsIgnoreCase(w))
                    return false;
            }
        return true;
    }

    private boolean arg(Player p) {
        if (arg != null)
            return arg.execute(p);
        return true;
    }

    private boolean isLoaded() {
        return bal != null || !perm.isEmpty() || points != null || !world.isEmpty() || arg != null || !server.isEmpty();
    }

    private Integer getVal(Player p, String val) {
        try {
            return Integer.valueOf(Main.getInstance().getText().color(p, val));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
