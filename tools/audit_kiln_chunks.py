#!/usr/bin/env python3
"""Check native structure starts, native footprints references and terminals in saved region files."""
import sys,runpy,zlib,gzip
from pathlib import Path
from collections import defaultdict
args=sys.argv[1:];sys.argv=sys.argv[:1]
nbt=runpy.run_path(str(Path(__file__).with_name('audit_field_sites.py')))['nbt']
sys.argv+=args
id='hotsteel:undertow_kiln'
def pos(p):
    def sign(n,b):return n-(1<<b) if n&(1<<(b-1)) else n
    return sign((p>>38)&0x3ffffff,26),sign(p&0xfff,12),sign((p>>12)&0x3ffffff,26)
for world in args:
    folder=Path(world)/'dimensions/hotsteel/last_reach/region'
    starts={}; stations=defaultdict(list); referenced=set(); possible=set(); chunks={}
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
            if b'hotsteel:undertow_kiln' not in raw and b'ArchiveAnchor' not in raw:continue
            c=nbt(raw, keep_arrays=True); ck=c['xPos'],c['zPos'];chunks[ck]=c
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
            if id in s.get('References',{}):referenced.add(ck)
            if c.get('Status')=='minecraft:full': possible.add(ck)
    print(world,'starts',len(starts),'saved chunks with kiln references',len(referenced),'matching full chunks',len(possible),'full associated chunks',len(referenced & possible))
    def block(x,y,z):
        col=chunks[x>>4,z>>4]
        sec=next((q for q in col['sections'] if q['Y']==y>>4),{})
        b=sec.get('block_states',{'palette':[{'Name':'minecraft:air'}]})
        if len(b['palette'])==1:return b['palette'][0]['Name']
        bits=max(4,(len(b['palette'])-1).bit_length());size=64//bits
        j,k=divmod((y&15)*256+(z&15)*16+(x&15),size)
        return b['palette'][(b['data'][j]>>(k*bits))&((1<<bits)-1)]['Name']
    for at,chunk in sorted(starts.items()):
        p=stations.get(at,[])
        expect={n:1 for n in range(20,29)}
        from collections import Counter
        if not p:
            print("CANDIDATE_ONLY",at,chunk);continue
        assert Counter(e[0] for e in p)==expect,(at,p)
        assert all(abs(at[0]-e[1])<=29 and abs(at[2]-e[3])<=29 for e in p),at
        x,y,z=at
        assert all(block(e[1],e[2],e[3])=='hotsteel:reach_console' for e in p),p
        for dx in (-3,3):
            for dy in range(1,35):
                assert block(x+dx,y+dy,z+3)=='minecraft:ladder',(at,dx,dy)
                assert block(x+dx,y+dy,z+2)in ('minecraft:polished_basalt','minecraft:polished_blackstone'),(at,dx,dy,'back plank')
        for dx,dz,height,material in [(7,0,24,'waxed_exposed_cut_copper'),(0,-11,17,'prismarine_bricks'),(-12,0,10,'cut_red_sandstone')]:
            assert block(x+dx,y+height,z+dz)=='minecraft:'+material,(at,dx,dz,height)
            assert block(x+dx,y+height+1,z+dz)=='minecraft:air',(at,dx,dz,height,'walkable')
        assert block(x,y,z)=='minecraft:water',(at,'catch drain')
        assert block(x+2,y+32,z+4)=='minecraft:polished_blackstone',(at,'return floor')
        print('KILN',at,'START',chunk,'terminal_chunks',len({e[4] for e in p}),'stations',sorted(p))
    if not any(stations.get(a) for a in starts): raise SystemExit('no persisted kiln start')
