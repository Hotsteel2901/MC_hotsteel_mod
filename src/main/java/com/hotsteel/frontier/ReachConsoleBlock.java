package com.hotsteel.frontier;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class ReachConsoleBlock extends Block implements EntityBlock {
    public ReachConsoleBlock(Properties properties) { super(properties); }
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state) { return new ReachConsoleEntity(pos,state); }

    @Override protected InteractionResult useWithoutItem(BlockState state,Level world,BlockPos pos,Player who,BlockHitResult hit) {
        if (who instanceof ServerPlayer p && world.getBlockEntity(pos) instanceof ReachConsoleEntity e) e.use(p);
        return InteractionResult.SUCCESS;
    }

    @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState state,Level world,BlockPos pos,
                                                       Player who,InteractionHand hand,BlockHitResult hit) {
        if (who instanceof ServerPlayer p && world.getBlockEntity(pos) instanceof ReachConsoleEntity e) e.use(p);
        return ItemInteractionResult.SUCCESS;
    }
}
