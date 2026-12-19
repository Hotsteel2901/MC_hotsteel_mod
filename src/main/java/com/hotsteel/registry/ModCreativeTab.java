package com.hotsteel.registry;

import com.hotsteel.HotSteel;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;

public final class ModCreativeTab {

    private ModCreativeTab() {}

    public static final ResourceKey<CreativeModeTab> HOT_STEEL_TAB_KEY =
        ResourceKey.create(Registries.CREATIVE_MODE_TAB, HotSteel.id("hot_steel"));

    public static final CreativeModeTab HOT_STEEL_TAB = Registry.register(
        BuiltInRegistries.CREATIVE_MODE_TAB,
        HOT_STEEL_TAB_KEY,
        FabricItemGroup.builder()
            .icon(() -> new ItemStack(ModItems.HOT_STEEL_INGOT))
            .title(Component.translatable("itemGroup.hotsteel.hot_steel"))
            .displayItems((params, output) -> {
                output.accept(ModItems.CRUDE_STEEL);
                output.accept(ModBlocks.CRUDE_STEEL_BLOCK);
                output.accept(ModItems.STEEL_INGOT);
                output.accept(ModBlocks.STEEL_BLOCK);
                output.accept(ModItems.HOT_STEEL_INGOT);
                output.accept(ModItems.HOT_STEEL_NUGGET);
                output.accept(ModItems.MOLTEN_CORE);
                output.accept(ModItems.HOT_STEEL_APPLE);
                output.accept(ModBlocks.HOT_STEEL_BLOCK);
                output.accept(ModBlocks.HOT_STEEL_STAIRS);
                output.accept(ModBlocks.HOT_STEEL_SLAB);
                output.accept(ModBlocks.HOT_STEEL_WALL);
                output.accept(ModBlocks.HOT_STEEL_BRICKS);
                output.accept(ModBlocks.HOT_STEEL_DOOR);
                output.accept(ModBlocks.HOT_STEEL_TRAPDOOR);
                output.accept(ModBlocks.HOT_STEEL_FENCE);
                output.accept(ModBlocks.HOT_STEEL_CHAIN);
                output.accept(ModBlocks.HOT_STEEL_LADDER);
                output.accept(ModBlocks.HOT_STEEL_PRESSURE_PLATE);
                output.accept(ModBlocks.HOT_STEEL_FORGE);
                output.accept(ModBlocks.HOT_STEEL_SMELTER);
                output.accept(ModBlocks.HOT_STEEL_LANTERN);

                output.accept(ModItems.HOT_STEEL_HELMET);
                output.accept(ModItems.HOT_STEEL_CHESTPLATE);
                output.accept(ModItems.HOT_STEEL_LEGGINGS);
                output.accept(ModItems.HOT_STEEL_BOOTS);

                output.accept(ModItems.HOT_STEEL_SWORD);
                output.accept(ModItems.HOT_STEEL_MACE);
                output.accept(ModItems.HOT_STEEL_KNIFE);
                output.accept(ModItems.HOT_STEEL_SICKLE);
                output.accept(ModItems.HOT_STEEL_PICKAXE);
                output.accept(ModItems.HOT_STEEL_AXE);
                output.accept(ModItems.HOT_STEEL_SHOVEL);
                output.accept(ModItems.HOT_STEEL_HOE);
                output.accept(ModItems.HOT_STEEL_PAXEL);

                output.accept(ModItems.HOT_STEEL_BOW);
                output.accept(ModItems.HOT_STEEL_CROSSBOW);
                output.accept(ModItems.HOT_STEEL_TRIDENT);
                output.accept(ModItems.HOT_STEEL_SHIELD);
                output.accept(ModItems.HOT_STEEL_FISHING_ROD);
                output.accept(ModItems.HOT_STEEL_ARROW);
                output.accept(ModItems.HOT_STEEL_FIREBALL);
                output.accept(ModItems.LAVA_BOTTLE);
                output.accept(ModItems.LAVA_GOLEM_SPAWN_EGG);
                output.accept(ModItems.FIRE_WRAITH_SPAWN_EGG);

                // ---- Molten Age ----
                output.accept(ModItems.MOLTEN_SHARD);
                output.accept(ModItems.MOLTEN_STEEL_INGOT);
                output.accept(ModItems.MOLTEN_STEEL_NUGGET);
                output.accept(ModItems.FORGE_HEART);
                output.accept(ModItems.HOT_STEEL_CODEX);
                output.accept(ModItems.SCORCHED_PAGE);

                output.accept(ModBlocks.MOLTEN_STEEL_BLOCK);
                output.accept(ModBlocks.MOLTEN_ALTAR);
                output.accept(ModBlocks.MOLTEN_GLASS);
                output.accept(ModBlocks.CHARRED_BRICKS);
                output.accept(ModBlocks.MOLTEN_STEEL_CHAIN);
                output.accept(ModBlocks.MOLTEN_LANTERN);

                output.accept(ModItems.MOLTEN_STEEL_HELMET);
                output.accept(ModItems.MOLTEN_STEEL_CHESTPLATE);
                output.accept(ModItems.MOLTEN_STEEL_LEGGINGS);
                output.accept(ModItems.MOLTEN_STEEL_BOOTS);

                output.accept(ModItems.MOLTEN_STEEL_SWORD);
                output.accept(ModItems.MOLTEN_STEEL_SCYTHE);
                output.accept(ModItems.MOLTEN_STEEL_PICKAXE);
                output.accept(ModItems.MOLTEN_STEEL_AXE);
                output.accept(ModItems.MOLTEN_STEEL_SHOVEL);
                output.accept(ModItems.MOLTEN_STEEL_HOE);
                output.accept(ModItems.MOLTEN_STEEL_PAXEL);
                output.accept(ModItems.MOLTEN_STEEL_MACE);
                output.accept(ModItems.MOLTEN_STEEL_BOW);
                output.accept(ModItems.MOLTEN_STEEL_SHIELD);
                output.accept(ModItems.MOLTEN_APPLE);
                output.accept(ModItems.EMBER_DASH_CHARM);
                output.accept(ModItems.FORGE_COMPASS);
                output.accept(ModItems.SLAG_LOG);
                output.accept(ModItems.EMBER_LOGBOOK);
                output.accept(ModItems.TIDE_RECORD);
                output.accept(ModItems.CONCORD_RELAY);
                output.accept(com.hotsteel.frontier.ReachItems.ATLAS);
                output.accept(com.hotsteel.frontier.ReachItems.RETURN_COIL);
                output.accept(com.hotsteel.frontier.ReachItems.FIELD_FOLIO);
                output.accept(com.hotsteel.archive.ArchiveItems.CHART);
                output.accept(com.hotsteel.archive.ArchiveItems.LENS);
                output.accept(com.hotsteel.kiln.Kiln.MOORING);
                output.accept(com.hotsteel.wayline.Wayline.LODESTONE);
                output.accept(com.hotsteel.finale.WayfarerLedger.ITEM);
                output.accept(com.hotsteel.finale.LastBell.LANTERN);
                output.accept(com.hotsteel.frontier.ReachItems.REED_MARK);
                output.accept(com.hotsteel.frontier.ReachItems.GLASS_MARK);
                output.accept(com.hotsteel.frontier.ReachItems.FROST_MARK);
                output.accept(com.hotsteel.frontier.ReachItems.IRON_MARK);
                output.accept(com.hotsteel.frontier.ReachItems.HEART_MARK);
                output.accept(com.hotsteel.frontier.ReachItems.CONFLUENCE_RING);
                output.accept(com.hotsteel.frontier.ReachItems.STEWARD_CORE);
                output.accept(com.hotsteel.frontier.ReachItems.HEARTH_DIAL);
                output.accept(com.hotsteel.frontier.ReachBlocks.WAYSTONE);
                output.accept(com.hotsteel.frontier.ReachBlocks.REED_TILE);
                output.accept(com.hotsteel.frontier.ReachBlocks.GLASS_TILE);
                output.accept(com.hotsteel.frontier.ReachBlocks.FROST_TILE);
                output.accept(com.hotsteel.frontier.ReachBlocks.IRON_TILE);
                output.accept(com.hotsteel.frontier.ReachBlocks.HEART_TILE);
                output.accept(com.hotsteel.frontier.ReachBlocks.CHANNEL_LAMP);

                // Potions (previously registered but absent from the tab)
                output.accept(PotionContents.createItemStack(Items.POTION,
                    ModPotions.SUPER_FIRE_RESISTANCE));
                output.accept(PotionContents.createItemStack(Items.POTION,
                    ModPotions.SUPER_FIRE_RESISTANCE_LONG));
                output.accept(PotionContents.createItemStack(Items.POTION,
                    ModPotions.SUPER_FIRE_RESISTANCE_STRONG));
                output.accept(PotionContents.createItemStack(Items.SPLASH_POTION,
                    ModPotions.SUPER_FIRE_RESISTANCE));
                output.accept(PotionContents.createItemStack(Items.LINGERING_POTION,
                    ModPotions.SUPER_FIRE_RESISTANCE));
                output.accept(PotionContents.createItemStack(Items.TIPPED_ARROW,
                    ModPotions.SUPER_FIRE_RESISTANCE));

                output.accept(ModItems.SLAG_CRAWLER_SPAWN_EGG);
                output.accept(ModItems.EMBER_WISP_SPAWN_EGG);
                output.accept(ModItems.ANCIENT_FORGEBORN_SPAWN_EGG);

                // ---- Molten Realm ----
                output.accept(ModItems.MOLTEN_PORTAL_IGNITER);
                output.accept(ModBlocks.MOLTEN_SLAG);
                output.accept(ModBlocks.ASH_BLOCK);
                output.accept(ModBlocks.MOLTEN_SHARD_ORE);
                output.accept(ModBlocks.EMBER_LOG);
                output.accept(ModBlocks.EMBER_LEAVES);
                output.accept(ModBlocks.EMBER_PLANKS);
                output.accept(ModBlocks.EMBER_STAIRS);
                output.accept(ModBlocks.EMBER_SLAB);
                output.accept(ModBlocks.POLISHED_MOLTEN_SLAG);
                output.accept(ModBlocks.MOLTEN_SLAG_BRICKS);
                output.accept(ModBlocks.MOLTEN_BRAZIER);
            })
            .build());

    public static void register() {
        HotSteel.LOGGER.info("Registering Hot Steel creative tab");
    }
}
