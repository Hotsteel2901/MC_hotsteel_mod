package com.hotsteel.content.item;

import com.hotsteel.registry.ModEffects;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

/**
 * 「熔火苹果」— upgraded molten delicacy forged around a Hot Steel Apple.
 * Grants 60s Super Fire Resistance, Regeneration II, Absorption II, and Strength I.
 */
public class MoltenAppleItem extends Item {

    public MoltenAppleItem(Properties properties) {
        super(properties.rarity(Rarity.EPIC));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide) {
            entity.addEffect(new MobEffectInstance(ModEffects.SUPER_FIRE_RESISTANCE, 1200, 0));
            entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 400, 1));
            entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 2400, 1));
            entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 0));
        }
        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
