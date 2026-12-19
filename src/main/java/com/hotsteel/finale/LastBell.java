package com.hotsteel.finale;

import com.hotsteel.HotSteel;
import com.hotsteel.frontier.*;
import com.hotsteel.registry.ModDimensions;
import com.hotsteel.registry.ModItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import java.util.WeakHashMap;

/** The observatory is shared terrain; responses, short-lived pulses and endings are private. */
public final class LastBell {
    public static final int FIRST=37, LAST=46, ENTRY=37, PUMP=38, PRISM=39, START=40, WEST=41,
        EAST=42, NORTH=43, KEEP=44, SEND=45, EXIT=46;
    public static final Item LANTERN=Registry.register(BuiltInRegistries.ITEM,HotSteel.id("last_ember_lantern"),new EmberLantern());
    private static final SoundEvent RESOLVES=Registry.register(BuiltInRegistries.SOUND_EVENT,HotSteel.id("last_bell_resolves"),
        SoundEvent.createVariableRangeEvent(HotSteel.id("last_bell_resolves")));
    private LastBell(){}
    private record Pulse(BlockPos site,int shelter,long strike){}
    private static final WeakHashMap<ServerPlayer,Pulse> ACTIVE=new WeakHashMap<>();

    public static void init() {
        ServerTickEvents.END_WORLD_TICK.register(w->{
            if(!ACTIVE.isEmpty()&&ReachTravel.inReach(w)) for(var p:w.players()) tick(p);
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler,server)->ACTIVE.remove(handler.player));
    }
    public static Component text(String key,Object... args){return Component.translatable("finale.hotsteel."+key,args);}
    private static void say(ServerPlayer p,String key,Object... args){p.displayClientMessage(text(key,args),true);}
    private static void log(ServerPlayer p,String key,Object... args){p.sendSystemMessage(text(key,args));}
    private static void sound(ServerPlayer p,float pitch){
        p.playNotifySound(SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,.7f,pitch);
    }
    public static int lines(CompoundTag d){return d.getInt("BellLines")&3;}
    public static int rounds(CompoundTag d){return Math.clamp(d.getInt("BellRounds"),0,3);}
    public static int shelter(int round,boolean water){
        return switch(round){case 0 -> water?WEST:EAST; case 1 -> water?EAST:WEST; default -> NORTH;};
    }
    private static int expected(CompoundTag d){return shelter(rounds(d),(d.getInt("WaylineFlags")&4)!=0);}
    public static boolean safe(BlockPos foot,BlockPos origin,int node){
        var q=foot.subtract(origin);
        return q.getY()>=1&&q.getY()<=3&&Math.abs(q.getX()-BellObservatory.shelterX(node))<=2
            &&Math.abs(q.getZ()-BellObservatory.shelterZ(node))<=2;
    }
    private static boolean same(CompoundTag d,BlockPos site){
        return d.contains("BellSite")&&d.getLong("BellSite")==site.asLong();
    }
    public static String journal(CompoundTag d){
        if(d.getBoolean("BellFinished"))return "postgame";
        if(!d.contains("BellSite"))return "find";
        return switch(lines(d)){
            case 0 -> "two_stations"; case 1 -> "find_prism"; case 2 -> "find_pump";
            default -> rounds(d)==3?"choose_ending":d.getBoolean("BellReady")?"vent_book":"try_bell";
        };
    }
    public static Component page(CompoundTag d){
        return text("title").copy().append("\n\n").append(text(journal(d), text("shelter_"+expected(d)),rounds(d)+1));
    }
    public static void use(ServerPlayer p,BlockPos at,int node) {
        if(at==null||p.isSpectator()||!ReachTravel.inReach(p.serverLevel()))return;
        if(node==EXIT){
            if(!p.isShiftKeyDown())say(p,"exit");
            else if(!ReachTravel.returnHome(p))say(p,"blocked");
            else ACTIVE.remove(p);
            return;
        }
        var d=ReachState.progress(p).copy();
        if(!d.getBoolean("WaylineAwarded")){say(p,"locked");return;}
        if(d.getBoolean("BellFinished")){
            if((node==KEEP||node==SEND)&&p.isShiftKeyDown()) recover(p,d);
            else if(node==KEEP||node==SEND) log(p,d.getInt("BellEnding")==KEEP?"keep_epilogue":"send_epilogue");
            else say(p,"postgame");
            return;
        }
        if(node==ENTRY){
            if(!same(d,at)){
                if(d.contains("BellSite")&&!p.isShiftKeyDown()){say(p,"other");return;}
                d.putLong("BellSite",at.asLong());
                d.remove("BellLines");d.remove("BellRounds");d.remove("BellReady");
                ACTIVE.remove(p);ReachState.update(p,d);
            }
            log(p,journal(d),text("shelter_"+expected(d)),rounds(d)+1);return;
        }
        if(!same(d,at)){say(p,"register");return;}
        if(node==PUMP||node==PRISM){
            int bit=node==PUMP?1:2;
            if((lines(d)&bit)!=0){say(p,"already");return;}
            if(node==PUMP&&!p.isInWater()){say(p,"pump_wet");return;}
            if(node==PRISM&&(!p.isShiftKeyDown()||!p.serverLevel().canSeeSky(p.blockPosition()))){say(p,"prism_sky");return;}
            d.putInt("BellLines",lines(d)|bit);ReachState.update(p,d);
            sound(p,node==PUMP?.71f:1.43f);log(p,node==PUMP?"pump_story":"prism_story");
            say(p,journal(d));return;
        }
        if(lines(d)!=3){say(p,journal(d));return;}
        if(node==START){
            if(rounds(d)==3){say(p,"choose_ending");return;}
            if(d.getBoolean("BellReady")){say(p,"vent_book",text("shelter_"+expected(d)));return;}
            if(ACTIVE.containsKey(p)){say(p,"running",text("shelter_"+expected(d)));return;}
            ACTIVE.put(p,new Pulse(at,expected(d),p.serverLevel().getGameTime()+210));
            sound(p,.58f);log(p,"warning",rounds(d)+1,text("shelter_"+expected(d)));
            if(rounds(d)==2)log(p,"north_crouch");
            return;
        }
        if(node>=WEST&&node<=NORTH){
            if(rounds(d)==3){say(p,"choose_ending");return;}
            if(node!=expected(d)||!d.getBoolean("BellReady")){say(p,"vent_locked");return;}
            if(!safe(p.blockPosition(),at,node)){say(p,"stand_in");return;}
            d.putInt("BellRounds",rounds(d)+1);d.remove("BellReady");
            ReachState.update(p,d);sound(p,1+rounds(d)*.15f);
            log(p,rounds(d)==3?"silence":"next_bell",rounds(d));return;
        }
        if((node!=KEEP&&node!=SEND)||rounds(d)!=3){say(p,"not_yet");return;}
        if(!grant(p)){say(p,"space");return;}
        d.putBoolean("BellFinished",true);d.putInt("BellEnding",node);ReachState.update(p,d);
        var adv=p.serverLevel().getServer().getAdvancements().get(HotSteel.id("last_bell_complete"));
        if(adv!=null)p.getAdvancements().award(adv,"silenced");
        if(p.connection!=null){
            p.connection.send(new ClientboundSetTitlesAnimationPacket(10,75,20));
            p.connection.send(new ClientboundSetSubtitleTextPacket(text("subtitle")));
            p.connection.send(new ClientboundSetTitleTextPacket(text("ending")));
        }
        log(p,node==KEEP?"keep_epilogue":"send_epilogue");
        p.playNotifySound(RESOLVES,SoundSource.BLOCKS,.85f,1f);say(p,"postgame");
    }
    public static void tick(ServerPlayer p) {
        var pulse=ACTIVE.get(p);
        if(pulse==null)return;
        var d=ReachState.progress(p);
        if(!same(d,pulse.site())||!p.isAlive()||p.isSpectator()||p.blockPosition().distSqr(pulse.site())>31*31){
            ACTIVE.remove(p);return;
        }
        long remaining=pulse.strike()-p.serverLevel().getGameTime();
        if(remaining>0){
            if(remaining%20==0){
                say(p,pulse.shelter()==NORTH?"countdown_north":"countdown",text("shelter_"+pulse.shelter()),(remaining+19)/20);
                var at=pulse.site().offset(BellObservatory.shelterX(pulse.shelter()),3,BellObservatory.shelterZ(pulse.shelter()));
                p.serverLevel().sendParticles(p,ParticleTypes.END_ROD,true,at.getX()+.5,at.getY(),at.getZ()+.5,16,.8,1,.8,.03);
                if(remaining<=60)sound(p,.62f+remaining/240f);
            }
            return;
        }
        ACTIVE.remove(p);
        sound(p,.65f);
        if(!safe(p.blockPosition(),pulse.site(),pulse.shelter()) || (pulse.shelter()==NORTH&&!p.isShiftKeyDown())){
            p.hurt(p.damageSources().magic(),4f);say(p,"miss");
            return;
        }
        var ready=d.copy();ready.putBoolean("BellReady",true);ReachState.update(p,ready);
        log(p,"vent_book",text("shelter_"+pulse.shelter()));
    }
    private static boolean grant(ServerPlayer p) {
        if(p.getInventory().contains(new ItemStack(LANTERN)))return true;
        return p.addItem(new ItemStack(LANTERN));
    }
    private static void recover(ServerPlayer p,CompoundTag d){
        if(p.getInventory().contains(new ItemStack(LANTERN))){say(p,"has_lantern");return;}
        var stack=p.getMainHandItem();
        long now=p.serverLevel().getGameTime();
        if(!stack.is(ModItems.MOLTEN_SHARD)||stack.getCount()<8||d.getLong("BellRecovery")>now){say(p,"recover");return;}
        if(!grant(p)){say(p,"space");return;}
        if(!p.isCreative())stack.shrink(8);
        d.putLong("BellRecovery",now+24000);ReachState.update(p,d);say(p,"returned");
    }
    private static final class EmberLantern extends Item {
        EmberLantern(){super(new Properties().fireResistant().stacksTo(1).rarity(Rarity.EPIC));}
        @Override public InteractionResultHolder<ItemStack> use(Level world,Player player,InteractionHand hand){
            var held=player.getItemInHand(hand);
            if(!(player instanceof ServerPlayer p))return InteractionResultHolder.success(held);
            if(!ReachTravel.inReach(p.serverLevel())&&!world.dimension().equals(ModDimensions.MOLTEN_REALM)){
                say(p,"lantern_dimension");return InteractionResultHolder.fail(held);
            }
            if(p.getCooldowns().isOnCooldown(this))return InteractionResultHolder.fail(held);
            ItemStack fuel=ItemStack.EMPTY;
            for(int i=0;i<p.getInventory().getContainerSize();i++){
                var s=p.getInventory().getItem(i);if(s.is(ModItems.MOLTEN_SHARD)){fuel=s;break;}
            }
            if(fuel.isEmpty()&&!p.isCreative()){say(p,"lantern_fuel");return InteractionResultHolder.fail(held);}
            if(!p.isCreative())fuel.shrink(1);
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,1000,0));
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,200,0));
            p.getCooldowns().addCooldown(this,1200);sound(p,1.55f);
            return InteractionResultHolder.success(held);
        }
    }
}
