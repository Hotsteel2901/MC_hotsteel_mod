package com.hotsteel.test;

import com.hotsteel.HotSteel;
import com.hotsteel.frontier.*;
import com.hotsteel.wayline.*;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.gametest.framework.*;

public final class WaylineGameTests implements FabricGameTest {
    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void map_contains_known_points_only(GameTestHelper h){
        var d=new CompoundTag();var a=new BlockPos(-831,96,515);var b=new BlockPos(1600,77,-550);
        h.assertTrue(SurveySnapshot.pins(d).isEmpty(),"blank map must not contain any location");
        d.putLong("Visited_reed",a.asLong());d.putLong("WaylineIronSample",b.asLong());
        d.putLong("UnvisitedWayline",new BlockPos(77,44,11).asLong());
        var pins=SurveySnapshot.pins(d);
        h.assertValueEqual(pins.size(),2,"only explicit discoveries");
        h.assertValueEqual(pins.getFirst().at(),a,"signed coordinates");
        h.assertValueEqual(pins.getLast().kind(),16,"private first measurement");
        h.succeed();
    }
    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void map_codec_preserves_null_position_and_yaw(GameTestHelper h){
        var at=new BlockPos(-1098,96,512);
        var map=new SurveySnapshot(java.util.List.of(new SurveySnapshot.Pin(12,at)),null,-90,4);
        var bytes=new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),h.getLevel().registryAccess());
        try {
            SurveySnapshot.CODEC.encode(bytes,map);
            h.assertValueEqual(SurveySnapshot.CODEC.decode(bytes),map,"byte roundtrip without false current dimension");
        } finally {
            bytes.release();
        }
        h.succeed();
    }
    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void two_independent_branches_and_final_gate(GameTestHelper h){
        h.assertFalse(Wayline.ready(16|4|1),"old kiln source required");
        h.assertFalse(Wayline.ready(16|1|2),"field reading required");
        h.assertFalse(Wayline.ready(1|2|8),"relay branch required");
        h.assertTrue(Wayline.ready(1|2|4|16),"water route can finish");
        h.assertTrue(Wayline.ready(1|2|8|16),"ridge route can finish");
        var d=new CompoundTag();d.putInt("WaylineFlags",31);
        h.assertValueEqual(Wayline.progress(d),4,"both readings must not exceed map total");
        h.succeed();
    }
    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void native_registry_and_console_exit_survive(GameTestHelper h){
        var access=h.getLevel().registryAccess();
        h.assertTrue(access.registryOrThrow(Registries.STRUCTURE).get(WaylineStructure.KEY) instanceof WaylineStructure,"structure resolves");
        h.assertTrue(BuiltInRegistries.ITEM.get(HotSteel.id("wayline_lodestone"))==Wayline.LODESTONE,"actual reward ID");
        h.assertTrue(BuiltInRegistries.SOUND_EVENT.get(HotSteel.id("wayline_signal"))==Wayline.SIGNAL,"actual sound ID");
        var at=new BlockPos(-1615,72,717);
        var pos=at.offset(4,1,16);
        var c=new ReachConsoleEntity(pos,ReachBlocks.CONSOLE.defaultBlockState());c.configureArchive(ReachRoute.HEART,36,at);
        var b=new ReachConsoleEntity(pos,ReachBlocks.CONSOLE.defaultBlockState());
        b.loadWithComponents(c.saveWithoutMetadata(access),access);
        h.assertValueEqual(b.node(),36,"exit node does not get truncated into previous phase");
        h.assertValueEqual(b.archive(),at,"cross-chunk origin");
        h.succeed();
    }
    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void water_readings_are_horizontal_and_bounded(GameTestHelper h){
        h.assertValueEqual(WaterTransect.reading(-10,-50,-10,-50),WaterTransect.Distance.TOO_CLOSE,"diving on the spot gains no ground");
        h.assertValueEqual(WaterTransect.reading(7,9,18,9),WaterTransect.Distance.TOO_CLOSE,"eleven blocks is short");
        h.assertValueEqual(WaterTransect.reading(7,9,19,9),WaterTransect.Distance.ACCEPT,"twelve blocks inclusive");
        h.assertValueEqual(WaterTransect.reading(-5,-4,5,4),WaterTransect.Distance.ACCEPT,"new polder wells span the baseline");
        h.assertValueEqual(WaterTransect.reading(0,0,-400,0),WaterTransect.Distance.ACCEPT,"400 inclusive");
        h.assertValueEqual(WaterTransect.reading(0,0,400,1),WaterTransect.Distance.RESTART,"past the limit replaces the baseline");
        h.succeed();
    }
    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void tide_staves_require_wading_and_order(GameTestHelper h){
        int upper=WaterTransect.gauge(-18,0,6,true),lower=WaterTransect.gauge(-18,0,-2,true);
        h.assertValueEqual(upper,1,"first plank in original geometry");
        h.assertValueEqual(lower,2,"second plank in original geometry");
        h.assertValueEqual(WaterTransect.gauge(-18,0,6,false),0,"dry players excluded");
        h.assertValueEqual(WaterTransect.gauge(-18,5,6,true),0,"stacking water above the dock is not a reading");
        h.assertValueEqual(WaterTransect.gauge(-4,0,6,true),0,"wrong channel");
        h.assertValueEqual(WaterTransect.advance(0,lower),0,"cannot skip first");
        h.assertValueEqual(WaterTransect.advance(1,upper),1,"same plank does not advance or clear");
        h.assertValueEqual(WaterTransect.advance(WaterTransect.advance(0,upper),lower),2,"same-bank sequence");
        h.assertValueEqual(WaterTransect.advance(2,lower),2,"replaying does not duplicate");
        h.succeed();
    }

    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void daybook_resumes_river_and_reads_old_ridge_saves(GameTestHelper h){
        var old=new CompoundTag();old.putInt("WaylineFlags",3);old.putLong("WaylineReedSample",0L);
        h.assertValueEqual(Wayline.journal(old),"field_book","zero coordinates are valid");
        old.putInt("WaylineFlags",7);old.putLong("WaylineSite",0L);
        h.assertValueEqual(Wayline.journal(old),"west_book","pre-5.5 save unchanged");
        old.putInt("WaylineGauges",1);
        h.assertValueEqual(Wayline.journal(old.copy()),"lower_book","copy carries individual progress");
        old.putInt("WaylineGauges",2);
        h.assertValueEqual(Wayline.journal(old),"end_book","booth follows second gauge");
        old.putInt("WaylineFlags",23);h.assertValueEqual(Wayline.journal(old),"join_book","terminal next");
        old.putBoolean("WaylineAwarded",true);h.assertValueEqual(Wayline.journal(old),"guide5","won remains won");
        var ridge=new CompoundTag();ridge.putInt("WaylineFlags",11);ridge.putLong("WaylineSite",0L);
        h.assertValueEqual(Wayline.journal(ridge),"guide4","ridge does not acquire water task");
        h.succeed();
    }
    /** Dedicated GameTest world only: accelerated fixtures and a real server player, NOT a survival playthrough. */
    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE, timeoutTicks=1200)
    public void waterline_console_to_first_reward_keeps_players_separate(GameTestHelper h){
        var world=h.getLevel().getServer().getLevel(ReachTravel.REACH);
        h.assertTrue(world!=null,"Reach dimension must load");
        var q=new BlockPos(200,238,200);
        var alice=net.fabricmc.fabric.api.entity.FakePlayer.get(world,new com.mojang.authlib.GameProfile(
            java.util.UUID.fromString("832abcdf-2fd4-40e0-be84-f28dec7148ff"),"WaterlineA"));
        var bob=net.fabricmc.fabric.api.entity.FakePlayer.get(world,new com.mojang.authlib.GameProfile(
            java.util.UUID.fromString("832abcdf-2fd4-40e0-be84-f28dec7148fe"),"WaterlineB"));
        alice.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        var data=new CompoundTag();
        data.putBoolean("ArchiveAwarded",true);data.putBoolean("KilnWon",true);
        ReachState.update(alice,data);ReachState.update(bob,new CompoundTag());
        var main=net.minecraft.world.InteractionHand.MAIN_HAND;
        alice.setShiftKeyDown(true); alice.setItemInHand(main,new net.minecraft.world.item.ItemStack(com.hotsteel.archive.ArchiveItems.LENS));
        Wayline.archive(alice);alice.setItemInHand(main,new net.minecraft.world.item.ItemStack(com.hotsteel.kiln.Kiln.MOORING));Wayline.kiln(alice);
        var start=ReachState.progress(alice).copy();
        h.assertValueEqual(start.getInt("WaylineFlags"),3,"archive and kiln regular interactions");
        // GameTest-only flat preset uses the Reach dimension with real copper-reedbeds biome.
        alice.setItemInHand(main,new net.minecraft.world.item.ItemStack(com.hotsteel.archive.ArchiveItems.CHART));
        alice.setShiftKeyDown(false);

        var cells=java.util.List.of(q.offset(-16,0,10),q.offset(-18,0,6),q.offset(-18,0,-2),q.offset(0,0,0),q.offset(0,0,12));
        var original=cells.stream().map(pos->world.getBlockState(pos)).toList();
        try {
            for(var pos:cells)world.setBlock(pos,net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(),2);
            wade(alice,cells.get(3));takeReading(alice);
            h.assertTrue(ReachState.progress(alice).contains("WaylineReedSample"),"actual chart places first outdoor reading");
            wade(alice,cells.get(4));takeReading(alice);
            h.assertValueEqual(ReachState.progress(alice).getInt("WaylineFlags"),7,"actual chart records outdoor field");
            Wayline.use(alice,q,30); Wayline.use(alice,q,35);
            h.assertFalse(ReachState.progress(alice).getBoolean("WaylineAwarded"),"no reward at entry");
            wade(alice,cells.get(0));Wayline.use(alice,q,31);
            h.assertTrue(ReachState.progress(alice).contains("WaylineGauges"),"water branch armed");
            wade(alice,cells.get(2));takeReading(alice);
            h.assertValueEqual(ReachState.progress(alice).getInt("WaylineGauges"),0,"out-of-order rejected");
            wade(alice,cells.get(1));takeReading(alice);
            h.assertValueEqual(ReachState.progress(alice).getInt("WaylineGauges"),1,"first bank read");
            Wayline.use(alice,q,31);
            h.assertValueEqual(ReachState.progress(alice).getInt("WaylineGauges"),1,"re-arm does not erase");
            wade(alice,cells.get(2));takeReading(alice);
            Wayline.use(alice,q,32);
            h.assertFalse(Wayline.ready(ReachState.progress(alice).getInt("WaylineFlags")),"receiver must be crouch-read");
            alice.setShiftKeyDown(true);Wayline.use(alice,q,32);Wayline.use(alice,q,35);Wayline.use(alice,q,35);
            h.assertValueEqual(alice.getInventory().countItem(Wayline.LODESTONE),1,"one first reward");
            h.assertTrue(ReachState.progress(alice).getBoolean("WaylineAwarded"),"persistent completion");
            h.assertTrue(ReachState.progress(bob).isEmpty(),"other explorer unchanged");
        } finally {
            for(int i=0;i<cells.size();i++)world.setBlock(cells.get(i),original.get(i),2);
        }
        h.succeed();
    }
    private static void takeReading(net.minecraft.server.level.ServerPlayer p) {
        // Simulate closing the chart and the normal item cooldown between station visits.
        for(int i=0;i<12;i++)p.getCooldowns().tick();
        com.hotsteel.archive.ArchiveItems.CHART.use(p.level(),p,net.minecraft.world.InteractionHand.MAIN_HAND);
    }
    private static void wade(net.minecraft.server.level.ServerPlayer p,BlockPos pos){
        p.moveTo(pos.getX()+.5,pos.getY()+.05,pos.getZ()+.5);
        p.baseTick();
    }
}
