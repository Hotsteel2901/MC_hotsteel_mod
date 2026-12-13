package com.hotsteel.content.item;

import net.minecraft.world.item.FishingRodItem;

/** Hot Steel fishing rod: durable, and any fish it catches are auto-cooked
 *  (see the FishingHook mixin). */
public class HotSteelFishingRodItem extends FishingRodItem {

    public HotSteelFishingRodItem(Properties properties) {
        super(properties);
    }
    @Override
    public boolean isValidRepairItem(net.minecraft.world.item.ItemStack stack, net.minecraft.world.item.ItemStack material) {
        return material.is(com.hotsteel.registry.ModItems.HOT_STEEL_INGOT);
    }
}
