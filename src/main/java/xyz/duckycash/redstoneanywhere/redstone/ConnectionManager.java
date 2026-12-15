package xyz.duckycash.redstoneanywhere.redstone;

import org.bukkit.World;
import org.bukkit.block.BlockFace;
import xyz.duckycash.redstoneanywhere.placement.PlacementData;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;
import xyz.duckycash.redstoneanywhere.utils.DirectionUtils;
import java.util.ArrayList;
import java.util.List;

public final class ConnectionManager {
    private final PlacementManager placements;
    public ConnectionManager(PlacementManager placements) { this.placements = placements; }

    public List<PlacementData> getConnections(PlacementData source, World world) {
        if (!"dust".equals(source.component())) return List.of();
        List<PlacementData> connected = new ArrayList<>(10);
        for (PlacementData candidate : placements.getAll()) {
            if (candidate.equals(source) || !candidate.worldId().equals(source.worldId())
                || !"dust".equals(candidate.component())) continue;
            if (areConnected(source, candidate)) connected.add(candidate);
        }
        return List.copyOf(connected);
    }

    public boolean areConnected(PlacementData first, PlacementData second) {
        if (!first.worldId().equals(second.worldId()) || !"dust".equals(first.component())
            || !"dust".equals(second.component())) return false;

        // Multiple faces of one support block are the equivalent of one multi-face dust block.
        if (first.x() == second.x() && first.y() == second.y() && first.z() == second.z())
            return first.blockFace() != second.blockFace() && !opposite(first.blockFace(), second.blockFace());

        int dx = RedstoneManager.virtualX(second) - RedstoneManager.virtualX(first);
        int dy = RedstoneManager.virtualY(second) - RedstoneManager.virtualY(first);
        int dz = RedstoneManager.virtualZ(second) - RedstoneManager.virtualZ(first);
        if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) != 1) return false;
        BlockFace direction = DirectionUtils.fromDelta(dx, dy, dz);
        return tangent(first.blockFace(), direction) && tangent(second.blockFace(), opposite(direction));
    }

    private static boolean tangent(BlockFace normal, BlockFace direction) {
        return normal.getModX() * direction.getModX() + normal.getModY() * direction.getModY()
            + normal.getModZ() * direction.getModZ() == 0;
    }
    private static boolean opposite(BlockFace first, BlockFace second) {
        return first.getModX() == -second.getModX() && first.getModY() == -second.getModY()
            && first.getModZ() == -second.getModZ();
    }
    private static BlockFace opposite(BlockFace face) {
        return switch (face) {
            case NORTH -> BlockFace.SOUTH; case SOUTH -> BlockFace.NORTH;
            case EAST -> BlockFace.WEST; case WEST -> BlockFace.EAST;
            case UP -> BlockFace.DOWN; case DOWN -> BlockFace.UP;
            default -> BlockFace.SELF;
        };
    }
}
