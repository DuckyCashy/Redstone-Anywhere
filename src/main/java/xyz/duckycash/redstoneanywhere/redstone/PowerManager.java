package xyz.duckycash.redstoneanywhere.redstone;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import xyz.duckycash.redstoneanywhere.placement.PlacementData;
import java.util.*;
import java.util.function.ToIntFunction;

public final class PowerManager {
    private static final BlockFace[] DIRECTIONS = {BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST,
        BlockFace.WEST, BlockFace.UP, BlockFace.DOWN};
    private final ConnectionManager connections;
    private final ToIntFunction<Location> customPower;
    public PowerManager(ConnectionManager connections, ToIntFunction<Location> customPower) {
        this.connections = connections;
        this.customPower = customPower;
    }
    public Map<PlacementData, Integer> calculateNetworkPower(World world, PlacementData start) {
        if (world == null || start == null) return Map.of();
        Map<PlacementData, Integer> power = new HashMap<>();
        Queue<PlacementData> queue = new ArrayDeque<>();
        power.put(start, externalPower(world, start));
        queue.add(start);
        while (!queue.isEmpty()) {
            PlacementData current = queue.remove();
            int propagated = Math.max(0, power.getOrDefault(current, 0) - 1);
            for (PlacementData neighbor : connections.getConnections(current, world)) {
                int next = Math.max(propagated, externalPower(world, neighbor));
                if (next > power.getOrDefault(neighbor, -1)) {
                    power.put(neighbor, next);
                    queue.add(neighbor);
                }
            }
        }
        return Map.copyOf(power);
    }
    private int externalPower(World world, PlacementData placement) {
        int x = RedstoneManager.virtualX(placement), y = RedstoneManager.virtualY(placement),
            z = RedstoneManager.virtualZ(placement);
        int strongest = 0;
        for (BlockFace face : DIRECTIONS) {
            Block neighbor = world.getBlockAt(x + face.getModX(), y + face.getModY(), z + face.getModZ());
            strongest = Math.max(strongest, Math.max(neighbor.getBlockPower(),
                customPower.applyAsInt(neighbor.getLocation())));
            if (strongest >= 15) return 15;
        }
        return strongest;
    }
}
