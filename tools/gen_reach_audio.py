#!/usr/bin/env python3
"""Original region themes, room cues and boss telegraphs. Oscillators/noise only."""
import json, math, random, struct, subprocess
from gen_last_reach import ASSET,ROUTES

RATE=44100
SCALES={
 "reed":(55,[0,7,12,14,10,7,5,3],.76),
 "glass":(65.4,[0,6,12,13,15,18,13,4],.91),
 "frost":(46.25,[0,7,9,12,19,17,14,7],.84),
 "iron":(49,[0,3,7,10,6,3,5,0],.68),
 "heart":(61.74,[0,5,7,12,14,13,9,7],.82),
}
def render(kind,route):
    base,scale,beat=SCALES[route]
    end={"music":beat*25,"weather":3.1,"attack":1.30}[kind]
    rms=0.
    buf=[]
    rng=random.Random(route+kind)
    for i in range(int(end*RATE)):
        t=i/RATE
        noise=rng.uniform(-1,1)
        if kind=="music":
            tick=int(t/beat)
            seg=t%beat
            f=base*2**(scale[tick%8]/12)
            last=base*2**(scale[max(0,tick-1)%8]/12)
            base_phase=math.tau*base*t
            pulse=.065*math.sin(base_phase)
            motif=(.15*math.sin(math.tau*f*seg)+.045*math.sin(math.tau*2.003*f*seg))*min(seg*8,1)*math.exp(-seg*3.4)
            prev=.055*math.sin(math.tau*last*(seg+beat))*math.exp(-(seg+beat)*2.4)
            glint=.035*math.sin(math.tau*f*2.5*t)*min(.8,seg*17)*math.exp(-seg*9)
            value=(pulse+motif+prev+glint)*min(1,t*2,(end-t)*1.4)
        elif kind=="weather":
            p=math.tau*(base+.8*math.sin(t*3))*t
            value=(.17*math.sin(p)+.08*math.sin(2.85*p)+noise*.09)*min(t*1.6,1,(end-t)*.75)
        else:
            a=math.tau*(base*2*t+45*t*t)
            b=math.tau*(base*3.6*t-17*t*t)
            value=(.45*math.sin(a)+.17*math.sin(b)+.14*noise)*min(1,t*33,(end-t)*7)*math.exp(-t*1.6)
        buf.append(int(math.tanh(value)*32767))
    name=f"reach_{kind}_{route}"
    out=ASSET/"sounds"/(name+".ogg")
    subprocess.run(["ffmpeg","-loglevel","error","-nostdin","-y","-f","s16le","-ar",str(RATE),"-ac","1","-i","pipe:0",
        "-c:a","libvorbis","-q:a","4",out],input=struct.pack("<"+"h"*len(buf),*buf),check=True)
    return name

def main():
    path=ASSET/"sounds.json"
    all_sounds={k:v for k,v in json.loads(path.read_text()).items() if not k.startswith("reach_")}
    for route in ROUTES:
        for kind in ("music","weather","attack"):
            n=render(kind,route)
            j={"sounds":[{"name":"hotsteel:"+n,"stream":True}]} if kind=="music" else {"sounds":["hotsteel:"+n]}
            if kind!="music": j["subtitle"]="subtitles.hotsteel."+n
            all_sounds[n]=j
    path.write_text(json.dumps(all_sounds,indent=2)+"\n")
if __name__=="__main__":
    main()
