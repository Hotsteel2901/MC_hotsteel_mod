#!/usr/bin/env python3
"""Original UV atlas art painted per model face; no vanilla image is required."""
from pathlib import Path
import math
import random
import re
from PIL import Image, ImageDraw
from redraw_foundry import TEX, ASSETS, HOT, MOLTEN, COLD

MODEL=ASSETS.parents[2]/"java/com/hotsteel/client/model"
BOX=re.compile(r'\.texOffs\((\d+),\s*(\d+)\)|\.addBox\(([^)]*)\)')
PALETTES={
    "ancient_forgeborn": ("#191a29","#433754","#796c80","#bd7350","#fedc97"),
    "ancient_forgeborn_ascendant": ("#251b3a","#633464","#a35d98","#ff9a94","#fff3c4"),
    "ancient_forgeborn_horror": ("#170d1a","#351c30","#612c41","#c14253","#ffbd9f"),
    "lava_golem": ("#241c25","#513735","#8a4d3c","#f58236","#fce99a"),
    "fire_wraith": ("#260f24","#642d3b","#bf5141","#ff9637","#fff2ac"),
    "slag_crawler": ("#191924","#393a55","#70658e","#d482bf","#ffe7c7"),
    "ember_wisp": ("#361a39","#87395a","#d3656d","#ffac56","#fff6b9"),
}
def uv(u,v,x,y,z):
    return [(u+z,v,x,z,2),(u+z+x,v,x,z,3),(u,v+z,z,y,0),(u+z,v+z,x,y,1),
            (u+z+x,v+z,z,y,4),(u+2*z+x,v+z,x,y,5)]

