package com.hotsteel.kiln;

import com.hotsteel.HotSteel;
import com.hotsteel.frontier.*;
import com.hotsteel.registry.ModItems;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;
import net.minecraft.sounds.*;

public final class Kiln {
    private Kiln() {}
    public static final EntityType<SiltBell> BELL=Registry.register(BuiltInRegistries.ENTITY_TYPE,HotSteel.id("silt_bell"),
        EntityType.Builder.of(SiltBell::new,MobCategory.MONSTER).sized(2.4f,3.6f).clientTrackingRange(12).build("silt_bell"));
    public static final Item MOORING=Registry.register(BuiltInRegistries.ITEM,HotSteel.id("undertow_mooring"),new Mooring());
    public static final SoundEvent CALL=sound("kiln_call"), RELEASE=sound("kiln_release");
    private static SoundEvent sound(String name) {
        return Registry.register(BuiltInRegistries.SOUND_EVENT,HotSteel.id(name),SoundEvent.createVariableRangeEvent(HotSteel.id(name)));
    }
    public static void init(){ FabricDefaultAttributeRegistry.register(BELL,SiltBell.stats()); }

    public static Component text(String k,Object... args) {return Component.translatable("kiln.hotsteel."+k,args);}
    public static void say(ServerPlayer p,String k,Object... args){p.displayClientMessage(text(k,args),true);}
    public static void noise(ServerLevel level,BlockPos where,SoundEvent sound,float pitch){
        level.playSound(null,where,sound,SoundSource.BLOCKS,.85f,pitch);
    }

    public static int next(int decoded,int node) {return node==21+decoded&&decoded>=0&&decoded<3?decoded+1:decoded;}
    public static BlockPos position(BlockPos anchor,int n) {
        for(var s:KilnStructure.STATIONS) if(s.node()==n) return anchor.offset(s.x(),s.y(),s.z());
        throw new IllegalArgumentException();
    }
    static boolean at(CompoundTag tag,BlockPos anchor) {return tag.contains("KilnSite")&&tag.getLong("KilnSite")==anchor.asLong();}
    static boolean qualified(ServerPlayer p,BlockPos anchor) {
        var t=ReachState.progress(p);
        return at(t,anchor)&&t.getInt("KilnDepth")==3;
    }
    static boolean activePlayer(ServerPlayer p,BlockPos anchor) {
        return p.isAlive()&&!p.isSpectator()&&Math.abs(p.getY()-anchor.getY()-1)<6
            && p.position().subtract(Vec3.atCenterOf(anchor)).horizontalDistanceSqr()<24*24;
    }
    static SiltBell boss(ServerLevel w,BlockPos anchor) {
        var list=w.getEntitiesOfClass(SiltBell.class,new AABB(anchor).inflate(29,11,29),e->e.isAlive()&&anchor.equals(e.anchor()));
        return list.isEmpty()?null:list.getFirst();
    }
    public static void use(ServerPlayer p,BlockPos anchor,int node) {
        if(anchor==null||node<20||node>28||!ReachTravel.inReach(p.serverLevel())||p.isSpectator()) return;
        var w=p.serverLevel();var tag=ReachState.progress(p);
        if(node==28) {
            if(p.isShiftKeyDown()) {
                if (!ReachTravel.returnHome(p)) say(p,"exit_blocked");
            } else say(p,"exit_tip");
            return;
        }
        if(node==20) {
            if (com.hotsteel.wayline.Wayline.kiln(p)) return;
            p.sendSystemMessage(text("entry"));
            if(!tag.getBoolean("ArchiveAwarded")) {say(p,"archive_first");return;}
            if(!at(tag,anchor)) {
                tag=tag.copy();tag.putLong("KilnSite",anchor.asLong());tag.putInt("KilnDepth",0);ReachState.update(p,tag);
            }
            say(p,"depth",tag.getInt("KilnDepth"));return;
        }
        if(!at(tag,anchor)) {say(p,"entry_first");return;}
        if(node<=23) {
            int cur=tag.getInt("KilnDepth"), n=next(cur,node);
            if(n==cur) {say(p,cur>node-21?"already":"order",cur);return;}
            if(node==21&&!p.isShiftKeyDown()) {say(p,"copper");return;}
            if(node==22&&!p.getMainHandItem().isEmpty()) {say(p,"tide");return;}
            if(node==23&&!p.getInventory().contains(new ItemStack(ModItems.MOLTEN_SHARD))) {say(p,"silt");return;}
            tag=tag.copy();tag.putInt("KilnDepth",n);ReachState.update(p,tag);
            p.sendSystemMessage(text("remnant"+n));say(p,"depth",n);noise(w,position(anchor,node),RELEASE,.73f+n*.17f);
            return;
        }
        if(!qualified(p,anchor)){say(p,"unprimed");return;}
        if(node==25) {say(p,"north_hint");return;}
        var boss=boss(w,anchor);
        if(node>24) {
            if(boss==null){say(p,"quiet");return;}
            boss.vent(p,node);return;
        }
        if(boss!=null) {boss.enlist(p);return;}
        if(w.getDifficulty()==Difficulty.PEACEFUL) {say(p,"peaceful");return;}
        if(tag.getLong("KilnCooldown")>w.getGameTime()) {say(p,"cooldown");return;}
        if(p.isShiftKeyDown()&&tag.getBoolean("KilnWon")&&!p.getInventory().contains(new ItemStack(MOORING))) {
            var fuel=p.getMainHandItem();
            if(!fuel.is(ModItems.MOLTEN_SHARD)||fuel.getCount()<8) {say(p,"recover_fuel");return;}
            var t=tag.copy();t.putLong("KilnCooldown",w.getGameTime()+1200);ReachState.update(p,t);
            if(!p.getAbilities().instabuild) fuel.shrink(8);
            grant(p,new ItemStack(MOORING));say(p,"recovered");return;
        }
        var bell=BELL.create(w);
        if(bell==null) return;
        var spawn=anchor.offset(0,1,-4);
        bell.moveTo(Vec3.atBottomCenterOf(spawn));bell.bind(anchor);
        if(!w.getWorldBorder().isWithinBounds(spawn)||!w.noCollision(bell)||!w.addFreshEntity(bell)) {say(p,"blocked");return;}
        bell.enlist(p);
    }

    static void award(ServerPlayer p,BlockPos anchor) {
        var tag=ReachState.progress(p).copy();
        boolean first=!tag.getBoolean("KilnWon");
        tag.putBoolean("KilnWon",true);tag.putLong("KilnHome",anchor.asLong());tag.putLong("KilnCooldown",p.serverLevel().getGameTime()+1200);
        ReachState.update(p,tag);
        if(first) grant(p,new ItemStack(MOORING));
        say(p,first?"won":"won_again");
        if(first) {
            p.sendSystemMessage(text("end"));
            p.sendSystemMessage(com.hotsteel.wayline.Wayline.text("archive_first"));
        }
        var adv=p.serverLevel().getServer().getAdvancements().get(HotSteel.id("undercurrent"));
        if(adv!=null) p.getAdvancements().award(adv,"claimed");
    }
    private static void grant(ServerPlayer p,ItemStack item) { if(!p.addItem(item)) p.drop(item,false); }
}
