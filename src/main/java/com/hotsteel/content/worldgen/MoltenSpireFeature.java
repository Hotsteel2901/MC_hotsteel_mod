package com.hotsteel.content.worldgen;

import com.hotsteel.registry.ModBlocks;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A cluster of jagged Molten Slag spires. Vanilla {@code basalt_columns} always
 * places basalt, which made the realm's "slag spires" look like a Nether
 * reskin; this feature uses the realm's own stone.
 */
public class MoltenSpireFeature extends Feature<NoneFeatureConfiguration> {

    public MoltenSpireFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        if (!level.getBlockState(origin).canBeReplaced()) {
            return false;
        }
        int height = 1 + random.nextInt(4);
        for (int i = 0; i < height; i++) {
            BlockPos pos = origin.above(i);
            if (!level.getBlockState(pos).canBeReplaced()) {
                break;
            }
            level.setBlock(pos, ModBlocks.MOLTEN_SLAG.defaultBlockState(), 2);
        }
        // A couple of shorter side spikes make the cluster read as a formation.
        for (int i = 0; i < 2; i++) {
            int dx = random.nextInt(3) - 1;
            int dz = random.nextInt(3) - 1;
            if (dx == 0 && dz == 0) {
                continue;
            }
            int sideHeight = 1 + random.nextInt(2);
            for (int y = 0; y < sideHeight; y++) {
                BlockPos pos = origin.offset(dx, y, dz);
                if (!level.getBlockState(pos).canBeReplaced()) {
                    break;
                }
                level.setBlock(pos, ModBlocks.MOLTEN_SLAG.defaultBlockState(), 2);
            }
        }
        return true;
    }
}
