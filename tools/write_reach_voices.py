#!/usr/bin/env python3
"""Bilingual in-game text shared by datagen, the Codex and route briefings."""
from gen_last_reach import ROOT, ROUTES
import json

text={
 "item.hotsteel.hearth_dial":("Hearth Dial","归炉刻盘"),
 "entity.hotsteel.reach_lamplighter":("Wickback","背灯兽"),
 "entity.hotsteel.reach_skittercoil":("Skittercoil","窜簧兽"),
 "reach.hotsteel.lamplighter_trade":("The Wickback trades three rations for a shard.","背灯兽用三份口粮换了一枚熔火碎片。"),
 "reach.hotsteel.lamplighter":("The Wickback's lantern turns toward %s. Offer a Molten Shard for rations.","背灯兽转向 %s。可以用熔火碎片换口粮。"),
 "reach.hotsteel.dial_bound":("Hearth Dial bound to the %s outpost.","归炉刻盘已绑定 %s 的补给台。"),
 "reach.hotsteel.dial_select":("Hearth Dial bearing: %s","归炉刻盘指向 %s。"),
 "reach.hotsteel.dial_in_reach":("Hearth Dial only works within the Last Reach.","归炉刻盘只在熔炉余境内生效。"),
 "reach.hotsteel.dial_battle":("Wait six seconds outside combat before travelling.","脱离战斗六秒后才能转移。"),
 "reach.hotsteel.dial_unbound":("Bind this bearing by using the dial on a field outpost.","手持刻盘操作该区补给台以绑定。"),
 "reach.hotsteel.dial_blocked":("No safe space at the bound outpost.","绑定的补给台旁没有安全落点。"),
 "reach.hotsteel.dial_fuel":("Travelling costs one Molten Shard.","传送消耗一枚熔火碎片。"),
 "advancements.hotsteel.reach_homecoming.title":("Remember the Road","记住归路"),
 "advancements.hotsteel.reach_homecoming.description":("Build a Hearth Dial and revisit the regions you charted.","造归炉刻盘，回访调查过的区域。"),
 "item.hotsteel.reach_atlas":("Survey Atlas","远巡图册"),
 "item.hotsteel.return_coil":("Return Coil","归程线圈"),
 "item.hotsteel.confluence_ring":("Confluence Ring","汇流环"),
 "item.hotsteel.steward_core":("Steward Core","守炉壳芯"),
 "block.hotsteel.reach_waystone":("Reach Waystone","余境界碑"),
 "block.hotsteel.reach_console":("Survey Console","巡线路枢"),
 "block.hotsteel.channel_lamp":("Channel Lamp","回路灯"),
 "dimension.hotsteel.last_reach":("The Last Reach","熔炉余境"),
 "reach.hotsteel.atlas_outside":("Survey Atlas: take the Concord Relay to the Molten Realm. Use the atlas on a Reach Waystone. A return coil is supplied if you lack one.",
     "远巡图册：带上合鸣传炉，在熔炉界将图册用于余境界碑。没有归程线圈时，入境会发一枚。"),
 "reach.hotsteel.relay_needed":("The atlas cannot align without a Concord Relay in your inventory.","须携带合鸣传炉才能校准远巡图册。"),
 "reach.hotsteel.gate_denied":("No safe destination. Use this gate in the Molten Realm or the Last Reach.","没有可用的安全落点。界碑只连接熔炉界和熔炉余境。"),
 "reach.hotsteel.return_denied":("A return coil only works from the Last Reach with a safe destination.","归程线圈只在熔炉余境且有安全落点时生效。"),
 "reach.hotsteel.bearing":("Bearing: %1$s | %2$s of 5 marks witnessed","当前指向：%1$s｜已亲历印记 %2$s/5"),
 "reach.hotsteel.region":("%1$s begins near X %2$s / Z %3$s. Follow colored corner lamps to its vaults.","%1$s 大致在 X %2$s、Z %3$s 附近。找四角有灯的遗构。"),
 "reach.hotsteel.station":("%1$s vault already in view: %2$s, %3$s, %4$s","已加载区块内的 %1$s 遗构：%2$s、%3$s、%4$s"),
 "reach.hotsteel.atlas_far":("No trace of %s in the current survey radius. Venture further and scan again.","当前调查范围内未见 %s，继续远行再扫描。"),
 "reach.hotsteel.begin_first":("Touch the surface console first; it supplies the circuit clue.","先操作地表登记枢，它会给出线路提示。"),
 "reach.hotsteel.briefing":("%1$s route: %2$s. A is on the upper gallery; B is on the lower gallery.","%1$s 的接线顺序：%2$s。A 在上层回廊，B 在下层回廊。"),
 "reach.hotsteel.circuit_step":("Contact recorded: %1$s / %2$s","接点已记：%1$s / %2$s"),
 "reach.hotsteel.circuit_reset":("Wrong contact. The circuit resets, but you can try again freely.","接点顺序错误。线路已重置，重试无需消耗。"),
 "reach.hotsteel.circuit_needed":("Complete both gallery visits in the printed order first.","先按照地表提示接通上、下层回廊。"),
 "reach.hotsteel.circuit_armed":("The circuit is ready. Descend to the arena console.","线路已经接通。下到最底层竞技场操作召唤枢。"),
 "reach.hotsteel.ring_needed":("Witness all four regional victories and bring the forged Confluence Ring.","须亲历四座分区遗构的胜利，并携带合成的汇流环。"),
 "reach.hotsteel.guardian_active":("This arena already has an awake guardian.","此间竞技场已有守卫正在作战。"),
 "reach.hotsteel.guardian_ready":("%s answers the call. Its warning marks show where to dodge.","%s 应声现身。观察预警粒子来躲开攻击。"),
 "reach.hotsteel.guardian_obstructed":("The guardian cannot rise here. Clear the marked arena floor.","守卫无法现身，请清理竞技场标记区。"),
 "reach.hotsteel.difficulty":("Guardians do not remain awake on Peaceful difficulty.","和平难度下守卫不会留在竞技场。"),
 "reach.hotsteel.mark":("The %s circuit now remembers your victory.","%s 回路已记住这次胜利。"),
 "reach.hotsteel.iron_ground":("Crouch at the magnetic B console to ground the signal.","蹲下操作磁闸 B 枢，让信号先接地。"),
 "reach.hotsteel.glass_empty":("The B mirror needs your main hand empty.","镜鸣 B 枢需要主手空着。"),
 "reach.hotsteel.frost_charge":("Carry one Molten Shard to keep the B contact warm. It is not consumed.","带至少一枚熔火碎片给霜盘 B 枢保温，不消耗。"),
 "reach.hotsteel.reed_time":("The upper sluice drains after 50 seconds. Start again from A.","上游闸开后只有 50 秒。请回 A 枢重新开始。"),
 "reach.hotsteel.rest_charge":("A field rest takes one Molten Shard in your main hand.","主手持熔火碎片可启动补给台。"),
 "reach.hotsteel.rest_wait":("Your last field charge is still settling.","上一次野外充能还没完全稳定。"),
 "reach.hotsteel.rest_ready":("%s field shelter charged your equipment.","%s 的补给台已为你充能。"),
}
labels={
 "reed":("Reed-Crowned Bailiff","苇冠渠监","Reed Circuit Mark","苇渠印","Reedwork Tile","苇渠砖"),
 "glass":("Mirror Mill Auditor","镜磨审计者","Mirror Circuit Mark","镜鸣印","Mirror Tile","镜磨砖"),
 "frost":("Hoarfrost Archivist","霜盘归档者","Frost Circuit Mark","霜盘印","Shelf Ceramic","高台陶砌"),
 "iron":("Magnet Sluice Keeper","磁闸看守","Magnet Circuit Mark","磁闸印","Ravine Cast Tile","裂岭铸砖"),
 "heart":("Steward of the Last Reach","余境守炉人","Steward's Heart Mark","守炉心印","Confluence Tile","汇流砖"),
}
voices={
 "reed":("Mao's first rule: the water moves even when the workers stop. After A, reach B within 50 seconds. Stand clear of the Bailiff's long spray. The shelter pod grants water breathing for one shard.",
          "阿茂的第一条：人停工以后，水还在走。开 A 枢后，须在 50 秒内到 B。渠监的泼水是向前的直道，贴边躲。岸边补给台用一枚碎片换水下呼吸。"),
 "glass":("Empty your main hand at B. A mirror doesn't show a second person. It shows where the first could have stood. Don't shoot the Auditor during its bright warning; move out of the narrow rays.",
          "操作 B 枢时空主手。镜子里不是另一个人，是第一个人也许站过的位置。审计者亮起时别放箭，转身横切窄光带。"),
 "frost":("Carry one Molten Shard through B; it won't be used up. The Archivist aims at the floor you stood on when the flakes began. Leave that circle. Field rests give you slow falling for the broken paths above.",
          "带一枚不会被消耗的熔火碎片通过 B 枢。霜盘瞄的是第一片雪落下时你站的地板。离开霜圈。补给台的缓降能帮你翻过上方断道。"),
 "iron":("Crouch at the B contact. Do not retreat in a straight line when the flux ring lights. Choose the center or stay clear of the outer band. The darker hull softens projectile damage.",
         "蹲下操作 B 枢。磁轮亮起时不要直线后退。要么贴内圈，要么完全离开外环。暗下来的护壳会削弱投射物。"),
 "heart":("The Steward speaks all four warning dialects. Read the particles and don't trust one dodge for every attack. Return here with the four witnessed marks and a ring.",
          "守炉人会四种预警的方言。看粒子，不要用一种躲法应付所有招式。亲历四区胜利、锻成汇流环再回来。"),
}
for k,(b,e,c,p,*_) in ROUTES.items():
    g,gg,m,mm,t,tt=labels[k]
    text["biome.hotsteel."+b]=(e,c)
    text["region.hotsteel."+k]=(e,c)
    text["entity.hotsteel."+k+"_guardian"]=(g,gg)
    text["item.hotsteel."+k+"_mark"]=(m,mm)
    text["block.hotsteel."+k+"_tile"]=(t,tt)
    text["briefing.hotsteel."+k]=voices[k]
    text["subtitles.hotsteel.reach_weather_"+k]=(e+" hums",c+"回响")
    text["subtitles.hotsteel.reach_attack_"+k]=(g+" signals",gg+"发出预警")
    if k!="heart":
        text["advancements.hotsteel.reach_"+k+".title"]=(g+" answered",gg+"应声")
        text["advancements.hotsteel.reach_"+k+".description"]=("Complete the "+e+" circuit and defeat the "+g+".","接通"+c+"线路并击败"+gg+"。")
