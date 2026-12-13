#!/usr/bin/env python3
"""Cross-check a remapped mod JAR against real RegistryAudit log rows."""
from argparse import ArgumentParser
from collections import Counter,defaultdict
import csv,json,re,zipfile
from pathlib import Path
a=ArgumentParser(description=__doc__)
a.add_argument('jar',type=Path); a.add_argument('server_log',type=Path)
a.add_argument('--csv',type=Path)
args=a.parse_args()
errors=[]
root='assets/hotsteel/'
data='data/hotsteel/'
def check(cond,msg):
    if not cond: errors.append(msg)
def values(x):
    if isinstance(x,str): yield x
    elif isinstance(x,list):
        for v in x: yield from values(v)
    elif isinstance(x,dict):
        for v in x.values(): yield from values(v)
log=args.server_log.read_text()
rows={}
indexes=defaultdict(dict)
for line in log.splitlines():
    if 'REGISTRY_AUDIT|' not in line: continue
    typ,id,*info=line.split('REGISTRY_AUDIT|',1)[1].split('|')
    if id.startswith('hotsteel:'):
        tup=tuple(info)
        check((typ,id) not in rows or rows[typ,id]==tup,f'conflicting runtime ID {typ} / {id}')
        rows[typ,id]=tup
        if len(info)>=2 and info[0].isdigit():
            idx=int(info[0]); check(info[1]=='true',f'failed native reverse roundtrip {typ} / {id}')
            check(idx not in indexes[typ] or indexes[typ][idx]==id,f'duplicate raw id {typ} / {idx}')
            indexes[typ][idx]=id
check('REGISTRY_AUDIT_BEGIN|' in log and 'REGISTRY_AUDIT_END|' in log,'missing complete runtime audit')
with zipfile.ZipFile(args.jar) as z:
    check(z.testzip() is None,'invalid zip')
    assets=set(z.namelist())
    check(len(assets)==len(z.namelist()),'duplicate JAR paths')
    def load(path): return json.loads(z.read(path).decode('utf-8'))
    en=load(root+'lang/en_us.json'); zh=load(root+'lang/zh_cn.json')
    sounds=load(root+'sounds.json')
    by_recipe=defaultdict(list); by_loot=defaultdict(list)
    for f in sorted(assets):
        if f.startswith(data+'recipe/') and f.endswith('.json'):
            dest=load(f).get('result',{})
            id=dest if isinstance(dest,str) else dest.get('id',dest.get('item',''))
            if id.startswith('hotsteel:'): by_recipe[id].append(f)
        if f.startswith(data+'loot_table/') and f.endswith('.json'):
            for id in set(values(load(f))):
                if id.startswith('hotsteel:'): by_loot[id].append(f)
    if args.csv:
        output=args.csv.open('w',encoding='utf-8-sig',newline='')
        writer=csv.writer(output)
        writer.writerow(['registry','id','runtime_metadata','model/blockstate/resource','en_us','zh_cn','recipes','loot_tables'])
    for (typ,id),metadata in sorted(rows.items()):
        path=id.split(':',1)[1]
        label=''; resource=''
        t=typ.removeprefix('minecraft:')
        if t=='block':
            resource=root+'blockstates/'+path+'.json'
            label='block.hotsteel.'+path
            details=metadata[-1] if metadata else ''
            item=re.search(r'blockItem=([^;]+)',details)
            no_item=path in ('reach_console','molten_portal')
            if no_item: check(item and item.group(1)=='minecraft:air',f'non-obtainable block unexpectedly has item {id}')
            else:
                check(item and item.group(1)==id and ('minecraft:item',id) in rows,f'bad BlockItem {id}')
                check(data+'loot_table/blocks/'+path+'.json' in assets,f'break loot missing: {id}')
        elif t=='item':
            resource=root+'models/item/'+path+'.json'
            label=('block' if ('minecraft:block',id) in rows else 'item')+'.hotsteel.'+path
        elif t=='mob_effect':
            label='effect.hotsteel.'+path
            resource=root+'textures/mob_effect/'+path+'.png'
        elif t=='entity_type':
            label='entity.hotsteel.'+path
            if len(metadata)>2 and metadata[-1]=='': pass
        elif t=='sound_event':
            resource=root+'sounds/'+path+'.ogg'
            check(path in sounds,f'sound definition missing: {id}')
        elif t in ('dimension','dimension_type','recipe','worldgen/configured_feature','worldgen/placed_feature','worldgen/biome','worldgen/noise_settings','enchantment','worldgen/structure','worldgen/structure_set'):
            resource=data+t+'/'+path+'.json'
        if resource: check(resource in assets,f'JAR missing {resource}')
        if label: check(label in en and label in zh,f'localization missing {label}')
        if args.csv: writer.writerow([typ,id,'|'.join(metadata),resource,en.get(label,''),zh.get(label,''),';'.join(by_recipe[id]),';'.join(by_loot[id])])
    if args.csv: output.close()
print(', '.join(f'{k}={n}' for k,n in sorted(Counter(k for k,_ in rows).items())))
for err in errors: print('ERROR',err)
raise SystemExit(bool(errors))
