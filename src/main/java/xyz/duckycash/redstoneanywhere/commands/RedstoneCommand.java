package xyz.duckycash.redstoneanywhere.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;
import xyz.duckycash.redstoneanywhere.config.ConfigManager;
import xyz.duckycash.redstoneanywhere.items.RedstoneItem;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;

import java.util.List;

public final class RedstoneCommand implements CommandExecutor, TabCompleter {
    private static final List<String> COMPONENTS = List.of("dust", "torch", "repeater", "comparator");
    private final RedStoneAnywhere plugin;
    private final ConfigManager messages;
    private final PlacementManager placements;
    private final RedstoneItem items;

    public RedstoneCommand(RedStoneAnywhere plugin, ConfigManager messages, PlacementManager placements) {
        this.plugin = plugin;
        this.messages = messages;
        this.placements = placements;
        this.items = new RedstoneItem(plugin);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("redstoneanywhere.admin")) {
            sender.sendMessage(messages.message("no-permission"));
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            plugin.reloadPluginConfiguration();
            sender.sendMessage(messages.message("reloaded"));
            return true;
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(messages.message("player-only"));
                return true;
            }
            String component = args[1].toLowerCase();
            if (!COMPONENTS.contains(component)) {
                sender.sendMessage(messages.message("unknown-component"));
                return true;
            }
            player.getInventory().addItem(items.create(component)).values()
                .forEach(item -> player.getWorld().dropItemNaturally(player.getLocation(), item));
            return true;
        }
        sender.sendMessage(messages.message("usage"));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return List.of("give", "reload");
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) return COMPONENTS;
        return List.of();
    }
}
