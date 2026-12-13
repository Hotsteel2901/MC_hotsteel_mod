package com.hotsteel.registry;

import com.hotsteel.HotSteel;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
    private ModSounds() {}

    public static final SoundEvent FORGE_RING = register("forge_ring");
    public static final SoundEvent QUENCH = register("quench");
    public static final SoundEvent SMELTER_CYCLE = register("smelter_cycle");
    public static final SoundEvent ALTAR_CALL = register("altar_call");
    public static final SoundEvent PORTAL_OPEN = register("portal_open");
    public static final SoundEvent PHASE_FURY = register("phase_fury");
    public static final SoundEvent PHASE_HORROR = register("phase_horror");
    public static final SoundEvent SLAG_RAM = register("slag_ram");
    public static final SoundEvent WISP_RAY = register("wisp_ray");
    public static final SoundEvent BOSS_CLAW = register("boss_claw");
    public static final SoundEvent EMBER_DASH = register("ember_dash");
    public static final SoundEvent FORGE_LEGACY = register("forge_legacy");

    public static final SoundEvent SLAG_FLOOD = register("slag_flood");
    public static final SoundEvent EMBER_AMBIENCE = register("ember_ambience");
    public static final SoundEvent BRAZIER_CRACKLE = register("brazier_crackle");
    public static final SoundEvent SMELTER_IDLE = register("smelter_idle");
    public static final SoundEvent CROP_SWATH = register("crop_swath");
    public static final SoundEvent FURROW = register("furrow");
    public static final SoundEvent ASH_FURROW = register("ash_furrow");
    public static final SoundEvent FLINT_POP = register("flint_pop");
    public static final SoundEvent EMBER_THROW = register("ember_throw");
    public static final SoundEvent TRIDENT_TONE = register("trident_tone");
    public static final SoundEvent INCENSE = register("incense");
    public static final SoundEvent PAGE_SHAKE = register("page_shake");

    public static final SoundEvent ARCHIVE_PULSE = register("archive_pulse");
    public static final SoundEvent ARCHIVE_RETURN = register("archive_return");

    private static SoundEvent register(String name) {
        ResourceLocation id = HotSteel.id(name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    public static void initialize() {}
}
