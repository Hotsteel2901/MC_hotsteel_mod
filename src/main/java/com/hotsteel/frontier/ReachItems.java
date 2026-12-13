package com.hotsteel.frontier;

import com.hotsteel.HotSteel;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public final class ReachItems {
    private ReachItems() {}
    public static final Item FIELD_FOLIO = register("field_folio",new FieldFolioItem());
    public static final Item ATLAS = register("reach_atlas",new ReachAtlasItem());
    public static final Item REED_MARK = register("reed_mark",relic());
    public static final Item GLASS_MARK = register("glass_mark",relic());
    public static final Item FROST_MARK = register("frost_mark",relic());
    public static final Item IRON_MARK = register("iron_mark",relic());
    public static final Item HEART_MARK = register("heart_mark",relic());
    public static final Item CONFLUENCE_RING = register("confluence_ring",relic());
    public static final Item HEARTH_DIAL = register("hearth_dial",new HearthDialItem());
    public static final Item STEWARD_CORE = register("steward_core",relic());
    public static final Item RETURN_COIL = register("return_coil",new ReturnCoilItem());

    private static Item relic() { return new Item(new Item.Properties().fireResistant().rarity(Rarity.RARE)); }
    private static Item register(String id, Item item) {
        return Registry.register(BuiltInRegistries.ITEM,HotSteel.id(id),item);
    }
    public static Item mark(ReachRoute route) {
        return switch(route) {
            case REED -> REED_MARK; case GLASS -> GLASS_MARK; case FROST -> FROST_MARK;
            case IRON -> IRON_MARK; case HEART -> HEART_MARK;
        };
    }
    public static void init() {}
}
