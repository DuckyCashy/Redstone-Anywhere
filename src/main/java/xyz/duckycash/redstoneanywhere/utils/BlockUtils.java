package xyz.duckycash.redstoneanywhere.utils;

import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;

public final class BlockUtils {
    private BlockUtils() {}

    public static boolean isUsableSupport(Block block) {
        return block != null && !block.getType().isAir() && !block.isLiquid() && block.getType().isSolid();
    }

    public static boolean isFaceExposed(Block block, BlockFace face) {
        return block != null && face != null && !block.getRelative(face).getType().isSolid();
    }
}
