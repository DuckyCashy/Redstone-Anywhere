package xyz.duckycash.redstoneanywhere.commands;

import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;
import xyz.duckycash.redstoneanywhere.config.ConfigManager;
import xyz.duckycash.redstoneanywhere.items.ItemMenuListener;
import xyz.duckycash.redstoneanywhere.items.RedstoneItem;
import xyz.duckycash.redstoneanywhere.placement.PlacementData;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;

import java.util.List;

public final class RedstoneCommand implements CommandExecutor {
    private static final List<String> COMPONENTS = List.of("dust", "torch", "repeater", "comparator");
    private final RedStoneAnywhere plugin;
    private final PlacementManager placements;
    private final RedstoneItem items;
    private final ItemMenuListener menu;

    public RedstoneCommand(RedStoneAnywhere plugin, ConfigManager messages, PlacementManager placements, ItemMenuListener menu) {
        this.plugin = plugin;
        this.placements = placements;
        this.menu = menu;
        this.items = new RedstoneItem(plugin);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("items")) {
            if (sender instanceof Player player) menu.open(player);
            return true;
        }

        if (!sender.hasPermission("redstoneanywhere.admin")) return true;

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            plugin.reloadPluginConfiguration();
            return true;
        }

        if (args.length >= 2 && args[0].equalsIgnoreCase("give")) {
            String component = args[1].toLowerCase();
            if (!COMPONENTS.contains(component)) return true;

            Player target;
            if (args.length >= 3) {
                target = Bukkit.getPlayerExact(args[2]);
                if (target == null) return true;
            } else if (sender instanceof Player player) {
                target = player;
            } else {
                return true;
            }

            int amount = 1;
            if (args.length >= 4) {
                try {
                    amount = Integer.parseInt(args[3]);
                } catch (NumberFormatException ignored) {
                    return true;
                }
                if (amount < 1 || amount > 64) return true;
            }

            giveItems(target, component, amount);
            return true;
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("delay")) {
            if (!(sender instanceof Player player)) return true;
            int delay;
            try {
                delay = Integer.parseInt(args[1]);
            } catch (NumberFormatException ignored) {
                return true;
            }
            if (delay < 1 || delay > 4) return true;
            PlacementData found = findTarget(player, "repeater");
            if (found != null) placements.update(found.withDelay(delay));
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("mode")) {
            if (!(sender instanceof Player player)) return true;
            PlacementData found = findTarget(player, "comparator");
            if (found != null) placements.update(found.withSubtractMode(!found.subtractMode()));
            return true;
        }

        return true;
    }

    private void giveItems(Player player, String component, int amount) {
        ItemStack stack = items.create(component);
        stack.setAmount(amount);
        player.getInventory().addItem(stack).values()
            .forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
    }

    private PlacementData findTarget(Player player, String component) {
        Block target = player.getTargetBlockExact(6);
        if (target == null) return null;
        return placements.getAll().stream()
            .filter(p -> p.worldId().equals(player.getWorld().getUID())
                && p.x() == target.getX()
                && p.y() == target.getY()
                && p.z() == target.getZ()
                && p.component().equals(component))
            .findFirst().orElse(null);
    }
}