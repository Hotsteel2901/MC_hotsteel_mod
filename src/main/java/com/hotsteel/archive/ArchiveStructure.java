package com.hotsteel.archive;

import com.hotsteel.HotSteel;
import com.hotsteel.frontier.ReachBlocks;
import com.hotsteel.frontier.ReachConsoleEntity;
import com.hotsteel.frontier.ReachRoute;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.StructurePiece;

import java.util.Optional;

/** One native, horizontally connected 47×47 complex. Its saved piece writes only the engine's current clip. */
public final class ArchiveStructure extends Structure {
    public static final ResourceKey<Structure> KEY=ResourceKey.create(Registries.STRUCTURE,HotSteel.id("fourfold_archive"));
    public static final MapCodec<ArchiveStructure> CODEC=simpleCodec(ArchiveStructure::new);
    private static final StructureType<ArchiveStructure> TYPE=Registry.register(BuiltInRegistries.STRUCTURE_TYPE,HotSteel.id("fourfold_archive"),()->CODEC);
    static final StructurePieceType PIECE=Registry.register(BuiltInRegistries.STRUCTURE_PIECE,HotSteel.id("fourfold_archive"),Hall::new);
    public static final int R=23;
    public ArchiveStructure(StructureSettings settings) { super(settings); }
    public static void init() {}

    @Override public StructureType<?> type() { return TYPE; }

