package me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.list.click;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.list.activities.Arguments;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.inv.MenuHandler;
import me.SuperRonanCraft.AdvancedCustomMenu.references.sDepends.DepEconomy;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;

public class MenuClickHandler extends ClickHandlerLoader implements ClickHandler{
    private final List<String> handlers = new ArrayList<>();
    private String itemID;
    private boolean loaded = false;

    public MenuClickHandler(MenuHandler menuHandler) {
        super(menuHandler);
    }

    public boolean load(YamlConfiguration sec, String id) {
        this.itemID = id;
        for (String tag : super.tags) {
            String section = "Items." + id + "." + tag;
            try {
                Set<String> sections = sec.getConfigurationSection(section).getKeys(false);
                if (!sections.isEmpty())
                    for (String item : sections) {
                        String part = section + "." + item + ".";
                        if (super.load(sec, part, item, tag)) {
                            debug("   - Click handlers loaded for item \"" + id + "\"!");
                            this.handlers.add(item);
                        }
                    }
                if (handlers.size() != 0) {
                    loaded = true;
                    return true;
                }
            } catch (NullPointerException e) {
                // Nothing, no handlers
            }
        }
        return false;
    }

    /**
     * @param event
     *         {@link InventoryClickEvent}
     **/
    @Override
    public void execute(InventoryClickEvent event) {
        Main.getInstance().getMetrics().addHandler();
        if (loaded)
            for (String cmd : handlers)
                check(cmd, event);
    }

    private void check(String index, InventoryClickEvent e) {
        if (beforeCmd(index, e)) {
            if (commands.get(index) != null)
                commands.get(index).execute((Player) e.getWhoClicked());
            after(index, (Player) e.getWhoClicked(), true);
        } else
            after(index, (Player) e.getWhoClicked(), false);
    }

    private boolean beforeCmd(String index, InventoryClickEvent e) {
        Player p = (Player) e.getWhoClicked();
        if (sounds.get(index) != null)
            sounds.get(index).playBefore(p);
        /*try {
            p.sendMessage("CLICK HANDLER: ");
            p.sendMessage("CLICK: " + isClickType(index, e.getClick()));
            p.sendMessage("SHIFT: " + isShift(index, e.isShiftClick()));
            p.sendMessage("PERM: " + perm(index, p));
            p.sendMessage("DELAY: " + delay(index, p));
            p.sendMessage("CHARGE: " + charge(index, p));
        } catch (NullPointerException ex) {
            p.sendMessage("NULLED");
            ex.printStackTrace();
        }
        return false;*/
        //CHECK
        return isClickType(index, e.getClick()) && isShift(index, e.isShiftClick()) && perm(index, p)
                && server(index, p) && delay(index, p) && arg(index, p) && safeGive(index, p) && charge(index, p);
    }

    private boolean server(String index, Player p) {
        if (servers.get(index) != null) {
            debug("Checking Servers for the player \"&o" + p.getName() + "&r\" in the Click-Handler \"&o" + index + "&r\" from the item \"&o" + this.itemID + "&r\" in the \"&o" + menuHandler.getName() + "&r\" " + "menu");
            String clientServer = Main.getInstance().getConfig().getString("Settings.Server");
            for (String ser : servers.get(index)) {
                if (ser.trim().equals(clientServer)) {
                    debug("Servers returned TRUE");
                    return true;
                }
            }
            List<String> msg = serversMsg.get(index);
            if (msg == null)
                Main.getInstance().getText().getServer(p);
            else
                for (String str : msg)
                    Main.getInstance().getText().sms(p, str);
            debug("Servers returned FALSE");
            return false;
        }
        return true;
    }

    private void after(String index, Player p, boolean success) {
        if (sounds.get(index) != null)
            sounds.get(index).playAfter(p, success);
        close(index, success, p);
    }

    private boolean charge(String index, Player p) {
        boolean success = experience(index, p);
        if (success)
            success = items(index, p);
        else
            return false;
        if (success)
            success = price(index, p);
        else
            return false;
        if (success)
            success = points(index, p);
        else
            return false;
        if (success) {
            //TAKE
            takeItems(index, p);
            takeExperience(index, p);
            takePrice(index, p);
            takePoints(index, p);
            //GIVE
            giveGive(index, p);
        }
        return success;
    }

    //CHECK ECO

