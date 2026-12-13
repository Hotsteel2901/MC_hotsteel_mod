package com.hotsteel.content.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import com.hotsteel.registry.ModSounds;
import net.minecraft.sounds.SoundSource;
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
 * 「熔铸战锤」— endgame molten warhammer. Unleashes a 3.5-block volcanic
 * shockwave on every landed hit, launching and igniting surrounding enemies.
 */
public class MoltenSteelMaceItem extends MaceItem {

    private static final double SHOCK_RADIUS = 3.5;
    private static final float SHOCK_DAMAGE = 6.0f;
    private static final double SHOCK_PUSH = 0.85;
    private static final int SHOCK_FIRE_TICKS = 100;

    public MoltenSteelMaceItem(Properties properties) {
        super(properties);
    }

    public static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE,
                new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 10.0, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ATTACK_SPEED,
                new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.9, AttributeModifier.Operation.ADD_VALUE),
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
            server.sendParticles(ParticleTypes.LAVA,
                target.getX(), target.getY() + 0.3, target.getZ(), 14, 1.0, 0.2, 1.0, 0.0);
            server.sendParticles(ParticleTypes.FLAME,
                target.getX(), target.getY() + 0.3, target.getZ(), 22, 1.2, 0.3, 1.2, 0.05);
            server.playSound(null, target.blockPosition(), ModSounds.BOSS_CLAW,
                SoundSource.PLAYERS, 0.8f, 0.7f);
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
            if (!bystander.fireImmune()) {
                bystander.setRemainingFireTicks(Math.max(bystander.getRemainingFireTicks(), SHOCK_FIRE_TICKS));
            }
            Vec3 push = bystander.position().subtract(attacker.position());
            Vec3 flat = new Vec3(push.x, 0.0, push.z);
            if (flat.lengthSqr() > 1.0E-4) {
                flat = flat.normalize().scale(SHOCK_PUSH);
                bystander.push(flat.x, 0.42, flat.z);
                bystander.hurtMarked = true;
            }
        }
        return hit;
    }
    @Override
    public boolean isValidRepairItem(net.minecraft.world.item.ItemStack stack, net.minecraft.world.item.ItemStack material) {
        return material.is(com.hotsteel.registry.ModItems.MOLTEN_STEEL_INGOT);
    }
}
