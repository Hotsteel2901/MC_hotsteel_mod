package com.hotsteel.test;

import com.hotsteel.finale.*;
import com.hotsteel.frontier.*;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import com.mojang.authlib.GameProfile;
import java.util.UUID;

public final class LastBellGameTests implements FabricGameTest {
    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void native_site_and_legacy_nbt(GameTestHelper h){
        var access=h.getLevel().registryAccess();
        h.assertTrue(access.registryOrThrow(Registries.STRUCTURE).get(BellObservatory.KEY) instanceof BellObservatory,"native structure installed");
        var at=new BlockPos(-2020,72,11);var p=at.offset(4,1,20);
        var e=new ReachConsoleEntity(p,ReachBlocks.CONSOLE.defaultBlockState());e.configureArchive(ReachRoute.HEART,LastBell.EXIT,at);
        var n=e.saveWithoutMetadata(access);var old=new ReachConsoleEntity(p,ReachBlocks.CONSOLE.defaultBlockState());
        old.loadWithComponents(n,access);
        h.assertValueEqual(old.node(),46,"extended terminal IDs survive restart");
        h.assertValueEqual(old.archive(),at,"multi-chunk site anchor survives restart");
        var d=new CompoundTag();d.putBoolean("WaylineAwarded",true);d.putInt("WaylineFlags",27);
        h.assertValueEqual(LastBell.journal(d),"find","v5.4 ridge victor gets chapter without remapping their route");
        h.assertTrue(com.hotsteel.wayline.Wayline.ready(d.getInt("WaylineFlags")),"original route remains complete");
        d.putLong("BellSite",0L);
        h.assertValueEqual(LastBell.journal(d),"two_stations","packed zero is a lawful site");
        h.succeed();
    }
    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void both_wayline_routes_converge_and_safe_zone_is_bounded(GameTestHelper h){
        h.assertValueEqual(LastBell.shelter(0,true),LastBell.WEST,"water starts in the west");
        h.assertValueEqual(LastBell.shelter(0,false),LastBell.EAST,"ridge starts in the east");
        h.assertValueEqual(LastBell.shelter(1,false),LastBell.WEST,"ridge reads the opposite vent next");
        h.assertValueEqual(LastBell.shelter(2,true),LastBell.NORTH,"water completes north");
        h.assertValueEqual(LastBell.shelter(2,false),LastBell.NORTH,"ridge completes north");
        var at=new BlockPos(-33,118,18);
        h.assertTrue(LastBell.safe(at.offset(-13,1,-3),at,LastBell.WEST),"coloured floor edge safe");
        h.assertFalse(LastBell.safe(at.offset(-14,1,-3),at,LastBell.WEST),"one step beyond unsafe");
        h.assertFalse(LastBell.safe(at.offset(-11,-4,-3),at,LastBell.WEST),"tunnel does not skip pressure");
        h.assertFalse(LastBell.safe(at.offset(11,4,-3),at,LastBell.EAST),"roof does not skip pressure");
        h.succeed();
    }
    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void natural_first_clue_and_alternative_recipes(GameTestHelper h){
        var w=h.getLevel();
        var table=w.getServer().reloadableRegistries().getLootTable(
            net.minecraft.world.level.storage.loot.BuiltInLootTables.RUINED_PORTAL);
        var args=new net.minecraft.world.level.storage.loot.LootParams.Builder(w)
            .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN,Vec3.ZERO)
            .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
        for(long seed:new long[]{8204,54055,2026})
            h.assertTrue(table.getRandomItems(args,seed).stream().anyMatch(x->x.is(WayfarerLedger.ITEM)),"vanilla ruined portal guarantees first clue");
        var recipes=w.getRecipeManager();
        for(String id:new String[]{"wayfarer_ledger","concord_relay_amethyst","confluence_ring_amethyst"})
            h.assertTrue(recipes.byKey(com.hotsteel.HotSteel.id(id)).isPresent(),"fallback recipe registered: "+id);
        h.succeed();
    }
    /** Accelerated prerequisites, real GameTest and server clock; not a start-to-finish client run. */
    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE,timeoutTicks=1200)
    public void three_real_pulses_wait_for_shelter_then_one_reward(GameTestHelper h){
        var w=h.getLevel().getServer().getLevel(ReachTravel.REACH);
        var p=FakePlayer.get(w,new GameProfile(UUID.fromString("832abcdf-2fd4-40e0-be84-f28dec781112"),"BellWalker"));
        p.setGameMode(GameType.SURVIVAL);
        var site=new BlockPos(216,218,200);
        var data=new CompoundTag();data.putBoolean("WaylineAwarded",true);data.putInt("WaylineFlags",23);ReachState.update(p,data);
        // FakePlayers are never on the live level player list. Exercise the very
        // same transition method on each deadline with the genuine server tick.
        LastBell.use(p,site,LastBell.ENTRY);
        LastBell.use(p,site,LastBell.KEEP);
        h.assertFalse(ReachState.progress(p).getBoolean("BellFinished"),"cannot settle early");
        var cell=site.offset(-18,-4,4);
        for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)w.getChunk((cell.getX()>>4)+x,(cell.getZ()>>4)+z);
        var old=w.getBlockState(cell);w.setBlock(cell,Blocks.WATER.defaultBlockState(),2);
        put(p,cell);p.baseTick();LastBell.use(p,site,LastBell.PUMP);w.setBlock(cell,old,2);
        h.assertValueEqual(LastBell.lines(ReachState.progress(p)),1,"wet pump accepted");
        put(p,site.offset(18,6,1));LastBell.use(p,site,LastBell.PRISM);
        h.assertValueEqual(LastBell.lines(ReachState.progress(p)),1,"standing prism rejected");
        p.setShiftKeyDown(true);LastBell.use(p,site,LastBell.PRISM);p.setShiftKeyDown(false);
        h.assertValueEqual(LastBell.lines(ReachState.progress(p)),3,"both devices accepted");
        h.startSequence()
          .thenExecute(()->LastBell.use(p,site,LastBell.START))
          .thenExecuteAfter(212,()->{
              LastBell.tick(p);
              h.assertFalse(ReachState.progress(p).getBoolean("BellReady"),"miss outside shelter");
              h.assertValueEqual(LastBell.rounds(ReachState.progress(p)),0,"miss preserves permanent progress");
              LastBell.use(p,site,LastBell.START);
          })
          .thenExecuteAfter(212,()->round(h,p,site,LastBell.WEST,1))
          .thenExecuteAfter(212,()->round(h,p,site,LastBell.EAST,2))
          .thenExecuteAfter(212,()->round(h,p,site,LastBell.NORTH,3))
          .thenExecute(()->{
              var checkpoint=ReachState.progress(p).copy();ReachState.update(p,checkpoint);
              LastBell.use(p,site,LastBell.KEEP);LastBell.use(p,site,LastBell.SEND);
              h.assertTrue(ReachState.progress(p).getBoolean("BellFinished"),"end settlement persists");
              h.assertValueEqual(ReachState.progress(p).getInt("BellEnding"),LastBell.KEEP,"cannot rewrite chosen scene");
              h.assertValueEqual(p.getInventory().countItem(LastBell.LANTERN),1,"only one reward");
              h.assertTrue(ReachState.progress(p).getBoolean("WaylineAwarded"),"old win remains");
          }).thenSucceed();
    }
    private static void put(net.minecraft.server.level.ServerPlayer p,BlockPos pos){var v=Vec3.atBottomCenterOf(pos);p.moveTo(v.x,v.y+.05,v.z);}
    private static void round(GameTestHelper h,net.minecraft.server.level.ServerPlayer p,BlockPos at,int node,int current){
        put(p,at.offset(BellObservatory.shelterX(node),1,BellObservatory.shelterZ(node)-1));
        p.setShiftKeyDown(node==LastBell.NORTH);
        LastBell.tick(p);p.setShiftKeyDown(false);h.assertTrue(ReachState.progress(p).getBoolean("BellReady"),"matching shelter accepted");
        LastBell.use(p,at,node==LastBell.WEST?LastBell.EAST:LastBell.WEST);
        h.assertValueEqual(LastBell.rounds(ReachState.progress(p)),current-1,"wrong valve inert");
        LastBell.use(p,at,node);
        h.assertValueEqual(LastBell.rounds(ReachState.progress(p)),current,"one advance per wave");
        LastBell.use(p,at,node);
        h.assertValueEqual(LastBell.rounds(ReachState.progress(p)),current,"repeat inert");
        if(current<3)LastBell.use(p,at,LastBell.START);
    }
}