    private boolean items(String index, Player p) {
        if (items.get(index) != null) {
            for (int i = 0; i < items.get(index).size(); i++) {
                ItemStack itemStack = Main.getInstance().getPhd().createItem(p, items.get(index).get(i).trim().split(
                        ":"), null, null);
                List<ItemStack> itemStacks = Arrays.asList(p.getInventory().getContents());
                boolean hasItem = false;
                for (int b = 0; b < itemStacks.size(); b++)
                    if (itemStacks.get(b) != null && itemStacks.get(b).getType().equals(itemStack.getType()) && itemStacks.get(b).getAmount() >= itemStack.getAmount()) {
                        hasItem = true;
                        b = itemStacks.size();
                    }
                if (!hasItem) {
                    List<String> msg = itemsMsg.get(index);
                    if (msg == null || msg.isEmpty())
                        Main.getInstance().getText().getClickItems(p, itemStack);
                    else
                        for (String str : msg)
                            Main.getInstance().getText().sms(p,
                                    str.replaceAll("%item%", itemStack.getType().name()).replaceAll("%item-amount%",
                                            String.valueOf(itemStack.getAmount())));
                    return false;
                }
            }
        }
        return true;
    }

    private boolean experience(String index, Player p) {
        if (exp.get(index) != null) {
            if (p.getLevel() >= exp.get(index))
                return true;
            List<String> msg = expMsg.get(index);
            if (msg == null || msg.isEmpty())
                Main.getInstance().getText().getClickExperience(p, exp.get(index));
            else
                for (String str : msg)
                    Main.getInstance().getText().sms(p, str.replaceAll("%experience%", exp.get(index).toString()));
            return false;
        } else
            return true;
    }

    private boolean price(String index, Player p) {
        if (price.get(index) != null) {
            int price = getVal(p, this.price.get(index));
            if (price > 0)
                if (DepEconomy.getInstance().getVault().balance(p, price))
                    return true;
                else {
                    List<String> msg = priceMsg.get(index);
                    if (msg == null || msg.isEmpty())
                        Main.getInstance().getText().getClickPrice(p, price);
                    else
                        for (String str : msg)
                            Main.getInstance().getText().sms(p, str.replaceAll("%price%", price + ""));
                    return false;
                }
            else
                return true;
        } else
            return true;
    }

    private boolean points(String index, Player p) {
        if (points.get(index) != null) {
            int points = getVal(p, this.points.get(index));
            if (points > 0)
                if (DepEconomy.getInstance().getPoints().balance(p, points))
                    return true;
                else {
                    List<String> msg = pointsMsg.get(index);
                    if (msg == null || msg.isEmpty())
                        Main.getInstance().getText().getClickPoints(p, points);
                    else
                        for (String str : msg)
                            Main.getInstance().getText().sms(p, str.replaceAll("%points%", String.valueOf(points)));
                    return false;
                }
            else
                return true;
        } else
            return true;
    }

    //TAKE ECO

    private void takeItems(String index, Player p) {
        if (itemsTake.get(index) != null && itemsTake.get(index)) {
            List<ItemStack> playerItems = Arrays.asList(p.getInventory().getContents());
            for (int i = 0; i < items.get(index).size(); i++) {
                ItemStack itemStack = Main.getInstance().getPhd().createItem(p, items.get(index).get(i).trim().split(
                        ":"), null, null);
                try {
                    for (int b = 0; b < playerItems.size(); b++)
                        if (playerItems.get(b).getType().equals(itemStack.getType()) && playerItems.get(b).getAmount() >= itemStack.getAmount()) {
                            int playerIndex = playerItems.indexOf(playerItems.get(b));
                            itemStack.setAmount(playerItems.get(playerIndex).getAmount() - itemStack.getAmount());
                            playerItems.set(playerIndex, itemStack);
                            b = playerItems.size();
                        }
                } catch (NullPointerException e) {
                    //
                }
                if (Main.getInstance().debug())
                    debug("Taking the following items \"&o" + items.get(index) + "&r\" from the player \"&o" + p.getName() + "&r\" " + "in the Click-Handler \"&o" + index + "&r\" from the item \"&o" + this.itemID + "&r\" " + "" + "in the \"&o" + menuHandler.getName() + "&r\" " + "menu");

            }
            p.getInventory().setContents(playerItems.toArray(new ItemStack[0]));
            p.updateInventory();
        }
    }

