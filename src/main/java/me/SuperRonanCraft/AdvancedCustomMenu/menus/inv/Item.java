package me.SuperRonanCraft.AdvancedCustomMenu.menus.inv;

import me.SuperRonanCraft.AdvancedCustomItemAPI.player.enums.ItemType;
import me.SuperRonanCraft.AdvancedCustomMenu.menus.handlers.Handler;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

public class Item {
    private String id;
    // Listeners
    private Handler handler;
    // Required
    private List<String> slots;
    // Per Frame
    private List<String[]> items = new ArrayList<>();
    private List<String> names = new ArrayList<>();
    // Optional
    private List<List<String>> lores = new ArrayList<>();
    private List<List<String>> enchants = new ArrayList<>();
    private Integer hiddenflags;
    private List<String> nbt = new ArrayList<>();
    private List<ItemType> type = new ArrayList<>();
    // Info
    private int delay;

    public Item(YamlConfiguration file, String pre, String id) {
        ConfigurationSection sec = file.getConfigurationSection(pre + "." + id);
        this.id = id;
        //Slot
        if (sec.contains("Slot")) {
            slots = sec.getStringList("Slot");
            if (slots.isEmpty())
                slots.add(sec.getString("Slot"));
        } else
            slots.add("{first-empty}");
        // Delay
        this.delay = sec.getInt("Frame-Delay");
        if (delay == 0)
            delay = 20;
        //Animateable
        if (sec.isConfigurationSection("Frames"))
            for (String frame : sec.getConfigurationSection("Frames").getKeys(false))
                single(sec.getConfigurationSection("Frames." + frame));
        else
            single(sec);
        // HideFlags
        hiddenflags = getSectionInt(sec, new String[]{"Hide-Flag", "Hide-Flags"});
        if (slots.isEmpty())
            throw new NullPointerException();
    }

    /*private void framed(ConfigurationSection sec) {
        Set<String> frameList = sec.getConfigurationSection("Frames").getKeys(false);
        for (String frames : frameList) {
            String frame = "Frames." + frames;
            // Item
            if (sec.isString(frame + ".Item"))
                this.items.add(sec.getString(frame + ".Item").split(":"));
            else if (sec.isString(frame + ".Material"))
                this.items.add(sec.getString(frame + ".Material").split(":"));
            else
                this.items.add("Bedrock".split(":"));
            // Name
            if (sec.contains(frame + ".Name"))
                this.names.add(sec.getString(frame + ".Name"));
            // Lore
            if (sec.contains(frame + ".Lore"))
                if (sec.isList(frame + ".Lore"))
                    this.lores.add(sec.getStringList(frame + ".Lore"));
                else
                    this.lores.add(Arrays.asList(sec.getString(frame + ".Lore")));
            // Enchants
            if (sec.contains(frame + ".Enchantments"))
                if (sec.isList(frame + ".Enchantments"))
                    this.enchants.add(sec.getStringList(frame + ".Enchantments"));
                else if (sec.isString(frame + ".Enchantments"))
                    this.enchants.add(Arrays.asList(sec.getString(frame + ".Enchantments")));
            // HideFlags
            hiddenflags.add(sec.getInt("Hide-Flag"));
            // NBT Values
            if (sec.contains(frame + ".Skull-Owner") && sec.isString(frame + ".Skull-Owner")) {
                String str = sec.getString(frame + ".Skull-Owner");
                this.nbt.add(str);
                this.menus.add(ItemType.SKULL);
            } else if (sec.contains(frame + ".Egg-Type") && sec.isString(frame + ".Egg-Type")) {
                String str = sec.getString(frame + ".Egg-Type");
                this.nbt.add(str);
                this.menus.add(ItemType.MONSTER_EGG);
            } else if (sec.contains(frame + ".Banner-Pattern") && sec.isString(frame + ".Banner-Pattern")) {
                String str = sec.getString(frame + ".Banner-Pattern");
                this.nbt.add(str);
                this.menus.add(ItemType.BANNER);
            } else if (sec.contains(frame + ".Color") && sec.isString(frame + ".Color")) {
                String str = sec.getString(frame + ".Color");
                this.nbt.add(str);
                this.menus.add(ItemType.COLOR);
            } else
                this.menus.add(ItemType.NORMAL);
        }
    }*/

