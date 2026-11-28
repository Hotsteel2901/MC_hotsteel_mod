package com.hotsteel.mixin;

import com.hotsteel.content.entity.LavaGolemEntity;
import com.hotsteel.logic.AdvancementHelper;
import com.hotsteel.registry.ModBlocks;
import com.hotsteel.registry.ModEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets players summon a Lava Golem like an Iron Golem — build a T-shape out of
 * Hot Steel (or Molten Steel) blocks in either East-West or North-South
 * orientation and place a carved pumpkin on top.
 */
@Mixin(CarvedPumpkinBlock.class)
public abstract class CarvedPumpkinMixin {

    @Inject(method = "trySpawnGolem", at = @At("HEAD"), cancellable = true)
    private void hotsteel$trySpawnLavaGolem(Level level, BlockPos pos, CallbackInfo ci) {
        if (level.isClientSide) {
            return;
        }
        if (!isForgeSteel(level, pos.below()) || !isForgeSteel(level, pos.below(2))) {
            return;
        }

        boolean eastWest = isForgeSteel(level, pos.below().east())
            && isForgeSteel(level, pos.below().west())
            && isEmptyFluid(level, pos.below(2).east())
            && isEmptyFluid(level, pos.below(2).west());

        boolean northSouth = !eastWest
            && isForgeSteel(level, pos.below().north())
            && isForgeSteel(level, pos.below().south())
            && isEmptyFluid(level, pos.below(2).north())
            && isEmptyFluid(level, pos.below(2).south());

        if (!eastWest && !northSouth) {
            return;
        }

        LavaGolemEntity golem = ModEntities.LAVA_GOLEM.create(level);
        if (golem == null) {
            return;
        }
        consumeStructure(level, pos, eastWest);
        golem.setPlayerCreated(true);
        float yaw = Mth.wrapDegrees(level.random.nextFloat() * 360.0F);
        golem.moveTo(pos.getX() + 0.5, pos.below(2).getY() + 0.05, pos.getZ() + 0.5, yaw, 0.0F);
        level.addFreshEntity(golem);
        if (level instanceof ServerLevel serverLevel) {
            net.minecraft.world.entity.player.Player nearest = serverLevel.getNearestPlayer(golem, 12.0);
            if (nearest instanceof ServerPlayer serverPlayer) {
                AdvancementHelper.award(serverPlayer, "lava_golem", "summon_golem");
            }
        }
        ci.cancel();
    }

    @Unique
    private static boolean isForgeSteel(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(ModBlocks.HOT_STEEL_BLOCK) || state.is(ModBlocks.MOLTEN_STEEL_BLOCK);
    }

    @Unique
    private static boolean isEmptyFluid(Level level, BlockPos pos) {
        return level.getFluidState(pos).isEmpty();
    }

    @Unique
    private static void consumeStructure(Level level, BlockPos head, boolean eastWest) {
        BlockPos armA = eastWest ? head.below().east() : head.below().north();
        BlockPos armB = eastWest ? head.below().west() : head.below().south();
        BlockPos[] positions = { head, head.below(), armA, armB, head.below(2) };
        for (BlockPos p : positions) {
            BlockState state = level.getBlockState(p);
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
            level.globalLevelEvent(2001, p, Block.getId(state));
        }
    }
}
