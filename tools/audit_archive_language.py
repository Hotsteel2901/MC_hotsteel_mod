#!/usr/bin/env python3
"""Audit the two shipped locales and positional formatting contracts (no translation quality claims)."""
import json,re
from collections import Counter
from pathlib import Path
from zipfile import ZipFile
import argparse
a=argparse.ArgumentParser();a.add_argument('--jar',type=Path);o=a.parse_args()
base='assets/hotsteel/lang'
if o.jar:
 z=ZipFile(o.jar); get=z.read
else:
 r=Path(__file__).resolve().parents[1]/'src/main/generated'
 get=lambda p:(r/p).read_bytes()
locales=[json.loads(get(f'{base}/{k}.json')) for k in ('en_us','zh_cn')]
en,zh=locales
assert en.keys()==zh.keys(), ('Missing Chinese',sorted(en.keys()-zh.keys()),'Missing English',sorted(zh.keys()-en.keys()))
def args(line):
 n=0;c=Counter()
 for token in re.finditer(r'%%|%(?:(\d+)\$)?([sdif])',line):
  if token.group()=='%%':continue
  ix=token.group(1)
  if ix is None:n+=1;ix=n
  c[(int(ix),token.group(2))]+=1
 return c
bad=[(k,args(en[k]),args(zh[k])) for k in en if args(en[k])!=args(zh[k])]
assert not bad,bad
for k in en:
 if k.startswith(('archive.hotsteel.','archive_tip.hotsteel.','item.hotsteel.archive','advancements.hotsteel.fourfold','kiln.hotsteel.','entity.hotsteel.silt_bell','item.hotsteel.undertow','subtitles.hotsteel.kiln','advancements.hotsteel.undercurrent','wayline.hotsteel.','item.hotsteel.wayline','subtitles.hotsteel.wayline','advancements.hotsteel.wayline','finale.hotsteel.','hotsteel.chronicle.last_bell_complete','advancements.hotsteel.last_bell','item.hotsteel.last_ember_lantern','item.hotsteel.wayfarer_ledger')):
  assert re.search('[\u3400-\u9fff]',zh[k]),k
print(len(en),'paired EN/ZH translation keys with equal placeholder indexes and types; all archive, kiln, wayline and finale entries contain Chinese script')
