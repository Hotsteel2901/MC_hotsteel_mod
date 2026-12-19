package com.hotsteel.data;

import java.util.concurrent.CompletableFuture;

import com.hotsteel.registry.ModBlocks;
import com.hotsteel.registry.ModCreativeTab;
import com.hotsteel.registry.ModEffects;
import com.hotsteel.registry.ModEntities;
import com.hotsteel.registry.ModItems;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;

public class ModEnglishLangProvider extends FabricLanguageProvider {

    public ModEnglishLangProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, "en_us", registries);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder tb) {
        for (var pair : com.hotsteel.frontier.ReachText.EN) tb.add(pair[0],pair[1]);
        for (var pair : com.hotsteel.frontier.ReachFieldText.EN) tb.add(pair[0],pair[1]);
        for (var pair : com.hotsteel.archive.ArchiveText.EN) tb.add(pair[0],pair[1]);
        for (var pair : com.hotsteel.kiln.KilnText.EN) tb.add(pair[0],pair[1]);
        for (var pair : com.hotsteel.wayline.WaylineText.EN) tb.add(pair[0],pair[1]);
        for (var pair : com.hotsteel.finale.LastBellText.EN) tb.add(pair[0],pair[1]);
        // ---- Base Materials & Blocks ----
        tb.add(ModItems.CRUDE_STEEL, "Crude Steel");
        tb.add(ModItems.STEEL_INGOT, "Steel Ingot");
        tb.add(ModItems.HOT_STEEL_INGOT, "Hot Steel Ingot");
        tb.add(ModItems.HOT_STEEL_NUGGET, "Hot Steel Nugget");
        tb.add(ModItems.MOLTEN_CORE, "Molten Core");
        tb.add(ModItems.HOT_STEEL_APPLE, "Hot Steel Apple");
        tb.add(ModBlocks.CRUDE_STEEL_BLOCK, "Block of Crude Steel");
        tb.add(ModBlocks.STEEL_BLOCK, "Block of Steel");
        tb.add(ModBlocks.HOT_STEEL_BLOCK, "Block of Hot Steel");
        tb.add(ModBlocks.HOT_STEEL_STAIRS, "Hot Steel Stairs");
        tb.add(ModBlocks.HOT_STEEL_SLAB, "Hot Steel Slab");
        tb.add(ModBlocks.HOT_STEEL_WALL, "Hot Steel Wall");
        tb.add(ModBlocks.HOT_STEEL_FORGE, "Hot Steel Forge");
        tb.add(ModBlocks.HOT_STEEL_SMELTER, "Hot Steel Smelter");
        tb.add(ModBlocks.HOT_STEEL_DOOR, "Hot Steel Door");
        tb.add(ModBlocks.HOT_STEEL_TRAPDOOR, "Hot Steel Trapdoor");
        tb.add(ModBlocks.HOT_STEEL_FENCE, "Hot Steel Fence");
        tb.add(ModBlocks.HOT_STEEL_BRICKS, "Hot Steel Bricks");
        tb.add(ModBlocks.HOT_STEEL_PRESSURE_PLATE, "Hot Steel Pressure Plate");
        tb.add(ModBlocks.HOT_STEEL_LANTERN, "Hot Steel Lantern");
        tb.add(ModBlocks.HOT_STEEL_CHAIN, "Hot Steel Chain");
        tb.add(ModBlocks.HOT_STEEL_LADDER, "Hot Steel Ladder");

        // ---- Hot Steel Gear ----
        tb.add(ModItems.HOT_STEEL_HELMET, "Hot Steel Helmet");
        tb.add(ModItems.HOT_STEEL_CHESTPLATE, "Hot Steel Chestplate");
        tb.add(ModItems.HOT_STEEL_LEGGINGS, "Hot Steel Leggings");
        tb.add(ModItems.HOT_STEEL_BOOTS, "Hot Steel Boots");
        tb.add(ModItems.HOT_STEEL_SWORD, "Hot Steel Sword");
        tb.add(ModItems.HOT_STEEL_MACE, "Hot Steel Mace");
        tb.add(ModItems.HOT_STEEL_KNIFE, "Hot Steel Knife");
        tb.add(ModItems.HOT_STEEL_PICKAXE, "Hot Steel Pickaxe");
        tb.add(ModItems.HOT_STEEL_AXE, "Hot Steel Axe");
        tb.add(ModItems.HOT_STEEL_SHOVEL, "Hot Steel Shovel");
        tb.add(ModItems.HOT_STEEL_HOE, "Hot Steel Hoe");
        tb.add(ModItems.HOT_STEEL_PAXEL, "Hot Steel Paxel");
        tb.add(ModItems.HOT_STEEL_BOW, "Hot Steel Bow");
        tb.add(ModItems.HOT_STEEL_CROSSBOW, "Hot Steel Crossbow");
        tb.add(ModItems.HOT_STEEL_TRIDENT, "Hot Steel Trident");
        tb.add(ModItems.HOT_STEEL_SHIELD, "Hot Steel Shield");
        tb.add(ModItems.HOT_STEEL_ARROW, "Hot Steel Arrow");
        tb.add(ModItems.HOT_STEEL_FIREBALL, "Hot Steel Fireball");
        tb.add(ModItems.HOT_STEEL_FISHING_ROD, "Hot Steel Fishing Rod");
        tb.add(ModItems.HOT_STEEL_SICKLE, "Hot Steel Sickle");
        tb.add(ModItems.LAVA_BOTTLE, "Lava Bottle");
        tb.add(ModItems.LAVA_GOLEM_SPAWN_EGG, "Lava Golem Spawn Egg");
        tb.add(ModItems.FIRE_WRAITH_SPAWN_EGG, "Fire Wraith Spawn Egg");

        // ---- Entities & Effects ----
        tb.add(ModEntities.HOT_STEEL_TRIDENT, "Hot Steel Trident");
        tb.add(ModEntities.HOT_STEEL_ARROW, "Hot Steel Arrow");
        tb.add(ModEntities.LAVA_BOTTLE, "Lava Bottle");
        tb.add(ModEntities.LAVA_GOLEM, "Lava Golem");
        tb.add(ModEntities.FIRE_WRAITH, "Fire Wraith");
        tb.add(ModEntities.SLAG_CRAWLER, "Slag Crawler");
        tb.add(ModEntities.EMBER_WISP, "Ember Wisp");
        tb.add(ModEntities.ANCIENT_FORGEBORN, "Ancient Forgeborn");
        tb.add(ModEffects.SUPER_FIRE_RESISTANCE.value(), "Super Fire Resistance");
        tb.add(ModEffects.FORGE_BLESSING.value(), "Forge Blessing");

        // ---- Potions ----
        tb.add("item.minecraft.potion.effect.super_fire_resistance", "Potion of Super Fire Resistance");
        tb.add("item.minecraft.potion.effect.super_fire_resistance_long", "Potion of Super Fire Resistance");
        tb.add("item.minecraft.potion.effect.super_fire_resistance_strong", "Potion of Super Fire Resistance");
        tb.add("item.minecraft.splash_potion.effect.super_fire_resistance", "Splash Potion of Super Fire Resistance");
        tb.add("item.minecraft.splash_potion.effect.super_fire_resistance_long", "Splash Potion of Super Fire Resistance");
        tb.add("item.minecraft.splash_potion.effect.super_fire_resistance_strong", "Splash Potion of Super Fire Resistance");
        tb.add("item.minecraft.lingering_potion.effect.super_fire_resistance", "Lingering Potion of Super Fire Resistance");
        tb.add("item.minecraft.lingering_potion.effect.super_fire_resistance_long", "Lingering Potion of Super Fire Resistance");
        tb.add("item.minecraft.lingering_potion.effect.super_fire_resistance_strong", "Lingering Potion of Super Fire Resistance");
        tb.add("item.minecraft.tipped_arrow.effect.super_fire_resistance", "Arrow of Super Fire Resistance");
        tb.add("item.minecraft.tipped_arrow.effect.super_fire_resistance_long", "Arrow of Super Fire Resistance");
        tb.add("item.minecraft.tipped_arrow.effect.super_fire_resistance_strong", "Arrow of Super Fire Resistance");
        tb.add(ModCreativeTab.HOT_STEEL_TAB_KEY, "Hot Steel");

        // ---- Molten Age & Molten Realm ----
        tb.add(ModItems.MOLTEN_SHARD, "Molten Shard");
        tb.add(ModItems.MOLTEN_STEEL_INGOT, "Molten Steel Ingot");
        tb.add(ModItems.MOLTEN_STEEL_NUGGET, "Molten Steel Nugget");
        tb.add(ModItems.FORGE_HEART, "Forge Heart");
        tb.add(ModItems.HOT_STEEL_CODEX, "Hot Steel Codex");
        tb.add(ModItems.SCORCHED_PAGE, "Scorched Page");
        tb.add(ModItems.MOLTEN_PORTAL_IGNITER, "Forge Key");
        tb.add(ModItems.MOLTEN_APPLE, "Molten Apple");
        tb.add(ModItems.EMBER_DASH_CHARM, "Ember Dash Charm");
        tb.add(ModItems.FORGE_COMPASS, "Forge Compass");

        tb.add(ModBlocks.MOLTEN_STEEL_BLOCK, "Block of Molten Steel");
        tb.add(ModBlocks.MOLTEN_ALTAR, "Molten Altar");
        tb.add(ModBlocks.MOLTEN_GLASS, "Molten Glass");
        tb.add(ModBlocks.CHARRED_BRICKS, "Charred Bricks");
        tb.add(ModBlocks.MOLTEN_STEEL_CHAIN, "Molten Steel Chain");
        tb.add(ModBlocks.MOLTEN_LANTERN, "Molten Lantern");
        tb.add(ModBlocks.MOLTEN_SLAG, "Molten Slag");
        tb.add(ModBlocks.ASH_BLOCK, "Ash Block");
        tb.add(ModBlocks.MOLTEN_SHARD_ORE, "Molten Shard Ore");
        tb.add(ModBlocks.EMBER_LOG, "Ember Log");
        tb.add(ModBlocks.EMBER_LEAVES, "Ember Leaves");
        tb.add(ModBlocks.EMBER_PLANKS, "Ember Planks");
        tb.add(ModBlocks.EMBER_STAIRS, "Ember Stairs");
        tb.add(ModBlocks.EMBER_SLAB, "Ember Slab");
        tb.add(ModBlocks.POLISHED_MOLTEN_SLAG, "Polished Molten Slag");
        tb.add(ModBlocks.MOLTEN_SLAG_BRICKS, "Molten Slag Bricks");
        tb.add(ModBlocks.MOLTEN_BRAZIER, "Molten Brazier");
        tb.add(ModBlocks.MOLTEN_PORTAL, "Molten Portal");

        tb.add("biome.hotsteel.slag_wastes", "Slag Wastes");
        tb.add("biome.hotsteel.emberwood", "Emberwood");
        tb.add("biome.hotsteel.obsidian_sea", "Obsidian Sea");
        tb.add("dimension.hotsteel.molten_realm", "Molten Realm");

        tb.add(ModItems.MOLTEN_STEEL_HELMET, "Molten Steel Helmet");
        tb.add(ModItems.MOLTEN_STEEL_CHESTPLATE, "Molten Steel Chestplate");
        tb.add(ModItems.MOLTEN_STEEL_LEGGINGS, "Molten Steel Leggings");
        tb.add(ModItems.MOLTEN_STEEL_BOOTS, "Molten Steel Boots");
        tb.add(ModItems.MOLTEN_STEEL_SWORD, "Molten Steel Sword");
        tb.add(ModItems.MOLTEN_STEEL_SCYTHE, "Molten Steel Scythe");
        tb.add(ModItems.MOLTEN_STEEL_PICKAXE, "Molten Steel Pickaxe");
        tb.add(ModItems.MOLTEN_STEEL_AXE, "Molten Steel Axe");
        tb.add(ModItems.MOLTEN_STEEL_SHOVEL, "Molten Steel Shovel");
        tb.add(ModItems.MOLTEN_STEEL_HOE, "Molten Steel Hoe");
        tb.add(ModItems.MOLTEN_STEEL_PAXEL, "Molten Steel Paxel");
        tb.add(ModItems.MOLTEN_STEEL_MACE, "Molten Steel Mace");
        tb.add(ModItems.MOLTEN_STEEL_BOW, "Molten Steel Bow");
        tb.add(ModItems.MOLTEN_STEEL_SHIELD, "Molten Steel Shield");

        tb.add(ModItems.SLAG_CRAWLER_SPAWN_EGG, "Slag Crawler Spawn Egg");
        tb.add(ModItems.EMBER_WISP_SPAWN_EGG, "Ember Wisp Spawn Egg");
        tb.add(ModItems.ANCIENT_FORGEBORN_SPAWN_EGG, "Ancient Forgeborn Spawn Egg");

        // ---- Tooltips ----
        tb.add("item.hotsteel.hot_steel_pickaxe.lore", "Auto-Smelt: raw ores emerge from the stone already cast into ingots");
        tb.add("item.hotsteel.melee.lore", "Blazing Edge: ignites foes on every strike");
        tb.add("item.hotsteel.hot_steel_arrow.lore", "Blazing Shaft: sets whatever it pierces alight");
        tb.add("item.hotsteel.armor.lore", "Hot Steel Set: 2pc Flame Ward (fire immunity); 4pc Super Fire Resistance & Lava Walking");
        tb.add("item.hotsteel.hot_steel_sword.lore", "Flame Thrust: right-click to kindle fire where you aim");
        tb.add("item.hotsteel.hot_steel_axe.lore", "Timber Feller: one chop brings down the whole trunk (sneak for a single log)");
        tb.add("item.hotsteel.hot_steel_shovel.lore", "Sneak + Right-click: excavates a 3x3 patch of soil, sand, gravel, or ash");
        tb.add("item.hotsteel.hot_steel_hoe.lore", "Broad Furrow: right-click to till a 3x3 plot at once (use the Sickle to harvest)");
        tb.add("item.hotsteel.hot_steel_fireball.lore", "Throwable: bursts on impact, wreathing the crater in flame");
        tb.add("item.hotsteel.lava_bottle.lore", "Throwable: shatters into a surging pool of lava");
        tb.add("item.hotsteel.lava_golem_spawn_egg.lore", "Summons a Lava Golem — buoyant on magma, searing every foe it strikes");
        tb.add("item.hotsteel.fire_wraith_spawn_egg.lore", "Summons a Fire Wraith — haunting spirit of the old forges, bearer of Molten Cores");
        tb.add("item.hotsteel.hot_steel_fishing_rod.lore", "Ember Line: fish pulled from the water are seared to perfection");
        tb.add("item.hotsteel.hot_steel_sickle.lore", "Harvests and replants a 5x5 field of mature crops (respects Fortune)");
        tb.add("block.hotsteel.hot_steel_forge.lore", "Right-click with damaged Hot Steel or Molten gear to reforge it with matching ingots");
        tb.add("block.hotsteel.hot_steel_smelter.lore", "Drop raw ore or Steel Ingots atop it to smelt or quench them on the spot");
        tb.add("block.hotsteel.hot_steel_pressure_plate.lore", "Searing Plate: ignites any creature that steps across it");
        tb.add("item.hotsteel.molten_core.lore", "Right-click: smelts all ore in your pack and grants brief Super Fire Resistance (safe when empty)");
        tb.add("item.hotsteel.hot_steel_paxel.lore", "Pickaxe, axe, and shovel in one — auto-smelts ores and fells whole trees");
        tb.add("item.hotsteel.hot_steel_apple.lore", "A scalding delicacy: grants Fire Resistance, Super Fire Resistance, and Regeneration");
        tb.add("item.hotsteel.molten_apple.lore", "Molten ambrosia: 60s Super Fire Resistance, Regeneration II, Absorption II, and Strength");
        tb.add("item.hotsteel.ember_dash_charm.lore", "Right-click: surge forward in a trail of embers, scorching nearby foes (3s cooldown)");
        tb.add("item.hotsteel.forge_compass.lore", "Right-click: sends a guiding flame trail toward the nearest Altar, Portal, or Shard Ore within 36 blocks");
        tb.add("block.hotsteel.hot_steel_chain.lore", "Glowing, fireproof chain — hangs unbroken over any magma sea");
        tb.add("block.hotsteel.hot_steel_ladder.lore", "A faintly glowing iron ladder that never burns");
        tb.add("block.hotsteel.hot_steel_block.lore", "Warm Hearth: grants passive Fire Resistance nearby; powers beacons and rituals");

        tb.add("item.hotsteel.hot_steel_knife.lore", "Swift Blade: grants 3s of Speed II on every landed cut");
        tb.add("item.hotsteel.hot_steel_mace.lore", "Ground Breaker: sends a 2.5-block shockwave that bruises and shoves nearby foes");
        tb.add("item.hotsteel.molten_steel_sword.lore", "Molten Wave: right-click to unleash a 12-block corridor of searing flame");
        tb.add("item.hotsteel.molten_steel_scythe.lore", "Scorched Reap: sweeps a 5x5 arc in flames; kills restore health");
        tb.add("item.hotsteel.molten_steel_pickaxe.lore", "Auto-smelts ores with a 15% chance to reclaim a Molten Shard");
        tb.add("item.hotsteel.molten_steel_axe.lore", "Fells whole trunks; 35% of felled logs char directly into charcoal");
        tb.add("item.hotsteel.molten_steel_shovel.lore", "Sneak + Right-click: 3x3 excavation that vitrifies sand straight into glass");
        tb.add("item.hotsteel.molten_steel_hoe.lore", "Tills 3x3 plots, or right-click farmland/crops to ripen a 5x5 field");
        tb.add("item.hotsteel.molten_steel_paxel.lore", "Apex 3-in-1 tool: auto-smelt, shard reclamation, charcoal felling, and 3x3 vitrifying dig");
        tb.add("item.hotsteel.molten_steel_mace.lore", "Volcanic Smash: unleashes a 3.5-block magma shockwave, launching and igniting foes");
        tb.add("item.hotsteel.molten_steel_bow.lore", "Blazing Volley: arrows hit much harder and burst into a fiery splash on impact");
        tb.add("item.hotsteel.molten_steel_shield.lore", "Molten Bulwark: blocking hurls back and ignites attackers while granting Fire Resistance & Absorption");
        tb.add("item.hotsteel.molten_armor.lore", "Molten Set: 2pc ignites melee attackers; 4pc permanent lava immunity & healing in magma");
        tb.add("item.hotsteel.molten_shard.lore", "Crystallized ember-slag of the Molten Age — four combine into a Molten Core");
        tb.add("item.hotsteel.forge_heart.lore", "Reusable endgame relic: invokes 60s of Forge Blessing, Strength, and Regeneration (120s cooldown)");
        tb.add("item.hotsteel.hot_steel_codex.lore", "Right-click to read the 8-volume Chronicle of the Molten Age");
        tb.add("item.hotsteel.scorched_page.lore", "A singed ledger leaf — right-click to recover the next unread chapter");
        tb.add("item.hotsteel.slag_crawler_spawn_egg.lore", "Summons a Slag Crawler — swarming magma beast that drops Molten Shards");
        tb.add("item.hotsteel.ember_wisp_spawn_egg.lore", "Summons an Ember Wisp — hovering spark-spirit firing bolts from afar");
        tb.add("item.hotsteel.ancient_forgeborn_spawn_egg.lore", "Summons the Ancient Forgeborn — three-phase colossus of the old forge");
        tb.add("block.hotsteel.molten_altar.lore", "Ritual Focus: crown a 3x3 Hot Steel or Molten Steel dais and offer a Molten Core");
        tb.add("block.hotsteel.molten_steel_block.lore", "Blazing storage block — radiates Warm Hearth and anchors portals and beacons");

        tb.add("item.hotsteel.hot_steel_bow.lore", "Blazing Shafts: every arrow loosed from its string ignites its mark");
        tb.add("item.hotsteel.hot_steel_crossbow.lore", "Molten Bolts: heavier bolts that detonate in a fiery shockwave on impact");
        tb.add("item.hotsteel.hot_steel_shield.lore", "Forge Bulwark: blocking shoves and ignites attackers while warding you from flame");
        tb.add("item.hotsteel.hot_steel_trident.lore", "Searing Prongs: ignites enemies in melee and when thrown");
        tb.add("block.hotsteel.molten_glass.lore", "Furnace-kissed glass: blast-resistant, luminous, and searing to the touch");
        tb.add("block.hotsteel.hot_steel_lantern.lore", "A fireproof steel lantern shining at full brightness");
        tb.add("block.hotsteel.molten_lantern.lore", "The brightest flame of the Molten Age, steadfast against endless night");
        tb.add("block.hotsteel.hot_steel_door.lore", "Hand-openable, fireproof, blast-resistant steel door");
        tb.add("block.hotsteel.hot_steel_trapdoor.lore", "Hand-openable, fireproof, blast-resistant steel trapdoor");
        tb.add("block.hotsteel.hot_steel_fence.lore", "Fireproof steel fencing that never burns");
        tb.add("block.hotsteel.hot_steel_bricks.lore", "Glowing forge-masonry warm to the touch");
        tb.add("block.hotsteel.molten_steel_chain.lore", "Blazing gilded chain — shines brighter than Hot Steel chain");
        tb.add("block.hotsteel.hot_steel_stairs.lore", "Luminous, fireproof, blast-resistant steel stairs");
        tb.add("block.hotsteel.hot_steel_slab.lore", "Luminous, fireproof, blast-resistant steel slab");
        tb.add("block.hotsteel.hot_steel_wall.lore", "Luminous, fireproof, blast-resistant steel wall");
        tb.add("block.hotsteel.charred_bricks.lore", "Soot-stained bricks of ancient forges, still glowing in the mortar");
        tb.add("item.hotsteel.molten_portal_igniter.lore", "Right-click a 5x5 Hot Steel or Molten Steel frame (3x3 opening) to unseal the Molten Realm");
        tb.add("block.hotsteel.molten_slag.lore", "Black volcanic slag of the Molten Realm, veined with living embers");
        tb.add("block.hotsteel.ash_block.lore", "Soft, warm ash blanketing the quiet floor of the Emberwood");
        tb.add("block.hotsteel.molten_shard_ore.lore", "Vein of crystallized hearth-fire — mine for Molten Shards");
        tb.add("block.hotsteel.ember_log.lore", "Petrified timber warm to the palm, untouched by flame");
        tb.add("block.hotsteel.ember_leaves.lore", "Luminous amber canopy casting a gentle glow across the ash");
        tb.add("block.hotsteel.ember_planks.lore", "Sawn Emberwood planks traced with quiet seams of ember-gold");
        tb.add("block.hotsteel.molten_slag_bricks.lore", "Dressed volcanic slag masonry with faint magma seams");
        tb.add("block.hotsteel.molten_brazier.lore", "Hearth Sanctuary: grants Fire Resistance and gentle Regeneration within 8 blocks");

        tb.add("entity.hotsteel.ancient_forgeborn.phase2", "Ancient Forgeborn · Flame Ascendant");
        tb.add("entity.hotsteel.ancient_forgeborn.phase3", "Ancient Forgeborn · Molten Cataclysm");

        // ---- Advancements ----
        tb.add("advancements.hotsteel.crude_steel.title", "Is This Steel?");
        tb.add("advancements.hotsteel.crude_steel.description", "Draw your first Crude Steel from the blast furnace — rough, dark, yet already stronger than iron.");
        tb.add("advancements.hotsteel.steel_ingot.title", "Tempered True");
        tb.add("advancements.hotsteel.steel_ingot.description", "Blast a Block of Crude Steel into a fireproof Steel Ingot.");
        tb.add("advancements.hotsteel.hot_steel_ingot.title", "Drunk on Fire");
        tb.add("advancements.hotsteel.hot_steel_ingot.description", "Quench a Steel Ingot in lava or flame until it awakens as Hot Steel.");
        tb.add("advancements.hotsteel.full_armor.title", "Clad in Embers");
        tb.add("advancements.hotsteel.full_armor.description", "Don a full suit of Hot Steel armor and walk the lava sea unharmed.");
        tb.add("advancements.hotsteel.hot_steel_hoe.title", "Ultimate Dedication");
        tb.add("advancements.hotsteel.hot_steel_hoe.description", "Forge a Hot Steel Hoe. A fierce devotion to the humble furrow.");
        tb.add("advancements.hotsteel.steel_block.title", "Stockpiled Backbone");
        tb.add("advancements.hotsteel.steel_block.description", "Compact nine Steel Ingots into a solid Block of Steel.");
        tb.add("advancements.hotsteel.hot_steel_block.title", "Hearthstone");
        tb.add("advancements.hotsteel.hot_steel_block.description", "Cast a Block of Hot Steel — foundation for beacons, altars, and gates.");
        tb.add("advancements.hotsteel.hot_steel_mace.title", "Anvil's Thunder");
        tb.add("advancements.hotsteel.hot_steel_mace.description", "Forge a Hot Steel Mace and let the ground tremble beneath your blow.");
        tb.add("advancements.hotsteel.auto_smelt.title", "Stone to Ingot");
        tb.add("advancements.hotsteel.auto_smelt.description", "Mine ore with a Hot Steel Pickaxe and claim smelted ingots on the spot.");
        tb.add("advancements.hotsteel.set_bonus_2.title", "Flame Ward");
        tb.add("advancements.hotsteel.set_bonus_2.description", "Wear two pieces of Hot Steel armor to turn aside ordinary fire.");
        tb.add("advancements.hotsteel.tree_felling.title", "One Stroke, Whole Timber");
        tb.add("advancements.hotsteel.tree_felling.description", "Bring down an entire tree with a single swing of a Hot Steel Axe.");
        tb.add("advancements.hotsteel.area_dig.title", "Broad Excavation");
        tb.add("advancements.hotsteel.area_dig.description", "Sneak and dig a 3x3 swath with a Hot Steel Shovel.");
        tb.add("advancements.hotsteel.forge_repair.title", "Back to the Anvil");
        tb.add("advancements.hotsteel.forge_repair.description", "Reforge a worn piece of gear upon the Hot Steel Forge.");
        tb.add("advancements.hotsteel.lava_golem.title", "Magma Sentinel");
        tb.add("advancements.hotsteel.lava_golem.description", "Summon a Lava Golem to guard your forge.");
        tb.add("advancements.hotsteel.fire_wraith.title", "Quiet the Embers");
        tb.add("advancements.hotsteel.fire_wraith.description", "Vanquish a Fire Wraith and claim its burning Molten Core.");
        tb.add("advancements.hotsteel.sickle_harvest.title", "Golden Harvest");
        tb.add("advancements.hotsteel.sickle_harvest.description", "Sweep a Hot Steel Sickle across mature crops to harvest and replant at once.");
        tb.add("advancements.hotsteel.smelter_use.title", "Open Hearth");
        tb.add("advancements.hotsteel.smelter_use.description", "Drop raw ore onto a Hot Steel Smelter and watch it flash into ingots.");
        tb.add("advancements.hotsteel.molten_core.title", "Undying Spark");
        tb.add("advancements.hotsteel.molten_core.description", "Hold a Molten Core — the unquenchable heart of an ancient furnace.");
        tb.add("advancements.hotsteel.molten_core_use.title", "Pocket Furnace");
        tb.add("advancements.hotsteel.molten_core_use.description", "Consume a Molten Core to smelt every ore in your pack in a heartbeat.");
        tb.add("advancements.hotsteel.hot_steel_paxel.title", "Master of All Trades");
        tb.add("advancements.hotsteel.hot_steel_paxel.description", "Unite pickaxe, axe, and shovel into a Hot Steel Paxel.");
        tb.add("advancements.hotsteel.hot_steel_apple.title", "Taste of the Forge");
        tb.add("advancements.hotsteel.hot_steel_apple.description", "Eat a Hot Steel Apple — scalding on the tongue, steady in the veins.");
        tb.add("advancements.hotsteel.hot_steel_chain.title", "Chains of Fire");
        tb.add("advancements.hotsteel.hot_steel_chain.description", "Link together a glowing, fireproof Hot Steel Chain.");
        tb.add("advancements.hotsteel.enter_molten_realm.title", "Beyond the Forge Gate");
        tb.add("advancements.hotsteel.enter_molten_realm.description", "Step through the Molten Portal into the forgotten Molten Realm.");

        tb.add("advancements.hotsteel.chapter_1.title", "Vol. I · Cold Iron Wakes");
        tb.add("advancements.hotsteel.chapter_1.description", "Smelt your first Steel Ingot and open the first volume of the Chronicle.");
        tb.add("advancements.hotsteel.chapter_2.title", "Vol. II · Tempered in Magma");
        tb.add("advancements.hotsteel.chapter_2.description", "Quench steel in lava until it awakens as Hot Steel.");
        tb.add("advancements.hotsteel.chapter_3.title", "Vol. III · Elegy of Ash");
        tb.add("advancements.hotsteel.chapter_3.description", "Hold a Molten Shard and hear the whispers of the old forge-spirits.");
        tb.add("advancements.hotsteel.chapter_4.title", "Vol. IV · Bones of the Forge");
        tb.add("advancements.hotsteel.chapter_4.description", "Bind Hot Steel with a Molten Core to cast Molten Steel.");
        tb.add("advancements.hotsteel.chapter_5.title", "Vol. V · The Ancient Wakes");
        tb.add("advancements.hotsteel.chapter_5.description", "Defeat the Ancient Forgeborn at the Molten Altar and claim the Forge Heart.");
        tb.add("advancements.hotsteel.chapter_6.title", "Vol. VI · Across the Rift");
        tb.add("advancements.hotsteel.chapter_6.description", "Unseal the Molten Portal with the Forge Key and enter the Molten Realm.");
        tb.add("advancements.hotsteel.chapter_7.title", "Vol. VII · Where Emberwood Sleeps");
        tb.add("advancements.hotsteel.chapter_7.description", "Gather petrified Ember Log beneath the glowing canopy of the Emberwood.");
        tb.add("advancements.hotsteel.chapter_8.title", "Vol. VIII · The Unending Flame");
        tb.add("advancements.hotsteel.chapter_8.description", "Recover the final scorched page and read the last letter of the Forgekeepers.");
        tb.add("advancements.hotsteel.molten_paxel.title", "Sovereign Tool");
        tb.add("advancements.hotsteel.molten_paxel.description", "Forge a Molten Steel Paxel — pinnacle of mining, felling, and excavation.");
        tb.add("advancements.hotsteel.molten_brazier.title", "Beacon in the Ash");
        tb.add("advancements.hotsteel.molten_brazier.description", "Raise a Molten Brazier to kindle a sanctuary of warmth and healing.");
        tb.add("advancements.hotsteel.ember_dash_charm.title", "Step of the Spark");
        tb.add("advancements.hotsteel.ember_dash_charm.description", "Craft the Ember Dash Charm and streak across magma as living fire.");

        // ---- Messages ----
        tb.add("message.hotsteel.flame_ward_on", "Flame Ward awakened — ordinary fire turns aside.");
        tb.add("message.hotsteel.flame_ward_off", "Flame Ward has faded.");
        tb.add("message.hotsteel.super_fire_on", "Super Fire Resistance awakened — even lava yields.");
        tb.add("message.hotsteel.super_fire_off", "Super Fire Resistance has faded.");
        tb.add("message.hotsteel.forge_no_damage", "This piece is already unblemished.");
        tb.add("message.hotsteel.forge_need_ingots", "Not enough metal: %s %s required to reforge.");
        tb.add("message.hotsteel.forge_repair", "Reforged upon the anvil (used %s %s).");
        tb.add("message.hotsteel.molten_core_empty", "No smeltable ore in your pack — the Molten Core stays unspent.");
        tb.add("message.hotsteel.molten_core_smelted", "The Molten Core flares — %s ores cast into ingots in an instant!");
        tb.add("message.hotsteel.forge_heart_invoked", "The Forge Heart resonates — 60s of Forge Blessing, Strength, and Regeneration!");
        tb.add("message.hotsteel.compass_found", "Golden flame points to the nearest %s (%s blocks away at %s, %s, %s).");
        tb.add("message.hotsteel.compass_none", "The needle trembles and stills — no Altar, Portal, or Shard Ore within 36 blocks.");

        tb.add("message.hotsteel.altar_hint", "Offer a Molten Core to the altar to awaken the Ancient Forgeborn.");
        tb.add("message.hotsteel.altar_needs_platform", "The ritual fails: a complete 3x3 dais of Hot Steel or Molten Steel blocks is required.");
        tb.add("message.hotsteel.altar_boss_present", "An Ancient Forgeborn already rages nearby — finish this duel first.");
        tb.add("message.hotsteel.altar_awakened", "The earth groans and ash rises — the Ancient Forgeborn awakens!");
        tb.add("message.hotsteel.forgeborn_defeated", "The colossus falls like a spent star, leaving its unquenchable Forge Heart to you.");
        tb.add("message.hotsteel.codex_progress", "Chronicle of the Molten Age: %s / %s volumes recovered.");
        tb.add("message.hotsteel.page_recovered", "Ash falls away from the page, restoring: %s");
        tb.add("message.hotsteel.page_already_complete", "All page-bound volumes are restored. Later survey chapters use field records and the relay.");
        tb.add("message.hotsteel.page_needs_journey", "Explore the Molten Realm and recover an Ember Log before restoring Volume VIII.");
        tb.add("message.hotsteel.page_final_locked", "No loose page can hold Volume V — only vanquishing the Ancient Forgeborn will claim it.");
        tb.add("message.hotsteel.molten_body_on", "Molten Body awakened — you are a walking forge, mended by the magma itself!");
        tb.add("message.hotsteel.molten_body_off", "Molten Body has subsided.");
        tb.add("message.hotsteel.portal_ignited", "A curtain of liquid gold seals the arch — the Molten Realm lies open!");
        tb.add("message.hotsteel.portal_needs_frame", "Incomplete arch: build a solid 5x5 frame of Hot Steel or Molten Steel with a 3x3 opening.");

        // ---- Codex GUI ----
        tb.add("gui.hotsteel.codex.title", "Chronicle of the Molten Age");
        tb.add("gui.hotsteel.codex.scroll_hint", "Scroll to read further");
        tb.add("gui.hotsteel.codex.volume_counter", "Vol. %s / %s");
        tb.add("gui.hotsteel.codex.prev", "< Prev");
        tb.add("gui.hotsteel.codex.next", "Next >");

        // =====================================================================
        //  Chronicle of the Molten Age — 8 Literary Volumes
        // =====================================================================

        tb.add("hotsteel.chronicle.chapter_1.title", "Vol. I · Cold Iron Wakes");
        tb.add("hotsteel.chronicle.chapter_1.subtitle", "\"The hearth burned until dawn, and dawn was steel.\"");
        tb.add("hotsteel.chronicle.chapter_1.body",
            "Before anyone gave a name to the Molten Age, the smiths of the world knew only iron.\n\n"
            + "Iron was obedient, yet it broke too easily. It served the plow and the quarry, never the restless heat stirring beneath the mountains. In the long frost of winter, an iron anvil went cold almost the moment the tongs left the hearth.\n\n"
            + "The turning came on an unrecorded night of frost. An elder smith of forty winters refused to bank his blast furnace at midnight; instead he threw the vents wide and fed cold iron into a white-hot heart of coal. Snow melting off the eaves hissed into mist before it could touch the stone.\n\n"
            + "By daybreak, cooled ash yielded a sullen, coarse lump — the first Crude Steel. Uncouth to the eye, yet beneath the whetstone it threw sparks sharper than iron had ever known. Bound into blocks and returned to the roar of the blast, it emerged seven dusks later as the first fireproof Steel Ingot.\n\n"
            + "So reads the opening line of the Chronicle: \"Iron is the bone, steel is the spine; the hearth burned until dawn, and dawn was steel.\"");

        tb.add("hotsteel.chronicle.chapter_2.title", "Vol. II · Tempered in Magma");
        tb.add("hotsteel.chronicle.chapter_2.subtitle", "\"The metal still remembered the warmth of its birth.\"");
        tb.add("hotsteel.chronicle.chapter_2.body",
            "Cold steel could endure a workshop fire, yet it was still too timid for the rivers of magma flowing beneath the crust. Soon, younger smiths shouldered bundles of ingots and descended into the glowing rifts.\n\n"
            + "When the first Steel Ingot was cast into living lava, onlookers braced for it to vanish. Instead it drank the fury of the molten stream for five slow heartbeats, then rose with a clear, ringing hiss — no longer grey, but veined with amber light that shone even in pitch darkness.\n\n"
            + "They named it Hot Steel. Those who clad themselves in its plates discovered a quiet miracle: stray sparks shied away from the armor like startled fireflies, and in a full suit a smith could stride across boiling lava as calmly as across a frozen pond.\n\n"
            + "A marginal note in an old hand observes: \"Hot Steel never conquered flame; flame simply recognized an old friend.\"");

        tb.add("hotsteel.chronicle.chapter_3.title", "Vol. III · Elegy of Ash");
        tb.add("hotsteel.chronicle.chapter_3.subtitle", "\"Clad in wildfire, they whisper only to those who listen to embers.\"");
        tb.add("hotsteel.chronicle.chapter_3.body",
            "Following the amber glow of Hot Steel, prospectors crossed the obsidian arch into the ash-swept Nether. There, drifting through curtains of fire, they met the Fire Wraiths — neither flesh nor ordinary fiend, but the lingering resolve of collapsed ancient forges given voice in crackling flame.\n\n"
            + "Around their feet scuttled packs of Slag Crawlers, while Ember Wisps hung like stray lanterns in the haze. Within every Wraith beat a Molten Core: a knot of compressed hearth-fire that refused to cool even in deep water.\n\n"
            + "Many prospectors paid with their lives to wrest those cores from the smoke. Yet every survivor knew that without the Molten Core, the craft would never rise beyond mortal limits. On the back of a singed page, one wrote: \"Do not mistake their fury for malice — they are only forgotten workshops calling for a new keeper.\"");

        tb.add("hotsteel.chronicle.chapter_4.title", "Vol. IV · Bones of the Forge");
        tb.add("hotsteel.chronicle.chapter_4.subtitle", "\"Heavier the plate, warmer the heart; wear it long enough and you become the hearth.\"");
        tb.add("hotsteel.chronicle.chapter_4.body",
            "Three generations of master smiths failed to tame a Molten Core; ordinary crucibles cracked and hammers splintered at its touch.\n\n"
            + "On a storm-wracked night, a nameless smith ringed a blazing core with four white-hot bars of Hot Steel and struck before the metal could breathe. Sparks poured like golden rain beneath the thunder. When the ringing stopped, two heavy, dark-gilded bars rested on the anvil: Molten Steel.\n\n"
            + "Worn as a full harness, Molten Steel answers the wearer's heartbeat with a steady, bellows-like hum — the Molten Body. Magma ceases to be an enemy and becomes a warm bath that knits torn flesh, while every tool forged from it inherits the hunger of fire itself.\n\n"
            + "The first pioneer to wear the full suit carved these words beside a lava sea: \"From this day forth, I seek no forge — I carry it within me.\"");

        tb.add("hotsteel.chronicle.chapter_5.title", "Vol. V · The Ancient Wakes");
        tb.add("hotsteel.chronicle.chapter_5.subtitle", "\"Before the first bellows drew breath, it kept watch in the ash.\"");
        tb.add("hotsteel.chronicle.chapter_5.body",
            "Deep within the Chronicle lies an older rite: lay a three-by-three dais of Hot Steel, crown its heart with the Molten Altar, and offer a Molten Core to the flame.\n\n"
            + "The tremor that answers is the awakening of the Ancient Forgeborn — once the guardian colossus of the primeval hearths, now weathered by ages of solitude into a three-form titan of wrath. First it charges as an ironclad juggernaut; at seven-tenths strength its shell shatters and it ascends on blazing wings to rain fireballs; at the brink of ruin it sheds all restraint, calling meteors and splitting the stone into lava.\n\n"
            + "When at last it kneels and crumbles like a spent star, there is no bitterness in its final sigh — only relief as the undying Forge Heart slips into the hands of a worthy successor.");

        tb.add("hotsteel.chronicle.chapter_6.title", "Vol. VI · Across the Rift");
        tb.add("hotsteel.chronicle.chapter_6.subtitle", "\"Hot Steel for the arch, a Molten Core for the key; beyond lies the ember of an older world.\"");
        tb.add("hotsteel.chronicle.chapter_6.body",
            "For years, smiths believed the fall of the Ancient Forgeborn closed the story. Then someone traced half-melted runes along the mortar of an old altar:\n\n"
            + "\"Five blocks of Hot Steel to frame the sky, three of empty air to hold the gleam; strike with a key of core and steel, and step where the ancient furnaces dream.\"\n\n"
            + "When the Forge Key touches a five-by-five arch of Hot Steel, liquid gold seals the frame. Stepping through silences wind, rain, and birdsong alike, leaving only the low, eternal hum of a hidden dimension: the Molten Realm. No sun rises here, nor moon sets; beneath a vast obsidian ceiling stretch slag wastes and glowing seas of magma — an entire civilization's final hearth, preserved outside of time.");

        tb.add("hotsteel.chronicle.chapter_7.title", "Vol. VII · Where Emberwood Sleeps");
        tb.add("hotsteel.chronicle.chapter_7.subtitle", "\"Ash is not death; every leaf above it is a quiet lantern.\"");
        tb.add("hotsteel.chronicle.chapter_7.body",
            "Venture past the jagged spires of the Slag Wastes and the haze softens into the gentlest marvel of the realm: the Emberwood.\n\n"
            + "Soft, warm ash hushes every footstep beneath towering petrified trunks whose dark bark conceals veins of amber glow. Overhead, canopies of Ember Leaves hang like countless paper lanterns, turning an endless night into a calm, golden twilight.\n\n"
            + "Farther still, along the shores of the Obsidian Sea, weathered Forge Ruins stand in silent testimony — charred brick terraces, broken Hot Steel pillars, swaying lanterns, and soot-dusted chests holding ingots and singed pages. Each ruin was once a watchpost where Forgekeepers raised Molten Braziers against the dark, waiting for a traveller guided by a Forge Compass.");

        tb.add("hotsteel.chronicle.chapter_8.title", "Vol. VIII · The Unending Flame");
        tb.add("hotsteel.chronicle.chapter_8.subtitle", "\"When an old fire wanes, a new spark is already waking in your palm.\"");
        tb.add("hotsteel.chronicle.chapter_8.body",
            "If your eyes rest upon this final volume, you have walked every mile we once walked.\n\n"
            + "You have watched the first rough bloom of Crude Steel cool in the dawn, felt steel drink magma into Hot Steel, faced the grieving Wraiths, bound yourself in Molten Steel, and stood unbroken before the Ancient Forgeborn. Now you have crossed into the Molten Realm and read our last words beneath the quiet glow of the Emberwood.\n\n"
            + "You may wonder where the smiths of old have gone. Look closely at every glowing brick, every ember leaf, every steadfast brazier. Fire never belongs to a single pair of hands; it belongs to whoever dares to feed the bellows when the night grows cold.\n\n"
            + "Our age has settled into ash beneath your boots — yet that is no ending. Lift your hammer, kindle your hearth, and begin the next Molten Age.\n\n"
            + "Go well, Forgekeeper. May your furnace never grow cold.");

        // The survey campaign and original sound subtitle captions.
        tb.add("item.hotsteel.slag_log", "Shift Tally");
        tb.add("item.hotsteel.ember_logbook", "Ember Archive");
        tb.add("item.hotsteel.tide_record", "Glass-Tide Plate");
        tb.add("item.hotsteel.concord_relay", "Concord Relay");
        tb.add("record.hotsteel.slag_log", "Third bell: take the brake off before you take the next load. Another shift is not worth another name on the gate.");
        tb.add("record.hotsteel.ember_logbook", "We ran the last cooling line through the roots. I signed it off as a repair. In the morning the trees held their first ember.");
        tb.add("record.hotsteel.tide_record", "When the tide hits the third mark, wait seven breaths. The sea only looks solid when it is about to turn.");
        tb.add("message.hotsteel.altar_obstructed", "The Forgeborn cannot form here. Clear the space above the altar.");
        tb.add("message.hotsteel.relay_realm", "The relay needs the Molten Realm’s buried heat.");
        tb.add("message.hotsteel.relay_fuel", "The relay needs a Molten Shard.");
        tb.add("message.hotsteel.relay_slag", "Slag channel: Haste II and Resistance.");
        tb.add("message.hotsteel.relay_ember", "Root channel: Jump Boost and Night Vision.");
        tb.add("message.hotsteel.relay_sea", "Tide channel: Fire Resistance and Slow Falling.");
        tb.add("subtitles.hotsteel.forge_ring", "Forge rings");
        tb.add("subtitles.hotsteel.quench", "Molten material quenches");
        tb.add("subtitles.hotsteel.smelter_cycle", "Smelter finishes a cycle");
        tb.add("subtitles.hotsteel.altar_call", "Altar calls the Forgeborn");
        tb.add("subtitles.hotsteel.portal_open", "Molten portal opens");
        tb.add("subtitles.hotsteel.phase_fury", "Forgeborn sheds its shell");
        tb.add("subtitles.hotsteel.phase_horror", "Forgeborn releases the heart");
        tb.add("subtitles.hotsteel.slag_ram", "Slag shockwave strikes");
        tb.add("subtitles.hotsteel.wisp_ray", "Ember streaks past");
        tb.add("subtitles.hotsteel.boss_claw", "Forgeborn claw sweeps");
        tb.add("subtitles.hotsteel.ember_dash", "Ember rushes");
        tb.add("subtitles.hotsteel.forge_legacy", "Foundry echoes resonate");
        tb.add("advancements.hotsteel.survey_slag_signal.title", "The Last Shift");
        tb.add("advancements.hotsteel.survey_slag_signal.description", "Find the Shift Tally at a signal gantry in the Slag Wastes.");
        tb.add("advancements.hotsteel.survey_ember_archive.title", "Below the Roots");
        tb.add("advancements.hotsteel.survey_ember_archive.description", "Find the Ember Archive in a raised timber shelter in Emberwood.");
        tb.add("advancements.hotsteel.survey_obsidian_breakwater.title", "The Third Tide");
        tb.add("advancements.hotsteel.survey_obsidian_breakwater.description", "Find the Glass-Tide Plate at a low breakwater on the Obsidian Sea.");
        tb.add("advancements.hotsteel.chapter_9.title", "Three Hands on the Valve");
        tb.add("advancements.hotsteel.chapter_9.description", "Read the realm through three field records: shift, root, and tide.");
        tb.add("advancements.hotsteel.chapter_10.title", "A Furnace with a Door");
        tb.add("advancements.hotsteel.chapter_10.description", "Join all three records, a Forge Heart and an Echo Shard in a Concord Relay.");
        tb.add("hotsteel.chronicle.chapter_9.title", "IX · Three Witnesses");
        tb.add("hotsteel.chronicle.chapter_9.subtitle", "— Water remembers every closing valve —");
        tb.add("hotsteel.chronicle.chapter_9.body", "On the slag flats, the signal gantry is the first thing you can see and the last thing anyone looked at. Under its brazier, a strip of tally marks stops midway through the same worker’s name. In Emberwood, the notes are dryer. The timber shelter held the cooling crew, and they drew the roots over the pipe diagram when they ran out of paper. They did not know they were drawing tomorrow’s forest.\n\nThe third witness did not write in ink. Follow the obsidian shore to the low breakwater, where the tide is cut into a glass plate. Together these records tell you why the Forgeborn guarded the valve: it could survive the heat, but it never had the authority to stop feeding it.\n\nField work: search for the signal gantry in the Slag Wastes, the raised lantern shelter in Emberwood, and the low black breakwater at the Obsidian Sea. Newly explored chunks can contain stations. Use the records to read them.");
        tb.add("hotsteel.chronicle.chapter_10.title", "X · Leave the Door Open");
        tb.add("hotsteel.chronicle.chapter_10.subtitle", "— A hearth is a furnace you can leave —");
        tb.add("hotsteel.chronicle.chapter_10.body", "The heart still beats when you carry it away from the altar. The three records disagree on the color of the fire; on the number of people who left that night, they agree exactly. No one. The survey crew did not think a louder furnace would fix that. They drew three loops, and for the first time allowed each one to be switched off.\n\nBind the records to the Forge Heart, not as a claim on the old works but as instructions for the new one. A shard that remembers an echo will keep the channels apart. In the wastes use the relay to cut rock and withstand recoil; in the forest it will lift you and light the understory; above the sea it will slow your fall and turn aside the heat. Then take your hand off the lever. Someone else may need it later.\n\nTerminal work: obtain a Forge Heart from the Forgeborn, recover an Echo Shard from an ancient city, and craft the Concord Relay. It spends one Molten Shard per activation. The relay works only in the Molten Realm and has a 45-second cooldown.");
        tb.add("message.hotsteel.compass_no_station", "No unclaimed survey station within 80 blocks of loaded Molten Realm terrain.");
        tb.add("survey.hotsteel.slag_signal", "Slag Signal Gantry");
        tb.add("survey.hotsteel.ember_archive", "Emberwood Shelter");
        tb.add("survey.hotsteel.obsidian_breakwater", "Obsidian Breakwater");
        tb.add("message.hotsteel.portal_no_site", "No clear, safe arrival site was found in the Molten Realm. The gateway did not move you.");
        tb.add("subtitles.hotsteel.slag_flood", "Slag boils over");
        tb.add("subtitles.hotsteel.ember_ambience", "Portal thrums");
        tb.add("subtitles.hotsteel.brazier_crackle", "Brazier crackles");
        tb.add("subtitles.hotsteel.smelter_idle", "Furnace sputters");
        tb.add("subtitles.hotsteel.crop_swath", "Sickle sweeps through crops");
        tb.add("subtitles.hotsteel.furrow", "Hot hoe cuts a furrow");
        tb.add("subtitles.hotsteel.ash_furrow", "Molten hoe loosens soil");
        tb.add("subtitles.hotsteel.flint_pop", "Hot steel sparks");
        tb.add("subtitles.hotsteel.ember_throw", "Fireball whistles");
        tb.add("subtitles.hotsteel.trident_tone", "Trident rings in flight");
        tb.add("subtitles.hotsteel.incense", "Molten steel resonates");
        tb.add("subtitles.hotsteel.page_shake", "Scorched page rustles");
    }
}
