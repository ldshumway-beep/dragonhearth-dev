import json
u=json.load(open('/tmp/ids/used.json'))
items=set();ents=set();advs=set();structs=set();dims=set()
for f in ('/tmp/ids/ids.json','/tmp/ids/ids2.json'):
    for jar,v in json.load(open(f)).items():
        items|=set(v['items']);ents|=set(v['ents']);structs|=set(v['structs']);dims|=set(v['dims'])
        advs|={a for a in v['advs']}
items|={'minecraft:'+i['name'] for i in json.load(open('/tmp/ids/items_1211.json'))}
items|={'brewinandchewin:'+x for x in 'keg mead flaxen_cheese_wheel pizza beer tankard'.split()}
van_adv='story/mine_stone story/smelt_iron story/obtain_armor story/mine_diamond story/enchant_item story/enter_the_nether nether/find_fortress nether/obtain_blaze_rod nether/brew_potion nether/find_bastion nether/obtain_ancient_debris nether/netherite_armor story/follow_ender_eye story/enter_the_end end/kill_dragon end/elytra nether/summon_wither nether/create_beacon adventure/sleep_in_bed'.split()
advs|={'minecraft:'+a for a in van_adv}
bad=False
for k,s in (('item',items),('advancement',advs),('kill',ents),('structure',structs),('dimension',dims)):
    miss=[x for x in u[k] if x not in s]
    print(k,len(u[k]),'missing:',miss); bad|=bool(miss)
print('BAD' if bad else 'ALL IDS OK')
