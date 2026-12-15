package xyz.duckycash.redstoneanywhere.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;

public final class PlayerInteractListener implements Listener {
    private final RedStoneAnywhere plugin;
    private final PlacementManager placements;

    public PlayerInteractListener(RedStoneAnywhere plugin, PlacementManager placements) {
        this.plugin = plugin;
        this.placements = placements;
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        // Custom placement is implemented separately from vanilla placement so the
        // eventual wall/ceiling representation does not overwrite normal redstone.
    }
}
