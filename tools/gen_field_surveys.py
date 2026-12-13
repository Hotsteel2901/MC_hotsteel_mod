#!/usr/bin/env python3
"""Generate Field Folio assets, text and three independent natural survey sites."""
import json
from pathlib import Path
from PIL import Image,ImageDraw
from gen_last_reach import ROOT,ROUTES,shaped,save
R=ROOT/'src/main/resources'
G=ROOT/'src/main/generated'
D=R/'data/hotsteel'
A=R/'assets/hotsteel'
strings={
'item.hotsteel.field_folio':('Field Folio','野外勘察簿'),
'reach.hotsteel.replay_reward':('Another %s victory: received three Molten Shards. Relics are awarded on first victory.','再次赢得 %s：获得三枚熔火碎片。遗物只在首胜发放。'),
'reach.hotsteel.recover_conditions':('At a field outpost, crouch-use six shards to replace a missing relic from a victory you witnessed.','在补给台潜行操作六枚碎片，可补领已亲历胜利的缺失遗物。'),
'reach.hotsteel.recover_wait':('A replacement can only be claimed once per day in each region.','每个地区每天只能补领一次。'),
'reach.hotsteel.recover_ok':('Your lost relic has been replaced.','遗失的遗物已经补领。'),
'reach.hotsteel.field_title':('Field Folio | visited country, first sightings and surveyed sites','野外勘察簿｜已到达的地区-首次记录或实勘地标'),
'reach.hotsteel.field_unknown':('• Uncharted — visit to reveal','• 未勘察，实地到访后揭晓'),
'reach.hotsteel.field_entry':('• %1$s · X %2$s / Z %3$s · %4$s','• %1$s · X %2$s / Z %3$s · %4$s'),
'reach.hotsteel.field_seen':('first sighting','初见'),
'reach.hotsteel.field_charted':('survey site recorded','已记录勘察点'),
'reach.hotsteel.field_inked':('survey complete','勘察完成'),
'reach.hotsteel.field_visited':('First sighting: %s','初次记录：%s'),
'reach.hotsteel.field_started':('%s: you have four minutes. Start again at the first console whenever you need.','%s：限时四分钟。随时回到首个路枢可重开。'),
'reach.hotsteel.field_wrong':('Wrong site or checkpoint order. Check the field notes or restart at the entrance.','此处不是你的勘察地点或次序不符。参考简报，或从入口重开。'),
'reach.hotsteel.field_reed':('Crouch while operating the low sluice.','操作低水闸时蹲下。'),
'reach.hotsteel.field_glass':('Clear your main hand before aligning the rooftop prism.','校准顶台棱镜前清空主手。'),
'reach.hotsteel.field_frost':('Carry a Molten Shard at the cold intake.','低温入口须携带熔火碎片。'),
'reach.hotsteel.field_stage':('Checkpoint %s of 2 filed.','记录第 %s 个接点，共 2 个。'),
'reach.hotsteel.field_end':('Survey complete. A supply cache has been added to your inventory.','调查完成，补给已放入你的物品栏。'),
'reach.hotsteel.field_done':('Already inked. The route can still be replayed.','此路线已录入。仍可以重新跑一遍。'),
'reach.hotsteel.field_perk':('All three field seals: use your Folio at an outpost for one daily emergency cache.','三地勘察完成：在补给台使用勘察簿，每天可取得一次应急包。'),
'reach.hotsteel.field_no_camp':('A daily cache requires all three surveys completed; you may have claimed it today.','需完成三地勘察才能领取应急包，或今天已领取。'),
'reach.hotsteel.field_camp':('Emergency cache claimed; a spare return coil is included only if needed.','已领应急包；只有缺少归程线圈时才补发。'),
'field.hotsteel.reed':('Siltgate Polder','淤河围闸'),
'field_tip.hotsteel.reed':('Start at the south bridge. Record the west sluice while crouching, then the east pier. Finish on the north bridge. Choose the dry rim or cut across the shallows.','由南桥出发。潜行记录西闸，再记东码头，北桥交卷。可沿干沿走，也可涉过浅水。'),
'field.hotsteel.glass':('High Reflector','上镜塔'),
'field_tip.hotsteel.glass':('Start on the ground. Visit the middle platform and clear your main hand for the roof prism. File the survey near the prism on the roof. Use the terrace or the tower ladder.','由地面出发。登记中台，空手校准顶台棱镜，在顶台棱镜附近交卷。可走阶沿或爬塔梯。'),
'field.hotsteel.frost':('Blue Cellar','冰蓝藏库'),
'field_tip.hotsteel.frost':('Take either marked ladder down. Carry one molten shard to the southeast intake, cross to the west record, then file at the northeast station. Neither ladder can be locked from below.','任选有标记的梯子下行。携带一枚熔火碎片到东南入口，穿行西侧档案台，再去东北交卷。两梯均不从下方锁死。'),
}
for i,locale in enumerate(('en_us','zh_cn')):
 p=G/'assets/hotsteel/lang'/f'{locale}.json'; data=json.loads(p.read_text()); data.update({k:v[i] for k,v in strings.items()}); save(p,dict(sorted(data.items())))
