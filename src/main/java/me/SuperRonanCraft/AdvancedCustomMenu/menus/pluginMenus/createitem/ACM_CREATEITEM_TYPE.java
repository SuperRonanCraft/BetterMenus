package me.SuperRonanCraft.AdvancedCustomMenu.menus.pluginMenus.createitem;

public enum ACM_CREATEITEM_TYPE {
    MAIN(new INVCreateMain(), "Main"),
    INVENTORY(new INVCreateInv(), "Menu"),
    ITEM(new INVCreateItem(), "Item"),
    SLOT(new INVCreateSlot(), "Slot");
    //ADD("Add"),
    //SLOT("Slot");

    private INVCreate inv;
    private String path;

    ACM_CREATEITEM_TYPE(INVCreate inv, String path) {
        this.inv = inv;
        this.path = path;
    }

    String getPath() {
        return path;
    }

    INVCreate getInv() {
        return inv;
    }
}
