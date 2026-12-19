package com.hotsteel.wayline;

import com.hotsteel.HotSteel;
import com.hotsteel.archive.ArchiveItems;
import com.hotsteel.frontier.*;
import com.hotsteel.kiln.Kiln;
import com.hotsteel.registry.ModItems;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.*;

public final class Wayline {
    private Wayline(){}
    public static final Item LODESTONE=Registry.register(BuiltInRegistries.ITEM,HotSteel.id("wayline_lodestone"),
        new Lodestone());
    public static final SoundEvent SIGNAL=Registry.register(BuiltInRegistries.SOUND_EVENT,HotSteel.id("wayline_signal"),
        SoundEvent.createVariableRangeEvent(HotSteel.id("wayline_signal")));
    public static void init(){}
    public static net.minecraft.network.chat.MutableComponent text(String k,Object... args){return Component.translatable("wayline.hotsteel."+k,args);}
    static void say(ServerPlayer p,String k,Object... args){p.displayClientMessage(text(k,args),true);}
    public static int progress(CompoundTag d){int f=d.getInt("WaylineFlags");return Integer.bitCount(f&19)+((f&12)!=0?1:0);}
    public static boolean ready(int flags){return (flags&3)==3&&(flags&12)!=0&&(flags&16)!=0;}
    private static boolean got(CompoundTag d,int bit){return (d.getInt("WaylineFlags")&bit)!=0;}
    public static int guide(CompoundTag d) {
        if(d.getBoolean("WaylineAwarded"))return 5;
        if(!got(d,1))return 0;
        if(!got(d,2))return 1;
        if(!got(d,4)&&!got(d,8))return 2;
        return d.contains("WaylineSite")?4:3;
    }
    private static void add(CompoundTag d,int bit){d.putInt("WaylineFlags",d.getInt("WaylineFlags")|bit);}
    private static boolean request(ServerPlayer p,Item item){return p.isShiftKeyDown()&&p.getMainHandItem().is(item);}
    private static void note(ServerPlayer p,String k){p.sendSystemMessage(text(k));}
    private static void ring(ServerPlayer p,float pitch){
        p.serverLevel().playSound(null,p.blockPosition(),SIGNAL,SoundSource.BLOCKS,.7f,pitch);
    }
    public static boolean archive(ServerPlayer p){
        if(!request(p,ArchiveItems.LENS))return false;
        var d=ReachState.progress(p).copy();
        if(!d.getBoolean("ArchiveAwarded")||!d.getBoolean("KilnWon")){say(p,"need_both");return true;}
        add(d,1);
        ReachState.update(p,d);note(p,"archive_record");ring(p,.85f);return true;
    }
    public static boolean kiln(ServerPlayer p){
        if(!request(p,Kiln.MOORING))return false;
        var d=ReachState.progress(p).copy();
        if(!got(d,1)){say(p,"archive_first");return true;}
        add(d,2);
        ReachState.update(p,d);note(p,"kiln_record");ring(p,1.18f);return true;
    }

    /** Opt-in sampling at map-open only. No movement listener, shared scan or per-tick player storage. */
    public static void observe(ServerPlayer p){
        if(!ReachTravel.inReach(p.serverLevel()))return;
        var d=ReachState.progress(p).copy();
        if(got(d,4)&&d.contains("WaylineSite")&&d.contains("WaylineGauges")&&!got(d,16)){
            measureGauge(p,d);return;
        }
        if(!got(d,2)||got(d,4)||got(d,8))return;
        var pos=p.blockPosition();
        var r=ReachRoute.at(p.serverLevel(),pos);
        boolean wet=r==ReachRoute.REED&&p.isInWater();
        boolean high=r==ReachRoute.IRON&&p.serverLevel().canSeeSky(pos)&&p.onGround();
        if(!wet&&!high){
            if(r==ReachRoute.REED)say(p,"wade_hint");
            return;
        }
        String key=wet?"WaylineReedSample":"WaylineIronSample";
        var past=BlockPos.of(d.getLong(key));
        var distance=WaterTransect.reading(past.getX(),past.getZ(),pos.getX(),pos.getZ());
        if(!d.contains(key)||(wet?distance==WaterTransect.Distance.RESTART:past.distSqr(pos)>400*400)) {
            d.putLong(key,pos.asLong());ReachState.update(p,d);
            say(p,wet?"first_water":"first_ridge");return;
        }
        if(wet&&distance==WaterTransect.Distance.ACCEPT || high&&Math.abs(pos.getY()-past.getY())>=10&&pos.distSqr(past)>=12*12) {
            add(d,wet?4:8);ReachState.update(p,d);
            say(p,wet?"registered_water":"registered_ridge");ring(p,1.43f);
        } else if(wet){
            int gap=(int)Math.floor(Math.hypot((long)past.getX()-pos.getX(),(long)past.getZ()-pos.getZ()));
            say(p,"water_gap",gap);
        } else say(p,"first_ridge");
    }

