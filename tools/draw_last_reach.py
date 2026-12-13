#!/usr/bin/env python3
"""Original voxel sprites, tiles, block meshes and guardian UV art."""
from PIL import Image, ImageDraw
from pathlib import Path
import random
from gen_last_reach import ASSET, DATA, ROOT, save, ROUTES

TEX=ASSET/"textures"
PALETTES={
    "reed":("#192822","#315746","#549979","#a0d99c","#faffc0"),
    "glass":("#1d1835","#544582","#9878b6","#c8bfff","#fdf1ff"),
    "frost":("#151a30","#384c7b","#78aabe","#a4e0ed","#f0fcff"),
    "iron":("#251b23","#4a3238","#9f6154","#ed9c60","#fff2ac"),
    "heart":("#241531","#542b64","#aa507d","#ff87ac","#ffe0e4"),
}

def diff_draw(d,kind,pal):
    shadow,base,mid,light,glow=pal
    if kind=="reed":
        for x in (4,7,10,12):
            d.line([(x,13),(x,7),(x+1,3)],fill=mid)
            d.polygon([(x,8),(x+3,5),(x+1,9)],fill=light)
    elif kind=="glass":
        d.polygon([(8,2),(13,7),(11,12),(5,13),(2,8),(5,4)],fill=mid,outline=light)
        d.line([(8,2),(9,8),(5,13)],fill=glow)
        d.point((11,6),fill=glow)
    elif kind=="frost":
        d.line([(8,2),(8,14)],fill=light,width=2)
        d.line([(3,5),(12,11)],fill=light)
        d.line([(3,11),(12,5)],fill=light)
        d.ellipse((6,6,9,9),fill=glow)
    elif kind=="iron":
        d.line([(4,3),(4,10),(8,13),(12,10),(12,3)],fill=mid,width=3)
        d.line([(4,3),(5,3),(5,7)],fill=light,width=2)
        d.line([(11,4),(12,3),(12,7)],fill=glow,width=2)
    else:
        for i in (5,3):
            d.polygon([(8,8-i),(8+i,8),(8,8+i),(8-i,8)],outline=light if i==5 else mid)
        d.rectangle((7,7,9,9),fill=glow)

BLOCKS={k+"_tile":k for k in ROUTES}|{"reach_waystone":"heart","reach_console":"glass","channel_lamp":"frost"}
def block(name,kind):
    colors=PALETTES[kind]; shadow,base,mid,light,glow=colors
    atlas=Image.new("RGBA",(16,16),shadow)
    d=ImageDraw.Draw(atlas)
    d.rectangle((1,1,14,14),fill=base,outline=mid)
    rng=random.Random(name)
    for _ in range(21):
        x,y=rng.randint(2,13),rng.randint(2,13)
        d.point((x,y),fill=mid if rng.randrange(2) else shadow)
    for x,y in [(2,2),(13,2),(2,13),(13,13)]:
        d.point((x,y),fill=light)
    diff_draw(d,kind,colors)
    atlas.save(TEX/"block"/(name+".png"))
    model={"parent":"minecraft:block/cube_all","textures":{"all":"hotsteel:block/"+name}}
    if name in ("reach_waystone","reach_console","channel_lamp"):
        if name=="reach_waystone":
            pieces=[([1,0,1],[15,3,15],"rim"),([4,3,4],[12,13,12],"tile"),([2,13,2],[14,16,14],"rim"),
                    ([2,7,6],[14,11,10],"tile"),([6,7,2],[10,11,14],"tile")]
        elif name=="reach_console":
            pieces=[([0,0,0],[16,3,16],"rim"),([3,3,3],[13,11,13],"tile"),([1,11,1],[15,13,15],"rim"),
                    ([5,13,5],[11,16,11],"tile")]
        else:
            pieces=[([4,0,4],[12,2,12],"rim"),([5,2,5],[11,12,11],"tile"),([4,12,4],[12,13,12],"rim"),
                    ([7,13,7],[9,16,9],"tile")]
        model={"parent":"minecraft:block/block","textures":{"particle":"hotsteel:block/"+name,"tile":"hotsteel:block/"+name,"rim":"hotsteel:block/iron_tile"},
               "elements":[{"from":lo,"to":hi,"faces":{f:{"texture":"#"+material,"uv":[0,0,16,16]} for f in
                    ["up","down","north","south","east","west"]}} for lo,hi,material in pieces]}
    save(ASSET/"models/block"/(name+".json"),model)
    save(ASSET/"blockstates"/(name+".json"),{"variants":{"":{"model":"hotsteel:block/"+name}}})
    if name!="reach_console":
        save(ASSET/"models/item"/(name+".json"),{"parent":"hotsteel:block/"+name})
        save(DATA/"loot_table/blocks"/(name+".json"),{"type":"minecraft:block","pools":[{"rolls":1,
            "conditions":[{"condition":"minecraft:survives_explosion"}],"entries":[{"type":"minecraft:item","name":"hotsteel:"+name}]}]})

