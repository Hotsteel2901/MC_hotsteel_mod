#!/usr/bin/env python3
"""Regenerate checked-in survey pack assets while preserving vanilla namespace."""
import json
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
RES = ROOT/"src/main/resources"
DATA = RES/"data/hotsteel"
ASSETS = RES/"assets/hotsteel"
STATIONS = {
    "slag_signal": ("slag_log", ["hotsteel:hot_steel_ingot","minecraft:redstone","hotsteel:molten_shard"]),
    "ember_archive": ("ember_logbook", ["hotsteel:ember_log","minecraft:glowstone_dust","hotsteel:molten_shard"]),
    "obsidian_breakwater": ("tide_record", ["hotsteel:molten_glass","minecraft:obsidian","hotsteel:molten_shard"]),
}
def save(path, data):
    path.parent.mkdir(exist_ok=True,parents=True)
    path.write_text(json.dumps(data,ensure_ascii=False,indent=2)+"\n")

def advancement(name,parent,icon,criteria,frame="task",exp=0):
    content={"parent":"hotsteel:"+parent,"display":{
        "icon":{"id":"hotsteel:"+icon},
        "title":{"translate":f"advancements.hotsteel.{name}.title"},
        "description":{"translate":f"advancements.hotsteel.{name}.description"},
        "show_toast":True,"announce_to_chat":True,"hidden":False,"frame":frame},
        "criteria":criteria}
    if exp: content["rewards"]={"experience":exp}
    save(DATA/"advancement"/(name+".json"),content)

def found(item):
    return {"trigger":"minecraft:inventory_changed","conditions":{"items":[{"items":"hotsteel:"+item}]}}

def main():
    save(DATA/"worldgen/configured_feature/survey_station.json",{"type":"hotsteel:survey_station","config":{}})
    save(DATA/"worldgen/placed_feature/survey_station.json",{"feature":"hotsteel:survey_station","placement":[
        {"type":"minecraft:rarity_filter","chance":11},{"type":"minecraft:height_range","height":{
          "type":"minecraft:constant","value":{"absolute":64}}},
        {"type":"minecraft:biome"}]})
    for path in (DATA/"worldgen/biome").glob("*.json"):
        src=json.loads(path.read_text())
        for feature_ids in src["features"]:
            if "hotsteel:molten_forge_ruin" in feature_ids and "hotsteel:survey_station" not in feature_ids:
                feature_ids.append("hotsteel:survey_station")
        save(path,src)
    for station,(item,loot) in STATIONS.items():
        save(DATA/"loot_table/chests"/(station+".json"),{"type":"minecraft:chest","pools":[
            {"rolls":1,"entries":[{"type":"minecraft:item","name":"hotsteel:"+item}]},
            {"rolls":2,"entries":[{"type":"minecraft:item","name":name,
                "functions":[{"function":"minecraft:set_count","count":{"type":"minecraft:uniform","min":2,"max":4}}]}
                for name in loot]}]})
        advancement("survey_"+station,"chapter_6",item,{"record":found(item)})
    advancement("chapter_9","chapter_7","tide_record",
        {item:found(item) for item,_ in STATIONS.values()},"goal",25)
    advancement("chapter_10","chapter_8","concord_relay",{"relay":found("concord_relay")},"challenge",100)
    save(DATA/"recipe/concord_relay.json",{"type":"minecraft:crafting_shaped","category":"equipment",
         "pattern":["ASE","MHM","PDP"],
         "key":{k:{"item":v} for k,v in {
              "A":"hotsteel:slag_log","S":"hotsteel:tide_record","E":"hotsteel:ember_logbook",
              "M":"hotsteel:molten_steel_ingot","H":"hotsteel:forge_heart",
              "P":"hotsteel:polished_molten_slag","D":"minecraft:echo_shard"}.items()},
         "result":{"id":"hotsteel:concord_relay","count":1}})
    save(DATA/"advancement/recipes/concord_relay.json",{
        "parent":"minecraft:recipes/root","criteria":{"heart":found("forge_heart")},
        "requirements":[["heart"]],"rewards":{"recipes":["hotsteel:concord_relay"]}})
    for item in [v[0] for v in STATIONS.values()]+["concord_relay"]:
        model=ASSETS/"models/item"/(item+".json")
        if item=="concord_relay" and model.exists(): continue
        save(model,{"parent":"minecraft:item/generated","textures":{"layer0":"hotsteel:item/"+item}})

if __name__=="__main__":
    main()
