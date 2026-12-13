#!/usr/bin/env python3
"""Own dimension, progression and loot definitions. No external assets or libraries."""
import json
from pathlib import Path

ROOT=Path(__file__).resolve().parents[1]
RES=ROOT/"src/main/resources"
DATA=RES/"data/hotsteel"
ASSET=RES/"assets/hotsteel"
ROUTES={
 "reed":("copper_reedbeds","Copper Reedbeds","铜苇水岸",[-.1,-.84,.35,-.22],0x426452,0x91AAA2,0x35A293,
          [("frog",5),("hotsteel:slag_crawler",16),("hotsteel:ember_wisp",5)],
          ["minecraft:clay_ball","minecraft:oxidized_copper","minecraft:lily_pad"], "AB"),
 "glass":("mirror_crags","Mirror Crags","镜鸣断崖",[.38,-.12,.8,.55],0x544065,0xAD9ACE,0x715eb9,
          [("bat",9),("hotsteel:ember_wisp",17),("hotsteel:fire_wraith",7)],
          ["minecraft:amethyst_shard","minecraft:calcite","minecraft:quartz"], "ABA"),
 "frost":("hoarfrost_shelf","Hoarfrost Shelf","霜鸣高台",[-.79,.25,.36,-.05],0x666B92,0xABA4CC,0x6c96ba,
          [("rabbit",6),("stray",15),("hotsteel:ember_wisp",5)],
          ["minecraft:packed_ice","minecraft:snowball","minecraft:prismarine_crystals"], "BA"),
 "iron":("magnet_ravines","Magnet Ravines","磁铁裂岭",[.63,.57,.35,-.42],0x653e35,0xBE9F77,0x57779a,
          [("hotsteel:lava_golem",5),("hotsteel:slag_crawler",18),("husk",8)],
          ["minecraft:iron_ingot","minecraft:raw_copper","minecraft:redstone"], "BAB"),
 "heart":("confluence_basin","Confluence Basin","汇流盆地",[0,0,.14,.19],0x68526A,0xC59DB1,0xA76d9a,
          [("hotsteel:fire_wraith",8),("hotsteel:slag_crawler",9),("hotsteel:ember_wisp",9)],
          ["hotsteel:molten_shard","hotsteel:hot_steel_ingot","minecraft:copper_ingot"], "ABBA"),
}

def save(path,data):
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(data,ensure_ascii=False,indent=2)+"\n")

