package xyz.duckycash.redstoneanywhere.redstone;

import org.bukkit.World;
import org.bukkit.block.BlockFace;
import xyz.duckycash.redstoneanywhere.placement.PlacementData;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds the four-neighbour graph on a mounted plane.
 * A mounted face's normal is excluded; all remaining cardinal directions lie
 * in the component's plane.
 */
public final class ConnectionManager {
    private static final BlockFace[] DIRECTIONS = {
        BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH,
        BlockFace.WEST, BlockFace.UP, BlockFace.DOWN
    };

    private final PlacementManager placements;

    public ConnectionManager(PlacementManager placements) {
        this.placements = placements;
    }

    public List<PlacementData> getConnections(PlacementData source, World world) {
        List<PlacementData> connected = new ArrayList<>(4);
        BlockFace normal = source.blockFace();

        for (BlockFace direction : DIRECTIONS) {
            if (sameAxis(direction, normal)) continue;

            PlacementData neighbor = placements.getAt(
                world,
                source.x() + direction.getModX(),
                source.y() + direction.getModY(),
                source.z() + direction.getModZ(),
                normal
            );
            if (neighbor != null) connected.add(neighbor);
        }
        return List.copyOf(connected);
    }

    public boolean areConnected(PlacementData first, PlacementData second) {
        if (!first.worldId().equals(second.worldId()) || first.blockFace() != second.blockFace())
            return false;

        int dx = second.x() - first.x();
        int dy = second.y() - first.y();
        int dz = second.z() - first.z();
        if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) != 1)
            return false;

        BlockFace direction = directionFromDelta(dx, dy, dz);
        return !sameAxis(direction, first.blockFace());
    }

    private static boolean sameAxis(BlockFace first, BlockFace second) {
        return (first.getModX() != 0 && second.getModX() != 0)
            || (first.getModY() != 0 && second.getModY() != 0)
            || (first.getModZ() != 0 && second.getModZ() != 0);
    }

    private static BlockFace directionFromDelta(int x, int y, int z) {
        if (x > 0) return BlockFace.EAST;
        if (x < 0) return BlockFace.WEST;
        if (y > 0) return BlockFace.UP;
        if (y < 0) return BlockFace.DOWN;
        if (z > 0) return BlockFace.SOUTH;
        return BlockFace.NORTH;
    }
}
