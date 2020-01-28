package me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.createitem;

public enum ACM_CREATE_AMOUNT {
    ITEM(null, 13),
    ADD("Add", 15),
    REDUCE("Reduce", 11),
    CONFIRM("Confirm", 26);

    private String path;
    private int slot;

    ACM_CREATE_AMOUNT(String path, int slot) {
        this.path = path;
        this.slot = slot;
    }

    String getPath() {
        return path;
    }

    int getSlot() {
        return slot;
    }
}
