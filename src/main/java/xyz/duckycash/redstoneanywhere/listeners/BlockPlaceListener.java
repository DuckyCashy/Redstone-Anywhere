package xyz.duckycash.redstoneanywhere.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;

public final class BlockPlaceListener implements Listener {
    private final RedStoneAnywhere plugin;

    public BlockPlaceListener(RedStoneAnywhere plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        var block = event.getBlockPlaced();
        plugin.getServer().getScheduler().runTask(plugin, () ->
            plugin.getRedstoneManager().updateAt(block.getWorld(), block.getX(), block.getY(), block.getZ())
        );
    }
}
