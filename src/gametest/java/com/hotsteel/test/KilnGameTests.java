package com.hotsteel.test;

import com.hotsteel.HotSteel;
import com.hotsteel.kiln.*;
import com.hotsteel.frontier.*;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.phys.Vec3;

public final class KilnGameTests implements FabricGameTest {
    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void kiln_runtime_and_deep_nodes(GameTestHelper h) {
        var r=h.getLevel().registryAccess();
        h.assertTrue(r.registryOrThrow(Registries.STRUCTURE).get(KilnStructure.KEY) instanceof KilnStructure,"native kiln resolves");
        h.assertTrue(Kiln.BELL==BuiltInRegistries.ENTITY_TYPE.get(HotSteel.id("silt_bell")),"boss type resolves");
        h.assertTrue(Kiln.MOORING==BuiltInRegistries.ITEM.get(HotSteel.id("undertow_mooring")),"reward resolves");
        h.assertTrue(Kiln.CALL==BuiltInRegistries.SOUND_EVENT.get(HotSteel.id("kiln_call")),"windup resolves");
        var pos=h.absolutePos(new BlockPos(1,1,1));
        var anchor=pos.below(33);
        var c=new ReachConsoleEntity(pos,ReachBlocks.CONSOLE.defaultBlockState());c.configureArchive(ReachRoute.HEART,28,anchor);
        var b=new ReachConsoleEntity(pos,ReachBlocks.CONSOLE.defaultBlockState());b.loadWithComponents(c.saveWithoutMetadata(r),r);
        h.assertValueEqual(b.node(),28,"retains exit node");
        h.assertValueEqual(b.archive(),anchor,"retains deep anchor");
        h.succeed();
    }
    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void kiln_sequence_and_safe_telegraphs(GameTestHelper h) {
        h.assertValueEqual(Kiln.next(0,22),0,"cannot skip copper");
        h.assertValueEqual(Kiln.next(0,21),1,"copper");
        h.assertValueEqual(Kiln.next(1,21),1,"copper cannot count twice");
        h.assertValueEqual(Kiln.next(1,22),2,"tide");
        h.assertValueEqual(Kiln.next(2,23),3,"silt");
        h.assertValueEqual(Kiln.next(3,24),3,"cap");
        h.assertTrue(SiltBell.inRing(new Vec3(7,0,0),Vec3.ZERO),"inside ring");
        h.assertFalse(SiltBell.inRing(new Vec3(4,0,0),Vec3.ZERO),"center safe");
        h.assertFalse(SiltBell.inRing(new Vec3(23,0,0),Vec3.ZERO),"outer safe");
        h.assertFalse(SiltBell.inPatch(new Vec3(4,0,4),Vec3.ZERO),"pursuit circular");
        h.succeed();
    }
    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void kiln_bell_phase_persistence(GameTestHelper h) {
        var bell=Kiln.BELL.create(h.getLevel());
        var save=new net.minecraft.nbt.CompoundTag();
        save.putLong("Kiln",new BlockPos(-1700,42,630).asLong());save.putInt("Phase",2);
        bell.load(save);
        var reload=new net.minecraft.nbt.CompoundTag();bell.saveWithoutId(reload);
        h.assertValueEqual(bell.stage(),2,"phase survives deserialization");
        h.assertValueEqual(bell.warning(),0,"stale attack warning does not burst on reload");
        h.assertValueEqual(reload.getLong("Kiln"),save.getLong("Kiln"),"arena stable through reload");
        h.assertValueEqual(SiltBell.requiredVent(1),26,"west first");
        h.assertValueEqual(SiltBell.requiredVent(2),27,"east second");
        h.assertTrue(SiltBell.floor(1)>SiltBell.floor(2)&&SiltBell.floor(2)>SiltBell.floor(3),"descending pressure floors");
        h.succeed();
    }
}
