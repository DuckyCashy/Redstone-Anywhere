package xyz.duckycash.redstoneanywhere.placement;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;

public final class PlacementValidator {
    private PlacementValidator() {
    }

    public static boolean isValidSupport(Block support, BlockFace face, boolean requireSolidSupport) {
        if (support == null || face == null || face.getModX() == 0 && face.getModY() == 0 && face.getModZ() == 0)
            return false;
        if (support.getType().isAir() || support.isLiquid())
            return false;
        if (!requireSolidSupport)
            return true;
        return support.getType().isSolid() && support.getType() != Material.BARRIER;
    }
}
