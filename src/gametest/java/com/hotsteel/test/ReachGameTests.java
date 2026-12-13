package com.hotsteel.test;

import com.hotsteel.HotSteel;
import com.hotsteel.frontier.*;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import java.util.List;

public final class ReachGameTests implements FabricGameTest {
    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void five_guardians_and_region_packs_load(GameTestHelper h) {
        var registry=h.getLevel().registryAccess();
        h.assertTrue(registry.registryOrThrow(Registries.DIMENSION_TYPE).containsKey(ReachTravel.REACH.location()),
            "Last Reach dimension type decodes");
        for (var route:ReachRoute.values()) {
            h.assertTrue(registry.registryOrThrow(Registries.BIOME).containsKey(route.biome),"biome "+route.biome);
            h.assertTrue(registry.registryOrThrow(Registries.CONFIGURED_FEATURE)
                .containsKey(HotSteel.id("reach_"+route.id+"_dungeon")),"dungeon configuration "+route.id);
            var guardian=ReachEntities.guardian(route).create(h.getLevel());
            h.assertTrue(guardian!=null && guardian.route==route,"guardian initializes "+route.id);
            h.assertValueEqual(guardian.getMaxHealth(),(float)route.health,"profile hit points "+route.id);
            h.assertTrue(BuiltInRegistries.SOUND_EVENT.containsKey(HotSteel.id("reach_music_"+route.id)),
                "theme "+route.id);
        }
        h.succeed();
    }

    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void wrong_contact_resets_without_softlock(GameTestHelper h) {
        for (var route:ReachRoute.values()) {
            int step=1;
            for (int i=0;i<route.sequence.length();i++) {
                char wanted=route.sequence.charAt(i);
                h.assertValueEqual(ReachConsoleEntity.nextContact(route,step,wanted=='a'?'b':'a'),1,
                    "wrong contact restarts "+route.id+" at step "+step);
                step=ReachConsoleEntity.nextContact(route,step,wanted);
            }
            h.assertValueEqual(step,route.sequence.length()+1,"reachable circuit "+route.id);
        }
        h.succeed();
    }

    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void ring_alone_cannot_unlock_final_arena(GameTestHelper h) {
        int step=ReachRoute.HEART.sequence.length()+1;
        h.assertFalse(ReachConsoleEntity.ready(ReachRoute.HEART,step,0,true),"traded ring lacks history");
        h.assertFalse(ReachConsoleEntity.ready(ReachRoute.HEART,step,15,false),"history without ring fails");
        h.assertFalse(ReachConsoleEntity.ready(ReachRoute.HEART,1,15,true),"unfinished circuit fails");
        h.assertTrue(ReachConsoleEntity.ready(ReachRoute.HEART,step,15,true),"all three gates pass");
        h.assertTrue(ReachConsoleEntity.ready(ReachRoute.REED,3,0,false),"branch order not globally locked");
        h.succeed();
    }

    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void ring_recipe_cannot_substitute_a_duplicate_mark(GameTestHelper h) {
        var r=new ItemStack(ReachItems.REED_MARK);
        var g=new ItemStack(ReachItems.GLASS_MARK);
        var f=new ItemStack(ReachItems.FROST_MARK);
        var i=new ItemStack(ReachItems.IRON_MARK);
        var echo=new ItemStack(Items.ECHO_SHARD);
        var steel=new ItemStack(com.hotsteel.registry.ModItems.MOLTEN_STEEL_INGOT);
        var e=new ItemStack(Items.EMERALD);
        var heart=new ItemStack(com.hotsteel.registry.ModItems.FORGE_HEART);
        var ok=CraftingInput.of(3,3,List.of(ItemStack.EMPTY,r,g,f,echo,i,steel,e,heart));
        var no=CraftingInput.of(3,3,List.of(ItemStack.EMPTY,r,g,f,echo,f,steel,e,heart));
        var m=h.getLevel().getRecipeManager();
        var recipe=m.getRecipeFor(RecipeType.CRAFTING,ok,h.getLevel());
        h.assertTrue(recipe.isPresent(),"correct ring recipe exists");
        h.assertValueEqual(recipe.orElseThrow().id(),HotSteel.id("confluence_ring"),"correct recipe id");
        h.assertFalse(m.getRecipeFor(RecipeType.CRAFTING,no,h.getLevel()).isPresent(),"duplicate mark rejected");
        h.succeed();
    }

    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void console_keeps_route_when_chunk_data_is_reloaded(GameTestHelper h) {
        var rel=new BlockPos(2,2,2);
        h.setBlock(rel,ReachBlocks.CONSOLE);
        var original=(ReachConsoleEntity)h.getLevel().getBlockEntity(h.absolutePos(rel));
        original.configure(ReachRoute.IRON,2,3);
        var data=original.saveWithoutMetadata(h.getLevel().registryAccess());
        var copy=new ReachConsoleEntity(h.absolutePos(rel),ReachBlocks.CONSOLE.defaultBlockState());
        copy.loadWithComponents(data,h.getLevel().registryAccess());
        h.assertValueEqual(copy.route(),ReachRoute.IRON,"route saved");
        h.assertValueEqual(copy.node(),2,"node saved");
        h.succeed();
    }
}
