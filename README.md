# Hot Steel · 热钢

A Fabric content mod for **Minecraft 1.21.1** (Java 21) built around a molten
forging fantasy: steel, Hot Steel, Molten Steel, the **Molten Realm** dimension,
set bonuses, a sixteen-volume chronicle, and distinct boss encounters.

**6.0.0 · When the Bells Fall Quiet / 末钟止息** adds a native Last Bell Observatory, two approaches to its instruments, three pressure waves, two epilogues, and a practical lantern reward. [Complete main story and upgrade guide / 完整主线攻略](docs/6.0-last-bell.md).

**5.5 · Reading the Tide / 双尺听潮** gives the waterline a walkable two-gauge survey and a daybook that remembers the next landmark. See the [bilingual route and 5.4 save notes](docs/5.5-waterline.md).

**5.4 · Wayline Expedition / 归线远征** links earlier landmarks with a choice of two field routes and a
native interactive chart. [5.4 field guide / 归线远征游玩与升级说明](docs/5.4-wayline.md).

**5.3 · Undertow Kiln / 沉汐窑** adds a native three-ring descent in the Reach, the Silt Bell's
three-stage pressure encounter, and a return charm. [5.3 field guide / 沉汐窑游玩与升级说明](docs/5.3-undertow-kiln.md).

**5.2 · Fourfold Archive / 四契回廊** connects the five old Circuit Marks to a
native 47×47 hall and a player-owned, paged exploration chart.
[5.2 Field guide / 游玩与升级说明](docs/5.2-fourfold-archive.md).

**5.1 · Field Surveys / 逐境勘察** adds three original field expeditions, a
player-owned folio, and a registration and progression repair pass.
[5.1 Field guide / 游玩与升级说明](docs/5.1-field-surveys.md).

**5.0 · The Last Reach / 熔炉余境** continues beyond the Concord Relay with a
second dimension, five themed regions, four open-order circuits and a finale.
Each region has its own guardian, field outpost, survey vault, and score.
[5.0 Field guide / 游玩与升级说明](docs/5.0-last-reach.md).

**4.2 · The Foundry Survey** expands the three biomes with distinct field
stations and archives, adds a terrain-adaptive endgame relay, and redraws
Hot Steel’s equipment, creatures, and environment. [4.2 Field guide](docs/4.2-field-guide.md).

[游玩指南 / Player Guide](游玩指南.md)

## Features

- **Material chain:** iron → crude steel → steel → Hot Steel → Molten Steel, with
  a lava-quenching step and a Nether-sourced Molten Core.
- **Two full gear sets:** Hot Steel (utility) and Molten Steel (molten dominance),
  each with per-slot abilities and set bonuses.
- **Super Fire Resistance:** 2-piece fire immunity, 4-piece lava immunity, lava
  walking, and the Molten Body heal-in-lava trait.
- **Molten Realm dimension:** a sealed forge-world with three biomes — Slag
  Wastes, Emberwood, and the Obsidian Sea — plus Molten Shard Ore, Emberwood
  trees, lava seas, and a reusable portal.
- **The Molten Age:** a readable in-game chronicle (Codex), scorched pages, a
  fifteen-volume chronicle, exploration advancements, and the Ancient Forgeborn boss.
- **Quality of life:** auto-smelting tools, whole-tree felling, area digging,
  area tilling, crop harvesting, auto-cooking fishing rod, and more.

## Requirements

| Component | Version |
|---|---|
| Minecraft | 1.21.1 |
| Fabric Loader | ≥ 0.19.3 |
| Fabric API | ≥ 0.116.13 |
| Java | 21 |

## Build

```bash
./gradlew build
```

The remapped jar is written to `build/libs/hotsteel-<version>.jar`.
The build runs the server-side regression suite. To refresh the committed
Fabric datagen resources or run GameTest separately:

```bash
./gradlew runDatagen
./gradlew runGameTest
```

## Install

1. Install Fabric Loader and Fabric API for 1.21.1.
2. Drop the jar from `build/libs/` into `.minecraft/mods/`.
3. Launch the game. The **Hot Steel** creative tab contains all content.

## Project layout

- `src/main/java/com/hotsteel` — common code (registries, content, logic, lore, datagen, mixins)
- `src/main/resources` — hand-written assets, dimension/worldgen JSON, advancements
- `src/main/generated` — datagen output (models, blockstates, loot tables, tags, lang)
- `docs/superpowers/specs` — design documents
- `tools` — texture generation scripts

## License

MIT — see [LICENSE](LICENSE) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for current original art and earlier release notices.