def make_world():
    data=[]
    for k,v in ROUTES.items():
        biome,name,cn,params,fog,sky,water,mobs,loot,circuit=v
        t,h,c,e=params
        data.append({"biome":"hotsteel:"+biome,"parameters":{
                "temperature":t,"humidity":h,"continentalness":c,"erosion":e,
                "weirdness":[-1,1],"depth":[-1,1],"offset":0.0}})
        effects={"sky_color":sky,"fog_color":fog,"water_color":water,"water_fog_color":fog,
                 "music":{"sound":"hotsteel:reach_music_"+k,"min_delay":3000,"max_delay":5400,"replace_current_music":False},
                 "mood_sound":{"sound":"hotsteel:reach_weather_"+k,"tick_delay":7700,"block_search_extent":8,"offset":2.0},
                 "grass_color":0x869556 if k=="reed" else 0x72858e if k=="frost" else 0x8d776f,
                 "foliage_color":0x517d56 if k=="reed" else 0x647679 if k=="frost" else 0x776469}
        ally={"frog","rabbit","bat","hotsteel:lava_golem"}
        spawners={"monster":[],"creature":[]}
        for mob,weight in mobs:
            category="creature" if mob in ally else "monster"
            if mob=="bat":category="ambient"
            spawners.setdefault(category,[]).append({"type":mob if ":" in mob else "minecraft:"+mob,
                                                      "weight":weight,"minCount":1,"maxCount":2+int(k=="iron")})
        if k in ("reed","heart"):
            spawners["creature"].append({"type":"hotsteel:reach_lamplighter","weight":12,"minCount":1,"maxCount":3})
        if k in ("glass","frost","iron","heart"):
            spawners["monster"].append({"type":"hotsteel:reach_skittercoil","weight":14,"minCount":1,"maxCount":2})
        levels=[[] for _ in range(11)]
        levels[4]=["hotsteel:reach_"+k+"_ground"]
        levels[8]=["minecraft:spring_water"]
        levels[9]={"reed":["minecraft:patch_grass_plain","minecraft:trees_birch"],
                   "glass":["minecraft:patch_grass_plain"],
                   "frost":["minecraft:patch_grass_taiga_2","minecraft:trees_taiga"],
                   "iron":["minecraft:patch_grass_plain"],
                   "heart":["minecraft:patch_grass_plain","minecraft:trees_birch"]}[k]
        # Structures run after vanilla vegetation and avoid existing points/chunks.
        levels[10]=["hotsteel:reach_"+k+"_dungeon","hotsteel:reach_"+k+"_outpost"]
        save(DATA/"worldgen/biome"/(biome+".json"),{"has_precipitation":k in ("reed","frost"),
            "temperature":.0 if k=="frost" else .62 if k=="reed" else .8,"downfall":.65 if k=="reed" else .18,
            "effects":effects,"carvers":{},"features":levels,"spawners":spawners,"spawn_costs":{}})
        for site,chance in [("dungeon",19 if k!="heart" else 16),("outpost",6),("ground",1)]:
            id="reach_"+k+"_"+site
            save(DATA/"worldgen/configured_feature"/(id+".json"),{"type":"hotsteel:"+id,"config":{}})
            save(DATA/"worldgen/placed_feature"/(id+".json"),{"feature":"hotsteel:"+id,"placement":[
                {"type":"minecraft:rarity_filter","chance":chance},
                {"type":"minecraft:heightmap","heightmap":"MOTION_BLOCKING_NO_LEAVES"},{"type":"minecraft:biome"}]})
        for ix,site in enumerate(("outpost","approach","vault")):
            pool=[{"type":"minecraft:item","name":i,"functions":[{"function":"minecraft:set_count",
                  "count":{"type":"minecraft:uniform","min":2+ix,"max":4+ix*2}}]} for i in loot]
            pool.append({"type":"minecraft:item","name":"minecraft:bread","weight":2})
            special=["hotsteel:return_coil","hotsteel:molten_shard" if k=="frost" else "hotsteel:return_coil","hotsteel:molten_steel_ingot"][ix]
            save(DATA/"loot_table/chests/reach"/(site+"_"+k+".json"),{"type":"minecraft:chest","pools":[
                 {"rolls":2+ix,"entries":pool},{"rolls":1,"entries":[{"type":"minecraft:item","name":special}]}]})
    save(DATA/"dimension/last_reach.json",{"type":"hotsteel:last_reach","generator":{
        "type":"minecraft:noise","settings":"minecraft:overworld",
        "biome_source":{"type":"minecraft:multi_noise","biomes":data}}})
    save(DATA/"dimension_type/last_reach.json",{"ambient_light":.12,"bed_works":False,"coordinate_scale":1,
        "effects":"minecraft:overworld","fixed_time":12600,"has_ceiling":False,"has_raids":False,"has_skylight":True,
        "height":384,"infiniburn":"#minecraft:infiniburn_overworld","logical_height":384,"min_y":-64,
        "monster_spawn_block_light_limit":7,"monster_spawn_light_level":7,"natural":False,
        "piglin_safe":False,"respawn_anchor_works":False,"ultrawarm":False})

def shaped(name,pattern,key,count=1):
    save(DATA/"recipe"/(name+".json"),{"type":"minecraft:crafting_shaped","category":"misc",
      "pattern":pattern,"key":{k:{"item":v} for k,v in key.items()},"result":{"id":"hotsteel:"+name,"count":count}})

