#!/usr/bin/env python3
"""Check native structure starts, 3×3 references and terminals in saved region files."""
import sys,runpy,zlib,gzip
from pathlib import Path
from collections import defaultdict
args=sys.argv[1:];sys.argv=sys.argv[:1]
target=None
if args[:1]==['--anchor']:
    target=tuple(map(int,args[1:4]));args=args[4:]
nbt=runpy.run_path(str(Path(__file__).with_name('audit_field_sites.py')))['nbt']
sys.argv+=args
id='hotsteel:fourfold_archive'
def pos(p):
    def sign(n,b):return n-(1<<b) if n&(1<<(b-1)) else n
    return sign((p>>38)&0x3ffffff,26),sign(p&0xfff,12),sign((p>>12)&0x3ffffff,26)
for world in args:
    folder=Path(world)/'dimensions/hotsteel/last_reach/region'
    starts={}; stations=defaultdict(list); referenced=0; possible=0
    for f in sorted(folder.glob('r.*.*.mca')):
        b=f.read_bytes()
        for i in range(1024):
            off=int.from_bytes(b[i*4:i*4+3],'big')*4096
            if not off:continue
            size=int.from_bytes(b[off:off+4],'big')
            alg=b[off+4];raw=b[off+5:off+size+4]
            if alg==1:raw=gzip.decompress(raw)
            elif alg==2:raw=zlib.decompress(raw)
            elif alg!=3:continue
            if b'hotsteel:fourfold_archive' not in raw and b'ArchiveAnchor' not in raw:continue
            c=nbt(raw); ck=c['xPos'],c['zPos']
            s=c.get('structures',{})
            start=s.get('starts',{}).get(id)
            if start and start.get('id')==id:
                children=start.get('Children',[])
                assert len(children)==1,(world,ck,'piece count',len(children))
                a=pos(children[0]['Anchor'])
                starts[a]=ck
            be=c.get('block_entities',[])
            for e in be:
                if 'ArchiveAnchor' in e:
                    at=pos(e['ArchiveAnchor'])
                    stations[at].append((e['Node'],e['x'],e['y'],e['z'],ck,e['Route']))
            if id in s.get('References',{}):referenced+=1
            if c.get('Status')=='minecraft:full': possible+=1
    print(world,'starts',len(starts),'saved chunks with archive references',referenced,'matching full chunks',possible)
    for at,chunk in sorted(starts.items()):
        if target is not None and at!=target: continue
        p=stations.get(at,[])
        expect={9:2,**{n:1 for n in range(10,20)}}
        from collections import Counter
        if not p:
            print("CANDIDATE_ONLY",at,chunk);continue
        assert Counter(e[0] for e in p)==expect,(at,p)
        assert all(abs(at[0]-e[1])<=23 and abs(at[2]-e[3])<=23 for e in p),at
        print('ARCHIVE',at,'START',chunk,'terminal_chunks',len({e[4] for e in p}),'stations',sorted(p))
    if not any(stations.get(a) for a in starts if target is None or a==target): raise SystemExit('no persisted archive start')
