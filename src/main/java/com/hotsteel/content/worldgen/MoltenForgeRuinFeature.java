package com.hotsteel.content.worldgen;

import com.hotsteel.HotSteel;
import com.hotsteel.registry.ModBlocks;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * A surface landmark of the Molten Realm: a cracked 9x9 forge platform, four
 * Hot Steel pillars, a central Molten Altar, and a loot chest. Anchored on
 * solid terrain with charred-brick foundation piers so it never floats over lava.
 */
public class MoltenForgeRuinFeature extends Feature<NoneFeatureConfiguration> {

    private static final ResourceKey<LootTable> LOOT_TABLE =
        ResourceKey.create(Registries.LOOT_TABLE, HotSteel.id("chests/molten_forge_ruin"));

    public MoltenForgeRuinFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        // Stay inside the cavern (below ceiling, above lava sea) and require solid ground beneath.
        if (origin.getY() < 33 || origin.getY() > 108) {
            return false;
        }
        BlockState below = level.getBlockState(origin.below());
        if (!level.getBlockState(origin).canBeReplaced()
            || !below.isSolid()
            || !below.getFluidState().isEmpty()
            || below.is(Blocks.BEDROCK)) {
            return false;
        }

        // 9x9 platform: charred brick rim, molten slag floor, plus downward support piers.
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                boolean rim = Math.abs(dx) == 4 || Math.abs(dz) == 4;
                level.setBlock(origin.offset(dx, -1, dz),
                    (rim ? ModBlocks.CHARRED_BRICKS : ModBlocks.MOLTEN_SLAG).defaultBlockState(), 2);
                for (int dy = 0; dy <= 5; dy++) {
                    BlockPos clearPos = origin.offset(dx, dy, dz);
                    if (!level.getBlockState(clearPos).is(Blocks.BEDROCK)) {
                        level.setBlock(clearPos, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
                // Extend corner/rim foundations down to solid rock so ruins never hover.
                if (rim) {
                    for (int dy = -2; dy >= -10; dy--) {
                        BlockPos pierPos = origin.offset(dx, dy, dz);
                        BlockState pierState = level.getBlockState(pierPos);
                        if (pierState.isSolid() && pierState.getFluidState().isEmpty()) {
                            break;
                        }
                        level.setBlock(pierPos, ModBlocks.CHARRED_BRICKS.defaultBlockState(), 2);
                    }
                }
            }
        }

        // Four broken Hot Steel pillars topped with glowing lanterns on some corners.
        for (int dx : new int[] {-3, 3}) {
            for (int dz : new int[] {-3, 3}) {
                int height = 2 + random.nextInt(3);
                for (int dy = 0; dy < height; dy++) {
                    level.setBlock(origin.offset(dx, dy, dz),
                        ModBlocks.HOT_STEEL_BRICKS.defaultBlockState(), 2);
                }
                if (random.nextBoolean()) {
                    level.setBlock(origin.offset(dx, height, dz),
                        ModBlocks.MOLTEN_LANTERN.defaultBlockState(), 2);
                }
            }
        }

        // Central 3x3 Hot Steel dais with the altar.
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.setBlock(origin.offset(dx, 0, dz),
                    ModBlocks.HOT_STEEL_BLOCK.defaultBlockState(), 2);
            }
        }
        level.setBlock(origin.above(), ModBlocks.MOLTEN_ALTAR.defaultBlockState(), 2);
        level.getBlockEntity(origin.above());

        // Loot chest behind one of the pillars.
        BlockPos chestPos = origin.offset(-3, 0, 3);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 2);
        BlockEntity blockEntity = level.getBlockEntity(chestPos);
        if (blockEntity instanceof RandomizableContainerBlockEntity container) {
            container.setLootTable(LOOT_TABLE);
            container.setLootTableSeed(random.nextLong());
        }

        // A few lava pools in the corners for atmosphere.
        for (int dx : new int[] {-2, 2}) {
            for (int dz : new int[] {-2, 2}) {
                if (random.nextBoolean()) {
                    level.setBlock(origin.offset(dx, -1, dz), Blocks.LAVA.defaultBlockState(), 2);
                }
            }
        }
        return true;
    }
}
