package com.hotsteel.archive;

import com.hotsteel.frontier.ReachItems;
import com.hotsteel.frontier.ReachRoute;
import com.hotsteel.frontier.ReachState;
import com.hotsteel.frontier.ReachTravel;
import com.hotsteel.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class ArchiveJournal {
    public static final int ALL=15;
    private ArchiveJournal() {}
    public static boolean sameSite(CompoundTag tag,BlockPos p) { return tag.contains("ArchiveSite")&&tag.getLong("ArchiveSite")==p.asLong(); }
    public static int wings(CompoundTag tag) { return tag.getInt("ArchiveWings")&ALL; }
    public static boolean ownsMark(int history, boolean holds,ReachRoute route) { return holds || (history&(1<<route.ordinal()))!=0; }
    public static boolean finalReady(int wings,boolean heart) { return wings==ALL && heart; }
    public static boolean readyForTiming(int minutes,long start,long now) {
        return now>=start && now-start<=minutes;
    }

    private static boolean mark(ServerPlayer p,ReachRoute path) {
        return ownsMark(ReachState.marks(p),p.getInventory().contains(new ItemStack(ReachItems.mark(path))),path);
    }
    public static void use(ServerPlayer p,BlockPos at,ReachRoute route,int node) {
        if (at==null || !ReachTravel.inReach(p.serverLevel()) || p.isSpectator()) return;
        var saved=ReachState.progress(p);
        if (node==9) {
            if (!sameSite(saved,at) && saved.contains("ArchiveSite") && !(p.getMainHandItem().is(ArchiveItems.CHART)&&p.isShiftKeyDown())) {
                say(p,"other_site");return;
            }
            if (!sameSite(saved,at)) {
                var c=saved.copy();
                c.putLong("ArchiveSite",at.asLong());
                c.putInt("ArchiveWings",0);
                c.remove("ArchiveComplete");
                for (var r:ReachRoute.values()) c.remove("ArchiveLatch_"+r.id);
                ReachState.update(p,c);
            }
            p.sendSystemMessage(Component.translatable("archive.hotsteel.entry"));
            say(p,"hint_count",Integer.bitCount(wings(ReachState.progress(p))));
            return;
        }
        if (!sameSite(saved,at)) { say(p,"enter_first"); return; }
        long now=p.serverLevel().getGameTime();
        if (node==18) {
            if (!finalReady(wings(saved),mark(p,ReachRoute.HEART))) {
                say(p,"final_requirement",Integer.bitCount(wings(saved))); return;
            }
            if (saved.getBoolean("ArchiveComplete")) { say(p,"already_closed"); return; }
            var c=saved.copy();
            boolean first=!c.getBoolean("ArchiveAwarded");
            c.putBoolean("ArchiveComplete",true);
            c.putBoolean("ArchiveAwarded",true);
            c.putLong("ArchiveHome",at.asLong());
            ReachState.update(p,c);
            if (first) grant(p,new ItemStack(ArchiveItems.LENS));
            p.serverLevel().playSound(null,p.blockPosition(),com.hotsteel.registry.ModSounds.ARCHIVE_PULSE,
                net.minecraft.sounds.SoundSource.BLOCKS,.8f,1f);
            say(p,first?"finished":"updated_home");
            return;
        }
        if (node==19) {
            if (com.hotsteel.wayline.Wayline.archive(p)) return;
            if (!saved.getBoolean("ArchiveComplete")) { say(p,"record_locked"); return; }
            p.sendSystemMessage(Component.translatable("archive.hotsteel.record"));
            if (p.isShiftKeyDown() && p.getMainHandItem().is(ModItems.MOLTEN_SHARD)
                    && p.getMainHandItem().getCount()>=8 && !p.getInventory().contains(new ItemStack(ArchiveItems.LENS))) {
                if (saved.getLong("ArchiveRecover")>now) { say(p,"recover_wait"); return; }
                var c=saved.copy();c.putLong("ArchiveRecover",now+24000);ReachState.update(p,c);
                if (!p.getAbilities().instabuild) p.getMainHandItem().shrink(8);
                grant(p,new ItemStack(ArchiveItems.LENS)); say(p,"recover_done");
            }
            return;
        }
        if (route==ReachRoute.HEART || node!=10+route.ordinal()*2 && node!=11+route.ordinal()*2) return;
        if ((wings(saved)&1<<route.ordinal())!=0) { say(p,"wing_done"); return; }
        if (!mark(p,route)) { say(p,"need_mark",Component.translatable(route.key("region")));return; }
        String latch="ArchiveLatch_"+route.id;
        if (node%2==0) {
            var c=saved.copy();c.putLong(latch,now);ReachState.update(p,c);
            p.sendSystemMessage(Component.translatable(route.key("archive_tip")));
            return;
        }
        if (!saved.contains(latch) || !readyForTiming(3600,saved.getLong(latch),now)
            || route==ReachRoute.REED && !readyForTiming(800,saved.getLong(latch),now)) {
            say(p,"expired");return;
        }
        if (route==ReachRoute.REED && !p.isShiftKeyDown()) { say(p,"low_valve");return; }
        if (route==ReachRoute.GLASS && !p.getMainHandItem().isEmpty()) { say(p,"empty_prism");return; }
        if (route==ReachRoute.FROST && (!p.getInventory().contains(new ItemStack(ModItems.MOLTEN_SHARD)) || now-saved.getLong(latch)<40)) {
            say(p,"cold_ink");return;
        }
        if (route==ReachRoute.IRON && (!p.isShiftKeyDown() || now-saved.getLong(latch)<60)) { say(p,"magnetic_vent");return; }
        var next=saved.copy();next.putInt("ArchiveWings",wings(saved)|(1<<route.ordinal()));next.remove(latch);
        ReachState.update(p,next);
        p.serverLevel().playSound(null,p.blockPosition(),com.hotsteel.registry.ModSounds.FORGE_RING,net.minecraft.sounds.SoundSource.BLOCKS,.7f,1+route.ordinal()*.11f);
        say(p,"added",Component.translatable(route.key("region")),Integer.bitCount(wings(next)));
    }

    private static void grant(ServerPlayer p,ItemStack stack) { if (!p.addItem(stack)) p.drop(stack,false); }
    public static void say(ServerPlayer p,String k,Object... args) {
        p.displayClientMessage(Component.translatable("archive.hotsteel."+k,args),true);
    }
}