    private void takeExperience(String index, Player p) {
        if (exp.get(index) != null) {
            if (p.getLevel() >= exp.get(index))
                p.setLevel(p.getLevel() - exp.get(index));
            if (Main.getInstance().debug())
                debug("Taking \"&o" + exp.get(index) + "&r\" Experience from the player \"&o" + p.getName() + "&r\" " + "in the Click-Handler \"&o" + index + "&r\" from the item \"&o" + this.itemID + "&r\" " + "" + "in the \"&o" + menuHandler.getName() + "&r\" " + "menu");
        }
    }

    private void takePrice(String index, Player p) {
        if (price.get(index) != null) {
            int price = getVal(p, this.price.get(index));
            if (price > 0) {
                DepEconomy.getInstance().getVault().charge(p, price);
                if (Main.getInstance().debug())
                    debug("Taking \"&o" + price + "&r\" Currency from the player \"&o" + p.getName() + "&r\" in" + "" + " the Click-Handler \"&o" + index + "&r\" from the item " + "\"&o" + this.itemID + "&r\" in the \"&o" + menuHandler.getName() + "&r\" menu");
            } else
                debug("Price has been disabled! Either Price was equal to 0 or an economy is not isntalled! Just " +
                        "incase, Price is set to " + price);
        }
    }

    private void takePoints(String index, Player p) {
        if (points.get(index) != null) {
            int points = getVal(p, this.points.get(index));
            if (points > 0) {
                DepEconomy.getInstance().getPoints().charge(p, points);
                if (Main.getInstance().debug())
                    debug("Taking \"&o" + points + "&r\" Points from the player \"&o" + p.getName() + "&r\" in the " + "Click-Handler \"&o" + index + "&r\" from the item \"&o" + this.itemID + "&r\" in the " + "\"&o" + menuHandler.getName() + "&r\" menu");
            } else
                debug("Points have been disabled! Either Points were equal to 0 or PlayerPoints is not isntalled! " + "Just incase, Points are set to " + points);
        }
    }

    //GIVE
    private void giveGive(String index, Player p) {
        if (give.get(index) != null) {
            List<ItemStack> mats = new ArrayList<>();
            for (String mat : give.get(index))
                mats.add(Main.getInstance().getPhd().createItem(p, mat.split(":"), null, null));
            if (!mats.isEmpty()) {
                for (ItemStack stack : mats)
                    if (stack.getMaxStackSize() >= stack.getAmount())
                        p.getInventory().addItem(stack);
                    else {
                        ItemStack addItem = stack.clone();
                        for (int i = 0; i < stack.getAmount() / stack.getMaxStackSize(); i++) {
                            addItem.setAmount(stack.getMaxStackSize());
                            p.getInventory().addItem(addItem);
                        }
                        addItem.setAmount(stack.getAmount() % stack.getMaxStackSize());
                        p.getInventory().addItem(addItem);
                    }
                if (Main.getInstance().debug())
                    debug("Safely giving \"&o" + mats + "&r\" for the player \"&o" + p.getName() + "&r\" " + "in the "
                            + "Click-Handler \"&o" + index + "&r\" from the item \"&o" + this.itemID + "&r\" in the " + "\"&o" + menuHandler.getName() + "&r\" menu");
            }
        }
    }

    //CHECK
    private boolean safeGive(String index, Player p) {
        if (give.get(index) != null) {
            ItemStack[] pItems = p.getInventory().getContents();
            int actualItems = 0;
            for (ItemStack pItem : pItems)
                if (pItem != null)
                    actualItems++;
            List<ItemStack> mats = new ArrayList<>();
            for (String mat : give.get(index))
                try {
                    ItemStack created = Main.getInstance().getPhd().createItem(p, mat.split(":"), null, null);
                    ItemStack refItem = Main.getInstance().getPhd().createItem(null, "errored".split(":"), null, null);
                    if (created.getItemMeta().getDisplayName() == null || !created.getItemMeta().getDisplayName().equals(refItem.getItemMeta().getDisplayName()))
                        mats.add(created);
                    else
                        throw new Exception();
                } catch (Exception e) {
                    e.printStackTrace();
                    Main.getInstance().getLogger().log(Level.WARNING,
                            "[AdvancedCustomMenu] Whoops! Seems like the item " + mat + " is invalid! Not " +
                                    "giving" + " items!");
                    Main.getInstance().getText().sms(p,
                            "%prefix% &cSomething went wrong! Please contact the server " + "admin about this!");
                    return false;
                }
            int stacks = 0;
            for (ItemStack item : mats) {
                if (item.getMaxStackSize() >= item.getAmount()) {
                    stacks = 1;
                } else if (item.getMaxStackSize() != 1)
                    stacks = (item.getAmount() / item.getMaxStackSize()) + 1;
                else
                    stacks = (item.getAmount() / item.getMaxStackSize());
            }
            if (actualItems <= 36 - stacks)
                return true;
            else {
                List<String> msg = giveMsg.get(index);
                if (msg == null || msg.isEmpty())
                    Main.getInstance().getText().getClickSafeGive(p);
                else
                    for (String str : msg)
                        Main.getInstance().getText().sms(p, str);
                return false;
            }
        } else
            return true;
    }

