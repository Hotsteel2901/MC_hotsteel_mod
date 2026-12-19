package com.hotsteel;

import com.hotsteel.content.entity.AncientForgebornEntity;
import com.hotsteel.content.entity.EmberWispEntity;
import com.hotsteel.content.entity.LavaGolemEntity;
import com.hotsteel.content.entity.SlagCrawlerEntity;
import com.hotsteel.logic.SuperFireResistanceHandler;
import com.hotsteel.registry.ModBlocks;
import com.hotsteel.registry.ModBlockEntities;
import com.hotsteel.registry.ModCreativeTab;
import com.hotsteel.registry.ModDimensions;
import com.hotsteel.registry.ModEffects;
import com.hotsteel.registry.ModEntities;
import com.hotsteel.registry.ModFeatures;
import com.hotsteel.registry.ModItems;
import com.hotsteel.registry.ModMaterials;
import com.hotsteel.registry.ModPotions;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HotSteel implements ModInitializer {
    public static final String MOD_ID = "hotsteel";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        com.hotsteel.registry.ModSounds.initialize();
        com.hotsteel.logic.MoltenPortalHelper.initialize();
        ModMaterials.init();
        ModBlocks.register();
        ModBlockEntities.register();
        ModEntities.register();
        ModFeatures.register();
        ModEffects.register();
        ModItems.register();
        ModPotions.register();
        com.hotsteel.frontier.ReachState.init();
        com.hotsteel.frontier.ReachSounds.init();
        com.hotsteel.frontier.ReachBlocks.init();
        com.hotsteel.frontier.ReachItems.init();
        com.hotsteel.frontier.ReachEntities.init();
        com.hotsteel.frontier.ReachFauna.init();
        com.hotsteel.frontier.ReachWorldgen.init();
        com.hotsteel.archive.ArchiveStructure.init();
        com.hotsteel.kiln.KilnStructure.init();
        com.hotsteel.kiln.Kiln.init();
        com.hotsteel.archive.ArchiveItems.init();
        com.hotsteel.archive.ArchiveChartPayload.init();
        com.hotsteel.archive.ArchiveInteractions.init();
        com.hotsteel.wayline.SurveySnapshot.init();
        com.hotsteel.wayline.WaylineStructure.init();
        com.hotsteel.wayline.Wayline.init();
        com.hotsteel.finale.BellObservatory.init();
        com.hotsteel.finale.LastBell.init();
        com.hotsteel.finale.WayfarerLedger.init();
        ModCreativeTab.register();
        FabricDefaultAttributeRegistry.register(ModEntities.LAVA_GOLEM, LavaGolemEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.FIRE_WRAITH,
            net.minecraft.world.entity.monster.Blaze.createAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.SLAG_CRAWLER,
            SlagCrawlerEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.EMBER_WISP,
            EmberWispEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.ANCIENT_FORGEBORN,
            AncientForgebornEntity.createAttributes());

        // Without explicit spawn placements the game falls back to defaults that
        // do not match these mobs; register the same ground/monster rules used by
        // vanilla Nether monsters.
        SpawnPlacements.register(ModEntities.SLAG_CRAWLER, SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            (type, level, spawnType, pos, random) ->
                Monster.checkMonsterSpawnRules(type, level, spawnType, pos, random));
        SpawnPlacements.register(ModEntities.EMBER_WISP, SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            (type, level, spawnType, pos, random) ->
                Monster.checkMonsterSpawnRules(type, level, spawnType, pos, random));
        SpawnPlacements.register(ModEntities.FIRE_WRAITH, SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            (type, level, spawnType, pos, random) ->
                Monster.checkMonsterSpawnRules(type, level, spawnType, pos, random));
        // Fire Wraiths haunt the Nether like Blazes.
        net.fabricmc.fabric.api.biome.v1.BiomeModifications.addSpawn(
            net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(
                net.minecraft.tags.BiomeTags.IS_NETHER),
            net.minecraft.world.entity.MobCategory.MONSTER,
            ModEntities.FIRE_WRAITH, 4, 1, 3);
        // Slag Crawlers swarm the Nether in packs; Ember Wisps drift alone.
        net.fabricmc.fabric.api.biome.v1.BiomeModifications.addSpawn(
            net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(
                net.minecraft.tags.BiomeTags.IS_NETHER),
            net.minecraft.world.entity.MobCategory.MONSTER,
            ModEntities.SLAG_CRAWLER, 4, 2, 4);
        net.fabricmc.fabric.api.biome.v1.BiomeModifications.addSpawn(
            net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(
                net.minecraft.tags.BiomeTags.IS_NETHER),
            net.minecraft.world.entity.MobCategory.MONSTER,
            ModEntities.EMBER_WISP, 3, 1, 2);
        SuperFireResistanceHandler.register();
        com.hotsteel.logic.HotSteelRangedHandler.register();

        // Startup sanity check: a missing/corrupt dimension JSON should be loud
        // in the log rather than a mysterious teleport failure later. Set
        // HOTSTEEL_VERIFY_WORLDGEN=1 to also generate one chunk of the realm.
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            com.hotsteel.logic.RegistryAudit.afterStart(server);
            ServerLevel realm = server.getLevel(ModDimensions.MOLTEN_REALM);
            if (realm == null) {
                LOGGER.error("Molten Realm dimension failed to load — check data/hotsteel/dimension");
                return;
            }
            LOGGER.info("Molten Realm dimension loaded: {}", realm.dimension().location());
            if (System.getenv("HOTSTEEL_VERIFY_WORLDGEN") != null) {
                realm.getChunk(0, 0);
                LOGGER.info("Molten Realm spawn chunk generated successfully");
            }
        });

        LOGGER.info("Hot Steel initialized");
    }
}
