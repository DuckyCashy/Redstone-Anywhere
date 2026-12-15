package xyz.duckycash.redstoneanywhere.placement;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import xyz.duckycash.redstoneanywhere.utils.DirectionUtils;

public final class PlacementValidator {
    private PlacementValidator() {}

    public static boolean isValidSupport(Block support, BlockFace face, boolean requireSolidSupport) {
        if (support == null || !DirectionUtils.isCardinal(face)) return false;
        if (support.getType().isAir() || support.isLiquid()) return false;
        if (support.getType() == Material.BARRIER || support.getType() == Material.MOVING_PISTON) return false;
        return !requireSolidSupport || support.getType().isSolid();
    }
}
