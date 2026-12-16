package xyz.duckycash.redstoneanywhere.listeners;

import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;

public final class BlockPlaceListener implements Listener {
    private static final BlockFace[] FACES = {
        BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST,
        BlockFace.WEST, BlockFace.UP, BlockFace.DOWN
    };

    private final RedStoneAnywhere plugin;
    private final PlacementManager placements;

    public BlockPlaceListener(RedStoneAnywhere plugin, PlacementManager placements) {
        this.plugin = plugin;
        this.placements = placements;
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        Block placed = event.getBlockPlaced();

        // A mounted component occupies the adjacent block space in the direction
        // its support face points. Do not allow a newly placed block to cover it.
        for (BlockFace face : FACES) {
            Block support = placed.getRelative(face.getOppositeFace());
            if (placements.getAt(support.getWorld(), support.getX(), support.getY(),
                support.getZ(), face) != null) {
                event.setCancelled(true);
                return;
            }
        }

        plugin.getServer().getScheduler().runTask(plugin, () ->
            plugin.getRedstoneManager().updateAt(placed.getWorld(), placed.getX(), placed.getY(), placed.getZ())
        );
    }
}
