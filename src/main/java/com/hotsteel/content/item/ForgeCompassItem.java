package com.hotsteel.content.item;

import com.hotsteel.registry.ModBlocks;
import com.hotsteel.registry.ModDimensions;
import com.hotsteel.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.Vec3;

/** Normal use locates legacy forge targets; crouch-use scans unopened survey stations. */
public final class ForgeCompassItem extends Item {
    private static final int RADIUS_XZ = 36;
    private static final int RADIUS_Y = 20;
    private static final int STATION_RADIUS = 80;
    private static final int COOLDOWN_TICKS = 40;

    public ForgeCompassItem(Properties properties) {
        super(properties.rarity(Rarity.UNCOMMON).stacksTo(1));
    }

    private record Find(BlockPos pos, String label, int priority, double distanceSq) {}

    private static Find closer(Find best, BlockPos origin, BlockPos pos, String label, int priority) {
        double distance = pos.distSqr(origin);
        return best == null || priority < best.priority || priority == best.priority && distance < best.distanceSq
            ? new Find(pos.immutable(),label,priority,distance) : best;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);
        if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer traveller))
            return InteractionResultHolder.success(stack);
        boolean survey = player.isShiftKeyDown();
        BlockPos origin = player.blockPosition();
        Find best = survey
            ? server.dimension().equals(ModDimensions.MOLTEN_REALM) ? findStation(server,origin) : null
            : findForge(server,origin);
        if (best != null) {
            Vec3 start = player.getEyePosition();
            Vec3 dir = Vec3.atCenterOf(best.pos).subtract(start).normalize();
            for (int i=1;i<=10;i++) {
                Vec3 p=start.add(dir.scale(i*.7));
                server.sendParticles(traveller,ParticleTypes.FLAME,false,p.x,p.y,p.z,2,.04,.04,.04,0);
            }
            server.playSound(null,origin,ModSounds.FORGE_RING,SoundSource.PLAYERS,.65f,1.25f);
            player.displayClientMessage(Component.translatable("message.hotsteel.compass_found",
                Component.translatable(best.label),Math.round(Math.sqrt(best.distanceSq)),
                best.pos.getX(),best.pos.getY(),best.pos.getZ()).withStyle(ChatFormatting.GOLD),true);
        } else {
            server.playSound(null,origin,SoundEvents.FIRE_EXTINGUISH,SoundSource.PLAYERS,.45f,1.5f);
            player.displayClientMessage(Component.translatable(survey
                ? "message.hotsteel.compass_no_station" : "message.hotsteel.compass_none")
                .withStyle(ChatFormatting.GRAY),true);
        }
        player.getCooldowns().addCooldown(this,COOLDOWN_TICKS);
        return InteractionResultHolder.success(stack);
    }

    private static Find findStation(ServerLevel server, BlockPos origin) {
        Find best=null;
        for (int cx=(origin.getX()-STATION_RADIUS)>>4;cx<=(origin.getX()+STATION_RADIUS)>>4;cx++) {
            for (int cz=(origin.getZ()-STATION_RADIUS)>>4;cz<=(origin.getZ()+STATION_RADIUS)>>4;cz++) {
                LevelChunk chunk=server.getChunkSource().getChunkNow(cx,cz);
                if (chunk==null) continue;
                for (var entry:chunk.getBlockEntities().entrySet()) {
                    if (!(entry.getValue() instanceof RandomizableContainerBlockEntity box)) continue;
                    var key=box.getLootTable();
                    if (key==null || entry.getKey().distSqr(origin)>STATION_RADIUS*STATION_RADIUS) continue;
                    String label=switch (key.location().toString()) {
                        case "hotsteel:chests/slag_signal" -> "survey.hotsteel.slag_signal";
                        case "hotsteel:chests/ember_archive" -> "survey.hotsteel.ember_archive";
                        case "hotsteel:chests/obsidian_breakwater" -> "survey.hotsteel.obsidian_breakwater";
                        default -> null;
                    };
                    if (label!=null) best=closer(best,origin,entry.getKey(),label,0);
                }
            }
        }
        return best;
    }

    private static int priority(BlockState state) {
        Block b=state.getBlock();
        if (b==ModBlocks.MOLTEN_ALTAR) return 0;
        if (b==ModBlocks.MOLTEN_PORTAL) return 1;
        if (b==ModBlocks.MOLTEN_SHARD_ORE) return 2;
        return 3;
    }

    private static Find findForge(ServerLevel server, BlockPos origin) {
        Find best=null;
        BlockPos.MutableBlockPos cursor=new BlockPos.MutableBlockPos();
        int minY=Math.max(server.getMinBuildHeight(),origin.getY()-RADIUS_Y);
        int maxY=Math.min(server.getMaxBuildHeight()-1,origin.getY()+RADIUS_Y);
        for (int cx=(origin.getX()-RADIUS_XZ)>>4;cx<=(origin.getX()+RADIUS_XZ)>>4;cx++) {
            for (int cz=(origin.getZ()-RADIUS_XZ)>>4;cz<=(origin.getZ()+RADIUS_XZ)>>4;cz++) {
                LevelChunk chunk=server.getChunkSource().getChunkNow(cx,cz);
                if (chunk==null) continue;
                int x0=Math.max(cx<<4,origin.getX()-RADIUS_XZ);
                int x1=Math.min((cx<<4)+15,origin.getX()+RADIUS_XZ);
                int z0=Math.max(cz<<4,origin.getZ()-RADIUS_XZ);
                int z1=Math.min((cz<<4)+15,origin.getZ()+RADIUS_XZ);
                for (int sy=minY>>4;sy<=maxY>>4;sy++) {
                    LevelChunkSection section=chunk.getSection(server.getSectionIndexFromSectionY(sy));
                    int candidatePriority=best==null?2:best.priority;
                    if (!section.maybeHas(state -> priority(state)<=candidatePriority)) continue;
                    for (int y=Math.max(sy<<4,minY);y<=Math.min((sy<<4)+15,maxY);y++) {
                        for (int x=x0;x<=x1;x++) for (int z=z0;z<=z1;z++) {
                            int rank=priority(section.getBlockState(x&15,y&15,z&15));
                            if (rank>2 || best!=null && rank>best.priority) continue;
                            String label=switch (rank) {
                                case 0 -> "block.hotsteel.molten_altar";
                                case 1 -> "block.hotsteel.molten_portal";
                                default -> "block.hotsteel.molten_shard_ore";
                            };
                            best=closer(best,origin,cursor.set(x,y,z),label,rank);
                        }
                    }
                }
            }
        }
        return best;
    }
}
