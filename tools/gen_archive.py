#!/usr/bin/env python3
"""Build the Fourfold Archive datapack, native assets, and bilingual messages."""
import json,math,struct,subprocess,wave,tempfile
from pathlib import Path
from PIL import Image,ImageDraw
from gen_last_reach import ROOT,ROUTES,shaped,save

J=ROOT/'src/main/java/com/hotsteel/archive'
R=ROOT/'src/main/resources'
D=R/'data/hotsteel'
A=R/'assets/hotsteel'
L=ROOT/'src/main/generated/assets/hotsteel/lang'
strings={
 "item.hotsteel.archive_chart":("Fourfold Chart","四契行图"),
 "item.hotsteel.archive_lens":("Homefire Lens","归焰透镜"),
 "subtitles.hotsteel.archive_pulse":("Archive daybook resonates","回廊日录鸣响"),
 "subtitles.hotsteel.archive_return":("Homefire lens chimes","归焰透镜轻鸣"),
 "archive.hotsteel.entry":("Fourfold Archive: water to the northwest, glass northeast, ice southwest, iron southeast. Present each wing its original Circuit Mark, or have witnessed the victory. Return to the rotunda with the Heart Mark.","四契回廊：西北是水工翼，东北是镜翼，西南是冷库，东南是磁工翼。各翼看对应旧印；亲历旧战也有效。四翼完毕，带汇流印到中庭。"),
 "archive.hotsteel.hint_count":("Archive registered. Wings recorded: %s / 4","已登记回廊。四翼已记：%s / 4"),
 "archive.hotsteel.other_site":("You already track another archive. Sneak-use a Fourfold Chart at this entrance to switch surveys.","你已在记录另一座回廊。手持四契行图、潜行并操作此入口，才会切换记录。"),
 "archive.hotsteel.enter_first":("Register at the north or south vestibule first.","请先在南门或北门的登记枢登记。"),
 "archive.hotsteel.final_requirement":("Daybook sealed: %s / 4 wings and the Heart Mark needed.","归档核仍封存：%s / 4 翼，且须持汇流印或亲历汇流之战。"),
 "archive.hotsteel.already_closed":("You already restored the daybook. The reading desk remains open.","你已经恢复了日录。可到旁边的阅览枢重读。"),
 "archive.hotsteel.record_locked":("This desk opens once the central daybook is restored.","恢复中庭日录后，阅览枢才开放。"),
 "archive.hotsteel.record":("Wen and Mao left all four paths open. A tired worker could find another way home. Leave that courtesy for the next traveler.","最后一任守炉人封了日录，却没封门。闻庄和阿茂留下四条岔路：有人走累了，换条路也能回去。你现在也可以留一条路给后来人。"),
 "archive.hotsteel.finished":("The daybook is restored. You received the Homefire Lens; the reading desk is open.","日录已经复原。获得归焰透镜，阅览枢也已开放。"),
 "archive.hotsteel.updated_home":("Daybook restored. Your compass now keeps this archive as its return point.","此处日录已经复原，归焰透镜已更新归返点。"),
 "archive.hotsteel.wing_done":("This wing is already in the daybook.","这一翼已经写入日录。"),
 "archive.hotsteel.need_mark":("This wing needs the Circuit Mark of %s, or your own past victory there.","这一翼需要「%s」的对应印记；亲历当地旧战也有效。"),
 "archive.hotsteel.expired":("No live signal, or time expired. Return to this wing’s start station to retry.","没有接通的信号，或本次已超时。回到本翼起始枢重试。"),
 "archive.hotsteel.low_valve":("Crouch under the gate to close the low valve.","潜行伏到水闸边，再合上低位阀门。"),
 "archive.hotsteel.empty_prism":("Clear your main hand before turning the prism.","先腾空主手，再旋转棱镜。"),
 "archive.hotsteel.cold_ink":("Keep a Molten Shard and give the ink two seconds to warm. It will not be consumed.","带着熔火碎片，给冻墨两秒回温。碎片不会消耗。"),
 "archive.hotsteel.magnetic_vent":("Wait three seconds for the coil to discharge, then crouch to close the vent.","等线圈放电三秒，再潜行合上泄压口。"),
 "archive.hotsteel.added":("%1$s record copied into the daybook (%2$s / 4).","已将「%1$s」写入日录（%2$s / 4）。"),
 "archive.hotsteel.recover_wait":("This desk issues only one replacement per day.","阅览枢每天只补发一枚透镜。"),
 "archive.hotsteel.recover_done":("The reading desk replaced your lost Homefire Lens.","阅览枢已补发遗失的归焰透镜。"),
 "archive.hotsteel.lens_locked":("The Homefire Lens returns you to an archive you completed, from inside the Reach.","归焰透镜只在熔炉余境内使用，且须完成一座回廊。"),
 "archive.hotsteel.lens_combat":("Wait six seconds out of combat before returning.","脱离战斗六秒后，才能归返。"),
 "archive.hotsteel.lens_blocked":("The archive landing is blocked. No shard spent.","回廊落点受阻。未消耗碎片。"),
 "archive.hotsteel.lens_fuel":("Returning costs one Molten Shard.","归返需消耗一枚熔火碎片。"),
 "archive.hotsteel.client_required":("Install this version of Hot Steel on both sides to open the chart.","客户端与服务器都要安装此版热钢，才能翻阅行图。"),
 "archive.hotsteel.chart_cover":("FOURFOLD CHART\n\nOnly explored places appear.\n\nVisit a region to mark it. Register at either gate to draw the archive.\n\nTurn the page for your notes.","四契行图\n\n它记录你走过的路，不替你揭开还没到的地方。\n\n抵达新区可落笔；在回廊任一门登记，可描下四翼的方位。\n\n向右翻看沿途笔记。"),
 "archive.hotsteel.chart_regions":("FIELD COORDINATES","现场坐标"),
 "archive.hotsteel.chart_place":("%1$s\nX %2$s / Z %3$s","%1$s\n坐标 X %2$s / Z %3$s"),
 "archive.hotsteel.chart_unknown":("%s regions uncharted.","尚有 %s 区未踏勘。"),
 "archive.hotsteel.chart_archive":("FOURFOLD ARCHIVE\n\nRotunda:\nX %1$s / Y %2$s\nZ %3$s\n\nWings recorded: %4$s / 4\n\nNorth and south entrances lead to the same rotunda.","四契回廊\n\n中庭位置：\nX %1$s / Y %2$s\nZ %3$s\n\n四翼已记：%4$s / 4\n\n南北双门通向同一中庭。"),
 "archive.hotsteel.chart_wings":("           N\n\n%1$s Sluice / %2$s Lens\n          +\n%3$s Ice / %4$s Coils\n\n○ Unfiled\n● Recorded","         北门\n\n%1$s 水工　%2$s 镜台\n          中庭\n%3$s 冷库　%4$s 磁工\n\n○ 未归档　● 已记录"),
 "archive.hotsteel.chart_hidden":("ARCHIVE UNCHARTED\n\nFollow lamps and dark walls above the Reach. Once you have touched an entrance console, this page will show its coordinates.","回廊尚未踏勘\n\n辨认野外长墙与高灯柱。操作任一门的登记枢后，本页才会记下坐标。"),
 "archive_tip.hotsteel.reed":("West intake alive. Cross by the plank spine or hug the raised rim. Crouch at the outlet within forty seconds.","西闸已通。可循横板穿水，或绕外侧高沿；四十秒内到出水口潜行合闸。"),
 "archive_tip.hotsteel.glass":("The ground prism is live. Take the stair flight or rear ladder to the upper mirror, then turn it with an empty hand.","地面棱镜已点亮。任选阶沿或后梯上镜台，空手转动上镜。"),
 "archive_tip.hotsteel.frost":("The ink jar is open. Warm it for two seconds with a Molten Shard in your pack, then go below by either ladder and operate the cold desk.","墨罐已打开。背包里带一枚熔火碎片等两秒，从任一梯口下到冷库，再操作冻墨台。"),
 "archive_tip.hotsteel.iron":("The induction frame is live. Wait three seconds, use either ramp, and crouch at the vent on the raised deck.","感应架已接通。等三秒，任选一条坡道上高台，潜行关闭泄压口。"),
 "advancements.hotsteel.fourfold_archive.title":("The Road We Leave","为后来人留路"),
 "advancements.hotsteel.fourfold_archive.description":("Restore the Fourfold Archive's daybook and earn the Homefire Lens.","复原四契回廊的日录，获得归焰透镜。"),
}
with (J/'ArchiveText.java').open('w') as f:
 f.write('package com.hotsteel.archive;\n\npublic final class ArchiveText {\n    private ArchiveText() {}\n')
 for i,lang in enumerate(('EN','ZH')):
  f.write('    public static final String[][] '+lang+'={\n')
  for k,v in sorted(strings.items()): f.write('        {'+json.dumps(k)+', '+json.dumps(v[i],ensure_ascii=False)+'},\n')
  f.write('    };\n')
 f.write('}\n')
