"""Writes the pack's quest book from quests.py: python3 quests/build.py

ids.json keeps the number of every quest. Players' progress hangs on those numbers, so an entry there never changes.
Raise VERSION with every change that should reach worlds that already exist."""
import functools, json, math, os, random
from multiprocessing import get_context

VERSION = 16
HERE = os.path.dirname(os.path.abspath(__file__))
BOOK = os.path.join(HERE, '../instance/.minecraft/config/betterquesting/DefaultQuests.json')
IDS = os.path.join(HERE, 'ids.json')
ids = json.load(open(IDS))
lines, quests = [], {}

def stack(item, count=1, tag=None):
    mod, name, meta = (item.split(':') + ['0'])[:3]
    out = {"id:8": mod + ':' + name, "Count:3": count, "Damage:2": int(meta), "OreDict:8": ""}
    if tag:
        out["tag:10"] = {k + ':8': v for k, v in tag.items()}
    return out

def stacks(items):
    return {f"{n}:10": stack(*(i if isinstance(i, tuple) else (i,))) for n, i in enumerate(items)}

def line(name, desc, icon):
    lines.append(dict(name=name, desc=desc, icon=icon, quests=[]))

def q(key, name, desc, items=None, after=(), reward=None, main=False, icon=None):
    """items and reward: a list of 'mod:name:meta' or ('mod:name:meta', count) or with a tag of texts after that. Without items the player ticks it off."""
    assert key not in quests, key
    first = icon or (items[0] if isinstance(items[0], str) else items[0][0])
    quests[key] = dict(name=name, desc=desc, items=items, after=after, reward=reward, main=main, icon=first)
    lines[-1]['quests'].append(key)

def needed(key):
    """The quests this one follows directly, without those that one of the others already asks for."""
    def before(k):
        return set(quests[k]['after']).union(*(before(a) for a in quests[k]['after']))
    return [a for a in quests[key]['after'] if not any(a in before(b) for b in quests[key]['after'])]

# One place of the grid, how much wider than high a chapter is, as the screen is, and how much of the grid is taken.
CELL, SCREEN, TAKEN = 44, 2, 0.8
ICON, MAIN_ICON = 28, 36

@functools.lru_cache(None)
def crosses(a, b, c, d):
    """Whether the line from a to b runs through the line from c to d. Lines that share an end do not."""
    def side(p, q, r):
        return (q[0] - p[0]) * (r[1] - p[1]) - (q[1] - p[1]) * (r[0] - p[0])
    return not {a, b} & {c, d} and side(a, b, c) * side(a, b, d) <= 0 and side(c, d, a) * side(c, d, b) <= 0

@functools.lru_cache(None)
def under(a, b):
    """The places of the grid that a line from a to b runs over."""
    way, long = (b[0] - a[0], b[1] - a[1]), math.dist(a, b)
    return frozenset((x, y) for x in range(min(a[0], b[0]), max(a[0], b[0]) + 1) for y in range(min(a[1], b[1]), max(a[1], b[1]) + 1)
                     if (x, y) not in (a, b) and abs(way[0] * (y - a[1]) - way[1] * (x - a[0])) / long < 0.45)

@functools.lru_cache(None)
def pull(a, b):
    """What it costs that quest b, which follows a, stands where it does: beside it is best, to the left of it is bad."""
    return math.dist(a, b) ** 1.6 + 2.5 * max(0, a[0] - b[0])

