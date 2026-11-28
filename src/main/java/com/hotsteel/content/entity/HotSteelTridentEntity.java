package com.hotsteel.content.entity;

import com.hotsteel.registry.ModEntities;
import com.hotsteel.registry.ModItems;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Thrown Hot Steel trident: high impact damage, ignites targets on hit, and drops to pick up. */
public class HotSteelTridentEntity extends AbstractArrow {

    private static final int IGNITE_TICKS = 100;

    public HotSteelTridentEntity(EntityType<? extends HotSteelTridentEntity> type, Level level) {
        super(type, level);
    }

    public HotSteelTridentEntity(Level level, LivingEntity shooter, ItemStack stack) {
        super(ModEntities.HOT_STEEL_TRIDENT, shooter, level, stack.copy(), null);
        this.setBaseDamage(9.0);
        this.pickup = Pickup.ALLOWED;
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ModItems.HOT_STEEL_TRIDENT);
    }

    @Override
    protected void doPostHurtEffects(LivingEntity target) {
        super.doPostHurtEffects(target);
        if (!this.level().isClientSide()) {
            if (!target.fireImmune()) {
                target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(), IGNITE_TICKS));
            }
            if (this.level() instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.FLAME,
                    target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                    14, 0.3, 0.4, 0.3, 0.04);
            }
        }
    }

    public boolean isFoil() {
        return false;
    }
}
