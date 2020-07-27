package me.SuperRonanCraft.AdvancedCustomMenu.references;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Set;

public class Messages {
    private String msg = "Messages.", usg = "Usage.", hlp = "Help.";

    private YamlConfiguration getMsgs() {
        return Main.getInstance().getMsgs();
    }

    private YamlConfiguration getUpdates() {
        return Main.getInstance().getUpdates();
    }

    public List<String> getLastUpdate(String version) {
        if (getUpdates().contains(version))
            return getUpdates().getStringList(version);
        return null;
    }

    public Set<String> getAllUpdate() {
        return getUpdates().getKeys(false);
    }

    public void getReload(CommandSender p) {
        sms(p, getMsgs().getString(msg + "Reload.Message").replaceAll("%amount%",
                String.valueOf(Main.getInstance().getInvs().getAllMenus(null).size())));
    }

    public void getReloadMenu(CommandSender p) {
        sms(p, getMsgs().getString(msg + "Reload.Menu"));
    }

    public void getDelay(CommandSender p, Long lng, String str) {
        if (str == null)
            str = getMsgs().getString(this.msg + "Delay");
        long seconds = lng / 1000;
        str = str.replaceAll("\\{hoursleft}", String.valueOf(seconds / 3600));
        str = str.replaceAll("\\{minutesleft}", String.valueOf(seconds % 60));
        str = str.replaceAll("\\{secondsleft}", String.valueOf(seconds));
        sms(p, str);
    }

    //Click-Handlers

    public void getClickPrice(CommandSender p, int price) {
        sms(p, getMsgs().getString(msg + "Price").replaceAll("%price%", String.valueOf(price)));
    }

    public void getClickPoints(CommandSender p, int price) {
        sms(p, getMsgs().getString(msg + "Points").replaceAll("%points%", String.valueOf(price)));
    }

    public void getClickExperience(CommandSender p, Integer exp) {
        sms(p, getMsgs().getString(msg + "Experience").replaceAll("%experience%", String.valueOf(exp)));
    }

    public void getClickItems(CommandSender p, ItemStack item) {
        sms(p, getMsgs().getString(msg + "Items").replaceAll("%item%", item.getType().toString()).replaceAll("%item" +
                "-amount%", String.valueOf(item.getAmount())));
    }

    public void getClickSafeGive(CommandSender p) {
        sms(p, getMsgs().getString(msg + "Give"));
    }

    //Other

    public void getNoPermission(CommandSender p) {
        sms(p, getMsgs().getString(msg + "NoPermission"));
    }

    public void getServer(CommandSender p) {
        sms(p, getMsgs().getString(msg + "Server"));
    }

    public void getNotExist(CommandSender p, String menu) {
        sms(p, getMsgs().getString(msg + "NotExist").replaceAll("%menu%", menu));
    }

    public void getInvalid(CommandSender p, String cmd) {
        sms(p, getMsgs().getString(msg + "Invalid").replaceAll("%command%", cmd));
    }

    // Item
    public void getItemFailedAlreadySelf(CommandSender p, String menu) {
        sms(p, getMsgs().getString(msg + "Item.Failed.Already.Self").replaceAll("%menu%", menu));
    }

    public void getItemFailedFullSelf(CommandSender p) {
        sms(p, getMsgs().getString(msg + "Item.Failed.Full.Self"));
    }

    public void getItemFailedAlreadyOther(CommandSender p, String pName, String menu) {
        sms(p, getMsgs().getString(msg + "Item.Failed.Already.Other").replaceAll("%player%", pName).replaceAll("%menu" +
                "%", menu));
    }

    public void getItemFailedFullOther(CommandSender p, String pName) {
        sms(p, getMsgs().getString(msg + "Item.Failed.Full.Other").replaceAll("%player%", pName));
    }

    public void getItemSuccessSelf(CommandSender p, String menu) {
        sms(p, getMsgs().getString(msg + "Item.Success.Self").replaceAll("%menu%", menu));
    }

    public void getItemSuccessOther(CommandSender p, String menu, String pName) {
        sms(p, getMsgs().getString(msg + "Item.Success.Other").replaceAll("%menu%", menu).replaceAll("%player" + "%",
                pName));
    }

