package xyz.duckycash.redstoneanywhere.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockRedstoneEvent;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;

public final class RedstoneListener implements Listener {
    private final RedStoneAnywhere plugin;

    public RedstoneListener(RedStoneAnywhere plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onRedstoneChange(BlockRedstoneEvent event) {
        if (event.getOldCurrent() == event.getNewCurrent()) return;
        var block = event.getBlock();
        plugin.getServer().getScheduler().runTask(plugin, () ->
            plugin.getRedstoneManager().updateAt(block.getWorld(), block.getX(), block.getY(), block.getZ())
        );
    }
}
