package com.hotsteel.data;

import java.util.concurrent.CompletableFuture;

import com.hotsteel.registry.ModBlocks;
import com.hotsteel.registry.ModItems;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

public class ModRecipeProvider extends FabricRecipeProvider {

    public ModRecipeProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void buildRecipes(RecipeOutput exporter) {
        // iron ingot -> crude steel (blast furnace)
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(Items.IRON_INGOT),
                RecipeCategory.MISC, ModItems.CRUDE_STEEL, 0.7f, 100)
            .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
            .save(exporter, "crude_steel_from_blasting");

        // 4 crude steel -> crude steel block
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CRUDE_STEEL_BLOCK)
            .pattern("SS")
            .pattern("SS")
            .define('S', ModItems.CRUDE_STEEL)
            .unlockedBy("has_crude_steel", has(ModItems.CRUDE_STEEL))
            .save(exporter);

        // crude steel block -> steel ingot (blast furnace)
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(ModBlocks.CRUDE_STEEL_BLOCK),
                RecipeCategory.MISC, ModItems.STEEL_INGOT, 1.0f, 100)
            .unlockedBy("has_crude_steel_block", has(ModBlocks.CRUDE_STEEL_BLOCK))
            .save(exporter, "steel_ingot_from_blasting");

        // ---- Storage blocks ----
        // 9 steel ingot <-> steel block
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.STEEL_BLOCK)
            .pattern("SSS").pattern("SSS").pattern("SSS")
            .define('S', ModItems.STEEL_INGOT)
            .unlockedBy("has_steel_ingot", has(ModItems.STEEL_INGOT)).save(exporter);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.STEEL_INGOT, 9)
            .requires(ModBlocks.STEEL_BLOCK)
            .unlockedBy("has_steel_block", has(ModBlocks.STEEL_BLOCK)).save(exporter);

        // 9 hot steel ingot <-> hot steel block
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.HOT_STEEL_BLOCK)
            .pattern("III").pattern("III").pattern("III")
            .define('I', ModItems.HOT_STEEL_INGOT)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.HOT_STEEL_INGOT, 9)
            .requires(ModBlocks.HOT_STEEL_BLOCK)
            .unlockedBy("has_hot_steel_block", has(ModBlocks.HOT_STEEL_BLOCK)).save(exporter);

        // ---- Equipment from hot steel ingot ----
        // Armor
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.HOT_STEEL_HELMET)
            .pattern("III").pattern("I I")
            .define('I', ModItems.HOT_STEEL_INGOT)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.HOT_STEEL_CHESTPLATE)
            .pattern("I I").pattern("III").pattern("III")
            .define('I', ModItems.HOT_STEEL_INGOT)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.HOT_STEEL_LEGGINGS)
            .pattern("III").pattern("I I").pattern("I I")
            .define('I', ModItems.HOT_STEEL_INGOT)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.HOT_STEEL_BOOTS)
            .pattern("I I").pattern("I I")
            .define('I', ModItems.HOT_STEEL_INGOT)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);

        // Tools & weapons
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.HOT_STEEL_SWORD)
            .pattern("I").pattern("I").pattern("S")
            .define('I', ModItems.HOT_STEEL_INGOT).define('S', Items.STICK)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.HOT_STEEL_KNIFE)
            .pattern("I").pattern("S")
            .define('I', ModItems.HOT_STEEL_INGOT).define('S', Items.STICK)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.HOT_STEEL_MACE)
            .pattern(" I ").pattern("III").pattern(" I ")
            .define('I', ModItems.HOT_STEEL_INGOT)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.HOT_STEEL_PICKAXE)
            .pattern("III").pattern(" S ").pattern(" S ")
            .define('I', ModItems.HOT_STEEL_INGOT).define('S', Items.STICK)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.HOT_STEEL_AXE)
            .pattern("II").pattern("IS").pattern(" S")
            .define('I', ModItems.HOT_STEEL_INGOT).define('S', Items.STICK)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.HOT_STEEL_SHOVEL)
            .pattern("I").pattern("S").pattern("S")
            .define('I', ModItems.HOT_STEEL_INGOT).define('S', Items.STICK)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.HOT_STEEL_HOE)
            .pattern("II").pattern(" S").pattern(" S")
            .define('I', ModItems.HOT_STEEL_INGOT).define('S', Items.STICK)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);

        // Ranged / special
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.HOT_STEEL_BOW)
            .pattern(" IR").pattern("I R").pattern(" IR")
            .define('I', ModItems.HOT_STEEL_INGOT).define('R', Items.STRING)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.HOT_STEEL_CROSSBOW)
            .pattern("ITI").pattern("RSR").pattern(" I ")
            .define('I', ModItems.HOT_STEEL_INGOT).define('S', Items.TRIPWIRE_HOOK)
            .define('T', Items.STICK).define('R', Items.STRING)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.HOT_STEEL_TRIDENT)
            .pattern("III").pattern(" I ").pattern(" I ")
            .define('I', ModItems.HOT_STEEL_INGOT)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.HOT_STEEL_SHIELD)
            .pattern("I I").pattern("III").pattern(" I ")
            .define('I', ModItems.HOT_STEEL_INGOT)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);

        // 4 arrows + 1 hot steel ingot -> 4 hot steel arrows
        ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, ModItems.HOT_STEEL_ARROW, 4)
            .requires(Items.ARROW, 4)
            .requires(ModItems.HOT_STEEL_INGOT)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);

        // ---- Hot steel decorative blocks ----
        // 6 hot steel blocks -> 4 stairs
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.HOT_STEEL_STAIRS, 4)
            .pattern("B  ").pattern("BB ").pattern("BBB")
            .define('B', ModBlocks.HOT_STEEL_BLOCK)
            .unlockedBy("has_hot_steel_block", has(ModBlocks.HOT_STEEL_BLOCK)).save(exporter);
        // 3 hot steel blocks -> 6 slabs
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.HOT_STEEL_SLAB, 6)
            .pattern("BBB")
            .define('B', ModBlocks.HOT_STEEL_BLOCK)
            .unlockedBy("has_hot_steel_block", has(ModBlocks.HOT_STEEL_BLOCK)).save(exporter);
        // 6 hot steel blocks -> 6 walls
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.HOT_STEEL_WALL, 6)
            .pattern("BBB").pattern("BBB")
            .define('B', ModBlocks.HOT_STEEL_BLOCK)
            .unlockedBy("has_hot_steel_block", has(ModBlocks.HOT_STEEL_BLOCK)).save(exporter);

        // ---- Hot steel forge ----
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.HOT_STEEL_FORGE)
            .pattern("III").pattern("ILI").pattern("III")
            .define('I', ModItems.HOT_STEEL_INGOT).define('L', Items.LAVA_BUCKET)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);

        // ---- Lava bottle ----
        // One bottle per craft, with a blaze-powder cost: the bucket is returned,
        // so a 3-for-1 recipe turned a single lava source into a griefing supply.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.LAVA_BOTTLE)
            .requires(Items.GLASS_BOTTLE)
            .requires(Items.LAVA_BUCKET)
            .requires(Items.BLAZE_POWDER)
            .unlockedBy("has_lava_bucket", has(Items.LAVA_BUCKET)).save(exporter);

        // ---- Hot steel nuggets <-> ingot ----
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.HOT_STEEL_INGOT)
            .pattern("NNN").pattern("NNN").pattern("NNN")
            .define('N', ModItems.HOT_STEEL_NUGGET)
            .unlockedBy("has_hot_steel_nugget", has(ModItems.HOT_STEEL_NUGGET))
            .save(exporter, "hot_steel_ingot_from_nugget");
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.HOT_STEEL_NUGGET, 9)
            .requires(ModItems.HOT_STEEL_INGOT)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);

        // ---- Hot steel fishing rod ----
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.HOT_STEEL_FISHING_ROD)
            .pattern("  I").pattern(" IS").pattern("I S")
            .define('I', ModItems.HOT_STEEL_INGOT).define('S', Items.STRING)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);

        // ---- Hot steel sickle ----
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.HOT_STEEL_SICKLE)
            .pattern(" II").pattern("I  ").pattern(" S ")
            .define('I', ModItems.HOT_STEEL_INGOT).define('S', Items.STICK)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);

        // ---- Hot steel bricks ----
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.HOT_STEEL_BRICKS, 4)
            .pattern("BB").pattern("BB")
            .define('B', ModBlocks.HOT_STEEL_BLOCK)
            .unlockedBy("has_hot_steel_block", has(ModBlocks.HOT_STEEL_BLOCK)).save(exporter);

        // ---- Hot steel door / trapdoor / fence ----
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.HOT_STEEL_DOOR, 3)
            .pattern("BB").pattern("BB").pattern("BB")
            .define('B', ModBlocks.HOT_STEEL_BLOCK)
            .unlockedBy("has_hot_steel_block", has(ModBlocks.HOT_STEEL_BLOCK)).save(exporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.HOT_STEEL_TRAPDOOR, 2)
            .pattern("BB").pattern("BB")
            .define('B', ModBlocks.HOT_STEEL_BLOCK)
            .unlockedBy("has_hot_steel_block", has(ModBlocks.HOT_STEEL_BLOCK)).save(exporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.HOT_STEEL_FENCE, 3)
            .pattern("B B").pattern("B B")
            .define('B', ModBlocks.HOT_STEEL_BLOCK)
            .unlockedBy("has_hot_steel_block", has(ModBlocks.HOT_STEEL_BLOCK)).save(exporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.HOT_STEEL_PRESSURE_PLATE)
            .pattern("BB")
            .define('B', ModBlocks.HOT_STEEL_BLOCK)
            .unlockedBy("has_hot_steel_block", has(ModBlocks.HOT_STEEL_BLOCK)).save(exporter);

        // ---- Hot steel smelter ----
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.HOT_STEEL_SMELTER)
            .pattern("HHH").pattern("HIH").pattern("HHH")
            .define('H', ModBlocks.HOT_STEEL_BLOCK).define('I', Items.IRON_INGOT)
            .unlockedBy("has_hot_steel_block", has(ModBlocks.HOT_STEEL_BLOCK)).save(exporter);

        // ---- Molten core can be smelted back into 2 hot steel ingots ----
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.HOT_STEEL_INGOT, 2)
            .requires(ModItems.MOLTEN_CORE)
            .unlockedBy("has_molten_core", has(ModItems.MOLTEN_CORE)).save(exporter, "molten_core_to_ingots");

        // ---- Hot steel paxel (pickaxe + axe + shovel) ----
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.HOT_STEEL_PAXEL)
            .pattern("IPI").pattern("SAS").pattern(" S ")
            .define('I', ModItems.HOT_STEEL_INGOT)
            .define('P', ModItems.HOT_STEEL_PICKAXE)
            .define('A', ModItems.HOT_STEEL_AXE)
            .define('S', Items.STICK)
            .unlockedBy("has_hot_steel_pickaxe", has(ModItems.HOT_STEEL_PICKAXE)).save(exporter);

        // ---- Hot steel apple ----
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.HOT_STEEL_APPLE)
            .pattern("III").pattern("IAI").pattern("III")
            .define('I', ModItems.HOT_STEEL_INGOT).define('A', Items.APPLE)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);

        // ---- Hot steel chain ----
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.HOT_STEEL_CHAIN, 6)
            .pattern("N N").pattern("N N").pattern("N N")
            .define('N', ModItems.HOT_STEEL_NUGGET)
            .unlockedBy("has_hot_steel_nugget", has(ModItems.HOT_STEEL_NUGGET)).save(exporter);

        // ---- Hot steel ladder ----
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.HOT_STEEL_LADDER, 4)
            .pattern("I I").pattern("III").pattern("I I")
            .define('I', ModItems.HOT_STEEL_INGOT)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);

        // ---- Hot Steel lantern ----
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.HOT_STEEL_LANTERN)
            .pattern("NNN").pattern("NTN").pattern("NNN")
            .define('N', ModItems.HOT_STEEL_NUGGET).define('T', Items.TORCH)
            .unlockedBy("has_hot_steel_nugget", has(ModItems.HOT_STEEL_NUGGET)).save(exporter);

        // =====================================================================
        //  Molten Age recipes
        // =====================================================================

        // 4 molten shards -> 1 molten core
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.MOLTEN_CORE)
            .requires(ModItems.MOLTEN_SHARD, 4)
            .unlockedBy("has_molten_shard", has(ModItems.MOLTEN_SHARD)).save(exporter);

        // 4 hot steel ingots + 1 molten core -> 2 molten steel ingots
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MOLTEN_STEEL_INGOT, 2)
            .pattern(" H ").pattern("HCH").pattern(" H ")
            .define('H', ModItems.HOT_STEEL_INGOT).define('C', ModItems.MOLTEN_CORE)
            .unlockedBy("has_molten_core", has(ModItems.MOLTEN_CORE)).save(exporter);

        // 9 molten steel nuggets <-> molten steel ingot
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MOLTEN_STEEL_INGOT)
            .pattern("NNN").pattern("NNN").pattern("NNN")
            .define('N', ModItems.MOLTEN_STEEL_NUGGET)
            .unlockedBy("has_molten_steel_nugget", has(ModItems.MOLTEN_STEEL_NUGGET))
            .save(exporter, "molten_steel_ingot_from_nugget");
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.MOLTEN_STEEL_NUGGET, 9)
            .requires(ModItems.MOLTEN_STEEL_INGOT)
            .unlockedBy("has_molten_steel_ingot", has(ModItems.MOLTEN_STEEL_INGOT)).save(exporter);

        // 9 molten steel ingots <-> molten steel block
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.MOLTEN_STEEL_BLOCK)
            .pattern("III").pattern("III").pattern("III")
            .define('I', ModItems.MOLTEN_STEEL_INGOT)
            .unlockedBy("has_molten_steel_ingot", has(ModItems.MOLTEN_STEEL_INGOT)).save(exporter);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.MOLTEN_STEEL_INGOT, 9)
            .requires(ModBlocks.MOLTEN_STEEL_BLOCK)
            .unlockedBy("has_molten_steel_block", has(ModBlocks.MOLTEN_STEEL_BLOCK))
            .save(exporter, "molten_steel_ingot_from_block");

        // ---- Molten-forged armor (vanilla patterns) ----
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MOLTEN_STEEL_HELMET)
            .pattern("III").pattern("I I")
            .define('I', ModItems.MOLTEN_STEEL_INGOT)
            .unlockedBy("has_molten_steel_ingot", has(ModItems.MOLTEN_STEEL_INGOT)).save(exporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MOLTEN_STEEL_CHESTPLATE)
            .pattern("I I").pattern("III").pattern("III")
            .define('I', ModItems.MOLTEN_STEEL_INGOT)
            .unlockedBy("has_molten_steel_ingot", has(ModItems.MOLTEN_STEEL_INGOT)).save(exporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MOLTEN_STEEL_LEGGINGS)
            .pattern("III").pattern("I I").pattern("I I")
            .define('I', ModItems.MOLTEN_STEEL_INGOT)
            .unlockedBy("has_molten_steel_ingot", has(ModItems.MOLTEN_STEEL_INGOT)).save(exporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MOLTEN_STEEL_BOOTS)
            .pattern("I I").pattern("I I")
            .define('I', ModItems.MOLTEN_STEEL_INGOT)
            .unlockedBy("has_molten_steel_ingot", has(ModItems.MOLTEN_STEEL_INGOT)).save(exporter);

        // ---- Molten-forged tools & weapons (vanilla patterns) ----
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MOLTEN_STEEL_SWORD)
            .pattern("I").pattern("I").pattern("S")
            .define('I', ModItems.MOLTEN_STEEL_INGOT).define('S', Items.STICK)
            .unlockedBy("has_molten_steel_ingot", has(ModItems.MOLTEN_STEEL_INGOT)).save(exporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.MOLTEN_STEEL_PICKAXE)
            .pattern("III").pattern(" S ").pattern(" S ")
            .define('I', ModItems.MOLTEN_STEEL_INGOT).define('S', Items.STICK)
            .unlockedBy("has_molten_steel_ingot", has(ModItems.MOLTEN_STEEL_INGOT)).save(exporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.MOLTEN_STEEL_AXE)
            .pattern("II").pattern("IS").pattern(" S")
            .define('I', ModItems.MOLTEN_STEEL_INGOT).define('S', Items.STICK)
            .unlockedBy("has_molten_steel_ingot", has(ModItems.MOLTEN_STEEL_INGOT)).save(exporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.MOLTEN_STEEL_SHOVEL)
            .pattern("I").pattern("S").pattern("S")
            .define('I', ModItems.MOLTEN_STEEL_INGOT).define('S', Items.STICK)
            .unlockedBy("has_molten_steel_ingot", has(ModItems.MOLTEN_STEEL_INGOT)).save(exporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.MOLTEN_STEEL_HOE)
            .pattern("II").pattern(" S").pattern(" S")
            .define('I', ModItems.MOLTEN_STEEL_INGOT).define('S', Items.STICK)
            .unlockedBy("has_molten_steel_ingot", has(ModItems.MOLTEN_STEEL_INGOT)).save(exporter);

        // ---- Molten-forged scythe (blade on a curved haft) ----
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MOLTEN_STEEL_SCYTHE)
            .pattern("III").pattern("  S").pattern(" S ")
            .define('I', ModItems.MOLTEN_STEEL_INGOT).define('S', Items.STICK)
            .unlockedBy("has_molten_steel_ingot", has(ModItems.MOLTEN_STEEL_INGOT)).save(exporter);

        // ---- Molten glass (furnace / blast furnace) ----
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Items.GLASS),
                RecipeCategory.BUILDING_BLOCKS, ModBlocks.MOLTEN_GLASS, 0.3f, 200)
            .unlockedBy("has_glass", has(Items.GLASS))
            .save(exporter);
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(Items.GLASS),
                RecipeCategory.BUILDING_BLOCKS, ModBlocks.MOLTEN_GLASS, 0.3f, 100)
            .unlockedBy("has_glass", has(Items.GLASS))
            .save(exporter, "molten_glass_from_blasting");

        // ---- Charred bricks (blast furnace) ----
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(Items.DEEPSLATE_BRICKS),
                RecipeCategory.BUILDING_BLOCKS, ModBlocks.CHARRED_BRICKS, 0.3f, 100)
            .unlockedBy("has_deepslate_bricks", has(Items.DEEPSLATE_BRICKS))
            .save(exporter, "charred_bricks_from_blasting");

        // ---- Molten steel chain ----
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.MOLTEN_STEEL_CHAIN, 6)
            .pattern("N N").pattern("N N").pattern("N N")
            .define('N', ModItems.MOLTEN_STEEL_NUGGET)
            .unlockedBy("has_molten_steel_nugget", has(ModItems.MOLTEN_STEEL_NUGGET)).save(exporter);

        // ---- Molten lantern ----
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.MOLTEN_LANTERN)
            .pattern("NNN").pattern("NTN").pattern("NNN")
            .define('N', ModItems.MOLTEN_STEEL_NUGGET).define('T', Items.TORCH)
            .unlockedBy("has_molten_steel_nugget", has(ModItems.MOLTEN_STEEL_NUGGET)).save(exporter);

        // ---- Molten Altar (survival route to the final boss) ----
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.MOLTEN_ALTAR)
            .pattern("CCC").pattern("CMC").pattern("CCC")
            .define('C', ModBlocks.CHARRED_BRICKS)
            .define('M', ModItems.MOLTEN_CORE)
            .unlockedBy("has_molten_core", has(ModItems.MOLTEN_CORE)).save(exporter);

        // ---- Hot Steel Fireball (throwable, previously creative-only) ----
        ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, ModItems.HOT_STEEL_FIREBALL, 4)
            .requires(ModItems.HOT_STEEL_INGOT)
            .requires(Items.BLAZE_POWDER)
            .requires(Items.GUNPOWDER, 2)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);

        // ---- Hot steel codex ----
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.HOT_STEEL_CODEX)
            .requires(Items.BOOK)
            .requires(ModItems.HOT_STEEL_INGOT)
            .requires(ModItems.MOLTEN_SHARD)
            .unlockedBy("has_hot_steel_ingot", has(ModItems.HOT_STEEL_INGOT)).save(exporter);

        // =====================================================================
        //  Molten Realm
        // =====================================================================

        // Forge Key — reusable portal igniter.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.MOLTEN_PORTAL_IGNITER)
            .requires(ModItems.MOLTEN_CORE)
            .requires(ModItems.HOT_STEEL_INGOT)
            .unlockedBy("has_molten_core", has(ModItems.MOLTEN_CORE)).save(exporter);

        // Emberwood burns down to charcoal like any other log.
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModBlocks.EMBER_LOG),
                RecipeCategory.MISC, Items.CHARCOAL, 0.15f, 200)
            .unlockedBy("has_ember_log", has(ModBlocks.EMBER_LOG))
            .save(exporter, "charcoal_from_ember_log");

        // ---- New Molten Steel endgame equipment ----
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.MOLTEN_STEEL_PAXEL)
            .pattern("IPI").pattern("SAS").pattern(" S ")
            .define('I', ModItems.MOLTEN_STEEL_INGOT)
            .define('P', ModItems.MOLTEN_STEEL_PICKAXE)
            .define('A', ModItems.MOLTEN_STEEL_AXE)
            .define('S', Items.STICK)
            .unlockedBy("has_molten_steel_pickaxe", has(ModItems.MOLTEN_STEEL_PICKAXE)).save(exporter);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MOLTEN_STEEL_MACE)
            .pattern(" I ").pattern("IMI").pattern(" I ")
            .define('I', ModItems.MOLTEN_STEEL_INGOT)
            .define('M', ModItems.MOLTEN_CORE)
            .unlockedBy("has_molten_steel_ingot", has(ModItems.MOLTEN_STEEL_INGOT)).save(exporter);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MOLTEN_STEEL_BOW)
            .pattern(" IR").pattern("I R").pattern(" IR")
            .define('I', ModItems.MOLTEN_STEEL_INGOT).define('R', Items.STRING)
            .unlockedBy("has_molten_steel_ingot", has(ModItems.MOLTEN_STEEL_INGOT)).save(exporter);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MOLTEN_STEEL_SHIELD)
            .pattern("I I").pattern("ISI").pattern(" I ")
            .define('I', ModItems.MOLTEN_STEEL_INGOT).define('S', ModItems.HOT_STEEL_SHIELD)
            .unlockedBy("has_molten_steel_ingot", has(ModItems.MOLTEN_STEEL_INGOT)).save(exporter);

        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.MOLTEN_APPLE)
            .pattern("III").pattern("IAI").pattern("III")
            .define('I', ModItems.MOLTEN_STEEL_INGOT).define('A', ModItems.HOT_STEEL_APPLE)
            .unlockedBy("has_molten_steel_ingot", has(ModItems.MOLTEN_STEEL_INGOT)).save(exporter);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.EMBER_DASH_CHARM)
            .pattern(" B ").pattern("ICI").pattern(" B ")
            .define('I', ModItems.MOLTEN_STEEL_INGOT)
            .define('C', ModItems.MOLTEN_CORE)
            .define('B', Items.BLAZE_POWDER)
            .unlockedBy("has_molten_steel_ingot", has(ModItems.MOLTEN_STEEL_INGOT)).save(exporter);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.FORGE_COMPASS)
            .pattern(" S ").pattern("SCS").pattern(" S ")
            .define('S', ModItems.MOLTEN_SHARD)
            .define('C', Items.COMPASS)
            .unlockedBy("has_molten_shard", has(ModItems.MOLTEN_SHARD)).save(exporter);

        // ---- New Molten Realm building & utility blocks ----
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.EMBER_PLANKS, 4)
            .requires(ModBlocks.EMBER_LOG)
            .unlockedBy("has_ember_log", has(ModBlocks.EMBER_LOG)).save(exporter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.EMBER_STAIRS, 4)
            .pattern("P  ").pattern("PP ").pattern("PPP")
            .define('P', ModBlocks.EMBER_PLANKS)
            .unlockedBy("has_ember_planks", has(ModBlocks.EMBER_PLANKS)).save(exporter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.EMBER_SLAB, 6)
            .pattern("PPP")
            .define('P', ModBlocks.EMBER_PLANKS)
            .unlockedBy("has_ember_planks", has(ModBlocks.EMBER_PLANKS)).save(exporter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.POLISHED_MOLTEN_SLAG, 4)
            .pattern("SS").pattern("SS")
            .define('S', ModBlocks.MOLTEN_SLAG)
            .unlockedBy("has_molten_slag", has(ModBlocks.MOLTEN_SLAG)).save(exporter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.MOLTEN_SLAG_BRICKS, 4)
            .pattern("PP").pattern("PP")
            .define('P', ModBlocks.POLISHED_MOLTEN_SLAG)
            .unlockedBy("has_polished_molten_slag", has(ModBlocks.POLISHED_MOLTEN_SLAG)).save(exporter);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.MOLTEN_BRAZIER)
            .pattern("IMI").pattern("CCC").pattern(" C ")
            .define('I', ModItems.MOLTEN_STEEL_INGOT)
            .define('M', ModItems.MOLTEN_CORE)
            .define('C', ModBlocks.CHARRED_BRICKS)
            .unlockedBy("has_molten_core", has(ModItems.MOLTEN_CORE)).save(exporter);
    }
}