def inv(name):return {"trigger":"minecraft:inventory_changed","conditions":{"items":[{"items":"hotsteel:"+name}]}}
def adv(name,parent,icon,criteria,frame="goal",xp=0):
    data={"parent":"hotsteel:"+parent,"display":{"icon":{"id":"hotsteel:"+icon},
        "title":{"translate":"advancements.hotsteel."+name+".title"},"description":{"translate":"advancements.hotsteel."+name+".description"},
        "frame":frame,"show_toast":True,"announce_to_chat":True,"hidden":False},"criteria":criteria}
    if xp:data["rewards"]={"experience":xp}
    save(DATA/"advancement"/(name+".json"),data)
def make_progress():
    shaped("reach_atlas",["CPR","FEF","RSC"],{"C":"minecraft:copper_ingot","P":"minecraft:paper","R":"hotsteel:molten_shard",
        "F":"hotsteel:scorched_page","E":"minecraft:ender_eye","S":"hotsteel:hot_steel_ingot"})
    shaped("reach_waystone",["HGH","ORO","HHH"],{"H":"hotsteel:hot_steel_block","G":"hotsteel:molten_glass",
        "O":"minecraft:crying_obsidian","R":"minecraft:ender_pearl"})
    shaped("confluence_ring",[" RG","FOI","MEH"],{"R":"hotsteel:reed_mark","G":"hotsteel:glass_mark","F":"hotsteel:frost_mark",
        "O":"minecraft:echo_shard","I":"hotsteel:iron_mark","M":"hotsteel:molten_steel_ingot","E":"minecraft:emerald","H":"hotsteel:forge_heart"})
    shaped("hearth_dial",["PGP","CSC"," E "],{"P":"hotsteel:molten_steel_ingot","G":"hotsteel:heart_mark",
        "C":"minecraft:crying_obsidian","S":"hotsteel:steward_core","E":"minecraft:ender_eye"})
    shaped("return_coil",[" C ","SES"," C "],{"C":"minecraft:copper_ingot","S":"hotsteel:molten_shard","E":"minecraft:ender_pearl"},2)
    adv("chapter_11","chapter_10","reach_atlas",{"arrived":{"trigger":"minecraft:changed_dimension",
        "conditions":{"to":"hotsteel:last_reach"}}})
    for k in ("reed","glass","frost","iron"):
        adv("reach_"+k,"chapter_11",k+"_mark",{"mark":inv(k+"_mark")},"challenge",40)
    adv("chapter_12","chapter_11","reed_mark",{"reed":inv("reed_mark"),"glass":inv("glass_mark")})
    adv("chapter_13","chapter_11","frost_mark",{"frost":inv("frost_mark"),"iron":inv("iron_mark")})
    adv("chapter_14","chapter_13","confluence_ring",{"ring":inv("confluence_ring")},"challenge",80)
    adv("chapter_15","chapter_14","steward_core",{"core":inv("steward_core")},"challenge",250)
    for k in ["reach_atlas","reach_waystone","confluence_ring","return_coil","hearth_dial"]:
        unlock={"confluence_ring":"iron_mark","hearth_dial":"steward_core"}.get(k,"concord_relay")
        save(DATA/"advancement/recipes"/(k+".json"),{"parent":"minecraft:recipes/root","criteria":{"unlocked":inv(unlock)},"rewards":{"recipes":["hotsteel:"+k]}})
    save(DATA/"loot_table/entities/reach_skittercoil.json",{"type":"minecraft:entity","pools":[{"rolls":1,
         "entries":[{"type":"minecraft:item","name":"minecraft:redstone"},{"type":"minecraft:item","name":"hotsteel:molten_shard"}]}]})
    adv("reach_homecoming","chapter_15","hearth_dial",{"dial":inv("hearth_dial")})
    for k in ("reed","glass","frost","iron","heart"):
        shaped(k+"_tile",["AB","BA"],{"A":"minecraft:deepslate","B":"hotsteel:molten_shard"},4)
    shaped("channel_lamp",[" G ","GSG"," G "],{"G":"hotsteel:molten_glass","S":"minecraft:shroomlight"},2)

if __name__=="__main__":
    make_world()
    make_progress()
