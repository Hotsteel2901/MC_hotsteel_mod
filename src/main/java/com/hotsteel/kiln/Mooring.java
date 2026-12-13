package com.hotsteel.kiln;

import com.hotsteel.frontier.*;
import com.hotsteel.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

final class Mooring extends Item {
    Mooring(){super(new Properties().stacksTo(1).rarity(Rarity.RARE).fireResistant());}
    @Override public InteractionResultHolder<ItemStack> use(Level w,Player player,InteractionHand hand) {
        var item=player.getItemInHand(hand);
        if(!(player instanceof ServerPlayer p)) return InteractionResultHolder.success(item);
        var tag=ReachState.progress(p);
        if(!ReachTravel.inReach(p.serverLevel())||!tag.contains("KilnHome")) {
            Kiln.say(p,"moor_locked");return InteractionResultHolder.fail(item);
        }
        if(p.getCooldowns().isOnCooldown(this)||Kiln.activePlayer(p,BlockPos.of(tag.getLong("KilnHome")))||
            tag.contains("KilnSite")&&Kiln.activePlayer(p,BlockPos.of(tag.getLong("KilnSite")))||
            p.getLastHurtByMob()!=null&&p.tickCount-p.getLastHurtByMobTimestamp()<120) {
            Kiln.say(p,"moor_combat");return InteractionResultHolder.fail(item);
        }
        var at=BlockPos.of(tag.getLong("KilnHome")); var target=at.offset(2,33,4);
        if(!w.getWorldBorder().isWithinBounds(target)) {Kiln.say(p,"exit_blocked");return InteractionResultHolder.fail(item);}
        ItemStack fuel=ItemStack.EMPTY;
        for(int s=0;s<p.getInventory().getContainerSize();s++) if(p.getInventory().getItem(s).is(ModItems.MOLTEN_SHARD)) {
            fuel=p.getInventory().getItem(s);break;
        }
        if(fuel.isEmpty()&&!p.getAbilities().instabuild) {Kiln.say(p,"moor_fuel");return InteractionResultHolder.fail(item);}
        var level=p.serverLevel();
        level.getChunkAt(target);
        if(!level.getBlockState(target).isAir()||!level.getBlockState(target.above()).isAir()||
           !level.getBlockState(target.below()).isSolid()||!level.getFluidState(target.below()).isEmpty()) {
            Kiln.say(p,"exit_blocked");return InteractionResultHolder.fail(item);
        }
        if(p.changeDimension(new DimensionTransition(level,Vec3.atBottomCenterOf(target),Vec3.ZERO,180,0,DimensionTransition.DO_NOTHING))==null)
            return InteractionResultHolder.fail(item);
        if(!p.getAbilities().instabuild) fuel.shrink(1);
        p.getCooldowns().addCooldown(this,200);
        Kiln.noise(level,target,Kiln.RELEASE,1.25f);
        return InteractionResultHolder.success(item);
    }
}
