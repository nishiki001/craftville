"""Writes the pack's quest book from quests.py: python3 quests/build.py

ids.json keeps the number of every quest. Players' progress hangs on those numbers, so an entry there never changes.
Raise VERSION with every change that should reach worlds that already exist."""
import json, os

VERSION = 2
TALLEST = 8
HERE = os.path.dirname(os.path.abspath(__file__))
BOOK = os.path.join(HERE, '../instance/.minecraft/config/betterquesting/DefaultQuests.json')
IDS = os.path.join(HERE, 'ids.json')
ids = json.load(open(IDS))
lines, quests = [], {}

def stack(item, count=1):
    mod, name, meta = (item.split(':') + ['0'])[:3]
    return {"id:8": mod + ':' + name, "Count:3": count, "Damage:2": int(meta), "OreDict:8": ""}

def stacks(items):
    return {f"{n}:10": stack(*(i if isinstance(i, tuple) else (i,))) for n, i in enumerate(items)}

def line(name, desc, icon):
    lines.append(dict(name=name, desc=desc, icon=icon, quests=[]))

def q(key, name, desc, items=None, after=(), reward=None, main=False, icon=None):
    """items and reward: a list of 'mod:name:meta' or ('mod:name:meta', count). Without items the player ticks it off."""
    assert key not in quests, key
    first = icon or (items[0] if isinstance(items[0], str) else items[0][0])
    quests[key] = dict(name=name, desc=desc, items=items, after=after, reward=reward, main=main, icon=first)
    lines[-1]['quests'].append(key)

def needed(key):
    """The quests this one follows directly, without those that one of the others already asks for."""
    def before(k):
        return set(quests[k]['after']).union(*(before(a) for a in quests[k]['after']))
    return [a for a in quests[key]['after'] if not any(a in before(b) for b in quests[key]['after'])]

def layout(keys):
    """Columns from left to right, every quest behind all it needs and as close to its neighbours as there is room."""
    parents = {k: [a for a in needed(k) if a in keys] for k in keys}
    children = {k: [c for c in keys if k in parents[c]] for k in keys}
    linked = [k for k in keys if parents[k] or children[k]]
    lonely = [k for k in keys if k not in linked]
    column = {}
    def depth(key):
        return 1 + max((depth(a) for a in parents[key]), default=-1)
    for key in linked:
        column[key] = depth(key)
    for key in linked:
        if not parents[key]:
            column[key] = min(column[c] for c in children[key]) - 1
    # What nothing else waits for can stand further right when its column is full.
    for n in range(len(keys)):
        full = [k for k in linked if column[k] == n]
        for key in [k for k in full if not children[k] and not quests[k]['main']][::-1][:max(0, len(full) - TALLEST)]:
            column[key] += 1
    row = {k: 0.0 for k in keys}
    columns = [[k for k in linked if column[k] == n] for n in range(max(column.values(), default=-1) + 1)]
    for turn in range(60):
        for stack in columns if turn % 2 == 0 else columns[::-1]:
            wish = {k: sum(row[o] for o in parents[k] + children[k]) / len(parents[k] + children[k]) for k in stack}
            stack.sort(key=lambda k: wish[k])
            # Quests that would overlap are spread evenly around the place they all want to be.
            groups = [[k] for k in stack]
            def top(group):
                return sum(wish[k] - n for n, k in enumerate(group)) / len(group)
            n = 1
            while n < len(groups):
                if n > 0 and top(groups[n]) < top(groups[n - 1]) + len(groups[n - 1]):
                    groups[n - 1] += groups.pop(n)
                    n -= 1
                else:
                    n += 1
            for group in groups:
                start = top(group)
                for n, key in enumerate(group):
                    row[key] = start + n
    highest = min((row[k] for k in linked), default=0)
    lowest = max((row[k] for k in linked), default=highest - 1)
    for n, key in enumerate(lonely):
        column[key], row[key] = n % 6, lowest + 1.5 + n // 6 if linked else n // 6
    return {k: (column[k] * 56, round((row[k] - highest) * 44)) for k in keys}

exec(open(os.path.join(HERE, 'quests.py')).read())
for key in quests:
    ids.setdefault(key, max(ids.values()) + 1)
json.dump(ids, open(IDS, 'w'), indent=0)

def entry(key, quest):
    if quest['items']:
        task = {"taskID:8": "bq_standard:retrieval", "index:3": 0, "partialMatch:1": 1, "ignoreNBT:1": 1, "consume:1": 0,
                "groupDetect:1": 0, "autoConsume:1": 0, "requiredItems:9": stacks(quest['items'])}
    else:
        task = {"taskID:8": "bq_standard:checkbox", "index:3": 0}
    rewards = {"0:10": {"rewardID:8": "bq_standard:item", "index:3": 0, "rewards:9": stacks(quest['reward'])}} if quest['reward'] else {}
    return {"questID:3": ids[key], "preRequisites:11": [ids[a] for a in needed(key)],
            "properties:10": {"betterquesting:10": {"name:8": quest['name'], "desc:8": quest['desc'], "icon:10": stack(quest['icon']),
                "ismain:1": int(quest['main']), "visibility:8": "ALWAYS", "autoclaim:1": 0, "questlogic:8": "AND", "tasklogic:8": "AND",
                "lockedprogress:1": 0}},
            "tasks:9": {"0:10": task}, "rewards:9": rewards}

def chapter(number, chapter):
    spots = layout(chapter['quests'])
    placed = {f"{n}:10": {"id:3": ids[k], "x:3": spots[k][0] + (0 if quests[k]['main'] else 6), "y:3": spots[k][1] + (0 if quests[k]['main'] else 6),
                          "sizeX:3": 36 if quests[k]['main'] else 24, "sizeY:3": 36 if quests[k]['main'] else 24} for n, k in enumerate(chapter['quests'])}
    return {"lineID:3": number, "order:3": number, "quests:9": placed,
            "properties:10": {"betterquesting:10": {"name:8": chapter['name'], "desc:8": chapter['desc'], "icon:10": stack(chapter['icon']), "visibility:8": "NORMAL"}}}

book = {"format:8": "2.1.0",
        "questSettings:10": {"betterquesting:10": {"pack_name:8": "", "pack_version:3": VERSION, "editmode:1": 0, "hardcore:1": 0, "party_enable:1": 1}},
        "questDatabase:9": {f"{n}:10": entry(k, v) for n, (k, v) in enumerate(quests.items())},
        "questLines:9": {f"{n}:10": chapter(n, c) for n, c in enumerate(lines)}}
json.dump(book, open(BOOK, 'w'), indent=2, ensure_ascii=True)
print(len(quests), 'quests in', len(lines), 'chapters')
