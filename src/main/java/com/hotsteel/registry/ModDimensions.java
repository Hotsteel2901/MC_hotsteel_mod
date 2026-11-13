package com.hotsteel.registry;

import com.hotsteel.HotSteel;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

/** Resource keys for the mod's dimensions. The actual dimension JSON lives in data/hotsteel/dimension. */
public final class ModDimensions {

    private ModDimensions() {}

    /** The Molten Realm — a sealed, lava-flooded forge-world below the Nether. */
    public static final ResourceKey<Level> MOLTEN_REALM =
        ResourceKey.create(Registries.DIMENSION, HotSteel.id("molten_realm"));

    public static final ResourceKey<DimensionType> MOLTEN_REALM_TYPE =
        ResourceKey.create(Registries.DIMENSION_TYPE, HotSteel.id("molten_realm"));
}
