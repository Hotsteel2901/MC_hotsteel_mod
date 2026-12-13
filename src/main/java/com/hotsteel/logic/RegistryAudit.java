package com.hotsteel.logic;

import com.hotsteel.HotSteel;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import java.util.HashSet;
import java.util.stream.Collectors;

/** Opt-in diagnostics: no commands, network, filesystem writes, or work on ordinary startup. */
public final class RegistryAudit {
    private RegistryAudit() {}

    public static void afterStart(MinecraftServer server) {
        if (!Boolean.getBoolean("hotsteel.audit")) return;
        var mode=server.isDedicatedServer()?"dedicated":"integrated";
        HotSteel.LOGGER.info("REGISTRY_AUDIT_BEGIN|{}",mode);
        BuiltInRegistries.REGISTRY.forEach(RegistryAudit::registry);
        server.registryAccess().registries().forEach(e->registry(e.value()));
        server.getAllLevels().forEach(level->{
            var id=level.dimension().location();
            if (id.getNamespace().equals(HotSteel.MOD_ID))
                HotSteel.LOGGER.info("REGISTRY_AUDIT|dimension|{}|loaded",id);
        });
        server.getRecipeManager().getRecipes().forEach(holder->{
            if (holder.id().getNamespace().equals(HotSteel.MOD_ID))
                HotSteel.LOGGER.info("REGISTRY_AUDIT|recipe|{}|{}",holder.id(),holder.value().getClass().getSimpleName());
        });
        HotSteel.LOGGER.info("REGISTRY_AUDIT_END|{}",mode);
    }

    private static <T> void registry(Registry<T> r) {
        var raw=new HashSet<Integer>();
        r.keySet().stream().sorted().filter(id->id.getNamespace().equals(HotSteel.MOD_ID)).forEach(id->{
            var value=r.get(id);
            int n=r.getId(value);
            String extra="";
            if (value instanceof Block block) {
                var item=BuiltInRegistries.ITEM.getKey(block.asItem());
                extra="blockItem="+item+";states="+block.getStateDefinition().getPossibleStates().size()
                    +";tags="+block.builtInRegistryHolder().tags().map(t->t.location().toString()).sorted().collect(Collectors.joining(","));
            } else if (value instanceof net.minecraft.world.item.Item item) {
                var stack=new ItemStack(item);
                extra="durability="+stack.getMaxDamage()
                    +";kind="+(item instanceof BlockItem ? "BlockItem":item.getClass().getSimpleName())
                    +";tags="+item.builtInRegistryHolder().tags().map(t->t.location().toString()).sorted().collect(Collectors.joining(","));
            }
            HotSteel.LOGGER.info("REGISTRY_AUDIT|{}|{}|{}|{}|{}",
                r.key().location(),id,n,n>=0 && raw.add(n) && id.equals(r.getKey(value)),extra);
        });
    }
}