ITEMS={k+"_mark":k for k in ROUTES}|{"reach_atlas":"reed","confluence_ring":"heart","steward_core":"glass","return_coil":"iron","hearth_dial":"glass"}
OUTLINES={
 "reed_mark":[(2,13),(3,6),(7,1),(12,3),(14,7),(12,13),(6,15)],
 "glass_mark":[(2,8),(8,0),(13,5),(15,10),(9,15),(4,13)],
 "frost_mark":[(5,1),(10,1),(12,4),(15,6),(14,11),(9,15),(5,13),(1,10),(1,6)],
 "iron_mark":[(1,3),(14,2),(14,10),(10,15),(4,14),(2,11)],
 "heart_mark":[(8,4),(12,1),(15,4),(15,9),(8,15),(1,10),(0,5),(4,2)],
 "reach_atlas":[(0,3),(5,1),(10,3),(13,1),(15,4),(15,13),(10,15),(5,13),(0,15)],
 "confluence_ring":[(2,8),(6,2),(9,2),(14,6),(14,11),(10,15),(5,14)],
 "steward_core":[(2,6),(7,4),(8,0),(12,2),(13,6),(15,9),(12,14),(7,15),(4,12),(0,10)],
 "hearth_dial":[(1,8),(3,5),(6,5),(6,1),(10,1),(10,5),(13,6),(15,9),(13,14),(4,15)],
 "return_coil":[(1,4),(5,1),(13,2),(15,7),(13,13),(8,15),(2,12),(0,8)]}
def item(name,kind):
    pal=PALETTES[kind]
    image=Image.new("RGBA",(16,16))
    d=ImageDraw.Draw(image)
    d.polygon(OUTLINES[name],fill=pal[1],outline=pal[0])
    if name not in ("confluence_ring","return_coil"):
        mask=image.getchannel("A")
        tmp=Image.new("RGBA",image.size); t=ImageDraw.Draw(tmp)
        diff_draw(t,kind,pal)
        for x in range(16):
            for y in range(16):
                if mask.getpixel((x,y)) and tmp.getpixel((x,y))[3]:
                    image.putpixel((x,y),tmp.getpixel((x,y)))
    else:
        d.ellipse((4,4,11,12),fill=(0,0,0,0),outline=pal[3],width=2)
        d.line([(3,5),(6,3),(10,4),(13,7)],fill=pal[4])
    image.save(TEX/"item"/(name+".png"))
    save(ASSET/"models/item"/(name+".json"),{"parent":"minecraft:item/generated","textures":{"layer0":"hotsteel:item/"+name}})

def guardian(k):
    # Every cut of the 96x96 model atlas is custom, including the common rig's bones.
    shadow,base,mid,light,glow=PALETTES[k]
    im=Image.new("RGBA",(96,96),base); d=ImageDraw.Draw(im)
    rng=random.Random("reach/"+k)
    for y in range(96):
        for x in range(96):
            if (x//3+y//4)%5==0:
                d.point((x,y),fill=shadow)
            elif rng.randrange(6)==0:
                d.point((x,y),fill=mid)
    for x,y in [(4,8),(14,8),(22,8),(32,8),(28,33),(44,33),(57,33),(8,59)]:
        d.line([(x,y+8),(x+4,y+4),(x+5,y),(x+10,y-1)],fill=light,width=2)
    for u in (3,10,17,24):
        d.line([(u+1,35),(u+5,35)],fill=glow,width=2)
    d.rectangle((42,2,56,8),fill=light)
    d.line([(43,5),(57,5)],fill=glow,width=2)
    im.save(TEX/"entity"/("reach_"+k+"_guardian.png"))

if __name__=="__main__":
    for n,k in BLOCKS.items(): block(n,k)
    for n,k in ITEMS.items(): item(n,k)
    for k in ROUTES: guardian(k)
    for mob,k in (("reach_lamplighter","reed"),("reach_skittercoil","iron")):
        p=PALETTES[k]
        im=Image.new("RGBA",(64,64),p[1]); d=ImageDraw.Draw(im)
        for x in range(1,64,5):
            for y in range(1,64,5):
                d.rectangle((x,y,x+2,y+1),fill=p[2])
        for x,y in [(1,5),(11,5),(18,5),(29,5),(3,22),(11,22),(20,22)]:
            d.polygon([(x,y),(x+4,y+3),(x,y+6)],fill=p[3]); d.point((x+2,y+3),fill=p[4])
        im.save(TEX/"entity"/(mob+".png"))
