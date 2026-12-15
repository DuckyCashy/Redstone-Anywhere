package xyz.duckycash.redstoneanywhere.listeners;

import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;
import xyz.duckycash.redstoneanywhere.items.RedstoneItem;
import xyz.duckycash.redstoneanywhere.placement.PlacementData;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;

import java.util.List;

public final class BlockBreakListener implements Listener {
    private final RedStoneAnywhere plugin;
    private final PlacementManager placements;
    private final RedstoneItem items;
    private final NamespacedKey supportKey;

    public BlockBreakListener(RedStoneAnywhere plugin, PlacementManager placements) {
        this.plugin = plugin;
        this.placements = placements;
        this.items = new RedstoneItem(plugin);
        this.supportKey = new NamespacedKey(plugin, "support");
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        List<PlacementData> attached = placements.getAll().stream()
            .filter(data -> data.worldId().equals(block.getWorld().getUID())
                && data.x() == block.getX()
                && data.y() == block.getY()
                && data.z() == block.getZ())
            .toList();

        if (attached.isEmpty()) return;

        Location dropLocation = block.getLocation().add(0.5, 0.5, 0.5);
        for (PlacementData placement : attached) {
            ItemStack drop = items.create(placement.component());
            block.getWorld().dropItemNaturally(dropLocation, drop);
            placements.removeAt(block.getLocation(), placement.blockFace());
        }

        String prefix = block.getX() + ":" + block.getY() + ":" + block.getZ() + ":";
        for (ItemDisplay display : block.getWorld().getEntitiesByClass(ItemDisplay.class)) {
            String stored = display.getPersistentDataContainer().get(supportKey, PersistentDataType.STRING);
            if (stored != null && stored.startsWith(prefix)) display.remove();
        }
    }
}
