package com.hotsteel.kiln;

import com.hotsteel.HotSteel;
import com.hotsteel.frontier.*;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.*;
import net.minecraft.world.level.levelgen.structure.placement.*;
import java.util.Optional;

/** Three pressure rings at different elevations, tied to a round bottom arena by a 2-way shaft. */
public final class KilnStructure extends Structure {
    public static final ResourceKey<Structure> KEY=ResourceKey.create(Registries.STRUCTURE,HotSteel.id("undertow_kiln"));
    public static final MapCodec<KilnStructure> CODEC=simpleCodec(KilnStructure::new);
    private static final StructureType<KilnStructure> TYPE=Registry.register(BuiltInRegistries.STRUCTURE_TYPE,HotSteel.id("undertow_kiln"),()->CODEC);
    private static final StructurePieceType PIECE=Registry.register(BuiltInRegistries.STRUCTURE_PIECE,HotSteel.id("undertow_kiln"),Piece::new);
    // Same constants as Fourfold's vanilla structure-set; exclusion is purely seed-based.
    private static final RandomSpreadStructurePlacement ARCHIVE=new RandomSpreadStructurePlacement(17,7,RandomSpreadType.LINEAR,67214021);
    private static final int SPACING=23;
    private static final RandomSpreadStructurePlacement KILN=new RandomSpreadStructurePlacement(SPACING,10,RandomSpreadType.LINEAR,9534041);
    public static final int R=29;
    public record Station(int node,int x,int y,int z) {}
    public static final Station[] STATIONS={
        new Station(20,0,33,5), new Station(21,12,25,0), new Station(22,0,18,-19),
        new Station(23,-24,11,0), new Station(24,0,1,14), new Station(25,0,1,-14),
        new Station(26,-12,1,0), new Station(27,12,1,0), new Station(28,0,33,-5)
    };
    public KilnStructure(StructureSettings settings) { super(settings); }
    public static void init() {}
    @Override public StructureType<?> type() { return TYPE; }

