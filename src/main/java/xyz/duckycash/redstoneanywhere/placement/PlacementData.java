package xyz.duckycash.redstoneanywhere.placement;

import org.bukkit.block.BlockFace;
import java.util.UUID;

public record PlacementData(UUID worldId, int x, int y, int z, String component,
                             String face, String facing, int delay, boolean subtractMode) {
    public PlacementData(UUID worldId, int x, int y, int z, String component, String face) {
        this(worldId, x, y, z, component, face, "NORTH", 1, false);
    }

    public PlacementData(UUID worldId, int x, int y, int z, String component) {
        this(worldId, x, y, z, component, BlockFace.UP.name(), "NORTH", 1, false);
    }

    public BlockFace blockFace() {
        return parseFace(face, BlockFace.UP);
    }

    public BlockFace facingFace() {
        return parseFace(facing, BlockFace.NORTH);
    }

    private static BlockFace parseFace(String value, BlockFace fallback) {
        try {
            BlockFace parsed = BlockFace.valueOf(value);
            return switch (parsed) {
                case NORTH, SOUTH, EAST, WEST, UP, DOWN -> parsed;
                default -> fallback;
            };
        } catch (IllegalArgumentException | NullPointerException exception) {
            return fallback;
        }
    }

    public String storageKey() {
        return worldId + ":" + x + ":" + y + ":" + z + ":" + face;
    }

    public PlacementData withDelay(int value) {
        return new PlacementData(worldId, x, y, z, component, face, facing,
            Math.max(1, Math.min(4, value)), subtractMode);
    }

    public PlacementData withSubtractMode(boolean value) {
        return new PlacementData(worldId, x, y, z, component, face, facing, delay, value);
    }
}