def panel(atlas,box,style,part):
    u,v,w,h,face=box
    if min(w,h)<=0: return
    if u+w>atlas.width or v+h>atlas.height: raise ValueError((box,atlas.size,style,part))
    rng=random.Random((style+part+str(box)))
    palette=PALETTES.get(style,HOT if style=="hot_steel" else MOLTEN)
    shadow,low,mid,high,bright=palette
    glyph=part in ("eye","core","sight")
    im=Image.new("RGBA",(w,h),high if glyph else low)
    d=ImageDraw.Draw(im)
    if glyph:
        if min(w,h)>=3:
            d.rectangle((0,0,w-1,h-1),outline=mid)
            d.line([(1,h//2),(w-2,h//2)],fill=bright,width=1 if style!="ancient_forgeborn_horror" else 3)
    else:
        for j in range(h):
            for i in range(w):
                if rng.random() < .14:
                    d.point((i,j),fill=mid if rng.random()<.7 else shadow)
        if min(w,h)>2:
            d.line([(0,h-1),(0,0),(w-1,0)],fill=mid)
            d.line([(0,h-1),(w-1,h-1),(w-1,1)],fill=shadow)
            if style in ("ancient_forgeborn","lava_golem","hot_steel"):
                for row in range(2,h-1,5):
                    d.line([(1,row),(w-2,row)],fill=shadow)
                    d.point((1,row+1),fill=high)
                    if w>5: d.point((w-2,row+1),fill=high)
            elif style in ("ancient_forgeborn_ascendant","ember_wisp","molten_steel"):
                d.polygon([(w//2,1),(w-2,h//2),(w//2,h-2),(1,h//2)],outline=high)
                d.point((w//2,h//2),fill=bright)
                if w>6:
                    d.line([(2,2),(w//2,h//2),(w-2,2)],fill=mid)
            else:
                d.line([(1,max(1,h-2)),(w//2,h//2),(min(w-2,w//2+2),h//2-1),(max(1,w-2),1)],fill=high)
                d.point((w//2,h//2),fill=bright)
    atlas.paste(im,(u,v))

def parse(text):
    out=[]
    U=V=0
    for m in BOX.finditer(text):
        if m[1] is not None: U,V=map(int,m.group(1,2)); continue
        terms=[p.strip() for p in m[3].split(",")]
        label=terms.pop(0).strip('"') if terms[0].startswith('"') else ""
        xyz=tuple(int(float(v.rstrip('f'))) for v in terms[3:6])
        u,v=map(int,terms[-2:]) if len(terms)==9 else (U,V)
        out.append((u,v,*xyz,"eye" if "eye" in label else "metal"))
    return list(dict.fromkeys(out))

def write_entity(name,size,boxes,bright_uv=()):
    atlas=Image.new("RGBA",size)
    for u,v,x,y,z,part in boxes:
        if (u,v) in bright_uv: part="core"
        for box in uv(u,v,x,y,z):
            panel(atlas,box,name,part)
    atlas.save(TEX/"entity"/(name+".png"))

def main():
    text=(MODEL/"AncientForgebornModel.java").read_text()
    marker=["private static void buildColossus","private static void buildAscendant","private static void buildHorror","public ModelPart root"]
    for i,n in enumerate(("ancient_forgeborn","ancient_forgeborn_ascendant","ancient_forgeborn_horror")):
        boxes=parse(text[text.index(marker[i]):text.index(marker[i+1])])
        write_entity(n,(128,256),boxes,[(64,28),(82,112),(0,64)][i:i+1])
    for name,model,size,br in [
        ("lava_golem","CrucibleGolemModel",(128,128),[(64,0),(60,29)]),
        ("fire_wraith","FoundrySpiritModel",(64,64),[(32,0),(16,16)]),
        ("slag_crawler","SlagCrawlerModel",(64,64),[(0,12),(30,22)]),
        ("ember_wisp","EmberWispModel",(32,32),[(14,24),(20,16)])]:
        t=(MODEL/(model+".java")).read_text()
        write_entity(name,size,parse(t[t.index("public static LayerDefinition"):]),br)
    # Vanilla-model-compatible armor UVs, generated from bare rect/cube geometry.
    for mat in ("hot_steel","molten_steel"):
        for layer in (1,2):
            atlas=Image.new("RGBA",(64,32))
            boxes=[(16,16,8,12,4),(0,16,4,12,4)]
            if layer==1: boxes += [(0,0,8,8,8),(40,16,4,12,4)]
            for args in boxes:
                for face in uv(*args): panel(atlas,face,mat,"metal")
            atlas.save(TEX/"models/armor"/f"{mat}_layer_{layer}.png")
    # Projectile renderer UV layouts stay fixed; draw fresh barbs and seams.
    for n,palette in [("hot_steel_arrow",HOT),("hot_steel_trident",MOLTEN)]:
        im=Image.new("RGBA",(32,32))
        d=ImageDraw.Draw(im)
        a,b,c,e,f=palette
        if "arrow" in n:
            d.rectangle((0,0,15,5),fill=b)
            d.line([(0,2),(15,2)],fill=e)
            d.line([(10,0),(15,2),(10,4)],fill=f)
            d.rectangle((0,6,5,11),fill=a)
            d.line([(0,7),(4,9)],fill=c,width=2)
        else:
            for box in uv(0,6,1,25,1)+uv(4,0,5,2,1)+uv(4,3,1,4,1)+uv(8,3,1,4,1)+uv(0,0,1,5,1):
                panel(im,box,"molten_steel","metal")
        im.save(TEX/"entity"/(n+".png"))
    for name,al in [("super_fire_resistance",True),("forge_blessing",False)]:
        im=Image.new("RGBA",(18,18))
        d=ImageDraw.Draw(im)
        a,b,c,e,f=MOLTEN if al else HOT
        if al:
            d.polygon([(2,2),(15,2),(16,8),(13,13),(9,17),(5,13),(2,8)],fill=b,outline=e)
            d.polygon([(9,3),(13,10),(10,14),(6,13),(5,9),(8,7)],fill=e,outline=f)
        else:
            d.polygon([(1,9),(6,3),(12,3),(17,9),(12,15),(6,15)],fill=b,outline=e)
            d.line([(5,8),(7,10),(8,5),(10,12),(12,7),(14,8)],fill=f,width=2)
        im.save(TEX/"mob_effect"/(name+".png"))
    em=Image.new("RGBA",(64,64),"#221522")
    d=ImageDraw.Draw(em)
    d.rectangle((1,1,62,62),outline="#9d5351",width=2)
    d.polygon([(12,19),(53,19),(51,27),(37,34),(37,43),(48,46),(48,52),(16,52),
        (16,46),(27,43),(27,35),(14,29)],fill="#6f3850",outline="#ff9a54",width=2)
    d.polygon([(30,37),(27,32),(32,21),(38,31),(35,38)],fill="#ffd883")
    em.save(ASSETS/"icon.png")

if __name__=="__main__":
    main()
