package xyz.duckycash.redstoneanywhere.placement;

import java.util.UUID;

public record PlacementData(UUID worldId, int x, int y, int z, String component) {
    public String storageKey() {
        return worldId + ":" + x + ":" + y + ":" + z;
    }
}
