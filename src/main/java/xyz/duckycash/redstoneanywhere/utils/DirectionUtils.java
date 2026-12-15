package xyz.duckycash.redstoneanywhere.utils;

import org.bukkit.block.BlockFace;

import java.util.List;

public final class DirectionUtils {
    public static final List<BlockFace> CARDINAL_FACES = List.of(
        BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH,
        BlockFace.WEST, BlockFace.UP, BlockFace.DOWN
    );

    private DirectionUtils() {}

    public static boolean isCardinal(BlockFace face) {
        return CARDINAL_FACES.contains(face);
    }

    public static boolean arePerpendicular(BlockFace first, BlockFace second) {
        return !sameAxis(first, second);
    }

    public static boolean sameAxis(BlockFace first, BlockFace second) {
        return (first.getModX() != 0 && second.getModX() != 0)
            || (first.getModY() != 0 && second.getModY() != 0)
            || (first.getModZ() != 0 && second.getModZ() != 0);
    }

    public static BlockFace fromDelta(int x, int y, int z) {
        if (x == 1 && y == 0 && z == 0) return BlockFace.EAST;
        if (x == -1 && y == 0 && z == 0) return BlockFace.WEST;
        if (x == 0 && y == 1 && z == 0) return BlockFace.UP;
        if (x == 0 && y == -1 && z == 0) return BlockFace.DOWN;
        if (x == 0 && y == 0 && z == 1) return BlockFace.SOUTH;
        if (x == 0 && y == 0 && z == -1) return BlockFace.NORTH;
        throw new IllegalArgumentException("Expected a one-block cardinal offset.");
    }
}
