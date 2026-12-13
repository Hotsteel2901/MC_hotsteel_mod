package com.hotsteel.frontier;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Shows a cartographic, per-player map of visited country rather than revealing virgin targets. */
public final class FieldFolioItem extends Item {
    public FieldFolioItem() { super(new Properties().stacksTo(1).fireResistant()); }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack=player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer p)) return InteractionResultHolder.success(stack);
        if (p.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);
        p.getCooldowns().addCooldown(this,30);
        if (ReachTravel.inReach(p.serverLevel())) {
            var current=ReachRoute.at(p.serverLevel(),p.blockPosition());
            if (current!=null) ReachFieldSurvey.sight(p,current,p.blockPosition());
        }
        var book=ReachState.progress(p);
        p.sendSystemMessage(Component.translatable("reach.hotsteel.field_title"));
        for (ReachRoute r:ReachRoute.values()) {
            if (!book.contains(ReachFieldSurvey.regionKey(r))) {
                p.sendSystemMessage(Component.translatable("reach.hotsteel.field_unknown"));
                continue;
            }
            var point=BlockPos.of(book.getLong(ReachFieldSurvey.regionKey(r)));
            boolean known=book.contains("FieldKnown_"+r.id);
            var target=known?BlockPos.of(book.getLong("FieldKnown_"+r.id)):point;
            p.sendSystemMessage(Component.translatable("reach.hotsteel.field_entry",
                Component.translatable(r.key("region")),target.getX(),target.getZ(),
                Component.translatable(ReachFieldSurvey.finished(book,r)?"reach.hotsteel.field_inked":
                    known?"reach.hotsteel.field_charted":"reach.hotsteel.field_seen")));
        }
        if ((book.getInt("FieldSeals")&ReachFieldSurvey.ALL)==ReachFieldSurvey.ALL) {
            p.sendSystemMessage(Component.translatable("reach.hotsteel.field_perk"));
        }
        return InteractionResultHolder.success(stack);
    }
}
