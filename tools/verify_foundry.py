#!/usr/bin/env python3
"""Static cross-reference audit and CSV evidence, separate from Minecraft GameTest."""
import argparse
import csv
from collections import Counter
import json
from pathlib import Path
import re
import subprocess
from PIL import Image

ROOT=Path(__file__).resolve().parents[1]
RES=(ROOT/"src/main/resources",ROOT/"src/main/generated")
JAVA=ROOT/"src/main/java/com/hotsteel"
VANILLA_NONE={"molten_portal", "reach_console"}
def docs(folder,glob="*.json"):
    return {p.relative_to(base/folder).as_posix():p for base in RES for p in (base/folder).rglob(glob)}
def singleton(folder,stem):
    return next((p for r in RES if (p:=r/folder/stem).exists()),None)
def strings(doc):
    if isinstance(doc,str): yield doc
    elif isinstance(doc,list):
        for x in doc: yield from strings(x)
    elif isinstance(doc,dict):
        for x in doc.values(): yield from strings(x)

def ids(cls,helper):
    j=(JAVA/f"registry/{cls}.java").read_text()
    return set(re.findall(r"\b"+helper+r'\("([a-z0-9_]+)",',j))
def main():
    ap=argparse.ArgumentParser()
    ap.add_argument("--csv",type=Path)
    ap.add_argument("--audio",action="store_true",help="decode every sound with ffprobe")
    args=ap.parse_args()
    errs=[]
    def test(b,message):
        if not b: errs.append(message)
    all_assets="assets/hotsteel"
    d_hot="data/hotsteel"
    item=ids("ModItems","register")
    block=ids("ModBlocks","registerBlock") | VANILLA_NONE
    reach_items=set(re.findall(r'register\("([a-z_]+)",', (JAVA/"frontier/ReachItems.java").read_text()))
    reach_blocks=set(re.findall(r'decor\("([a-z_]+)",', (JAVA/"frontier/ReachBlocks.java").read_text()))
    item |= reach_items | set(re.findall(r'HotSteel.id\("([a-z_]+)"\)', (JAVA/"archive/ArchiveItems.java").read_text()))
    item |= {"undertow_mooring","wayline_lodestone"}
    for owner in ("LastBell","WayfarerLedger"):
        text=(JAVA/f"finale/{owner}.java").read_text()
        item |= set(re.findall(r'Registry.register\(BuiltInRegistries.ITEM,HotSteel.id\("([a-z_]+)"\)',text))
    block |= reach_blocks
    assets=docs(all_assets)
    models={n:json.loads(p.read_text()) for n,p in docs(all_assets+"/models").items()}
    variants={n:json.loads(p.read_text()) for n,p in docs(all_assets+"/blockstates").items()}
    data={n:json.loads(p.read_text()) for n,p in docs(d_hot).items()}
    lang={l:json.loads(assets[f"lang/{l}.json"].read_text()) for l in ("en_us","zh_cn")}
    keys_in_both=set(lang["en_us"]) & set(lang["zh_cn"])
    for n in item:
        test(f"item/{n}.json" in models,"missing item model "+n)
        test(f"item.hotsteel.{n}" in keys_in_both,"missing item translation "+n)
    for n in block:
        test(n+".json" in variants,"missing blockstate "+n)
        test(f"block.hotsteel.{n}" in keys_in_both,"missing block translation "+n)
        if n not in VANILLA_NONE:
            test(f"item/{n}.json" in models,"missing block item model "+n)
            test(f"loot_table/blocks/{n}.json" in data,"missing block loot "+n)
    for n,m in models.items():
        p=m.get("parent","")
        if p.startswith("hotsteel:"): test(p[9:]+".json" in models,f"{n}: missing parent {p}")
        for t in m.get("textures",{}).values():
            if t.startswith("hotsteel:"): test(singleton(all_assets+"/textures",t[9:]+".png") is not None,f"{n}: missing sprite {t}")
        for patch in m.get("overrides",[]):
            p=patch["model"]
            if p.startswith("hotsteel:"): test(p[9:]+".json" in models,f"{n}: missing override {p}")
        for part in m.get("elements",[]):
            test(all(a<b for a,b in zip(part["from"],part["to"])) or part["from"]!=part["to"],
                f"{n}: a degenerate model element")
    for n,v in variants.items():
        for m in strings(v):
            if m.startswith("hotsteel:"): test(m[9:]+".json" in models,f"{n}: missing state model {m}")
    for n,j in data.items():
        if n.startswith("advancement/"):
            p=j.get("parent","")
            if p.startswith("hotsteel:"):
                test("advancement/"+p[9:]+".json" in data,f"{n}: missing advancement parent {p}")
            for x in j.get("display",{}).values():
                if isinstance(x,dict) and "translate" in x: test(x["translate"] in keys_in_both,f"{n}: missing label {x['translate']}")
        if n.startswith("recipe/") and isinstance(j.get("result"),dict):
            r=j["result"].get("id",j["result"].get("item",""))
            if r.startswith("hotsteel:"): test(r[9:] in item|block,f"{n}: missing result {r}")
    sounds=json.loads(assets["sounds.json"].read_text())
    sound_user="\n".join(p.read_text() for p in JAVA.rglob("*.java") if p.name!="ModSounds.java")
    for n,j in sounds.items():
        if n.startswith("reach_"):
            _,kind,region=n.split("_")
            test(region in {"reed","glass","frost","iron","heart"} and kind in {"music","weather","attack"},"unexpected Reach sound "+n)
            if kind in {"music","weather"}:
                test(any("hotsteel:"+n in strings(value) for key,value in data.items() if key.startswith("worldgen/biome/")),"unmapped Reach biome audio "+n)
            else:
                test("ReachSounds.call(pattern())" in sound_user,"unbound Reach combat audio "+n)
            if kind=="music":
                test(j["sounds"]==[{"name":"hotsteel:"+n,"stream":True}],"unstreamed biome score "+n)
        elif n=="wayline_signal":
            test("SIGNAL,SoundSource" in sound_user,"unbound wayline signal")
        elif n=="last_bell_resolves":
            test("playNotifySound(RESOLVES,SoundSource" in sound_user,"unbound Last Bell conclusion")
        elif n in ("kiln_call","kiln_release"):
            test(("Kiln.CALL" if n.endswith("call") else "Kiln.RELEASE") in sound_user,
                 "unbound Silt Bell sound "+n)
        else:
            test(f"ModSounds.{n.upper()}" in sound_user,"unbound sound "+n)
        if not n.startswith("reach_music_"):
            test(j.get("subtitle") in keys_in_both,"missing caption "+n)
        f=singleton(all_assets+"/sounds",n+".ogg")
        test(f and f.read_bytes().startswith(b"OggS"),"missing/bad sound "+n)
        if args.audio and f:
            output=subprocess.check_output(["ffprobe","-v","error","-show_entries","stream=codec_name,channels,sample_rate","-of","json",f],text=True)
            fmt=json.loads(output)["streams"][0]
            test(fmt=={"codec_name":"vorbis","sample_rate":"48000" if n=="last_bell_resolves" else "24000" if n.startswith(("kiln_", "wayline_")) else "44100","channels":1},f"{n}: unexpected audio codec {fmt}")
    atlas=docs(all_assets+"/textures","*.png")
    for stage in (1,2,3):
        f=atlas.get(f"entity/silt_bell_{stage}.png")
        test(f is not None and Image.open(f).size==(128,256),f"broken Silt Bell texture at phase {stage}")
    test(data.get("loot_table/entities/silt_bell.json",{}).get("pools")==[],
         "Silt Bell must not have farmable default loot")
    masks={}
    for n,p in atlas.items():
        with Image.open(p) as img:
            img.verify()
        if n.startswith("item/") and not any(tag in n for tag in ("pulling","firework","arrow.png")):
            im=Image.open(p).convert("RGBA")
            mask=im.getchannel("A").tobytes()
            if mask in masks: errs.append(f"same item alpha silhouette: {n} and {masks[mask]}")
            masks[mask]=n
    by_result={}
    loot={}
    for n,j in data.items():
        if n.startswith("recipe/") and isinstance(j.get("result"),dict):
            r=j["result"].get("id",j["result"].get("item",""))
            if r.startswith("hotsteel:"): by_result.setdefault(r[9:],[]).append(n.removeprefix("recipe/").removesuffix(".json"))
        if n.startswith("loot_table/"):
            for r in set(strings(j)):
                if r.startswith("hotsteel:") and r[9:] in item|block:
                    loot.setdefault(r[9:],[]).append(n.removeprefix("loot_table/").removesuffix(".json"))
    if args.csv:
        special={
            "last_ember_lantern":"Last Bell first ending; missing-item replacement at either memorial",
            "wayfarer_ledger":"Built-in ruined portal chest supplement or shapeless crafting",
            "wayline_lodestone":"Wayline Relay first completion and paid missing-item replacement",
            "undertow_mooring":"Silt Bell first enlisted victory; paid missing-item replacement at the south console",
            "forge_heart":"AncientForgebornEntity#die",
            "archive_lens":"Fourfold Archive core first completion; replacement at reading desk if lost",
            "molten_core":"FireWraithEntity drop; AncientForgebornEntity#die; crafting",
            "scorched_page":"LavaGolemEntity drop; AncientForgebornEntity#die; ruin chests",
            "molten_shard":"SlagCrawler / EmberWisp drop; ore; survey chests",
            "molten_portal":"MoltenPortalHelper; no obtainable block item",
            "hot_steel_ingot":"ItemEntityMixin quenching of steel in lava",
            **{f"{region}_mark":"Reach Guardian defeat; individual witness also recorded in player data" for region in ("reed","glass","frost","iron","heart")},
            "steward_core":"Confluence Steward defeat",
            "reach_console":"Generated dungeon/quiet outpost, unobtainable",
            "ember_leaves":"Emberwood trees; shears/silk touch per loot",
            "ember_log":"Emberwood trees",
            "molten_slag":"Molten Realm natural terrain",
            "ash_block":"Molten Realm natural terrain",
            "molten_shard_ore":"Molten Realm veins",
        }
        with args.csv.open("w",encoding="utf-8-sig",newline="") as f:
            writer=csv.writer(f)
            writer.writerow(["registry","id","display_en","display_zh","model","block_state","recipes","loot_tables","non_recipe_source"])
            for kind,entries in (("item",item),("block",block)):
                for i in sorted(entries):
                    l=f"{kind}.hotsteel.{i}"
                    writer.writerow([kind,"hotsteel:"+i,lang["en_us"].get(l,""),lang["zh_cn"].get(l,""),
                     next((str(p.relative_to(ROOT)) for r in RES if (p:=r/all_assets/"models/item"/(i+".json")).exists()),""),
                     i+".json" if i in block else "",
                     "; ".join(sorted(by_result.get(i,[]))),"; ".join(sorted(loot.get(i,[]))),
                     special.get(i,"Creative spawn egg" if i.endswith("_spawn_egg") else "")])
    print(f"{len(item)} registered items; {len(block)} blocks; {len(models)} models; {len(variants)} blockstates")
    print(f"{len(atlas)} textures; {len(sounds)} sound events; {len(data)} data JSON; {len(keys_in_both)} shared language keys")
    for e in errs: print("ERROR",e)
    raise SystemExit(bool(errs))
if __name__=="__main__":
    main()
