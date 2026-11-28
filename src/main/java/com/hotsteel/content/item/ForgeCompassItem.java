package com.hotsteel.content.item;

import com.hotsteel.registry.ModBlocks;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * 「熔炉罗盘」— exploration compass for the Molten Realm and beyond.
 * Right-clicking scans within 40 blocks (prioritizing Molten Altars, then
 * Molten Portals, then Molten Shard Ore) and emits a golden flame trail
 * pointing straight toward the nearest find.
 */
public class ForgeCompassItem extends Item {

    private static final int RADIUS_XZ = 36;
    private static final int RADIUS_Y = 20;
    private static final int COOLDOWN_TICKS = 40;

    public ForgeCompassItem(Properties properties) {
        super(properties.rarity(Rarity.UNCOMMON).stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide && level instanceof ServerLevel server) {
            BlockPos origin = player.blockPosition();
            BlockPos altar = null;
            double altarDist = Double.MAX_VALUE;
            BlockPos portal = null;
            double portalDist = Double.MAX_VALUE;
            BlockPos ore = null;
            double oreDist = Double.MAX_VALUE;

            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            for (int dy = -RADIUS_Y; dy <= RADIUS_Y; dy++) {
                int y = origin.getY() + dy;
                if (y < level.getMinBuildHeight() || y >= level.getMaxBuildHeight()) {
                    continue;
                }
                for (int dx = -RADIUS_XZ; dx <= RADIUS_XZ; dx++) {
                    for (int dz = -RADIUS_XZ; dz <= RADIUS_XZ; dz++) {
                        pos.set(origin.getX() + dx, y, origin.getZ() + dz);
                        BlockState state = level.getBlockState(pos);
                        Block b = state.getBlock();
                        if (b == ModBlocks.MOLTEN_ALTAR) {
                            double d = pos.distSqr(origin);
                            if (d < altarDist) { altarDist = d; altar = pos.immutable(); }
                        } else if (b == ModBlocks.MOLTEN_PORTAL) {
                            double d = pos.distSqr(origin);
                            if (d < portalDist) { portalDist = d; portal = pos.immutable(); }
                        } else if (b == ModBlocks.MOLTEN_SHARD_ORE) {
                            double d = pos.distSqr(origin);
                            if (d < oreDist) { oreDist = d; ore = pos.immutable(); }
                        }
                    }
                }
            }

            BlockPos found = null;
            String labelKey = null;
            if (altar != null) {
                found = altar;
                labelKey = "block.hotsteel.molten_altar";
            } else if (portal != null) {
                found = portal;
                labelKey = "block.hotsteel.molten_portal";
            } else if (ore != null) {
                found = ore;
                labelKey = "block.hotsteel.molten_shard_ore";
            }

            if (found != null) {
                int dist = (int) Math.round(Math.sqrt(found.distSqr(origin)));
                Vec3 start = player.getEyePosition();
                Vec3 dir = Vec3.atCenterOf(found).subtract(start).normalize();
                for (int i = 1; i <= 10; i++) {
                    Vec3 pt = start.add(dir.scale(i * 0.7));
                    server.sendParticles(ParticleTypes.FLAME, pt.x, pt.y, pt.z, 2, 0.04, 0.04, 0.04, 0.0);
                }
                server.playSound(null, origin, SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.PLAYERS, 1.0f, 1.2f);
                player.displayClientMessage(
                    Component.translatable("message.hotsteel.compass_found",
                        Component.translatable(labelKey), dist, found.getX(), found.getY(), found.getZ())
                        .withStyle(ChatFormatting.GOLD), true);
            } else {
                server.playSound(null, origin, SoundEvents.FIRE_EXTINGUISH,
                    SoundSource.PLAYERS, 0.5f, 1.5f);
                player.displayClientMessage(
                    Component.translatable("message.hotsteel.compass_none")
                        .withStyle(ChatFormatting.GRAY), true);
            }
        }
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        return InteractionResultHolder.success(stack);
    }
}
