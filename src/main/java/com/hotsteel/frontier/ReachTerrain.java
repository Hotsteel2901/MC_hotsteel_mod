package com.hotsteel.frontier;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Ground scatter restricted to each selected biome, no post-generation edits. */
public final class ReachTerrain extends Feature<NoneFeatureConfiguration> {
    private final ReachRoute route;
    public ReachTerrain(Codec<NoneFeatureConfiguration> codec,ReachRoute route) {
        super(codec); this.route=route;
    }
    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel world=ctx.level();
        if (!(world instanceof WorldGenRegion)) return false;
        int xx=ctx.origin().getX()&~15, zz=ctx.origin().getZ()&~15, placed=0;
        var rnd=ctx.random();
        for (int i=0;i<31;i++) {
            int x=xx+rnd.nextInt(16),z=zz+rnd.nextInt(16);
            var b=new BlockPos(x,world.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x,z)-1,z);
            if (b.getY()<51 || b.getY()>world.getMaxBuildHeight()-8) continue;
            if (!world.getBiome(b).unwrapKey().map(k->k.location().equals(route.biome)).orElse(false)) continue;
            var ground=world.getBlockState(b);
            if (!(ground.is(Blocks.GRASS_BLOCK)||ground.is(Blocks.STONE)||ground.is(Blocks.SAND)||ground.is(Blocks.GRAVEL)||ground.is(Blocks.DIRT))) continue;
            Block cover=switch(route) {
                case REED -> rnd.nextInt(3)==0?Blocks.MUD:Blocks.ROOTED_DIRT;
                case GLASS -> rnd.nextInt(9)==0?Blocks.BUDDING_AMETHYST:Blocks.CALCITE;
                case FROST -> rnd.nextInt(8)==0?Blocks.PACKED_ICE:Blocks.SNOW_BLOCK;
                case IRON -> rnd.nextInt(5)==0?Blocks.RAW_IRON_BLOCK:Blocks.TUFF;
                case HEART -> rnd.nextInt(4)==0?Blocks.POLISHED_TUFF:Blocks.PODZOL;
            };
            world.setBlock(b,cover.defaultBlockState(),Block.UPDATE_CLIENTS);
            placed++;
        }
        return placed>0;
    }
}
