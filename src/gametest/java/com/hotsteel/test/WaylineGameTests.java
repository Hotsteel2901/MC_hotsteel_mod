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
}
