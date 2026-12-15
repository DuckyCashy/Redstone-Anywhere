package xyz.duckycash.redstoneanywhere.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.List;

public final class CommandTabCompleter implements TabCompleter {
    private static final List<String> ROOT_ARGUMENTS = List.of("give", "reload");
    private static final List<String> COMPONENTS = List.of("dust", "torch", "repeater", "comparator");

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return ROOT_ARGUMENTS;
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) return COMPONENTS;
        return List.of();
    }
}
