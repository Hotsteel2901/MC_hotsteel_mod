package com.hotsteel.frontier;

import com.hotsteel.registry.ModItems;
import com.hotsteel.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

public final class HearthDialItem extends Item {
    public HearthDialItem() { super(new Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()); }

    public static void bind(ServerPlayer p,ReachRoute route,BlockPos outpost) {
        var data=ReachState.progress(p).copy();
        data.putLong("Dial_"+route.id,outpost.asLong());
        ReachState.update(p,data);
        ReachTravel.say(p,"dial_bound",Component.translatable(route.key("region")));
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
        ItemStack item=player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer p)) return InteractionResultHolder.success(item);
        if (!ReachTravel.inReach(p.serverLevel())) return deny(p,item,"dial_in_reach");
        var routes=ReachRoute.values();
        int idx=Math.floorMod(item.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getInt("Dial"),routes.length);
        if (p.isShiftKeyDown()) {
            int next=(idx+1)%routes.length;
            CustomData.update(DataComponents.CUSTOM_DATA,item,tag->tag.putInt("Dial",next));
            ReachTravel.say(p,"dial_select",Component.translatable(routes[next].key("region")));
            return InteractionResultHolder.success(item);
        }
        if (p.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(item);
        if (p.getLastHurtByMob()!=null && p.tickCount-p.getLastHurtByMobTimestamp()<120)
            return deny(p,item,"dial_battle");
        var data=ReachState.progress(p);
        String key="Dial_"+routes[idx].id;
        if (!data.contains(key)) return deny(p,item,"dial_unbound");
        BlockPos console=BlockPos.of(data.getLong(key));
        var world=p.serverLevel();
        world.getChunkAt(console);
        if (!(world.getBlockEntity(console) instanceof ReachConsoleEntity e) || e.node()!=4 || e.route()!=routes[idx])
            return deny(p,item,"dial_unbound");
        BlockPos safe=null;
        for (var dir:net.minecraft.core.Direction.Plane.HORIZONTAL) {
            var pos=console.relative(dir);
            if (world.getWorldBorder().isWithinBounds(pos)
                && world.getBlockState(pos).isAir() && world.getBlockState(pos.above()).isAir()
                && world.getBlockState(pos.below()).isSolid() && world.getFluidState(pos.below()).isEmpty()) {
                safe=pos; break;
            }
        }
        if (safe==null) return deny(p,item,"dial_blocked");
        var fuel=p.getInventory().items.stream().filter(s->s.is(ModItems.MOLTEN_SHARD)).findFirst().orElse(p.getOffhandItem());
        if (!fuel.is(ModItems.MOLTEN_SHARD) && !p.getAbilities().instabuild) return deny(p,item,"dial_fuel");
        var dest=p.changeDimension(new DimensionTransition(world,Vec3.atBottomCenterOf(safe),Vec3.ZERO,p.getYRot(),p.getXRot(),
            DimensionTransition.DO_NOTHING));
        if (dest==null) return deny(p,item,"dial_blocked");
        if (!p.getAbilities().instabuild) fuel.shrink(1);
        p.getCooldowns().addCooldown(this,120);
        world.playSound(null,safe,ModSounds.FORGE_LEGACY,SoundSource.PLAYERS,1,.8f);
        return InteractionResultHolder.success(item);
    }

    private InteractionResultHolder<ItemStack> deny(ServerPlayer p,ItemStack stack,String msg) {
        ReachTravel.say(p,msg);
        return InteractionResultHolder.fail(stack);
    }
}
