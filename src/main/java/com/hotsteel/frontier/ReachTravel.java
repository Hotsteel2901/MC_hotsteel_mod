package com.hotsteel.frontier;

import com.hotsteel.HotSteel;
import com.hotsteel.registry.ModDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;

public final class ReachTravel {
    public static final ResourceKey<Level> REACH=ResourceKey.create(Registries.DIMENSION,HotSteel.id("last_reach"));
    // Weak world keys keep isolated saves/restarts from sharing an arrival coordinate.
    private static final java.util.Map<ServerLevel, BlockPos> SITES = new java.util.WeakHashMap<>();
    private ReachTravel() {}
    public static boolean inReach(ServerLevel world) { return world.dimension().equals(REACH); }

    public static boolean enter(ServerPlayer player, BlockPos source) {
        var world=player.serverLevel();
        var dest=world.getServer().getLevel(REACH);
        if (dest==null || !world.dimension().equals(ModDimensions.MOLTEN_REALM)) return false;
        if (!player.getInventory().contains(new net.minecraft.world.item.ItemStack(com.hotsteel.registry.ModItems.CONCORD_RELAY))) {
            say(player,"relay_needed");
            return false;
        }
        BlockPos site=SITES.get(dest);
        if (site==null || dest.getChunkSource().getChunkNow(site.getX()>>4,site.getZ()>>4)==null || !safe(dest,site) || !dest.canSeeSky(site)) {
            site=findSurface(dest,BlockPos.ZERO,12);
            if (site!=null) SITES.put(dest,site);
        }
        if (site==null) return false;
        ReachState.remember(player,GlobalPos.of(world.dimension(),source));
        return player.changeDimension(new DimensionTransition(dest,Vec3.atBottomCenterOf(site),Vec3.ZERO,
            player.getYRot(),player.getXRot(),DimensionTransition.PLAY_PORTAL_SOUND))!=null;
    }

    public static boolean returnHome(ServerPlayer player) {
        if (!inReach(player.serverLevel())) return false;
        var server=player.serverLevel().getServer();
        var home=ReachState.home(player);
        if (home!=null) {
            ServerLevel dest=server.getLevel(home.dimension());
            if (dest!=null) {
                // Old waystones are existing chunks; load only the recorded chunk plus any
                // already loaded neighbors, not an unbounded search around an invalid anchor.
                dest.getChunkAt(home.pos());
                for (int dy=0;dy<=2;dy++) for (var direction:net.minecraft.core.Direction.Plane.HORIZONTAL) {
                    var p=home.pos().relative(direction).above(dy);
                    if (dest.getChunkSource().getChunkNow(p.getX()>>4,p.getZ()>>4)!=null && safe(dest,p))
                        return transition(player,dest,p);
                }
            }
        }
        // A missing/deleted home waystone does not strand a returning player.
        var overworld=server.overworld();
        var spawn=findSurface(overworld,overworld.getSharedSpawnPos(),4);
        if (spawn==null) {
            // vanilla spawn search is an extra escape hatch for covered spawn locations.
            var shared=overworld.getSharedSpawnPos();
            if (safe(overworld,shared)) spawn=shared;
        }
        return spawn!=null && transition(player,overworld,spawn);
    }

    private static boolean transition(ServerPlayer player,ServerLevel dest,BlockPos pos) {
        return player.changeDimension(new DimensionTransition(dest,Vec3.atBottomCenterOf(pos),Vec3.ZERO,
            player.getYRot(),player.getXRot(),DimensionTransition.PLAY_PORTAL_SOUND))!=null;
    }

    private static boolean safe(ServerLevel level, BlockPos p) {
        if (!level.getWorldBorder().isWithinBounds(p) || p.getY()<=level.getMinBuildHeight() ||
            p.getY()+2>=level.getMaxBuildHeight()) return false;
        var ground=level.getBlockState(p.below());
        return level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir()
            && ground.isSolid() && ground.getFluidState().isEmpty()
            && !ground.is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK)
            && !ground.is(net.minecraft.world.level.block.Blocks.CACTUS)
            && !ground.is(net.minecraft.world.level.block.Blocks.CAMPFIRE)
            && !ground.is(net.minecraft.world.level.block.Blocks.SOUL_CAMPFIRE);

    }

    static BlockPos findSurface(ServerLevel dest,BlockPos focus,int budget) {
        var generated=new java.util.HashSet<Long>();
        int[] radii={0,8,20,36,60,92,140};
        // Check existing nearby chunks before synchronously requesting any unloaded ones.
        for (boolean loadedOnly : new boolean[]{true,false})
        for (int radius:radii) {
            for (int dz=-1;dz<=1;dz++) for (int dx=-1;dx<=1;dx++) {
                if (radius!=0 && dx==0 && dz==0 || radius==0 && (dx!=0 || dz!=0)) continue;
                int x=focus.getX()+dx*radius,z=focus.getZ()+dz*radius;
                int cx=x>>4,cz=z>>4;
                if (!dest.getWorldBorder().isWithinBounds(new BlockPos(x,0,z))) continue;
                if (dest.getChunkSource().getChunkNow(cx,cz)==null) {
                    if (loadedOnly || generated.size()>=budget) continue;
                    if (generated.add(net.minecraft.world.level.ChunkPos.asLong(cx,cz)))
                        dest.getChunk(cx,cz);
                }
                int y=dest.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z);
                var candidate=new BlockPos(x,y,z);
                if (safe(dest,candidate)) return candidate;
            }
        }
        return null;
    }

    static void say(ServerPlayer p,String key,Object... args) {
        p.displayClientMessage(Component.translatable("reach.hotsteel."+key,args),true);
    }
}
