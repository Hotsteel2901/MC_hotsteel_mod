package com.hotsteel.client;

import com.hotsteel.client.model.AncientForgebornModel;
import com.hotsteel.client.model.EmberWispModel;
import com.hotsteel.client.model.CrucibleGolemModel;
import com.hotsteel.client.model.FoundrySpiritModel;
import com.hotsteel.client.model.SlagCrawlerModel;
import com.hotsteel.client.render.AncientForgebornRenderer;
import com.hotsteel.client.render.EmberWispRenderer;
import com.hotsteel.client.render.FireWraithRenderer;
import com.hotsteel.client.render.HotSteelArrowRenderer;
import com.hotsteel.client.render.HotSteelTridentRenderer;
import com.hotsteel.client.render.LavaGolemRenderer;
import com.hotsteel.client.render.SlagCrawlerRenderer;
import com.hotsteel.client.screen.ChronicleScreen;
import com.hotsteel.lore.Chronicle;
import com.hotsteel.registry.ModBlocks;
import com.hotsteel.registry.ModEntities;
import com.hotsteel.registry.ModItems;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;

public class HotSteelClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientRegistryAudit.register();
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
            com.hotsteel.wayline.SurveySnapshot.TYPE,(map,ctx)->ctx.client().execute(()->{
                var old=ctx.client().screen;
                ctx.client().setScreen(new WaylineMapScreen(map,old instanceof net.minecraft.client.gui.screens.inventory.BookViewScreen?old:null));
            }));
        EntityModelLayerRegistry.registerModelLayer(SiltBellRenderer.LAYER,SiltBellRenderer::bake);
        EntityRendererRegistry.register(com.hotsteel.kiln.Kiln.BELL,SiltBellRenderer::new);
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
            com.hotsteel.archive.ArchiveChartPayload.TYPE,(message,context)->context.client().execute(()->{
                var pages=net.minecraft.client.gui.screens.inventory.BookViewScreen.BookAccess.fromItem(message.book());
                if (pages!=null) context.client().setScreen(new net.minecraft.client.gui.screens.inventory.BookViewScreen(pages));
            }));
        for (var route : com.hotsteel.frontier.ReachRoute.values()) {
            EntityModelLayerRegistry.registerModelLayer(com.hotsteel.frontier.ReachGuardianModel.key(route),
                () -> com.hotsteel.frontier.ReachGuardianModel.bake(route));
            EntityRendererRegistry.register(com.hotsteel.frontier.ReachEntities.guardian(route),
                context -> new com.hotsteel.frontier.ReachGuardianRenderer(context,route));
        }
        for (boolean coil:new boolean[]{false,true}) {
            EntityModelLayerRegistry.registerModelLayer(com.hotsteel.frontier.ReachFaunaModel.key(coil),
                () -> com.hotsteel.frontier.ReachFaunaModel.bake(coil));
        }
        EntityRendererRegistry.register(com.hotsteel.frontier.ReachFauna.LAMPLIGHTER,
            context -> new com.hotsteel.frontier.ReachFaunaRenderer<>(context,false));
        EntityRendererRegistry.register(com.hotsteel.frontier.ReachFauna.SKITTERCOIL,
            context -> new com.hotsteel.frontier.ReachFaunaRenderer<>(context,true));
        Chronicle.setScreenOpener(player -> Minecraft.getInstance().setScreen(new ChronicleScreen()));

        EntityRendererRegistry.register(ModEntities.HOT_STEEL_TRIDENT, HotSteelTridentRenderer::new);
        EntityRendererRegistry.register(ModEntities.HOT_STEEL_ARROW, HotSteelArrowRenderer::new);
        EntityRendererRegistry.register(ModEntities.LAVA_BOTTLE, ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntities.LAVA_GOLEM, LavaGolemRenderer::new);
        EntityRendererRegistry.register(ModEntities.FIRE_WRAITH, FireWraithRenderer::new);
        EntityRendererRegistry.register(ModEntities.SLAG_CRAWLER, SlagCrawlerRenderer::new);
        EntityRendererRegistry.register(ModEntities.EMBER_WISP, EmberWispRenderer::new);
        EntityRendererRegistry.register(ModEntities.ANCIENT_FORGEBORN, AncientForgebornRenderer::new);

        EntityModelLayerRegistry.registerModelLayer(CrucibleGolemModel.LAYER, CrucibleGolemModel::createLayer);
        EntityModelLayerRegistry.registerModelLayer(FoundrySpiritModel.LAYER, FoundrySpiritModel::createLayer);
        EntityModelLayerRegistry.registerModelLayer(SlagCrawlerModel.LAYER_LOCATION,
            SlagCrawlerModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(EmberWispModel.LAYER_LOCATION,
            EmberWispModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(AncientForgebornModel.LAYER_LOCATION,
            AncientForgebornModel::createBodyLayer);

        // Transparent & cutout render layers (including EMBER_LEAVES and MOLTEN_BRAZIER).
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.MOLTEN_GLASS, RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.MOLTEN_PORTAL, RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.EMBER_LEAVES, RenderType.cutoutMipped());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.MOLTEN_ALTAR, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.MOLTEN_BRAZIER, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.HOT_STEEL_LANTERN, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.MOLTEN_LANTERN, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.HOT_STEEL_CHAIN, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.MOLTEN_STEEL_CHAIN, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.HOT_STEEL_LADDER, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.HOT_STEEL_DOOR, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.HOT_STEEL_TRAPDOOR, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.HOT_STEEL_FENCE, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.HOT_STEEL_PRESSURE_PLATE, RenderType.cutout());

        ResourceLocation pull = ResourceLocation.withDefaultNamespace("pull");
        ResourceLocation pulling = ResourceLocation.withDefaultNamespace("pulling");
        ResourceLocation charged = ResourceLocation.withDefaultNamespace("charged");
        ResourceLocation firework = ResourceLocation.withDefaultNamespace("firework");
        ResourceLocation blocking = ResourceLocation.withDefaultNamespace("blocking");

        registerBowProperties(ModItems.HOT_STEEL_BOW, pull, pulling);
        registerBowProperties(ModItems.MOLTEN_STEEL_BOW, pull, pulling);

        // Crossbow
        ItemProperties.register(ModItems.HOT_STEEL_CROSSBOW, pull, (stack, level, entity, seed) -> {
            if (entity == null || CrossbowItem.isCharged(stack)) {
                return 0.0f;
            }
            return (float) (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks())
                / CrossbowItem.getChargeDuration(stack, entity);
        });
        ItemProperties.register(ModItems.HOT_STEEL_CROSSBOW, pulling, (stack, level, entity, seed) ->
            entity != null && entity.isUsingItem() && entity.getUseItem() == stack
                && !CrossbowItem.isCharged(stack) ? 1.0f : 0.0f);
        ItemProperties.register(ModItems.HOT_STEEL_CROSSBOW, charged, (stack, level, entity, seed) ->
            CrossbowItem.isCharged(stack) ? 1.0f : 0.0f);
        ItemProperties.register(ModItems.HOT_STEEL_CROSSBOW, firework, (stack, level, entity, seed) -> {
            ChargedProjectiles cp = stack.get(DataComponents.CHARGED_PROJECTILES);
            return cp != null && cp.contains(Items.FIREWORK_ROCKET) ? 1.0f : 0.0f;
        });

        // Shields: raise-to-front pose when blocking
        registerShieldProperties(ModItems.HOT_STEEL_SHIELD, blocking);
        registerShieldProperties(ModItems.MOLTEN_STEEL_SHIELD, blocking);
    }

    private static void registerBowProperties(Item bow, ResourceLocation pull, ResourceLocation pulling) {
        ItemProperties.register(bow, pull, (stack, level, entity, seed) -> {
            if (entity == null || entity.getUseItem() != stack) {
                return 0.0f;
            }
            return (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / 20.0f;
        });
        ItemProperties.register(bow, pulling, (stack, level, entity, seed) ->
            entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0f : 0.0f);
    }

    private static void registerShieldProperties(Item shield, ResourceLocation blocking) {
        ItemProperties.register(shield, blocking, (stack, level, entity, seed) ->
            entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0f : 0.0f);
    }
}
