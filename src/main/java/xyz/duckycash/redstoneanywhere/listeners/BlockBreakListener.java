package xyz.duckycash.redstoneanywhere.listeners;

import org.bukkit.NamespacedKey;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.persistence.PersistentDataType;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;

public final class BlockBreakListener implements Listener {
    private final RedStoneAnywhere plugin;
    private final PlacementManager placements;

    public BlockBreakListener(RedStoneAnywhere plugin, PlacementManager placements) {
        this.plugin = plugin;
        this.placements = placements;
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        var block = event.getBlock();
        String prefix = block.getX() + ":" + block.getY() + ":" + block.getZ() + ":";
        NamespacedKey supportKey = new NamespacedKey(plugin, "support");
        for (ItemDisplay display : block.getWorld().getEntitiesByClass(ItemDisplay.class)) {
            String support = display.getPersistentDataContainer().get(supportKey, PersistentDataType.STRING);
            if (support != null && support.startsWith(prefix)) display.remove();
        }
        placements.removeAt(block.getLocation());
    }
}
