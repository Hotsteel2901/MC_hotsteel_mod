package com.hotsteel.archive;

import com.hotsteel.frontier.ReachState;
import com.hotsteel.frontier.ReachTravel;
import com.hotsteel.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

final class ArchiveChartItem extends Item {
    private final boolean lens;
    ArchiveChartItem(boolean lens) { super(new Properties().stacksTo(1).fireResistant().rarity(lens?Rarity.EPIC:Rarity.UNCOMMON)); this.lens=lens; }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
        var stack=player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer p)) return InteractionResultHolder.success(stack);
        if (p.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);
        if (lens && p.isShiftKeyDown()) {
            var state=ReachState.progress(p);
            if (!ReachTravel.inReach(p.serverLevel()) || !state.contains("ArchiveHome")) {
                ArchiveJournal.say(p,"lens_locked");return InteractionResultHolder.fail(stack);
            }
            if (p.getLastHurtByMob()!=null && p.tickCount-p.getLastHurtByMobTimestamp()<120) {
                ArchiveJournal.say(p,"lens_combat");return InteractionResultHolder.fail(stack);
            }
            var target=BlockPos.of(state.getLong("ArchiveHome")).offset(0,1,16);
            var world=p.serverLevel();
            if (!world.getWorldBorder().isWithinBounds(target)) {
                ArchiveJournal.say(p,"lens_blocked");return InteractionResultHolder.fail(stack);
            }
            ItemStack fuel=ItemStack.EMPTY;
            for(int slot=0;slot<p.getInventory().getContainerSize();slot++) {
                var s=p.getInventory().getItem(slot);
                if (s.is(ModItems.MOLTEN_SHARD)) { fuel=s;break; }
            }
            if (fuel.isEmpty()&&!p.getAbilities().instabuild) {
                ArchiveJournal.say(p,"lens_fuel");return InteractionResultHolder.fail(stack);
            }
            world.getChunkAt(target); // Known structure, one chunk. No terrain rewrites.
            if (!world.getBlockState(target).isAir() || !world.getBlockState(target.above()).isAir()
                  || !world.getBlockState(target.below()).isSolid() || !world.getFluidState(target.below()).isEmpty()) {
                ArchiveJournal.say(p,"lens_blocked");return InteractionResultHolder.fail(stack);
            }
            if (p.changeDimension(new DimensionTransition(world,Vec3.atBottomCenterOf(target),Vec3.ZERO,
                  180,0,DimensionTransition.DO_NOTHING))==null) return InteractionResultHolder.fail(stack);
            if (!p.getAbilities().instabuild) fuel.shrink(1);
            world.playSound(null,target,com.hotsteel.registry.ModSounds.ARCHIVE_RETURN,
                net.minecraft.sounds.SoundSource.PLAYERS,.7f,1f);
            p.getCooldowns().addCooldown(this,200);
            return InteractionResultHolder.success(stack);
        }
        if (!lens && p.isShiftKeyDown()) {
            if (!ReachTravel.inReach(p.serverLevel())) return InteractionResultHolder.pass(stack);
            if (!ReachState.progress(p).getBoolean("ArchiveAwarded")) {
                p.getCooldowns().addCooldown(this,100);
                ArchiveStructure.bearing(p);
            } else if (!com.hotsteel.wayline.Wayline.listen(p)) com.hotsteel.kiln.KilnStructure.listen(p);
            return InteractionResultHolder.success(stack);
        }
        if (!lens) com.hotsteel.wayline.Wayline.observe(p);
        ArchiveChartPayload.open(p); // Snapshot the current reading, not the previous one.
        if (!lens) com.hotsteel.wayline.SurveySnapshot.open(p);
        p.getCooldowns().addCooldown(this,12);
        return InteractionResultHolder.success(stack);
    }
}
