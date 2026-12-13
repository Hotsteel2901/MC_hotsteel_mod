package com.hotsteel.frontier;

import com.hotsteel.HotSteel;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import java.util.EnumMap;

public final class ReachEntities {
    private static final EnumMap<ReachRoute,EntityType<ReachGuardian>> TYPES=new EnumMap<>(ReachRoute.class);
    static {
        for (ReachRoute route:ReachRoute.values()) {
            String id=route.id+"_guardian";
            TYPES.put(route,Registry.register(BuiltInRegistries.ENTITY_TYPE,HotSteel.id(id),
                EntityType.Builder.<ReachGuardian>of((t,w)->new ReachGuardian(t,w,route),MobCategory.MONSTER)
                    .sized(route==ReachRoute.HEART?1.5f:1.05f,route==ReachRoute.HEART?3.1f:2.45f)
                    .clientTrackingRange(10).build(id)));
        }
    }
    private ReachEntities() {}
    public static EntityType<ReachGuardian> guardian(ReachRoute route) { return TYPES.get(route); }

    public static void init() {
        TYPES.forEach((route,type)->FabricDefaultAttributeRegistry.register(type,ReachGuardian.stats(route)));
    }
}
