#!/usr/bin/env python3
"""Original procedural oxidized-metal boss rig paint, hand-plotted charm, and two synthesized audio cues."""
from pathlib import Path
from PIL import Image,ImageDraw
import json,math,random,struct,subprocess,tempfile,wave
root=Path(__file__).resolve().parents[1]/"src/main/resources"
assets=root/'assets/hotsteel'
def save(rel,im):
 p=assets/rel;p.parent.mkdir(parents=True,exist_ok=True);im.save(p,optimize=True)
for stage,(metal,edge,light) in enumerate([((93,62,43),(199,115,60),(255,202,119)),((36,88,86),(87,186,178),(177,255,248)),((77,47,93),(164,101,190),(246,197,245))],1):
 im=Image.new("RGB",(128,256));g=ImageDraw.Draw(im);rng=random.Random(7131)
 for y in range(256):
  for x in range(128):
   grime=rng.randrange(-14,13)+((x//3+y//4)%4)*3
   chroma=(metal if 38<=y<68 or 73<=y<194 else (55,46,43))
   im.putpixel((x,y),tuple(max(0,min(255,c+grime)) for c in chroma))
   if y%7==0 and (x+17*y)%25>7: im.putpixel((x,y),edge)
 # Inlaid relief on four sides of the top and bottom.
 for x in [16,48,80,112]:
  for yy in [105,110]:
   g.line((x-14,yy,x+13,yy),edge)
   g.ellipse((x-2,yy-1,x+1,yy+1),fill=light)
 for x in [12,36,60,84]:
  g.polygon([(x-10,148),(x,145),(x+10,148),(x,153)],fill=(34,27,39),outline=edge)
  g.rectangle((x-3,148,x+3,150),fill=light)
 for x in (10,20,30,40):
  g.line((x,206,x,224),light,width=2)
 save(f'textures/entity/silt_bell_{stage}.png',im)
m=Image.new("RGBA",(32,32));d=ImageDraw.Draw(m)
d.line((8,20,5,25,6,28,12,28,15,26,20,26,25,23,24,20,27,15),fill='#261c2b',width=6,joint='curve')
d.line((8,20,5,25,6,28,12,28,15,26,20,26,25,23,24,20,27,15),fill='#7b4e47',width=3,joint='curve')
d.polygon([(11,3),(19,3),(23,8),(22,17),(17,23),(11,20),(8,16),(7,10)],fill='#3b282c',outline='#241922',width=2)
d.polygon([(12,5),(18,5),(21,9),(20,16),(16,20),(12,17),(10,14),(10,9)],fill='#aa7448')
d.polygon([(15,7),(18,9),(18,13),(15,17),(12,13),(12,10)],fill='#4eaaa9',outline='#153837')
d.line((13,10,15,8,17,10),fill='#e2ffde',width=1)
d.point((11,14),fill='#f0c58b');d.point((19,15),fill='#ffe3a1')
save('textures/item/undertow_mooring.png',m)
model=assets/'models/item/undertow_mooring.json'
model.write_text(json.dumps({'parent':'minecraft:item/generated','textures':{'layer0':'hotsteel:item/undertow_mooring'}},indent=2)+'\n')
rate=24000
for name,duration in [('kiln_call',1.14),('kiln_release',1.27)]:
 data=[];rng=random.Random(940)
 for i in range(int(rate*duration)):
  t=i/rate
  if name.endswith('call'):
   a=sum(v*math.sin(math.tau*f*t)*math.exp(-t*k) for f,v,k in [(186,.14,3.2),(271,.15,4.4),(406,.09,5.2),(713,.06,8)])
   a+=.11*math.sin(math.tau*(72+18*t)*t)*math.exp(-2.4*t)+.07*rng.uniform(-1,1)*math.exp(-48*t)
  else:
   a=sum(v*math.sin(math.tau*f*(t-n*.067))*math.exp(-4.7*(t-n*.067)) for n,(f,v) in enumerate([(215,.12),(449,.14),(566,.13),(761,.075)]) if t>=n*.067)
   a+=rng.uniform(-1,1)*.025*math.exp(-3*t)
  a*=min(1,t*300)*(1-min(1,max(0,(t-duration+.15)/.15)))
  data.append(struct.pack('<h',round(a*28000)))
 out=assets/f'sounds/{name}.ogg'
 with tempfile.TemporaryDirectory() as td:
  tmp=Path(td)/'tmp.wav'
  with wave.open(str(tmp),'wb') as e:e.setparams((1,2,rate,0,'NONE','not compressed'));e.writeframes(b''.join(data))
  subprocess.run(['ffmpeg','-v','error','-y','-i',str(tmp),'-c:a','libvorbis','-q:a','5',str(out)],check=True)