    @Override protected Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
        return site(c.chunkPos(),c.chunkGenerator(),c.heightAccessor(),c.randomState())
            .map(at->new GenerationStub(at,b->b.addPiece(new Hall(at))));
    }
    private static Optional<BlockPos> site(ChunkPos c,ChunkGenerator generator,LevelHeightAccessor limit,RandomState random) {
        int x=c.getMinBlockX()+7,z=c.getMinBlockZ()+7,y=height(generator,limit,random,x,z);
        if(y<66||y>limit.getMaxBuildHeight()-32)return Optional.empty();
        for(int dx:new int[]{-20,0,20}) for(int dz:new int[]{-20,0,20}){
            int h=height(generator,limit,random,x+dx,z+dz);
            if(h<60||Math.abs(h-y)>14)return Optional.empty();
        }
        return Optional.of(new BlockPos(x,y,z));
    }
    private static int height(ChunkGenerator g,LevelHeightAccessor l,RandomState r,int x,int z) {
        return g.getFirstOccupiedHeight(x,z,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,l,r);
    }

    /** Fourfold Chart can find the archive before the player earns the lens. */
    public static void bearing(net.minecraft.server.level.ServerPlayer p) {
        var w=p.serverLevel();var player=p.blockPosition();var from=p.chunkPosition();var src=w.getChunkSource();
        var data=com.hotsteel.frontier.ReachState.progress(p);
        if(data.contains("ArchiveSite")){show(p,BlockPos.of(data.getLong("ArchiveSite")));return;}
        var placement=new net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement(17,7,
            net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType.LINEAR,67214021);
        var candidates=new java.util.ArrayList<ChunkPos>();
        for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++)
            candidates.add(placement.getPotentialStructureChunk(w.getSeed(),from.x+x*17,from.z+z*17));
        candidates.sort(java.util.Comparator.comparingDouble(c->c.getWorldPosition().distSqr(player.atY(0))));
        var structure=w.registryAccess().registryOrThrow(Registries.STRUCTURE).get(KEY);
        for(var c:candidates){
            var loaded=src.getChunkNow(c.x,c.z);
            if(loaded!=null&&structure!=null){
                var start=loaded.getStartForStructure(structure);
                if(start==null||!start.isValid()) continue;
            }
            var a=site(c,src.getGenerator(),w,src.randomState());
            if(a.isPresent()&&w.getWorldBorder().isWithinBounds(a.get())){show(p,a.get());return;}
        }
        p.displayClientMessage(com.hotsteel.finale.LastBell.text("archive_no_bearing"),true);
    }
    private static void show(net.minecraft.server.level.ServerPlayer p,BlockPos a){
        int x=a.getX()-p.getBlockX(),z=a.getZ()-p.getBlockZ();
        int oct=Math.floorMod((int)Math.round(Math.atan2(x,-z)/(Math.PI/4)),8),d=(int)(Math.hypot(x,z)/16);
        var text=d<=2?com.hotsteel.finale.LastBell.text("archive_near"):
            com.hotsteel.finale.LastBell.text("archive_bearing",net.minecraft.network.chat.Component.translatable("kiln.hotsteel.bearing"+oct),Math.max(1,(d+2)/5*5));
        p.displayClientMessage(text,true);
    }

    public static boolean reservesChunk(WorldGenRegion world,int cx,int cz) {
        var structure=world.registryAccess().registryOrThrow(Registries.STRUCTURE).get(KEY);
        var chunk=world.getChunk(cx,cz,ChunkStatus.STRUCTURE_REFERENCES,false);
        return structure!=null && chunk!=null && !chunk.getReferencesForStructure(structure).isEmpty();
    }

    public record Station(int node, ReachRoute route, int x,int y,int z) {}
    public static Station[] stations() {
        return new Station[] {
            new Station(9,ReachRoute.HEART,0,1,18),
            new Station(9,ReachRoute.HEART,0,1,-18),
            new Station(10,ReachRoute.REED,-19,1,-12),new Station(11,ReachRoute.REED,-11,1,-19),
            new Station(12,ReachRoute.GLASS,11,1,-19),new Station(13,ReachRoute.GLASS,17,8,-14),
            new Station(14,ReachRoute.FROST,-10,1,14),new Station(15,ReachRoute.FROST,-17,-4,18),
            new Station(16,ReachRoute.IRON,11,1,12),new Station(17,ReachRoute.IRON,19,3,17),
            new Station(18,ReachRoute.HEART,0,1,0),
            new Station(19,ReachRoute.HEART,4,1,0)
        };
    }

    static final class Hall extends StructurePiece {
        private final BlockPos at;
        Hall(BlockPos at) {
            super(PIECE,0,new BoundingBox(at.getX()-R,at.getY()-9,at.getZ()-R,at.getX()+R,at.getY()+17,at.getZ()+R));
            this.at=at;
        }
        Hall(StructurePieceSerializationContext c,CompoundTag t) {
            super(PIECE,t);
            at=BlockPos.of(t.getLong("Anchor"));
        }
        @Override protected void addAdditionalSaveData(StructurePieceSerializationContext c,CompoundTag t) { t.putLong("Anchor",at.asLong()); }

        @Override public void postProcess(WorldGenLevel world,StructureManager manager,ChunkGenerator generator,
            RandomSource rng,BoundingBox clip,ChunkPos chunk,BlockPos pivot) {
            if (!(world instanceof WorldGenRegion)) return; // no player-area /place rewriting.
            var p=new Writer(world,clip,at);
            for(int x=Math.max(-R,clip.minX()-at.getX());x<=Math.min(R,clip.maxX()-at.getX());x++) {
                for(int z=Math.max(-R,clip.minZ()-at.getZ());z<=Math.min(R,clip.maxZ()-at.getZ());z++) {
                    int ax=Math.abs(x),az=Math.abs(z);
                    boolean hall=ax<=5||az<=5||ax>=20||az>=20||ax>=8&&az>=8;
                    if (!hall) continue; // cross-shaped gardens, open between quadrants and the crossing.
                    Block tile=ax<=6&&az<=6 ? ReachBlocks.HEART_TILE :
                        ax>=8&&az>=8 ? ReachBlocks.surface(route(x,z)) : Blocks.POLISHED_DEEPSLATE;
                    p.put(x,-2,z,Blocks.DEEPSLATE_BRICKS);p.put(x,-1,z,Blocks.DEEPSLATE_BRICKS);p.put(x,0,z,tile);
                    for(int y=1;y<=5;y++) p.put(x,y,z,Blocks.AIR);
                    if (ax==R||az==R) {
                        boolean gateway=ax<=2||az<=2;
                        if (!gateway) {
                            p.put(x,1,z,Blocks.POLISHED_BLACKSTONE_BRICK_WALL);
                            if ((x+z)%5==0) p.put(x,2,z,ReachBlocks.CHANNEL_LAMP);
                        }
                    }
                    if (ax<=2&&az>=20||az<=2&&ax>=20) {
                        for (int y=6;y<=8;y++) p.put(x,y,z,Blocks.AIR);
                    }
                    // Foundation buttresses; clipped to at most seven blocks below the slab.
                    if (ax%11==0 && az%11==0) for(int y=-8;y<=-3;y++) p.put(x,y,z,Blocks.DEEPSLATE_BRICKS);
                }
            }
            reed(p); glass(p); frost(p); iron(p); rotunda(p);
            for (var s:stations()) p.console(s);
        }
        private static ReachRoute route(int x,int z) {
            return z<0?(x<0?ReachRoute.REED:ReachRoute.GLASS):(x<0?ReachRoute.FROST:ReachRoute.IRON);
        }
        private static void reed(Writer p) {
            for (int x=-18;x<=-12;x++) for(int z=-18;z<=-9;z++) {
                p.put(x,-1,z,Blocks.MUD_BRICKS);
                p.put(x,0,z,(z==-12||x==-15)?Blocks.MANGROVE_PLANKS:Blocks.WATER);
                if(z%3==0 && x%3==0) p.put(x,0,z,ReachBlocks.REED_TILE);
            }
            for (int z=-20;z<=-8;z+=4) {
                p.put(-20,1,z,Blocks.MANGROVE_LOG);p.put(-20,2,z,ReachBlocks.CHANNEL_LAMP);
            }
            for (int x=-19;x<=-10;x++) if(x!=-15) p.put(x,2,-17,Blocks.MANGROVE_FENCE);
        }
        private static void glass(Writer p) {
            for (int x=12;x<=20;x++) for(int z=-18;z<=-10;z++) {
                for(int y=6;y<=11;y++) p.put(x,y,z,Blocks.AIR);
                if(x==12&&z==-17) continue;
                p.put(x,7,z,ReachBlocks.GLASS_TILE);
                if (x==20||z==-10||z==-18) p.put(x,8,z,Blocks.AMETHYST_BLOCK);
            }
            for (int y=1;y<=9;y++) {
                p.put(11,y,-17,Blocks.CALCITE);
                p.state(12,y,-17,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.EAST));
                p.put(20,y,-18,Blocks.CALCITE);
            }
            for (int n=0;n<=7;n++) for(int z=-16;z<=-15;z++) {
                p.put(10+n,n,z,Blocks.CALCITE);
                // The top flight enters the roof below its open center.
                if(n<7) p.put(10+n,n+1,z,Blocks.AIR);
            }
            for(int x=12;x<=20;x+=4) {
                p.put(x,9,-18,ReachBlocks.CHANNEL_LAMP);p.put(x,9,-10,ReachBlocks.CHANNEL_LAMP);
            }
        }
        private static void frost(Writer p) {
            for (int x=-20;x<=-8;x++) for(int z=9;z<=21;z++) {
                boolean side=x==-20||x==-8||z==9||z==21;
                for(int y=-4;y<=-1;y++) p.put(x,y,z,side?Blocks.STONE_BRICKS:Blocks.AIR);
                p.put(x,-5,z,(x-z)%4==0?Blocks.PACKED_ICE:Blocks.SPRUCE_PLANKS);
                p.put(x,0,z,Blocks.PACKED_ICE);
                if (z==15 && x>=-18&&x<=-11 && x!=-14)
                    for(int y=-4;y<=-2;y++) p.put(x,y,z,Blocks.BLUE_ICE);
            }
            for (int z:new int[]{11,19}) for(int y=-4;y<=1;y++) {
                p.put(-20,y,z,Blocks.STONE_BRICKS);
                p.state(-19,y,z,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.EAST));
            }
            for(int z:new int[]{11,15,19}) p.put(-9,-3,z,ReachBlocks.CHANNEL_LAMP);
        }
        private static void iron(Writer p) {
            for(int x=12;x<=20;x++) for(int z=15;z<=19;z++) {
                p.put(x,2,z,ReachBlocks.IRON_TILE);
                if(z==19) p.put(x,3,z,Blocks.IRON_BARS);
            }
            for(int z:new int[]{15,18}) {
                p.put(10,0,z,Blocks.TUFF);
                p.put(11,1,z,Blocks.TUFF);
                p.put(12,2,z,Blocks.TUFF);
            }
            for (int x=10;x<=20;x+=5) {
                for (int y=1;y<=4;y++) p.put(x,y,20,Blocks.POLISHED_BASALT);
                p.put(x,5,20,ReachBlocks.CHANNEL_LAMP);
            }
        }
        private static void rotunda(Writer p) {
            for (int x:new int[]{-5,5}) for(int z:new int[]{-5,5}) {
                for (int y=1;y<=8;y++) p.put(x,y,z,(y%4==0)?ReachBlocks.CHANNEL_LAMP:Blocks.CHISELED_COPPER);
            }
            for(int x=-5;x<=5;x++) for(int z=-5;z<=5;z++) if(Math.max(Math.abs(x),Math.abs(z))==5)
                p.put(x,8,z,Blocks.CUT_COPPER);
            for(int d=-17;d<=17;d+=5) {
                p.put(3,1,d,ReachBlocks.CHANNEL_LAMP);p.put(d,1,3,ReachBlocks.CHANNEL_LAMP);
            }
        }
    }

    private record Writer(WorldGenLevel world,BoundingBox clip,BlockPos at) {
        void put(int x,int y,int z,Block type) { state(x,y,z,type.defaultBlockState()); }
        void state(int x,int y,int z,BlockState s) {
            var to=at.offset(x,y,z);
            if (clip.isInside(to)) world.setBlock(to,s,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
        }
        void console(Station station) {
            var pos=at.offset(station.x,station.y,station.z);
            if (!clip.isInside(pos)) return;
            world.setBlock(pos,ReachBlocks.CONSOLE.defaultBlockState(),Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
            if (world.getBlockEntity(pos) instanceof ReachConsoleEntity console) console.configureArchive(station.route,station.node,at);
        }
    }
}