    @Override protected Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
        return site(c.chunkPos(),c.seed(),c.chunkGenerator(),c.heightAccessor(),c.randomState())
            .map(at->new GenerationStub(at,b->b.addPiece(new Piece(at))));
    }

    /** No chunk reads or tickets. The spread cells are intentionally capped (49 nominal candidates). */
    public static void listen(net.minecraft.server.level.ServerPlayer player) {
        var level=player.serverLevel();
        if(!ReachTravel.inReach(level)||!ReachState.progress(player).getBoolean("ArchiveAwarded")) {
            Kiln.say(player,"listen_locked");return;
        }
        if(player.getCooldowns().isOnCooldown(com.hotsteel.archive.ArchiveItems.CHART)) return;
        player.getCooldowns().addCooldown(com.hotsteel.archive.ArchiveItems.CHART,100);
        var source=player.chunkPosition(); var generator=level.getChunkSource().getGenerator(); var random=level.getChunkSource().randomState();
        long seed=level.getSeed();
        var queue=new java.util.ArrayList<ChunkPos>();
        for(int dx=-3;dx<=3;dx++) for(int dz=-3;dz<=3;dz++)
            queue.add(KILN.getPotentialStructureChunk(seed,source.x+dx*SPACING,source.z+dz*SPACING));
        queue.sort(java.util.Comparator.comparingDouble(c->c.getWorldPosition().distSqr(player.blockPosition().atY(0))));
        for(var cp:queue) {
            var guess=site(cp,seed,generator,level,random);
            if(guess.isEmpty())continue;
            var at=guess.get();
            int x=at.getX()-player.getBlockX(),z=at.getZ()-player.getBlockZ();
            int range=(int)(Math.hypot(x,z)/16);
            if(range<2) {Kiln.say(player,"listen_close");return;}
            int bearing=Math.floorMod((int)Math.round(Math.atan2(x,-z)/(Math.PI/4)),8);
            Kiln.say(player,"listen",Kiln.text("bearing"+bearing),Math.max(1,(range+2)/5*5));
            return;
        }
        Kiln.say(player,"listen_silent");
    }

    private static Optional<BlockPos> site(ChunkPos pos,long seed,ChunkGenerator g,LevelHeightAccessor limit,net.minecraft.world.level.levelgen.RandomState random) {
        // At most four neighboring spread cells; no repeated humidity/noise work.
        for(int dx:new int[]{-4,4}) for(int dz:new int[]{-4,4}) {
            var candidate=ARCHIVE.getPotentialStructureChunk(seed,pos.x+dx,pos.z+dz);
            if(Math.max(Math.abs(candidate.x-pos.x),Math.abs(candidate.z-pos.z))<=4) return Optional.empty();
        }
        int x=pos.getMinBlockX()+7,z=pos.getMinBlockZ()+7;
        int y=height(g,limit,random,x,z);
        if(y<70 || y>limit.getMaxBuildHeight()-18 || y-36<limit.getMinBuildHeight()) return Optional.empty();
        for (int dx:new int[]{-7,0,7}) for(int dz:new int[]{-7,0,7}) {
            if((dx!=0||dz!=0)&&Math.abs(height(g,limit,random,x+dx,z+dz)-y)>7) return Optional.empty();
        }
        return Optional.of(new BlockPos(x,y-32,z));
    }

    private static int height(ChunkGenerator g,LevelHeightAccessor limit,net.minecraft.world.level.levelgen.RandomState random,int x,int z) {
        return g.getFirstOccupiedHeight(x,z,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,limit,random);
    }

    static final class Piece extends StructurePiece {
        private final BlockPos at;
        Piece(BlockPos at) {
            super(PIECE,0,new BoundingBox(at.getX()-R,at.getY()-3,at.getZ()-R,at.getX()+R,at.getY()+45,at.getZ()+R));
            this.at=at;
        }
        Piece(StructurePieceSerializationContext c,CompoundTag n) { super(PIECE,n);at=BlockPos.of(n.getLong("Anchor")); }
        @Override protected void addAdditionalSaveData(StructurePieceSerializationContext c,CompoundTag t) {t.putLong("Anchor",at.asLong());}
        @Override public void postProcess(WorldGenLevel level,StructureManager manager,ChunkGenerator generator,RandomSource rand,BoundingBox clip,ChunkPos cp,BlockPos pivot) {
            if (!(level instanceof WorldGenRegion)) return;
            var w=new Writer(level,clip,at);
            int loX=Math.max(-R,clip.minX()-at.getX()),hiX=Math.min(R,clip.maxX()-at.getX());
            int loZ=Math.max(-R,clip.minZ()-at.getZ()),hiZ=Math.min(R,clip.maxZ()-at.getZ());
            for(int x=loX;x<=hiX;x++) for(int z=loZ;z<=hiZ;z++) {
                int ax=Math.abs(x),az=Math.abs(z),d=x*x+z*z;
                for(int y=-1;y<=9&&d<=676;y++) {
                    boolean rim=d>=625;
                    Block b=y<=0||rim||y==9?Blocks.DEEPSLATE_BRICKS:Blocks.AIR;
                    if(y==0&&!rim) b=d<36?ReachBlocks.HEART_TILE:((ax/3+az/3)%2==0?Blocks.POLISHED_BLACKSTONE:Blocks.TUFF_BRICKS);
                    if(y==8&&d>=560&&d<625&&(x+z)%7==0) b=ReachBlocks.CHANNEL_LAMP;
                    w.put(x,y,z,b);
                }
                if(d<=784) {
                    ring(w,x,z,24,8,15,Blocks.WAXED_EXPOSED_CUT_COPPER);
                    ring(w,x,z,17,15,22,Blocks.PRISMARINE_BRICKS);
                    ring(w,x,z,10,20,28,Blocks.CUT_RED_SANDSTONE);
                }
                // Through shaft: protected north/south ladders plus central skylight.
                if(ax<=5&&az<=7) for(int y=2;y<=40;y++) {
                    boolean wall=ax==5||az==7;
                    boolean lowerExit=(y<=5||y>=33||y>=11&&y<=14||y>=18&&y<=21||y>=25&&y<=28);
                    Block t=wall&&!(lowerExit&&(ax<=1||az<=1))?Blocks.POLISHED_BASALT:Blocks.AIR;
                    if(wall&&(ax==5&&az==7||y%5==0)&&t!=Blocks.AIR) t=y%5==0?ReachBlocks.CHANNEL_LAMP:Blocks.TUFF_BRICKS;
                    w.put(x,y,z,t);
                }
                if(ax<=7&&az<=9) {
                    if(d<=90&&(ax>3||az>5)) w.put(x,32,z,Blocks.WAXED_WEATHERED_CUT_COPPER);
                    if(ax<=2&&az<=2||ax<=2&&az>=8) for(int y=33;y<=36;y++) w.put(x,y,z,Blocks.AIR);
                    if((ax==7&&az==8)||(ax==4&&az==7)) for(int y=33;y<=43;y++) w.put(x,y,z,y%5==0?ReachBlocks.CHANNEL_LAMP:Blocks.EXPOSED_CUT_COPPER);
                    if(yArch(x,z)) w.put(x,43,z,Blocks.WAXED_CUT_COPPER);
                }
                // Seal four support piers. Their lower halves double as readable safe pockets.
                if((ax==8||ax==9)&&(az>=5&&az<=7)||(az==8||az==9)&&(ax>=5&&ax<=7))
                    for(int y=1;y<=5;y++) w.put(x,y,z,y==4?ReachBlocks.CHANNEL_LAMP:Blocks.CHISELED_TUFF);
            }
            for(int y=1;y<=34;y++) for(int x:new int[]{-3,3}) {
                w.put(x,y,2,Blocks.POLISHED_BASALT);
                w.state(x,y,3,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.SOUTH));
            }
            for(int y:new int[]{10,17,24,32}) for(int x=-4;x<=4;x++) for(int z=-6;z<=6;z++) {
                if(Math.abs(x)<=1&&Math.abs(z)<=2||Math.abs(x)==3&&z==3) continue;
                w.put(x,y,z,Blocks.POLISHED_BLACKSTONE);
            }
            // Raised northern and southern catwalks: climb each from either end.
            for(int side:new int[]{-1,1}) for(int x=-16;x<=16;x++) for(int z=side*15-1;z<=side*15+1;z++) {
                int lift=Math.max(0,Math.min(3,17-Math.abs(x)));
                if(lift>0) w.put(x,lift,z,Blocks.POLISHED_TUFF);
                if(lift==3 && x%7==0) w.put(x,2,z,Blocks.CHISELED_TUFF);
            }
            for(int i:new int[]{-1,1}) {
                var frame=i<0?Blocks.CALCITE:Blocks.PRISMARINE_BRICKS;
                for(int z:new int[]{-2,2}) for(int y=1;y<=4;y++) w.put(i*12,y,z,frame);
                for(int z=-2;z<=2;z++) {
                    w.put(i*12,0,z,frame);w.put(i*12,4,z,z==0?ReachBlocks.CHANNEL_LAMP:frame);
                }
            }
            for(var s:STATIONS) {
                var p=at.offset(s.x,s.y,s.z);
                w.put(s.x,s.y,s.z,ReachBlocks.CONSOLE);
                if(clip.isInside(p)&&level.getBlockEntity(p) instanceof ReachConsoleEntity c) c.configureArchive(ReachRoute.HEART,s.node,at);
            }
            // Catch-drain: trivial to leave when no ladder can be reached during a fall.
            for(int x=-1;x<=1;x++) for(int z=-2;z<=2;z++) w.put(x,0,z,Blocks.WATER);
        }
        private static boolean yArch(int x,int z) {
            return (Math.abs(x)==7&&Math.abs(z)<=7)||(Math.abs(z)==8&&Math.abs(x)<=7);
        }
        private static void ring(Writer w,int x,int z,int y,int inner,int outer,Block tile) {
            int d=x*x+z*z,ax=Math.abs(x),az=Math.abs(z);
            boolean causeway=(y==24&&x>=0&&az<=2)||(y==17&&z<=0&&ax<=2)||(y==10&&x<=0&&az<=2);
            if(d>outer*outer||d<inner*inner&&!causeway) return;
            for(int h=-1;h<=4;h++) {
                boolean wall=!causeway&&(d>=(outer-1)*(outer-1)||d<(inner+1)*(inner+1));
                var block=h<0||h==4?Blocks.TUFF_BRICKS:h==0?tile:wall?Blocks.TUFF_BRICKS:Blocks.AIR;
                if(h==3&&(x+z)%9==0) block=ReachBlocks.CHANNEL_LAMP;
                w.put(x,y+h,z,block);
            }
        }
    }
    private record Writer(WorldGenLevel world,BoundingBox clip,BlockPos anchor) {
        void put(int x,int y,int z,Block b) {state(x,y,z,b.defaultBlockState());}
        void state(int x,int y,int z,BlockState b) {
            var p=anchor.offset(x,y,z);
            if(clip.isInside(p)) world.setBlock(p,b,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
        }
    }
}
