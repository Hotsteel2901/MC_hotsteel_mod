package com.hotsteel.content.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * 「熔铸大弓」— endgame molten longbow. Arrows hit +3.0 harder and trigger a
 * fiery burst on impact (handled in {@code HotSteelRangedHandler}).
 */
public class MoltenSteelBowItem extends BowItem {

    public MoltenSteelBowItem(Properties properties) {
        super(properties);
    }

    @Override
    protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon,
                                          ItemStack ammo, boolean crit) {
        ArrowItem arrowItem = ammo.getItem() instanceof ArrowItem ai ? ai : (ArrowItem) Items.ARROW;
        AbstractArrow arrow = arrowItem.createArrow(level, ammo, shooter, weapon);
        if (crit) {
            arrow.setCritArrow(true);
        }
        arrow.setBaseDamage(arrow.getBaseDamage() + 3.0);
        return arrow;
    }
    @Override
    public boolean isValidRepairItem(net.minecraft.world.item.ItemStack stack, net.minecraft.world.item.ItemStack material) {
        return material.is(com.hotsteel.registry.ModItems.MOLTEN_STEEL_INGOT);
    }
}
