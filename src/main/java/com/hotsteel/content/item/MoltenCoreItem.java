package com.hotsteel.content.item;

import com.hotsteel.logic.AdvancementHelper;
import com.hotsteel.logic.AutoSmeltHelper;
import com.hotsteel.registry.ModEffects;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Molten Core: right-click to instantly smelt every smeltable ore/raw metal in
 * your inventory and gain 20s of Super Fire Resistance. Refuses to consume
 * itself if there is nothing smeltable, preventing accidental loss near an altar.
 */
public class MoltenCoreItem extends Item {

    public MoltenCoreItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide) {
            int smelted = smeltInventory(player);
            if (smelted <= 0) {
                player.displayClientMessage(
                    Component.translatable("message.hotsteel.molten_core_empty")
                        .withStyle(ChatFormatting.YELLOW), true);
                return InteractionResultHolder.fail(stack);
            }
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            player.getCooldowns().addCooldown(this, 20);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.PLAYERS, 0.9f, 0.8f);
            if (level instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.LAVA,
                    player.getX(), player.getY() + 1.0, player.getZ(),
                    40, 0.5, 0.5, 0.5, 0.0);
            }
            player.addEffect(new MobEffectInstance(ModEffects.SUPER_FIRE_RESISTANCE, 400, 0));
            player.displayClientMessage(
                Component.translatable("message.hotsteel.molten_core_smelted", smelted)
                    .withStyle(ChatFormatting.GOLD), true);
            if (player instanceof ServerPlayer sp) {
                AdvancementHelper.award(sp, "molten_core_use", "use_molten_core");
            }
        }
        return InteractionResultHolder.success(stack);
    }

    private int smeltInventory(Player player) {
        int smelted = 0;
        var slots = player.getInventory().items;
        for (int i = 0; i < slots.size(); i++) {
            ItemStack slot = slots.get(i);
            if (slot.isEmpty()) {
                continue;
            }
            Item result = AutoSmeltHelper.SMELT_MAP.get(slot.getItem());
            if (result == null) {
                continue;
            }
            slots.set(i, new ItemStack(result, slot.getCount()));
            smelted += slot.getCount();
        }
        return smelted;
    }
}
