package xyz.duckycash.redstoneanywhere.utils;

import org.bukkit.block.BlockFace;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DirectionUtilsTest {
    @Test
    void tangentFacesArePerpendicular() {
        assertTrue(DirectionUtils.arePerpendicular(BlockFace.NORTH, BlockFace.UP));
        assertTrue(DirectionUtils.arePerpendicular(BlockFace.EAST, BlockFace.DOWN));
        assertFalse(DirectionUtils.arePerpendicular(BlockFace.NORTH, BlockFace.SOUTH));
        assertFalse(DirectionUtils.arePerpendicular(BlockFace.UP, BlockFace.DOWN));
    }

    @Test
    void convertsOnlyCardinalUnitOffsets() {
        assertEquals(BlockFace.EAST, DirectionUtils.fromDelta(1, 0, 0));
        assertEquals(BlockFace.DOWN, DirectionUtils.fromDelta(0, -1, 0));
        assertEquals(BlockFace.NORTH, DirectionUtils.fromDelta(0, 0, -1));
        assertThrows(IllegalArgumentException.class,
            () -> DirectionUtils.fromDelta(1, 1, 0));
    }
}
