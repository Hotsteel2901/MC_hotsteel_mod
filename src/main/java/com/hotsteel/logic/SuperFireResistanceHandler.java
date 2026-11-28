package com.hotsteel.logic;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.hotsteel.registry.ModBlocks;
import com.hotsteel.registry.ModEffects;
import com.hotsteel.registry.ModItems;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Drives the Hot Steel & Molten Steel armor set bonuses, Forge Blessing, and the
 * Super Fire Resistance potion.
 * <ul>
 *   <li><b>2+ pieces (Flame Ward):</b> immune to non-lava fire damage.</li>
 *   <li><b>4 pieces Hot Steel (Super Fire Resistance):</b> up to 60s of full fire/lava
 *       immunity + lava walking + water-like lava swimming.</li>
 *   <li><b>4 pieces Molten Steel (Molten Body):</b> permanent fire/lava immunity with no
 *       60s timeout, continuous healing in lava, and an expanded 5-block scorching aura.</li>
 *   <li><b>2+ pieces Molten Steel (Molten Thorns):</b> any melee attacker is ignited.</li>
 * </ul>
 */
public final class SuperFireResistanceHandler {

    private SuperFireResistanceHandler() {}

    private static final int MAX_TICKS = 1200; // 60 seconds for Hot Steel set
    private static final int MOLTEN_PIECES_FOR_THORNS = 2;
    private static final int MOLTEN_THORNS_TICKS = 100;
    private static final Map<UUID, Integer> TIMER = new HashMap<>();
    private static final Set<UUID> HAD_FULL_SET = new HashSet<>();
    private static final Set<UUID> HAD_TWO_SET = new HashSet<>();
    private static final Set<UUID> HAD_MOLTEN_SET = new HashSet<>();
    private static final Set<UUID> MANAGED = new HashSet<>();

    /** Client-safe check: driven by auto-synced beneficial effects. */
    public static boolean isActive(LivingEntity entity) {
        return entity.hasEffect(ModEffects.SUPER_FIRE_RESISTANCE)
            || entity.hasEffect(ModEffects.FORGE_BLESSING);
    }

