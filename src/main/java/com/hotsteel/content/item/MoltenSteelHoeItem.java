package com.hotsteel.content.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 「熔铸钢锄」— 3x3 tilling plus 5x5 crop ripening; also ripens crops when
 * right-clicked directly on existing farmland or crops.
 */
public class MoltenSteelHoeItem extends HotSteelHoeItem {

    private static final int RIPEN_RADIUS = 2;
    private static final float RIPEN_CHANCE = 0.5f;
    private static final int RIPEN_COOLDOWN = 12;

    public MoltenSteelHoeItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos center = context.getClickedPos();
        Player player = context.getPlayer();
        BlockState clicked = level.getBlockState(center);
        // Allow ripening directly on existing crops or farmland without needing fresh dirt.
        if (player != null && !canTill(level, center)
            && (clicked.getBlock() instanceof CropBlock || clicked.is(Blocks.FARMLAND))) {
            if (player.getCooldowns().isOnCooldown(this)) {
                return InteractionResult.FAIL;
            }
            if (!level.isClientSide) {
                int ripened = ripenAround(level, center, player);
                if (ripened > 0) {
                    if (!player.getAbilities().instabuild) {
                        context.getItemInHand().hurtAndBreak(2, player, EquipmentSlot.MAINHAND);
                    }
                    player.getCooldowns().addCooldown(this, RIPEN_COOLDOWN);
                    level.playSound(null, center, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 0.9f, 1.1f);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useOn(context);
    }

    @Override
    protected void afterTill(Level level, BlockPos center, Player player, ItemStack tool) {
        ripenAround(level, center, player);
    }

    private int ripenAround(Level level, BlockPos center, Player player) {
        int ripened = 0;
        for (int dx = -RIPEN_RADIUS; dx <= RIPEN_RADIUS; dx++) {
            for (int dz = -RIPEN_RADIUS; dz <= RIPEN_RADIUS; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (!level.mayInteract(player, pos)) {
                        continue;
                    }
                    BlockState state = level.getBlockState(pos);
                    if (state.getBlock() instanceof CropBlock crop
                        && !crop.isMaxAge(state)
                        && level.random.nextFloat() < RIPEN_CHANCE) {
                        int next = Math.min(crop.getMaxAge(), crop.getAge(state) + 1);
                        level.setBlock(pos, crop.getStateForAge(next), 2);
                        ripened++;
                        if (level instanceof ServerLevel server) {
                            server.sendParticles(ParticleTypes.FLAME,
                                pos.getX() + 0.5, pos.getY() + 0.35, pos.getZ() + 0.5,
                                2, 0.2, 0.1, 0.2, 0.01);
                        }
                    }
                }
            }
        }
        return ripened;
    }
}
