package me.SuperRonanCraft.AdvancedCustomMenu.events.commands;

import org.bukkit.command.CommandSender;

import java.util.List;

public interface ACMCommandTabable {

    List<String> onTab(CommandSender sendi, String label, String[] args);
}
