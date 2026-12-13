#!/usr/bin/env python3
"""Original wayline pixel art and oscillator synthesis (Pillow + ffmpeg)."""
from pathlib import Path
from PIL import Image,ImageDraw
from tempfile import TemporaryDirectory
import math,struct,wave,subprocess,json
assets=Path(__file__).resolve().parents[1]/'src/main/resources/assets/hotsteel'
im=Image.new('RGBA',(32,32));d=ImageDraw.Draw(im)
# Offset bronze eye, four compass wings, and turquoise floating needle.
d.polygon([(15,0),(20,6),(26,5),(31,13),(28,18),(29,24),(21,28),(16,31),(10,27),(3,26),(4,20),(0,15),(4,8),(10,7)], fill='#211d29')
d.polygon([(13,5),(18,5),(20,9),(25,8),(28,14),(25,19),(26,23),(20,25),(16,28),(11,25),(6,24),(7,19),(4,15),(8,10),(12,10)], fill='#6e574d')
d.ellipse((7,7,24,24),fill='#322b3b',outline='#b98462',width=2)
for x,y in [(15,5),(25,13),(16,24),(5,15)]:
 d.line((x,y,x+2,y+1),fill='#f9d39b',width=1)
d.polygon([(12,21),(14,13),(21,8),(18,18)],fill='#286261')
d.polygon([(12,21),(16,15),(21,8),(18,17)],fill='#7ce0ce')
d.line((15,15,19,10),fill='#d8ffda')
d.ellipse((14,14,17,17),fill='#e39056',outline='#1f2435')
im.save(assets/'textures/item/wayline_lodestone.png',optimize=True)
(assets/'models/item/wayline_lodestone.json').write_text(json.dumps({'parent':'minecraft:item/generated','textures':{'layer0':'hotsteel:item/wayline_lodestone'}},indent=2)+'\n')
with TemporaryDirectory() as t:
 src=Path(t)/'signal.wav'; frames=[]; sr=24000;length=1.36
 for j in range(round(sr*length)):
  a=j/sr; val=0
  for delay,f,p in [(0,168,.2),(.093,251,.14),(.19,335,.13),(.30,502,.07),(.36,670,.045)]:
   t0=a-delay
   if t0>0: val+=p*(math.sin(math.tau*f*t0)+.18*math.sin(math.tau*2.63*f*t0))*math.exp(-5.3*t0)*min(1,t0*120)
  val*=min(1,(length-a)*8)
  frames.append(struct.pack('<h',round(val*29000)))
 with wave.open(str(src),'wb') as f:f.setparams((1,2,sr,0,'NONE','not compressed'));f.writeframes(b''.join(frames))
 subprocess.run(['ffmpeg','-y','-v','error','-i',str(src),'-c:a','libvorbis','-q:a','5',str(assets/'sounds/wayline_signal.ogg')],check=True)
