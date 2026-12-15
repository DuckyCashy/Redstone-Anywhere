package xyz.duckycash.redstoneanywhere.redstone;

import org.bukkit.World;
import xyz.duckycash.redstoneanywhere.placement.PlacementData;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;

import java.util.Map;

public final class RedstoneManager {
    private final ConnectionManager connections;
    private final RedstoneUpdater updater;

    public RedstoneManager(PlacementManager placements) {
        this.connections = new ConnectionManager(placements);
        this.updater = new RedstoneUpdater(new PowerManager(placements, connections));
    }

    public Map<PlacementData, Integer> update(World world, PlacementData placement) {
        return updater.update(world, placement);
    }

    public ConnectionManager getConnections() {
        return connections;
    }
}
