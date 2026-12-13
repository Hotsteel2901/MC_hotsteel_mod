package com.hotsteel.content.item;

import com.hotsteel.registry.ModDimensions;
import com.hotsteel.registry.ModItems;
import com.hotsteel.registry.ModSounds;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

/** Post-Forgeborn survey utility; only affects its user and never edits terrain. */
public final class ConcordRelayItem extends Item {
    public ConcordRelayItem(Properties properties) {
        super(properties.stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack relay=player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(relay);
        if (!level.dimension().equals(ModDimensions.MOLTEN_REALM)) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.hotsteel.relay_realm"),true);
            return InteractionResultHolder.fail(relay);
        }
        if (!(level instanceof ServerLevel server)) return InteractionResultHolder.success(relay);
        String biome=level.getBiome(player.blockPosition()).unwrapKey().map(k -> k.location().toString()).orElse("");
        String mode=switch (biome) {
            case "hotsteel:slag_wastes" -> "slag";
            case "hotsteel:emberwood" -> "ember";
            case "hotsteel:obsidian_sea" -> "sea";
            default -> "";
        };
        if (mode.isEmpty()) return InteractionResultHolder.fail(relay);
        ItemStack fuel=player.getInventory().items.stream().filter(s -> s.is(ModItems.MOLTEN_SHARD)).findFirst()
            .orElseGet(() -> player.getOffhandItem());
        if (!player.getAbilities().instabuild && !fuel.is(ModItems.MOLTEN_SHARD)) {
            player.displayClientMessage(Component.translatable("message.hotsteel.relay_fuel"),true);
            return InteractionResultHolder.fail(relay);
        }
        if (!player.getAbilities().instabuild) fuel.shrink(1);
        switch (mode) {
            case "slag" -> { effect(player,MobEffects.DIG_SPEED,1); effect(player,MobEffects.DAMAGE_RESISTANCE,0); }
            case "ember" -> { effect(player,MobEffects.JUMP,0); effect(player,MobEffects.NIGHT_VISION,0); }
            case "sea" -> { effect(player,MobEffects.FIRE_RESISTANCE,0); effect(player,MobEffects.SLOW_FALLING,0); }
            default -> throw new IllegalStateException(mode);
        }
        player.getCooldowns().addCooldown(this,900);
        server.playSound(null,player.blockPosition(),ModSounds.FORGE_LEGACY,SoundSource.PLAYERS,.7f,1f);
        server.sendParticles(ParticleTypes.END_ROD,player.getX(),player.getY()+1,player.getZ(),18,.4,.55,.4,.01);
        player.displayClientMessage(Component.translatable("message.hotsteel.relay_"+mode),true);
        return InteractionResultHolder.success(relay);
    }

    private static void effect(Player player, Holder<MobEffect> effect, int amplifier) {
        player.addEffect(new MobEffectInstance(effect,600,amplifier,false,true));
    }
}