chapters={
    11:("XI · Beyond the Last Shift","— Carry the relay; don't give it away —","With the Concord Relay in hand, you can keep the three hearths apart, but your inherited map still ends at the rock. Build a Reach Waystone in the Molten Realm and hold the Survey Atlas to it. The relay stays with you. The first gate gives you a return coil in case you lose your way. A quiet basin lies on the other side. The workers called it the Last Reach not because the world ended there, but because it was the last place a foreman could enforce a shift.",
        "第十一卷 · 散班之后","——带上传炉，不要把它交出去——","合鸣传炉把三道回路分开，旧地图却还是在岩缝前断了。带上传炉，在熔炉界架余境界碑，用远巡图册对准它。传炉不用上交。第一次过去没有线圈，门会给你一枚。门那头是一座安静盆地。工人说那是炉乡的余境，并不是世界到那里就没了，而是走到那里，领班再也喊不动谁回来接班。"),
    12:("XII · Two Repairs","— One ditch, two signatures —","Mao mended the copper reed sluices whenever the water stopped bringing silt. In the mirror quarry, Wen kept the cracked panes instead of writing them off. Their fixes went into the same ledger and neither knew the other's name. The upper switch is A and the lower switch is B. The surface consoles still state the order. Listen to each guardian's warning and bring its mark out of the vault. Either branch can come first.",
        "第十二卷 · 两张检修单","——同一条沟，两个人签字——","铜苇水岸的阿茂发现水不再带淤泥，便下去补闸。镜鸣断崖的闻庄把裂镜一块块留下，没写报废。两人的检修被订在同一本账上，但他们没见过。上层枢是 A，下层枢是 B。先去地表登记枢读旧顺序，再沿不同层回廊接线。听见守卫预警再出手，把印记带出来。两条路谁先走都行。"),
    13:("XIII · Cold and Current","— A frozen switch still carries a charge —","The shelf archivist stored a record by waiting for water to freeze around it. Iron sent a messenger with plates that would warm the frame while the book stayed cold. They argued about the price of rest. Their outposts still accept one shard in exchange for practical shelter, and each tower still leads down to a separate circuit. Keep both marks for the confluence ring.",
        "第十三卷 · 霜和电流","——冻住的开关，也会通电——","高台归档人把要留下的记录沉进浅水，等它冻牢。裂岭寄来一片会升温的铁板，只暖框架，不碰冻住的书。两地争论过休息到底值多少料。沿路小站还用一枚碎片换实在的补给；两座地下遗构也各接自己的线路。留下两枚印，回头锻汇流环。"),
    14:("XIV · Four at One Table","— Hand the ring over only when you are done —","You can trade a mark and share spare materials, but the heart gallery wants to know you stood in all four rooms. Assemble the ring; take it to the Basin's surface console and read the A/B order before you descend. No locked door shuts behind you. If you leave, find the same vault or another site of the same branch. The field journal remembers your contacts, not your coordinates.",
        "第十四卷 · 四人同桌","——没做完之前，不要放下环——","印记可以交易，余料也可以分给同伴，但盆地最深处要确认你亲历过四区胜利。锻好汇流环，先在盆地遗构地表看清该怎么接 A、B，再钻回廊。背后不会有闸门关死。中途走掉就再找到这座遗构，也可在同区另外一座接着做；巡线路枢记人，不记坐标。"),
    15:("XV · The Spare Chair","— We have a room to return to —","The Steward's warning calls are borrowed from the other four hearts. Stand near the inner ring when the iron pulse comes; cross the bright seam when glass ignites; abandon the patch targeted by frost. The core is not a lease on the Reach. It is proof that somebody came back to check the machinery the next morning. Return to any outpost or keep helping companions earn marks. The ruined machines can wake again. Craft a Hearth Dial from the core and bind it to outposts for a return route within the Reach.",
        "第十五卷 · 多留一张椅子","——现在有地方可以回来了——","守炉人的喊声借自别的四条线路。磁圈亮时择内、外圈站，镜光亮时横过光带，霜粒聚起时果断从刚才站的位置走开。壳芯不是余境的租约，只证明第二天有人回来检查这台机器。还有同伴没拿印，就和他再走一趟；补给台会亮，遗构能复挑战。用壳芯造归炉刻盘，持它操作补给台可绑定回访落点。"),
}
ar={11:("The Last Reach","Enter the Last Reach through a waystone.","抵达熔炉余境","通过余境界碑进入外环。"),
12:("Water and Mirror","Earn both the Reed and Mirror marks.","河渠与断镜","获得苇渠印和镜鸣印。"),
13:("Ice and Iron","Earn both the Frost and Magnet marks.","白霜与磁铁","获得霜盘印和磁闸印。"),
14:("One Ring, Four Marks","Cast the Confluence Ring from the four regional marks.","四印合环","用四区印记锻造汇流环。"),
15:("A Spare Chair","Clear the Basin's Steward and take its core.","多留一张椅子","打败盆地最后守炉人，获取壳芯。")}
for i,vals in chapters.items():
    for j,k in enumerate(("title","subtitle","body")):
        text[f"hotsteel.chronicle.chapter_{i}.{k}"]=(vals[j],vals[j+3])
    a,b,c,d=ar[i]
    text[f"advancements.hotsteel.chapter_{i}.title"]=(a,c)
    text[f"advancements.hotsteel.chapter_{i}.description"]=(b,d)
for n,loc,field in [(0,"en_us","EN"),(1,"zh_cn","ZH")]:
    p=ROOT/"src/main/generated/assets/hotsteel/lang"/(loc+".json")
    d=json.loads(p.read_text());d.update({key:val[n] for key,val in text.items()})
    p.write_text(json.dumps(d,ensure_ascii=False,sort_keys=True,indent=2)+"\n")
    if n==0: java="package com.hotsteel.frontier;\n\n/** Original route narratives (generated by tools/write_reach_voices.py). */\npublic final class ReachText {\n    private ReachText() {}\n"
    java+=f"    public static final String[][] {field} = {{\n"+''.join("        {"+json.dumps(k)+", "+json.dumps(v[n],ensure_ascii=False)+"},\n" for k,v in sorted(text.items()))+"    };\n"
(ROOT/"src/main/java/com/hotsteel/frontier/ReachText.java").write_text(java+"}\n")
