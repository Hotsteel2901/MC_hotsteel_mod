package com.hotsteel.client;

import com.hotsteel.HotSteel;
import com.hotsteel.registry.ModCreativeTab;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;

final class ClientRegistryAudit {
    private ClientRegistryAudit() {}

    static void register() {
        if (!Boolean.getBoolean("hotsteel.audit")) return;
        ClientPlayConnectionEvents.JOIN.register((handler,sender,client)->client.execute(()->audit(client)));
    }

    private static void audit(Minecraft client) {
        var world=client.level;
        if (world==null || client.player==null) return;
        var models=client.getModelManager();
        var missing=models.getMissingModel();
        CreativeModeTabs.tryRebuildTabContents(world.enabledFeatures(),true,world.registryAccess());
        var inTab=new java.util.HashSet<net.minecraft.world.item.Item>();
        ModCreativeTab.HOT_STEEL_TAB.getDisplayItems().forEach(s->inTab.add(s.getItem()));
        HotSteel.LOGGER.info("CLIENT_AUDIT_BEGIN");
        for (var id:BuiltInRegistries.ITEM.keySet().stream().filter(k->k.getNamespace().equals(HotSteel.MOD_ID)).sorted().toList()) {
            var item=BuiltInRegistries.ITEM.get(id);
            var stack=new ItemStack(item);
            boolean model=client.getItemRenderer().getModel(stack,world,client.player,0)!=missing;
            HotSteel.LOGGER.info("CLIENT_AUDIT|item|{}|model={}|creative={}|language={}",id,model,inTab.contains(item),
                Language.getInstance().has(item.getDescriptionId()));
        }
        for (var id:BuiltInRegistries.BLOCK.keySet().stream().filter(k->k.getNamespace().equals(HotSteel.MOD_ID)).sorted().toList()) {
            var block=BuiltInRegistries.BLOCK.get(id);
            int states=block.getStateDefinition().getPossibleStates().size();
            long present=block.getStateDefinition().getPossibleStates().stream()
                .filter(s->models.getBlockModelShaper().getBlockModel(s)!=missing).count();
            HotSteel.LOGGER.info("CLIENT_AUDIT|block|{}|models={}/{}|language={}",id,present,states,
                Language.getInstance().has(block.getDescriptionId()));
        }
        HotSteel.LOGGER.info("CLIENT_AUDIT_END");
    }
}
