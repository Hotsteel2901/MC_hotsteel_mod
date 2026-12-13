package com.hotsteel.frontier;

import com.hotsteel.HotSteel;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public final class ReachWorldgen {
    private ReachWorldgen() {}
    public static void init() {
        for (ReachRoute route:ReachRoute.values()) {
            if (ReachExpedition.hasSite(route)) Registry.register(BuiltInRegistries.FEATURE,HotSteel.id("reach_"+route.id+"_expedition"),
                new ReachExpedition(NoneFeatureConfiguration.CODEC,route));
            Registry.register(BuiltInRegistries.FEATURE,HotSteel.id("reach_"+route.id+"_ground"),
                new ReachTerrain(NoneFeatureConfiguration.CODEC,route));
            for (boolean outpost:new boolean[]{false,true}) {
                Registry.register(BuiltInRegistries.FEATURE,HotSteel.id("reach_"+route.id+(outpost?"_outpost":"_dungeon")),
                    new ReachDungeon(NoneFeatureConfiguration.CODEC,route,outpost));
            }
        }
    }
}
