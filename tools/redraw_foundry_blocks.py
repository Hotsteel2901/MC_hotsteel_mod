#!/usr/bin/env python3
"""Original tile sheet and geometry for the 4.2 Foundry art pass."""
import json
import random
from PIL import Image, ImageDraw
from redraw_foundry import ASSETS, TEX, HOT, MOLTEN, COLD

BLOCKS = TEX / "block"
def block(name):
    rng=random.Random(name)
    palette = MOLTEN if name.startswith("molten") else HOT
    if name in ("steel_block","ash_block","crude_steel_block","charred_bricks"):
        palette=COLD
    ink,shadow,mid,light,glow=palette
    tile=Image.new("RGBA",(16,16),ink)
    d=ImageDraw.Draw(tile)
    if name=="molten_portal":
        sheet=Image.new("RGBA",(16,96))
        for n in range(6):
            f=Image.new("RGBA",(16,16),(64,15,68,150))
            fd=ImageDraw.Draw(f)
            for x in range(16):
                for y in range(16):
                    k=(x*3+(y+n*2)*(y//4+1))%23
                    if k<4: fd.point((x,y),("#af4fa0dd","#ff8192ea","#ffd49efa","#f85083eb")[k])
            fd.line([(1,15),(4,10),(9,7),(13,2),(15,1)],fill="#fc9188dc",width=2)
            sheet.paste(f,(0,n*16))
        return sheet
    if name in ("molten_glass","ember_leaves") or any(s in name for s in ("chain","ladder","door","lantern")):
        tile=Image.new("RGBA",(16,16))
        d=ImageDraw.Draw(tile)
    if name=="molten_glass":
        d.rectangle((0,0,15,15),fill="#da83aa34",outline="#87416ee8")
        for x in range(2,15,5):
            d.line([(x,1),(x+3,5),(x+1,8)],fill="#ffddaa98")
        d.line([(0,15),(5,10),(8,9),(10,5),(15,0)],fill="#f993bf74",width=2)
    elif name=="ember_leaves":
        colors=["#321536","#46233b","#733646","#be573e","#ff8c43"]
        for i in range(23):
            x,y=rng.randrange(16),rng.randrange(16)
            d.ellipse((x-2,y-1,x+3,y+2),fill=colors[rng.randrange(len(colors))])
        d.line([(0,14),(5,8),(9,8),(15,1)],fill="#4c2e35")
    elif "chain" in name:
        for y in (0,5,10,15):
            d.ellipse((4,y-2,11,y+4),outline=ink,width=2)
            d.arc((5,y-2,10,y+3),185,354,fill=light,width=1)
            d.line([(7,y+2),(8,y+4)],fill=mid,width=2)
    elif "ladder" in name:
        for x in (2,11):
            d.rectangle((x,0,x+2,15),fill=shadow,outline=ink)
            d.line([(x+1,0),(x+1,15)],fill=light)
        for y in (3,9,15):
            d.line([(3,y),(12,y)],fill=mid,width=2)
            d.point((4,y),fill=glow)
    elif "door" in name:
        d.rectangle((0,0,15,15), fill=shadow,outline=ink)
        d.rectangle((1,1,14,14),outline=mid)
        if "bottom" not in name:
            for x in (4,7,10):
                d.rectangle((x,3,x+1,10),fill=(0,0,0,0))
        if "bottom" in name:
            d.polygon([(8,2),(12,7),(8,13),(4,7)], outline=light)
        for x,y in [(2,2),(13,2),(2,13),(13,13)]:
            d.point((x,y),fill=glow)
    elif "lantern" in name:
        d.rectangle((4,2,11,13),fill=ink)
        d.rectangle((5,4,10,11),fill=mid)
        d.polygon([(8,4),(10,10),(8,12),(5,9)],fill=glow)
        d.line([(4,3),(11,3)],fill=light)
        d.line([(4,12),(11,12)],fill=light)
        d.line([(7,0),(9,0),(9,2)],fill=mid)
    elif "brick" in name:
        for row,y in enumerate(range(0,16,4)):
            for x in range(-4*(row%2),16,8):
                d.rectangle((x,y,x+7,y+3),fill=shadow if rng.randrange(2) else mid,outline=ink)
                d.line([(x+1,y+1),(x+6,y+1)],fill=mid)
                if name!="charred_bricks":
                    d.point((x+5,y+2),fill=light)
    elif name in ("ember_log","ember_log_top","ember_planks"):
        d.rectangle((0,0,15,15),fill="#5b2c42")
        if name=="ember_log_top":
            for i in range(6,0,-2):
                d.ellipse((8-i,8-i,8+i,8+i),fill="#bd6f50" if i%4 else "#402939",outline="#f59158")
            d.line([(8,8),(10,10),(13,13)],fill="#361e33")
        elif name=="ember_log":
            for x in range(0,16,2):
                k=rng.randrange(1,4)
                d.line([(x,0),(x+1,6),(x,10),(x,15)],fill=("#321e34","#99424b","#cb5e46")[k-1])
        else:
            for y in (0,5,10,15):
                d.line([(0,y),(15,y)],fill="#371e33")
                d.line([(0,y+1),(15,y+1)],fill="#a65949")
                d.line([(3+(y*2)%9,y),(3+(y*2)%9,y+4)],fill="#371e33")
    elif name in ("ash_block","molten_slag","polished_molten_slag","molten_shard_ore"):
        bg={"ash_block":"#34303d","molten_slag":"#272334","polished_molten_slag":"#34324a","molten_shard_ore":"#262032"}[name]
        d.rectangle((0,0,15,15),fill=bg)
        for i in range(52):
            x,y=rng.randrange(16),rng.randrange(16)
            d.point((x,y),rng.choice(("#271e2b","#4c4055","#62505b")))
        if "ore" in name:
            for x,y in [(4,4),(11,3),(10,10),(3,12)]:
                d.polygon([(x-2,y+1),(x+1,y-3),(x+2,y),(x+1,y+2)],fill=light)
                d.line([(x,y),(x+1,y-2)],fill=glow)
        elif "polished" in name:
            d.rectangle((1,1,14,14),outline="#67506d")
            d.line([(2,13),(13,2)],fill="#4b405c")
        elif "slag" in name:
            d.line([(0,8),(3,7),(6,11),(8,10),(11,5),(15,4)],fill="#8b3857")
            d.point((6,11),fill=light)
    else:
        d.rectangle((1,1,14,14),fill=shadow,outline=mid)
        for x,y in [(2,2),(13,2),(2,13),(13,13)]:
            d.rectangle((x-1,y-1,x,y),fill=ink)
            d.point((x,y),fill=light)
        if name.endswith("_core"):
            d.rectangle((0,0,15,15),fill=light)
            d.polygon([(8,1),(14,8),(8,14),(1,8)],fill=glow)
            d.line([(8,2),(8,12)],fill="#f26a82")
        elif "smelter" in name:
            d.rectangle((3,4,12,12),fill=ink,outline=mid)
            d.rectangle((4,8,11,11),fill=mid)
            d.line([(5,10),(10,10)],fill=glow)
        elif "forge" in name:
            d.polygon([(4,3),(11,3),(13,6),(9,13),(6,13),(2,6)],fill=mid)
            d.line([(4,5),(11,5),(8,10)],fill=glow,width=2)
        elif "crude" in name:
            for _ in range(23):
                x,y=rng.randrange(4,12),rng.randrange(4,12)
                d.point((x,y),rng.choice((mid,ink,light)))
        elif "altar" in name or "brazier" in name:
            d.ellipse((3,3,12,12),outline=light)
            d.polygon([(8,4),(11,8),(8,12),(4,8)],outline=glow)
        elif name=="steel_block":
            d.line([(4,11),(4,4),(11,4)],fill=light,width=2)
            d.line([(6,11),(11,11),(11,7)],fill=mid)
        elif name=="hot_steel_block":
            for y in (5,8,11):
                d.line([(4,y),(11,y)],fill=light)
                d.point((11,y),fill=glow)
        else:
            d.polygon([(8,3),(13,8),(8,13),(3,8)],outline=light)
            d.rectangle((7,7,9,9),fill=glow)
    return tile

def save_model(name, textures, pieces):
    path=ASSETS/"models/block"/(name+".json")
    data=json.loads(path.read_text())
    data.pop("elements",None)
    data["parent"]="minecraft:block/block"
    if "display" not in data:
        data["display"]={"gui":{"rotation":[30,225,0],"scale":[.64,.64,.64]},
                         "ground":{"translation":[0,3,0],"scale":[.25,.25,.25]}}
    data["textures"]={k:"hotsteel:block/"+k2 for k,k2 in textures.items()}
    data["elements"]=[{"from":a,"to":b,"faces":{face:{"texture":"#"+kind,
        "uv":[0,0,16,16]} for face in ("down","up","north","south","west","east")}}
        for a,b,kind in pieces]
    path.write_text(json.dumps(data,indent=2)+"\n")

def props_models():
    folder=ASSETS/"models/block"
    for n in ("hot_steel_lantern","molten_lantern"):
        raw=n.startswith("hot")
        for hanging in (False,True):
            posy=1 if hanging else 0
            pieces=[([5,posy,5],[11,posy+2,11],"frame"),
                    ([6,posy+2,6],[10,posy+7,10],"lantern"),
                    ([5,posy+7,5],[11,posy+9,11],"frame")]
            if raw:
                pieces.extend(([x,posy+2,z],[x+1,posy+7,z+1],"frame") for x in (5,10) for z in (5,10))
            else:
                pieces.extend(([x,posy+3,6],[x+1,posy+8,10],"frame") for x in (5,10))
                pieces.extend(([6,posy+3,z],[10,posy+6,z+1],"frame") for z in (5,10))
            if hanging:
                pieces.extend([([7,10,7],[9,13,9],"frame"),([7.5,13,7.5],[8.5,16,8.5],"frame")])
            else:
                pieces.append(([7,9,7],[9,11,9],"frame"))
            name=n+("_hanging" if hanging else "")
            save_model(name,{"frame":"hot_steel_block" if raw else "molten_steel_block","lantern":n,"particle":n},pieces)
            p=folder/(name+".json")
            data=json.loads(p.read_text())
            for part in data["elements"]:
                for face in part["faces"].values():
                    if face["texture"]=="#lantern": face["uv"]=[4,3,12,13]
            p.write_text(json.dumps(data,indent=2)+"\n")
    for name in ("hot_steel_chain","molten_steel_chain"):
        planes = [
            {"from":[5,0,8],"to":[11,16,8],
             "faces":{"north":{"uv":[12,0,4,16],"texture":"#chain"},"south":{"uv":[4,0,12,16],"texture":"#chain"}}},
            {"from":[8,0,5],"to":[8,16,11],
             "faces":{"west":{"uv":[12,0,4,16],"texture":"#chain"},"east":{"uv":[4,0,12,16],"texture":"#chain"}}}
        ]
        for plane in planes:
            plane["rotation"]={"origin":[8,8,8],"axis":"y","angle":45}
            plane["shade"]=False
        data={"parent":"minecraft:block/block",
              "textures":{k:"hotsteel:block/"+name for k in ("particle","chain")},"elements":planes}
        (folder/(name+".json")).write_text(json.dumps(data,indent=2)+"\n")

if __name__=="__main__":
    for path in sorted(BLOCKS.glob("*.png")):
        block(path.stem).save(path)
    save_model("hot_steel_forge",{"plate":"hot_steel_forge","rim":"steel_block","coil":"hot_steel_block","particle":"hot_steel_forge"},
        [([0,0,0],[16,3,16],"rim"),([2,3,2],[14,9,14],"plate"),
         ([0,9,2],[16,12,14],"rim"),([1,12,1],[15,16,15],"plate"),
         ([3,5,1],[13,8,2],"coil"),([3,5,14],[13,8,15],"coil")])
    save_model("molten_altar",{"base":"molten_altar_top","leg":"molten_altar_side","core":"molten_altar_core","particle":"molten_altar_side"},
        [([1,0,1],[15,2,15],"base"),([3,2,3],[13,4,13],"leg"),
         ([5,4,5],[11,8,11],"leg"),([2,8,2],[14,10,14],"base"),
         ([3,10,3],[5,14,5],"leg"),([11,10,3],[13,14,5],"leg"),
         ([3,10,11],[5,14,13],"leg"),([11,10,11],[13,14,13],"leg"),
         ([6,10,6],[10,12,10],"core"),([5,12,5],[11,14,11],"core"),
         ([6,14,6],[10,16,10],"core")])

    props_models()
