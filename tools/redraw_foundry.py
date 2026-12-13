#!/usr/bin/env python3
"""Source art for forge equipment: deliberately distinct silhouettes at native resolution."""
import re
from pathlib import Path
from PIL import Image, ImageDraw

ASSETS = Path(__file__).resolve().parents[1] / "src/main/resources/assets/hotsteel"
TEX = ASSETS / "textures"
HOT = ("#211723", "#743948", "#c45236", "#fb923b", "#ffe098")
MOLTEN = ("#121924", "#32314d", "#7554a2", "#f26379", "#fff2be")
COLD = ("#172231", "#385360", "#7195a4", "#adcacf", "#e1e6db")
# Each row is an outline profile, not a common mask with a color swap.
PROFILES = {
"sword": ("2,14 1,12 4,9 6,10 10,2 14,1 14,5 8,12 9,14 7,15 5,13", "4,14 1,14 2,10 6,9 7,4 12,1 14,1 13,8 9,11 10,14 7,13"),
"axe": ("2,15 1,13 7,6 5,2 9,1 15,2 14,7 10,9 9,8 4,15", "3,15 1,13 7,7 6,3 10,4 14,1 15,5 12,9 15,11 10,11 8,9 5,15"),
"pickaxe": ("3,15 1,13 8,6 4,5 2,2 8,2 13,5 15,10 12,8 10,7 5,15", "3,15 1,13 7,7 2,6 1,3 7,3 9,1 12,3 15,7 15,11 11,7 9,9 5,15"),
"paxel": ("3,15 1,13 7,8 4,7 2,3 8,2 10,4 13,2 15,4 14,9 11,11 8,10 5,15", "3,15 1,13 5,8 3,4 5,2 9,4 11,1 13,1 15,5 12,8 15,9 13,12 9,10 5,15"),
"hoe": ("3,15 1,13 8,4 7,2 14,2 15,4 12,7 11,5 9,6 5,15", "3,15 1,13 7,7 5,4 8,3 11,5 14,2 15,4 14,8 10,8 5,15"),
"shovel": ("3,15 1,13 7,7 8,2 13,1 15,4 12,8 9,9 5,15", "3,15 1,13 6,8 6,5 9,2 14,1 15,6 12,10 9,10 5,15"),
"sickle": ("4,15 2,14 3,10 8,5 13,4 10,2 6,3 9,1 14,2 15,5 11,8 7,9", ""),
"scythe": ("", "3,15 1,14 6,7 6,4 9,1 14,1 15,3 12,6 10,6 12,3 9,4 8,8 5,15"),
"knife": ("3,15 1,13 4,9 7,9 8,6 14,3 13,7 9,11 6,12", ""),
"mace": ("3,15 1,13 6,8 6,3 9,1 13,1 15,4 15,7 12,10 9,10 5,15", "3,15 1,13 6,8 5,4 7,2 9,3 12,0 13,3 15,4 14,7 15,9 10,10 5,15"),
"trident": ("3,15 1,13 8,6 7,3 9,1 10,2 9,4 10,5 14,1 15,2 11,6 12,7 14,6 15,7 13,9 9,8 5,15", ""),
"helmet": ("2,11 2,5 4,2 11,2 14,5 14,12 11,13 11,8 5,8 5,13", "1,12 2,3 4,5 7,1 9,1 12,5 14,3 15,12 12,14 10,10 6,10 4,14"),
"chestplate": ("1,4 5,2 7,5 9,5 11,2 15,4 14,8 12,8 12,14 4,14 4,8 2,8", "0,5 3,1 7,4 9,4 13,1 15,5 14,10 12,9 11,15 5,15 4,9 2,10"),
"leggings": ("3,2 13,2 13,13 9,13 9,7 7,7 7,13 3,13", "2,3 5,1 11,1 14,3 13,7 14,12 11,15 9,12 9,7 7,7 7,12 5,15 2,12 3,7"),
"boots": ("3,3 7,3 7,13 1,13 1,9 3,9 3,3 9,3 13,3 13,9 15,9 15,13 9,13 9,3", "1,7 3,2 7,3 7,14 0,14 0,12 2,9 1,7 9,3 13,2 15,7 14,9 15,12 15,14 9,14 9,3"),
"shield": ("3,1 12,1 14,4 13,10 8,15 3,10 2,4", "8,0 14,3 15,7 12,12 8,15 4,12 1,7 2,3"),
"apple": ("7,4 9,2 12,1 11,4 10,5 13,5 15,7 14,12 12,14 8,13 5,14 2,11 1,7 4,5 7,5", "7,4 8,1 11,0 10,4 14,4 15,7 14,11 11,15 8,13 5,15 2,12 1,8 3,4"),
"nugget": ("3,8 7,5 12,6 13,9 8,12 4,11", "2,9 6,4 8,6 11,3 14,7 12,11 7,13"),
}
RELICS = {
"slag_log": "1,9 2,3 5,1 7,3 11,2 14,5 14,11 11,14 6,15 2,13",
"ember_logbook": "2,15 0,12 2,5 7,1 12,1 15,4 13,12 10,14 6,14",
"tide_record": "2,5 6,1 13,1 15,4 13,8 15,10 10,14 4,15 1,11",
"concord_relay": "7,0 9,0 11,4 14,3 15,6 12,9 13,14 8,15 3,14 4,9 1,6 2,3 5,4",

"crude_steel": "1,10 3,8 4,4 8,3 10,5 13,4 15,8 12,12 6,13 2,12",
"steel_ingot": "1,9 5,5 13,5 15,8 11,12 1,12",
"hot_steel_ingot": "0,10 4,5 12,4 15,6 15,9 12,12 3,13",
"molten_steel_ingot": "1,9 4,7 6,4 11,3 13,5 15,6 15,9 12,10 10,13 5,14 1,12",
"molten_shard": "3,13 4,7 9,1 10,6 14,5 11,11 7,15",
"molten_core": "8,0 12,3 15,8 12,13 8,15 3,13 1,8 4,3",
"forge_heart": "8,3 11,0 15,4 15,9 8,15 1,10 0,5 4,1",
"ember_dash_charm": "5,4 5,2 8,0 11,2 11,4 14,7 8,15 2,8",
"forge_compass": "6,1 10,1 10,3 13,4 15,8 13,13 9,15 4,14 1,10 1,6 4,3 6,3",
"scorched_page": "2,2 11,1 14,4 13,6 14,8 12,10 13,13 4,15 2,12 3,10",
"hot_steel_codex": "2,2 5,1 13,2 15,4 13,13 10,15 2,14 0,12",
"molten_portal_igniter": "1,14 1,11 6,8 5,5 7,2 11,1 14,3 15,7 12,10 9,9 5,14",
"hot_steel_fireball": "1,9 3,5 5,6 8,1 9,5 13,2 12,6 15,7 14,12 10,15 5,14",
"lava_bottle": "5,1 10,1 11,3 10,5 13,8 14,12 12,14 4,14 2,12 3,8 6,5 5,3",
"hot_steel_arrow": "2,15 0,13 4,9 5,10 10,5 9,3 15,0 15,6 13,7 12,6 6,12 7,13",
"hot_steel_door": "3,1 12,1 13,2 13,14 12,15 3,15",
}
def points(s):
    return [tuple(map(int,p.split(","))) for p in s.split()]
