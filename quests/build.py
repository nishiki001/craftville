"""Writes the pack's quest book from quests.py: python3 quests/build.py

ids.json keeps the number of every quest. Players' progress hangs on those numbers, so an entry there never changes.
Raise VERSION with every change that should reach worlds that already exist."""
import json, math, os, random

VERSION = 10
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

def crosses(a, b, c, d):
    """Whether the line from a to b runs through the line from c to d. Lines that share an end do not."""
    def side(p, q, r):
        return (q[0] - p[0]) * (r[1] - p[1]) - (q[1] - p[1]) * (r[0] - p[0])
    return not {a, b} & {c, d} and side(a, b, c) * side(a, b, d) <= 0 and side(c, d, a) * side(c, d, b) <= 0

def layout(keys):
    """Every quest hangs on the last one it needs, one column further right, so those lines never cross.
    Any other line is drawn only where it is short and in nobody's way; the book shows the rest while the mouse is on the quest.
    Returns the places and the pairs (quest, needed quest) whose line is always drawn."""
    parents = {k: [a for a in needed(k) if a in keys] for k in keys}
    def depth(key):
        return 1 + max((depth(a) for a in parents[key]), default=-1)
    trunk, branches = {}, {k: [] for k in keys}
    for key in keys:
        if parents[key]:
            trunk[key] = max(parents[key], key=lambda a: (depth(a), not branches[a], quests[a]['main']))
            branches[trunk[key]].append(key)
    links = [(k, a) for k in keys for a in parents[k]]
    followed = {a for _, a in links}
    lonely = [k for k in keys if not parents[k] and k not in followed]
    roots = [k for k in keys if not parents[k] and k in followed]
    # A quest that only starts something further on stands right below it.
    below = {k: [] for k in keys}
    for root in [r for r in roots if not branches[r]]:
        below[next(k for k, a in links if a == root)].append(root)
        roots.remove(root)
    order = {None: roots, **branches}

    def place():
        spots, free = {}, {}
        def put(key, column):
            """Puts the branch with its first quest as high as it goes; returns its rows as {column: (top, bottom)}."""
            rows, mine = {}, []
            for n, child in enumerate(order[key]):
                branch = put(child, column + 1)
                # Half a row more keeps a branch apart from its neighbours; single quests stand close together.
                gap = 1.5 if n and (order[child] or order[order[key][n - 1]]) else 1
                down = max((rows[c][1] + gap - branch[c][0] for c in branch if c in rows), default=0)
                move(child, down)
                mine.append(spots[child][1])
                for c, (top, bottom) in branch.items():
                    rows[c] = (rows[c][0] if c in rows else top + down, bottom + down)
            spots[key] = (column, (mine[0] + mine[-1]) / 2 if mine else 0.0)
            for n, start in enumerate(below[key], 1):
                spots[start] = (column, spots[key][1] + n)
            rows[column] = (spots[key][1], spots[key][1] + len(below[key]))
            return rows
        def move(key, down):
            spots[key] = (spots[key][0], spots[key][1] + down)
            for other in order[key] + below[key]:
                move(other, down)
        for root in order[None]:
            rows = put(root, 0)
            move(root, down := max(free.get(c, 0) - top for c, (top, _) in rows.items()))
            free.update({c: bottom + down + 1.5 for c, (_, bottom) in rows.items()})
        return spots

    def price(spots):
        height = max((y for _, y in spots.values()), default=0)
        return 3 * height + sum(abs(spots[k][1] - spots[a][1]) + 0.5 * (spots[k][0] - spots[a][0]) for k, a in links)

    # Try other orders of the branches and keep what brings quests that belong together closer.
    luck, spots = random.Random(1), place()
    best, shuffled = price(spots), [k for k in order if len(order[k]) > 1]
    for _ in range(4000 if shuffled else 0):
        group = order[luck.choice(shuffled)]
        before = group[:]
        group.insert(luck.randrange(len(group)), group.pop(luck.randrange(len(group))))
        tried = place()
        if price(tried) <= best:
            spots, best = tried, price(tried)
        else:
            group[:] = before

    drawn = [(k, trunk[k]) for k in trunk] + [(k, start) for k in keys for start in below[k][:1]]
    def length(link):
        return math.dist(spots[link[0]], spots[link[1]])
    for link in sorted((l for l in links if l not in drawn), key=length):
        a, b = spots[link[0]], spots[link[1]]
        blocked = any(crosses(a, b, spots[c], spots[d]) for c, d in drawn) or any(
            crosses(a, b, (x, y - 0.4), (x, y + 0.4)) for k, (x, y) in spots.items() if k not in link)
        if length(link) <= 2.5 and not blocked:
            drawn.append(link)

    bottom = max((y for _, y in spots.values()), default=-1.5)
    for n, key in enumerate(lonely):
        spots[key] = (n % 6, bottom + 1.5 + n // 6)
    return {k: (x * 60, round(y * 40)) for k, (x, y) in spots.items()}, set(drawn)

exec(open(os.path.join(HERE, 'quests.py')).read())
for key in quests:
    ids.setdefault(key, max(ids.values()) + 1)
json.dump(ids, open(IDS, 'w'), indent=0)
places, drawn = {}, set()
for part in lines:
    spots, links = layout(part['quests'])
    places.update(spots)
    drawn |= links

def entry(key, quest):
    if quest['items']:
        task = {"taskID:8": "bq_standard:retrieval", "index:3": 0, "partialMatch:1": 1, "ignoreNBT:1": 1, "consume:1": 0,
                "groupDetect:1": 0, "autoConsume:1": 0, "requiredItems:9": stacks(quest['items'])}
    else:
        task = {"taskID:8": "bq_standard:checkbox", "index:3": 0}
    rewards = {"0:10": {"rewardID:8": "bq_standard:item", "index:3": 0, "rewards:9": stacks(quest['reward'])}} if quest['reward'] else {}
    return {"questID:3": ids[key], "preRequisites:11": [ids[a] for a in needed(key)],
            "preRequisiteTypes:7": [0 if (key, a) in drawn else 1 for a in needed(key)],  # 1: a line only under the mouse
            "properties:10": {"betterquesting:10": {"name:8": quest['name'], "desc:8": quest['desc'], "icon:10": stack(quest['icon']),
                "ismain:1": int(quest['main']), "visibility:8": "ALWAYS", "autoclaim:1": 0, "questlogic:8": "AND", "tasklogic:8": "AND",
                "lockedprogress:1": 0}},
            "tasks:9": {"0:10": task}, "rewards:9": rewards}

def chapter(number, chapter):
    def button(key):
        size = 36 if quests[key]['main'] else 24
        x, y = places[key]
        return {"id:3": ids[key], "x:3": x - size // 2, "y:3": y - size // 2, "sizeX:3": size, "sizeY:3": size}
    placed = {f"{n}:10": button(k) for n, k in enumerate(chapter['quests'])}
    return {"lineID:3": number, "order:3": number, "quests:9": placed,
            "properties:10": {"betterquesting:10": {"name:8": chapter['name'], "desc:8": chapter['desc'], "icon:10": stack(chapter['icon']), "visibility:8": "NORMAL"}}}

book = {"format:8": "2.1.0",
        "questSettings:10": {"betterquesting:10": {"pack_name:8": "", "pack_version:3": VERSION, "editmode:1": 0, "hardcore:1": 0, "party_enable:1": 1}},
        "questDatabase:9": {f"{n}:10": entry(k, v) for n, (k, v) in enumerate(quests.items())},
        "questLines:9": {f"{n}:10": chapter(n, c) for n, c in enumerate(lines)}}
json.dump(book, open(BOOK, 'w'), indent=2, ensure_ascii=True)
print(len(quests), 'quests in', len(lines), 'chapters,', len(drawn), 'lines drawn')