for i,loc in enumerate(('en_us','zh_cn')):
 p=L/(loc+'.json'); d=json.loads(p.read_text()); d.update({k:v[i] for k,v in strings.items()});save(p,dict(sorted(d.items())))
biomes=['hotsteel:'+b[0] for b in ROUTES.values()]
save(D/'worldgen/structure/fourfold_archive.json',{
 "type":"hotsteel:fourfold_archive","biomes":biomes,"step":"surface_structures","terrain_adaptation":"none","spawn_overrides":{}})
save(D/'worldgen/structure_set/fourfold_archive.json',{"structures":[{"structure":"hotsteel:fourfold_archive","weight":1}],
  "placement":{"type":"minecraft:random_spread","spacing":17,"separation":7,"salt":67214021}})
shaped('archive_chart',['NPN','PFP',' P '],{'N':'minecraft:copper_ingot','P':'minecraft:paper','F':'hotsteel:field_folio'})
save(D/'advancement/recipes/reach/archive_chart.json',{'parent':'minecraft:recipes/root',
   'criteria':{'folio':{'trigger':'minecraft:inventory_changed','conditions':{'items':[{'items':'hotsteel:field_folio'}]}}},
   'rewards':{'recipes':['hotsteel:archive_chart']}})
save(D/'advancement/fourfold_archive.json',{
 "parent":"hotsteel:chapter_15","display":{"icon":{"id":"hotsteel:archive_lens"},"title":{"translate":"advancements.hotsteel.fourfold_archive.title"},"description":{"translate":"advancements.hotsteel.fourfold_archive.description"},"frame":"challenge","announce_to_chat":True,"show_toast":True},
 "criteria":{"lens":{"trigger":"minecraft:inventory_changed","conditions":{"items":[{"items":"hotsteel:archive_lens"}]}}}})
