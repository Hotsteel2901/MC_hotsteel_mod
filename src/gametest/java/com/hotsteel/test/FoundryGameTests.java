package com.hotsteel.test;

import com.hotsteel.HotSteel;
import com.hotsteel.content.block.MoltenAltarBlock;
import com.hotsteel.content.item.ChronicleCodexItem;
import com.hotsteel.logic.AdvancementHelper;
import com.hotsteel.logic.MoltenPortalHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import com.hotsteel.registry.ModBlocks;
import com.hotsteel.registry.ModDimensions;
import com.hotsteel.registry.ModEntities;
import com.hotsteel.registry.ModItems;
import com.hotsteel.registry.ModSounds;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;
import java.util.List;

public final class FoundryGameTests implements FabricGameTest {
    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void altar_requires_intact_platform(GameTestHelper h) {
        var center=new BlockPos(2,2,2);
        h.setBlock(center,ModBlocks.MOLTEN_ALTAR);
        platform(h,center);
        h.assertTrue(MoltenAltarBlock.hasPlatform(h.getLevel(),h.absolutePos(center)),"complete platform");
        h.setBlock(center.offset(1,-1,1),Blocks.STONE);
        h.assertFalse(MoltenAltarBlock.hasPlatform(h.getLevel(),h.absolutePos(center)),"one gap invalidates platform");
        h.succeed();
    }

    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void obstructed_altar_keeps_core(GameTestHelper h) {
        var center=new BlockPos(2,2,2);
        h.setBlock(center,ModBlocks.MOLTEN_ALTAR);
        platform(h,center);
        h.setBlock(center.above(),Blocks.STONE);
        var player=h.makeMockPlayer(GameType.SURVIVAL);
        var stack=new ItemStack(ModItems.MOLTEN_CORE);
        player.setItemInHand(InteractionHand.MAIN_HAND,stack);
        h.useBlock(center,player);
        h.assertValueEqual(stack.getCount(),1,"blocked ritual must retain core");
        h.assertEntityNotPresent(ModEntities.ANCIENT_FORGEBORN);
        h.succeed();
    }

    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void relay_recipe_requires_all_three_records(GameTestHelper h) {
        var slag=new ItemStack(ModItems.SLAG_LOG);
        var sea=new ItemStack(ModItems.TIDE_RECORD);
        var ember=new ItemStack(ModItems.EMBER_LOGBOOK);
        var ingot=new ItemStack(ModItems.MOLTEN_STEEL_INGOT);
        var heart=new ItemStack(ModItems.FORGE_HEART);
        var block=new ItemStack(ModBlocks.POLISHED_MOLTEN_SLAG);
        var echo=new ItemStack(Items.ECHO_SHARD);
        var manager=h.getLevel().getRecipeManager();
        var good=CraftingInput.of(3,3,List.of(slag,sea,ember,ingot,heart,ingot,block,echo,block));
        var bad=CraftingInput.of(3,3,List.of(slag,slag,ember,ingot,heart,ingot,block,echo,block));
        var result=manager.getRecipeFor(RecipeType.CRAFTING,good,h.getLevel());
        h.assertTrue(result.isPresent(),"complete relay recipe resolves");
        h.assertValueEqual(result.orElseThrow().id(),HotSteel.id("concord_relay"),"real relay recipe id");
        h.assertFalse(manager.getRecipeFor(RecipeType.CRAFTING,bad,h.getLevel()).isPresent(),"duplicate record cannot replace tide plate");
        h.succeed();
    }

    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void survey_chests_guarantee_distinct_records(GameTestHelper h) {
        var names=List.of("slag_signal","ember_archive","obsidian_breakwater");
        var records=List.of(ModItems.SLAG_LOG,ModItems.EMBER_LOGBOOK,ModItems.TIDE_RECORD);
        for (int i=0;i<3;i++) {
            var pos=new BlockPos(1+i,2,2);
            h.setBlock(pos,Blocks.CHEST);
            var e=(RandomizableContainerBlockEntity)h.getLevel().getBlockEntity(h.absolutePos(pos));
            ResourceKey<LootTable> loot=ResourceKey.create(Registries.LOOT_TABLE,HotSteel.id("chests/"+names.get(i)));
            e.setLootTable(loot);
            e.setLootTableSeed(531L+i);
            e.unpackLootTable(null);
            h.assertContainerContains(pos,records.get(i));
        }
        h.succeed();
    }

    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void relay_outside_realm_cannot_spend_fuel(GameTestHelper h) {
        var player=h.makeMockPlayer(GameType.SURVIVAL);
        var shard=new ItemStack(ModItems.MOLTEN_SHARD,3);
        player.getInventory().setItem(0,shard);
        player.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(ModItems.CONCORD_RELAY));
        var result=ModItems.CONCORD_RELAY.use(h.getLevel(),player,InteractionHand.OFF_HAND);
        h.assertFalse(result.getResult().consumesAction(),"deny activation outside realm");
        h.assertValueEqual(shard.getCount(),3,"fuel retained");
        h.assertFalse(player.getCooldowns().isOnCooldown(ModItems.CONCORD_RELAY),"no cooldown on denied use");
        h.succeed();
    }

    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void realm_and_custom_sound_are_registered(GameTestHelper h) {
        h.assertTrue(h.getLevel().registryAccess().registryOrThrow(Registries.DIMENSION_TYPE)
            .containsKey(ModDimensions.MOLTEN_REALM.location()),"realm dimension type was decoded");
        h.assertValueEqual(BuiltInRegistries.SOUND_EVENT.getKey(ModSounds.PHASE_HORROR),
            HotSteel.id("phase_horror"),"custom phase sound exists");
        h.assertValueEqual(BuiltInRegistries.SOUND_EVENT.getKey(ModSounds.FORGE_LEGACY),
            HotSteel.id("forge_legacy"),"relay sound exists");
        h.succeed();
    }

    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void pages_do_not_skip_journey_or_consume_on_failure(GameTestHelper h) {
        var player=h.makeMockServerPlayerInLevel();
        player.getAbilities().instabuild=false;
        var pages=new ItemStack(ModItems.SCORCHED_PAGE,8);
        player.setItemInHand(InteractionHand.MAIN_HAND,pages);
        for (int i=1;i<=4;i++) {
            ModItems.SCORCHED_PAGE.use(h.getLevel(),player,InteractionHand.MAIN_HAND);
            h.assertTrue(ChronicleCodexItem.hasChapter(player,"chapter_"+i),"page unlocked chapter "+i);
        }
        h.assertValueEqual(pages.getCount(),4,"first chapters one page each");
        AdvancementHelper.award(player,"chapter_5","unlocked");
        ModItems.SCORCHED_PAGE.use(h.getLevel(),player,InteractionHand.MAIN_HAND);
        h.assertValueEqual(pages.getCount(),4,"a premature page is never lost");
        AdvancementHelper.award(player,"chapter_6","unlocked");
        AdvancementHelper.award(player,"chapter_7","unlocked");
        ModItems.SCORCHED_PAGE.use(h.getLevel(),player,InteractionHand.MAIN_HAND);
        h.assertTrue(ChronicleCodexItem.hasChapter(player,"chapter_8"),"volume eight is recoverable");
        h.assertValueEqual(pages.getCount(),3,"volume eight costs exactly one page");
        ModItems.SCORCHED_PAGE.use(h.getLevel(),player,InteractionHand.MAIN_HAND);
        h.assertValueEqual(pages.getCount(),3,"page cannot buy the survey volumes");
        h.succeed();
    }

    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void portal_persists_return_anchor_and_reuses_existing_gate(GameTestHelper h) {
        var world=h.getLevel();
        var entry=h.absolutePos(new BlockPos(2,2,2));
        world.setBlock(entry,ModBlocks.MOLTEN_PORTAL.defaultBlockState(),Block.UPDATE_KNOWN_SHAPE);
        var traveller=EntityType.PIG.create(world);
        h.assertTrue(traveller!=null,"test traveller created");
        MoltenPortalHelper.rememberEntry(traveller,entry);
        var saved=new CompoundTag();
        traveller.saveWithoutId(saved);
        var restored=EntityType.PIG.create(world);
        h.assertTrue(restored!=null,"loaded traveller created");
        restored.load(saved);
        h.assertValueEqual(MoltenPortalHelper.returnAnchor(restored),entry,"return anchor survives entity NBT round-trip");
        // Fabric 1.21.1 headless GameTest instantiates just its flat overworld.
        var out=MoltenPortalHelper.createDestination(world,world,restored,BlockPos.ZERO);
        h.assertTrue(out!=null && out.newLevel()==world,"return reuses a real existing gate");
        h.assertValueEqual(BlockPos.containing(out.pos()),entry,"saved return anchor, not (0,0)");
        h.succeed();
    }

    private static void platform(GameTestHelper h,BlockPos center) {
        for (int dx=-1;dx<=1;dx++) for (int dz=-1;dz<=1;dz++)
            h.setBlock(center.offset(dx,-1,dz),ModBlocks.HOT_STEEL_BLOCK);
    }
}
