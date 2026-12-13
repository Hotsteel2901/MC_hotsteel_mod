package com.hotsteel.logic;

import com.hotsteel.HotSteel;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;

import com.hotsteel.content.block.MoltenPortalBlock;
import com.hotsteel.registry.ModBlocks;
import com.hotsteel.registry.ModDimensions;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.hotsteel.registry.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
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

    private static final BlockPos REALM_CENTER = new BlockPos(0,68,0);
    private static final int PORTAL_SEARCH_RADIUS = 16;
    private static final AttachmentType<BlockPos> RETURN_ANCHOR =
        AttachmentRegistry.createPersistent(HotSteel.id("molten_return_anchor"), BlockPos.CODEC);

    public static void initialize() {}

    public static void rememberEntry(Entity entity, BlockPos entrance) {
        ((AttachmentTarget) entity).setAttached(RETURN_ANCHOR,entrance.immutable());
    }

    @Nullable
    public static BlockPos returnAnchor(Entity entity) {
        return ((AttachmentTarget) entity).getAttached(RETURN_ANCHOR);
    }

    @Nullable
    public static DimensionTransition createDestination(ServerLevel source, ServerLevel target,
                                                        Entity entity, BlockPos sourcePos) {
        BlockPos destination;
        if (target.dimension().equals(ModDimensions.MOLTEN_REALM)) {
            if (!target.getWorldBorder().isWithinBounds(REALM_CENTER)) return null;
            destination = findRealmPortal(target);
            if (destination == null) {
                if (entity instanceof ServerPlayer player) {
                    player.displayClientMessage(Component.translatable("message.hotsteel.portal_no_site"),true);
                }
                return null;
            }
            rememberEntry(entity,sourcePos);
        } else {
            BlockPos saved=returnAnchor(entity);
            destination=saved==null ? null : findExistingPortal(target,saved);
            if (destination==null || !target.getWorldBorder().isWithinBounds(destination)) {
                // An old save or a demolished entry portal needs a safe exit. Do not clear or
                // build blocks in the Overworld: the fallback lands near the shared spawn.
                destination=findSafeExit(target,target.getSharedSpawnPos(),entity);
                if (destination==null) return null;
            }
        }
        return new DimensionTransition(target,Vec3.atBottomCenterOf(destination),
            Vec3.ZERO,entity.getYRot(),entity.getXRot(),DimensionTransition.PLAY_PORTAL_SOUND);
    }

    @Nullable
    private static BlockPos findSafeExit(ServerLevel level,BlockPos spawn,Entity who) {
        for (int radius : new int[]{0,2,5,10,20}) {
            for (int dz=-1;dz<=1;dz++) for (int dx=-1;dx<=1;dx++) {
                int x=spawn.getX()+dx*radius,z=spawn.getZ()+dz*radius;
                level.getChunkAt(new BlockPos(x,0,z));
                int y=Mth.clamp(level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z),
                    level.getMinBuildHeight()+1,level.getMaxBuildHeight()-2);
                var destination=new BlockPos(x,y,z);
                if (level.getWorldBorder().isWithinBounds(destination)
                    && level.getBlockState(destination.below()).isSolid()
                    && level.getBlockState(destination.below()).getFluidState().isEmpty()
                    && level.getBlockState(destination).getFluidState().isEmpty()
                    && level.noCollision(who,who.getBoundingBox().move(Vec3.atBottomCenterOf(destination).subtract(who.position())))) {
                    return destination;
                }
            }
        }
        return null;
    }

    @Nullable
    private static BlockPos findRealmPortal(ServerLevel level) {
        // Reuse gates from 4.1 worlds before considering a new platform.
        for (int y=36;y<=108;y+=24) {
            BlockPos existing=findExistingPortal(level,new BlockPos(0,y,0));
            if (existing!=null) return existing;
        }
        // Prefer supported ground, but a lava sea can have no solid surface exposed.
        // A free-standing steel landing in empty cells is safer than carving rock,
        // draining lava, or trapping a traveller in their original gateway.
        for (boolean requireGround : new boolean[]{true,false}) {
            for (int ring : new int[]{0,8,16,28,42,60}) {
                for (int iz=-1;iz<=1;iz++) for (int ix=-1;ix<=1;ix++) {
                    if (ring!=0 && ix==0 && iz==0 || ring==0 && (ix!=0 || iz!=0)) continue;
                    for (int y=requireGround ? 96 : 74; y>=(requireGround ? 33 : 41); y--) {
                        BlockPos base=new BlockPos(ix*ring,y,iz*ring);
                        if (canBuildAt(level,base,requireGround)) {
                            buildPortal(level,base);
                            return base.above();
                        }
                    }
                }
            }
        }
        return null;
    }

    private static boolean canBuildAt(ServerLevel level,BlockPos base,boolean requireGround) {
        if (!level.getWorldBorder().isWithinBounds(base)
            || requireGround && (!level.getBlockState(base.below()).isSolid()
            || !level.getBlockState(base.below()).getFluidState().isEmpty())) return false;
        for (int dx=-2;dx<=2;dx++) for (int dz=-2;dz<=2;dz++) {
            BlockPos floor=base.offset(dx,-1,dz);
            var ground=level.getBlockState(floor);
            if (!level.getWorldBorder().isWithinBounds(floor)
                || ground.hasBlockEntity() || ground.is(Blocks.BEDROCK) || !ground.getFluidState().isEmpty()) return false;
            for (int dy=0;dy<=4;dy++) {
                if (!level.getBlockState(base.offset(dx,dy,dz)).isAir()) return false;
            }
        }
        return true;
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
        // Landing platform.
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                pos.set(base.getX() + dx, base.getY() - 1, base.getZ() + dz);
                if (level.getBlockState(pos).isAir()) {
                    level.setBlockAndUpdate(pos, ModBlocks.HOT_STEEL_BLOCK.defaultBlockState());
                }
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
        level.playSound(null, base, ModSounds.PORTAL_OPEN, SoundSource.BLOCKS, 1.0f, 1.0f);
    }
}
