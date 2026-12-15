package xyz.duckycash.redstoneanywhere.listeners;

import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;
import xyz.duckycash.redstoneanywhere.items.RedstoneItem;
import xyz.duckycash.redstoneanywhere.placement.PlacementData;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;
import java.util.List;

public final class PistonListener implements Listener {
    private final RedStoneAnywhere plugin;
    private final PlacementManager placements;
    private final RedstoneItem items;
    private final NamespacedKey supportKey;

    public PistonListener(RedStoneAnywhere plugin, PlacementManager placements) {
        this.plugin = plugin;
        this.placements = placements;
        this.items = new RedstoneItem(plugin);
        this.supportKey = new NamespacedKey(plugin, "support");
    }

    @EventHandler(ignoreCancelled = true)
    public void onExtend(BlockPistonExtendEvent event) {
        destroyAttachments(event.getBlocks(), event.getBlock().getWorld());
    }

    @EventHandler(ignoreCancelled = true)
    public void onRetract(BlockPistonRetractEvent event) {
        destroyAttachments(event.getBlocks(), event.getBlock().getWorld());
    }

    private void destroyAttachments(List<Block> moved, World world) {
        for (Block block : moved) {
            List<PlacementData> attached = placements.getAll().stream()
                .filter(p -> p.worldId().equals(world.getUID()) && p.x() == block.getX()
                    && p.y() == block.getY() && p.z() == block.getZ()).toList();
            if (attached.isEmpty()) continue;
            Location drop = block.getLocation().add(0.5, 0.5, 0.5);
            for (PlacementData p : attached) {
                ItemStack item = items.create(p.component());
                world.dropItemNaturally(drop, item);
                placements.removeAt(block.getLocation(), p.blockFace());
            }
            String prefix = block.getX() + ":" + block.getY() + ":" + block.getZ() + ":";
            for (ItemDisplay display : world.getEntitiesByClass(ItemDisplay.class)) {
                String key = display.getPersistentDataContainer().get(supportKey, PersistentDataType.STRING);
                if (key != null && key.startsWith(prefix)) display.remove();
            }
            plugin.getRedstoneManager().refreshSoon(world, block.getX(), block.getY(), block.getZ());
        }
    }
}
