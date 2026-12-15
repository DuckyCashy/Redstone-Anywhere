package xyz.duckycash.redstoneanywhere.redstone;

import org.bukkit.World;
import xyz.duckycash.redstoneanywhere.placement.PlacementData;

import java.util.Map;

public final class RedstoneUpdater {
    private final PowerManager powerManager;

    public RedstoneUpdater(PowerManager powerManager) {
        this.powerManager = powerManager;
    }

    public Map<PlacementData, Integer> update(World world, PlacementData placement) {
        return powerManager.calculateNetworkPower(world, placement);
    }
}
