package com.hotsteel.wayline;

import com.hotsteel.HotSteel;
import com.hotsteel.frontier.*;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.*;
import net.minecraft.world.level.levelgen.structure.placement.*;
import java.util.*;

public final class WaylineStructure extends Structure {
    public static final ResourceKey<Structure> KEY=ResourceKey.create(Registries.STRUCTURE,HotSteel.id("wayline_relay"));
    private static final MapCodec<WaylineStructure> CODEC=simpleCodec(WaylineStructure::new);
    private static final StructureType<WaylineStructure> TYPE=Registry.register(BuiltInRegistries.STRUCTURE_TYPE,HotSteel.id("wayline_relay"),()->CODEC);
    private static final StructurePieceType PIECE=Registry.register(BuiltInRegistries.STRUCTURE_PIECE,HotSteel.id("wayline_relay"),Deck::new);
    private static final RandomSpreadStructurePlacement ARCHIVE=placement(17,7,67214021),KILN=placement(23,10,9534041);
    private static final int SPACING=21;
    private static final RandomSpreadStructurePlacement OWN=placement(SPACING,8,372029810);
    private static final int R=22;
    private static RandomSpreadStructurePlacement placement(int s,int gap,int salt){return new RandomSpreadStructurePlacement(s,gap,RandomSpreadType.LINEAR,salt);}
    public record Station(int node,int x,int y,int z){}
    public static final List<Station> STATIONS=List.of(
        new Station(30,0,1,16),new Station(31,-15,0,10),new Station(32,-15,1,-9),
        new Station(33,11,1,9),new Station(34,17,8,-12),new Station(35,0,1,-14),new Station(36,4,1,16));
    public WaylineStructure(StructureSettings settings){super(settings);}
    public static void init(){}
    @Override public StructureType<?> type(){return TYPE;}

