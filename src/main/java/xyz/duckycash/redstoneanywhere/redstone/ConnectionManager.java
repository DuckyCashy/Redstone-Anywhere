package xyz.duckycash.redstoneanywhere.redstone;

import org.bukkit.World;
import org.bukkit.block.BlockFace;
import xyz.duckycash.redstoneanywhere.placement.PlacementData;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Face-aware adjacency rules for the simulated wire graph.
 * Connections are checked in the four directions tangent to each mounted face.
 */
public final class ConnectionManager {
    private static final BlockFace[] FACES = {
        BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST, BlockFace.UP, BlockFace.DOWN
    };

    private final PlacementManager placements;

    public ConnectionManager(PlacementManager placements) {
        this.placements = placements;
    }

    public List<PlacementData> getConnections(PlacementData source, World world) {
        List<PlacementData> connected = new ArrayList<>(4);
        BlockFace mountedFace = source.blockFace();
        for (BlockFace direction : FACES) {
            if (direction.getAxis() == mountedFace.getAxis()) continue;
            PlacementData neighbor = placements.getAt(
                world,
                source.x() + direction.getModX(),
                source.y() + direction.getModY(),
                source.z() + direction.getModZ(),
                mountedFace
            );
            if (neighbor != null) connected.add(neighbor);
        }
        return List.copyOf(connected);
    }

    public boolean areConnected(PlacementData first, PlacementData second) {
        if (!first.worldId().equals(second.worldId()) || first.blockFace() != second.blockFace())
            return false;
        int dx = Math.abs(first.x() - second.x());
        int dy = Math.abs(first.y() - second.y());
        int dz = Math.abs(first.z() - second.z());
        int distance = dx + dy + dz;
        return distance == 1 && (first.blockFace().getAxis() == org.bukkit.Axis.X ? dx == 0
            : first.blockFace().getAxis() == org.bukkit.Axis.Y ? dy == 0 : dz == 0);
    }
}
