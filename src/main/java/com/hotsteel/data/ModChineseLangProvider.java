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

public class ModChineseLangProvider extends FabricLanguageProvider {

    public ModChineseLangProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, "zh_cn", registries);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder tb) {
        for (var pair : com.hotsteel.frontier.ReachText.ZH) tb.add(pair[0],pair[1]);
        for (var pair : com.hotsteel.frontier.ReachFieldText.ZH) tb.add(pair[0],pair[1]);
        for (var pair : com.hotsteel.archive.ArchiveText.ZH) tb.add(pair[0],pair[1]);
        for (var pair : com.hotsteel.kiln.KilnText.ZH) tb.add(pair[0],pair[1]);
        for (var pair : com.hotsteel.wayline.WaylineText.ZH) tb.add(pair[0],pair[1]);
        for (var pair : com.hotsteel.finale.LastBellText.ZH) tb.add(pair[0],pair[1]);
        // ---- 基础材料与方块 ----
        tb.add(ModItems.CRUDE_STEEL, "粗钢");
        tb.add(ModItems.STEEL_INGOT, "钢锭");
        tb.add(ModItems.HOT_STEEL_INGOT, "热钢锭");
        tb.add(ModItems.HOT_STEEL_NUGGET, "热钢粒");
        tb.add(ModItems.MOLTEN_CORE, "熔核");
        tb.add(ModItems.HOT_STEEL_APPLE, "热钢苹果");
        tb.add(ModBlocks.CRUDE_STEEL_BLOCK, "粗钢块");
        tb.add(ModBlocks.STEEL_BLOCK, "钢块");
        tb.add(ModBlocks.HOT_STEEL_BLOCK, "热钢块");
        tb.add(ModBlocks.HOT_STEEL_STAIRS, "热钢楼梯");
        tb.add(ModBlocks.HOT_STEEL_SLAB, "热钢台阶");
        tb.add(ModBlocks.HOT_STEEL_WALL, "热钢墙");
        tb.add(ModBlocks.HOT_STEEL_FORGE, "热钢锻炉");
        tb.add(ModBlocks.HOT_STEEL_SMELTER, "热钢熔炼池");
        tb.add(ModBlocks.HOT_STEEL_DOOR, "热钢门");
        tb.add(ModBlocks.HOT_STEEL_TRAPDOOR, "热钢活板门");
        tb.add(ModBlocks.HOT_STEEL_FENCE, "热钢栅栏");
        tb.add(ModBlocks.HOT_STEEL_BRICKS, "热钢砖");
        tb.add(ModBlocks.HOT_STEEL_PRESSURE_PLATE, "热钢压力板");
        tb.add(ModBlocks.HOT_STEEL_LANTERN, "热钢灯笼");
        tb.add(ModBlocks.HOT_STEEL_CHAIN, "热钢锁链");
        tb.add(ModBlocks.HOT_STEEL_LADDER, "热钢梯子");

        // ---- 热钢装备 ----
        tb.add(ModItems.HOT_STEEL_HELMET, "热钢头盔");
        tb.add(ModItems.HOT_STEEL_CHESTPLATE, "热钢胸甲");
        tb.add(ModItems.HOT_STEEL_LEGGINGS, "热钢护腿");
        tb.add(ModItems.HOT_STEEL_BOOTS, "热钢靴子");
        tb.add(ModItems.HOT_STEEL_SWORD, "热钢剑");
        tb.add(ModItems.HOT_STEEL_MACE, "热钢战锤");
        tb.add(ModItems.HOT_STEEL_KNIFE, "热钢刀");
        tb.add(ModItems.HOT_STEEL_PICKAXE, "热钢镐");
        tb.add(ModItems.HOT_STEEL_AXE, "热钢斧");
        tb.add(ModItems.HOT_STEEL_SHOVEL, "热钢铲");
        tb.add(ModItems.HOT_STEEL_HOE, "热钢锄");
        tb.add(ModItems.HOT_STEEL_PAXEL, "热钢镐斧铲");
        tb.add(ModItems.HOT_STEEL_BOW, "热钢弓");
        tb.add(ModItems.HOT_STEEL_CROSSBOW, "热钢弩");
        tb.add(ModItems.HOT_STEEL_TRIDENT, "热钢三叉戟");
        tb.add(ModItems.HOT_STEEL_SHIELD, "热钢盾");
        tb.add(ModItems.HOT_STEEL_ARROW, "热钢箭");
        tb.add(ModItems.HOT_STEEL_FIREBALL, "热钢火球");
        tb.add(ModItems.HOT_STEEL_FISHING_ROD, "热钢钓鱼竿");
        tb.add(ModItems.HOT_STEEL_SICKLE, "热钢镰刀");
        tb.add(ModItems.LAVA_BOTTLE, "熔岩瓶");
        tb.add(ModItems.LAVA_GOLEM_SPAWN_EGG, "熔岩傀儡刷怪蛋");
        tb.add(ModItems.FIRE_WRAITH_SPAWN_EGG, "烈火怨灵刷怪蛋");

        // ---- 实体与效果 ----
        tb.add(ModEntities.HOT_STEEL_TRIDENT, "热钢三叉戟");
        tb.add(ModEntities.HOT_STEEL_ARROW, "热钢箭");
        tb.add(ModEntities.LAVA_BOTTLE, "熔岩瓶");
        tb.add(ModEntities.LAVA_GOLEM, "熔岩傀儡");
        tb.add(ModEntities.FIRE_WRAITH, "烈火怨灵");
        tb.add(ModEntities.SLAG_CRAWLER, "熔渣爬虫");
        tb.add(ModEntities.EMBER_WISP, "火翼灵");
        tb.add(ModEntities.ANCIENT_FORGEBORN, "远古熔铸者");
        tb.add(ModEffects.SUPER_FIRE_RESISTANCE.value(), "超级抗火");
        tb.add(ModEffects.FORGE_BLESSING.value(), "熔炉祝福");

        // ---- 药水 ----
        tb.add("item.minecraft.potion.effect.super_fire_resistance", "超级抗火药水");
        tb.add("item.minecraft.potion.effect.super_fire_resistance_long", "超级抗火药水");
        tb.add("item.minecraft.potion.effect.super_fire_resistance_strong", "超级抗火药水");
        tb.add("item.minecraft.splash_potion.effect.super_fire_resistance", "喷溅型超级抗火药水");
        tb.add("item.minecraft.splash_potion.effect.super_fire_resistance_long", "喷溅型超级抗火药水");
        tb.add("item.minecraft.splash_potion.effect.super_fire_resistance_strong", "喷溅型超级抗火药水");
        tb.add("item.minecraft.lingering_potion.effect.super_fire_resistance", "滞留型超级抗火药水");
        tb.add("item.minecraft.lingering_potion.effect.super_fire_resistance_long", "滞留型超级抗火药水");
        tb.add("item.minecraft.lingering_potion.effect.super_fire_resistance_strong", "滞留型超级抗火药水");
        tb.add("item.minecraft.tipped_arrow.effect.super_fire_resistance", "超级抗火之箭");
        tb.add("item.minecraft.tipped_arrow.effect.super_fire_resistance_long", "超级抗火之箭");
        tb.add("item.minecraft.tipped_arrow.effect.super_fire_resistance_strong", "超级抗火之箭");
        tb.add(ModCreativeTab.HOT_STEEL_TAB_KEY, "热钢");

        // ---- 熔炉纪元与熔炉界物品方块 ----
        tb.add(ModItems.MOLTEN_SHARD, "熔核碎片");
        tb.add(ModItems.MOLTEN_STEEL_INGOT, "熔铸锭");
        tb.add(ModItems.MOLTEN_STEEL_NUGGET, "熔铸粒");
        tb.add(ModItems.FORGE_HEART, "熔炉之心");
        tb.add(ModItems.HOT_STEEL_CODEX, "热钢手册");
        tb.add(ModItems.SCORCHED_PAGE, "焦痕残页");
        tb.add(ModItems.MOLTEN_PORTAL_IGNITER, "熔炉钥匙");
        tb.add(ModItems.MOLTEN_APPLE, "熔火苹果");
        tb.add(ModItems.EMBER_DASH_CHARM, "余烬瞬步挂坠");
        tb.add(ModItems.FORGE_COMPASS, "熔炉罗盘");

        tb.add(ModBlocks.MOLTEN_STEEL_BLOCK, "熔铸块");
        tb.add(ModBlocks.MOLTEN_ALTAR, "熔火祭坛");
        tb.add(ModBlocks.MOLTEN_GLASS, "熔火玻璃");
        tb.add(ModBlocks.CHARRED_BRICKS, "焦黑砖");
        tb.add(ModBlocks.MOLTEN_STEEL_CHAIN, "熔铸锁链");
        tb.add(ModBlocks.MOLTEN_LANTERN, "熔铸灯");
        tb.add(ModBlocks.MOLTEN_SLAG, "熔渣岩");
        tb.add(ModBlocks.ASH_BLOCK, "灰烬块");
        tb.add(ModBlocks.MOLTEN_SHARD_ORE, "熔核矿石");
        tb.add(ModBlocks.EMBER_LOG, "余烬木原木");
        tb.add(ModBlocks.EMBER_LEAVES, "余烬木叶");
        tb.add(ModBlocks.EMBER_PLANKS, "余烬木板");
        tb.add(ModBlocks.EMBER_STAIRS, "余烬木楼梯");
        tb.add(ModBlocks.EMBER_SLAB, "余烬木台阶");
        tb.add(ModBlocks.POLISHED_MOLTEN_SLAG, "精雕熔渣岩");
        tb.add(ModBlocks.MOLTEN_SLAG_BRICKS, "熔渣砖");
        tb.add(ModBlocks.MOLTEN_BRAZIER, "熔火火盆");
        tb.add(ModBlocks.MOLTEN_PORTAL, "熔炉传送门");

        tb.add("biome.hotsteel.slag_wastes", "熔渣荒原");
        tb.add("biome.hotsteel.emberwood", "余烬森林");
        tb.add("biome.hotsteel.obsidian_sea", "黑曜石海");
        tb.add("dimension.hotsteel.molten_realm", "熔炉界");

        tb.add(ModItems.MOLTEN_STEEL_HELMET, "熔铸头盔");
        tb.add(ModItems.MOLTEN_STEEL_CHESTPLATE, "熔铸胸甲");
        tb.add(ModItems.MOLTEN_STEEL_LEGGINGS, "熔铸护腿");
        tb.add(ModItems.MOLTEN_STEEL_BOOTS, "熔铸靴子");
        tb.add(ModItems.MOLTEN_STEEL_SWORD, "熔铸剑");
        tb.add(ModItems.MOLTEN_STEEL_SCYTHE, "熔铸战镰");
        tb.add(ModItems.MOLTEN_STEEL_PICKAXE, "熔铸镐");
        tb.add(ModItems.MOLTEN_STEEL_AXE, "熔铸斧");
        tb.add(ModItems.MOLTEN_STEEL_SHOVEL, "熔铸铲");
        tb.add(ModItems.MOLTEN_STEEL_HOE, "熔铸锄");
        tb.add(ModItems.MOLTEN_STEEL_PAXEL, "熔铸镐斧铲");
        tb.add(ModItems.MOLTEN_STEEL_MACE, "熔铸战锤");
        tb.add(ModItems.MOLTEN_STEEL_BOW, "熔铸大弓");
        tb.add(ModItems.MOLTEN_STEEL_SHIELD, "熔铸巨盾");

        tb.add(ModItems.SLAG_CRAWLER_SPAWN_EGG, "熔渣爬虫刷怪蛋");
        tb.add(ModItems.EMBER_WISP_SPAWN_EGG, "火翼灵刷怪蛋");
        tb.add(ModItems.ANCIENT_FORGEBORN_SPAWN_EGG, "远古熔铸者刷怪蛋");

        // ---- 悬停说明（机制清晰 + 细腻文采） ----
        tb.add("item.hotsteel.hot_steel_pickaxe.lore", "自动熔炼：镐锋过处，矿石当场化作滚烫金属锭");
        tb.add("item.hotsteel.melee.lore", "灼热之刃：挥斩之间引燃敌躯");
        tb.add("item.hotsteel.hot_steel_arrow.lore", "灼热之矢：破风而去，贯体即燃");
        tb.add("item.hotsteel.armor.lore", "热钢套装：2件火焰结界免疫灼烧；4件激活超级抗火与岩浆行走");
        tb.add("item.hotsteel.hot_steel_sword.lore", "火焰突刺：右键向所望之处劈出一道炽焰");
        tb.add("item.hotsteel.hot_steel_axe.lore", "整树砍伐：断其一木，整株倾颓（潜行可单砍）");
        tb.add("item.hotsteel.hot_steel_shovel.lore", "潜行+右键：一铲掀开 3×3 软土、砂砾与灰烬");
        tb.add("item.hotsteel.hot_steel_hoe.lore", "范围耕地：右键一次犁出 3×3 良田（收割请用热钢镰刀）");
        tb.add("item.hotsteel.hot_steel_fireball.lore", "可投掷：炸裂爆燃，将落点化作火海");
        tb.add("item.hotsteel.lava_bottle.lore", "可投掷：瓶碎之处岩浆奔涌，引燃四野");
        tb.add("item.hotsteel.lava_golem_spawn_egg.lore", "召唤熔岩傀儡——踏浆而行，以炽拳护佑锻炉");
        tb.add("item.hotsteel.fire_wraith_spawn_egg.lore", "召唤烈火怨灵——游荡于火幕间的旧炉亡魂，掉落熔核");
        tb.add("item.hotsteel.hot_steel_fishing_rod.lore", "余烬钓线：出水之鱼，瞬息炙熟");
        tb.add("item.hotsteel.hot_steel_sickle.lore", "一键收割 5×5 成熟作物并自动补种（支持时运附魔）");
        tb.add("block.hotsteel.hot_steel_forge.lore", "手持受损的热钢或熔铸装备右键，以对应金属锭重铸如新");
        tb.add("block.hotsteel.hot_steel_smelter.lore", "将粗矿或钢锭置于其上——顷刻熔炼成锭或淬为热钢");
        tb.add("block.hotsteel.hot_steel_pressure_plate.lore", "炽铁机关：踏足其上的生灵将被骤然灼烧");
        tb.add("item.hotsteel.molten_core.lore", "右键：瞬间熔炼背包中全部矿石并获得短暂超级抗火（空包不消耗）");
        tb.add("item.hotsteel.hot_steel_paxel.lore", "镐斧铲三合一：自动熔炼矿石、整树砍伐，一器通百工");
        tb.add("item.hotsteel.hot_steel_apple.lore", "炽金之果：咬下瞬间，火焰退避、生机复苏");
        tb.add("item.hotsteel.molten_apple.lore", "熔铸圣果：赐予 60 秒超级抗火、再生 II、伤害吸收 II 与力量");
        tb.add("item.hotsteel.ember_dash_charm.lore", "右键·余烬瞬步：化火疾冲并灼烧沿途之敌，短暂免疫坠落（3秒冷却）");
        tb.add("item.hotsteel.forge_compass.lore", "右键感应：燃起引路金焰，探寻周围 36 格内的熔火祭坛、传送门或熔核矿石");
        tb.add("block.hotsteel.hot_steel_chain.lore", "微光防火锁链——悬于岩浆之上亦不熔断");
        tb.add("block.hotsteel.hot_steel_ladder.lore", "永燃微光的炽铁悬梯，火海绝壁皆可攀援");
        tb.add("block.hotsteel.hot_steel_block.lore", "暖炉光环：立于其旁可获被动抗火，亦可作信标与祭坛基座");

        tb.add("item.hotsteel.hot_steel_knife.lore", "迅捷之刃：轻快如电，命中即获 3 秒迅捷 II");
        tb.add("item.hotsteel.hot_steel_mace.lore", "碎地重锤：重击掀起 2.5 格震荡波，击退并震伤四周敌人");
        tb.add("item.hotsteel.molten_steel_sword.lore", "熔火波：右键释放 12 格贯通火浪，焚尽前方群敌");
        tb.add("item.hotsteel.molten_steel_scythe.lore", "焦土收割：横扫 5×5 范围并点燃群敌，斩杀汲取余温回血");
        tb.add("item.hotsteel.molten_steel_pickaxe.lore", "自动熔炼矿石，并有 15% 几率额外析出熔核碎片");
        tb.add("item.hotsteel.molten_steel_axe.lore", "整树砍伐；倒木有 35% 几率当场焦化为木炭");
        tb.add("item.hotsteel.molten_steel_shovel.lore", "潜行+右键：3×3 广域掘进，沙砾经锋瞬化玻璃");
        tb.add("item.hotsteel.molten_steel_hoe.lore", "3×3 耕地，或在农田/作物上右键以炉温催熟周围 5×5 作物");
        tb.add("item.hotsteel.molten_steel_paxel.lore", "终极三合一：集自动熔炼、熔核回收、焦化伐木与 3×3 玻化挖掘于一身");
        tb.add("item.hotsteel.molten_steel_mace.lore", "熔岩震击：重锤落地激起 3.5 格烈焰震荡波，震飞并引燃四方之敌");
        tb.add("item.hotsteel.molten_steel_bow.lore", "熔火爆矢：箭矢威力大增，命中爆裂出炽热火环灼伤周围敌人");
        tb.add("item.hotsteel.molten_steel_shield.lore", "熔铸壁垒：格挡震飞并深燃来敌，赋予自身抗火与伤害吸收");
        tb.add("item.hotsteel.molten_armor.lore", "熔铸套装：2件熔核护膜反燃近战来敌；4件熔铸之躯永久免疫岩浆并持续回血");
        tb.add("item.hotsteel.molten_shard.lore", "熔炉纪元凝固的火髓残片——4 枚可重聚为一枚熔核");
        tb.add("item.hotsteel.forge_heart.lore", "可复用终局圣物：右键唤起 60 秒熔炉祝福、力量与再生（120 秒冷却）");
        tb.add("item.hotsteel.hot_steel_codex.lore", "右键翻阅八卷《熔炉纪元编年史》，聆听旧炉余烬的低语");
        tb.add("item.hotsteel.scorched_page.lore", "焦黑卷边的旧日手记——右键拂去灰烬，复原下一卷失落篇章");
        tb.add("item.hotsteel.slag_crawler_spawn_egg.lore", "召唤熔渣爬虫——成群扑咬的炉渣异兽，掉落熔核碎片");
        tb.add("item.hotsteel.ember_wisp_spawn_egg.lore", "召唤火翼灵——悬空游弋的余烬灵体，远距喷吐火弹");
        tb.add("item.hotsteel.ancient_forgeborn_spawn_egg.lore", "召唤远古熔铸者——三阶蜕变的终局守炉巨像");
        tb.add("block.hotsteel.molten_altar.lore", "仪式核心：立于 3×3 热钢或熔铸基座中央，献上熔核以唤醒古炉之主");
        tb.add("block.hotsteel.molten_steel_block.lore", "炽金熔铸方块——兼具暖炉光环、信标基座与传送门框之能");

        tb.add("item.hotsteel.hot_steel_bow.lore", "灼热之矢：凡由其弦离手之箭，命中皆燃");
        tb.add("item.hotsteel.hot_steel_crossbow.lore", "熔火爆矢：重弩强穿，命中爆燃并震退周围敌人");
        tb.add("item.hotsteel.hot_steel_shield.lore", "熔炉壁垒：格挡反燃并震退来敌，同时赐予短暂抗火");
        tb.add("item.hotsteel.hot_steel_trident.lore", "灼热之戟：无论近刺抑或投掷，贯穿之处烈焰立起");
        tb.add("block.hotsteel.molten_glass.lore", "封存炉温的透光玻璃：抗爆微光，触之者灼");
        tb.add("block.hotsteel.hot_steel_lantern.lore", "满级照度、永不熄灭的炽铁提灯");
        tb.add("block.hotsteel.molten_lantern.lore", "熔炉纪元最璀璨的灯火，照彻黑曜石海的长夜");
        tb.add("block.hotsteel.hot_steel_door.lore", "徒手可启、耐爆防火的热钢重门");
        tb.add("block.hotsteel.hot_steel_trapdoor.lore", "徒手可启、耐爆防火的热钢活板门");
        tb.add("block.hotsteel.hot_steel_fence.lore", "烈焰不侵的热钢栏杆");
        tb.add("block.hotsteel.hot_steel_bricks.lore", "泛着暗红余温的锻炉砌砖");
        tb.add("block.hotsteel.molten_steel_chain.lore", "熔铸金链：比热钢锁链更炽烈明亮");
        tb.add("block.hotsteel.hot_steel_stairs.lore", "发光·防火·耐爆的热钢阶梯");
        tb.add("block.hotsteel.hot_steel_slab.lore", "发光·防火·耐爆的热钢半砖");
        tb.add("block.hotsteel.hot_steel_wall.lore", "发光·防火·耐爆的热钢矮墙");
        tb.add("block.hotsteel.charred_bricks.lore", "历经千年烟火熏染的旧炉焦砖，砖缝仍藏余热");
        tb.add("item.hotsteel.molten_portal_igniter.lore", "右键 5×5 热钢/熔铸框架（内空 3×3），启封通往熔炉界之门");
        tb.add("block.hotsteel.molten_slag.lore", "熔炉界凝固的玄黑炉渣，裂纹深处火脉犹存");
        tb.add("block.hotsteel.ash_block.lore", "覆于余烬林地的绵软灰烬，踏之无声，微温犹在");
        tb.add("block.hotsteel.molten_shard_ore.lore", "深埋于熔渣岩脉中的火髓矿藏，采掘可得熔核碎片");
        tb.add("block.hotsteel.ember_log.lore", "历经烈焰而石化的余烬巨木，触手温润，历劫不焚");
        tb.add("block.hotsteel.ember_leaves.lore", "如垂天星火般的余烬华盖，在灰雾中洒下柔暖橘光");
        tb.add("block.hotsteel.ember_planks.lore", "以余烬原木剖成的焦纹暖木，木理间流淌着细碎金光");
        tb.add("block.hotsteel.molten_slag_bricks.lore", "细琢而成的火山熔渣石材，砖缝隐隐透出地火辉光");
        tb.add("block.hotsteel.molten_brazier.lore", "暖炉圣盆：立于其旁 8 格内可持续获得抗火与温和生命恢复");

        tb.add("entity.hotsteel.ancient_forgeborn.phase2", "远古熔铸者 · 烈焰升华");
        tb.add("entity.hotsteel.ancient_forgeborn.phase3", "远古熔铸者 · 熔炉崩解");

        // ---- 成就（更富韵味与代入感） ----
        tb.add("advancements.hotsteel.crude_steel.title", "这是钢？");
        tb.add("advancements.hotsteel.crude_steel.description", "从高炉的烈风中取出第一块粗钢——粗糙、暗沉，却已有了铁所不曾企及的筋骨。");
        tb.add("advancements.hotsteel.steel_ingot.title", "百炼成钢");
        tb.add("advancements.hotsteel.steel_ingot.description", "将粗钢块再度投入高炉，锻出第一枚真正无惧烈火的钢锭。");
        tb.add("advancements.hotsteel.hot_steel_ingot.title", "饮火成锋");
        tb.add("advancements.hotsteel.hot_steel_ingot.description", "以岩浆或烈火淬炼钢锭，见证热钢在火花四溅中诞生。");
        tb.add("advancements.hotsteel.full_armor.title", "披焰而行");
        tb.add("advancements.hotsteel.full_armor.description", "身披全套热钢甲胄——自此火海为坦途，岩浆成通衢。");
        tb.add("advancements.hotsteel.hot_steel_hoe.title", "终极的终极奉献");
        tb.add("advancements.hotsteel.hot_steel_hoe.description", "以炽热神钢铸成一把锄头。敬你这份近乎偏执的农耕浪漫。");
        tb.add("advancements.hotsteel.steel_block.title", "冷铁成山");
        tb.add("advancements.hotsteel.steel_block.description", "将九枚钢锭合铸为钢块，为漫长的锻造之路积蓄底蕴。");
        tb.add("advancements.hotsteel.hot_steel_block.title", "炽热之基");
        tb.add("advancements.hotsteel.hot_steel_block.description", "铸就一块热钢块——既是暖炉与信标之基，也是开启异界之门的基石。");
        tb.add("advancements.hotsteel.hot_steel_mace.title", "千钧一击");
        tb.add("advancements.hotsteel.hot_steel_mace.description", "锻造热钢战锤，令大地在炽热的轰鸣下颤栗。");
        tb.add("advancements.hotsteel.auto_smelt.title", "镐下生金");
        tb.add("advancements.hotsteel.auto_smelt.description", "以热钢镐敲开矿脉，令矿石在落袋前便已化作澄明金属锭。");
        tb.add("advancements.hotsteel.set_bonus_2.title", "火焰结界");
        tb.add("advancements.hotsteel.set_bonus_2.description", "穿戴两件热钢护甲，令凡火再难近身。");
        tb.add("advancements.hotsteel.tree_felling.title", "一斧倾林");
        tb.add("advancements.hotsteel.tree_felling.description", "挥动热钢斧斩断树干，观整棵巨木应声而倒。");
        tb.add("advancements.hotsteel.area_dig.title", "广域破土");
        tb.add("advancements.hotsteel.area_dig.description", "潜行挥铲，一击掘开 3×3 的厚土或灰烬。");
        tb.add("advancements.hotsteel.forge_repair.title", "归炉重淬");
        tb.add("advancements.hotsteel.forge_repair.description", "在热钢锻炉上重修受损的神兵，令锋芒重焕如初。");
        tb.add("advancements.hotsteel.lava_golem.title", "熔岩守卫");
        tb.add("advancements.hotsteel.lava_golem.description", "以热钢块与雕刻南瓜唤起熔岩傀儡——忠诚、炽热、永不畏火。");
        tb.add("advancements.hotsteel.fire_wraith.title", "平息哀焰");
        tb.add("advancements.hotsteel.fire_wraith.description", "击败游荡于下界的烈火怨灵，夺回它胸中永不冷却的熔核。");
        tb.add("advancements.hotsteel.sickle_harvest.title", "金浪满仓");
        tb.add("advancements.hotsteel.sickle_harvest.description", "以热钢镰刀掠过田垄，瞬息收割并补种整片成熟作物。");
        tb.add("advancements.hotsteel.smelter_use.title", "流火熔池");
        tb.add("advancements.hotsteel.smelter_use.description", "将矿石投入热钢熔炼池，观其在火光一闪间化为精锭。");
        tb.add("advancements.hotsteel.molten_core.title", "不熄火髓");
        tb.add("advancements.hotsteel.molten_core.description", "捧起一枚仍在搏动的熔核——旧炉纪元最危险也最珍贵的火种。");
        tb.add("advancements.hotsteel.molten_core_use.title", "一念成炉");
        tb.add("advancements.hotsteel.molten_core_use.description", "借熔核之威，顷刻熔炼满囊矿藏。");
        tb.add("advancements.hotsteel.hot_steel_paxel.title", "万用神兵");
        tb.add("advancements.hotsteel.hot_steel_paxel.description", "将镐、斧、铲融于一柄热钢镐斧铲之中。");
        tb.add("advancements.hotsteel.hot_steel_apple.title", "吞火试锋");
        tb.add("advancements.hotsteel.hot_steel_apple.description", "咬下一枚滚烫的热钢苹果——烫口，但保命。");
        tb.add("advancements.hotsteel.hot_steel_chain.title", "悬火金链");
        tb.add("advancements.hotsteel.hot_steel_chain.description", "锻出一条发光防火的热钢锁链。");
        tb.add("advancements.hotsteel.enter_molten_realm.title", "熔炉之门彼端");
        tb.add("advancements.hotsteel.enter_molten_realm.description", "穿过炽烈光幕，踏入被时间遗忘的熔炉界。");

        // ---- 编年史八卷主线成就 + 新装备成就 ----
        tb.add("advancements.hotsteel.chapter_1.title", "卷一 · 寒铁初醒");
        tb.add("advancements.hotsteel.chapter_1.description", "冶炼第一枚钢锭，翻开《熔炉纪元编年史》的序页。");
        tb.add("advancements.hotsteel.chapter_2.title", "卷二 · 焚血淬锋");
        tb.add("advancements.hotsteel.chapter_2.description", "令钢锭饮尽岩浆之火，铸就第一枚热钢锭。");
        tb.add("advancements.hotsteel.chapter_3.title", "卷三 · 烬中哀歌");
        tb.add("advancements.hotsteel.chapter_3.description", "拾得熔核碎片，听见火幕深处旧炉亡魂的低语。");
        tb.add("advancements.hotsteel.chapter_4.title", "卷四 · 铸骨为炉");
        tb.add("advancements.hotsteel.chapter_4.description", "将熔核与热钢相融，锻成沉重而炽烈的熔铸锭。");
        tb.add("advancements.hotsteel.chapter_5.title", "卷五 · 古炉苏醒");
        tb.add("advancements.hotsteel.chapter_5.description", "在熔火祭坛击败远古熔铸者，继承仍在搏动的熔炉之心。");
        tb.add("advancements.hotsteel.chapter_6.title", "卷六 · 裂隙彼岸");
        tb.add("advancements.hotsteel.chapter_6.description", "以熔炉钥匙启封传送门，亲眼见证焦土与火海交织的熔炉界。");
        tb.add("advancements.hotsteel.chapter_7.title", "卷七 · 烬木长眠");
        tb.add("advancements.hotsteel.chapter_7.description", "步入灰烬覆地的余烬森林，采下一段历经千年不灭的余烬原木。");
        tb.add("advancements.hotsteel.chapter_8.title", "卷八 · 永燃终章");
        tb.add("advancements.hotsteel.chapter_8.description", "集齐全部焦痕残页，读尽守炉人留给后来者的最后一封长信。");
        tb.add("advancements.hotsteel.molten_paxel.title", "熔铸百工");
        tb.add("advancements.hotsteel.molten_paxel.description", "锻造熔铸镐斧铲——掘矿、伐木、移山，皆归掌中。");
        tb.add("advancements.hotsteel.molten_brazier.title", "永夜暖炉");
        tb.add("advancements.hotsteel.molten_brazier.description", "筑起一座熔火火盆，在异界焦土中点亮属于自己的庇护之火。");
        tb.add("advancements.hotsteel.ember_dash_charm.title", "踏火流光");
        tb.add("advancements.hotsteel.ember_dash_charm.description", "锻成余烬瞬步挂坠，从此身化流火，疾掠岩浆之上。");

        // ---- 聊天与动作栏提示 ----
        tb.add("message.hotsteel.flame_ward_on", "火焰结界已启——凡火退避，再难伤你分毫。");
        tb.add("message.hotsteel.flame_ward_off", "火焰结界已散去。");
        tb.add("message.hotsteel.super_fire_on", "超级抗火已成——岩浆亦将臣服于你足下。");
        tb.add("message.hotsteel.super_fire_off", "超级抗火已褪去。");
        tb.add("message.hotsteel.forge_no_damage", "此器锋芒完好，无需重淬。");
        tb.add("message.hotsteel.forge_need_ingots", "炉料不足：尚需 %s 枚%s方能重铸。");
        tb.add("message.hotsteel.forge_repair", "已在锻炉中重淬如新（消耗 %s 枚%s）。");
        tb.add("message.hotsteel.molten_core_empty", "行囊中并无可供熔炼的矿石，熔核安然无恙。");
        tb.add("message.hotsteel.molten_core_smelted", "熔核骤燃——行囊中 %s 份矿石瞬息成锭！");
        tb.add("message.hotsteel.forge_heart_invoked", "熔炉之心共鸣长鸣——60 秒熔炉祝福、力量与再生已降临！");
        tb.add("message.hotsteel.compass_found", "引路金焰指向最近的%s（相距约 %s 格，坐标 %s, %s, %s）。");
        tb.add("message.hotsteel.compass_none", "指针微微一颤随即归于沉寂——周围 36 格内未感应到祭坛、门扉或熔核矿脉。");

        tb.add("message.hotsteel.altar_hint", "手持熔核轻触祭坛，方可唤醒沉睡的远古熔铸者。");
        tb.add("message.hotsteel.altar_needs_platform", "仪式未成：祭坛正下方须铺满完整的 3×3 热钢块或熔铸块基座。");
        tb.add("message.hotsteel.altar_boss_present", "远古熔铸者的怒焰仍在近旁翻涌——先了结眼前这一战。");
        tb.add("message.hotsteel.altar_awakened", "地脉轰鸣，焦灰四起——沉睡万古的远古熔铸者苏醒了！");
        tb.add("message.hotsteel.forgeborn_defeated", "巨像崩落如陨星，唯有那枚不熄的熔炉之心静静落入你掌中。");
        tb.add("message.hotsteel.codex_progress", "《熔炉纪元编年史》已复原 %s / %s 卷。");
        tb.add("message.hotsteel.page_recovered", "灰烬簌簌剥落，焦痕残页为你复原了：%s");
        tb.add("message.hotsteel.page_already_complete", "残页能修补的卷册都已恢复。后续卷册需要调查见证与传炉。");
        tb.add("message.hotsteel.page_needs_journey", "先踏入熔炉界并取得余烬原木，才能修补第八卷。");
        tb.add("message.hotsteel.page_final_locked", "残页难以承载第五卷的重量——唯有亲手击败远古熔铸者，方能夺回那一页。");
        tb.add("message.hotsteel.molten_body_on", "熔铸之躯已成——你即是行走的锻炉，岩浆将永世温养你的血脉！");
        tb.add("message.hotsteel.molten_body_off", "熔铸之躯已解。");
        tb.add("message.hotsteel.portal_ignited", "炽烈火幕轰然合拢——通往熔炉界的门扉已然洞开！");
        tb.add("message.hotsteel.portal_needs_frame", "门框未合：请以热钢块或熔铸块筑起 5×5 实心方框（内部留出 3×3 空洞）。");

        // ---- 手册 GUI ----
        tb.add("gui.hotsteel.codex.title", "《熔炉纪元编年史》");
        tb.add("gui.hotsteel.codex.scroll_hint", "滑动滚轮以续读下文");
        tb.add("gui.hotsteel.codex.volume_counter", "第 %s / %s 卷");
        tb.add("gui.hotsteel.codex.prev", "◀ 上一卷");
        tb.add("gui.hotsteel.codex.next", "下一卷 ▶");

        // =====================================================================
        //  《熔炉纪元编年史》八卷全文（细腻文学重写）
        // =====================================================================

        tb.add("hotsteel.chronicle.chapter_1.title", "卷一 · 寒铁初醒");
        tb.add("hotsteel.chronicle.chapter_1.subtitle", "“炉火燃至天明，而天明即是钢铁。”");
        tb.add("hotsteel.chronicle.chapter_1.body",
            "在一切尚未被称作「熔炉纪元」的漫长寒夜里，世间的铁匠只认得铁。\n\n"
            + "铁是温顺的，却也太过脆弱。它经得起凿石与犁田，却经不起地底深处愈发躁动的地火；待到暮冬雪落，铁砧上的余温散得极快，仿佛天地间的一切金属都注定归于沉寂。\n\n"
            + "改变始于一个无人记清年号的霜夜。一位守炉四十载的老匠人没有在子时熄灭风箱，而是将整座高炉的通风口推至极限，把寒铁投入近乎发白的炭心。火舌舔舐砖壁的声响宛如远雷，整座工坊的雪水顺着屋檐滴落，在半空便蒸作白雾。\n\n"
            + "翌日破晓，炉灰凉透。他在满坑灰烬里拨出一块色泽晦暗、断面粗粝的金属——那便是第一块「粗钢」。它丑陋、桀骜、敲击时带着沉闷的回响，却在砂轮下迸出铁从未有过的锐利火星。\n\n"
            + "老匠人将四块粗钢合铸成块，再度投入烈焰深处反复锻打、折叠、去渣。待到第七日黄昏，第一枚通体冷冽、即便坠入火海亦不损分毫的「钢锭」终于卧于铁砧之上。编年史的扉页由此落笔：\n\n"
            + "『铁乃凡骨，钢方成脊；炉火燃至天明，而天明即是钢铁。』");

        tb.add("hotsteel.chronicle.chapter_2.title", "卷二 · 焚血淬锋");
        tb.add("hotsteel.chronicle.chapter_2.subtitle", "“金属竟仍记得自己诞生时的温度。”");
        tb.add("hotsteel.chronicle.chapter_2.body",
            "冷硬的钢锭虽能抵御寻常炉火，却仍不足以踏足那片灼热的深渊。很快，便有年轻的匠人背起成捆钢锭，沿着地脉裂隙一路向下，直至脚下奔涌起耀眼的赤金火河。\n\n"
            + "起初，人们以为这不过是徒劳的狂想——世间万物入岩浆皆化乌有。可当第一枚钢锭被抛入翻滚的熔流，它既没有沉没消融，也没有化作青烟，反而在火海里静静浮沉了五息。待它破浆而出时，一阵清越如龙吟的嗤响震落了洞顶碎石。\n\n"
            + "它不再是冰冷的灰银，而是通体流转着琥珀与熔金的辉光，即便置于伸手不见五指的矿洞深处，亦如一盏永不熄灭的炭灯。人们称它为「热钢」——喝饱了山峦之血的活金属。\n\n"
            + "更令匠人们屏息的，是披上热钢甲胄之后发生的异象：火星掠过甲片时竟如受惊的飞萤般自行退避；若四件俱全，穿戴者甚至能踏在沸腾的岩浆之上如履平地，衣袂不焦，呼吸如常。\n\n"
            + "后世史官在残卷旁注了一行极轻的批语：『并非热钢驯服了火焰，而是火焰在它身上认出了久别重逢的故人。』");

        tb.add("hotsteel.chronicle.chapter_3.title", "卷三 · 烬中哀歌");
        tb.add("hotsteel.chronicle.chapter_3.subtitle", "“它们身裹烈焰，只与倾听余烬者低语。”");
        tb.add("hotsteel.chronicle.chapter_3.body",
            "顺着热钢照亮的道路，探炉者们跨过了黑曜石门扉，步入漫天灰雪的下界。起初他们只当那里是取之不尽的天然熔炉，直到他们在玄武岩与火幕之间，听见了风箱般的呜咽。\n\n"
            + "那是「烈火怨灵」——既非血肉，亦非寻常魔物。它们由旧日崩塌的古锻炉里未散的执念与地火凝成，周身环绕着永不坠落的火环，在噼啪作响的余烬里游荡。而在它们脚下的焦岩缝隙中，成群的「熔渣爬虫」与悬空的「火翼灵」如同忠实的守墓犬，日夜啃噬着冷却的矿渣。\n\n"
            + "每一只烈火怨灵的胸膛深处，都跳动着一枚「熔核」——一团被压缩至极致的炽热火髓，纵使沉入千尺寒潭也绝不熄灭。而熔渣爬虫破碎后的残躯里，也偶能拾得零星的「熔核碎片」。\n\n"
            + "探炉者们为了夺取熔核付出了惨痛代价，不少人的名字永远留在了焦黑的岩壁上。然而活下来的人都明白，若想让锻造技艺迈过凡俗的门槛，就必须直面这些火中亡魂。\n\n"
            + "一位幸存者在焦痕残页的背面写道：『别怕它们的怒火——那只是被遗忘的工坊，仍在呼唤新的掌灯人。』");

        tb.add("hotsteel.chronicle.chapter_4.title", "卷四 · 铸骨为炉");
        tb.add("hotsteel.chronicle.chapter_4.subtitle", "“铁愈重，心愈热；人入甲中，甲成其骨。”");
        tb.add("hotsteel.chronicle.chapter_4.body",
            "如何驾驭一枚暴烈的熔核，曾难倒了整整三代锻造大师。寻常熔炉承受不住它的灼威，铁锤落下时反被震裂虎口。\n\n"
            + "转机降临在一个雷雨交加的深夜。一名无名铁匠将四枚热钢锭围拢成阵，把滚烫的熔核按入正中，趁金属白炽如日的一瞬挥锤急锻。火星如暴雨般倾泻而下，照亮了整座山谷的乌云；待到最后一锤落下，热钢与熔核竟彼此吞噬、重塑纹理，在铁砧上凝成两枚沉重得近乎反常的暗金金属——「熔铸锭」。\n\n"
            + "它不再仅仅是防身的工具，而是一件拥有脉搏的活甲。当四件熔铸甲胄合拢于身，穿戴者会听见胸口传来低沉而稳健的共鸣，宛如一座苏醒的巨型风箱——史书称之为「熔铸之躯」。自此，烈焰与岩浆不再只是无害，反倒会化作温润的暖流，缓缓缝合穿戴者的创口。\n\n"
            + "而以熔铸锭铸就的兵刃与百工之器，也各自染上了火的性情：镐锋能自矿石中析出火髓，斧刃令倒木当场焦化成炭，战镰挥落则掠夺垂死余温以养己身。\n\n"
            + "第一名身披全套熔铸甲胄的先驱，曾在岩浆海畔留下这样一句刻字：『自今日起，我不再寻找锻炉——我便是锻炉本身。』");

        tb.add("hotsteel.chronicle.chapter_5.title", "卷五 · 古炉苏醒");
        tb.add("hotsteel.chronicle.chapter_5.subtitle", "“在第一座炉火燃起之前，它便已在灰烬中守望。”");
        tb.add("hotsteel.chronicle.chapter_5.body",
            "然而，所有关于熔铸的技艺都只是失落纪元的残响。编年史最深处记载着一座古老的仪式：以九块热钢块铺就方正基座，于中央立起「熔火祭坛」，再以一枚炽热的熔核作为信物献上。\n\n"
            + "那是向太古守炉人递出的战书。随着地脉深处传来金属撕裂般的巨响，沉睡了不知多少纪元的「远古熔铸者」自火柱中步出。它曾是旧世界所有锻炉的庇护神，却在漫长孤寂与失控地火的侵蚀下，化作了只知焚尽一切入侵者的三阶巨像。\n\n"
            + "初战之时，它如移动的玄铁堡垒，重拳撼地、召唤熔渣爬虫围猎；待血脉燃至七成，旧壳崩裂，它舒展烈焰双翼与四臂升空，化作烈焰升华之姿，洒下扇形火弹与焚天火环；直至绝境三成，它彻底舍弃神圣仪态，以熔炉崩解的狂暴形态俯冲撕扯，令陨火自穹顶倾盆而落，大地裂出滚烫岩浆。\n\n"
            + "唯有在三轮劫火中屹立不倒的勇者，方能亲眼见证这尊太古巨像轰然跪落。它熄灭前的最后一瞬没有怨恨，只有如释重负的低鸣——那枚跳动了万古的「熔炉之心」自它胸口滑落，从此归于新主，永不枯竭。");

        tb.add("hotsteel.chronicle.chapter_6.title", "卷六 · 裂隙彼岸");
        tb.add("hotsteel.chronicle.chapter_6.subtitle", "“热钢为骨，熔核为钥，门后是旧世界的余烬。”");
        tb.add("hotsteel.chronicle.chapter_6.body",
            "击败远古熔铸者之后，世人一度以为熔炉纪元的秘密已然尽数揭晓。直到有人在祭坛底座的焦砖缝里，摸到了半行被高温熔得几乎辨认不出的铭文：\n\n"
            + "『五尺热钢立门扉，三尺虚空纳赤辉；熔核作匙轻一叩，旧炉千秋自此归。』\n\n"
            + "原来，远古熔铸者所守护的并非一座孤零零的祭坛，而是一整个被封印在时间之外的锻造维度——「熔炉界」。当人们依古法筑起五格见方的热钢门框，以热钢锭与熔核合铸成「熔炉钥匙」轻叩其上时，一道流淌着液态金焰的光幕轰然成形。\n\n"
            + "踏入光幕的一瞬，耳畔所有的风声、鸟鸣与雨声骤然远去，取而代之的是永不停歇的低沉炉鸣。这里没有昼夜交替，亦无星月升落；穹顶之上是厚重如铁的玄黑岩盖，脚下则是无边无际的熔渣荒原与沸腾的黑曜石海。\n\n"
            + "空气中飘浮着细碎而温热的金灰，仿佛整片天地就是一座仍在缓缓呼吸的巨型熔炉。远古的铁匠们并未消亡——他们只是把整座文明，连同最后的火种，一同封存进了这片永夜之境。");

        tb.add("hotsteel.chronicle.chapter_7.title", "卷七 · 烬木长眠");
        tb.add("hotsteel.chronicle.chapter_7.subtitle", "“灰烬之下并非死寂，每一片落叶都是一豆微灯。”");
        tb.add("hotsteel.chronicle.chapter_7.body",
            "若你有勇气穿过熔渣尖柱林立的荒原，便会在雾气稍缓处遇见熔炉界最温柔的奇观——「余烬森林」。\n\n"
            + "这里的地面覆着厚厚一层绵软的灰烬，踩上去悄无声息，却隐隐透着暖意。一株株高大挺拔的「余烬木」扎根于灰海之中，它们的树皮早已被千年地火煅烧成石化般的深褐，木理深处却流淌着琥珀色的微光；枝头繁茂的「余烬木叶」宛如千万盏悬于半空的橘红纸灯，把本该肃杀的永夜映照得静谧而安详。\n\n"
            + "再往深处，越过翻涌的黑曜石海，荒凉的岩坡上偶尔会矗立起残破的「熔炉遗迹」——焦黑砖砌成的方台、断折的热钢砖柱、摇曳的熔铸灯火，以及一口积满烟尘的旧木箱。箱中常常封存着前人遗留的热钢锭、熔核碎片，与被烤得卷边的焦痕残页。\n\n"
            + "据说，每一座遗迹都是旧纪元守炉人的哨所。他们曾在这里以余烬木为梁、熔渣砖为墙，燃起一座座「熔火火盆」抵御深渊寒意，静静等待某位能够听懂炉火语言的新客，手持熔炉罗盘循光而来。");

        tb.add("hotsteel.chronicle.chapter_8.title", "卷八 · 永燃终章");
        tb.add("hotsteel.chronicle.chapter_8.subtitle", "“旧火将尽之时，新焰已在你掌心苏醒。”");
        tb.add("hotsteel.chronicle.chapter_8.body",
            "如果你读到了这一页，说明你已经走完了我们曾走过的全部长路。\n\n"
            + "你见过第一炉粗钢出窑时微弱的火星，感受过钢锭跃入岩浆那一刻震颤指尖的滚烫；你曾与火幕中的怨灵搏杀，曾披上沉重炽热的熔铸之躯，也曾在崩裂的祭坛前接过远古熔铸者沉寂千年的重托。而今，你甚至推开了熔炉界的大门，在余烬森林的微光下翻开了这最后一页。\n\n"
            + "或许你会问：昔日铸就这片维度的先驱们究竟去了何方？答案早已写在每一块热钢、每一片余烬木叶与每一座不熄的火盆里。火焰从不为某一双执锤的手停留，它只眷恋那些敢于在长夜里添柴鼓风的人。\n\n"
            + "旧纪元已随风化作你靴底的灰烬，但这并非终结。当你再一次举起热钢锤、点亮熔火火盆、或是将新的钢铁投入火海，新的熔炉纪元便自你手中正式启幕。\n\n"
            + "去吧，后来者。\n"
            + "愿你身披炽铁而不畏霜雪，愿你心怀余烬而不惧长夜。\n"
            + "愿你的熔炉，永不熄灭。");

        // The survey campaign and original sound subtitle captions.
        tb.add("item.hotsteel.slag_log", "轮班刻账");
        tb.add("item.hotsteel.ember_logbook", "余烬林档");
        tb.add("item.hotsteel.tide_record", "黑潮测板");
        tb.add("item.hotsteel.concord_relay", "合鸣传炉");
        tb.add("record.hotsteel.slag_log", "第三声钟响，先卸压再装料。闸门上已经刻不下名字，不值得添一个。");
        tb.add("record.hotsteel.ember_logbook", "最后一道冷却管从树根之间走过。我把它当作普通检修签了字。天亮时，树上结出了第一枚火种。");
        tb.add("record.hotsteel.tide_record", "潮平第三道刻线，等七次呼吸。海面看上去最牢靠的时候，恰恰是它快翻身的时候。");
        tb.add("message.hotsteel.altar_obstructed", "古铸者无法在此成形。请清理祭坛上方的空间。");
        tb.add("message.hotsteel.relay_realm", "传炉只能接通熔炉界的地热。");
        tb.add("message.hotsteel.relay_fuel", "合鸣传炉需要一枚熔火碎片。");
        tb.add("message.hotsteel.relay_slag", "炉渣回路：急迫 II、抗性提升。");
        tb.add("message.hotsteel.relay_ember", "树根回路：跳跃提升、夜视。");
        tb.add("message.hotsteel.relay_sea", "黑潮回路：抗火、缓降。");
        tb.add("subtitles.hotsteel.forge_ring", "锻炉鸣响");
        tb.add("subtitles.hotsteel.quench", "熔料淬冷");
        tb.add("subtitles.hotsteel.smelter_cycle", "熔炼炉完成一轮");
        tb.add("subtitles.hotsteel.altar_call", "祭坛呼唤古铸者");
        tb.add("subtitles.hotsteel.portal_open", "熔火门开启");
        tb.add("subtitles.hotsteel.phase_fury", "古铸者裂甲");
        tb.add("subtitles.hotsteel.phase_horror", "古铸者释放炉心");
        tb.add("subtitles.hotsteel.slag_ram", "炉渣冲击波落下");
        tb.add("subtitles.hotsteel.wisp_ray", "余烬掠过");
        tb.add("subtitles.hotsteel.boss_claw", "古铸者挥爪");
        tb.add("subtitles.hotsteel.ember_dash", "余烬疾驰");
        tb.add("subtitles.hotsteel.forge_legacy", "炉乡回声共鸣");
        tb.add("advancements.hotsteel.survey_slag_signal.title", "最后一班");
        tb.add("advancements.hotsteel.survey_slag_signal.description", "在炉渣荒原的信号架找到轮班刻账。");
        tb.add("advancements.hotsteel.survey_ember_archive.title", "树根之下");
        tb.add("advancements.hotsteel.survey_ember_archive.description", "在余烬林的架空木棚找到余烬林档。");
        tb.add("advancements.hotsteel.survey_obsidian_breakwater.title", "第三道潮线");
        tb.add("advancements.hotsteel.survey_obsidian_breakwater.description", "在黑曜石海低矮的防波堤找到黑潮测板。");
        tb.add("advancements.hotsteel.chapter_9.title", "三只手握住同一扇阀门");
        tb.add("advancements.hotsteel.chapter_9.description", "收集三个调查站的轮班、树根与黑潮见证。");
        tb.add("advancements.hotsteel.chapter_10.title", "带门的炉子");
        tb.add("advancements.hotsteel.chapter_10.description", "把三份见证、锻炉之心与回响碎片合成合鸣传炉。");
        tb.add("hotsteel.chronicle.chapter_9.title", "第九卷 · 三份见证");
        tb.add("hotsteel.chronicle.chapter_9.subtitle", "——水记得每一扇关上的阀门——");
        tb.add("hotsteel.chronicle.chapter_9.body", "炉渣荒原上，信号架是最先能望见的东西，却是最后有人抬头看的东西。火盆下有一长条记工刻痕，最后一个名字写了一半，就没再往下刻。余烬林的木棚里，检修员把冷却管画到纸边，索性从另一头拿树根接上。他们不知道，画的是第二天清早的树林。\n\n第三份见证没有墨迹。沿着黑曜石海的岸走，低矮的防波堤把潮高留在一片玻璃里。三样东西拼在一起，才看出古铸者为何守着阀门：它受得了热，却没有权力把送料停下来。\n\n调查指引：在炉渣荒原找信号架，在余烬林找架空灯棚，在黑曜石海找黑色防波堤。调查站只会在新生成的区块出现；手持见证使用可阅读。");
        tb.add("hotsteel.chronicle.chapter_10.title", "第十卷 · 留一道门");
        tb.add("hotsteel.chronicle.chapter_10.subtitle", "——炉膛有了能走出去的门，就成了炉灶——");
        tb.add("hotsteel.chronicle.chapter_10.body", "把炉心从祭坛带走，它还在跳。那三份记录连火焰是什么颜色都对不上，却写着同一个数：那一夜走出来的人，一个也没有。调查队没有画一座更响的炉子。他们画了三条回路，第一次给每一条都画上了能独立关掉的闸。\n\n把见证接在炉心上。不是领走旧工场的产权，而是给新炉留下操作手记。能记住回声的碎片会分开三条回路。荒原用它凿石、抵住震荡；树林用它登高、照见脚边的根；黑潮上空用它拖慢坠落，挨过那一阵热风。然后松开手。说不定下个人也要用那只闸。\n\n终局指引：打败古铸者取得锻炉之心，到远古城市取得回响碎片，合成合鸣传炉。仅在熔炉界生效，每次消耗一枚熔火碎片，冷却 45 秒。");
        tb.add("message.hotsteel.compass_no_station", "已加载的熔炉界地形中，80 格内没有发现未开启的调查站。");
        tb.add("survey.hotsteel.slag_signal", "炉渣信号架");
        tb.add("survey.hotsteel.ember_archive", "余烬林灯棚");
        tb.add("survey.hotsteel.obsidian_breakwater", "黑曜防波堤");
        tb.add("message.hotsteel.portal_no_site", "熔炉界没有找到安全的落脚处，熔火门未传送。");
        tb.add("subtitles.hotsteel.slag_flood", "熔渣沸溢");
        tb.add("subtitles.hotsteel.ember_ambience", "熔火门低鸣");
        tb.add("subtitles.hotsteel.brazier_crackle", "火盆噼啪作响");
        tb.add("subtitles.hotsteel.smelter_idle", "炉火噗响");
        tb.add("subtitles.hotsteel.crop_swath", "镰刀扫过作物");
        tb.add("subtitles.hotsteel.furrow", "热钢锄开沟");
        tb.add("subtitles.hotsteel.ash_furrow", "熔钢锄松土");
        tb.add("subtitles.hotsteel.flint_pop", "热钢迸火");
        tb.add("subtitles.hotsteel.ember_throw", "熔火球飞啸");
        tb.add("subtitles.hotsteel.trident_tone", "三叉戟破风");
        tb.add("subtitles.hotsteel.incense", "熔钢共振");
        tb.add("subtitles.hotsteel.page_shake", "焦痕残页窸窣");
    }
}
