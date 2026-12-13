package com.hotsteel.frontier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import java.util.UUID;

public final class ReachGuardian extends Monster {
    public final ReachRoute route;
    private final ServerBossEvent bar;
    private static final EntityDataAccessor<Integer> WARN = SynchedEntityData.defineId(ReachGuardian.class,EntityDataSerializers.INT);
    private BlockPos anchor;
    private UUID owner;
    private int delay=68;
    private int idle;
    private int turn;
    private Vec3 mark=Vec3.ZERO;
    private Vec3 aim=Vec3.ZERO;

    public ReachGuardian(EntityType<? extends ReachGuardian> type,Level world,ReachRoute route) {
        super(type,world);
        this.route=route;
        this.bar=new ServerBossEvent(getDisplayName(),switch(route) {
            case REED -> BossEvent.BossBarColor.GREEN;
            case GLASS -> BossEvent.BossBarColor.PURPLE;
            case FROST -> BossEvent.BossBarColor.BLUE;
            case IRON -> BossEvent.BossBarColor.YELLOW;
            case HEART -> BossEvent.BossBarColor.RED;
        },BossEvent.BossBarOverlay.NOTCHED_10);
        setPersistenceRequired();
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(WARN,0);
    }

    public int warning() { return entityData.get(WARN); }
    public BlockPos anchor() { return anchor; }
    public void anchor(BlockPos pos, UUID summonOwner) { anchor=pos.immutable(); owner=summonOwner; }