def layout(keys, seed):
    """Puts a chapter on a grid in the shape of the screen, so that quests that belong together stand together and the
    story runs from left to right. It starts with the order of the story, moves single quests or swaps two, and keeps what is better.
    Returns how good it is, the places and the pairs (quest, needed quest) whose line is always drawn; the book shows the others under the mouse."""
    links = [(k, a) for k in keys for a in needed(k) if a in keys]
    touching = {k: [l for l in links if k in l] for k in keys}
    def depth(key):
        return 1 + max((depth(a) for k, a in touching[key] if k == key), default=-1)
    # What a quest follows last is what it stands beside; the others it needs count for less.
    weight = {l: 0.2 for l in links}
    for key in keys:
        before = [l for l in links if l[0] == key]
        if before:
            weight[max(before, key=lambda l: (depth(l[1]), -len(touching[l[1]])))] = 1
    wide = max(2, round(math.sqrt(len(keys) / TAKEN * SCREEN)))
    high = max(1, math.ceil(len(keys) / TAKEN / wide))
    if not links:
        high = math.ceil(len(keys) / wide)
    grid = [(x, y) for x in range(wide) for y in range(high)]
    if not links:
        grid.sort(key=lambda c: (c[1], c[0]))
        return 0, {k: (x * CELL, y * CELL) for k, (x, y) in zip(keys, grid)}, set()
    spots = dict(zip(sorted(keys, key=depth), grid))
    taken = {c: k for k, c in spots.items()}
    centre, middle = (wide - 1) / 2, (high - 1) / 2

    def price(moved):
        """What the quests in question and their lines cost where they stand."""
        near = list(dict.fromkeys(l for k in moved for l in touching[k]))
        cost = 0.0
        for l in near:
            a, b = spots[l[1]], spots[l[0]]
            heavy = weight[l]
            cost += heavy * pull(a, b)
            for m in links:
                if m is not l and crosses(a, b, spots[m[1]], spots[m[0]]):
                    cost += (1.5 if m in near else 3) * heavy * weight[m]
            cost += 4 * heavy * sum(c in taken for c in under(a, b))
        for k in moved:
            here = spots[k]
            cost += sum(4 * weight[l] for l in links if l not in near and here in under(spots[l[1]], spots[l[0]]))
            # Everything keeps to the middle, so that nothing stands alone at the edge.
            cost += 0.12 * math.hypot((here[0] - centre) / SCREEN, here[1] - middle) ** 2
        return cost

    luck, tries = random.Random(seed), 1500 * len(keys)
    best, cost, least = dict(spots), 0.0, 0.0
    for n in range(tries):
        heat = 4 * (0.01 / 4) ** (n / tries)
        key = luck.choice(keys)
        if touching[key] and luck.random() < 0.6:
            # Next to one of the quests it is joined to.
            other = spots[luck.choice([o for l in touching[key] for o in l if o != key])]
            goal = other[0] + luck.randint(-1, 1), other[1] + luck.randint(-1, 1)
        else:
            goal = luck.choice(grid)
        here = spots[key]
        if goal == here or not (0 <= goal[0] < wide and 0 <= goal[1] < high):
            continue
        partner = taken.get(goal)
        moved = [key] + ([partner] if partner else [])
        def swap(to, back):
            del taken[spots[key]]
            spots[key], taken[to] = to, key
            if partner:
                spots[partner], taken[back] = back, partner
        before = price(moved)
        swap(goal, here)
        change = price(moved) - before
        if change <= 0 or luck.random() < math.exp(-change / heat):
            cost += change
            if cost < least - 1e-9:
                least, best = cost, dict(spots)
        else:
            swap(here, goal)
            if partner:
                taken[goal] = partner
    spots = best
    left, up = min(x for x, _ in spots.values()), min(y for _, y in spots.values())
    drawn = []
    for k, a in sorted(links, key=lambda l: (-weight[l], math.dist(spots[l[0]], spots[l[1]]))):
        line = spots[a], spots[k]
        if math.dist(*line) < 5 and not under(*line) & set(spots.values()) and not any(crosses(*line, spots[c], spots[d]) for c, d in drawn):
            drawn.append((k, a))
    return least, {k: ((x - left) * CELL, (y - up) * CELL) for k, (x, y) in spots.items()}, set(drawn)

exec(open(os.path.join(HERE, 'quests.py')).read())
for key in quests:
    ids.setdefault(key, max(ids.values()) + 1)
json.dump(ids, open(IDS, 'w'), indent=0)
places, drawn = {}, set()
with get_context('fork').Pool(8) as pool:
    # Three tries for each chapter, and the best one counts. The big chapters take longest and go first.
    waiting = {n: [pool.apply_async(layout, [lines[n]['quests'], seed]) for seed in range(3)] for n in sorted(range(len(lines)), key=lambda n: -len(lines[n]['quests']))}
    chapters = [min((job.get() for job in waiting[n]), key=lambda found: found[0])[1:] for n in range(len(lines))]
for spots, links in chapters:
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
        size = MAIN_ICON if quests[key]['main'] else ICON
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
