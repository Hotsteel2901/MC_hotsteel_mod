package com.hotsteel.content.block;

import com.hotsteel.registry.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Finds and lights the mod's fixed 5x5 Molten Portal frame.
 * <p>
 * The frame is made of Blocks of Hot Steel (or Molten Steel); the interior is a
 * 3x3 opening. Unlike the vanilla portal shape, the size is fixed, which keeps
 * the ritual readable and the destination platform easy to build in the Molten
 * Realm. The igniter can be used on any frame block within four blocks of the
 * frame's bottom-centre block.
 */
public final class MoltenPortalShape {

    private MoltenPortalShape() {}

    /** Half-width of the frame: 2 blocks left and right of the centre column. */
    private static final int FRAME_RADIUS = 2;
    /** Interior half-width: 1 block left and right of the centre column. */
    private static final int INNER_RADIUS = 1;
    /** Interior height: three blocks. */
    private static final int INNER_HEIGHT = 3;
    /** How far from the clicked block we search for a frame. */
    private static final int SEARCH_RADIUS = 4;

    /**
     * Tries to find a frame around {@code clicked} and fills its interior with
     * portal blocks. Server side only.
     *
     * @return true if a portal was lit (or was already lit)
     */
    public static boolean tryIgnite(Level level, BlockPos clicked) {
        if (level.isClientSide) {
            return false;
        }
        for (int dy = -SEARCH_RADIUS; dy <= SEARCH_RADIUS; dy++) {
            for (int dx = -SEARCH_RADIUS; dx <= SEARCH_RADIUS; dx++) {
                for (int dz = -SEARCH_RADIUS; dz <= SEARCH_RADIUS; dz++) {
                    BlockPos base = clicked.offset(dx, dy, dz);
                    if (tryAxis(level, base, Direction.Axis.X)) {
                        return true;
                    }
                    if (tryAxis(level, base, Direction.Axis.Z)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean tryAxis(Level level, BlockPos base, Direction.Axis axis) {
        // The base is the bottom-centre frame block; the portal plane is
        // X-Y for axis X and Z-Y for axis Z.
        if (!isFrame(level.getBlockState(base))) {
            return false;
        }
        // Bottom row and top row.
        for (int i = -FRAME_RADIUS; i <= FRAME_RADIUS; i++) {
            if (!isFrame(level.getBlockState(offset(base, axis, i, 0)))
                || !isFrame(level.getBlockState(offset(base, axis, i, FRAME_RADIUS + 2)))) {
                return false;
            }
        }
        // Side columns and the 3x3 interior.
        boolean alreadyLit = true;
        for (int y = 1; y <= INNER_HEIGHT; y++) {
            if (!isFrame(level.getBlockState(offset(base, axis, -FRAME_RADIUS, y)))
                || !isFrame(level.getBlockState(offset(base, axis, FRAME_RADIUS, y)))) {
                return false;
            }
            for (int i = -INNER_RADIUS; i <= INNER_RADIUS; i++) {
                BlockPos inner = offset(base, axis, i, y);
                BlockState state = level.getBlockState(inner);
                if (!state.isAir() && !state.canBeReplaced() && !state.is(ModBlocks.MOLTEN_PORTAL)) {
                    return false;
                }
                if (!state.is(ModBlocks.MOLTEN_PORTAL)) {
                    alreadyLit = false;
                }
            }
        }
        if (alreadyLit) {
            return true;
        }
        for (int y = 1; y <= INNER_HEIGHT; y++) {
            for (int i = -INNER_RADIUS; i <= INNER_RADIUS; i++) {
                level.setBlockAndUpdate(offset(base, axis, i, y),
                    ModBlocks.MOLTEN_PORTAL.defaultBlockState().setValue(MoltenPortalBlock.AXIS, axis));
            }
        }
        return true;
    }

    /**
     * Offsets within the portal plane: for axis X, i moves along X; for axis Z,
     * i moves along Z. y moves vertically.
     */
    private static BlockPos offset(BlockPos base, Direction.Axis axis, int i, int y) {
        return axis == Direction.Axis.X
            ? base.offset(i, y, 0)
            : base.offset(0, y, i);
    }

    private static boolean isFrame(BlockState state) {
        return state.is(ModBlocks.HOT_STEEL_BLOCK) || state.is(ModBlocks.MOLTEN_STEEL_BLOCK);
    }
}