    public void getItemFailedPlayerExist(CommandSender p, String pName) {
        sms(p, getMsgs().getString(msg + "Item.Failed.Player.Exist").replaceAll("%player%", pName));
    }

    public void getItemFailedPlayerPerm(CommandSender p, String pName) {
        sms(p, getMsgs().getString(msg + "Item.Failed.Player.Permission").replaceAll("%player%", pName));
    }

    public void getItemFailedMenu(CommandSender p, String menu) {
        sms(p, getMsgs().getString(msg + "Item.Failed.Menu").replaceAll("%menu%", menu));
    }

    // End of Item
    public void getList(CommandSender p, String list) {
        sms(p, getMsgs().getString(msg + "List.Available").replaceAll("%list%", list));
    }

    public void getListNone(CommandSender p) {
        sms(p, getMsgs().getString(msg + "List.None"));
    }

    private String getPrefix() {
        return getMsgs().getString(msg + "Prefix");
    }

    // Help
    public void helpPrefix(CommandSender p, String label) {
        List<String> list = getMsgs().getStringList(hlp + "Prefix");
        list.forEach(s -> list.set(list.indexOf(s), s.replaceAll("%command%", label)));
        sms(p, list);
    }

    public void helpSuffix(CommandSender p, String label) {
        List<String> list = getMsgs().getStringList(hlp + "Suffix");
        list.forEach(s -> list.set(list.indexOf(s), s.replaceAll("%command%", label)));
        sms(p, list);
    }

    public void helpReload(CommandSender p, String label) {
        sms(p, getMsgs().getString(hlp + "Reload").replaceAll("%command%", label));
    }

    public void helpOpen(CommandSender p, String label) {
        sms(p, getMsgs().getString(hlp + "Open").replaceAll("%command%", label));
    }

    public void helpItemSelf(CommandSender p, String label) {
        sms(p, getMsgs().getString(hlp + "Item.Self").replaceAll("%command%", label));
    }

    public void helpItemOther(CommandSender p, String label) {
        sms(p, getMsgs().getString(hlp + "Item.Other").replaceAll("%command%", label));
    }

    public void helpList(CommandSender p, String label) {
        sms(p, getMsgs().getString(hlp + "List").replaceAll("%command%", label));
    }

    public void helpUpdater(CommandSender p, String label) {
        sms(p, getMsgs().getString(hlp + "Updater").replaceAll("%command%", label));
    }

    public void helpEdit(CommandSender p, String label) {
        sms(p, getMsgs().getString(hlp + "Edit").replaceAll("%command%", label));
    }

    // Usage
    public void usageOpen(CommandSender p, String label) {
        sms(p, getMsgs().getString(usg + "Open").replaceAll("%command%", label));
    }

    public void usageItemSelf(CommandSender p, String label) {
        sms(p, getMsgs().getString(usg + "Item.Self").replaceAll("%command%", label));
    }

    public void usageItemOther(CommandSender p, String label) {
        sms(p, getMsgs().getString(usg + "Item.Other").replaceAll("%command%", label));
    }

    /*public void usageCreate(CommandSender p, String label) {
        sms(p, getMsgs().getString(usg + "Create").replaceAll("%command%", label));
    }*/

    // End of Usage
    public void sms(CommandSender sendi, String str) {
        if (str != null && !str.equals(""))
            try {
                sendi.sendMessage(colorPre(sendi, str));
            } catch (NullPointerException e) {
                sendi.sendMessage(colorPre(sendi, "&cWhoops! Seems like the server owner didn't update their " +
                        "messages file! Please contact an admin for help!"));
                e.printStackTrace();
            }
    }

    public void sms(CommandSender sendi, List<String> str) {
        try {
            str.forEach(s -> str.set(str.indexOf(s), colorPre(sendi, s)));
            sendi.sendMessage(str.toArray(new String[0]));
        } catch (NullPointerException e) {
            sendi.sendMessage(colorPre(sendi, "&cWhoops! Seems like the server owner didn't update their " +
                    "messages file! Please contact an admin for help!"));
        }
    }

    public String color(CommandSender p, String str) {
        return me.SuperRonanCraft.AdvancedCustomItemAPI.Main.getInstance().getText().color(p, str);
    }

    public String colorPre(CommandSender p, String str) {
        return color(p, str.replaceAll("%prefix%", getPrefix()));
    }
}