package com.hotsteel.data;

import java.util.concurrent.CompletableFuture;

import com.hotsteel.registry.ModBlocks;
import com.hotsteel.registry.ModItems;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.core.HolderLookup;

public class ModBlockLootProvider extends FabricBlockLootTableProvider {

    public ModBlockLootProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generate() {
        this.dropSelf(ModBlocks.CRUDE_STEEL_BLOCK);
        this.dropSelf(ModBlocks.STEEL_BLOCK);
        this.dropSelf(ModBlocks.HOT_STEEL_BLOCK);
        this.dropSelf(ModBlocks.HOT_STEEL_STAIRS);
        this.add(ModBlocks.HOT_STEEL_SLAB, this.createSlabItemTable(ModBlocks.HOT_STEEL_SLAB));
        this.dropSelf(ModBlocks.HOT_STEEL_WALL);
        this.dropSelf(ModBlocks.HOT_STEEL_FORGE);
        this.dropSelf(ModBlocks.HOT_STEEL_SMELTER);
        // Fix: DoorBlock must use createDoorTable or breaking it drops 2 doors!
        this.add(ModBlocks.HOT_STEEL_DOOR, this.createDoorTable(ModBlocks.HOT_STEEL_DOOR));
        this.dropSelf(ModBlocks.HOT_STEEL_TRAPDOOR);
        this.dropSelf(ModBlocks.HOT_STEEL_FENCE);
        this.dropSelf(ModBlocks.HOT_STEEL_BRICKS);
        this.dropSelf(ModBlocks.HOT_STEEL_PRESSURE_PLATE);
        this.dropSelf(ModBlocks.HOT_STEEL_LANTERN);
        this.dropSelf(ModBlocks.HOT_STEEL_CHAIN);
        this.dropSelf(ModBlocks.HOT_STEEL_LADDER);

        // ---- Molten Age blocks ----
        this.dropSelf(ModBlocks.MOLTEN_STEEL_BLOCK);
        this.dropSelf(ModBlocks.CHARRED_BRICKS);
        this.dropSelf(ModBlocks.MOLTEN_STEEL_CHAIN);
        this.dropSelf(ModBlocks.MOLTEN_LANTERN);
        this.dropSelf(ModBlocks.MOLTEN_ALTAR);
        this.dropWhenSilkTouch(ModBlocks.MOLTEN_GLASS);

        // ---- Molten Realm ----
        this.dropSelf(ModBlocks.MOLTEN_SLAG);
        this.dropSelf(ModBlocks.ASH_BLOCK);
        this.dropSelf(ModBlocks.EMBER_LOG);
        this.dropSelf(ModBlocks.EMBER_LEAVES);
        this.dropSelf(ModBlocks.EMBER_PLANKS);
        this.dropSelf(ModBlocks.EMBER_STAIRS);
        this.add(ModBlocks.EMBER_SLAB, this.createSlabItemTable(ModBlocks.EMBER_SLAB));
        this.dropSelf(ModBlocks.POLISHED_MOLTEN_SLAG);
        this.dropSelf(ModBlocks.MOLTEN_SLAG_BRICKS);
        this.dropSelf(ModBlocks.MOLTEN_BRAZIER);
        this.add(ModBlocks.MOLTEN_SHARD_ORE,
            this.createOreDrop(ModBlocks.MOLTEN_SHARD_ORE, ModItems.MOLTEN_SHARD));
    }
}