def poly(d, p, c):
    d.polygon(points(p),fill=c)

def icon(name):
    alt = name.startswith("molten_")
    palette = MOLTEN if alt else COLD if name in ("steel_ingot","crude_steel","scorched_page","forge_compass","lava_bottle") else HOT
    palette={"slag_log":("#200f19","#672841","#a75557","#e58957","#ffdb9a"),
             "ember_logbook":("#151d23","#2c4a45","#5f805f","#9eb777","#fff4b6"),
             "tide_record":("#19142d","#3b375b","#5e7e9f","#8bbed6","#e5f9f6")}.get(name,palette)
    a,b,c,e,f = palette
    im = Image.new("RGBA", (16,16))
    d = ImageDraw.Draw(im)
    word = re.sub(r"^(hot_steel|molten_steel|hot|molten)_", "", name)
    if word.startswith(("bow","crossbow")):
        stage = int(word[-1])+1 if "pulling" in word else 0
        head = "crossbow" if word.startswith("crossbow") else "bow"
        if head=="bow":
            poly(d, ("2,15 1,12 3,11 7,12 11,9 12,5 10,2 12,0 15,4 14,9 11,13 7,15"
                 if alt else "2,14 1,10 4,11 8,10 11,7 12,4 10,2 13,1 14,4 14,8 11,12 7,14"),a)
            d.line([(12,3),(13,7),(9,12),(3,13)], fill=c, width=2)
            d.line([(3,12),(7-stage*2,7-stage),(12,3)], fill=f)
            if stage:
                d.line([(5-stage,11+stage),(13,3)],fill=e)
                d.point((13,3),fill=f)
        else:
            poly(d, "1,14 1,11 4,9 2,6 4,3 7,6 10,4 10,1 13,1 15,4 12,7 14,11 11,13 8,10 4,15", a)
            d.line([(3,12),(12,3)], fill=e, width=3)
            d.line([(4,5),(7,8+stage),(13,10)], fill=f)
            if word.endswith(("arrow","firework")) or stage:
                d.line([(4,12),(14,2)],fill=c)
                d.point((14,2),fill="#ffe2f4" if word.endswith("firework") else f)
        return im
    if word=="fishing_rod":
        d.line([(2,14),(9,6),(13,1)],fill=a,width=3)
        d.line([(2,14),(5,11)], fill=c, width=2)
        d.line([(6,10),(13,1)],fill=e)
        d.line([(13,1),(14,3),(14,10),(12,11)],fill=f)
        d.ellipse((10,10,12,12),fill=c)
        return im
    if name.endswith("_spawn_egg"):
        outline = {"lava_golem":"6,1 10,1 13,5 14,10 12,14 4,14 2,10 3,5",
                   "fire_wraith":"7,1 10,2 14,9 13,13 9,15 5,14 1,11 3,6",
                   "slag_crawler":"5,3 11,3 14,7 15,12 11,14 4,14 1,12 2,7",
                   "ember_wisp":"8,0 12,4 13,8 12,12 8,15 4,12 3,8 4,4",
                   "ancient_forgeborn":"5,2 7,0 10,0 12,2 15,10 13,15 3,15 1,10"}
        path = outline[name.removesuffix("_spawn_egg")]
    else:
        path = RELICS.get(name) or PROFILES[word][int(alt)]
    poly(d,path,a)
    mask = im.getchannel("A")
    shape=Image.new("RGBA",(16,16))
    q=ImageDraw.Draw(shape)
    q.rectangle((0,0,15,15),fill=b)
    if word in {"helmet","chestplate","leggings","boots","shield"} or name.endswith("_spawn_egg"):
        q.polygon([(1,4),(7,1),(9,8),(4,15)],fill=c)
        q.polygon([(9,5),(14,2),(14,8),(11,12)],fill=e)
        q.line([(3,4),(6,6),(8,5),(12,4)],fill=f)
        q.line([(4,10),(8,8),(11,10)],fill=a,width=2)
        q.point((8,8),fill=f)
    elif name in RELICS or word in ("nugget","apple"):
        q.polygon([(0,7),(8,1),(15,4),(14,7),(6,9)],fill=c)
        q.polygon([(5,12),(10,8),(15,8),(11,15)],fill=e)
        q.line([(3,8),(7,6),(11,5)],fill=f,width=1)
        if name in ("molten_core","forge_heart","forge_compass","ember_dash_charm","concord_relay"):
            q.polygon([(8,4),(11,7),(8,11),(5,8)],fill=a)
            q.polygon([(8,5),(10,7),(8,10),(7,8)],fill=e)
            q.point((8,7),fill=f)
        if name=="slag_log":
            q.rectangle((4,4,11,12),fill=b,outline=e)
            for x in (5,7,9):
                q.line([(x,6),(x,10)],fill=f)
            q.line([(5,9),(10,7)],fill=e)
        elif name=="ember_logbook":
            q.polygon([(4,5),(11,4),(12,10),(6,12)],fill=b)
            q.line([(6,11),(8,8),(9,6),(10,6)],fill=f)
            q.line([(8,8),(5,7)],fill=e)
        elif name=="tide_record":
            q.polygon([(3,7),(11,3),(13,5),(12,10),(5,13)],fill=b,outline=c)
            q.line([(4,9),(6,8),(8,9),(10,7),(12,6)],fill=f)
            q.line([(5,11),(7,10),(9,11),(11,9)],fill=e)
        if name=="scorched_page":
            q.line([(4,5),(10,4)],fill=a)
            q.line([(4,8),(9,7)],fill=a)
    else:
        q.line([(2,14),(8,8),(14,2)],fill=e,width=2)
        q.polygon([(6,5),(10,1),(15,1),(15,6),(12,8),(8,7)], fill=c)
        q.line([(9,5),(12,3),(14,3)],fill=f)
        q.line([(3,13),(5,11)],fill=c,width=2)
    # Keep only the interior, preserving the one-pixel silhouette outline.
    for y in range(1,15):
        for x in range(1,15):
            if all(mask.getpixel((x+i,y+j)) for i,j in ((0,0),(1,0),(-1,0),(0,1),(0,-1))):
                im.putpixel((x,y),shape.getpixel((x,y)))
    return im

def main():
    for path in sorted((TEX / "item").glob("*.png")):
        icon(path.stem).save(path)
    for record in ("slag_log","ember_logbook","tide_record","concord_relay"):
        icon(record).save(TEX / "item" / (record + ".png"))
    for egg in ("lava_golem","fire_wraith","slag_crawler","ember_wisp","ancient_forgeborn"):
        name = egg + "_spawn_egg"
        icon(name).save(TEX / "item" / (name + ".png"))

if __name__=="__main__":
    main()
