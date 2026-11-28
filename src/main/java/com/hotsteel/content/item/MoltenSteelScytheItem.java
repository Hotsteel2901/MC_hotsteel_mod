package com.hotsteel.content.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.phys.AABB;

/**
 * 「熔铸战镰」— heavy sweeping weapon that scorches enemies around the target
 * and drains dying heat on kill to heal its wielder.
 */
public class MoltenSteelScytheItem extends SwordItem {

    private static final float SWEEP_DAMAGE = 6.0f;
    private static final double SWEEP_RADIUS = 2.0;
    private static final int SWEEP_FIRE_TICKS = 80;
    private static final float KILL_HEAL = 2.0f;

    public MoltenSteelScytheItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        if (attacker.level().isClientSide) {
            return result;
        }
        if (attacker.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.SWEEP_ATTACK,
                target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                1, 0.0, 0.0, 0.0, 0.0);
            server.sendParticles(ParticleTypes.FLAME,
                target.getX(), target.getY() + 0.5, target.getZ(),
                12, 0.9, 0.3, 0.9, 0.03);
        }
        AABB box = target.getBoundingBox().inflate(SWEEP_RADIUS);
        for (LivingEntity bystander : attacker.level().getEntitiesOfClass(LivingEntity.class, box)) {
            if (bystander == attacker || bystander == target || bystander.isAlliedTo(attacker)) {
                continue;
            }
            if (attacker instanceof Player player) {
                bystander.hurt(attacker.damageSources().playerAttack(player), SWEEP_DAMAGE);
            } else {
                bystander.hurt(attacker.damageSources().mobAttack(attacker), SWEEP_DAMAGE);
            }
            if (!bystander.fireImmune()) {
                bystander.setRemainingFireTicks(
                    Math.max(bystander.getRemainingFireTicks(), SWEEP_FIRE_TICKS));
            }
        }
        if (target.isDeadOrDying() && attacker.getHealth() < attacker.getMaxHealth()) {
            attacker.heal(KILL_HEAL);
            if (attacker.level() instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.HEART,
                    attacker.getX(), attacker.getY() + attacker.getBbHeight() + 0.2, attacker.getZ(),
                    2, 0.25, 0.1, 0.25, 0.0);
            }
        }
        return result;
    }
}
