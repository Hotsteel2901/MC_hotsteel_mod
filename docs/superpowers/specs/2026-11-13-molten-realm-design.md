# Hot Steel 4.0「熔炉界」设计规格

- **日期**: 2026-11-13
- **平台**: Minecraft 1.21.1 / Java 21 / Fabric（沿用现有工具链）
- **mod id**: `hotsteel`
- **目标**: 在 3.x 的装备与剧情之上，加入第一个完整维度，作为「暮色森林 / 以太」级别扩展的第一块地基。

## 1. 维度

| 项 | 值 |
|---|---|
| id | `hotsteel:molten_realm` |
| 类型 | `hotsteel:molten_realm`（dimension_type） |
| 生成器 | `minecraft:noise` + 自定义 `noise_settings` |
| 高度 | min_y 0 / height 256 / logical_height 128 |
| 环境 | 无天空、有天花板、固定时间 18000、超热、岩浆为默认流体 |
| 群系源 | `minecraft:multi_noise`，三个自定义群系 |
| 音效/雾效 | 复用原版下界环境音与 `minecraft:the_nether` 维度效果（后续可替换为自定义 DimensionSpecialEffects） |

### 1.1 群系

1. **熔渣荒原 `hotsteel:slag_wastes`** — 黑色熔渣岩、岩浆湖、熔渣尖柱；熔渣爬虫/火翼灵/烈火怨灵/岩浆怪。
2. **余烬森林 `hotsteel:emberwood`** — 灰烬地面、发光的余烬木；火翼灵与熔渣爬虫。
3. **黑曜石海 `hotsteel:obsidian_sea`** — 岩浆海、黑曜石岛、玄武岩石柱；烈火怨灵/岩浆怪。

### 1.2 世界生成

- `hotsteel:molten_realm` noise settings：以原版下界 noise router 为底，默认方块换为 `hotsteel:molten_slag`，默认流体为岩浆，表面规则按群系铺设熔渣岩/灰烬/黑曜石。
- `hotsteel:molten_shard_ore`：`minecraft:ore` 配置，目标为 `hotsteel:molten_slag_replaceable` 标签，掉落熔核碎片。
- `hotsteel:slag_spire`：`minecraft:basalt_columns` 配置，柱体为熔渣岩。
- `hotsteel:ember_tree`：`minecraft:tree` 配置，余烬木原木 + 余烬木叶，灰烬为土。
- `hotsteel:molten_forge_ruin`：自定义 `Feature`，在三种群系的地表以 1/60 概率生成 9×9 熔炉遗迹——焦黑砖外圈、熔渣地面、四根热钢砖断柱、中央 3×3 热钢基座 + 熔火祭坛，以及一口战利品箱（`hotsteel:chests/molten_forge_ruin`）。这是熔炉界第一个「地牢式」地标，也是后续 jigsaw 结构的锚点。
- 复用原版 `minecraft:spring_lava`、`minecraft:glowstone_extra`、`minecraft:small_basalt_columns`、`minecraft:large_basalt_columns`。

## 2. 传送门

- **框架**：5×5 热钢块（或熔铸块）实心方框，内部 3×3 空洞。
- **点火**：`hotsteel:molten_portal_igniter`（熔炉钥匙，熔核 + 热钢锭无序合成）右键框架任意方块。
- **门方块**：`hotsteel:molten_portal`，`axis` 属性，使用原版 `Portal` 接口（20 tick 传送延迟、乘客一起传送、传送冷却）。
- **目的地**：熔炉界固定在 (0, 120, 0) 附近的起始熔炉平台；主世界在玩家当前 x/z 的地表生成返程门。
- **返程**：走进任意熔炉传送门即可；目的地会自动建造 5×5 平台 + 门框。

## 3. 新增内容

| 类型 | id |
|---|---|
| 方块 | `molten_slag`, `ash_block`, `molten_shard_ore`, `ember_log`, `ember_leaves`, `molten_portal`（无物品） |
| 物品 | `molten_portal_igniter` |
| 配方 | 熔炉钥匙（熔核 + 热钢锭）；余烬木 → 木炭 |
| 成就 | `enter_molten_realm`（changed_dimension） |
| 地标 | `molten_forge_ruin`（自定义 Feature，含战利品箱） |
| 贴图 | 7 张方块/物品贴图 + 32 帧动画传送门贴图（`tools/gen_molten_realm_textures.py` 生成） |

## 4. 技术取舍

- **不写自定义 ChunkGenerator**：先用原版 noise 生成器 + 自定义 noise settings，降低回归风险；后续需要独特地形（浮空锻炉岛、熔岩瀑布）时再替换。
- **维度 JSON 手写**：维度/群系/feature 属于 datapack 注册表，放在 `src/main/resources/data/hotsteel/...`；datagen 只负责模型、战利品、标签、语言。
- **传送门复用原版 Portal 管线**：不自己实现传送计时与乘客处理，减少多人/跨维度边界问题。
- **纹理无第三方依赖**：`tools/gen_molten_realm_textures.py` 用标准库 zlib 直接写 PNG，保证可复现。

## 5. 验收

- `./gradlew build` 通过。
- `./gradlew runDatagen` 后 `src/main/generated` 无差异（CI 已改为 `git status --porcelain` 检查未跟踪文件）。
- 专用服务端启动无维度/群系/feature 注册表错误。
- 客户端进入熔炉界：地形、群系、矿石、余烬木、传送门粒子正常；返程门可用。

## 6. 下一阶段（朝大型模组）

1. **结构系统**：为每个群系加入 1-2 座地牢/遗迹（jigsaw 或自定义 Structure），带战利品与 BOSS 房。
2. **进度门槛**：用 BOSS 掉落物解锁下一群系/下一座地牢，形成暮色森林式线性推进。
3. **生物扩充**：每个群系 4-6 种专属生物，补充远程/飞行/群体 AI。
4. **音频**：自定义环境音、BOSS 音乐、方块音效（`sounds.json` + 资源）。
5. **数据驱动**：把装备套装、工具能力、战利品改为标签/数据驱动，减少中央文件枚举。
6. **测试**：Fabric GameTest + 专用服务端 smoke test + 多人传送测试。