for n in ('archive_chart','archive_lens'):
 save(A/'models/item'/f'{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':'hotsteel:item/'+n}})
 im=Image.new('RGBA',(16,16)); d=ImageDraw.Draw(im)
 if n=='archive_chart':
  d.polygon([(1,5),(5,1),(10,2),(14,1),(14,11),(12,14),(7,15),(2,14)],fill='#bc784b',outline='#2b2335')
  d.polygon([(3,5),(5,3),(11,4),(13,3),(13,10),(11,12),(6,13),(3,12)],fill='#f7d793')
  d.line([(8,4),(8,11)],fill='#a0786f');d.line([(4,8),(12,8)],fill='#6e8b72')
  for q in [(5,5),(11,5),(5,11),(11,10)]: d.point(q,fill='#963f64')
 else:
  d.polygon([(0,6),(3,2),(8,1),(13,3),(15,7),(13,11),(9,13),(6,15),(4,13),(4,11),(1,10)],fill='#53314a',outline='#28192d')
  d.ellipse((2,3,13,11),fill='#c0715e',outline='#ffc163')
  d.ellipse((4,4,11,10),fill='#571d50');d.polygon([(5,8),(7,4),(10,5),(11,7),(8,9)],fill='#ffb870')
  d.line([(7,8),(9,6)],fill='#fff098');d.point([(6,5),(10,9),(5,7)],fill='#fc895d')
 im.save(A/'textures/item'/f'{n}.png')

rate=44100
sfx={
 "archive_pulse":(.99,[130.81,196.0,261.63,392.0,523.25,654.0]),
 "archive_return":(.55,[293.66,440,587.33,880])
}
for name,(duration,notes) in sfx.items():
 frames=[]
 for i in range(int(duration*rate)):
  t=i/rate
  value=0
  for k,hz in enumerate(notes):
   elapsed=t-k*.035
   if elapsed<0:continue
   env=min(1,elapsed/.009)*math.exp(-elapsed*(4.9+k*.75))*max(0,min(1,(duration-t)/.08))
   value+=env*(math.sin(2*math.pi*hz*elapsed+.26*math.sin(2*math.pi*(hz*1.61)*elapsed))*.68+
           .13*math.sin(2*math.pi*(hz*2.29)*elapsed))* (1/(k+2)**.53)
  frames.append(struct.pack('<h',int(max(-.85,min(.85,value*.47))*32767)))
 with tempfile.TemporaryDirectory() as tmp:
  path=Path(tmp)/"wave.wav"
  with wave.open(str(path),'wb') as fp:
   fp.setnchannels(1);fp.setsampwidth(2);fp.setframerate(rate);fp.writeframes(b''.join(frames))
  subprocess.run(['ffmpeg','-v','error','-y','-i',str(path),'-af','alimiter=limit=0.85','-c:a','libvorbis','-q:a','5',str(A/'sounds'/f'{name}.ogg')],check=True)
p=A/'sounds.json'; defs=json.loads(p.read_text())
for name in sfx: defs[name]={"subtitle":"subtitles.hotsteel."+name,"sounds":["hotsteel:"+name]}
save(p,defs)
