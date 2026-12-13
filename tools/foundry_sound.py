#!/usr/bin/env python3
"""Deterministic original mono sound palette, no sampled sources."""
import json
import math
import random
import struct
import subprocess
from itertools import chain
from pathlib import Path

ASSETS = Path(__file__).resolve().parents[1]/"src/main/resources/assets/hotsteel"
BANK = {
 # duration, layers of (delay, pitch, curve, amplitude, decay, grit)
 "forge_ring": (.85, [(0,281,0,.55,7,.04),(.02,677,0,.36,12,.06),(.06,1037,0,.2,17,.04)]),
 "quench": (1.1, [(0,180,-106,.24,9,.74),(.08,1000,-550,.58,5,.94),(.25,2150,-400,.23,6,.96)]),
 "smelter_cycle": (.58, [(0,136,-40,.36,13,.3),(.07,358,65,.34,10,.22),(.21,610,-32,.19,14,.03)]),
 "altar_call": (2.6, [(0,89,78,.62,1.3,.18),(.19,223,30,.36,2.1,.12),(.57,57,-23,.4,2,.04),(.8,511,-45,.16,2.2,.08)]),
 "portal_open": (1.6, [(0,157,93,.35,2.4,.13),(.24,269,120,.38,2.1,.1),(.47,404,120,.2,3,.24),(.57,746,100,.14,4,.18)]),
 "phase_fury": (1.75, [(0,110,30,.52,3,.32),(.1,147,-38,.35,2.5,.22),(.3,284,89,.24,3,.26)]),
 "phase_horror": (2.2, [(0,73,-18,.57,1.7,.38),(.11,77,-13,.35,1.5,.22),(.45,173,-68,.3,2.4,.36)]),
 "slag_ram": (.68, [(0,125,-98,.6,15,.35),(.034,326,-155,.44,15,.54),(.15,99,-40,.45,7,.21)]),
 "wisp_ray": (.75, [(0,777,210,.24,7,.28),(.055,1120,-460,.55,8,.4),(.16,565,-310,.4,10,.46)]),
 "boss_claw": (.63, [(0,150,-80,.3,12,.5),(.1,265,88,.47,6,.63),(.2,63,-30,.6,13,.1)]),
 "ember_dash": (.64, [(0,360,-234,.52,9,.8),(.075,775,-340,.41,7,.65),(.24,250,-40,.2,8,.62)]),
 "slag_flood": (.76, [(0,187,-120,.35,9,.72),(.17,307,78,.4,8,.65),(.35,190,-36,.29,11,.7)]),
 "ember_ambience": (1.64, [(0,119,-5,.21,1.5,.54),(.29,207,70,.32,2.6,.42),(.74,138,-95,.27,3.2,.68)]),
 "brazier_crackle": (.72, [(0,400,-305,.32,11,.9),(.11,260,-153,.42,15,.88),(.22,522,-372,.24,13,.82)]),
 "smelter_idle": (.54, [(0,103,45,.35,12,.4),(.04,238,-73,.27,13,.67),(.14,147,-47,.2,8,.52)]),
 "crop_swath": (.5, [(0,373,-288,.29,19,.84),(.05,530,-80,.3,18,.85),(.11,379,-100,.41,20,.7)]),
 "furrow": (.58, [(0,122,-48,.45,11,.64),(.06,205,88,.37,8,.69),(.14,330,-290,.22,9,.64)]),
 "ash_furrow": (.7, [(0,92,-45,.38,10,.55),(.19,298,-130,.5,9,.74),(.25,581,-410,.2,9,.45)]),
 "flint_pop": (.5, [(0,437,-205,.6,17,.59),(.06,238,-197,.38,14,.51),(.14,103,-55,.35,9,.42)]),
 "ember_throw": (.66, [(0,570,-450,.36,10,.59),(.08,257,-181,.63,12,.65),(.14,145,-65,.24,6,.68)]),
 "trident_tone": (.58, [(0,717,-337,.48,9,.32),(.04,514,-250,.34,11,.28),(.19,344,-191,.22,8,.42)]),
 "incense": (.8, [(0,193,23,.4,5,.32),(.1,293,95,.31,6,.44),(.31,532,135,.32,8,.12)]),
 "page_shake": (.47, [(0,180,-52,.21,16,.89),(.07,340,-74,.5,17,.94),(.12,534,-71,.26,21,.94)]),
 "forge_legacy": (2.3, [(0,261.6,0,.46,1.9,.02),(.25,329.6,0,.36,1.9,.02),(.52,392,0,.34,1.5,.02),(.83,523.2,-.2,.24,1.5,.02)]),
}
RATE=44100
def emit(name, spec):
    duration, layers=spec
    rng=random.Random(name)
    pcm=[]
    last=0.0
    for i in range(int(RATE*duration)):
        t=i/RATE
        last = .34*last+.66*rng.uniform(-1,1)
        value=0.
        for delay,pitch,slope,amplitude,decay,grit in layers:
            s=t-delay
            if s<0: continue
            phase=math.tau*(pitch*s+.5*slope*s*s)
            voice=(math.sin(phase)+.28*math.sin(2.01*phase)+.12*math.sin(2.79*phase))/1.4
            value+=amplitude*min(s*110,1)*math.exp(-s*decay)*(voice*(1-grit)+last*grit)
        pcm.append(int(32767*math.tanh(value)*min(1,(duration-t)*22)))
    filename=ASSETS/"sounds"/(name+".ogg")
    filename.parent.mkdir(exist_ok=True)
    subprocess.run(["ffmpeg","-hide_banner","-loglevel","error","-nostdin","-y","-f","s16le","-ar",str(RATE),"-ac","1",
                    "-i","pipe:0","-c:a","libvorbis","-q:a","5",str(filename)],
                    input=struct.pack("<"+"h"*len(pcm),*pcm),check=True)
for key,spec in BANK.items():
    emit(key,spec)
(ASSETS/"sounds.json").write_text(json.dumps({k:{"subtitle":"subtitles.hotsteel."+k,"sounds":["hotsteel:"+k]}
    for k in BANK},indent=2)+"\n")