    public static AttributeSupplier.Builder stats(ReachRoute route) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,route.health)
            .add(Attributes.MOVEMENT_SPEED,.24+route.danger*.013)
            .add(Attributes.ATTACK_DAMAGE,4+route.danger*1.3)
            .add(Attributes.ARMOR,2+route.danger)
            .add(Attributes.KNOCKBACK_RESISTANCE,.64)
            .add(Attributes.FOLLOW_RANGE,18);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0,new FloatGoal(this));
        goalSelector.addGoal(2,new MeleeAttackGoal(this,1.05,true));
        goalSelector.addGoal(5,new LookAtPlayerGoal(this,Player.class,16));
        targetSelector.addGoal(1,new NearestAttackableTargetGoal<>(this,Player.class,true));
    }

    @Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); bar.addPlayer(p); }
    @Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); bar.removePlayer(p); }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (anchor!=null) tag.putLong("Keep",anchor.asLong());
        if (owner!=null) tag.putUUID("Owner",owner);
        tag.putInt("Attack",turn);
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        anchor=tag.contains("Keep")?BlockPos.of(tag.getLong("Keep")):null;
        owner=tag.hasUUID("Owner")?tag.getUUID("Owner"):null;
        turn=Math.max(0,tag.getInt("Attack"));
    }

    @Override public boolean hurt(DamageSource src,float damage) {
        if (route==ReachRoute.GLASS && warning()>0 && warning()>14 && src.getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile) {
            return false;
        }
        if (route==ReachRoute.IRON && warning()==0 && src.getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile) damage*=.53f;
        return super.hurt(src,damage);
    }

    @Override public void aiStep() {
        super.aiStep();
        if (!(level() instanceof ServerLevel world) || !isAlive()) return;
        bar.setProgress(getHealth()/getMaxHealth());
        if (anchor!=null && (position().distanceToSqr(Vec3.atCenterOf(anchor))>18*18
            || !world.getBlockState(anchor).is(ReachBlocks.CONSOLE))) {
            bar.removeAllPlayers(); discard(); return;
        }
        LivingEntity target=getTarget();
        if (target==null || !target.isAlive() || distanceToSqr(target)>19*19) {
            if (anchor!=null && ++idle>600) { bar.removeAllPlayers(); discard(); }
            entityData.set(WARN,0);
            return;
        }
        idle=0;
        if (warning()>0) {
            getNavigation().stop();
            if (warning()%4==0) telegraph(world);
            entityData.set(WARN,warning()-1);
            if (warning()==0) {
                strike(world);
                turn=(turn+1)%32;
                delay=(getHealth()<getMaxHealth()*.46f?49:78)-route.danger*3;
            }
        } else if (--delay<=0) {
            mark=target.position();
            var delta=mark.subtract(position());
            aim=new Vec3(delta.x,0,delta.z).normalize();
            entityData.set(WARN,route==ReachRoute.FROST?36:27);
            world.playSound(null,blockPosition(),ReachSounds.call(pattern()),
                SoundSource.HOSTILE,.72f,1f);
        }
    }

    private ReachRoute pattern() {
        return route==ReachRoute.HEART ? ReachRoute.values()[Math.floorMod(turn,4)] : route;
    }

    private void telegraph(ServerLevel s) {
        ReachRoute pattern=pattern();
        if (pattern==ReachRoute.REED || pattern==ReachRoute.GLASS) {
            for (int i=1;i<=9;i++) {
                Vec3 p=position().add(aim.scale(i));
                s.sendParticles(pattern==ReachRoute.REED?ParticleTypes.SPLASH:ParticleTypes.END_ROD,p.x,p.y+.16,p.z,2,.17,.08,.17,0);
            }
        } else {
            double r=pattern==ReachRoute.FROST?4.4:5.4;
            Vec3 center=pattern==ReachRoute.FROST?mark:position();
            for (int i=0;i<12;i++) {
                double theta=i*Math.PI/6;
                s.sendParticles(pattern==ReachRoute.FROST?ParticleTypes.SNOWFLAKE:ParticleTypes.ELECTRIC_SPARK,
                    center.x+Math.cos(theta)*r,center.y+.22,center.z+Math.sin(theta)*r,2,.04,.05,.04,0);
            }
        }
    }

    private void strike(ServerLevel s) {
        ReachRoute pattern=pattern();
        s.playSound(null,blockPosition(),com.hotsteel.registry.ModSounds.SLAG_RAM,SoundSource.HOSTILE,.7f,1.1f);
        for (ServerPlayer p:s.getPlayers(p->p.distanceToSqr(this)<15*15 && !p.isCreative() && !p.isSpectator())) {
            if (!hasLineOfSight(p)) continue;
            Vec3 delta=p.position().subtract(position());
            if (Math.abs(delta.y)>4) continue;
            double dot=delta.x*aim.x+delta.z*aim.z;
            double cross=Math.abs(delta.x*aim.z-delta.z*aim.x);
            boolean hit=switch(pattern) {
                case REED -> dot>0 && dot<10 && cross<1.45;
                case GLASS -> dot>0 && dot<11 && cross<.68 || getHealth()<getMaxHealth()*.5f && dot>2 && dot<10 && Math.abs(cross-dot*.48)<.65;
                case FROST -> p.position().distanceToSqr(mark)<4.4*4.4;
                case IRON -> { double r=delta.horizontalDistance(); yield r>2.15 && r<5.65; }
                default -> false;
            };
            if (!hit) continue;
            p.hurt(damageSources().mobAttack(this),5+route.danger*1.25f);
            switch(pattern) {
                case REED -> p.knockback(1.1,position().x-p.getX(),position().z-p.getZ());
                case GLASS -> p.addEffect(new MobEffectInstance(MobEffects.GLOWING,100));
                case FROST -> p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,90,1));
                case IRON -> p.knockback(1.4,p.getX()-getX(),p.getZ()-getZ());
                default -> {}
            }
        }
    }

    @Override public void die(DamageSource source) {
        if (dead || isRemoved()) return;
        if (level() instanceof ServerLevel s && anchor!=null &&
            (source.getEntity() instanceof ServerPlayer || owner!=null && s.getPlayerByUUID(owner)!=null)) {
            for (ServerPlayer p:s.getPlayers(p->p.position().distanceToSqr(Vec3.atCenterOf(anchor))<21*21
                && !p.isSpectator() && ReachState.rank(p,route)>route.sequence.length())) {
                boolean first=(ReachState.marks(p)&(1<<route.ordinal()))==0;
                var reward=new ItemStack(first ? ReachItems.mark(route) : com.hotsteel.registry.ModItems.MOLTEN_SHARD,first ? 1 : 3);
                if (!p.addItem(reward)) p.drop(reward,false);
                ReachState.earn(p,route);
                if (first && route==ReachRoute.HEART) {
                    var core=new ItemStack(ReachItems.STEWARD_CORE);
                    if (!p.addItem(core)) p.drop(core,false);
                }
                ReachTravel.say(p,first ? "mark" : "replay_reward",Component.translatable(route.key("region")));
            }
        }
        bar.removeAllPlayers();
        super.die(source);
    }
}
