package com.hotsteel.content.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 「余烬瞬步挂坠」— reusable mobility relic. Right-clicking launches the bearer
 * forward in a blaze of embers, scorching nearby foes and granting brief
 * Slow Falling + Fire Resistance (3s cooldown).
 */
public class EmberDashCharmItem extends Item {

    private static final int COOLDOWN_TICKS = 60; // 3s
    private static final double DASH_SPEED = 1.45;

    public EmberDashCharmItem(Properties properties) {
        super(properties.rarity(Rarity.RARE).stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        Vec3 look = player.getLookAngle().normalize();
        Vec3 velocity = new Vec3(look.x * DASH_SPEED, Math.max(0.32, look.y * DASH_SPEED * 0.75 + 0.25), look.z * DASH_SPEED);
        player.setDeltaMovement(velocity);
        player.fallDistance = 0.0f;
        player.hurtMarked = true;

        if (!level.isClientSide && level instanceof ServerLevel server) {
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, false, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 45, 0, false, false, false));

            Vec3 origin = player.position().add(0.0, 0.8, 0.0);
            for (int i = 0; i < 6; i++) {
                Vec3 pt = origin.add(look.scale(i * 0.65));
                server.sendParticles(ParticleTypes.FLAME, pt.x, pt.y, pt.z, 5, 0.25, 0.25, 0.25, 0.03);
                if (i % 2 == 0) {
                    server.sendParticles(ParticleTypes.LAVA, pt.x, pt.y, pt.z, 2, 0.2, 0.2, 0.2, 0.0);
                }
            }
            AABB path = player.getBoundingBox().expandTowards(look.scale(4.5)).inflate(1.2);
            for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class, path)) {
                if (target == player || target.isAlliedTo(player)) {
                    continue;
                }
                target.hurt(player.damageSources().playerAttack(player), 4.0f);
                if (!target.fireImmune()) {
                    target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(), 80));
                }
            }
            server.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT,
                SoundSource.PLAYERS, 0.9f, 1.3f);
        }
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
