#!/usr/bin/env python3
"""Audit untouched Minecraft Anvil chunk loot/biome/console tags in a stopped world."""
from pathlib import Path
import argparse, collections, gzip, re, struct, zlib
p=argparse.ArgumentParser(description=__doc__)
p.add_argument("world",type=Path,nargs="+")
a=p.parse_args()
sites=rb"hotsteel:chests/reach/(outpost|approach|vault)_(reed|glass|frost|iron|heart)"
biomes=[b"copper_reedbeds",b"mirror_crags",b"hoarfrost_shelf",b"magnet_ravines",b"confluence_basin"]
num=re.compile(rb"\x03\x00([1-8])")
def scan(folder):
    for f in sorted(folder.glob("r.*.*.mca")):
        rx,rz=map(int,f.name.split(".")[1:3])
        raw=f.read_bytes()
        for i in range(1024):
            off=int.from_bytes(raw[i*4:i*4+3],"big")*4096
            if not off: continue
            size=int.from_bytes(raw[off:off+4],"big")
            alg=raw[off+4]
            chunk=raw[off+5:off+size+4]
            if alg==1: chunk=gzip.decompress(chunk)
            elif alg==2: chunk=zlib.decompress(chunk)
            elif alg!=3: continue
            yield rx*32+i%32,rz*32+i//32,chunk
for root in a.world:
    counts=collections.defaultdict(list)
    consoles=[]
    n=0
    for x,z,data in scan(root/"dimensions/hotsteel/last_reach/region"):
        n+=1
        for match in set(re.findall(sites,data)):
            counts[b"_".join(match).decode()].append((x,z))
        for b in biomes:
            if b"hotsteel:"+b in data: counts[b.decode()].append((x,z))
        for m in re.finditer(rb"\x00\x16hotsteel:reach_console", data):
            # Vanilla normally saves id among the other BlockEntity keys, field order may vary.
            begin=max(0,m.start()-125)
            end=min(len(data),m.end()+125)
            area=data[begin:end]
            fields={}
            for k in (b"x",b"y",b"z",b"Node",b"Rotation"):
                key=struct.pack(">BH",3,len(k))+k
                mm=list(re.finditer(re.escape(key),area))
                if mm:
                    nearest=min(mm,key=lambda v:abs(begin+v.start()-m.start()))
                    fields[k.decode()]=struct.unpack_from(">i",area,nearest.end())[0]
            if fields.get("x",0)//16==x and fields.get("z",0)//16==z and "Node" in fields:
                consoles.append(tuple(fields.get(k) for k in ("x","y","z","Node","Rotation")))
    print(root,"written chunks",n)
    for k,v in sorted(counts.items()): print(k,len(v),v[:12])
    print("console poses",len(consoles),consoles[:120])
