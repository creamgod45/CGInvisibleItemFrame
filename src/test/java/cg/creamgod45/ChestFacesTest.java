package cg.creamgod45;

import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Chest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ChestFacesTest {
    @Test
    void leftAndRightHalves() {
        assertEquals(BlockFace.EAST, ChestFaces.otherHalf(BlockFace.NORTH, Chest.Type.LEFT));
        assertEquals(BlockFace.WEST, ChestFaces.otherHalf(BlockFace.NORTH, Chest.Type.RIGHT));
        assertEquals(BlockFace.NORTH, ChestFaces.otherHalf(BlockFace.WEST, Chest.Type.LEFT));
        assertEquals(BlockFace.SOUTH, ChestFaces.otherHalf(BlockFace.WEST, Chest.Type.RIGHT));
    }

    @Test
    void singleChestHasNoOtherHalf() {
        assertNull(ChestFaces.otherHalf(BlockFace.NORTH, Chest.Type.SINGLE));
        assertNull(ChestFaces.otherHalf(BlockFace.UP, Chest.Type.LEFT));
    }
}
