package xyz.duckycash.redstoneanywhere.redstone;

import org.bukkit.block.BlockFace;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class FaceStateTest {
    @Test
    void everyMountedFaceHasFourUniqueTangentSides() {
        for (BlockFace mounted : new BlockFace[]{
            BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH,
            BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST
        }) {
            Set<Integer> indices = new HashSet<>();
            for (BlockFace side : new BlockFace[]{
                BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH,
                BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST
            }) {
                if (side.getModX() * mounted.getModX()
                    + side.getModY() * mounted.getModY()
                    + side.getModZ() * mounted.getModZ() == 0) {
                    indices.add(FaceState.sideIndex(mounted, side));
                }
            }
            assertEquals(Set.of(0, 1, 2, 3), indices, mounted.name());
        }
    }

    @Test
    void rejectsDirectionParallelToMountedFace() {
        assertThrows(IllegalArgumentException.class,
            () -> FaceState.sideIndex(BlockFace.NORTH, BlockFace.SOUTH));
        assertThrows(IllegalArgumentException.class,
            () -> FaceState.sideIndex(BlockFace.UP, BlockFace.DOWN));
    }

    @Test
    void powerIsClampedToRedstoneRange() {
        assertEquals(0, FaceState.empty(-5).power());
        assertEquals(15, FaceState.empty(30).power());
    }
}
