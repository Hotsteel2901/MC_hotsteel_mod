package com.hotsteel.frontier;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Hand-authored field sites distinct from the legacy vaults. A site owns at most one newly decorated chunk. */
public final class ReachExpedition extends Feature<NoneFeatureConfiguration> {
    public static final int FIRST=5, RESOLVE=8;
    private final ReachRoute route;
    public ReachExpedition(Codec<NoneFeatureConfiguration> codec, ReachRoute route) {
        super(codec); this.route=route;
    }
    public static boolean hasSite(ReachRoute route) {
        return route==ReachRoute.REED || route==ReachRoute.GLASS || route==ReachRoute.FROST;
    }
    public static long siteAt(BlockPos p) { return ChunkPos.asLong(p.getX()>>4,p.getZ()>>4); }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        if (!(ctx.level() instanceof WorldGenRegion world)) return false;
        var origin=ctx.origin();
        if (com.hotsteel.archive.ArchiveStructure.reservesChunk(world,origin.getX()>>4,origin.getZ()>>4) || com.hotsteel.wayline.WaylineStructure.reservesChunk(world,origin.getX()>>4,origin.getZ()>>4) || com.hotsteel.finale.BellObservatory.reservesChunk(world,origin.getX()>>4,origin.getZ()>>4)) return false;
        int x=(origin.getX()&~15)+7,z=(origin.getZ()&~15)+7;
        int y=world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z)-1;
        var at=new BlockPos(x,y,z);
        if (y<62 || y>world.getMaxBuildHeight()-18 ||
            !world.getBiome(at).unwrapKey().map(k->k.location().equals(route.biome)).orElse(false)) return false;
        var writer=new Writer(world,at);
        int floor=route==ReachRoute.FROST?-9:route==ReachRoute.REED?-3:-1;
        // Limit both relief and sunk cost. Check other generated landmarks before writing a single block.
        for (int dx=-7;dx<=7;dx++) for (int dz=-7;dz<=7;dz++) {
            if (dx%3==0 && dz%3==0 &&
                Math.abs(world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x+dx,z+dz)-1-y)>9) return false;
            for (int dy= floor;dy<=12;dy++) {
                var state=world.getBlockState(at.offset(dx,dy,dz));
                if (state.hasBlockEntity() || state.is(Blocks.BEDROCK)) return false;
            }
        }
        switch(route) {
            case REED -> polder(writer);
            case GLASS -> reflector(writer);
            case FROST -> icehouse(writer);
            default -> { return false; }
        }
        return true;
    }

    /** Wide shallow watercourse; boardwalk and stepping stones are independent paths. */
    private static void polder(Writer w) {
        for (int x=-6;x<=6;x++) for (int z=-6;z<=6;z++) {
            w.put(x,-2,z,Blocks.CLAY);
            w.put(x,-1,z,Math.abs(x)<4?Blocks.WATER:Blocks.MUD_BRICKS);
            w.put(x,0,z,(Math.abs(x)>=4||Math.abs(z)>=5)?Blocks.MANGROVE_PLANKS:Blocks.AIR);
            for(int y=1;y<=3;y++) w.put(x,y,z,Blocks.AIR);
            if (Math.abs(x)==6 && z%3==0) w.put(x,1,z,Blocks.MANGROVE_FENCE);
        }
        for (int z=-4;z<=4;z+=2) w.put(z%4==0?-2:2,0,z,ReachBlocks.REED_TILE);
        for (int x=-5;x<=5;x++) w.put(x,0,4,Blocks.MANGROVE_PLANKS);
        for (int x:new int[]{-5,5}) for(int z:new int[]{-5,5}) {
            w.put(x,1,z,Blocks.MANGROVE_LOG); w.put(x,2,z,ReachBlocks.CHANNEL_LAMP);
        }
        // Two open, lit water pockets >12 horizontal blocks apart within the original boardwalk.
        // The adjacent quay remains walkable; never dig into another chunk or touch a puzzle console.
        for(int sign:new int[]{-1,1}) {
            int x=5*sign,z=4*sign;
            w.put(x,-2,z,Blocks.SEA_LANTERN);
            w.put(x,-1,z,Blocks.WATER);
            w.put(x,0,z,Blocks.AIR);
            w.put(x,1,z,Blocks.AIR);
        }
        w.console(0,1,5,5); w.console(-5,1,-2,6); w.console(5,1,1,7); w.console(0,1,-5,8);
    }

    /** Split-height crystal tower. A roof ladder bypasses the exterior stepped terraces on return. */
    private static void reflector(Writer w) {
        for(int x=-5;x<=5;x++) for(int z=-5;z<=5;z++) {
            w.put(x,0,z,Blocks.SMOOTH_BASALT);
            for(int y=1;y<=11;y++) w.put(x,y,z,Blocks.AIR);
            if (Math.abs(x)<=2 && Math.abs(z)<=2 && !(x==-1&&z==2)) {
                w.put(x,4,z,ReachBlocks.GLASS_TILE); w.put(x,9,z,ReachBlocks.GLASS_TILE);
            }
        }
        for(int y=1;y<=11;y++) {
            w.put(-2,y,2,Blocks.CALCITE);
            w.state(-1,y,2,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.EAST));
            w.put(2,y,-2,y%3==0?ReachBlocks.CHANNEL_LAMP:Blocks.AMETHYST_BLOCK);
        }
        for(int x=-4;x<=4;x++) {
            int y=x+5;
            w.put(x,y,-3,Blocks.CALCITE); w.put(x,y,-4,Blocks.TINTED_GLASS);
            w.put(x,y,-2,Blocks.CALCITE);
        }
        for(int x=2;x<=4;x++) w.put(x,9,-2,ReachBlocks.GLASS_TILE);
        w.console(0,1,4,5); w.console(0,5,0,6); w.console(0,10,0,7); w.console(2,10,1,8);
    }

    /** Insulated underground archive. Two escape ladders let a failed circuit reset at either end. */
    private static void icehouse(Writer w) {
        for(int x=-6;x<=6;x++) for(int z=-6;z<=6;z++) {
            w.put(x,0,z,Blocks.PACKED_ICE);
            for(int y=-7;y<=-1;y++) w.put(x,y,z,Math.abs(x)==6||Math.abs(z)==6?Blocks.STONE_BRICKS:Blocks.AIR);
            w.put(x,-8,z,(x+z)%5==0?Blocks.BLUE_ICE:Blocks.SPRUCE_PLANKS);
            for(int y=1;y<=3;y++) w.put(x,y,z,Blocks.AIR);
            if(z%4==0 && (z<0?x>-4:x<4) && Math.abs(x)<6)
                for(int y=-7;y<=-4;y++) w.put(x,y,z,Blocks.PACKED_ICE);
        }
        for(int x:new int[]{-5,5}) {
            for(int y=-7;y<=1;y++)
                w.state(x,y,4,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,x>0?Direction.WEST:Direction.EAST));
            w.put(x>0?6:-6,0,4,Blocks.STONE_BRICKS);
            w.put(x>0?6:-6,1,4,Blocks.STONE_BRICKS);
            w.put(x>0?6:-6,2,4,ReachBlocks.CHANNEL_LAMP);
        }
        for (int z:new int[]{-5,-2,3}) w.put(-5,-7,z,ReachBlocks.CHANNEL_LAMP);
        w.console(-2,1,4,5); w.console(4,-7,3,6); w.console(-4,-7,-2,7); w.console(4,-7,-5,8);
    }

    private final class Writer {
        final WorldGenLevel world;
        final BlockPos at;
        Writer(WorldGenLevel world,BlockPos at) { this.world=world; this.at=at; }
        void put(int x,int y,int z,Block block) { state(x,y,z,block.defaultBlockState()); }
        void state(int x,int y,int z,BlockState state) {
            world.setBlock(at.offset(x,y,z),state,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
        }
        void console(int x,int y,int z,int n) {
            put(x,y,z,ReachBlocks.CONSOLE);
            if (world.getBlockEntity(at.offset(x,y,z)) instanceof ReachConsoleEntity e) e.configure(route,n,0);
        }
    }
}
