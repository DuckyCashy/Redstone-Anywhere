package xyz.duckycash.redstoneanywhere.listeners;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;
import xyz.duckycash.redstoneanywhere.items.RedstoneItem;
import xyz.duckycash.redstoneanywhere.placement.PlacementData;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;
import xyz.duckycash.redstoneanywhere.placement.PlacementValidator;

public final class PlayerInteractListener implements Listener {
    private final RedStoneAnywhere plugin;
    private final PlacementManager placements;
    private final RedstoneItem items;
    private final NamespacedKey displayKey;
    private final NamespacedKey supportKey;

    public PlayerInteractListener(RedStoneAnywhere plugin, PlacementManager placements) {
        this.plugin = plugin;
        this.placements = placements;
        this.items = new RedstoneItem(plugin);
        this.displayKey = new NamespacedKey(plugin, "component_display");
        this.supportKey = new NamespacedKey(plugin, "support");
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() == Action.LEFT_CLICK_BLOCK) {
            removeComponent(event);
            return;
        }
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack held = event.getItem();
        String component = items.getComponent(held);
        if (component == null) return;

        Block support = event.getClickedBlock();
        BlockFace face = event.getBlockFace();
        if (support == null) return;

        boolean requireSolid = plugin.getConfig().getBoolean("settings.require-solid-support", true);
        if (!PlacementValidator.isValidSupport(support, face, requireSolid)) {
            event.getPlayer().sendMessage(plugin.getConfigManager().message("invalid-support"));
            return;
        }

        if (!plugin.getConfig().getBoolean("components.sticky-" + component, true)) {
            event.getPlayer().sendMessage(plugin.getConfigManager().message("component-disabled"));
            return;
        }

        event.setCancelled(true);
        Location location = support.getLocation();
        placements.register(location, component, face);
        spawnDisplay(location, face, component);

        if (event.getPlayer().getGameMode() != org.bukkit.GameMode.CREATIVE && held != null) {
            held.setAmount(held.getAmount() - 1);
        }
        event.getPlayer().sendMessage(plugin.getConfigManager().message("placed"));
    }

    private void removeComponent(PlayerInteractEvent event) {
        Block support = event.getClickedBlock();
        if (support == null) return;

        BlockFace face = event.getBlockFace();
        PlacementData placement = placements.getAt(
            support.getWorld(), support.getX(), support.getY(), support.getZ(), face
        );
        if (placement == null) return;

        event.setCancelled(true);
        placements.removeAt(support.getLocation(), face);
        removeDisplay(support.getLocation(), face);

        ItemStack drop = items.create(placement.component());
        support.getWorld().dropItemNaturally(
            support.getLocation().add(0.5, 0.5, 0.5), drop
        );
        event.getPlayer().sendMessage(plugin.getConfigManager().message("removed"));
    }

    public void restoreDisplays() {
        for (PlacementData placement : placements.getAll()) {
            World world = plugin.getServer().getWorld(placement.worldId());
            if (world == null) continue;
            Location support = new Location(world, placement.x(), placement.y(), placement.z());
            if (placements.getAt(world, placement.x(), placement.y(), placement.z(), placement.blockFace()) != null)
                spawnDisplay(support, placement.blockFace(), placement.component());
        }
    }

    private void spawnDisplay(Location support, BlockFace face, String component) {
        World world = support.getWorld();
        if (world == null) return;
        removeDisplay(support, face);

        Vector normal = new Vector(face.getModX(), face.getModY(), face.getModZ());
        Location displayLocation = support.clone().add(0.5, 0.5, 0.5).add(normal.clone().multiply(0.505));
        ItemDisplay display = world.spawn(displayLocation, ItemDisplay.class, entity -> {
            entity.setItemStack(new ItemStack(switch (component) {
                case "torch" -> Material.REDSTONE_TORCH;
                case "repeater" -> Material.REPEATER;
                case "comparator" -> Material.COMPARATOR;
                default -> Material.REDSTONE;
            }));
            entity.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.GROUND);
            entity.setPersistent(true);
            entity.getPersistentDataContainer().set(displayKey, PersistentDataType.STRING, component);
            entity.getPersistentDataContainer().set(
                supportKey,
                PersistentDataType.STRING,
                supportKey(support, face)
            );
        });
        display.setRotation(face == BlockFace.UP || face == BlockFace.DOWN ? 0 : face.getModX() == 0
            ? (face == BlockFace.NORTH ? 0 : 180) : (face == BlockFace.EAST ? 90 : -90),
            face == BlockFace.UP ? 0 : face == BlockFace.DOWN ? 180 : 90);
    }

    private void removeDisplay(Location support, BlockFace face) {
        World world = support.getWorld();
        if (world == null) return;
        String key = supportKey(support, face);
        for (ItemDisplay display : world.getEntitiesByClass(ItemDisplay.class)) {
            if (key.equals(display.getPersistentDataContainer().get(supportKey, PersistentDataType.STRING)))
                display.remove();
        }
    }

    private String supportKey(Location support, BlockFace face) {
        return support.getBlockX() + ":" + support.getBlockY() + ":"
            + support.getBlockZ() + ":" + face.name();
    }
}
