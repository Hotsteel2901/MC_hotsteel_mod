# Hot Steel · 热钢

A Fabric content mod for **Minecraft 1.21.1** (Java 21) built around a molten
forging fantasy: steel, Hot Steel, Molten Steel, the **Molten Realm** dimension,
set bonuses, a five-chapter chronicle, and a three-phase boss.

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
  five-chapter advancement chain, and the Ancient Forgeborn boss.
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
Data generation is part of the build; to refresh the generated resources:

```bash
./gradlew runDatagen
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

MIT — see [LICENSE](LICENSE). Some entity textures are recolored derivatives of
vanilla Minecraft textures and are not covered by the MIT license; see
[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