    private void single(ConfigurationSection sec) {
        // Item
        List<String> items = getSection(sec, new String[]{"Item", "Material"});
        if (!items.isEmpty())
            for (String splitItem : items)
                this.items.add(splitItem.split(":"));
        else
            this.items.add("Bedrock".split(":"));
        // Name
        List<String> names = getSection(sec, new String[]{"Name"});
        if (!names.isEmpty())
            this.names.addAll(names);
        // Lore
        List<List<String>> lores = getSectionList(sec, new String[]{"Lore"});
        if (!lores.isEmpty())
            this.lores.addAll(lores);
        // Enchants
        List<List<String>> enchants = getSectionList(sec, new String[]{"Enchantments"});
        if (!names.isEmpty())
            this.enchants.addAll(enchants);
        // NBT Values
        if (sec.contains("Skull-Owner") && sec.isString("Skull-Owner")) {
            String str = sec.getString("Skull-Owner");
            nbt.add(str);
            type.add(ItemType.SKULL);
        } else if (sec.contains("Egg-Type") && sec.isString("Egg-Type")) {
            String str = sec.getString("Egg-Type");
            nbt.add(str);
            type.add(ItemType.MONSTER_EGG);
        } else if (sec.contains("Banner-Pattern") && sec.isString("Banner-Pattern")) {
            String str = sec.getString("Banner-Pattern");
            nbt.add(str);
            type.add(ItemType.BANNER);
        } else if (sec.contains("Color") && sec.isString("Color")) {
            String str = sec.getString("Color");
            nbt.add(str);
            type.add(ItemType.COLOR);
        } else
            type.add(ItemType.NORMAL);
    }

    private List<String> getSection(ConfigurationSection sec, String[] parts) {
        List<String> list = new ArrayList<>();
        for (String part : parts)
            if (sec.get(part) != null)
                if (sec.isString(part))
                    return Arrays.asList(sec.getString(part));
                else if (sec.isList(part))
                    for (Object subPart : sec.getList(part))
                        list.add(subPart.toString());
                else if (sec.isConfigurationSection(part))
                    for (String subsection : sec.getConfigurationSection(part).getKeys(false))
                        list.add(sec.getString(part + "." + subsection));
        return list;
    }

    private Integer getSectionInt(ConfigurationSection sec, String[] parts) {
        for (String part : parts)
            if (sec.get(part) != null)
                if (sec.isInt(part))
                    return sec.getInt(part);
        return 0;
    }

    private List<List<String>> getSectionList(ConfigurationSection sec, String[] parts) {
        List<List<String>> list = new ArrayList<>();
        for (String part : parts)
            if (sec.get(part) != null)
                if (sec.isString(part))
                    return Arrays.asList(Arrays.asList(sec.getString(part)));
                else if (sec.isList(part))
                    list.add(sec.getStringList(part));
                else if (sec.isConfigurationSection(part))
                    for (String subsection : sec.getConfigurationSection(part).getKeys(false)) {
                        String subPart = part + "." + subsection;
                        if (sec.isString(subPart))
                            list.add(Arrays.asList(sec.getString(subPart)));
                        else if (sec.isList(subPart))
                            list.add(sec.getStringList(subPart));
                    }
        return list;
    }

    public int getNameSize() {
        return this.names.size();
    }

    public String getName(int index) {
        if (this.names.size() == 0)
            return null;
        return this.names.get(index);
    }

    public int getItemSize() {
        return this.items.size();
    }

    public String[] getItem(int index) {
        if (this.items.size() == 0)
            return null;
        return this.items.get(index);
    }

    public int getLoreSize() {
        return this.lores.size();
    }

    public List<String> getLore(int index) {
        if (this.lores.size() == 0)
            return null;
        return this.lores.get(index);
    }

    public int getEnchantSize() {
        return this.enchants.size();
    }

    public List<String> getEnchant(int index) {
        if (this.enchants.size() == 0)
            return null;
        return this.enchants.get(index);
    }

    public Integer getHiddenflags() {
        return this.hiddenflags;
    }

    public int getTypeSize() {
        return this.type.size();
    }

    public ItemType getType(int index) {
        if (this.type.size() == 0)
            return null;
        return this.type.get(index);
    }

    public int getNbtSize() {
        return this.nbt.size();
    }

    public String getNbt(int index) {
        if (this.nbt.size() == 0)
            return null;
        return this.nbt.get(index);
    }

    public int getDelay() {
        return delay;
    }

    public Handler getHandler() {
        return handler;
    }

    public void setHandler(Handler handler) {
        this.handler = handler;
    }

    public List<String> getSlots(Integer invSize) {
        List<String> slots = new ArrayList<>();
        if (this.slots.get(0) != null)
            if (this.slots.get(0).trim().equalsIgnoreCase("{fill}"))
                for (int i = 0; i < invSize; i++)
                    slots.add("{first-empty}");
            else
                for (String slot : this.slots)
                    slots.add(slot.trim().toLowerCase());
        else
            slots.add("{first-empty}");
        return slots;
    }

    public boolean animate() {
        return items.size() > 1 || names.size() > 1 || lores.size() > 1 || enchants.size() > 1 || nbt.size() > 1 ||
                type.size() > 1;
    }

    public String getId() {
        return id;
    }
}
