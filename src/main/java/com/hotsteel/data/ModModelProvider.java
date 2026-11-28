package com.hotsteel.data;

import com.hotsteel.registry.ModBlocks;
import com.hotsteel.registry.ModItems;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.model.ModelTemplates;

public class ModModelProvider extends FabricModelProvider {

    public ModModelProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators gen) {
        gen.createTrivialCube(ModBlocks.CRUDE_STEEL_BLOCK);
        gen.createTrivialCube(ModBlocks.STEEL_BLOCK);
        gen.createTrivialCube(ModBlocks.HOT_STEEL_BLOCK);
        gen.createTrivialCube(ModBlocks.HOT_STEEL_BRICKS);
        gen.createTrivialCube(ModBlocks.HOT_STEEL_SMELTER);

        // ---- Molten Age blocks ----
        gen.createTrivialCube(ModBlocks.MOLTEN_STEEL_BLOCK);
        gen.createTrivialCube(ModBlocks.CHARRED_BRICKS);

        // ---- Molten Realm blocks ----
        gen.createTrivialCube(ModBlocks.MOLTEN_SLAG);
        gen.createTrivialCube(ModBlocks.ASH_BLOCK);
        gen.createTrivialCube(ModBlocks.MOLTEN_SHARD_ORE);
        gen.createTrivialCube(ModBlocks.EMBER_LEAVES);
        // Use woodProvider().log() so side maps to block/ember_log (NOT ember_log_side),
        // fixing the purple-black missing texture checkerboard on Emberwood trees!
        gen.woodProvider(ModBlocks.EMBER_LOG).log(ModBlocks.EMBER_LOG);

        // ---- New Molten Realm building blocks ----
        gen.family(ModBlocks.EMBER_PLANKS)
            .stairs(ModBlocks.EMBER_STAIRS)
            .slab(ModBlocks.EMBER_SLAB);
        gen.createTrivialCube(ModBlocks.POLISHED_MOLTEN_SLAG);
        gen.createTrivialCube(ModBlocks.MOLTEN_SLAG_BRICKS);
        // molten_brazier / molten_glass / molten_altar / molten_portal are hand-written JSON.
    }

    @Override
    public void generateItemModels(ItemModelGenerators gen) {
        gen.generateFlatItem(ModItems.CRUDE_STEEL, ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(ModItems.STEEL_INGOT, ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(ModItems.HOT_STEEL_INGOT, ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(ModItems.HOT_STEEL_NUGGET, ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(ModItems.MOLTEN_CORE, ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(ModItems.HOT_STEEL_APPLE, ModelTemplates.FLAT_ITEM);

        gen.generateFlatItem(ModItems.HOT_STEEL_HELMET, ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(ModItems.HOT_STEEL_CHESTPLATE, ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(ModItems.HOT_STEEL_LEGGINGS, ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(ModItems.HOT_STEEL_BOOTS, ModelTemplates.FLAT_ITEM);

        gen.generateFlatItem(ModItems.HOT_STEEL_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(ModItems.HOT_STEEL_MACE, ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(ModItems.HOT_STEEL_KNIFE, ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(ModItems.HOT_STEEL_SICKLE, ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(ModItems.HOT_STEEL_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(ModItems.HOT_STEEL_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(ModItems.HOT_STEEL_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(ModItems.HOT_STEEL_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(ModItems.HOT_STEEL_PAXEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(ModItems.HOT_STEEL_ARROW, ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(ModItems.HOT_STEEL_FIREBALL, ModelTemplates.FLAT_ITEM);

        // ---- Molten Age items ----
        gen.generateFlatItem(ModItems.MOLTEN_SHARD, ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(ModItems.MOLTEN_STEEL_INGOT, ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(ModItems.MOLTEN_STEEL_NUGGET, ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(ModItems.FORGE_HEART, ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(ModItems.HOT_STEEL_CODEX, ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(ModItems.SCORCHED_PAGE, ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(ModItems.MOLTEN_PORTAL_IGNITER, ModelTemplates.FLAT_ITEM);

        gen.generateFlatItem(ModItems.MOLTEN_STEEL_HELMET, ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(ModItems.MOLTEN_STEEL_CHESTPLATE, ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(ModItems.MOLTEN_STEEL_LEGGINGS, ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(ModItems.MOLTEN_STEEL_BOOTS, ModelTemplates.FLAT_ITEM);

        gen.generateFlatItem(ModItems.MOLTEN_STEEL_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(ModItems.MOLTEN_STEEL_SCYTHE, ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(ModItems.MOLTEN_STEEL_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(ModItems.MOLTEN_STEEL_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(ModItems.MOLTEN_STEEL_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(ModItems.MOLTEN_STEEL_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(ModItems.MOLTEN_STEEL_PAXEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(ModItems.MOLTEN_STEEL_MACE, ModelTemplates.FLAT_HANDHELD_ITEM);

        gen.generateFlatItem(ModItems.MOLTEN_APPLE, ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(ModItems.EMBER_DASH_CHARM, ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(ModItems.FORGE_COMPASS, ModelTemplates.FLAT_ITEM);
        // molten_steel_bow & molten_steel_shield use hand-written models with overrides.
    }
}
