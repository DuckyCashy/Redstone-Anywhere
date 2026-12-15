package xyz.duckycash.redstoneanywhere.redstone;

import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import xyz.duckycash.redstoneanywhere.placement.PlacementData;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * Calculates attenuated wire strength over the plugin's face-mounted network.
 * Native redstone output integration is handled separately; this class never
 * mutates vanilla block data.
 */
public final class PowerManager {
    private final PlacementManager placements;
    private final ConnectionManager connections;

    public PowerManager(PlacementManager placements, ConnectionManager connections) {
        this.placements = placements;
        this.connections = connections;
    }

    public Map<PlacementData, Integer> calculateNetworkPower(World world, PlacementData start) {
        Map<PlacementData, Integer> power = new HashMap<>();
        Queue<PlacementData> queue = new ArrayDeque<>();
        Set<PlacementData> visited = new HashSet<>();
        queue.add(start);
        visited.add(start);
        power.put(start, getExternalPower(world, start));

        while (!queue.isEmpty()) {
            PlacementData current = queue.remove();
            int currentPower = power.getOrDefault(current, 0);
            for (PlacementData neighbor : connections.getConnections(current, world)) {
                if (!visited.add(neighbor)) continue;
                int incoming = Math.max(0, currentPower - 1);
                int external = getExternalPower(world, neighbor);
                power.put(neighbor, Math.max(incoming, external));
                queue.add(neighbor);
            }
        }
        return Map.copyOf(power);
    }

    private int getExternalPower(World world, PlacementData placement) {
        Block block = world.getBlockAt(placement.x(), placement.y(), placement.z());
        int strongest = 0;
        for (BlockFace face : BlockFace.values()) {
            if (face.getModX() == 0 && face.getModY() == 0 && face.getModZ() == 0) continue;
            Block neighbor = block.getRelative(face);
            strongest = Math.max(strongest, neighbor.getBlockPower());
            if (strongest >= 15) return 15;
        }
        return strongest;
    }
}
