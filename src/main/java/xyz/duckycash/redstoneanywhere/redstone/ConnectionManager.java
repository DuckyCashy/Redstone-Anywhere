package xyz.duckycash.redstoneanywhere.redstone;

import org.bukkit.World;
import org.bukkit.block.BlockFace;
import xyz.duckycash.redstoneanywhere.placement.PlacementData;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;
import xyz.duckycash.redstoneanywhere.utils.DirectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Face-aware wire adjacency. Wires connect along their mounted plane and
 * around a shared support block when two mounted faces meet at an edge.
 */
public final class ConnectionManager {
    private final PlacementManager placements;

    public ConnectionManager(PlacementManager placements) {
        this.placements = placements;
    }

    public List<PlacementData> getConnections(PlacementData source, World world) {
        if (!"dust".equals(source.component())) return List.of();

        List<PlacementData> connected = new ArrayList<>(8);
        BlockFace normal = source.blockFace();

        // Four directions tangent to the current mounted face.
        for (BlockFace direction : DirectionUtils.CARDINAL_FACES) {
            if (!DirectionUtils.arePerpendicular(direction, normal)) continue;
            addDust(connected, placements.getAt(
                world,
                source.x() + direction.getModX(),
                source.y() + direction.getModY(),
                source.z() + direction.getModZ(),
                normal
            ));
        }

        // A dust component can turn onto another face of the same support block.
        for (BlockFace otherFace : DirectionUtils.CARDINAL_FACES) {
            if (otherFace == normal || isOpposite(otherFace, normal)) continue;
            addDust(connected, placements.getAt(world, source.x(), source.y(), source.z(), otherFace));
        }
        return List.copyOf(connected);
    }

    public boolean areConnected(PlacementData first, PlacementData second) {
        if (!first.worldId().equals(second.worldId())
            || !"dust".equals(first.component())
            || !"dust".equals(second.component())) return false;

        int dx = second.x() - first.x();
        int dy = second.y() - first.y();
        int dz = second.z() - first.z();
        if (dx == 0 && dy == 0 && dz == 0) {
            return first.blockFace() != second.blockFace()
                && !isOpposite(second.blockFace(), first.blockFace());
        }
        if (first.blockFace() != second.blockFace()) return false;
        if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) != 1) return false;
        return DirectionUtils.arePerpendicular(DirectionUtils.fromDelta(dx, dy, dz), first.blockFace());
    }

    private static boolean isOpposite(BlockFace first, BlockFace second) {
        return first.getModX() == -second.getModX()
            && first.getModY() == -second.getModY()
            && first.getModZ() == -second.getModZ();
    }

    private static void addDust(List<PlacementData> result, PlacementData candidate) {
        if (candidate != null && "dust".equals(candidate.component()) && !result.contains(candidate))
            result.add(candidate);
    }
}
