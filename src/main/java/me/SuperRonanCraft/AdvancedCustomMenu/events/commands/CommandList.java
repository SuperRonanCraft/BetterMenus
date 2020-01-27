package me.SuperRonanCraft.AdvancedCustomMenu.events.commands;

import me.SuperRonanCraft.AdvancedCustomMenu.events.commands.types.*;

public enum CommandList {
    help(new help()),
    item(new item()),
    list(new list()),
    open(new open()),
    reload(new reload()),
    updates(new updates()),
    version(new version()),
    info(new info()),
    createitem(new createitem());

    private ACMCommand cmd;

    CommandList(ACMCommand cmd) {
        this.cmd = cmd;
    }

    public ACMCommand getCmd() {
        return cmd;
    }
}