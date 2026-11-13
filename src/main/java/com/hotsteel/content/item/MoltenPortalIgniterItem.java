package com.hotsteel.content.item;

import com.hotsteel.content.block.MoltenPortalShape;
import com.hotsteel.registry.ModBlocks;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Forge Key — lights a 5x5 Block of Hot Steel frame (3x3 opening).
 * <p>
 * The key is deliberately reusable: the Molten Realm is meant to be travelled,
 * not unlocked once and forgotten. It has no effect on blocks that are not part
 * of a frame, so it is safe to carry while building.
 */
public class MoltenPortalIgniterItem extends Item {

    public MoltenPortalIgniterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos clicked = context.getClickedPos();
        BlockState state = level.getBlockState(clicked);
        if (!state.is(ModBlocks.HOT_STEEL_BLOCK) && !state.is(ModBlocks.MOLTEN_STEEL_BLOCK)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (MoltenPortalShape.tryIgnite(level, clicked)) {
            level.playSound(null, clicked, SoundEvents.PORTAL_TRIGGER, SoundSource.BLOCKS, 1.0f, 1.0f);
            if (context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(
                    Component.translatable("message.hotsteel.portal_ignited")
                        .withStyle(ChatFormatting.GOLD), false);
            }
            return InteractionResult.CONSUME;
        }
        if (context.getPlayer() != null) {
            context.getPlayer().displayClientMessage(
                Component.translatable("message.hotsteel.portal_needs_frame")
                    .withStyle(ChatFormatting.RED), true);
        }
        return InteractionResult.FAIL;
    }
}
