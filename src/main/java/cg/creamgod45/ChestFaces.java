package cg.creamgod45;

import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Chest;

/** 大箱子另一半所在的方向。 */
public final class ChestFaces {

    private ChestFaces() {
    }

    /** 單箱或非水平方向回傳 null。 */
    public static BlockFace otherHalf(BlockFace facing, Chest.Type type) {
        if (type == Chest.Type.LEFT) {
            return switch (facing) {
                case NORTH -> BlockFace.EAST;
                case SOUTH -> BlockFace.WEST;
                case WEST -> BlockFace.NORTH;
                case EAST -> BlockFace.SOUTH;
                default -> null;
            };
        }
        if (type == Chest.Type.RIGHT) {
            return switch (facing) {
                case NORTH -> BlockFace.WEST;
                case SOUTH -> BlockFace.EAST;
                case WEST -> BlockFace.SOUTH;
                case EAST -> BlockFace.NORTH;
                default -> null;
            };
        }
        return null;
    }
}
