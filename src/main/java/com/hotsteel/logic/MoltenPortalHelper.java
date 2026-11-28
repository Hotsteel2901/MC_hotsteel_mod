package com.hotsteel.logic;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.hotsteel.content.block.MoltenPortalBlock;
import com.hotsteel.registry.ModBlocks;
import com.hotsteel.registry.ModDimensions;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

/**
 * Builds the destination side of a Molten Portal and returns the vanilla
 * {@link DimensionTransition} used to carry the entity across.
 * <p>
 * Remembers each traveller's last Overworld entry portal so returning from the
 * Molten Realm brings them back to their own portal instead of stranding them
 * at (0, y, 0). In the Molten Realm, searches for an open cavern floor near
 * (0, y, 0) instead of carving into the bedrock roof.
 */
public final class MoltenPortalHelper {

    private MoltenPortalHelper() {}

    /** Fallback arrival coordinates in the Molten Realm (mid-cavern, not the roof). */
    private static final BlockPos MOLTEN_ARRIVAL_FALLBACK = new BlockPos(0, 68, 0);
    /** Search box (in blocks) for an already-lit portal near the target point. */
    private static final int PORTAL_SEARCH_RADIUS = 16;
    /** Remembers where each entity last entered from the Overworld so return trips land back home. */
    private static final Map<UUID, BlockPos> LAST_OVERWORLD_ENTRY = new HashMap<>();

    public static void forget(UUID id) {
        LAST_OVERWORLD_ENTRY.remove(id);
    }

    public static void clearAll() {
        LAST_OVERWORLD_ENTRY.clear();
    }

    public static DimensionTransition createDestination(ServerLevel source, ServerLevel target,
                                                        Entity entity, BlockPos sourcePos) {
        BlockPos portalPos;
        if (target.dimension().equals(ModDimensions.MOLTEN_REALM)) {
            LAST_OVERWORLD_ENTRY.put(entity.getUUID(), sourcePos.immutable());
            BlockPos arrivalBase = findRealmArrivalSpot(target);
            portalPos = findOrCreatePortal(target, arrivalBase);
        } else {
            BlockPos remembered = LAST_OVERWORLD_ENTRY.get(entity.getUUID());
            BlockPos base;
            if (remembered != null) {
                target.getChunkAt(remembered);
                base = remembered;
            } else {
                int x = Mth.floor(entity.getX());
                int z = Mth.floor(entity.getZ());
                // Load the chunk BEFORE querying the heightmap or getHeight() can return minY.
                target.getChunkAt(new BlockPos(x, 0, z));
                int surface = target.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                int y = Mth.clamp(surface, target.getMinBuildHeight() + 6, target.getMaxBuildHeight() - 8);
                base = new BlockPos(x, y, z);
            }
            if (entity instanceof ServerPlayer player && !target.mayInteract(player, base)) {
                base = target.getSharedSpawnPos();
                target.getChunkAt(base);
            }
            portalPos = findOrCreatePortal(target, base);
        }
        return new DimensionTransition(target, Vec3.atBottomCenterOf(portalPos),
            entity.getDeltaMovement(), entity.getYRot(), entity.getXRot(),
            DimensionTransition.PLAY_PORTAL_SOUND);
    }

    /** Finds a safe cavern floor near (0, y, 0) in the Molten Realm, falling back to Y=68. */
    private static BlockPos findRealmArrivalSpot(ServerLevel realm) {
        realm.getChunkAt(MOLTEN_ARRIVAL_FALLBACK);
        // Check if an arrival portal already exists anywhere in the central column.
        for (int y = 40; y <= 108; y += 16) {
            BlockPos existing = findExistingPortal(realm, new BlockPos(0, y, 0));
            if (existing != null) {
                return existing.below();
            }
        }
        // Scan downward for solid floor with at least 5 blocks of open cavern air above it.
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = 96; y >= 36; y--) {
            BlockState floor = realm.getBlockState(pos.set(0, y - 1, 0));
            if (!floor.isSolid() || !floor.getFluidState().isEmpty() || floor.is(Blocks.BEDROCK)) {
                continue;
            }
            boolean open = true;
            for (int dy = 0; dy <= 4; dy++) {
                if (!realm.getBlockState(pos.set(0, y + dy, 0)).isAir()) {
                    open = false;
                    break;
                }
            }
            if (open) {
                return new BlockPos(0, y, 0);
            }
        }
        return MOLTEN_ARRIVAL_FALLBACK;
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
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (int dy = -PORTAL_SEARCH_RADIUS; dy <= PORTAL_SEARCH_RADIUS; dy++) {
            for (int dx = -PORTAL_SEARCH_RADIUS; dx <= PORTAL_SEARCH_RADIUS; dx++) {
                for (int dz = -PORTAL_SEARCH_RADIUS; dz <= PORTAL_SEARCH_RADIUS; dz++) {
                    pos.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (level.getBlockState(pos).is(ModBlocks.MOLTEN_PORTAL)) {
                        double d = pos.distSqr(center);
                        if (d < bestDist) {
                            bestDist = d;
                            best = pos.immutable();
                        }
                    }
                }
            }
        }
        return best;
    }

    /**
     * Builds a 5x5 Hot Steel frame with a 3x3 portal opening, plus a 5x5
     * landing platform underneath. The portal plane faces along X.
     */
    private static void buildPortal(ServerLevel level, BlockPos base) {
        level.getChunkAt(base);

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = 0; dy <= 4; dy++) {
                    level.setBlockAndUpdate(pos.set(base.getX() + dx, base.getY() + dy,
                        base.getZ() + dz), Blocks.AIR.defaultBlockState());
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
                        .setValue(MoltenPortalBlock.AXIS, Direction.Axis.X));
            }
        }
        level.playSound(null, base, SoundEvents.PORTAL_TRIGGER, SoundSource.BLOCKS, 1.0f, 1.0f);
    }
}
