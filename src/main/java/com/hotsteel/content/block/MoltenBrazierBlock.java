package com.hotsteel.content.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 「熔火火盆」— a blazing forge brazier that radiates hearth warmth.
 * Players standing within 8 blocks receive Fire Resistance and gentle
 * Regeneration (ticked via scheduled random/server ambient pulse or step/randomTick).
 */
public class MoltenBrazierBlock extends Block {

    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 12.0, 14.0);

    public MoltenBrazierBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide) {
            level.scheduleTick(pos, this, 40);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        AABB aura = new AABB(pos).inflate(8.0);
        for (Player player : level.getEntitiesOfClass(Player.class, aura)) {
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 120, 0, true, false, true));
            if (player.getHealth() < player.getMaxHealth() && !player.hasEffect(MobEffects.REGENERATION)) {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0, true, false, true));
            }
        }
        level.scheduleTick(pos, this, 40);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.85;
        double cz = pos.getZ() + 0.5;
        level.addParticle(ParticleTypes.FLAME,
            cx + (random.nextDouble() - 0.5) * 0.45,
            cy,
            cz + (random.nextDouble() - 0.5) * 0.45,
            0.0, 0.03, 0.0);
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                cx + (random.nextDouble() - 0.5) * 0.3,
                cy + 0.15,
                cz + (random.nextDouble() - 0.5) * 0.3,
                0.0, 0.04, 0.0);
        }
        if (random.nextInt(12) == 0) {
            level.playLocalSound(cx, cy, cz, SoundEvents.CAMPFIRE_CRACKLE,
                SoundSource.BLOCKS, 0.5f, 0.9f + random.nextFloat() * 0.2f, false);
        }
    }
}
