#!/usr/bin/env python3
"""Read real saved Anvil entries and assert complete four-console field sites."""
from pathlib import Path
from collections import Counter,defaultdict
import gzip,struct,sys,zlib
formats={1:'b',2:'h',3:'i',4:'q',5:'f',6:'d'}
def nbt(raw, keep_arrays=False):
    m=memoryview(raw); i=0
    def take(fmt):
        nonlocal i
        out=struct.unpack_from('>'+fmt,m,i)[0]; i+=struct.calcsize(fmt); return out
    def text():
        nonlocal i
        n=take('H'); value=bytes(m[i:i+n]).decode('utf8','replace'); i+=n; return value
    def parse(t):
        nonlocal i
        if t in formats: return take(formats[t])
        if t==8:return text()
        if t in (7,11,12):
            n=take('i')
            if keep_arrays:
                if t==7:
                    out=bytes(m[i:i+n]); i+=n; return out
                return [take({11:'i',12:'q'}[t]) for _ in range(n)]
            i+=n*{7:1,11:4,12:8}[t]
            return None
        if t==9:
            elem=take('B'); return [parse(elem) for j in range(take('i'))]
        if t==10:
            d={}
            while (elem:=take('B')):
                name=text(); d[name]=parse(elem)
            return d
        raise ValueError(t)
    t=take('B');text();return parse(t)
for arg in sys.argv[1:]:
    folder=Path(arg)/'dimensions/hotsteel/last_reach/region'
    counts=Counter(); full=0; sites=defaultdict(list)
    for file in sorted(folder.glob('r.*.*.mca')):
        raw=file.read_bytes()
        for slot in range(1024):
            off=int.from_bytes(raw[slot*4:slot*4+3],'big')*4096
            if off==0: continue
            size=int.from_bytes(raw[off:off+4],'big')
            tag=raw[off+4]; b=raw[off+5:off+4+size]
            if tag==2: b=zlib.decompress(b)
            elif tag==1: b=gzip.decompress(b)
            elif tag!=3: continue
            counts['saved_chunk']+=1
            if b'minecraft:full' in b: full+=1
            if b'hotsteel:reach_console' not in b: continue
            c=nbt(b)
            nodes=defaultdict(list)
            for e in c.get('block_entities',[]):
                if e.get('id')=='hotsteel:reach_console' and 5<=e.get('Node',-1)<=8:
                    nodes[e.get('Route')].append((e['Node'],e['x'],e['y'],e['z']))
            for route,placements in nodes.items():
                check={t[0] for t in placements}
                if check=={5,6,7,8} and len(placements)==4:
                    counts['expedition_'+route]+=1
                    sites[route].append((c['xPos'],c['zPos'],sorted(placements)))
                else:
                    counts['incomplete']+=1
                    print('INCOMPLETE',route,c['xPos'],c['zPos'],placements)
    print(arg,'native on-disk chunks',counts,'fully generated',full)
    for r,v in sorted(sites.items()): print('SITE',r,repr(v[:12]))
