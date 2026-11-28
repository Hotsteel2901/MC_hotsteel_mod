package com.hotsteel.content.item;

import java.util.List;

import com.hotsteel.logic.AdvancementHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Hot Steel sickle: right-clicking a mature crop harvests a 5x5 area at once
 * (respecting Fortune) and replants every harvested crop.
 */
public class HotSteelSickleItem extends HoeItem {

    private static final int RADIUS = 2;

    public HotSteelSickleItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();
        if (state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state)) {
            if (!level.isClientSide && player != null) {
                ItemStack tool = context.getItemInHand();
                int harvested = harvestCrops(level, pos, player, tool);
                if (harvested > 0) {
                    level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 0.9f, 1.0f);
                    if (!player.getAbilities().instabuild) {
                        tool.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                    }
                    if (player instanceof ServerPlayer serverPlayer) {
                        AdvancementHelper.award(serverPlayer, "sickle_harvest", "harvest_5x5");
                    }
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useOn(context);
    }

    private int harvestCrops(Level level, BlockPos center, Player player, ItemStack tool) {
        int harvested = 0;
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                BlockPos pos = center.offset(dx, 0, dz);
                if (!level.mayInteract(player, pos)) {
                    continue;
                }
                BlockState state = level.getBlockState(pos);
                if (state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state)) {
                    if (level instanceof ServerLevel serverLevel) {
                        List<ItemStack> drops = Block.getDrops(state, serverLevel, pos, null, player, tool);
                        for (ItemStack drop : drops) {
                            Block.popResource(level, pos, drop);
                        }
                    }
                    level.setBlock(pos, crop.defaultBlockState(), 3);
                    harvested++;
                }
            }
        }
        return harvested;
    }
}
