package com.hotsteel.frontier;

import com.hotsteel.HotSteel;
import com.hotsteel.registry.ModItems;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

public final class ReachFauna {
    public static final EntityType<Lamplighter> LAMPLIGHTER=Registry.register(BuiltInRegistries.ENTITY_TYPE,HotSteel.id("reach_lamplighter"),
        EntityType.Builder.<Lamplighter>of(Lamplighter::new,MobCategory.CREATURE).sized(.68f,1.05f).clientTrackingRange(8).build("reach_lamplighter"));
    public static final EntityType<Skittercoil> SKITTERCOIL=Registry.register(BuiltInRegistries.ENTITY_TYPE,HotSteel.id("reach_skittercoil"),
        EntityType.Builder.<Skittercoil>of(Skittercoil::new,MobCategory.MONSTER).sized(.77f,.68f).clientTrackingRange(8).build("reach_skittercoil"));
    private ReachFauna() {}

    public static void init() {
        FabricDefaultAttributeRegistry.register(LAMPLIGHTER,Mob.createMobAttributes().add(Attributes.MAX_HEALTH,14).add(Attributes.MOVEMENT_SPEED,.23));
        FabricDefaultAttributeRegistry.register(SKITTERCOIL,Mob.createMobAttributes().add(Attributes.MAX_HEALTH,19).add(Attributes.MOVEMENT_SPEED,.28)
            .add(Attributes.ATTACK_DAMAGE,3.5).add(Attributes.FOLLOW_RANGE,16));
        SpawnPlacements.register(LAMPLIGHTER,SpawnPlacementTypes.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            (t,w,why,pos,r)->w.getFluidState(pos).isEmpty() && w.getBlockState(pos.below()).isSolid());
        SpawnPlacements.register(SKITTERCOIL,SpawnPlacementTypes.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            (t,w,why,pos,r)->w.getDifficulty()!=Difficulty.PEACEFUL && w.getFluidState(pos).isEmpty()
                && w.getBlockState(pos.below()).isSolid() && r.nextInt(3)==0);
    }

    public static class Lamplighter extends PathfinderMob {
        public Lamplighter(EntityType<? extends Lamplighter> t,Level l) { super(t,l); }
        @Override protected void registerGoals() {
            goalSelector.addGoal(0,new FloatGoal(this));
            goalSelector.addGoal(1,new PanicGoal(this,1.25));
            goalSelector.addGoal(4,new WaterAvoidingRandomStrollGoal(this,.85));
            goalSelector.addGoal(5,new LookAtPlayerGoal(this,Player.class,6));
        }
        @Override protected InteractionResult mobInteract(Player player,InteractionHand hand) {
            if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
            ItemStack held=p.getItemInHand(hand);
            if (held.is(ModItems.MOLTEN_SHARD)) {
                if (!p.getAbilities().instabuild) held.shrink(1);
                var ration=new ItemStack(Items.BREAD,3);
                if (!p.addItem(ration)) p.drop(ration,false);
                ReachTravel.say(p,"lamplighter_trade");
            } else {
                var r=ReachRoute.at(p.serverLevel(),blockPosition());
                ReachTravel.say(p,"lamplighter",r==null?Component.translatable("dimension.hotsteel.last_reach"):
                    Component.translatable(r.key("region")));
            }
            return InteractionResult.SUCCESS;
        }
    }

    public static class Skittercoil extends PathfinderMob {
        int leap=48;
        public Skittercoil(EntityType<? extends Skittercoil> t,Level l) { super(t,l); }
        @Override protected void registerGoals() {
            goalSelector.addGoal(0,new FloatGoal(this));
            goalSelector.addGoal(2,new MeleeAttackGoal(this,1.05,true));
            goalSelector.addGoal(4,new WaterAvoidingRandomStrollGoal(this,.8));
            targetSelector.addGoal(1,new NearestAttackableTargetGoal<>(this,Player.class,true));
        }
        @Override public void aiStep() {
            super.aiStep();
            if (!(level() instanceof ServerLevel s)) return;
            if (s.getDifficulty()==Difficulty.PEACEFUL) {discard(); return;}
            var target=getTarget();
            if (target!=null && onGround() && distanceToSqr(target)<20 && --leap<=0) {
                var v=target.position().subtract(position()).normalize();
                setDeltaMovement(v.x*.62,.27,v.z*.62);
                s.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,getX(),getY()+.3,getZ(),9,.2,.1,.2,.02);
                leap=83;
            }
        }
        @Override public boolean doHurtTarget(Entity victim) {
            boolean hit=super.doHurtTarget(victim);
            if (hit && victim instanceof LivingEntity e) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,32));
            return hit;
        }
    }
}
