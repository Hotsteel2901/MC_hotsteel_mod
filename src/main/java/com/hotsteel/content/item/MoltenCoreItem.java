package com.hotsteel.content.item;

import com.hotsteel.logic.AdvancementHelper;
import com.hotsteel.logic.AutoSmeltHelper;
import com.hotsteel.registry.ModEffects;

import net.minecraft.core.particles.ParticleTypes;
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
 * Molten Core: the blazing heart of a Fire Wraith. Right-click to consume it
 * and instantly smelt every smeltable item in your inventory (using the real
 * furnace recipe map — no furnace needed), while gaining a short burst of
 * Super Fire Resistance.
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
            int smelted = smeltInventory(level, player);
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
            if (player instanceof ServerPlayer sp) {
                AdvancementHelper.award(sp, "molten_core_use", "use_molten_core");
            }
        }
        return InteractionResultHolder.success(stack);
    }

    /**
     * Smelts only the curated ore/raw-material map in the player's main inventory.
     * Using every smelting recipe also converted enchanted iron/gold gear, food,
     * logs and sand — destroying items the player never meant to feed the core.
     */
    private int smeltInventory(Level level, Player player) {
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
