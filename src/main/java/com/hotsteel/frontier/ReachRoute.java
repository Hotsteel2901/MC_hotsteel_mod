package com.hotsteel.frontier;

import com.hotsteel.HotSteel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

public enum ReachRoute {
    REED("reed", "copper_reedbeds", "ab", 105, 1),
    GLASS("glass", "mirror_crags", "aba", 128, 2),
    FROST("frost", "hoarfrost_shelf", "ba", 118, 2),
    IRON("iron", "magnet_ravines", "bab", 142, 3),
    HEART("heart", "confluence_basin", "abba", 235, 4);

    public final String id;
    public final ResourceLocation biome;
    public final String sequence;
    public final int health;
    public final int danger;

    ReachRoute(String id, String biome, String sequence, int health, int danger) {
        this.id=id; this.biome=HotSteel.id(biome); this.sequence=sequence;
        this.health=health; this.danger=danger;
    }

    public static ReachRoute read(String id) {
        for (var route:values()) if (route.id.equals(id)) return route;
        return null;
    }

    public String key(String prefix) { return prefix+".hotsteel."+id; }
    public static ReachRoute at(ServerLevel level, net.minecraft.core.BlockPos pos) {
        var key=level.getBiome(pos).unwrapKey();
        if (key.isEmpty()) return null;
        for (var route:values()) if (route.biome.equals(key.get().location())) return route;
        return null;
    }
}
