package com.hotsteel.mixin;

import com.hotsteel.logic.SuperFireResistanceHandler;
import com.hotsteel.registry.ModItems;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    /** Fire ticks applied to a target hit by a Hot Steel / Molten melee weapon (4s). */
    @Unique
    private static final int IGNITE_TICKS = 80;

    /** Lazy check (no static ModItems reference in LivingEntity's class initializer). */
    @Unique
    private static boolean hotsteel$isHotMelee(Item item) {
        return item == ModItems.HOT_STEEL_SWORD
            || item == ModItems.HOT_STEEL_KNIFE
            || item == ModItems.HOT_STEEL_AXE
            || item == ModItems.HOT_STEEL_MACE
            || item == ModItems.HOT_STEEL_TRIDENT
            || item == ModItems.HOT_STEEL_PAXEL
            || item == ModItems.HOT_STEEL_SICKLE
            || item == ModItems.MOLTEN_STEEL_SWORD
            || item == ModItems.MOLTEN_STEEL_SCYTHE
            || item == ModItems.MOLTEN_STEEL_AXE
            || item == ModItems.MOLTEN_STEEL_PAXEL
            || item == ModItems.MOLTEN_STEEL_MACE;
    }

    @Redirect(
        method = "travel",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isInWater()Z"))
    private boolean hotsteel$lavaAsWater(LivingEntity self) {
        if (self instanceof Player
            && SuperFireResistanceHandler.isActive(self)
            && SuperFireResistanceHandler.isBodyTouchingLava(self)) {
            return true;
        }
        return self.isInWater();
    }

    @Inject(method = "hurt", at = @At("TAIL"))
    private void hotsteel$igniteOnHotSteelHit(DamageSource source, float amount,
                                              CallbackInfoReturnable<Boolean> cir) {
        if (!Boolean.TRUE.equals(cir.getReturnValue())) {
            return;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide()
            || !source.is(DamageTypeTags.IS_PLAYER_ATTACK)
            || !(source.getDirectEntity() instanceof Player attacker)
            || !hotsteel$isHotMelee(attacker.getMainHandItem().getItem())
            || self == attacker) {
            return;
        }
        self.setRemainingFireTicks(Math.max(self.getRemainingFireTicks(), IGNITE_TICKS));
    }

    @Inject(method = "hurt", at = @At("TAIL"))
    private void hotsteel$igniteOnChestplateHit(DamageSource source, float amount,
                                                CallbackInfoReturnable<Boolean> cir) {
        if (!Boolean.TRUE.equals(cir.getReturnValue())) {
            return;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide()
            || !self.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.HOT_STEEL_CHESTPLATE)) {
            return;
        }
        if (source.getDirectEntity() instanceof LivingEntity attacker && attacker != self) {
            attacker.setRemainingFireTicks(Math.max(attacker.getRemainingFireTicks(), IGNITE_TICKS));
        }
    }

    @Inject(method = "blockUsingShield", at = @At("TAIL"))
    private void hotsteel$shieldWard(LivingEntity attacker, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        boolean hotShield = self.getUseItem().is(ModItems.HOT_STEEL_SHIELD);
        boolean moltenShield = self.getUseItem().is(ModItems.MOLTEN_STEEL_SHIELD);
        if (self.level().isClientSide() || (!hotShield && !moltenShield)) {
            return;
        }
        attacker.setRemainingFireTicks(Math.max(attacker.getRemainingFireTicks(), moltenShield ? 120 : IGNITE_TICKS));
        Vec3 push = attacker.position().subtract(self.position());
        Vec3 flat = new Vec3(push.x, 0.0, push.z);
        if (flat.lengthSqr() > 1.0E-4) {
            flat = flat.normalize().scale(moltenShield ? 1.25 : 0.9);
            attacker.push(flat.x, moltenShield ? 0.45 : 0.36, flat.z);
            attacker.hurtMarked = true;
        }
        self.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, moltenShield ? 100 : 60, 0, false, false, false));
        if (moltenShield) {
            self.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 0, false, false, true));
        }
    }
}
