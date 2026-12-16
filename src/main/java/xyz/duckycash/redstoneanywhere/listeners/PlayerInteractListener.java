package xyz.duckycash.redstoneanywhere.listeners;

import org.bukkit.Location;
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
import xyz.duckycash.redstoneanywhere.utils.DirectionUtils;

public final class PlayerInteractListener implements Listener {
    private final RedStoneAnywhere plugin;
    private final PlacementManager placements;
    private final RedstoneItem items;
    private final NamespacedKey displayKey, supportKey;
    public PlayerInteractListener(RedStoneAnywhere plugin, PlacementManager placements) {
        this.plugin = plugin; this.placements = placements; this.items = new RedstoneItem(plugin);
        this.displayKey = new NamespacedKey(plugin, "component_display");
        this.supportKey = new NamespacedKey(plugin, "support");
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() == Action.LEFT_CLICK_BLOCK) { removeComponent(event); return; }
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Block support = event.getClickedBlock();
        if (support == null) return;
        BlockFace face = event.getBlockFace();
        ItemStack held = event.getItem();
        String component = items.getComponent(held);

        if (component == null && event.getPlayer().isSneaking()) {
            PlacementData mounted = placements.getAt(support.getWorld(), support.getX(), support.getY(),
                support.getZ(), face);
            if (mounted != null && (mounted.component().equals("comparator") || mounted.component().equals("repeater"))) {
                event.setCancelled(true);
                if (mounted.component().equals("comparator")) {
                    PlacementData updated = mounted.withSubtractMode(!mounted.subtractMode());
                    placements.update(updated);
                    event.getPlayer().sendMessage("§aComparator mode: §f" + (updated.subtractMode() ? "SUBTRACT" : "COMPARE"));
                } else {
                    int delay = mounted.delay() % 4 + 1;
                    placements.update(mounted.withDelay(delay));
                    event.getPlayer().sendMessage("§aRepeater delay: §f" + delay);
                }
                plugin.getRedstoneManager().refreshSoon(support.getWorld(), support.getX(), support.getY(), support.getZ());
                return;
            }
        }
        if (component == null) return;
        if (!PlacementValidator.isValidSupport(support, face,
            plugin.getConfig().getBoolean("settings.require-solid-support", true))) {
            event.getPlayer().sendMessage(plugin.getConfigManager().message("invalid-support")); return;
        }
        if (!plugin.getConfig().getBoolean("components.sticky-" + component, true)) {
            event.getPlayer().sendMessage(plugin.getConfigManager().message("component-disabled")); return;
        }

        BlockFace facing = event.getPlayer().getFacing();
        if (!DirectionUtils.arePerpendicular(facing, face)) {
            facing = switch (face) {
                case NORTH, SOUTH -> BlockFace.EAST;
                case EAST, WEST -> BlockFace.SOUTH;
                default -> BlockFace.NORTH;
            };
        }
        if (!DirectionUtils.isCardinal(facing) || !DirectionUtils.arePerpendicular(facing, face))
            facing = face == BlockFace.UP || face == BlockFace.DOWN ? BlockFace.NORTH : BlockFace.UP;

        event.setCancelled(true);
        Location location = support.getLocation();
        PlacementData previous = placements.getAt(support.getWorld(), support.getX(), support.getY(),
            support.getZ(), face);
        if (previous != null) {
            removeDisplay(location, face);
            support.getWorld().dropItemNaturally(location.clone().add(0.5, 0.5, 0.5), items.create(previous.component()));
        }
        placements.register(location, component, face, facing);
        spawnDisplay(location, face, facing, component);
        if (event.getPlayer().getGameMode() != org.bukkit.GameMode.CREATIVE && held != null)
            held.setAmount(held.getAmount() - 1);
        event.getPlayer().sendMessage(plugin.getConfigManager().message("placed"));
        plugin.getRedstoneManager().refreshSoon(support.getWorld(), support.getX(), support.getY(), support.getZ());
    }

    private void removeComponent(PlayerInteractEvent event) {
        Block support = event.getClickedBlock();
        if (support == null) return;
        BlockFace face = event.getBlockFace();
        PlacementData p = placements.getAt(support.getWorld(), support.getX(), support.getY(), support.getZ(), face);
        if (p == null) return;
        event.setCancelled(true);
        placements.removeAt(support.getLocation(), face);
        removeDisplay(support.getLocation(), face);
        support.getWorld().dropItemNaturally(support.getLocation().add(0.5, 0.5, 0.5), items.create(p.component()));
        event.getPlayer().sendMessage(plugin.getConfigManager().message("removed"));
        plugin.getRedstoneManager().refreshSoon(support.getWorld(), support.getX(), support.getY(), support.getZ());
    }

    public void restoreDisplays() {
        for (PlacementData p : placements.getAll()) {
            World world = plugin.getServer().getWorld(p.worldId());
            if (world == null) continue;
            Location support = new Location(world, p.x(), p.y(), p.z());
            if (placements.getAt(world, p.x(), p.y(), p.z(), p.blockFace()) != null)
                spawnDisplay(support, p.blockFace(), p.facingFace(), p.component());
        }
    }

    private void spawnDisplay(Location support, BlockFace face, BlockFace facing, String component) {
        World world = support.getWorld(); if (world == null) return;
        removeDisplay(support, face);
        Vector normal = new Vector(face.getModX(), face.getModY(), face.getModZ());

        // The display's origin is the centre of the mounted component. Keep it just
        // outside the support face; offsetting by 0.505 from the block centre makes
        // it float roughly half a block away from the surface.
        Location at = support.clone().add(0.5, 0.5, 0.5).add(normal.multiply(0.005));

        ItemDisplay display = world.spawn(at, ItemDisplay.class, entity -> {
            entity.setItemStack(items.create(component));
            entity.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
            entity.setBillboard(org.bukkit.entity.Display.Billboard.FIXED);
            entity.setPersistent(true);
            entity.setInvulnerable(true);
            entity.setSilent(true);
            entity.setGravity(false);
            entity.getPersistentDataContainer().set(displayKey, PersistentDataType.STRING, component);
            entity.getPersistentDataContainer().set(supportKey, PersistentDataType.STRING, supportKey(support, face));
        });

        // Generated item models lie in a vertical plane by default. Walls keep
        // that orientation; floors and ceilings rotate the plane onto the face.
        float yaw;
        float pitch;
        if (face == BlockFace.UP || face == BlockFace.DOWN) {
            yaw = switch (facing) {
                case SOUTH -> 0;
                case WEST -> 90;
                case NORTH -> 180;
                case EAST -> -90;
                default -> 0;
            };
            pitch = face == BlockFace.UP ? -90 : 90;
        } else {
            yaw = switch (face) {
                case SOUTH -> 0;
                case WEST -> 90;
                case NORTH -> 180;
                case EAST -> -90;
                default -> 0;
            };
            pitch = 0;
        }
        display.setRotation(yaw, pitch);
    }

    private void removeDisplay(Location support, BlockFace face) {
        World world = support.getWorld(); if (world == null) return;
        String key = supportKey(support, face);
        for (ItemDisplay display : world.getEntitiesByClass(ItemDisplay.class))
            if (key.equals(display.getPersistentDataContainer().get(supportKey, PersistentDataType.STRING))) display.remove();
    }

    private String supportKey(Location support, BlockFace face) {
        return support.getBlockX() + ":" + support.getBlockY() + ":" + support.getBlockZ() + ":" + face.name();
    }
}
