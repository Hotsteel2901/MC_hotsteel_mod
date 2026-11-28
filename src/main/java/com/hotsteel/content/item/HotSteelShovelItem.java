package com.hotsteel.content.item;

import java.util.function.UnaryOperator;

import com.hotsteel.logic.AdvancementHelper;
import com.hotsteel.logic.BlockBreakHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Hot Steel shovel: sneak + right-click any shovel-mineable block (including
 * Ash Blocks in the Molten Realm) to dig a 3x3 area at once.
 */
public class HotSteelShovelItem extends ShovelItem {

    public HotSteelShovelItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    protected UnaryOperator<ItemStack> digDropTransform(BlockState state) {
        return null;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        if (player != null && player.isShiftKeyDown()
            && isDiggable(level.getBlockState(context.getClickedPos()))) {
            if (!level.isClientSide) {
                digArea(level, context.getClickedPos(), player, context.getItemInHand());
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useOn(context);
    }

    private static boolean isDiggable(BlockState state) {
        return state.is(BlockTags.MINEABLE_WITH_SHOVEL);
    }

    private void digArea(Level level, BlockPos center, Player player, ItemStack tool) {
        int dug = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos pos = center.offset(dx, 0, dz);
                BlockState state = level.getBlockState(pos);
                if (isDiggable(state)) {
                    BlockBreakHelper.breakBlock(level, pos, player, tool, digDropTransform(state));
                    dug++;
                }
            }
        }
        if (dug > 1 && player instanceof ServerPlayer serverPlayer) {
            AdvancementHelper.award(serverPlayer, "area_dig", "dig_3x3");
        }
    }
}
