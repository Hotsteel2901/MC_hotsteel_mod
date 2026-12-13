package com.hotsteel.content.item;

import net.minecraft.world.item.ShieldItem;

/**
 * 「熔铸巨盾」— endgame fortress shield. Blocking triggers an expanded fiery
 * shockwave and grants Fire Resistance + Absorption (see LivingEntityMixin).
 */
public class MoltenSteelShieldItem extends ShieldItem {

    public MoltenSteelShieldItem(Properties properties) {
        super(properties);
    }
    @Override
    public boolean isValidRepairItem(net.minecraft.world.item.ItemStack stack, net.minecraft.world.item.ItemStack material) {
        return material.is(com.hotsteel.registry.ModItems.MOLTEN_STEEL_INGOT);
    }
}
