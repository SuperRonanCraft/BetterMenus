package me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.createitem;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.ACMPluginMenuMessages;
import org.bukkit.command.CommandSender;

public class INVCreateMessages implements ACMPluginMenuMessages {

    private String pre = "Messages.";
    private String phd = "%command%";

    @Override
    public void getUsage(CommandSender sendi, String label) {
        Main.getInstance().getText().sms(sendi,
                Main.getInstance().getFileCreation().getString(this.pre + "Usage").replace(this.phd, label));
    }

    void getCreated(CommandSender sendi, String menu) {
        Main.getInstance().getText().sms(sendi,
                Main.getInstance().getFileCreation().getString(this.pre + "Created").replace("%menu%", menu));
    }

    void getCancelled(CommandSender sendi) {
        Main.getInstance().getText().sms(sendi,
                Main.getInstance().getFileCreation().getString(this.pre + "Cancelled"));
    }

    public void getInvalid(CommandSender sendi, String item) {
        Main.getInstance().getText().sms(sendi,
                Main.getInstance().getFileCreation().getString(this.pre + "Invalid").replace("%item%", item));
    }

    void getInventory(CommandSender sendi) {
        Main.getInstance().getText().sms(sendi,
                Main.getInstance().getFileCreation().getString(this.pre + "Inventory"));
    }
}
