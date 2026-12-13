#!/usr/bin/env python3
"""Build low-element, variable-depth meshes from the original silhouette art."""
import json
import re
from pathlib import Path
from PIL import Image
from redraw_foundry import ASSETS, TEX

ROOT = Path(__file__).resolve().parents[1]
OVERRIDE_DIR=ASSETS/"models/item"
GENERATED=ROOT/"src/main/generated/assets/hotsteel/models/item"
HANDED={
 "thirdperson_righthand":{"rotation":[0,-90,55],"translation":[0,4,.5],"scale":[.85]*3},
 "thirdperson_lefthand":{"rotation":[0,90,-55],"translation":[0,4,.5],"scale":[.85]*3},
 "firstperson_righthand":{"rotation":[0,-90,25],"translation":[1.13,3.2,1.13],"scale":[.68]*3},
 "firstperson_lefthand":{"rotation":[0,90,-25],"translation":[1.13,3.2,1.13],"scale":[.68]*3},
 "gui":{"rotation":[7,-12,0],"scale":[.91]*3},
 "ground":{"translation":[0,2,0],"scale":[.5]*3},
 "fixed":{"rotation":[0,180,0],"scale":[.9]*3},
}
WORDS={"axe","pickaxe","paxel","hoe","shovel","sword","scythe","sickle","knife","mace","trident","shield"}
SPECIAL={"forge_compass","concord_relay","molten_portal_igniter"}
def handheld(name):
    return any(name.endswith("_"+w) for w in WORDS) or any("_"+w in name for w in ("crossbow","bow","shield","fishing_rod")) or name in SPECIAL

def profile(image,name):
    # Keep broad shielding plates and mace cores visibly thicker than bows and parchment.
    thick = 4.0 if ("shield" in name or "mace" in name or name=="concord_relay") else 2.5
    solid = {}
    for y in range(16):
        for x in range(16):
            r,g,b,a=image.getpixel((x,y))
            if a<128: continue
            around=sum(0<=x+dx<16 and 0<=y+dy<16 and image.getpixel((x+dx,y+dy))[3]>=128
                       for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)))
            solid[x,y] = thick if around==4 and (r+g+b)>150 else 1.5 if around>=3 else .75
    return solid

def rectangles(volume):
    left=dict(volume)
    for y in range(16):
        for x in range(16):
            h=left.get((x,y))
            if not h: continue
            x2=x+1
            while left.get((x2,y))==h: x2+=1
            y2=y+1
            while all(left.get((i,y2))==h for i in range(x,x2)): y2+=1
            for i in range(x,x2):
                for j in range(y,y2): del left[i,j]
            yield x,y,x2,y2,h

def write_model(name,image):
    path=OVERRIDE_DIR/(name+".json")
    if path.exists():
        current=json.loads(path.read_text())
    else:
        current={}
    volume=profile(image,name)
    elements=[]
    for x,y,x2,y2,h in rectangles(volume):
        # Java model Y goes up, image Y goes down. Project the face onto the authoring sprite.
        faces={f:{"uv":uv,"texture":"#face"} for f,uv in [
            ("north",[16-x2,y,16-x,y2]),("south",[x,y,x2,y2]),
            ("west",[x,y,x+1,y2]),("east",[x2-1,y,x2,y2]),
            ("up",[x,y,x2,y+1]),("down",[x,y2-1,x2,y2])]}
        # The front-facing side uses the sprite unchanged. The far face repeats the same
        # material in reversed view instead of sampling transparent pixels on asymmetrical heads.
        faces["north"]["uv"]=[x,y,x2,y2]
        elements.append({"from":[x,16-y2,8-h/2],"to":[x2,16-y,8+h/2],"faces":faces})
    tex="hotsteel:item/"+name.removesuffix("_blocking")
    additional={k:current[k] for k in ("overrides",) if k in current}
    data={"parent":"minecraft:block/block","ambientocclusion":False,
          "display":{**HANDED,**current.get("display",{})},
          "textures":{"particle":tex,"face":tex},"elements":elements,**additional}
    path.write_text(json.dumps(data,separators=(",",":"))+"\n")

def main():
    names=sorted(p.stem for p in (TEX/"item").glob("*.png") if handheld(p.stem))
    for name in names:
        im=Image.open(TEX/"item"/(name+".png")).convert("RGBA")
        write_model(name,im)
        if "shield" in name: write_model(name+"_blocking",im)
    provider=ROOT/"src/main/java/com/hotsteel/data/ModModelProvider.java"
    text=provider.read_text()
    for name in names:
        p=GENERATED/(name+".json")
        p.unlink(missing_ok=True)
        text=re.sub(r"^.*gen.generateFlatItem\(ModItems\."+name.upper()+r", ModelTemplates\.\w+\);\n",
            "",text,flags=re.MULTILINE)
    provider.write_text(text)

if __name__=="__main__":
    main()
