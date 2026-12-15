package xyz.duckycash.redstoneanywhere.placement;

import org.bukkit.block.BlockFace;

import java.util.UUID;

public record PlacementData(UUID worldId, int x, int y, int z, String component, String face) {
    public PlacementData(UUID worldId, int x, int y, int z, String component) {
        this(worldId, x, y, z, component, BlockFace.UP.name());
    }

    public BlockFace blockFace() {
        try {
            return BlockFace.valueOf(face);
        } catch (IllegalArgumentException | NullPointerException exception) {
            return BlockFace.UP;
        }
    }

    public String storageKey() {
        return worldId + ":" + x + ":" + y + ":" + z + ":" + face;
    }
}
