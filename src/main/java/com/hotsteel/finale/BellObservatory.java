package com.hotsteel.finale;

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
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.*;
import net.minecraft.world.level.levelgen.structure.placement.*;
import java.util.*;

/** A roofless pressure court, drowned western pump and raised eastern heliograph. */
public final class BellObservatory extends Structure {
    public static final ResourceKey<Structure> KEY=ResourceKey.create(Registries.STRUCTURE,HotSteel.id("last_bell"));
    private static final MapCodec<BellObservatory> CODEC=simpleCodec(BellObservatory::new);
    private static final StructureType<BellObservatory> TYPE=Registry.register(BuiltInRegistries.STRUCTURE_TYPE,HotSteel.id("last_bell"),()->CODEC);
    private static final StructurePieceType PIECE=Registry.register(BuiltInRegistries.STRUCTURE_PIECE,HotSteel.id("last_bell"),Bowl::new);
    public static final int R=24, SPACING=27, GAP=10, SALT=41933117;
    private static final RandomSpreadStructurePlacement PLACEMENT=placement(SPACING,GAP,SALT);
    private static final List<RandomSpreadStructurePlacement> EXISTING=List.of(placement(17,7,67214021),
        placement(23,10,9534041),placement(21,8,372029810));
    private static RandomSpreadStructurePlacement placement(int s,int gap,int salt){return new RandomSpreadStructurePlacement(s,gap,RandomSpreadType.LINEAR,salt);}
    public record Station(int node,int x,int y,int z) {
        public BlockPos at(BlockPos a){return a.offset(x,y,z);}
    }
    public static final List<Station> STATIONS=List.of(new Station(37,0,1,20),new Station(38,-18,-3,5),
        new Station(39,18,6,0),new Station(40,0,1,1),new Station(41,-11,1,-3),
        new Station(42,11,1,-3),new Station(43,0,1,-11),new Station(44,-3,1,-19),
        new Station(45,3,1,-19),new Station(46,4,1,20));
    public static int shelterX(int node){return node==LastBell.WEST?-11:node==LastBell.EAST?11:0;}
    public static int shelterZ(int node){return node==LastBell.NORTH?-11:-3;}
    public BellObservatory(StructureSettings settings){super(settings);}
    public static void init(){}
    @Override public StructureType<?> type(){return TYPE;}
    @Override protected Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
        return at(c.chunkPos(),c.seed(),c.chunkGenerator(),c.heightAccessor(),c.randomState())
            .map(a->new GenerationStub(a,p->p.addPiece(new Bowl(a))));
    }
    public static boolean reservesChunk(WorldGenRegion w,int x,int z){
        var structure=w.registryAccess().registryOrThrow(Registries.STRUCTURE).get(KEY);
        var c=w.getChunk(x,z,ChunkStatus.STRUCTURE_REFERENCES,false);
        return structure!=null&&c!=null&&!c.getReferencesForStructure(structure).isEmpty();
    }
    private static Optional<BlockPos> at(ChunkPos c,long seed,ChunkGenerator g,LevelHeightAccessor limit,RandomState rng){
        for(var other:EXISTING) for(int i:new int[]{-4,4}) for(int j:new int[]{-4,4}){
            var candidate=other.getPotentialStructureChunk(seed,c.x+i,c.z+j);
            if(Math.max(Math.abs(candidate.x-c.x),Math.abs(candidate.z-c.z))<=4) return Optional.empty();
        }
        int x=c.getMinBlockX()+7,z=c.getMinBlockZ()+7,y=height(g,limit,rng,x,z);
        if(y<66||y+28>=limit.getMaxBuildHeight())return Optional.empty();
        for(int dx:new int[]{-20,0,20}) for(int dz:new int[]{-20,0,20})
            if(Math.abs(y-height(g,limit,rng,x+dx,z+dz))>16)return Optional.empty();
        return Optional.of(new BlockPos(x,y,z));
    }
    private static int height(ChunkGenerator g,LevelHeightAccessor l,RandomState r,int x,int z){
        return g.getFirstOccupiedHeight(x,z,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,l,r);
    }
    public static void bearing(ServerPlayer p){
        var w=p.serverLevel();var from=p.chunkPosition();var pos=p.blockPosition();
        var state=ReachState.progress(p);
        if(state.contains("BellSite")){
            showDirection(p,BlockPos.of(state.getLong("BellSite")));return;
        }
        var candidates=new ArrayList<ChunkPos>();
        for(int x=-4;x<=4;x++) for(int z=-4;z<=4;z++)
            candidates.add(PLACEMENT.getPotentialStructureChunk(w.getSeed(),from.x+x*SPACING,from.z+z*SPACING));
        candidates.sort(Comparator.comparingDouble(c->c.getWorldPosition().distSqr(pos.atY(0))));
        var source=w.getChunkSource();
        var structure=w.registryAccess().registryOrThrow(Registries.STRUCTURE).get(KEY);
        for(var c:candidates){
            var chunk=source.getChunkNow(c.x,c.z);
            if(chunk!=null&&structure!=null) {
                var start=chunk.getStartForStructure(structure);
                if(start==null||!start.isValid())continue;
            }
            var opt=at(c,w.getSeed(),source.getGenerator(),w,source.randomState());
            if(opt.isPresent()&&w.getWorldBorder().isWithinBounds(opt.get())){showDirection(p,opt.get());return;}
        }
        p.displayClientMessage(LastBell.text("no_signal"),true);
    }
    private static void showDirection(ServerPlayer p,BlockPos a){
        int x=a.getX()-p.getBlockX(),z=a.getZ()-p.getBlockZ(),d=(int)(Math.hypot(x,z)/16);
        int i=Math.floorMod((int)Math.round(Math.atan2(x,-z)/(Math.PI/4)),8);
        p.displayClientMessage(d<=2?LastBell.text("near"):
            LastBell.text("bearing",net.minecraft.network.chat.Component.translatable("kiln.hotsteel.bearing"+i),Math.max(1,(d+2)/5*5)),true);
    }

    private static final class Bowl extends StructurePiece {
        private final BlockPos a;
        Bowl(BlockPos a){super(PIECE,0,new BoundingBox(a.getX()-R,a.getY()-9,a.getZ()-R,a.getX()+R,a.getY()+23,a.getZ()+R));this.a=a;}
        Bowl(StructurePieceSerializationContext c,CompoundTag n){super(PIECE,n);a=BlockPos.of(n.getLong("Anchor"));}
        @Override protected void addAdditionalSaveData(StructurePieceSerializationContext c,CompoundTag t){t.putLong("Anchor",a.asLong());}
        @Override public void postProcess(WorldGenLevel w,StructureManager m,ChunkGenerator gen,RandomSource rng,BoundingBox clip,ChunkPos chunk,BlockPos pivot){
            if(!(w instanceof WorldGenRegion))return;
            var s=new Writer(w,clip,a);
            for(int x=Math.max(-R,clip.minX()-a.getX());x<=Math.min(R,clip.maxX()-a.getX());x++){
                for(int z=Math.max(-R,clip.minZ()-a.getZ());z<=Math.min(R,clip.maxZ()-a.getZ());z++){
                    int ax=Math.abs(x),az=Math.abs(z), r=x*x+z*z;
                    boolean path=z>=16&&ax<=5||z<=-15&&ax<=7;
                    if(r>24*24&&!path)continue;
                    boolean pump=x>=-21&&x<=-15&&z>=-1&&z<=10;
                    boolean stair=x>=-19&&x<=-17&&z>=11&&z<=15;
                    int y=pump?-5:stair?z-15:0;
                    for(int clear=y+1;clear<=19;clear++)s.put(x,clear,z,Blocks.AIR);
                    for(int under=Math.max(-9,y-3);under<y;under++)s.put(x,under,z,Blocks.DEEPSLATE_BRICKS);
                    var floor=path?Blocks.POLISHED_TUFF:r<12*12?Blocks.POLISHED_DEEPSLATE:Blocks.TUFF_BRICKS;
                    s.put(x,y,z,pump?Blocks.DARK_PRISMARINE:floor);
                    if(pump&&(z>=1&&z<=8))s.put(x,-4,z,Blocks.WATER);
                    if(pump&&x==-20&&(z==0||z==4||z==8))s.put(x,-5,z,Blocks.SEA_LANTERN);
                    if(path&&ax==4&&z%4==0)s.put(x,0,z,Blocks.OCHRE_FROGLIGHT);
                    // Leave an open doorway where the heliograph's lower slope meets the court.
                    boolean eastGate=x>=15&&x<=21&&z>=10&&z<=15;
                    if(r>=22*22&&!path&&!(pump||stair||eastGate)){
                        s.put(x,1,z,Blocks.DEEPSLATE_BRICK_WALL);
                        if((ax+az)%5==0)s.put(x,2,z,Blocks.WAXED_OXIDIZED_COPPER);
                    }
                    if(r>=14*14&&r<=16*16&&!(pump||stair))s.put(x,0,z,Blocks.WAXED_EXPOSED_COPPER);
                }
            }
            // Ramp to the roofless heliograph. Both ends remain traversable after the reading.
            for(int z=0;z<=12;z++)for(int x=16;x<=20;x++){
                int y=Math.min(5,12-z);
                s.put(x,y,z,x==16||x==20?Blocks.WAXED_EXPOSED_CUT_COPPER:Blocks.CALCITE);
                if(x==16||x==20)s.put(x,y+1,z,Blocks.WAXED_CUT_COPPER);
                if(z<=4&&z%2==0)s.put(x,y-1,z,Blocks.POLISHED_BASALT);
            }
            // Central bell hangs above a wide circulation route; head-height space is open.
            for(int x:new int[]{-5,5}) for(int y=1;y<=15;y++)
                s.put(x,y,1,y%4==0?Blocks.OCHRE_FROGLIGHT:Blocks.WAXED_CHISELED_COPPER);
            for(int x=-5;x<=5;x++)s.put(x,15,1,Blocks.POLISHED_BASALT);
            for(int y=11;y<=14;y++)s.put(0,y,1,Blocks.CHAIN);
            for(int y=6;y<=10;y++)for(int x=-3;x<=3;x++)for(int z=-2;z<=4;z++){
                int lim=y<=7?3:y<=9?2:1, dx=Math.abs(x), dz=Math.abs(z-1);
                if(dx<=lim&&dz<=lim&&(dx==lim||dz==lim||y==10))
                    s.put(x,y,z,y==6?Blocks.WAXED_CUT_COPPER:Blocks.WAXED_EXPOSED_COPPER);
            }
            s.put(0,6,1,Blocks.OCHRE_FROGLIGHT);
            for(int node:new int[]{41,42,43}){
                int x=shelterX(node),z=shelterZ(node);
                Block glass=node==41?Blocks.CYAN_STAINED_GLASS:node==42?Blocks.ORANGE_STAINED_GLASS:Blocks.PURPLE_STAINED_GLASS;
                Block floor=node==41?Blocks.CYAN_TERRACOTTA:node==42?Blocks.ORANGE_TERRACOTTA:Blocks.PURPLE_TERRACOTTA;
                for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++){
                    s.put(x+dx,0,z+dz,floor);
                    if(Math.abs(dx)==2||Math.abs(dz)==2)s.put(x+dx,5,z+dz,glass);
                }
                for(int dx:new int[]{-2,2})for(int dz:new int[]{-2,2})for(int y=1;y<=5;y++)
                    s.put(x+dx,y,z+dz,y==4?Blocks.PEARLESCENT_FROGLIGHT:glass);
            }
            for(int x:new int[]{-7,7})for(int y=0;y<=11;y++){
                s.put(x,y,-19,y%3==0?Blocks.PEARLESCENT_FROGLIGHT:Blocks.CHISELED_DEEPSLATE);
                if(y>=8)s.put(x+(x<0?1:-1),y,-19,Blocks.WAXED_CUT_COPPER);
            }
            for(int z=1;z<=9;z+=4){
                s.put(-21,0,z,Blocks.WAXED_OXIDIZED_COPPER);s.put(-21,1,z,Blocks.SEA_LANTERN);
                s.put(-15,0,z,Blocks.WAXED_OXIDIZED_COPPER);s.put(-15,1,z,Blocks.SEA_LANTERN);
            }
            // An abandoned bench and supply barrel in the south court. Nothing required for the trial is random loot.
            for(int x=-5;x<=-2;x++)s.put(x,1,18,Blocks.POLISHED_TUFF_STAIRS);
            s.put(-4,1,21,Blocks.BARREL);
            var barrel=a.offset(-4,1,21);
            if(clip.isInside(barrel)&&w.getBlockEntity(barrel) instanceof net.minecraft.world.level.block.entity.BarrelBlockEntity be)
                be.setLootTable(ResourceKey.create(Registries.LOOT_TABLE,HotSteel.id("chests/last_bell_supplies")),rng.nextLong());
            for(var n:STATIONS){
                var at=n.at(a);s.put(n.x,n.y,n.z,ReachBlocks.CONSOLE);
                if(clip.isInside(at)&&w.getBlockEntity(at) instanceof ReachConsoleEntity e)e.configureArchive(ReachRoute.HEART,n.node,a);
            }
        }
    }
    private record Writer(WorldGenLevel world,BoundingBox clip,BlockPos anchor){
        void put(int x,int y,int z,Block b){var p=anchor.offset(x,y,z);
            if(clip.isInside(p))world.setBlock(p,b.defaultBlockState(),Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
        }
    }
}
