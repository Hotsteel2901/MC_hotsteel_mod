package com.hotsteel.data;

import java.util.concurrent.CompletableFuture;

import com.hotsteel.registry.ModBlocks;
import com.hotsteel.frontier.ReachBlocks;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;

public class ModBlockTagProvider extends FabricTagProvider.BlockTagProvider {

    public ModBlockTagProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    private static ResourceKey<Block> key(Block block) {
        return BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow();
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
            .add(key(ModBlocks.CRUDE_STEEL_BLOCK))
            .add(key(ModBlocks.STEEL_BLOCK))
            .add(key(ModBlocks.HOT_STEEL_BLOCK))
            .add(key(ModBlocks.HOT_STEEL_STAIRS))
            .add(key(ModBlocks.HOT_STEEL_SLAB))
            .add(key(ModBlocks.HOT_STEEL_WALL))
            .add(key(ModBlocks.HOT_STEEL_FORGE))
            .add(key(ModBlocks.HOT_STEEL_SMELTER))
            .add(key(ModBlocks.HOT_STEEL_DOOR))
            .add(key(ModBlocks.HOT_STEEL_TRAPDOOR))
            .add(key(ModBlocks.HOT_STEEL_FENCE))
            .add(key(ModBlocks.HOT_STEEL_BRICKS))
            .add(key(ModBlocks.HOT_STEEL_PRESSURE_PLATE))
            .add(key(ModBlocks.HOT_STEEL_LANTERN))
            .add(key(ModBlocks.HOT_STEEL_CHAIN))
            // ---- Molten Age blocks ----
            .add(key(ModBlocks.MOLTEN_STEEL_BLOCK))
            .add(key(ModBlocks.MOLTEN_ALTAR))
            .add(key(ModBlocks.MOLTEN_GLASS))
            .add(key(ModBlocks.CHARRED_BRICKS))
            .add(key(ModBlocks.MOLTEN_STEEL_CHAIN))
            .add(key(ModBlocks.MOLTEN_LANTERN));
        // Ladders must be in the climbable tag or the player cannot climb them.
        this.tag(BlockTags.CLIMBABLE)
            .add(key(ModBlocks.HOT_STEEL_LADDER));
        this.tag(BlockTags.NEEDS_STONE_TOOL)
            .add(key(ModBlocks.CRUDE_STEEL_BLOCK))
            .add(key(ModBlocks.STEEL_BLOCK))
            .add(key(ModBlocks.CHARRED_BRICKS));
        this.tag(BlockTags.NEEDS_DIAMOND_TOOL)
            .add(key(ModBlocks.HOT_STEEL_BLOCK))
            .add(key(ModBlocks.HOT_STEEL_STAIRS))
            .add(key(ModBlocks.HOT_STEEL_SLAB))
            .add(key(ModBlocks.HOT_STEEL_WALL))
            .add(key(ModBlocks.HOT_STEEL_FORGE))
            .add(key(ModBlocks.HOT_STEEL_SMELTER))
            .add(key(ModBlocks.HOT_STEEL_DOOR))
            .add(key(ModBlocks.HOT_STEEL_TRAPDOOR))
            .add(key(ModBlocks.HOT_STEEL_FENCE))
            .add(key(ModBlocks.HOT_STEEL_BRICKS))
            .add(key(ModBlocks.HOT_STEEL_PRESSURE_PLATE))
            .add(key(ModBlocks.HOT_STEEL_LANTERN))
            .add(key(ModBlocks.HOT_STEEL_CHAIN))
            // ---- Molten Age blocks ----
            .add(key(ModBlocks.MOLTEN_STEEL_BLOCK))
            .add(key(ModBlocks.MOLTEN_ALTAR))
            .add(key(ModBlocks.MOLTEN_STEEL_CHAIN))
            .add(key(ModBlocks.MOLTEN_LANTERN));
        // Hot steel block can power beacons like the vanilla metal blocks.
        this.tag(BlockTags.BEACON_BASE_BLOCKS)
            .add(key(ModBlocks.HOT_STEEL_BLOCK))
            .add(key(ModBlocks.MOLTEN_STEEL_BLOCK));
        // Decor category tags.
        this.tag(BlockTags.STAIRS).add(key(ModBlocks.HOT_STEEL_STAIRS));
        this.tag(BlockTags.SLABS).add(key(ModBlocks.HOT_STEEL_SLAB));
        this.tag(BlockTags.WALLS).add(key(ModBlocks.HOT_STEEL_WALL));
        // Doors / trapdoors / fences / pressure plates
        this.tag(BlockTags.DOORS).add(key(ModBlocks.HOT_STEEL_DOOR));
        this.tag(BlockTags.TRAPDOORS).add(key(ModBlocks.HOT_STEEL_TRAPDOOR));
        this.tag(BlockTags.FENCES).add(key(ModBlocks.HOT_STEEL_FENCE));
        this.tag(BlockTags.PRESSURE_PLATES).add(key(ModBlocks.HOT_STEEL_PRESSURE_PLATE));

        // ---- Molten Realm ----
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
            .add(key(ModBlocks.HOT_STEEL_LADDER))
            .add(key(ModBlocks.MOLTEN_SLAG))
            .add(key(ModBlocks.POLISHED_MOLTEN_SLAG))
            .add(key(ModBlocks.MOLTEN_SLAG_BRICKS))
            .add(key(ModBlocks.MOLTEN_BRAZIER))
            .add(key(ModBlocks.MOLTEN_SHARD_ORE))
            .add(key(ReachBlocks.WAYSTONE))
            .add(key(ReachBlocks.REED_TILE))
            .add(key(ReachBlocks.GLASS_TILE))
            .add(key(ReachBlocks.FROST_TILE))
            .add(key(ReachBlocks.IRON_TILE))
            .add(key(ReachBlocks.HEART_TILE))
            .add(key(ReachBlocks.CHANNEL_LAMP));
        this.tag(BlockTags.MINEABLE_WITH_SHOVEL).add(key(ModBlocks.ASH_BLOCK));
        this.tag(BlockTags.MINEABLE_WITH_AXE)
            .add(key(ModBlocks.EMBER_LOG))
            .add(key(ModBlocks.EMBER_PLANKS))
            .add(key(ModBlocks.EMBER_STAIRS))
            .add(key(ModBlocks.EMBER_SLAB));
        this.tag(BlockTags.MINEABLE_WITH_HOE).add(key(ModBlocks.EMBER_LEAVES));
        this.tag(BlockTags.NEEDS_STONE_TOOL)
            .add(key(ModBlocks.MOLTEN_SLAG))
            .add(key(ModBlocks.POLISHED_MOLTEN_SLAG))
            .add(key(ModBlocks.MOLTEN_SLAG_BRICKS));
        this.tag(BlockTags.NEEDS_IRON_TOOL)
            .add(key(ModBlocks.MOLTEN_SHARD_ORE))
            .add(key(ModBlocks.MOLTEN_BRAZIER));
        this.tag(BlockTags.LEAVES).add(key(ModBlocks.EMBER_LEAVES));
        this.tag(BlockTags.LOGS).add(key(ModBlocks.EMBER_LOG));
        this.tag(BlockTags.PLANKS).add(key(ModBlocks.EMBER_PLANKS));
        this.tag(BlockTags.WOODEN_STAIRS).add(key(ModBlocks.EMBER_STAIRS));
        this.tag(BlockTags.WOODEN_SLABS).add(key(ModBlocks.EMBER_SLAB));
    }
}
