package com.hotsteel.frontier;

import com.hotsteel.HotSteel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

public final class ReachAtlasItem extends Item {
    public ReachAtlasItem() { super(new Properties().stacksTo(1).rarity(Rarity.RARE).fireResistant()); }

    @Override public InteractionResult useOn(UseOnContext use) {
        if (!use.getLevel().getBlockState(use.getClickedPos()).is(ReachBlocks.WAYSTONE)) return InteractionResult.PASS;
        if (!(use.getPlayer() instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        if (p.getCooldowns().isOnCooldown(this)) return InteractionResult.FAIL;
        boolean home=ReachTravel.inReach(p.serverLevel());
        boolean ok=home ? ReachTravel.returnHome(p) : ReachTravel.enter(p,use.getClickedPos());
        if (ok) {
            p.getCooldowns().addCooldown(this,100);
            if (!home) p.sendSystemMessage(com.hotsteel.finale.LastBell.text("reach_arrival"));
            if (!home && !p.getInventory().contains(new ItemStack(ReachItems.RETURN_COIL))) {
                var coil=new ItemStack(ReachItems.RETURN_COIL);
                if (!p.addItem(coil)) p.drop(coil,false);
            }
        }
        else ReachTravel.say(p,"gate_denied");
        return ok ? InteractionResult.SUCCESS : InteractionResult.FAIL;
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
        ItemStack stack=player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer p)) return InteractionResultHolder.success(stack);
        var world=p.serverLevel();
        if (p.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);
        p.getCooldowns().addCooldown(this,40);
        if (!ReachTravel.inReach(world)) {
            ReachTravel.say(p,"atlas_outside");
            return InteractionResultHolder.success(stack);
        }
        var routes=ReachRoute.values();
        int index=Math.floorMod(stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getInt("Bearing"),routes.length);
        if (p.isShiftKeyDown()) {
            int changed=(index+1)%routes.length;
            CustomData.update(DataComponents.CUSTOM_DATA,stack,tag->tag.putInt("Bearing",changed));
            ReachTravel.say(p,"bearing",Component.translatable(routes[changed].key("region")),Integer.bitCount(ReachState.marks(p)));
            return InteractionResultHolder.success(stack);
        }
        ReachRoute route=routes[index];
        BlockPos around=p.blockPosition(), best=null;
        double dist=Double.POSITIVE_INFINITY;
        for (int cx=(around.getX()-96)>>4;cx<=(around.getX()+96)>>4;cx++)
            for (int cz=(around.getZ()-96)>>4;cz<=(around.getZ()+96)>>4;cz++) {
                LevelChunk chunk=world.getChunkSource().getChunkNow(cx,cz);
                if (chunk==null) continue;
                for (var en:chunk.getBlockEntities().entrySet()) {
                    if (en.getValue() instanceof ReachConsoleEntity c && c.route()==route && c.node()==0) {
                        double d=en.getKey().distSqr(around);
                        if (d<dist) { best=en.getKey(); dist=d; }
                    }
                }
            }
        if (best!=null) {
            ReachTravel.say(p,"station",Component.translatable(route.key("region")),best.getX(),best.getY(),best.getZ());
        } else {
            var near=world.findClosestBiome3d(b->b.unwrapKey().map(k->k.location().equals(route.biome)).orElse(false),
                around,2048,32,16);
            if (near==null) ReachTravel.say(p,"atlas_far",Component.translatable(route.key("region")));
            else ReachTravel.say(p,"region",Component.translatable(route.key("region")),near.getFirst().getX(),near.getFirst().getZ());
        }
        return InteractionResultHolder.success(stack);
    }
}
