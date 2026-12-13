package com.hotsteel.content.worldgen;

import com.hotsteel.HotSteel;
import com.hotsteel.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;

/** Three survey structures, each confined to its own chunk and cavern surface. */
public final class SurveyStationFeature extends Feature<NoneFeatureConfiguration> {
    public SurveyStationFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        BlockPos sample = ctx.origin();
        // Chunk-local stepped candidates: vanilla's per-layer sampler sees one
        // column and may miss the shore of a broad lava lake. Never carve terrain.
        int chunkX=sample.getX() & ~15, chunkZ=sample.getZ() & ~15;
        BlockPos base=null;
        String station="";
        search:
        for (int y=33; y<=99; y++) {
            for (int[] offset : CANDIDATES) {
                BlockPos candidate=new BlockPos(chunkX+offset[0],y,chunkZ+offset[1]);
                station=stationKind(level,candidate);
                if (!station.isEmpty() && canPlace(level,candidate,station)) {
                    base=candidate;
                    break search;
                }
            }
        }
        if (base==null) return false;

        if (station.equals("slag_signal")) {
            for (int i=-3; i<=3; i++) {
                put(level, base.offset(i,0,0), ModBlocks.POLISHED_MOLTEN_SLAG);
                put(level, base.offset(0,0,i), ModBlocks.POLISHED_MOLTEN_SLAG);
            }
            for (int x : new int[]{-2,2}) {
                for (int y=0; y<4; y++) put(level,base.offset(x,y,0),ModBlocks.CHARRED_BRICKS);
                put(level,base.offset(x,4,0),ModBlocks.MOLTEN_LANTERN);
            }
            for (int x=-1;x<=1;x++) put(level,base.offset(x,3,0),ModBlocks.HOT_STEEL_BRICKS);
            put(level,base.offset(0,4,0),ModBlocks.MOLTEN_BRAZIER);
        } else if (station.equals("ember_archive")) {
            for (int x=-2;x<=2;x++) for (int z=-2;z<=2;z++) {
                put(level,base.offset(x,0,z),ModBlocks.EMBER_PLANKS);
                if (Math.abs(x)+Math.abs(z)<=3) put(level,base.offset(x,4,z),ModBlocks.EMBER_PLANKS);
            }
            for (int x : new int[]{-2,2}) for (int z : new int[]{-2,2}) {
                for (int y=1;y<=4;y++) put(level,base.offset(x,y,z),ModBlocks.EMBER_LOG);
                put(level,base.offset(x,5,z),ModBlocks.MOLTEN_LANTERN);
            }
            for (int x=-1;x<=1;x++) put(level,base.offset(x,2,-2),ModBlocks.MOLTEN_GLASS);
        } else {
            for (int i=-3;i<=3;i++) for (int j=-2;j<=2;j++)
                put(level,base.offset(i,0,j),ModBlocks.MOLTEN_SLAG_BRICKS);
            for (int z : new int[]{-2,2}) for (int x=-2;x<=2;x++) {
                put(level,base.offset(x,1,z),ModBlocks.POLISHED_MOLTEN_SLAG);
                if (Math.abs(x)==2) {
                    put(level,base.offset(x,2,z),Blocks.OBSIDIAN);
                    put(level,base.offset(x,3,z),ModBlocks.MOLTEN_LANTERN);
                }
            }
            put(level,base.offset(1,1,0),ModBlocks.MOLTEN_GLASS);
        }
        // Extend only into air; the docks never replace a lava source or terrain.
        for (int[] support : SUPPORTS) {
            if (station.equals("slag_signal") && support[0]!=0 && support[1]!=0) continue;
            for (int dy=-1;dy>=-4;dy--) {
                BlockPos pier=base.offset(support[0],dy,support[1]);
                if (!level.getBlockState(pier).isAir()) break;
                put(level,pier,ModBlocks.CHARRED_BRICKS);
            }
        }
        BlockPos chest=base.above();
        put(level,chest,Blocks.CHEST);
        if (level.getBlockEntity(chest) instanceof RandomizableContainerBlockEntity container) {
            ResourceKey<LootTable> table=ResourceKey.create(Registries.LOOT_TABLE,HotSteel.id("chests/"+station));
            container.setLootTable(table);
            container.setLootTableSeed(ctx.random().nextLong());
        }
        return true;
    }

    private static final int[][] SUPPORTS={{0,0},{-2,-2},{-2,2},{2,-2},{2,2}};
    private static final int[][] CANDIDATES={{8,8},{5,5},{5,11},{11,5},{11,11}};

    private static String stationKind(WorldGenLevel level, BlockPos pos) {
        return switch (level.getBiome(pos).unwrapKey().map(key -> key.location().toString()).orElse("")) {
            case "hotsteel:slag_wastes" -> "slag_signal";
            case "hotsteel:emberwood" -> "ember_archive";
            case "hotsteel:obsidian_sea" -> "obsidian_breakwater";
            default -> "";
        };
    }

    private static boolean canPlace(WorldGenLevel level, BlockPos pos, String kind) {
        // Fast check before the complete blueprint volume.
        if (!level.getBlockState(pos).isAir() || !level.getBlockState(pos.above()).isAir()) return false;
        boolean foundation=false;
        for (int[] support : SUPPORTS) {
            for (int dy=-1;dy>=-3;dy--) {
                var state=level.getBlockState(pos.offset(support[0],dy,support[1]));
                if (state.isSolid() && state.getFluidState().isEmpty()
                    || kind.equals("obsidian_breakwater") && !state.getFluidState().isEmpty()) {
                    foundation=true; break;
                }
            }
            if (foundation) break;
        }
        if (!foundation) return false;
        for (int x=-3; x<=3; x++) for (int z=-3; z<=3; z++) {
            for (int y=0; y<=5; y++) {
                var state=level.getBlockState(pos.offset(x,y,z));
                if (!state.canBeReplaced() || !state.getFluidState().isEmpty() || state.hasBlockEntity()) return false;
            }
        }
        return true;
    }

    private static void put(WorldGenLevel level, BlockPos pos, Block block) {
        level.setBlock(pos,block.defaultBlockState(),Block.UPDATE_CLIENTS);
    }
}