    private static void measureGauge(ServerPlayer p,CompoundTag d){
        var a=BlockPos.of(d.getLong("WaylineSite"));
        var q=p.blockPosition().subtract(a);
        int read=WaterTransect.gauge(q.getX(),q.getY(),q.getZ(),p.isInWater());
        // A visit is an intentional chart reading. No per-tick polls or permanent world edits.
        int held=d.getInt("WaylineGauges"), next=WaterTransect.advance(held,read);
        if(next!=held){
            d.putInt("WaylineGauges",next);ReachState.update(p,d);
            note(p,next==1?"first_staff":"second_staff");ring(p,next==1?1.03f:1.32f);
        } else if(read!=0) say(p,held==2?"both_staff":held==0?"upper_first":"lower_next");
    }

    public static String journal(CompoundTag d) {
        if(guide(d)==2&&d.contains("WaylineReedSample")) return "field_book";
        if(guide(d)!=4||!got(d,4))return "guide"+guide(d);
        if(got(d,16))return "join_book";
        if(!d.contains("WaylineGauges"))return "west_book";
        return switch(d.getInt("WaylineGauges")){
            case 0 -> "upper_book"; case 1 -> "lower_book"; default -> "end_book";
        };
    }

    public static boolean listen(ServerPlayer p){
        if(!ReachTravel.inReach(p.serverLevel()))return false;
        var d=ReachState.progress(p);
        if(d.getBoolean("WaylineAwarded")){
            p.getCooldowns().addCooldown(ArchiveItems.CHART,100);
            com.hotsteel.finale.BellObservatory.bearing(p);return true;
        }
        // Preserve the kiln listener before the new chapter, or after the player has found this relay.
        if(!got(d,2)||d.contains("WaylineSite"))return false;
        p.getCooldowns().addCooldown(ArchiveItems.CHART,100);
        if(!got(d,4)&&!got(d,8)){
            if(ReachRoute.at(p.serverLevel(),p.blockPosition())==ReachRoute.REED)say(p,"reed_here");
            else if(d.contains(ReachFieldSurvey.regionKey(ReachRoute.REED)))say(p,"reed_known");
            else WaylineStructure.reedBearing(p);
            return true;
        }
        WaylineStructure.bearing(p);return true;
    }
    public static void use(ServerPlayer p,BlockPos at,int node){
        if(at==null||!ReachTravel.inReach(p.serverLevel())||p.isSpectator()||node<30||node>36)return;
        var d=ReachState.progress(p).copy();
        // The emergency return is not a quest gate. A lost player may leave without registering.
        if(node==36) {
            if(!p.isShiftKeyDown())say(p,"exit");
            else if(!ReachTravel.returnHome(p))say(p,"blocked");
            return;
        }
        boolean same=d.contains("WaylineSite")&&d.getLong("WaylineSite")==at.asLong();
        if(node==30){
            if(!got(d,4)&&!got(d,8)){say(p,"choose_route");return;}
            if(!same){d.remove("WaylineGauges");d.putLong("WaylineSite",at.asLong());d.remove("WaylineTune");d.remove("WaylineUntil");
                d.putInt("WaylineFlags",d.getInt("WaylineFlags")&~16);ReachState.update(p,d);}
            note(p,"station");return;
        }
        if(!same){say(p,"start_station");return;}
        boolean wet=got(d,4);
        long n=p.serverLevel().getGameTime();
        if(node==31||node==33) {
            if(wet!=(node==31)){say(p,wet?"prefer_water":"prefer_ridge");return;}
            if(wet&&!p.isInWater()||!wet&&!p.getMainHandItem().isEmpty()){say(p,wet?"wet_tune":"empty_tune");return;}
            if(wet) {
                if(got(d,16)){say(p,"path_done");return;}
                if(!d.contains("WaylineGauges"))d.putInt("WaylineGauges",0);
                d.putInt("WaylineTune",31);d.remove("WaylineUntil");
                ReachState.update(p,d);note(p,journal(d));ring(p,.9f);return;
            }
            d.putInt("WaylineTune",node);d.putLong("WaylineUntil",n+900);
            ReachState.update(p,d);say(p,"path_live");ring(p,.9f);return;
        }
        if(node==32||node==34) {
            if(wet!=(node==32)){say(p,wet?"prefer_water":"prefer_ridge");return;}
            if(wet&&got(d,16)){say(p,"path_done");return;}
            boolean surveying=wet&&d.contains("WaylineGauges");
            // A 5.4 save with an unexpired pulse may finish the old hop once.
            if(d.getInt("WaylineTune")!=node-1||!surveying&&d.getLong("WaylineUntil")<n){say(p,"path_reset");return;}
            if(surveying&&d.getInt("WaylineGauges")<2){say(p,journal(d));return;}
            if(wet&&!p.isShiftKeyDown()||!wet&&!request(p,ArchiveItems.LENS)){say(p,wet?"wet_end":"lens_end");return;}
            add(d,16);d.remove("WaylineGauges");d.remove("WaylineUntil");d.remove("WaylineTune");ReachState.update(p,d);say(p,"path_done");ring(p,1.25f);return;
        }
        if(!ready(d.getInt("WaylineFlags"))){say(p,"unfinished");return;}
        if(d.getBoolean("WaylineAwarded")) {
            if(request(p,ModItems.MOLTEN_SHARD)&&p.getMainHandItem().getCount()>=8&&
              !p.getInventory().contains(new ItemStack(LODESTONE))&&d.getLong("WaylineRecovered")<=n) {
                if(!p.isCreative())p.getMainHandItem().shrink(8);
                d.putLong("WaylineRecovered",n+24000);d.putLong("WaylineHome",at.asLong());ReachState.update(p,d);
                grant(p);say(p,"recovered");
            } else {d.putLong("WaylineHome",at.asLong());ReachState.update(p,d);say(p,"already");}
            return;
        }
        d.putBoolean("WaylineAwarded",true);d.putLong("WaylineHome",at.asLong());ReachState.update(p,d);
        grant(p);note(p,"finished");ring(p,1.45f);
        p.sendSystemMessage(com.hotsteel.finale.LastBell.text("second_echo"));
        var a=p.serverLevel().getServer().getAdvancements().get(HotSteel.id("wayline_complete"));
        if(a!=null)p.getAdvancements().award(a,"sealed");
    }

