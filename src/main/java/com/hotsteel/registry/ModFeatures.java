package com.hotsteel.registry;

import com.hotsteel.HotSteel;
import com.hotsteel.content.worldgen.MoltenForgeRuinFeature;
import com.hotsteel.content.worldgen.MoltenSpireFeature;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Worldgen feature types referenced by the Molten Realm's data-driven features. */
public final class ModFeatures {

    private ModFeatures() {}

    public static final Feature<NoneFeatureConfiguration> MOLTEN_FORGE_RUIN = Registry.register(
        BuiltInRegistries.FEATURE,
        HotSteel.id("molten_forge_ruin"),
        new MoltenForgeRuinFeature(NoneFeatureConfiguration.CODEC));

    public static final Feature<NoneFeatureConfiguration> SLAG_SPIRE = Registry.register(
        BuiltInRegistries.FEATURE,
        HotSteel.id("slag_spire"),
        new MoltenSpireFeature(NoneFeatureConfiguration.CODEC));

    public static final Feature<NoneFeatureConfiguration> SURVEY_STATION = Registry.register(
        BuiltInRegistries.FEATURE,
        HotSteel.id("survey_station"),
        new com.hotsteel.content.worldgen.SurveyStationFeature(NoneFeatureConfiguration.CODEC));

    public static void register() {
        HotSteel.LOGGER.info("Registering Hot Steel worldgen features");
    }
}
