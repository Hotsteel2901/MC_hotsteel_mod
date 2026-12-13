package com.hotsteel.content.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 「热钢战锤」— keeps the vanilla mace's high-fall smash and adds a fiery
 * ground-breaker shockwave that bruises and shoves nearby enemies.
 */
public class HotSteelMaceItem extends MaceItem {

    private static final double SHOCK_RADIUS = 2.5;
    private static final float SHOCK_DAMAGE = 4.0f;
    private static final double SHOCK_PUSH = 0.6;

    public HotSteelMaceItem(Properties properties) {
        super(properties);
    }

    public static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE,
                new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 8.0, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ATTACK_SPEED,
                new AttributeModifier(BASE_ATTACK_SPEED_ID, -3.0, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND)
            .build();
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean hit = super.hurtEnemy(stack, target, attacker);
        if (!hit || attacker.level().isClientSide) {
            return hit;
        }
        if (attacker.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.FLAME,
                target.getX(), target.getY() + 0.3, target.getZ(), 14, 0.8, 0.2, 0.8, 0.04);
            server.sendParticles(ParticleTypes.CLOUD,
                target.getX(), target.getY() + 0.2, target.getZ(), 8, 0.7, 0.1, 0.7, 0.02);
        }
        AABB shock = target.getBoundingBox().inflate(SHOCK_RADIUS);
        for (LivingEntity bystander : attacker.level().getEntitiesOfClass(LivingEntity.class, shock)) {
            if (bystander == attacker || bystander == target || bystander.isAlliedTo(attacker)) {
                continue;
            }
            if (attacker instanceof Player player) {
                bystander.hurt(attacker.damageSources().playerAttack(player), SHOCK_DAMAGE);
            } else {
                bystander.hurt(attacker.damageSources().mobAttack(attacker), SHOCK_DAMAGE);
            }
            Vec3 push = bystander.position().subtract(attacker.position());
            Vec3 flat = new Vec3(push.x, 0.0, push.z);
            if (flat.lengthSqr() > 1.0E-4) {
                flat = flat.normalize().scale(SHOCK_PUSH);
                bystander.push(flat.x, 0.3, flat.z);
                bystander.hurtMarked = true;
            }
        }
        return hit;
    }
    @Override
    public boolean isValidRepairItem(net.minecraft.world.item.ItemStack stack, net.minecraft.world.item.ItemStack material) {
        return material.is(com.hotsteel.registry.ModItems.HOT_STEEL_INGOT);
    }
}
