package com.hotsteel.logic;

import com.hotsteel.registry.ModBlocks;
import com.hotsteel.registry.ModDimensions;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

/**
 * Builds the destination side of a Molten Portal and returns the vanilla
 * {@link DimensionTransition} used to carry the entity across.
 * <p>
 * The Molten Realm always receives travellers at a stable arrival forge near
 * the origin. The overworld side is built at the traveller's current surface
 * coordinates, so a return trip does not strand anyone in a wall.
 */
public final class MoltenPortalHelper {

    private MoltenPortalHelper() {}

    /** Bottom-centre frame block of the arrival forge in the Molten Realm. */
    private static final BlockPos MOLTEN_ARRIVAL = new BlockPos(0, 120, 0);
    /** Search box (in blocks) for an already-lit portal near the target point. */
    private static final int PORTAL_SEARCH_RADIUS = 12;

    public static DimensionTransition createDestination(ServerLevel source, ServerLevel target,
                                                        Entity entity, BlockPos sourcePos) {
        BlockPos portalPos;
        if (target.dimension().equals(ModDimensions.MOLTEN_REALM)) {
            portalPos = findOrCreatePortal(target, MOLTEN_ARRIVAL);
        } else {
            int x = Mth.floor(entity.getX());
            int z = Mth.floor(entity.getZ());
            int surface = target.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            int y = Mth.clamp(surface, target.getMinBuildHeight() + 6, target.getMaxBuildHeight() - 8);
            BlockPos base = new BlockPos(x, y, z);
            // Respect spawn protection / interaction rules before building.
            if (entity instanceof net.minecraft.server.level.ServerPlayer player
                && !target.mayInteract(player, base)) {
                base = target.getSharedSpawnPos();
            }
            portalPos = findOrCreatePortal(target, base);
        }
        return new DimensionTransition(target, Vec3.atBottomCenterOf(portalPos),
            entity.getDeltaMovement(), entity.getYRot(), entity.getXRot(),
            DimensionTransition.PLAY_PORTAL_SOUND);
    }

    /**
     * Returns the bottom-centre portal block at the destination, creating a
     * small arrival forge if no portal is nearby.
     */
    private static BlockPos findOrCreatePortal(ServerLevel level, BlockPos base) {
        BlockPos existing = findExistingPortal(level, base);
        if (existing != null) {
            return existing;
        }
        buildPortal(level, base);
        return base.above();
    }

    private static BlockPos findExistingPortal(ServerLevel level, BlockPos center) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dy = -PORTAL_SEARCH_RADIUS; dy <= PORTAL_SEARCH_RADIUS; dy++) {
            for (int dx = -PORTAL_SEARCH_RADIUS; dx <= PORTAL_SEARCH_RADIUS; dx++) {
                for (int dz = -PORTAL_SEARCH_RADIUS; dz <= PORTAL_SEARCH_RADIUS; dz++) {
                    pos.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (level.getBlockState(pos).is(ModBlocks.MOLTEN_PORTAL)) {
                        return pos.immutable();
                    }
                }
            }
        }
        return null;
    }

    /**
     * Builds a 5x5 Hot Steel frame with a 3x3 portal opening, plus a 5x5
     * landing platform underneath. The portal plane faces along X.
     */
    private static void buildPortal(ServerLevel level, BlockPos base) {
        // Force generation of the destination chunk before writing blocks.
        level.getChunkAt(base);

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        // Clear a small room first. Without this the arrival forge is embedded
        // in solid terrain (the realm's ceiling/floor) and the traveller is
        // trapped inside the portal blocks.
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = 0; dy <= 4; dy++) {
                    level.setBlockAndUpdate(pos.set(base.getX() + dx, base.getY() + dy,
                        base.getZ() + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
                }
            }
        }
        // Landing platform.
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                pos.set(base.getX() + dx, base.getY() - 1, base.getZ() + dz);
                level.setBlockAndUpdate(pos, ModBlocks.HOT_STEEL_BLOCK.defaultBlockState());
            }
        }
        // Frame: bottom and top rows, then the two side columns.
        for (int dx = -2; dx <= 2; dx++) {
            level.setBlockAndUpdate(pos.set(base.getX() + dx, base.getY(), base.getZ()),
                ModBlocks.HOT_STEEL_BLOCK.defaultBlockState());
            level.setBlockAndUpdate(pos.set(base.getX() + dx, base.getY() + 4, base.getZ()),
                ModBlocks.HOT_STEEL_BLOCK.defaultBlockState());
        }
        for (int dy = 1; dy <= 3; dy++) {
            level.setBlockAndUpdate(pos.set(base.getX() - 2, base.getY() + dy, base.getZ()),
                ModBlocks.HOT_STEEL_BLOCK.defaultBlockState());
            level.setBlockAndUpdate(pos.set(base.getX() + 2, base.getY() + dy, base.getZ()),
                ModBlocks.HOT_STEEL_BLOCK.defaultBlockState());
        }
        // 3x3 portal opening.
        for (int dy = 1; dy <= 3; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                level.setBlockAndUpdate(pos.set(base.getX() + dx, base.getY() + dy, base.getZ()),
                    ModBlocks.MOLTEN_PORTAL.defaultBlockState()
                        .setValue(com.hotsteel.content.block.MoltenPortalBlock.AXIS, Direction.Axis.X));
            }
        }
        level.playSound(null, base, SoundEvents.PORTAL_TRIGGER, SoundSource.BLOCKS, 1.0f, 1.0f);
    }
}
