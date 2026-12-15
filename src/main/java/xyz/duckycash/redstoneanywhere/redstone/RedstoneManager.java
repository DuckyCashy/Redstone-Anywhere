package xyz.duckycash.redstoneanywhere.redstone;

import org.bukkit.World;
import xyz.duckycash.redstoneanywhere.placement.PlacementData;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class RedstoneManager {
    private final PlacementManager placements;
    private final ConnectionManager connections;
    private final RedstoneUpdater updater;
    private final Map<PlacementData, Integer> lastPower = new ConcurrentHashMap<>();

    public RedstoneManager(PlacementManager placements) {
        this.placements = placements;
        this.connections = new ConnectionManager(placements);
        this.updater = new RedstoneUpdater(new PowerManager(placements, connections));
    }

    public Map<PlacementData, Integer> update(World world, PlacementData placement) {
        Map<PlacementData, Integer> calculated = updater.update(world, placement);
        lastPower.putAll(calculated);
        return calculated;
    }

    /** Recalculates the dust network touching a changed block and its neighbours. */
    public Map<PlacementData, Integer> updateAt(World world, int x, int y, int z) {
        Map<PlacementData, Integer> changed = new HashMap<>();
        for (PlacementData placement : placements.getAll()) {
            if (!placement.worldId().equals(world.getUID()) || !"dust".equals(placement.component()))
                continue;
            int distance = Math.abs(placement.x() - x)
                + Math.abs(placement.y() - y)
                + Math.abs(placement.z() - z);
            if (distance > 1) continue;
            changed.putAll(update(world, placement));
        }
        return Map.copyOf(changed);
    }

    public int getPower(PlacementData placement) {
        return lastPower.getOrDefault(placement, 0);
    }

    public ConnectionManager getConnections() {
        return connections;
    }

    public void forgetWorld(UUID worldId) {
        lastPower.keySet().removeIf(placement -> placement.worldId().equals(worldId));
    }
}
