package com.hotsteel.frontier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class ReachConsoleEntity extends BlockEntity {
    private ReachRoute route;
    private int node;
    private int rotation;
    private BlockPos archive;
    public ReachConsoleEntity(BlockPos pos,BlockState state) { super(ReachBlocks.CONSOLE_ENTITY,pos,state); }
    public ReachRoute route() { return route; }
    public int node() { return node; }
    public BlockPos archive() { return archive; }
    public void configureArchive(ReachRoute route,int node,BlockPos at) {
        archive=at.immutable();
        configure(route,node,0);
    }

    public void configure(ReachRoute route,int node,int rotation) {
        this.route=route; this.node=node; this.rotation=rotation;
        setChanged();
    }

    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider registries) {
        super.saveAdditional(tag,registries);
        if (route!=null) tag.putString("Route",route.id);
        tag.putInt("Node",node);
        tag.putInt("Rotation",rotation);
        if (archive!=null) tag.putLong("ArchiveAnchor",archive.asLong());
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider registries) {
        super.loadAdditional(tag,registries);
        route=ReachRoute.read(tag.getString("Route"));
        archive=tag.contains("ArchiveAnchor")?BlockPos.of(tag.getLong("ArchiveAnchor")):null;
        node=Math.clamp(tag.getInt("Node"),0,archive==null?ReachExpedition.RESOLVE:com.hotsteel.finale.LastBell.LAST);
        rotation=Math.floorMod(tag.getInt("Rotation"),4);
    }

    public void use(ServerPlayer p) {
        var world=p.serverLevel();
        if (route==null || !ReachTravel.inReach(world) || p.isSpectator()) return;
        if (node>=com.hotsteel.finale.LastBell.FIRST) { com.hotsteel.finale.LastBell.use(p,archive,node); return; }
        if (node>=30) { com.hotsteel.wayline.Wayline.use(p,archive,node); return; }
        if (node>=20) { com.hotsteel.kiln.Kiln.use(p,archive,node); return; }
        if (node>=9) { com.hotsteel.archive.ArchiveJournal.use(p,archive,route,node); return; }
        if (node>=ReachExpedition.FIRST) { ReachFieldSurvey.contact(p,route,worldPosition,node); return; }
        ReachFieldSurvey.sight(p,route,worldPosition);
        if (node==4) {
            if (p.isShiftKeyDown() && p.getMainHandItem().is(com.hotsteel.registry.ModItems.MOLTEN_SHARD)) recoverMark(p);
            else if (p.getMainHandItem().is(ReachItems.HEARTH_DIAL)) HearthDialItem.bind(p,route,worldPosition);
            else if (p.getMainHandItem().is(ReachItems.FIELD_FOLIO)) campSupply(p);
            else rest(p);
            return;
        }
        if (node==0) {
            ReachTravel.say(p,"briefing",Component.translatable(route.key("region")),
                route.sequence.toUpperCase(java.util.Locale.ROOT));
            if (ReachState.rank(p,route)==0) ReachState.rank(p,route,1);
            p.displayClientMessage(Component.translatable(route.key("briefing")),false);
            return;
        }
        int step=ReachState.rank(p,route);
        if (step==0) { ReachTravel.say(p,"begin_first"); return; }
        if (node==1 || node==2) {
            if (step>route.sequence.length()) {
                ReachTravel.say(p,"circuit_armed");
                return;
            }
            char contact=node==1?'a':'b';
            if (route==ReachRoute.IRON && node==2 && !p.isShiftKeyDown()) {
                ReachTravel.say(p,"iron_ground");
                return;
            }
            if (route==ReachRoute.GLASS && node==2 && !p.getMainHandItem().isEmpty()) {
                ReachTravel.say(p,"glass_empty");
                return;
            }
            if (route==ReachRoute.FROST && node==2 && !p.getInventory()
                .contains(new ItemStack(com.hotsteel.registry.ModItems.MOLTEN_SHARD))) {
                ReachTravel.say(p,"frost_charge");
                return;
            }
            var journal=ReachState.progress(p);
            if (route==ReachRoute.REED && step>1 && journal.getLong("ReedUntil")<world.getGameTime()) {
                ReachState.rank(p,route,1);
                ReachTravel.say(p,"reed_time");
                return;
            }
            if (nextContact(route,step,contact)==step+1) {
                if (route==ReachRoute.REED && step==1) {
                    var staged=journal.copy(); staged.putLong("ReedUntil",world.getGameTime()+1000L);
                    ReachState.update(p,staged);
                }
                ReachState.rank(p,route,step+1);
                world.playSound(null,worldPosition,com.hotsteel.registry.ModSounds.FORGE_RING,
                    SoundSource.BLOCKS,.7f,.8f+step*.17f);
                ReachTravel.say(p,"circuit_step",step,route.sequence.length());
            } else {
                ReachState.rank(p,route,1);
                ReachTravel.say(p,"circuit_reset");
            }
            return;
        }
        if (!ready(route,step,ReachState.marks(p),p.getInventory().contains(new ItemStack(ReachItems.CONFLUENCE_RING)))) {
            ReachTravel.say(p,route==ReachRoute.HEART && step>route.sequence.length() ? "ring_needed" : "circuit_needed");
            return;
        }
        if (world.getDifficulty()==net.minecraft.world.Difficulty.PEACEFUL) {
            ReachTravel.say(p,"difficulty");
            return;
        }
        var existing=world.getEntitiesOfClass(ReachGuardian.class,new AABB(worldPosition).inflate(22),
            e->e.isAlive() && worldPosition.equals(e.anchor()));
        if (!existing.isEmpty()) { ReachTravel.say(p,"guardian_active"); return; }
        ReachGuardian boss=ReachEntities.guardian(route).create(world);
        if (boss==null) return;
        BlockPos pad=worldPosition.offset(ReachDungeon.rotX(0,-3,rotation),0,ReachDungeon.rotZ(0,-3,rotation));
        boss.moveTo(pad.getX()+.5,pad.getY()+.05,pad.getZ()+.5,0,0);
        boss.anchor(worldPosition,p.getUUID());
        if (!world.noCollision(boss) || !world.addFreshEntity(boss)) {
            ReachTravel.say(p,"guardian_obstructed");
            return;
        }
        boss.setTarget(p);
        ReachTravel.say(p,"guardian_ready",boss.getDisplayName());
    }

    private void campSupply(ServerPlayer p) {
        var data=ReachState.progress(p);
        long now=p.serverLevel().getGameTime();
        if ((data.getInt("FieldSeals")&ReachFieldSurvey.ALL)!=ReachFieldSurvey.ALL || data.getLong("FreeCamp")>now) {
            ReachTravel.say(p,"field_no_camp"); return;
        }
        var next=data.copy(); next.putLong("FreeCamp",now+24000L);
        ReachState.update(p,next);
        ReachFieldSurvey.grant(p,new ItemStack(net.minecraft.world.item.Items.BREAD,4));
        if (!p.getInventory().contains(new ItemStack(ReachItems.RETURN_COIL)))
            ReachFieldSurvey.grant(p,new ItemStack(ReachItems.RETURN_COIL));
        p.addEffect(new MobEffectInstance(MobEffects.REGENERATION,200));
        ReachTravel.say(p,"field_camp");
    }

    private void recoverMark(ServerPlayer p) {
        var journal=ReachState.progress(p);
        var mark=ReachItems.mark(route);
        var charge=p.getMainHandItem();
        boolean missingMark=!p.getInventory().contains(new ItemStack(mark));
        boolean missingCore=route==ReachRoute.HEART && !p.getInventory().contains(new ItemStack(ReachItems.STEWARD_CORE));
        if ((ReachState.marks(p)&(1<<route.ordinal()))==0 || !missingMark && !missingCore || charge.getCount()<6) {
            ReachTravel.say(p,"recover_conditions");
            return;
        }
        long now=p.serverLevel().getGameTime();
        String key="Recovered_"+route.id;
        if (journal.getLong(key)>now) { ReachTravel.say(p,"recover_wait"); return; }
        var next=journal.copy(); next.putLong(key,now+24000);
        ReachState.update(p,next);
        if (!p.getAbilities().instabuild) charge.shrink(6);
        if (missingMark) {
            var replacement=new ItemStack(mark);
            if (!p.addItem(replacement)) p.drop(replacement,false);
        }
        if (missingCore) {
            var replacement=new ItemStack(ReachItems.STEWARD_CORE);
            if (!p.addItem(replacement)) p.drop(replacement,false);
        }
        ReachTravel.say(p,"recover_ok");
    }

    private void rest(ServerPlayer p) {
        ItemStack charge=p.getMainHandItem();
        if (!charge.is(com.hotsteel.registry.ModItems.MOLTEN_SHARD)) {
            p.displayClientMessage(Component.translatable(route.key("briefing")),false);
            ReachTravel.say(p,"rest_charge");
            return;
        }
        var now=p.serverLevel().getGameTime();
        var saved=ReachState.progress(p);
        if (saved.getLong("LastRest")>now) {
            ReachTravel.say(p,"rest_wait");
            return;
        }
        CompoundTag newState=saved.copy();
        newState.putLong("LastRest",now+1400);
        ReachState.update(p,newState);
        if (!p.getAbilities().instabuild) charge.shrink(1);
        switch(route) {
            case REED -> p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,1200));
            case GLASS -> p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,1200));
            case FROST -> p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,1200));
            case IRON -> p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,1200));
            case HEART -> p.addEffect(new MobEffectInstance(MobEffects.REGENERATION,220));
        }
        p.serverLevel().playSound(null,worldPosition,com.hotsteel.registry.ModSounds.FORGE_LEGACY,
            SoundSource.BLOCKS,.7f,1);
        ReachTravel.say(p,"rest_ready",Component.translatable(route.key("region")));
    }

    public static int nextContact(ReachRoute route,int step,char contact) {
        if (step<1 || step>route.sequence.length()) return step;
        return route.sequence.charAt(step-1)==contact?step+1:1;
    }

    public static boolean ready(ReachRoute route,int step,int marks,boolean ring) {
        return step>route.sequence.length() && (route!=ReachRoute.HEART || ring && (marks&15)==15);
    }
}
