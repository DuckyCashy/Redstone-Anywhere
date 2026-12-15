package xyz.duckycash.redstoneanywhere.redstone;

import org.bukkit.block.BlockFace;

import java.util.Arrays;

/**
 * Four tangent connection flags and a 0-15 power value for one mounted face.
 * This is an independent representation of the face state used by the
 * upstream mod; no upstream implementation code is included.
 */
public final class FaceState {
    private final boolean[] sides;
    private final int power;

    public FaceState(boolean north, boolean east, boolean south, boolean west, int power) {
        this.sides = new boolean[]{north, east, south, west};
        this.power = Math.max(0, Math.min(15, power));
    }

    public static FaceState empty(int power) {
        return new FaceState(false, false, false, false, power);
    }

    public static int sideIndex(BlockFace mountedFace, BlockFace side) {
        if (sameAxis(mountedFace, side))
            throw new IllegalArgumentException("Side must be tangent to the mounted face.");
        return switch (mountedFace) {
            case UP -> switch (side) {
                case SOUTH -> 0; case WEST -> 1; case NORTH -> 2; case EAST -> 3;
                default -> throw new IllegalArgumentException("Invalid tangent direction.");
            };
            case DOWN -> switch (side) {
                case NORTH -> 0; case WEST -> 1; case SOUTH -> 2; case EAST -> 3;
                default -> throw new IllegalArgumentException("Invalid tangent direction.");
            };
            case NORTH -> switch (side) {
                case DOWN -> 0; case EAST -> 1; case UP -> 2; case WEST -> 3;
                default -> throw new IllegalArgumentException("Invalid tangent direction.");
            };
            case SOUTH -> switch (side) {
                case DOWN -> 0; case WEST -> 1; case UP -> 2; case EAST -> 3;
                default -> throw new IllegalArgumentException("Invalid tangent direction.");
            };
            case EAST -> switch (side) {
                case DOWN -> 0; case SOUTH -> 1; case UP -> 2; case NORTH -> 3;
                default -> throw new IllegalArgumentException("Invalid tangent direction.");
            };
            case WEST -> switch (side) {
                case DOWN -> 0; case NORTH -> 1; case UP -> 2; case SOUTH -> 3;
                default -> throw new IllegalArgumentException("Invalid tangent direction.");
            };
            default -> throw new IllegalArgumentException("Mounted face must be cardinal.");
        };
    }

    public boolean connected(int side) {
        return sides[side];
    }

    public boolean connected(BlockFace mountedFace, BlockFace side) {
        return connected(sideIndex(mountedFace, side));
    }

    public int power() {
        return power;
    }

    public FaceState withConnection(int side, boolean value) {
        boolean[] next = Arrays.copyOf(sides, sides.length);
        next[side] = value;
        return new FaceState(next[0], next[1], next[2], next[3], power);
    }

    public FaceState withPower(int value) {
        return new FaceState(sides[0], sides[1], sides[2], sides[3], value);
    }

    private static boolean sameAxis(BlockFace a, BlockFace b) {
        return (a.getModX() != 0 && b.getModX() != 0)
            || (a.getModY() != 0 && b.getModY() != 0)
            || (a.getModZ() != 0 && b.getModZ() != 0);
    }
}
