package me.SuperRonanCraft.AdvancedCustomMenu.events.commands.types;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import me.SuperRonanCraft.AdvancedCustomMenu.events.commands.ACMCommand;
import me.SuperRonanCraft.AdvancedCustomMenu.events.commands.ACMCommandTabable;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;

public class updates implements ACMCommand, ACMCommandTabable {

    @Override
    public boolean getPerm(CommandSender sendi) {
        return getPl().getPerms().getUpdate(sendi);
    }

    @Override
    public void execute(CommandSender sendi, String label, String[] args) {
        String version = getPl().getDescription().getVersion().replaceAll("\\.", "-");
        if (args.length >= 2)
            version = args[1];
        List<String> update = Main.getInstance().getText().getLastUpdate(version);
        if (update != null && !update.isEmpty()) {
            update.add(0, "&6" + Main.getInstance().getName() + " &fversion #" + version + "...");
            update.forEach(s -> update.set(update.indexOf(s), updateTypes(s)));
            Main.getInstance().getText().sms(sendi, update);
        } else
            Main.getInstance().getText().sms(sendi,
                    "%prefix% &cNo update patch note available for version #" + version);
    }

    @Override
    public String getTitle() {
        return "updates";
    }

    private String updateTypes(String str) {
        if (str.contains("- Fixed -"))
            return str.replaceFirst("- Fixed -", "&7- &6Fixed &7- &f");
        else if (str.contains("- Added -"))
            return str.replaceFirst("- Added -", "&7- &aAdded &7- &f");
        else if (str.contains("- Changed -"))
            return str.replaceFirst("- Changed -", "&7- &eChanged &7- &f");
        else if (str.contains("- Info -"))
            return str.replaceFirst("- Info -", "&7- &bInfo &7- &f");
        else if (str.contains("- Wiki -"))
            return str.replaceFirst("- Wiki -", "&7- &dWiki &7- &f");
        else if (str.contains("- Code -"))
            return str.replaceFirst("- Code -", "&7- &9Code &7- &f");
        else if (str.contains("- Hot Fix -"))
            return str.replaceFirst("- Hot Fix -", "&7- &cHot Fix &7- &f");
        else if (str.contains("- Updated -"))
            return str.replaceFirst("- Updated -", "&7- &2Updated &7- &f");
        else if (str.contains("- API -"))
            return str.replaceFirst("- API -", "&7- &2API &7- &f");
        else
            return str;
    }

    @Override
    public void help(CommandSender sendi, String label) {
        getPl().getText().helpUpdater(sendi, label);
    }

    @Override
    public List<String> onTab(CommandSender sendi, String label, String[] args) {
        List<String> list = new ArrayList<>();
        for (String ver : Main.getInstance().getText().getAllUpdate())
            if (ver.startsWith(args[1]))
                list.add(ver);
        return list;
    }
}
