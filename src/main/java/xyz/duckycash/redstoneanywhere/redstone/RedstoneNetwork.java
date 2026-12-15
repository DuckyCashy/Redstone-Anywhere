package xyz.duckycash.redstoneanywhere.redstone;

import xyz.duckycash.redstoneanywhere.placement.PlacementData;

import java.util.LinkedHashSet;
import java.util.Set;

public record RedstoneNetwork(Set<PlacementData> nodes) {
    public RedstoneNetwork {
        nodes = Set.copyOf(new LinkedHashSet<>(nodes));
    }

    public boolean isEmpty() {
        return nodes.isEmpty();
    }

    public int size() {
        return nodes.size();
    }
}
