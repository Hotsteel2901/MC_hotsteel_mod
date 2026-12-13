package com.hotsteel.frontier;

import com.hotsteel.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Ephemeral checkpoint order and permanent discoveries are both owned by one player. */
public final class ReachFieldSurvey {
    private ReachFieldSurvey() {}
    public static final int ALL=7;
    public static String regionKey(ReachRoute r) { return "Visited_"+r.id; }
    public static boolean finished(CompoundTag book, ReachRoute r) {
        return (book.getInt("FieldSeals")&(1<<r.ordinal()))!=0;
    }
    public static void sight(ServerPlayer p, ReachRoute route, BlockPos point) {
        var journal=ReachState.progress(p);
        if (journal.contains(regionKey(route))) return;
        var visit=journal.copy();
        visit.putLong(regionKey(route),point.asLong());
        ReachState.update(p,visit);
        ReachTravel.say(p,"field_visited",Component.translatable(route.key("region")));
    }
    public static int checkpoint(CompoundTag book, ReachRoute route, long site, long now) {
        if (!book.getString("FieldRoute").equals(route.id) || book.getLong("FieldSite")!=site ||
            !(book.getLong("FieldUntil")>now)) return 0;
        return book.getInt("FieldStage");
    }
    public static void contact(ServerPlayer p, ReachRoute r, BlockPos pos, int node) {
        if (!ReachExpedition.hasSite(r)) return;
        sight(p,r,pos);
        var s=ReachState.progress(p);
        long now=p.serverLevel().getGameTime(), key=ReachExpedition.siteAt(pos);
        var next=s.copy();
        if (node==5) {
            next.putString("FieldRoute",r.id);
            next.putLong("FieldSite",key);
            next.putLong("FieldUntil",now+4800L);
            next.putInt("FieldStage",5);
            next.putLong("FieldKnown_"+r.id,pos.asLong());
            ReachState.update(p,next);
            ReachTravel.say(p,"field_started",Component.translatable(r.key("field")));
            p.sendSystemMessage(Component.translatable(r.key("field_tip")));
            return;
        }
        if (checkpoint(s,r,key,now)!=node-1) {
            ReachTravel.say(p,"field_wrong");
            return;
        }
        if (node==6 && r==ReachRoute.REED && !p.isShiftKeyDown()) { ReachTravel.say(p,"field_reed"); return; }
        if (node==7 && r==ReachRoute.GLASS && !p.getMainHandItem().isEmpty()) { ReachTravel.say(p,"field_glass"); return; }
        if (node==6 && r==ReachRoute.FROST && !p.getInventory().contains(new ItemStack(ModItems.MOLTEN_SHARD))) {
            ReachTravel.say(p,"field_frost"); return;
        }
        if (node<ReachExpedition.RESOLVE) {
            next.putInt("FieldStage",node);
            ReachState.update(p,next);
            ReachTravel.say(p,"field_stage",node-5);
            return;
        }
        next.remove("FieldStage"); next.remove("FieldRoute");
        boolean first=!finished(s,r);
        if (first) next.putInt("FieldSeals",s.getInt("FieldSeals")|(1<<r.ordinal()));
        ReachState.update(p,next);
        if (first) grant(p,new ItemStack(switch(r) {
            case REED -> Items.COPPER_INGOT; case GLASS -> Items.AMETHYST_SHARD; default -> ModItems.MOLTEN_SHARD;
        },5));
        if (first && (next.getInt("FieldSeals")&ALL)==ALL) ReachTravel.say(p,"field_perk");
        else ReachTravel.say(p,first?"field_end":"field_done");
    }
    static void grant(ServerPlayer p,ItemStack item) {
        if (!p.addItem(item)) p.drop(item,false);
    }
}
