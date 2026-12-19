#!/usr/bin/env python3
"""Original ending chime. Python stdlib and FFmpeg; no source music samples."""
from array import array
from math import exp, pi, sin
from pathlib import Path
from subprocess import run
from tempfile import TemporaryDirectory
import wave

RATE=48000
destination=Path(__file__).resolve().parents[1]/"src/main/resources/assets/hotsteel/sounds/last_bell_resolves.ogg"
events=[(0,146.83,.27),(0.53,220,.23),(1.04,293.66,.23),(1.38,369.99,.15),(1.38,440,.11)]
samples=array("h")
for i in range(int(5.4*RATE)):
    t=i/RATE
    x=0.
    for start,hz,weight in events:
        u=t-start
        if u<0: continue
        decay=min(1.,u*540)*exp(-1.2*u)
        x+=weight*decay*(.72*sin(2*pi*hz*u)+.19*exp(-2*u)*sin(2*pi*hz*2.74*u)+.09*exp(-4*u)*sin(2*pi*hz*4.1*u))
    x*=max(0.,min(1.,(5.35-t)*2))
    samples.append(round(32500*x))
with TemporaryDirectory() as d:
    f=Path(d)/"score.wav"
    with wave.open(str(f),"wb") as w:
        w.setparams((1,2,RATE,0,"NONE","not compressed"));w.writeframes(samples.tobytes())
    run(["ffmpeg","-hide_banner","-loglevel","error","-y","-i",str(f),"-c:a","libvorbis","-q:a","5",str(destination)],check=True)
