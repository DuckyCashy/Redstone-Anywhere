package xyz.duckycash.redstoneanywhere.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;

public final class BlockBreakListener implements Listener {
    private final PlacementManager placements;

    public BlockBreakListener(PlacementManager placements) {
        this.placements = placements;
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        placements.removeAt(event.getBlock().getLocation());
    }
}
