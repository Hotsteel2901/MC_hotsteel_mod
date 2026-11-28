package com.hotsteel.content.item;

import com.hotsteel.logic.AdvancementHelper;
import com.hotsteel.logic.AutoSmeltHelper;
import com.hotsteel.logic.BlockBreakHelper;
import com.hotsteel.logic.TreeFeller;
import com.hotsteel.registry.ModItems;
import com.hotsteel.registry.ModMaterials;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 「熔铸镐斧铲」— the pinnacle 3-in-1 molten multitool:
 * <ul>
 *   <li>Pickaxe: auto-smelt ores + 15% Molten Shard reclamation.</li>
 *   <li>Axe: whole-tree felling (sneak for single log) + 35% charcoal charring.</li>
 *   <li>Shovel: sneak + right-click 3x3 dig + sand vitrification into glass.</li>
 * </ul>
 */
public class MoltenSteelPaxelItem extends PickaxeItem {

    private static final float SHARD_CHANCE = 0.15f;
    private static final float CHAR_CHANCE = 0.35f;

    public MoltenSteelPaxelItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    private static boolean isPaxelBlock(BlockState state) {
        return state.is(BlockTags.MINEABLE_WITH_PICKAXE)
            || state.is(BlockTags.MINEABLE_WITH_AXE)
            || state.is(BlockTags.MINEABLE_WITH_SHOVEL);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return isPaxelBlock(state) ? ModMaterials.MoltenSteelTier.INSTANCE.getSpeed() : 1.0f;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return isPaxelBlock(state)
            && !state.is(ModMaterials.MoltenSteelTier.INSTANCE.getIncorrectBlocksForDrops());
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        boolean broken = super.mineBlock(stack, level, state, pos, miner);
        if (!level.isClientSide && miner instanceof Player player) {
            if (state.is(BlockTags.LOGS) && !player.isShiftKeyDown()) {
                TreeFeller.fell(level, pos, state.getBlock(), player, stack, drop -> {
                    if (drop.is(ItemTags.LOGS) && level.random.nextFloat() < CHAR_CHANCE) {
                        return new ItemStack(Items.CHARCOAL, drop.getCount());
                    }
                    return drop;
                });
            }
            if (level.random.nextFloat() < SHARD_CHANCE
                && AutoSmeltHelper.SMELT_MAP.containsKey(state.getBlock().asItem())) {
                Block.popResource(level, pos, new ItemStack(ModItems.MOLTEN_SHARD));
            }
        }
        return broken;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos center = context.getClickedPos();
        if (player != null && player.isShiftKeyDown()
            && level.getBlockState(center).is(BlockTags.MINEABLE_WITH_SHOVEL)) {
            if (!level.isClientSide) {
                int dug = 0;
                ItemStack tool = context.getItemInHand();
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        BlockPos pos = center.offset(dx, 0, dz);
                        BlockState state = level.getBlockState(pos);
                        if (state.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
                            boolean isSand = state.is(Blocks.SAND) || state.is(Blocks.RED_SAND);
                            BlockBreakHelper.breakBlock(level, pos, player, tool,
                                isSand ? s -> new ItemStack(Items.GLASS, s.getCount()) : null);
                            dug++;
                        }
                    }
                }
                if (dug > 1 && player instanceof ServerPlayer sp) {
                    AdvancementHelper.award(sp, "area_dig", "dig_3x3");
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useOn(context);
    }
}