    private boolean delay(String index, Player p) {
        if (delay.get(index) != null && delay.get(index) != 0)
            if (menuHandler.getDelays().getDelay(p, delay.get(index), itemID, index))
                return true;
            else {
                if (delayMsg.get(index) == null)
                    Main.getInstance().getText().getDelay(p, menuHandler.getDelays().getDelay(p, itemID, index), null);
                else {
                    Long lng = menuHandler.getDelays().getDelay(p, itemID, index);
                    for (String str : delayMsg.get(index))
                        Main.getInstance().getText().getDelay(p, lng, str);
                }
                return false;
            }
        return true;
    }

    private boolean perm(String index, Player p) {
        if (perm.get(index) != null) {
            debug("Checking Permissions for the player \"&o" + p.getName() + "&r\" in the Click-Handler \"&o" + index + "&r\" from the item \"&o" + this.itemID + "&r\" in the \"&o" + menuHandler.getName() + "&r\" " + "menu");
            for (String permission : perm.get(index)) {
                String perm = Main.getInstance().getText().color(p, permission.trim());
                if (perm.startsWith("-")) {
                    if (!p.hasPermission(perm.replaceFirst("-", "")))
                        return true;
                } else if (p.hasPermission(perm)) {
                    debug("Permissions returned TRUE");
                    return true;
                }
            }
            List<String> msg = permMsg.get(index);
            if (msg == null)
                Main.getInstance().getText().getNoPermission(p);
            else
                for (String str : msg)
                    Main.getInstance().getText().sms(p, str);
            debug("Permissions returned FALSE");
            return false;
        }
        return true;
    }

    private boolean isShift(String index, boolean shifting) {
        if (shift.get(index) != null)
            if (shift.get(index).equalsIgnoreCase("true"))
                return shifting;
            else
                return !shift.get(index).equalsIgnoreCase("false") || !shifting;
        else
            return true;
    }

    private void close(String index, boolean success, Player p) {
        String close = this.close.get(index);
        if (close != null)
            if (close.equalsIgnoreCase("true"))
                p.closeInventory();
                // else if (close.equalsIgnoreCase("false"))
                //    return;
            else if (close.equalsIgnoreCase("onsuccess") && success)
                p.closeInventory();
    }

    private boolean isClickType(String index, ClickType c) {
        String[] types = this.clickType.get(index);
        if (types != null) {
            for (String type : types)
                try {
                    if (c.equals(ClickType.valueOf(type.trim().toUpperCase())))
                        return true;
                    else if (c.equals(ClickType.valueOf(("shift_" + type.trim()).toUpperCase())))
                        return true;
                } catch (IllegalArgumentException e) {
                    Main.getInstance().getText().sms(Bukkit.getConsoleSender(), "%prefix% &cSeems as if the " +
                            "click-menus: '" + type.trim() + "' is not a valid click-menus! &7In the menu '" + this.menuHandler.getName() + "'. Don't worry, I cancelled the click event!");
                    return false;
                }
        } else
            return true;
        return false;
    }

    private boolean arg(String index, Player p) {
        Arguments arg = this.arg.get(index);
        if (arg != null)
            return arg.execute(p);
        return true;
    }

    private Integer getVal(Player p, String val) {
        try {
            return Integer.valueOf(Main.getInstance().getText().color(p, val.trim()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void debug(String custom) {
        if (Main.getInstance().debug())
            Main.getInstance().getText().sms(Bukkit.getConsoleSender(), custom);
    }
}
