package me.SuperRonanCraft.AdvancedCustomMenu.references.sDepends;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;

public class DepPlaceholderAPI extends PlaceholderExpansion {

    private static DepPlaceholderAPI instance;
    private Main pl;

    public DepPlaceholderAPI() {
        instance = this;
        this.pl = Main.getInstance();
    }

    public static DepPlaceholderAPI getInstance() {
        return instance;
    }

    @Override
    public String onPlaceholderRequest(Player p, String arg) {
        if (arg.equalsIgnoreCase("name"))
            return pl.getPlayerInfo().getMenu(p);
        else if (arg.equalsIgnoreCase("total"))
            return String.valueOf(pl.getInvs().getAllMenus(p).size());
        else if (arg.equalsIgnoreCase("total_all"))
            return String.valueOf(pl.getInvs().getAllMenus(null).size());
        else if (arg.equalsIgnoreCase("items"))
            return String.valueOf(pl.getInvs().getMenu(Main.getInstance().getPlayerInfo().getMenu(p))
                    .getInv().getItems());
        return null;
    }

    @Override
    public boolean persist(){
        return true;
    }

    @Override
    public boolean canRegister(){
        return true;
    }

    @Override
    public String getAuthor(){
        return pl.getDescription().getAuthors().toString();
    }

    @Override
    public String getIdentifier(){
        return "advancedcustommenu";
    }

    @Override
    public String getVersion(){
        return pl.getDescription().getVersion();
    }
}