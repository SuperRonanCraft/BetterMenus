package me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.createitem;

public enum ACM_CREATE_MAIN {
    INVENTORY("Inventory", 11, null, ACM_CREATEITEM_TYPE.INVENTORY),
    ITEM("Item", 13, "%current%", ACM_CREATEITEM_TYPE.ITEM),
    SLOT("Slot", 15, null, ACM_CREATEITEM_TYPE.SLOT),
    CONFIRM("Confirm", 26,null, null);

    private String path;
    private int slot;
    private String item;
    private ACM_CREATEITEM_TYPE inv;

    ACM_CREATE_MAIN(String path, int slot, String item, ACM_CREATEITEM_TYPE inv) {
        this.path = path;
        this.slot = slot;
        this.item = item;
        this.inv = inv;
    }

    String getPath() {
        return path;
    }

    int getSlot() {
        return slot;
    }

    String getItem() {
        return item;
    }

    ACM_CREATEITEM_TYPE getInv() {
        return inv;
    }
}
