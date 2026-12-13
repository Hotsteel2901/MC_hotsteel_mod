package com.hotsteel.kiln;

import com.hotsteel.frontier.ReachBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.*;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import java.util.*;

public final class SiltBell extends Monster {
    static final float HEALTH=126;
    private static final EntityDataAccessor<Integer> STAGE=SynchedEntityData.defineId(SiltBell.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COUNT=SynchedEntityData.defineId(SiltBell.class,EntityDataSerializers.INT);
    private final ServerBossEvent bar=new ServerBossEvent(getDisplayName(),BossEvent.BossBarColor.YELLOW,BossEvent.BossBarOverlay.NOTCHED_12);
    private final Set<UUID> roster=new LinkedHashSet<>();
    private BlockPos anchor;
    private Vec3 strikePoint=Vec3.ZERO;
    private int rest=76, idle, turn;

    public SiltBell(EntityType<? extends SiltBell> type,Level world) {
        super(type,world);setPersistenceRequired();setNoGravity(true);xpReward=0;
    }
    static AttributeSupplier.Builder stats() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,HEALTH)
            .add(Attributes.ARMOR,2).add(Attributes.KNOCKBACK_RESISTANCE,1).add(Attributes.MOVEMENT_SPEED,0);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);b.define(STAGE,1);b.define(COUNT,0);
    }
    public int stage(){return entityData.get(STAGE);}
    public int warning(){return entityData.get(COUNT);}
    BlockPos anchor(){return anchor;}
    void bind(BlockPos at){anchor=at.immutable();}
    public static float floor(int stage){return switch(stage){case 1->HEALTH*2/3;case 2->HEALTH/3;default->0f;};}
    public static int requiredVent(int stage){return switch(stage){case 1->26;case 2->27;default->-1;};}
    boolean locked(){return stage()<3&&getHealth()<=floor(stage());}

    void enlist(ServerPlayer p) {
        if(anchor==null||!Kiln.qualified(p,anchor)||!Kiln.activePlayer(p,anchor)){Kiln.say(p,"unprimed");return;}
        if(roster.contains(p.getUUID())){Kiln.say(p,"enlisted");return;}
        if(roster.size()>=32){Kiln.say(p,"full");return;}
        roster.add(p.getUUID());Kiln.say(p,"joined");
    }

    void vent(ServerPlayer who,int station) {
        if(!roster.contains(who.getUUID())||!Kiln.activePlayer(who,anchor)){Kiln.say(who,"not_enlisted");return;}
        if(!locked()||station!=requiredVent(stage())){Kiln.say(who,"wrong_vent");return;}
        phase(stage()+1);
        resetWarning(0);rest=65;
        var w=who.serverLevel();
        Kiln.noise(w,Kiln.position(anchor,station),Kiln.RELEASE,1.15f);
        nearby(w).forEach(p->Kiln.say(p,"freed"+stage()));
    }

    private void phase(int n) {
        entityData.set(STAGE,n);
        bar.setColor(switch(n){case 2->BossEvent.BossBarColor.BLUE;case 3->BossEvent.BossBarColor.PURPLE;default->BossEvent.BossBarColor.YELLOW;});
    }
    private void resetWarning(int t){entityData.set(COUNT,t);}
    private List<ServerPlayer> nearby(ServerLevel w){return w.players().stream().filter(p->Kiln.activePlayer(p,anchor)).toList();}
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);if(anchor!=null&&Kiln.activePlayer(p,anchor))bar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
    @Override public void remove(RemovalReason r){bar.removeAllPlayers();super.remove(r);}

    @Override public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        if(anchor!=null)t.putLong("Kiln",anchor.asLong());
        t.putInt("Phase",stage());t.putInt("Turn",turn);
        ListTag ids=new ListTag();for(UUID u:roster) ids.add(NbtUtils.createUUID(u));t.put("Crew",ids);
    }
    @Override public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        if(t.contains("Kiln")) bind(BlockPos.of(t.getLong("Kiln")));
        phase(Math.clamp(t.getInt("Phase"),1,3));turn=t.getInt("Turn")&31;
        roster.clear();
        for(Tag entry:t.getList("Crew",Tag.TAG_INT_ARRAY)) {
            if(entry instanceof IntArrayTag a&&a.size()==4) roster.add(NbtUtils.loadUUID(a));
            if(roster.size()==32) break;
        }
    }

    @Override public boolean isPushable(){return false;}

    @Override public boolean hurt(DamageSource source,float amount) {
        if(anchor==null)return super.hurt(source,amount);
        if(!(source.getEntity() instanceof ServerPlayer p)||!roster.contains(p.getUUID())||!Kiln.activePlayer(p,anchor)||locked())return false;
        float before=getHealth();
        boolean result=super.hurt(source,stage()<3?Math.min(amount,before-floor(stage())):amount);
        if(stage()<3&&getHealth()<=floor(stage())+.5f&&before>floor(stage())) {
            setHealth(floor(stage()));resetWarning(0);rest=42;
            nearby(p.serverLevel()).forEach(x->Kiln.say(x,"locked"+stage()));
        }
        return result;
    }

    @Override public void die(DamageSource source) {
        if(anchor!=null&&stage()==3&&source.getEntity() instanceof ServerPlayer player&&roster.contains(player.getUUID())) {
            for(var p:nearby(player.serverLevel())) if(roster.contains(p.getUUID())&&Kiln.qualified(p,anchor)) Kiln.award(p,anchor);
        }
        bar.removeAllPlayers();super.die(source);
    }

    @Override public void aiStep() {
        super.aiStep();
        if(!(level() instanceof ServerLevel w)||!isAlive()) return;
        if(anchor==null){discard();return;} // no free-standing boss/reward via regular spawn methods
        var start=Kiln.position(anchor,24);
        if(!w.isLoaded(start)){resetWarning(0);return;} // do not generate a chunk for a running fight
        if(!w.getBlockState(start).is(ReachBlocks.CONSOLE)||distanceToSqr(Vec3.atBottomCenterOf(anchor.offset(0,1,-4)))>3*3) {
            discard();return;
        }
        var here=nearby(w);
        for(var p:List.copyOf(bar.getPlayers())) if(!here.contains(p)) bar.removePlayer(p);
        here.forEach(bar::addPlayer);
        bar.setProgress(getHealth()/getMaxHealth());
        bar.setName(Kiln.text("bar",getDisplayName(),Kiln.text((locked()?"locked":"phase")+stage())));
        var targets=here.stream().filter(p->roster.contains(p.getUUID())&&!p.isCreative()).toList();
        if(targets.isEmpty()){
            resetWarning(0);rest=55;
            // A wipe, disconnect, or retreat leaves no permanent arena lock.
            if(++idle>300){here.forEach(p->Kiln.say(p,"reset"));discard();}
            return;
        }
        idle=0;
        if(warning()>0) {
            if(warning()%4==0) mark(w);
            resetWarning(warning()-1);
            if(warning()==0){hit(w,targets);turn=(turn+1)&31;rest=stage()==3?32:69;}
        } else if(--rest<=0) {
            var target=targets.get(Math.floorMod(turn,targets.size()));
            strikePoint=target.position();
            resetWarning(pattern()==2?33:40);
            Kiln.noise(w,blockPosition(),Kiln.CALL,pattern()==1?.76f:pattern()==2?1.26f:1f);
            here.forEach(p->Kiln.say(p,"warn"+pattern()));
        }
    }

    private int pattern(){return stage()<3?stage():1+Math.floorMod(turn,3);}
    public static boolean inPatch(Vec3 at,Vec3 mark){return at.subtract(mark).horizontalDistanceSqr()<=25;}
    public static boolean inRing(Vec3 at,Vec3 center){double d=at.subtract(center).horizontalDistanceSqr();return d>=5*5&&d<=20*20;}
    private void hit(ServerLevel w,List<ServerPlayer> players) {
        for(var p:players) {
            boolean hit=switch(pattern()){
                case 1->inRing(p.position(),position())&&p.getY()<anchor.getY()+2.05;
                case 2->inPatch(p.position(),strikePoint);
                default-> w.clip(new ClipContext(position().add(0,1.75,0),p.getEyePosition(),ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE,this)).getType()==HitResult.Type.MISS;
            };
            if(hit) {
                p.hurt(damageSources().mobAttack(this),pattern()==3?9:7);
                var away=p.position().subtract(pattern()==2?strikePoint:position()).normalize();
                p.knockback(.45,-away.x,-away.z);
            }
        }
    }

    private void mark(ServerLevel w) {
        Vec3 center=pattern()==2?strikePoint:position();
        double y=anchor.getY()+1.23;
        if(pattern()==3) {
            w.sendParticles(ParticleTypes.WAX_ON,getX(),getY()+2.4,getZ(),30,.8,.7,.8,.01);return;
        }
        var particle=pattern()==1?ParticleTypes.ELECTRIC_SPARK:ParticleTypes.SPLASH;
        for(int r:pattern()==1?new int[]{5,20}:new int[]{5}) for(int n=0;n<24;n++) {
            double a=n*Math.PI/12;
            w.sendParticles(particle,center.x+r*Math.cos(a),y,center.z+r*Math.sin(a),1,.08,.06,.08,0);
        }
    }
}