    private static void grant(ServerPlayer p){
        var stack=new ItemStack(LODESTONE);
        if(!p.addItem(stack))p.drop(stack,false);
    }
    static BlockPos landing(BlockPos at){return at.offset(2,1,14);}

    private static final class Lodestone extends Item{
        Lodestone(){super(new Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());}
        @Override public InteractionResultHolder<ItemStack> use(Level l,Player player,InteractionHand hand) {
            var item=player.getItemInHand(hand);
            if(!(player instanceof ServerPlayer p))return InteractionResultHolder.success(item);
            if(!p.isShiftKeyDown()) {
                SurveySnapshot.open(p);return InteractionResultHolder.success(item);
            }
            var d=ReachState.progress(p);
            if(!ReachTravel.inReach(p.serverLevel())||!d.contains("WaylineHome")){say(p,"need_home");return InteractionResultHolder.fail(item);}
            if(p.getCooldowns().isOnCooldown(this)||p.getLastHurtByMob()!=null&&p.tickCount-p.getLastHurtByMobTimestamp()<120){
                say(p,"unsafe");return InteractionResultHolder.fail(item);
            }
            var at=landing(BlockPos.of(d.getLong("WaylineHome")));var w=p.serverLevel();
            if(!w.getWorldBorder().isWithinBounds(at)){say(p,"blocked");return InteractionResultHolder.fail(item);}
            ItemStack fuel=ItemStack.EMPTY;
            for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).is(ModItems.MOLTEN_SHARD)) {
                fuel=p.getInventory().getItem(i);break;
            }
            if(fuel.isEmpty()&&!p.isCreative()){say(p,"fuel");return InteractionResultHolder.fail(item);}
            w.getChunkAt(at);
            if(!w.getBlockState(at).isAir()||!w.getBlockState(at.above()).isAir()||!w.getBlockState(at.below()).isSolid()||
                !w.getFluidState(at.below()).isEmpty()){say(p,"blocked");return InteractionResultHolder.fail(item);}
            if(p.changeDimension(new DimensionTransition(w,Vec3.atBottomCenterOf(at),Vec3.ZERO,180,0,DimensionTransition.DO_NOTHING))==null)
                return InteractionResultHolder.fail(item);
            if(!p.isCreative())fuel.shrink(1);
            p.getCooldowns().addCooldown(this,240);ring(p,1);return InteractionResultHolder.success(item);
        }
    }
}
