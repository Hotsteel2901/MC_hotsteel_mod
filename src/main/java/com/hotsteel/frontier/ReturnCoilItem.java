package com.hotsteel.frontier;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class ReturnCoilItem extends Item {
    public ReturnCoilItem() { super(new Properties().fireResistant()); }

    @Override public InteractionResultHolder<ItemStack> use(Level level,Player user,InteractionHand hand) {
        ItemStack held=user.getItemInHand(hand);
        if (!(user instanceof ServerPlayer p)) return InteractionResultHolder.success(held);
        if (!ReachTravel.returnHome(p)) {
            ReachTravel.say(p,"return_denied");
            return InteractionResultHolder.fail(held);
        }
        if (!p.getAbilities().instabuild) held.shrink(1);
        p.getCooldowns().addCooldown(this,120);
        return InteractionResultHolder.success(held);
    }
}
