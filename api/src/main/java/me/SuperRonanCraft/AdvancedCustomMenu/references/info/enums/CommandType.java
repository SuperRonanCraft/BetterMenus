package me.SuperRonanCraft.AdvancedCustomMenu.references.info.enums;

public enum CommandType {
    SERVER, //Send a player to a bungee server
    PLAYER, //Make the player run a command
    CONSOLE, //Make the server run a command
    CHAT, //Send a chat message as the player
    MESSAGE, //Send the player a message
    BROADCAST, //Send a message to all players
    GIVE, //Give the player an item
    OP, //Run a command as an operator
    BANNER, //Give the player a banner
    MENU, //Open another menu
    TELLRAW, //JSON message
    TELLALLRAW, //JSON broadcast message
    ACTIONBAR, //Action-Bar message
    ACTIONBARALL, //Action-Bar broadcast message
    TITLE, //Send a Title message
    TITLEALL, //Broadcast a Title message
    NONE; //Invalid
}
