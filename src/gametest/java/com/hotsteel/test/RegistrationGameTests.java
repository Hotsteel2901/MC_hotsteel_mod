package com.hotsteel.test;

import com.hotsteel.frontier.*;
import com.hotsteel.registry.ModBlocks;
import com.hotsteel.registry.ModItems;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.HashSet;

public final class RegistrationGameTests implements FabricGameTest {
    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void block_item_and_tags_round_trip(GameTestHelper h) {
        var raw=new HashSet<Integer>();
        var types=BuiltInRegistries.BLOCK;
        types.keySet().stream().filter(id->id.getNamespace().equals("hotsteel")).forEach(id->{
            var block=types.get(id);
            h.assertTrue(raw.add(types.getId(block))&&id.equals(types.getKey(block)), "unique block "+id);
            h.assertTrue(!block.getStateDefinition().getPossibleStates().isEmpty(),"states "+id);
            if (block==ModBlocks.MOLTEN_PORTAL || block==ReachBlocks.CONSOLE) {
                h.assertTrue(block.asItem()==Items.AIR,"non-obtainable special block "+id);
            } else {
                h.assertTrue(block.asItem() instanceof BlockItem b && b.getBlock()==block
                    && id.equals(BuiltInRegistries.ITEM.getKey(b)), "paired BlockItem for "+id);
            }
        });
        for (var block:new net.minecraft.world.level.block.Block[]{ReachBlocks.WAYSTONE,ReachBlocks.CHANNEL_LAMP,ReachBlocks.FROST_TILE,
            ReachBlocks.GLASS_TILE,ReachBlocks.REED_TILE,ReachBlocks.IRON_TILE,ReachBlocks.HEART_TILE,ModBlocks.HOT_STEEL_LADDER}) {
            var state=block.defaultBlockState();
            h.assertTrue(state.is(BlockTags.MINEABLE_WITH_PICKAXE),"pickaxe hits "+block);
            h.assertTrue(!state.is(BlockTags.MINEABLE_WITH_AXE),"not axe-speed "+block);
            h.assertTrue(ModItems.HOT_STEEL_PICKAXE.getDestroySpeed(new ItemStack(ModItems.HOT_STEEL_PICKAXE),state)>1,
                "the tier offers fast mining");
        }
        h.assertTrue(ModBlocks.HOT_STEEL_LADDER.defaultBlockState().is(BlockTags.CLIMBABLE),"still climbs");
        h.succeed();
    }

    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void tier_repair_and_mining_speed(GameTestHelper h) {
        var ore=ModBlocks.MOLTEN_SHARD_ORE.defaultBlockState();
        var stone=new ItemStack(Items.STONE_PICKAXE);
        var iron=new ItemStack(Items.IRON_PICKAXE);
        var hot=new ItemStack(ModItems.HOT_STEEL_PICKAXE);
        var molten=new ItemStack(ModItems.MOLTEN_STEEL_PICKAXE);
        h.assertFalse(stone.isCorrectToolForDrops(ore),"stone cannot harvest shard ore");
        h.assertTrue(iron.isCorrectToolForDrops(ore),"iron can harvest shard ore");
        h.assertTrue(hot.isCorrectToolForDrops(ore),"hot steel can harvest shard ore");
        h.assertTrue(molten.getDestroySpeed(ore)>hot.getDestroySpeed(ore),"melted steel tier is faster");
        h.assertTrue(hot.getItem().isValidRepairItem(hot,new ItemStack(ModItems.HOT_STEEL_INGOT)),"hot steel repair ingredient");
        h.assertTrue(molten.getItem().isValidRepairItem(molten,new ItemStack(ModItems.MOLTEN_STEEL_INGOT)),"molten steel repair ingredient");
        h.assertFalse(hot.getItem().isValidRepairItem(hot,new ItemStack(Items.DIRT)),"reject arbitrary repair ingredient");
        h.assertTrue(hot.getMaxDamage()>0 && molten.getMaxDamage()>hot.getMaxDamage(),"tier durability persists");
        h.succeed();
    }

    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void expedition_state_rejects_other_sites_and_expiry(GameTestHelper h) {
        var book=new CompoundTag();
        book.putString("FieldRoute","frost");
        book.putLong("FieldSite",ReachExpedition.siteAt(new BlockPos(-1,60,-1)));
        book.putInt("FieldStage",6);
        book.putLong("FieldUntil",50);
        long site=ReachExpedition.siteAt(new BlockPos(-16,40,-16));
        h.assertValueEqual(ReachFieldSurvey.checkpoint(book,ReachRoute.FROST,site,49),6,"same layered site");
        h.assertValueEqual(ReachFieldSurvey.checkpoint(book,ReachRoute.FROST,site,50),0,"expire at bound");
        h.assertValueEqual(ReachFieldSurvey.checkpoint(book,ReachRoute.REED,site,30),0,"different region");
        h.assertValueEqual(ReachFieldSurvey.checkpoint(book,ReachRoute.FROST,0,30),0,"different ruin");
        var registry=h.getLevel().registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
        for (var route:new ReachRoute[]{ReachRoute.REED,ReachRoute.GLASS,ReachRoute.FROST})
            h.assertTrue(registry.containsKey(com.hotsteel.HotSteel.id("reach_"+route.id+"_expedition")),"site configured "+route);
        h.succeed();
    }

    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void upper_expedition_console_never_truncates_to_outpost(GameTestHelper h) {
        var pos=h.absolutePos(new BlockPos(2,2,2));
        var original=new ReachConsoleEntity(pos,ReachBlocks.CONSOLE.defaultBlockState());
        original.configure(ReachRoute.REED,ReachExpedition.RESOLVE,0);
        var copy=new ReachConsoleEntity(pos,ReachBlocks.CONSOLE.defaultBlockState());
        copy.loadWithComponents(original.saveWithoutMetadata(h.getLevel().registryAccess()),h.getLevel().registryAccess());
        h.assertValueEqual(copy.node(),8,"expedition completion node saved");
        h.assertValueEqual(copy.route(),ReachRoute.REED,"route saved");
        h.succeed();
    }
}
