package xyz.duckycash.redstoneanywhere.redstone;

import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import xyz.duckycash.redstoneanywhere.placement.PlacementData;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;

/**
 * Calculates attenuated wire strength over the plugin's face-mounted network.
 * Native redstone output integration is handled separately; this class never
 * mutates vanilla block data.
 */
public final class PowerManager {
    private static final BlockFace[] DIRECTIONS = {
        BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST,
        BlockFace.WEST, BlockFace.UP, BlockFace.DOWN
    };

    private final ConnectionManager connections;

    public PowerManager(PlacementManager placements, ConnectionManager connections) {
        this.connections = connections;
    }

    public Map<PlacementData, Integer> calculateNetworkPower(World world, PlacementData start) {
        Map<PlacementData, Integer> power = new HashMap<>();
        Queue<PlacementData> queue = new ArrayDeque<>();

        power.put(start, getExternalPower(world, start));
        queue.add(start);

        while (!queue.isEmpty()) {
            PlacementData current = queue.remove();
            int currentPower = power.getOrDefault(current, 0);
            int propagated = Math.max(0, currentPower - 1);

            for (PlacementData neighbor : connections.getConnections(current, world)) {
                int nextPower = Math.max(propagated, getExternalPower(world, neighbor));
                int previousPower = power.getOrDefault(neighbor, -1);
                if (nextPower > previousPower) {
                    power.put(neighbor, nextPower);
                    queue.add(neighbor);
                }
            }
        }
        return Map.copyOf(power);
    }

    private int getExternalPower(World world, PlacementData placement) {
        Block block = world.getBlockAt(placement.x(), placement.y(), placement.z());
        int strongest = 0;
        for (BlockFace face : DIRECTIONS) {
            strongest = Math.max(strongest, block.getRelative(face).getBlockPower());
            if (strongest >= 15) return 15;
        }
        return strongest;
    }
}
