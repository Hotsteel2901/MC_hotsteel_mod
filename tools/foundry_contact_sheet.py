#!/usr/bin/env python3
"""Render an honest texture contact sheet, not an in-game screenshot."""
import sys
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
from redraw_foundry import TEX
fontdir=Path("/usr/share/fonts/truetype/dejavu")
reg=lambda s:ImageFont.truetype(str(fontdir/"DejaVuSans.ttf"),s)
bold=lambda s:ImageFont.truetype(str(fontdir/"DejaVuSans-Bold.ttf"),s)
group=[("01  EQUIPMENT & FIELD RECORDS","item",["hot_steel_sword","molten_steel_sword","hot_steel_axe","molten_steel_axe","hot_steel_sickle","molten_steel_scythe","hot_steel_mace","molten_steel_mace","hot_steel_shield","molten_steel_shield","hot_steel_helmet","molten_steel_helmet","hot_steel_crossbow","hot_steel_codex","forge_compass","concord_relay","slag_log","ember_logbook","tide_record","molten_portal_igniter","steel_ingot","molten_core","forge_heart","hot_steel_fishing_rod"]),
("02  TERRAIN & ARCHITECTURE","block",["ember_log","ember_log_top","ember_leaves","ember_planks","hot_steel_bricks","charred_bricks","molten_slag","polished_molten_slag","molten_shard_ore","molten_glass","hot_steel_forge","molten_portal"]),
("03  ORIGINAL CREATURE UV ATLASES","entity",["fire_wraith","lava_golem","slag_crawler","ember_wisp","ancient_forgeborn","ancient_forgeborn_ascendant","ancient_forgeborn_horror"])]
w,h=1480,982
out=Image.new("RGB",(w,h),"#100f18")
d=ImageDraw.Draw(out)
d.rectangle((44,40,w-44,168),fill="#211628",outline="#563243")
d.text((68,57),"HOT STEEL",font=bold(45),fill="#ff9e68")
d.text((70,114),"4.2  /  THE FOUNDRY SURVEY",font=bold(19),fill="#ffe8ae")
d.text((w-68,133),"SOURCE TEXTURE CONTACT SHEET  •  NOT A GAME SCREENSHOT",anchor="ra",font=reg(14),fill="#dbacb3")
y=195
for title,folder,names in group:
    d.text((49,y),title,font=bold(20),fill="#ffbb8c")
    cols=8 if folder=="entity" else 12
    width=(w-94)//cols
    cell_h=151 if folder=="entity" else 150
    y+=34
    for i,n in enumerate(names):
        x=48+i%cols*width
        yy=y+i//cols*cell_h
        d.rounded_rectangle((x,yy,x+width-8,yy+cell_h-9),radius=8,fill="#1d1826",outline="#36283a")
        im=Image.open(TEX/folder/(n+".png")).convert("RGBA")
        if folder=="block" and im.height>im.width:
            im=im.crop((0,0,im.width,im.width))
        if folder=="entity":
            if n.startswith("ancient"):
                bbox=im.getbbox()
                if bbox: im=im.crop(bbox)
            up=min((width-22)/im.width,99/im.height)
            im=im.resize((int(im.width*up),int(im.height*up)),Image.Resampling.NEAREST)
        else:
            im=im.resize((76,76),Image.Resampling.NEAREST)
        box=(x+(width-8-im.width)//2,yy+12+(99-im.height)//2)
        out.paste(im,box,im)
        text=n.replace("ancient_forgeborn","Forgeborn").replace("hot_steel","hot").replace("molten_steel","molten").replace("_"," ")
        stat=text.split()
        if len(text)>15 and len(stat)>2:
            lines=[" ".join(stat[:-1]),stat[-1]]
        elif len(text)>15 and len(stat)>1:
            lines=stat
        else:
            lines=[text]
        for j,line in enumerate(lines):
            d.text((x+(width-8)//2,yy+116+j*13),line,anchor="ma",font=reg(11),fill="#f2d4ce")
    y+=cell_h*((len(names)+cols-1)//cols)+10
d.line((46,h-38,w-44,h-38),fill="#523749")
d.text((49,h-29),"Original pixel assets • native Minecraft palette, editable source in tools/",font=reg(13),fill="#d7a9a8")
out.save(sys.argv[1] if len(sys.argv)>1 else "foundry-contact-sheet.png")
