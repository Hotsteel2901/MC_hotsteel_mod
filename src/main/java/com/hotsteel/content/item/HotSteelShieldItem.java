package com.hotsteel.content.item;

import net.minecraft.world.item.ShieldItem;

/** Hot Steel shield: higher durability, fireproof. */
public class HotSteelShieldItem extends ShieldItem {
    public HotSteelShieldItem(Properties properties) {
        super(properties);
    }
    @Override
    public boolean isValidRepairItem(net.minecraft.world.item.ItemStack stack, net.minecraft.world.item.ItemStack material) {
        return material.is(com.hotsteel.registry.ModItems.HOT_STEEL_INGOT);
    }
}
