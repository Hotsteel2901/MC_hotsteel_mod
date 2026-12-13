package com.hotsteel.frontier;

import com.hotsteel.HotSteel;
import net.fabricmc.fabric.api.attachment.v1.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.GlobalPos;

public final class ReachState {
    private ReachState() {}
    private static final AttachmentType<CompoundTag> PROGRESS = AttachmentRegistry.<CompoundTag>builder()
        .persistent(CompoundTag.CODEC).copyOnDeath().buildAndRegister(HotSteel.id("reach_journal"));
    private static final AttachmentType<GlobalPos> HOME = AttachmentRegistry.<GlobalPos>builder()
        .persistent(GlobalPos.CODEC).copyOnDeath().buildAndRegister(HotSteel.id("reach_entrance"));
    public static void init() {}

    public static CompoundTag progress(ServerPlayer player) {
        return player.getAttachedOrElse(PROGRESS,new CompoundTag());
    }

    public static void update(ServerPlayer player,CompoundTag tag) { player.setAttached(PROGRESS,tag); }

    public static int rank(ServerPlayer player, ReachRoute route) { return progress(player).getInt(route.id); }

    public static void rank(ServerPlayer player, ReachRoute route, int step) {
        CompoundTag tag=progress(player).copy();
        tag.putInt(route.id,step);
        player.setAttached(PROGRESS,tag);
    }

    public static int marks(ServerPlayer player) { return progress(player).getInt("marks"); }

    public static void earn(ServerPlayer player, ReachRoute route) {
        CompoundTag tag=progress(player).copy();
        tag.putInt("marks",tag.getInt("marks") | (1<<route.ordinal()));
        player.setAttached(PROGRESS,tag);
    }

    public static void remember(ServerPlayer player,GlobalPos home) { player.setAttached(HOME,home); }
    public static GlobalPos home(ServerPlayer player) { return player.getAttached(HOME); }
}
