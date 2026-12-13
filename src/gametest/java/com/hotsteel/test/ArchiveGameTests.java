package com.hotsteel.test;

import com.hotsteel.archive.ArchiveJournal;
import com.hotsteel.archive.ArchiveStructure;
import com.hotsteel.archive.ArchiveItems;
import com.hotsteel.frontier.ReachBlocks;
import com.hotsteel.frontier.ReachConsoleEntity;
import com.hotsteel.frontier.ReachRoute;
import com.hotsteel.HotSteel;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import java.util.HashSet;

public final class ArchiveGameTests implements FabricGameTest {
    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void native_three_by_three_structure_and_chart_register(GameTestHelper h) {
        var zoo=h.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE);
        h.assertTrue(zoo.get(ArchiveStructure.KEY) instanceof ArchiveStructure,"native structure can resolve to its actual codec");
        h.assertTrue(BuiltInRegistries.STRUCTURE_PIECE.containsKey(HotSteel.id("fourfold_archive")),"piece can be read on reopening");
        h.assertTrue(BuiltInRegistries.ITEM.get(HotSteel.id("archive_chart"))==ArchiveItems.CHART,"chart's actual ID");
        var seen=new HashSet<Long>();
        for(var s:ArchiveStructure.stations()) {
            h.assertTrue(Math.abs(s.x())<=ArchiveStructure.R && Math.abs(s.z())<=ArchiveStructure.R,"station within piece");
            seen.add(net.minecraft.world.level.ChunkPos.asLong((s.x()+7)>>4,(s.z()+7)>>4));
        }
        h.assertTrue(seen.size()>=7,"activation stations spread across separate chunks");
        h.succeed();
    }

    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void archive_route_and_encounter_selection(GameTestHelper h) {
        var saved=new CompoundTag();
        var archive=new BlockPos(700,80,-900);
        h.assertFalse(ArchiveJournal.sameSite(saved,archive),"unvisited archive cannot unlock");
        saved.putLong("ArchiveSite",archive.asLong());
        h.assertFalse(ArchiveJournal.sameSite(saved,archive.offset(-4,0,0)),"one archive does not solve the next");
        h.assertTrue(ArchiveJournal.sameSite(saved,archive),"correct archive");
        h.assertFalse(ArchiveJournal.finalReady(14,true),"missing one wing blocks the finale");
        h.assertFalse(ArchiveJournal.finalReady(15,false),"Heart mark participates");
        h.assertTrue(ArchiveJournal.finalReady(15,true),"finished circuit and heart mark");
        h.assertFalse(ArchiveJournal.readyForTiming(800,50,851),"reed window expired");
        h.assertTrue(ArchiveJournal.readyForTiming(800,50,850),"reed inclusive boundary");
        h.assertFalse(ArchiveJournal.ownsMark(8,false,ReachRoute.FROST),"other boss cannot substitute without physical mark");
        h.assertTrue(ArchiveJournal.ownsMark(8,true,ReachRoute.FROST),"a physical mark enables that wing");
        h.succeed();
    }

    @GameTest(template=FabricGameTest.EMPTY_STRUCTURE)
    public void archive_console_roundtrips_without_node_truncation(GameTestHelper h) {
        var pos=h.absolutePos(new BlockPos(2,2,2));
        var at=pos.offset(-23,12,23);
        var original=new ReachConsoleEntity(pos,ReachBlocks.CONSOLE.defaultBlockState());
        original.configureArchive(ReachRoute.HEART,19,at);
        var copy=new ReachConsoleEntity(pos,ReachBlocks.CONSOLE.defaultBlockState());
        var r=h.getLevel().registryAccess();
        copy.loadWithComponents(original.saveWithoutMetadata(r),r);
        h.assertValueEqual(copy.node(),19,"reading desk not converted into field terminal");
        h.assertValueEqual(copy.archive(),at,"retains exact cross-chunk origin");
        h.succeed();
    }
}