source=ROOT/'src/main/java/com/hotsteel/frontier/ReachFieldText.java'
with source.open('w') as f:
 f.write('package com.hotsteel.frontier;\n\npublic final class ReachFieldText {\n    private ReachFieldText() {}\n')
 for i,lang in enumerate(('EN','ZH')):
  f.write('    public static final String[][] '+lang+'={\n')
  for k,v in sorted(strings.items()):
   f.write('        {'+json.dumps(k)+', '+json.dumps(v[i],ensure_ascii=False)+'},\n')
  f.write('    };\n')
 f.write('}\n')
for k in ['reed','glass','frost']:
 id=f'reach_{k}_expedition'
 b=D/'worldgen/biome'/(ROUTES[k][0]+'.json')
 data=json.loads(b.read_text()); stage=data['features'][10]
 if 'hotsteel:'+id not in stage: stage.append('hotsteel:'+id)
 save(b,data)
 save(D/'worldgen/configured_feature'/(id+'.json'),{'type':'hotsteel:'+id,'config':{}})
 save(D/'worldgen/placed_feature'/(id+'.json'),{'feature':'hotsteel:'+id,'placement':[
    {'type':'minecraft:rarity_filter','chance':10},{'type':'minecraft:heightmap','heightmap':'MOTION_BLOCKING_NO_LEAVES'},{'type':'minecraft:biome'}]})
shaped('field_folio',['CPC','FSF',' P '],{'C':'minecraft:copper_ingot','P':'minecraft:paper','F':'hotsteel:scorched_page','S':'minecraft:compass'})
save(D/'advancement/recipes/reach/field_folio.json',{'parent':'minecraft:recipes/root',
   'criteria':{'has_page':{'trigger':'minecraft:inventory_changed','conditions':{'items':[{'items':'hotsteel:scorched_page'}]}}},
   'rewards':{'recipes':['hotsteel:field_folio']}})
save(A/'models/item/field_folio.json',{'parent':'minecraft:item/generated','textures':{'layer0':'hotsteel:item/field_folio'}})
im=Image.new('RGBA',(16,16)); d=ImageDraw.Draw(im)
d.polygon([(2,3),(4,1),(8,2),(11,1),(14,4),(14,12),(11,14),(8,13),(5,15),(2,13)],fill='#352139',outline='#21172b')
d.polygon([(3,4),(5,2),(8,4),(10,3),(13,4),(13,11),(11,12),(8,11),(5,13),(3,12)],fill='#dbc3a3')
d.line([(8,4),(8,11)],fill='#806375'); d.line([(4,10),(6,5),(9,8),(12,5)],fill='#548d79'); d.point([(5,8),(11,6),(8,10)],fill='#b15d56'); d.line([(10,9),(12,9),(12,10)],fill='#bd6d58'); d.line([(3,12),(5,13),(8,11)],fill='#6e4f52')
im.save(A/'textures/item/field_folio.png')