    public static boolean isBodyTouchingLava(LivingEntity entity) {
        if (entity.isInLava()) {
            return true;
        }
        AABB box = entity.getBoundingBox();
        Level level = entity.level();
        int minX = Mth.floor(box.minX);
        int minY = Mth.floor(box.minY);
        int minZ = Mth.floor(box.minZ);
        int maxX = Mth.floor(box.maxX);
        int maxY = Mth.floor(box.maxY);
        int maxZ = Mth.floor(box.maxZ);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (level.getFluidState(pos.set(x, y, z)).is(FluidTags.LAVA)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static Integer lavaSurfaceY(LivingEntity entity) {
        AABB box = entity.getBoundingBox();
        Level level = entity.level();
        int top = Integer.MIN_VALUE;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = Mth.floor(box.minY); y <= Mth.floor(box.maxY); y++) {
            for (int x = Mth.floor(box.minX); x <= Mth.floor(box.maxX); x++) {
                for (int z = Mth.floor(box.minZ); z <= Mth.floor(box.maxZ); z++) {
                    if (level.getFluidState(pos.set(x, y, z)).is(FluidTags.LAVA)) {
                        top = Math.max(top, y);
                    }
                }
            }
        }
        return top == Integer.MIN_VALUE ? null : top;
    }

    public static void register() {
        ServerTickEvents.START_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                tick(player);
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID id = handler.getPlayer().getUUID();
            forget(id);
            MoltenPortalHelper.forget(id);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            TIMER.clear();
            HAD_FULL_SET.clear();
            HAD_TWO_SET.clear();
            HAD_MOLTEN_SET.clear();
            MANAGED.clear();
            MoltenPortalHelper.clearAll();
        });

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (!(entity instanceof ServerPlayer player)) {
                return true;
            }
            if (countMoltenPieces(player) >= MOLTEN_PIECES_FOR_THORNS
                && source.getDirectEntity() instanceof LivingEntity attacker
                && attacker != player
                && attacker.getRemainingFireTicks() < MOLTEN_THORNS_TICKS) {
                attacker.setRemainingFireTicks(MOLTEN_THORNS_TICKS);
            }
            if (source.is(DamageTypeTags.IS_FIRE)) {
                if (player.isBlocking()
                    && (player.getUseItem().is(ModItems.HOT_STEEL_SHIELD) || player.getUseItem().is(ModItems.MOLTEN_STEEL_SHIELD))) {
                    player.clearFire();
                    return false;
                }
                int pieces = countPieces(player);
                int moltenPieces = countMoltenPieces(player);
                boolean hasSuperEffect = isActive(player);
                // Full 4-piece Molten Steel grants permanent lava immunity (Molten Body).
                boolean fullSuper = hasSuperEffect
                    || moltenPieces >= 4
                    || (pieces >= 4 && TIMER.getOrDefault(player.getUUID(), 0) < MAX_TICKS);
                boolean flameWard = pieces >= 2 && !"lava".equals(source.type().msgId());
                if (fullSuper || flameWard) {
                    return false;
                }
            }
            return true;
        });
    }

    private static void forget(UUID id) {
        TIMER.remove(id);
        HAD_FULL_SET.remove(id);
        HAD_TWO_SET.remove(id);
        HAD_MOLTEN_SET.remove(id);
        MANAGED.remove(id);
    }

    private static void tick(ServerPlayer player) {
        UUID id = player.getUUID();
        int pieces = countPieces(player);
        int moltenPieces = countMoltenPieces(player);

        boolean hadTwo = HAD_TWO_SET.contains(id);
        if (pieces >= 2 && !hadTwo) {
            HAD_TWO_SET.add(id);
            player.displayClientMessage(
                Component.translatable("message.hotsteel.flame_ward_on").withStyle(ChatFormatting.GOLD),
                false);
            AdvancementHelper.award(player, "set_bonus_2", "wear_two_pieces");
        } else if (pieces < 2 && hadTwo) {
            HAD_TWO_SET.remove(id);
            player.displayClientMessage(
                Component.translatable("message.hotsteel.flame_ward_off").withStyle(ChatFormatting.RED),
                false);
        }

        boolean fullSet = pieces >= 4;
        boolean hadFull = HAD_FULL_SET.contains(id);
        if (fullSet && !hadFull) {
            HAD_FULL_SET.add(id);
            player.displayClientMessage(
                Component.translatable("message.hotsteel.super_fire_on").withStyle(ChatFormatting.GOLD),
                false);
            AdvancementHelper.award(player, "full_armor", "wear_full_set");
        } else if (!fullSet && hadFull) {
            HAD_FULL_SET.remove(id);
            player.displayClientMessage(
                Component.translatable("message.hotsteel.super_fire_off").withStyle(ChatFormatting.RED),
                false);
        }

        // Armor-driven Super Fire Resistance timer.
        // 4-piece Molten Steel has permanent Molten Body (no 60s expiry).
        boolean inLava = isBodyTouchingLava(player);
        boolean inFire = inLava || player.isOnFire();
        if (fullSet && inFire) {
            if (moltenPieces >= 4) {
                TIMER.remove(id);
                player.clearFire();
                MobEffectInstance existing = player.getEffect(ModEffects.SUPER_FIRE_RESISTANCE);
                boolean keepStrong = existing != null && existing.getAmplifier() >= 1;
                if (!keepStrong) {
                    boolean hadEffect = existing != null;
                    player.addEffect(new MobEffectInstance(ModEffects.SUPER_FIRE_RESISTANCE,
                        60, 0, true, false, true));
                    if (!hadEffect) {
                        MANAGED.add(id);
                    }
                }
            } else {
                int elapsed = TIMER.getOrDefault(id, 0) + 1;
                TIMER.put(id, elapsed);
                if (elapsed <= MAX_TICKS) {
                    player.clearFire();
                    int remaining = MAX_TICKS - elapsed + 1;
                    MobEffectInstance existing = player.getEffect(ModEffects.SUPER_FIRE_RESISTANCE);
                    boolean keepStrong = existing != null && existing.getAmplifier() >= 1;
                    if (!keepStrong) {
                        boolean hadEffect = existing != null;
                        player.addEffect(new MobEffectInstance(ModEffects.SUPER_FIRE_RESISTANCE,
                            remaining, 0, true, false, true));
                        if (!hadEffect) {
                            MANAGED.add(id);
                        }
                    }
                } else if (MANAGED.remove(id)) {
                    player.removeEffect(ModEffects.SUPER_FIRE_RESISTANCE);
                }
            }
        } else {
            TIMER.remove(id);
            if (MANAGED.remove(id)) {
                if (player.hasEffect(ModEffects.SUPER_FIRE_RESISTANCE)) {
                    player.removeEffect(ModEffects.SUPER_FIRE_RESISTANCE);
                }
            }
        }

        // Lava speed boost driven by Super Fire Resistance OR Forge Blessing.
        if (inLava && isActive(player)) {
            MobEffectInstance superEffect = player.getEffect(ModEffects.SUPER_FIRE_RESISTANCE);
            int amp = superEffect != null ? superEffect.getAmplifier() : 0;
            player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE,
                20, 1 + amp, false, false, false));
        }

        // Lava Walker: full set + boots lets the player walk ON the lava surface.
        if (fullSet && isActive(player) && inLava
            && (player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.HOT_STEEL_BOOTS)
                || player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.MOLTEN_STEEL_BOOTS))) {
            Integer top = lavaSurfaceY(player);
            if (top != null) {
                double surface = top + 1.0;
                boolean headAboveSurface = player.getY() + player.getBbHeight() - 0.3 > surface;
                if (headAboveSurface) {
                    if (player.getDeltaMovement().y < 0) {
                        player.setDeltaMovement(player.getDeltaMovement().x, 0.0, player.getDeltaMovement().z);
                    }
                    if (player.getY() <= surface) {
                        player.setOnGround(true);
                    }
                }
            }
        }

        // Molten Aura: scorches nearby non-allied mobs while in lava.
        if (fullSet && isActive(player) && inLava) {
            AABB aura = player.getBoundingBox().inflate(moltenPieces >= 4 ? 5.0 : 3.0);
            for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, aura)) {
                if (target != player && !target.fireImmune() && !target.isAlliedTo(player)) {
                    target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(), 40));
                }
            }
        }

        // 熔铸之躯: full Molten-forged plating announces on equip and mends the wearer in lava.
        if (moltenPieces >= 4) {
            if (!HAD_MOLTEN_SET.contains(id)) {
                HAD_MOLTEN_SET.add(id);
                player.displayClientMessage(
                    Component.translatable("message.hotsteel.molten_body_on").withStyle(ChatFormatting.GOLD),
                    false);
            }
            if (inLava && player.tickCount % 20 == 0 && player.getHealth() < player.getMaxHealth()) {
                player.heal(1.0f);
            }
        } else if (HAD_MOLTEN_SET.remove(id)) {
            player.displayClientMessage(
                Component.translatable("message.hotsteel.molten_body_off").withStyle(ChatFormatting.RED),
                false);
        }

        // Warm Hearth: standing near a Hot Steel / Molten Steel Block grants passive Fire Resistance.
        if (player.tickCount % 20 == 0 && nearHotSteelBlock(player)
            && !player.hasEffect(MobEffects.FIRE_RESISTANCE)) {
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE,
                100, 0, false, false, false));
        }
    }

    private static boolean nearHotSteelBlock(Player player) {
        Level level = player.level();
        BlockPos center = player.blockPosition();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    BlockState state = level.getBlockState(
                        pos.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz));
                    if (state.is(ModBlocks.HOT_STEEL_BLOCK) || state.is(ModBlocks.MOLTEN_STEEL_BLOCK)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean isSetPiece(ItemStack stack, EquipmentSlot slot) {
        Item item = stack.getItem();
        return switch (slot) {
            case HEAD -> item == ModItems.HOT_STEEL_HELMET || item == ModItems.MOLTEN_STEEL_HELMET;
            case CHEST -> item == ModItems.HOT_STEEL_CHESTPLATE || item == ModItems.MOLTEN_STEEL_CHESTPLATE;
            case LEGS -> item == ModItems.HOT_STEEL_LEGGINGS || item == ModItems.MOLTEN_STEEL_LEGGINGS;
            case FEET -> item == ModItems.HOT_STEEL_BOOTS || item == ModItems.MOLTEN_STEEL_BOOTS;
            default -> false;
        };
    }

    private static boolean isMoltenPiece(ItemStack stack, EquipmentSlot slot) {
        Item item = stack.getItem();
        return switch (slot) {
            case HEAD -> item == ModItems.MOLTEN_STEEL_HELMET;
            case CHEST -> item == ModItems.MOLTEN_STEEL_CHESTPLATE;
            case LEGS -> item == ModItems.MOLTEN_STEEL_LEGGINGS;
            case FEET -> item == ModItems.MOLTEN_STEEL_BOOTS;
            default -> false;
        };
    }

    public static int countPieces(Player player) {
        int count = 0;
        if (isSetPiece(player.getItemBySlot(EquipmentSlot.HEAD), EquipmentSlot.HEAD)) count++;
        if (isSetPiece(player.getItemBySlot(EquipmentSlot.CHEST), EquipmentSlot.CHEST)) count++;
        if (isSetPiece(player.getItemBySlot(EquipmentSlot.LEGS), EquipmentSlot.LEGS)) count++;
        if (isSetPiece(player.getItemBySlot(EquipmentSlot.FEET), EquipmentSlot.FEET)) count++;
        return count;
    }

    public static int countMoltenPieces(Player player) {
        int count = 0;
        if (isMoltenPiece(player.getItemBySlot(EquipmentSlot.HEAD), EquipmentSlot.HEAD)) count++;
        if (isMoltenPiece(player.getItemBySlot(EquipmentSlot.CHEST), EquipmentSlot.CHEST)) count++;
        if (isMoltenPiece(player.getItemBySlot(EquipmentSlot.LEGS), EquipmentSlot.LEGS)) count++;
        if (isMoltenPiece(player.getItemBySlot(EquipmentSlot.FEET), EquipmentSlot.FEET)) count++;
        return count;
    }
}
