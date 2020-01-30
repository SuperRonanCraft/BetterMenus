package me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.list.activities;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

public class Sounds {
    private Sound basic, success, failed;
    private double volB, volS, volF, pitchB, pitchS, pitchF;

    public Sounds(ConfigurationSection sec) {
        String b = null, s = null, f = null;
        if (!sec.contains("Sound"))
            return;
        if (sec.isString("Sound"))
            b = sec.getString("Sound");
        else {
            if (sec.isString("Sound.Basic"))
                b = sec.getString("Sound.Basic");
            if (sec.isString("Sound.Success"))
                s = sec.getString("Sound.Success");
            if (sec.isString("Sound.Failed"))
                f = sec.getString("Sound.Failed");
        }
        try {
            if (b != null)
                try {
                    basic = getSound(b.split(":")[0]);
                    volB = val(b.split(":")[1]);
                    pitchB = val(b.split(":")[2]);
                } catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
                    if (volB == 0)
                        volB = 1;
                }
            if (s != null)
                try {
                    success = getSound(s.split(":")[0]);
                    volS = val(s.split(":")[1]);
                    pitchS = val(s.split(":")[2]);
                } catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
                    if (volS == 0)
                        volS = 1;
                }
            if (f != null)
                try {
                    failed = getSound(f.split(":")[0]);
                    volF = val(f.split(":")[1]);
                    pitchF = val(f.split(":")[2]);
                } catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
                    if (volF == 0)
                        volF = 1;
                }
        } catch (IllegalArgumentException e) {
            Main.getInstance().getText().sms(Bukkit.getConsoleSender(), "%prefix% &cSorry! " + e.getLocalizedMessage());
        }
    }

    public boolean loaded() {
        return basic != null || success != null || failed != null;
    }

    public void playBefore(Player p) {
        if (basic != null)
            p.playSound(p.getLocation(), basic, (float) volB, (float) pitchB);
    }

    public void playAfter(Player p, boolean success) {
        if (success) {
            if (this.success != null)
                p.playSound(p.getLocation(), this.success, (float) volS, (float) pitchS);
        } else if (failed != null)
            p.playSound(p.getLocation(), failed, (float) volF, (float) pitchF);
    }

    private Sound getSound(String str) {
        return Sound.valueOf(str.toUpperCase());
    }

    private Double val(String str) throws NumberFormatException {
        return Double.valueOf(str);
    }

    public String getString() {
        String output = null;
        if (basic != null)
            output = basic.name();
        if (success != null)
            if (output != null)
                output = output + ", " + success.name();
            else
                output = success.name();
        if (failed != null)
            if (output != null)
                output = output + ", " + failed.name();
            else
                output = failed.name();
        return output;
    }
}
