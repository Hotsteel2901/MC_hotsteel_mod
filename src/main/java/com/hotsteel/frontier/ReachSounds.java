package com.hotsteel.frontier;
import com.hotsteel.HotSteel;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import java.util.EnumMap;

public final class ReachSounds {
    private static final EnumMap<ReachRoute,SoundEvent> CALLS=new EnumMap<>(ReachRoute.class);
    static {
        for (var route:ReachRoute.values()) {
            register("reach_music_"+route.id);
            register("reach_weather_"+route.id);
            CALLS.put(route,register("reach_attack_"+route.id));
        }
    }
    private ReachSounds() {}
    public static void init() {}
    public static SoundEvent call(ReachRoute route) { return CALLS.get(route); }
    private static SoundEvent register(String name) {
        var id=HotSteel.id(name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT,id,SoundEvent.createVariableRangeEvent(id));
    }
}
