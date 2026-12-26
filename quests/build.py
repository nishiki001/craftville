"""Writes the pack's quest book from quests.py: python3 quests/build.py"""
import json, os

HERE = os.path.dirname(os.path.abspath(__file__))
BOOK = os.path.join(HERE, '../instance/.minecraft/config/betterquesting/DefaultQuests.json')

def st(i,n=1):
    a=i.split(':'); m=int(a[2]) if len(a)>2 else 0; k=':'.join(a[:2])
    return {"id:8":k,"Count:3":n,"Damage:2":m,"OreDict:8":""}
lines=[];quests=[];names={}
def line(name,desc,icon): lines.append(dict(name=name,desc=desc,icon=icon,q=[]))
def q(key,x,y,name,desc,items=None,after=(),reward=None,main=False,icon=None):
    """items: list of 'id' or ('id',n); None = tick it off yourself"""
    qid=len(quests); names[key]=qid
    it=[(i if isinstance(i,tuple) else (i,1)) for i in (items or [])]
    ic=icon or it[0][0]
    if it: task={"taskID:8":"bq_standard:retrieval","index:3":0,"partialMatch:1":1,"ignoreNBT:1":1,"consume:1":0,"groupDetect:1":0,"autoConsume:1":0,"requiredItems:9":{f"{n}:10":st(*i) for n,i in enumerate(it)}}
    else: task={"taskID:8":"bq_standard:checkbox","index:3":0}
    rw={}
    if reward: rw={"0:10":{"rewardID:8":"bq_standard:item","index:3":0,"rewards:9":{f"{n}:10":st(*(r if isinstance(r,tuple) else (r,1))) for n,r in enumerate(reward)}}}
    quests.append({"questID:3":qid,"preRequisites:11":[names[a] for a in after],"properties:10":{"betterquesting:10":{"name:8":name,"desc:8":desc,"icon:10":st(ic),"ismain:1":int(main),"visibility:8":"ALWAYS","autoclaim:1":0,"questlogic:8":"AND","tasklogic:8":"AND","lockedprogress:1":0}},"tasks:9":{"0:10":task},"rewards:9":rw})
    lines[-1]['q'].append((qid,x,y,36 if main else 24))
exec(open(os.path.join(HERE, 'quests.py')).read())
out={"format:8":"2.1.0","questSettings:10":{"betterquesting:10":{"pack_name:8":"","pack_version:3":1,"editmode:1":0,"hardcore:1":0,"party_enable:1":1}},
"questDatabase:9":{f"{n}:10":v for n,v in enumerate(quests)},
"questLines:9":{f"{n}:10":{"lineID:3":n,"order:3":n,"properties:10":{"betterquesting:10":{"name:8":l['name'],"desc:8":l['desc'],"icon:10":st(l['icon']),"visibility:8":"NORMAL"}},"quests:9":{f"{k}:10":{"id:3":e[0],"x:3":round(e[1]*48),"y:3":round(e[2]*48),"sizeX:3":e[3],"sizeY:3":e[3]} for k,e in enumerate(l['q'])}} for n,l in enumerate(lines)}}
json.dump(out,open(BOOK,'w'),indent=2,ensure_ascii=True); print(len(quests),'quests in',len(lines),'chapters')