    public static boolean reservesChunk(WorldGenRegion w,int x,int z){
        var s=w.registryAccess().registryOrThrow(Registries.STRUCTURE).get(KEY);
        var c=w.getChunk(x,z,ChunkStatus.STRUCTURE_REFERENCES,false);
        return s!=null&&c!=null&&!c.getReferencesForStructure(s).isEmpty();
    }
    @Override protected Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
        return at(c.chunkPos(),c.seed(),c.chunkGenerator(),c.heightAccessor(),c.randomState())
            .map(a->new GenerationStub(a,p->p.addPiece(new Deck(a))));
    }
    private static Optional<BlockPos> at(ChunkPos c,long seed,ChunkGenerator g,LevelHeightAccessor limit,RandomState rng){
        for(var other:List.of(ARCHIVE,KILN))for(int dx:new int[]{-4,4}) for(int dz:new int[]{-4,4}) {
            var p=other.getPotentialStructureChunk(seed,c.x+dx,c.z+dz);
            if(Math.max(Math.abs(p.x-c.x),Math.abs(p.z-c.z))<=4)return Optional.empty();
        }
        int x=c.getMinBlockX()+7,z=c.getMinBlockZ()+7,y=h(g,limit,rng,x,z);
        if(y<66||y+25>=limit.getMaxBuildHeight())return Optional.empty();
        for(int dx:new int[]{-18,18})for(int dz:new int[]{-18,18})
            if(Math.abs(y-h(g,limit,rng,x+dx,z+dz))>14)return Optional.empty();
        return Optional.of(new BlockPos(x,y,z));
    }
    private static int h(ChunkGenerator g,LevelHeightAccessor l,RandomState r,int x,int z){
        return g.getFirstOccupiedHeight(x,z,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,l,r);
    }
    /** Sparse climate samples at the player's level: a hint, not a locate call, chunk load or private map pin. */
    static void reedBearing(ServerPlayer p){
        var source=p.serverLevel().getChunkSource();
        var biomes=source.getGenerator().getBiomeSource();
        var sampler=source.randomState().sampler();
        var here=p.blockPosition();
        for(int radius:new int[]{64,128,256,512,1024}) {
            for(int[] v:OCTANTS){
                int x=here.getX()+radius*v[0],z=here.getZ()+radius*v[1];
                if(!p.serverLevel().getWorldBorder().isWithinBounds(new BlockPos(x,here.getY(),z)))continue;
                var b=biomes.getNoiseBiome(QuartPos.fromBlock(x),QuartPos.fromBlock(here.getY()),QuartPos.fromBlock(z),sampler);
                if(b.unwrapKey().map(k->k.location().equals(ReachRoute.REED.biome)).orElse(false)){
                    Wayline.say(p,"reed_area",direction(v[0],v[1]));return;
                }
            }
        }
        Wayline.say(p,"choose_route");
    }
    private static final int[][] OCTANTS={{0,-1},{1,-1},{1,0},{1,1},{0,1},{-1,1},{-1,0},{-1,-1}};
    private static net.minecraft.network.chat.Component direction(int x,int z){
        return net.minecraft.network.chat.Component.translatable("kiln.hotsteel.bearing"+Math.floorMod((int)Math.round(Math.atan2(x,-z)/(Math.PI/4)),8));
    }
    static void bearing(ServerPlayer p){
        var l=p.serverLevel();var from=p.chunkPosition();var candidates=new ArrayList<ChunkPos>(49);
        for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++)candidates.add(OWN.getPotentialStructureChunk(l.getSeed(),from.x+x*SPACING,from.z+z*SPACING));
        candidates.sort(Comparator.comparingDouble(c->c.getWorldPosition().distSqr(p.blockPosition().atY(0))));
        var structure=l.registryAccess().registryOrThrow(Registries.STRUCTURE).get(KEY);
        for(var candidate:candidates){
            var loaded=l.getChunkSource().getChunkNow(candidate.x,candidate.z);
            if(loaded!=null && structure!=null) {
                var start=loaded.getStartForStructure(structure);
                if(start==null||!start.isValid())continue; // An already explored 5.3 chunk may never have had a relay.
            }
            var a=at(candidate,l.getSeed(),l.getChunkSource().getGenerator(),l,l.getChunkSource().randomState());
            if(a.isEmpty())continue;
            int x=a.get().getX()-p.getBlockX(),z=a.get().getZ()-p.getBlockZ();
            int d=(int)(Math.hypot(x,z)/16);
            if(d<2)Wayline.say(p,"nearby");
            else Wayline.say(p,"bearing",direction(x,z),Math.max(1,(d+2)/5*5));
            return;
        }
        Wayline.say(p,"no_bearing");
    }
    private static final class Deck extends StructurePiece{
        private final BlockPos a;
        Deck(BlockPos a){super(PIECE,0,new BoundingBox(a.getX()-R,a.getY()-9,a.getZ()-R,a.getX()+R,a.getY()+20,a.getZ()+R));this.a=a;}
        Deck(StructurePieceSerializationContext c,CompoundTag n){super(PIECE,n);a=BlockPos.of(n.getLong("Anchor"));}
        @Override protected void addAdditionalSaveData(StructurePieceSerializationContext c,CompoundTag n){n.putLong("Anchor",a.asLong());}
        @Override public void postProcess(WorldGenLevel w,StructureManager m,ChunkGenerator gen,RandomSource rand,BoundingBox clip,ChunkPos chunk,BlockPos pivot){
            if(!(w instanceof WorldGenRegion))return;
            var s=new Writer(w,clip,a);
            for(int x=Math.max(-R,clip.minX()-a.getX());x<=Math.min(R,clip.maxX()-a.getX());x++)
            for(int z=Math.max(-R,clip.minZ()-a.getZ());z<=Math.min(R,clip.maxZ()-a.getZ());z++){
                int ax=Math.abs(x),az=Math.abs(z);
                if(ax>19&&az>15)continue;
                boolean rim=ax==R||az==R, canal=x>=-19&&x<=-12&&z>=-12&&z<=13;
                for(int y=1;y<=13;y++){
                    if((ax<=7||az>=14||x<0&&ax<=19||x>=10&&ax<=20)&&!rim)s.put(x,y,z,Blocks.AIR);
                }
                s.put(x,-2,z,Blocks.TUFF_BRICKS);s.put(x,-1,z,canal?Blocks.PRISMARINE_BRICKS:Blocks.TUFF);
                s.put(x,0,z,canal?Blocks.WATER:ax<=6?Blocks.POLISHED_TUFF:x<0?ReachBlocks.REED_TILE:Blocks.WAXED_WEATHERED_COPPER);
                if(canal&&(z==-2||z==6)&&x==-19)s.put(x,0,z,Blocks.MANGROVE_PLANKS);
                if(rim&&(ax>=3||az==0))s.put(x,1,z,Blocks.COBBLED_DEEPSLATE_WALL);
                if(ax%7==0&&az%6==0){
                    for(int y=-8;y<-2;y++)s.put(x,y,z,Blocks.TUFF_BRICKS);
                    if(!canal&&!rim&&ax>=7)s.put(x,1,z,ReachBlocks.CHANNEL_LAMP);
                }
            }
            // East branch rises to an open telescope; the ramp and two ladders provide independent returns.
            for(int x=13;x<=20;x++)for(int z=-17;z<=-9;z++) {
                s.put(x,7,z,ReachBlocks.GLASS_TILE);
                if(x==20||z==-17)s.put(x,8,z,Blocks.WAXED_CUT_COPPER);
            }
            for(int y=0;y<=7;y++)for(int x=16;x<=18;x++)s.put(x,y, -2-y,Blocks.CALCITE);
            for(int x:new int[]{13,20})for(int y=1;y<=8;y++){
                s.put(x,y,-11,Blocks.POLISHED_BASALT);
                int d=x==13?-1:1;
                s.state(x+d,y,-11,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,d<0?Direction.WEST:Direction.EAST));
            }
            // West: a submerged receiver and a dry crossing, then a sheltered listening booth.
            // One brass band upstream, two downstream. Original 5.4 planks remain the interaction landmarks.
            for(int z:new int[]{6,-2}) {
                for(int y=2;y<=5;y++)s.put(-20,y,z,Blocks.AIR);
                s.put(-20,1,z,Blocks.WAXED_CUT_COPPER);
                if(z<0)s.put(-20,2,z,Blocks.WAXED_CUT_COPPER);
                s.put(-20,z<0?3:2,z,Blocks.SEA_LANTERN);
                s.put(-18,-1,z,Blocks.SEA_LANTERN);
            }
            s.put(-15,-1,10,Blocks.PRISMARINE);
            s.put(-15,-1,-9,Blocks.PRISMARINE);
            s.put(-15,0,-9,Blocks.MANGROVE_PLANKS);
            for(int z=-12;z<=-6;z++)for(int x=-18;x<=-12;x++) {
                s.put(x,4,z,Blocks.WAXED_EXPOSED_CUT_COPPER);
                if(x==-18||x==-12)s.put(x,2,z,Blocks.MANGROVE_FENCE);
            }
            // Central two obelisks frame the reward console; leave an open line to the entry.
            for(int x:new int[]{-5,5})for(int y=1;y<=14;y++)
                s.put(x,y,-14,y%4==0?ReachBlocks.CHANNEL_LAMP:Blocks.CHISELED_COPPER);
            for(var n:STATIONS){
                var p=a.offset(n.x,n.y,n.z);s.put(n.x,n.y,n.z,ReachBlocks.CONSOLE);
                if(clip.isInside(p)&&w.getBlockEntity(p) instanceof ReachConsoleEntity e)e.configureArchive(ReachRoute.HEART,n.node,a);
            }
        }
    }
    private record Writer(WorldGenLevel w,BoundingBox limit,BlockPos a){
        void put(int x,int y,int z,Block b){state(x,y,z,b.defaultBlockState());}
        void state(int x,int y,int z,BlockState b) {
            var p=a.offset(x,y,z);
            if(limit.isInside(p))w.setBlock(p,b,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
        }
    }
}
