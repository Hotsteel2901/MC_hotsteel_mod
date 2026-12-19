package com.hotsteel.frontier;

import com.hotsteel.HotSteel;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;

/** Deterministic hand-authored blueprints, limited to virgin worldgen and one chunk. */
public final class ReachDungeon extends Feature<NoneFeatureConfiguration> {
    private final ReachRoute route;
    private final boolean outpost;
    public ReachDungeon(Codec<NoneFeatureConfiguration> codec, ReachRoute route, boolean outpost) {
        super(codec); this.route=route; this.outpost=outpost;
    }

    static int rotX(int x,int z,int rotation) {
        return switch(rotation) {case 1->-z;case 2->-x;case 3->z;default->x;};
    }
    static int rotZ(int x,int z,int rotation) {
        return switch(rotation) {case 1->x;case 2->-z;case 3->-x;default->z;};
    }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel world=ctx.level();
        // A /place command or retrogen cannot cut a room into a player build.
        if (!(world instanceof WorldGenRegion)) return false;
        BlockPos p=ctx.origin();
        if (com.hotsteel.archive.ArchiveStructure.reservesChunk((WorldGenRegion)world,p.getX()>>4,p.getZ()>>4) || com.hotsteel.wayline.WaylineStructure.reservesChunk((WorldGenRegion)world,p.getX()>>4,p.getZ()>>4) || com.hotsteel.finale.BellObservatory.reservesChunk((WorldGenRegion)world,p.getX()>>4,p.getZ()>>4)) return false;
        int x=(p.getX()&~15)+7, z=(p.getZ()&~15)+7;
        int y=world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z)-1;
        if (y<58 || y>world.getMaxBuildHeight()-16) return false;
        BlockPos center=new BlockPos(x,y,z);
        var biome=world.getBiome(center).unwrapKey();
        if (biome.isEmpty() || !biome.get().location().equals(route.biome)) return false;
        int rot=ctx.random().nextInt(4);
        Plan plan=new Plan(world,center,rot);
        if (!plan.allowed(outpost?3:7,outpost?0:-19,outpost?7:11)) return false;
        if (outpost) buildOutpost(plan,ctx.random().nextLong()); else buildDungeon(plan,ctx.random().nextLong());
        return true;
    }

    private void buildOutpost(Plan p,long seed) {
        Block tile=ReachBlocks.surface(route);
        for (int x=-3;x<=3;x++) for (int z=-3;z<=3;z++) {
            if (Math.abs(x)+Math.abs(z)>5) continue;
            p.put(x,0,z,tile);
            for (int y=1;y<=3;y++) p.put(x,y,z,Blocks.AIR);
        }
        switch (route) {
            case REED -> {
                for (int x:new int[]{-2,2}) {
                    for (int y=1;y<=4;y++) p.put(x,y,0,Blocks.MANGROVE_LOG);
                    p.put(x,5,0,ReachBlocks.CHANNEL_LAMP);
                }
                for (int x=-2;x<=2;x++) p.put(x,4,0,Blocks.MANGROVE_PLANKS);
            }
            case GLASS -> {
                for (int y=1;y<=6;y++) p.put(0,y,-2,y%2==0?ReachBlocks.CHANNEL_LAMP:Blocks.AMETHYST_BLOCK);
                p.put(-2,2,-1,Blocks.TINTED_GLASS); p.put(2,2,-1,Blocks.TINTED_GLASS);
            }
            case FROST -> {
                for (int x=-2;x<=2;x++) p.put(x,1,-2,Blocks.PACKED_ICE);
                p.put(0,2,-2,ReachBlocks.CHANNEL_LAMP);
                p.put(-2,1,1,Blocks.SPRUCE_LOG); p.put(2,1,1,Blocks.SPRUCE_LOG);
            }
            case IRON -> {
                for (int y=1;y<=4;y++) p.put(-2,y,-2,Blocks.POLISHED_BASALT);
                for (int y=1;y<=3;y++) p.put(2,y,-2,Blocks.POLISHED_BASALT);
                p.put(-2,5,-2,ReachBlocks.CHANNEL_LAMP);
            }
            case HEART -> {
                for (int i=-2;i<=2;i++) {p.put(i,1,-2,Blocks.CUT_COPPER); p.put(-2,1,i,Blocks.CUT_COPPER);}
                p.put(0,1,0,ReachBlocks.WAYSTONE);
            }
        }
        p.console(0,1,-1,4);
        p.chest(0,1,2,"outpost_"+route.id,seed);
    }

    private void buildDungeon(Plan p,long seed) {
        Block tile=ReachBlocks.surface(route);
        Block wall=switch(route) {
            case REED -> Blocks.MUD_BRICKS; case GLASS -> Blocks.POLISHED_BLACKSTONE_BRICKS;
            case FROST -> Blocks.STONE_BRICKS; case IRON -> Blocks.POLISHED_DEEPSLATE;
            case HEART -> Blocks.DEEPSLATE_TILES;
        };
        // Three dedicated levels: exposed approach, bypassable mechanism galleries,
        // and a clear boss arena. A continuous emergency ladder never depends on puzzle state.
        for (int x=-7;x<=7;x++) for (int z=-7;z<=7;z++) {
            p.put(x,0,z,tile);
            for (int y=1;y<=5;y++) p.put(x,y,z,Blocks.AIR);
            if (Math.abs(x)>=7 || Math.abs(z)>=7) {
                for (int dy=-18;dy<=2;dy++) p.put(x,dy,z,wall);
                if (Math.abs(x)==7 && Math.abs(z)==7)
                    for (int dy=3;dy<=8;dy++) p.put(x,dy,z,dy==8?ReachBlocks.CHANNEL_LAMP:wall);
            } else {
                for (int dy=-18;dy<=-1;dy++) {
                    boolean deck=dy==-18 || dy==-11 || dy==-5;
                    p.put(x,dy,z,deck?tile:Blocks.AIR);
                }
            }
        }
        for (int x=-2;x<=2;x++) for (int y=1;y<=3;y++) p.put(x,y,7,Blocks.AIR);
        for (int x=-3;x<=3;x++) for (int z=-1;z<=3;z++) {
            if (route==ReachRoute.REED) {
                if ((x+z)%3==0) p.put(x,1,z,Blocks.DARK_OAK_FENCE);
            } else if (route==ReachRoute.FROST) {
                p.put(x,0,z,((x+z)&1)==0?Blocks.BLUE_ICE:Blocks.SNOW_BLOCK);
            } else if (route==ReachRoute.GLASS) {
                if (x%2!=0 && z==2) { p.put(x,1,z,Blocks.TINTED_GLASS); p.put(x,2,z,Blocks.TINTED_GLASS); }
            } else if (route==ReachRoute.IRON) {
                if (x%2==0 && z==2) { p.put(x,1,z,Blocks.IRON_BARS); p.put(x,2,z,Blocks.IRON_BARS); }
            } else if (z==2) p.put(x,1,z,Blocks.CHISELED_COPPER);
        }
        // Bespoke galleries (each still has a traversable, non-griefable perimeter route).
        gallery(p,-4,route,tile);
        gallery(p,-10,route,tile);
        Direction ladderFace=Direction.EAST;
        for(int rotation=0;rotation<p.rot;rotation++) ladderFace=ladderFace.getClockWise();
        for (int y=-17;y<=2;y++) {
            p.put(-6,y,0,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,ladderFace));
        }
        for (int z:new int[]{-5,5}) for (int x:new int[]{-5,5}) {
            for (int floor:new int[]{-18,-11,-5,0}) p.put(x,floor+1,z,ReachBlocks.CHANNEL_LAMP);
        }
        // A/B locations deliberately force traversal between separate galleries.
        p.console(0,1,-5,0);
        p.console(5,-4,3,1);
        p.console(-4,-10,-4,2);
        p.console(0,-17,4,3);
        p.put(5,1,-5,ReachBlocks.WAYSTONE);
        p.chest(4,1,-5,"approach_"+route.id,seed);
        p.chest(4,-17,4,"vault_"+route.id,seed+531);
    }

    private static void gallery(Plan p,int floor,ReachRoute route,Block tile) {
        for (int i=-4;i<=4;i++) {
            switch (route) {
                case REED -> {
                    p.put(i,floor-1,-1,Blocks.WATER);
                    if (i%2==0) p.put(i,floor,-1,Blocks.MANGROVE_PLANKS);
                    p.put(i,floor-1,1,Blocks.WATER);
                }
                case FROST -> {
                    p.put(i,floor-1,-2,Blocks.PACKED_ICE);
                    if (i%2==0) p.put(i,floor,2,Blocks.BLUE_ICE);
                }
                case GLASS -> {
                    if (i!=0) { p.put(i,floor,0,Blocks.TINTED_GLASS); p.put(i,floor+1,0,Blocks.TINTED_GLASS); }
                    if (i%2==0) p.put(i,floor-1,1,ReachBlocks.CHANNEL_LAMP);
                }
                case IRON -> {
                    if (i!=1 && i!=-1) {p.put(0,floor,i,Blocks.IRON_BARS);p.put(0,floor+1,i,Blocks.IRON_BARS);}
                    p.put(2,floor-1,i,Blocks.COPPER_BLOCK);
                }
                case HEART -> {
                    p.put(i,floor-1,i,i%2==0?ReachBlocks.CHANNEL_LAMP:tile);
                    if (i%2==0) p.put(-i,floor,i,Blocks.CUT_COPPER);
                }
            }
        }
    }

    private final class Plan {
        final WorldGenLevel world;
        final BlockPos base;
        final int rot;
        Plan(WorldGenLevel world,BlockPos base,int rot) {this.world=world;this.base=base;this.rot=rot;}
        BlockPos at(int x,int y,int z) { return base.offset(rotX(x,z,rot),y,rotZ(x,z,rot)); }

        boolean allowed(int radius,int bottom,int top) {
            int maxDelta=route==ReachRoute.GLASS?20:14;
            int count=0;
            for (int x=-radius;x<=radius;x+=Math.max(1,radius/2))
                for (int z=-radius;z<=radius;z+=Math.max(1,radius/2)) {
                    var p=at(x,0,z);
                    var diff=world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,p.getX(),p.getZ())-base.getY();
                    if (Math.abs(diff)>maxDelta) return false;
                    if (world.getFluidState(p).isEmpty()) count++;
                }
            if (count<8) return false;
            for (int x=-radius;x<=radius;x++) for (int z=-radius;z<=radius;z++)
                for (int y=bottom;y<=top;y++) {
                    var p=at(x,y,z);
                    var s=world.getBlockState(p);
                    if (s.hasBlockEntity() || s.is(Blocks.BEDROCK) || s.is(ReachBlocks.CONSOLE)) return false;
                }
            return true;
        }
        void put(int x,int y,int z,Block block) { put(x,y,z,block.defaultBlockState()); }
        void put(int x,int y,int z,BlockState state) {
            if (state.hasProperty(LadderBlock.FACING) && state.is(Blocks.LADDER)) {
                Direction d=Direction.EAST;
                for (int i=0;i<rot;i++) d=d.getClockWise();
                state=state.setValue(LadderBlock.FACING,d);
            }
            world.setBlock(at(x,y,z),state,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
        }
        void chest(int x,int y,int z,String table,long seed) {
            put(x,y,z,Blocks.CHEST);
            if (world.getBlockEntity(at(x,y,z)) instanceof RandomizableContainerBlockEntity chest) {
                chest.setLootTable(ResourceKey.<LootTable>create(Registries.LOOT_TABLE,HotSteel.id("chests/reach/"+table)));
                chest.setLootTableSeed(seed);
            }
        }
        void console(int x,int y,int z,int node) {
            put(x,y,z,ReachBlocks.CONSOLE);
            if (world.getBlockEntity(at(x,y,z)) instanceof ReachConsoleEntity c) c.configure(route,node,rot);
        }
    }
}
