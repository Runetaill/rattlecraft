import glob
import json
import math
import struct
import sys

root, *names = sys.argv[1:]
bits = lambda v: struct.unpack("<Q", struct.pack("<d", v))[0]
bits32 = lambda v: struct.unpack("<I", struct.pack("<f", v))[0]
single = lambda v: struct.unpack("<f", struct.pack("<f", v))[0]
whole = lambda v: f"pos {v}" if v >= 0 else f"negsuc {-v - 1}"
listed = lambda items: "".join(f"\n    {i} ∷" for i in items) + "\n    []"
held = {"W": 1, "S": 2, "A": 4, "D": 8, "JUMP": 16, "SNEAK": 32, "SPRINT": 64}
half = single(0.3)


tall = single(1.8)
rest = -0.0784000015258789


def cells(low, high):
    return range(math.floor(low + 1e-9), math.ceil(high - 1e-9))


def box(tick):
    x, y, z = tick["pos"]
    return (x - half, x + half), (y, y + tall), (z - half, z + half)


def whole_number(v):
    return abs(v - round(v)) < 1e-9


def filled(xs, ys, zs):
    return {(a, b, c) for a in xs for b in ys for c in zs}


def under(tick):
    xs, ys, zs = box(tick)
    return filled(cells(*xs), [round(ys[0]) - 1], cells(*zs))


def head_stopped(row, before, after):
    rises = before["vel"][1] >= 0.005 or (before["onGround"] and "JUMP" in row["keys"])
    return rises and not after["onGround"] and after["vel"][1] == rest


def sides(before, after):
    xs, ys, zs = box(after)
    past = box(before)[2]
    body = cells(*ys)
    found = []
    if after["vel"][0] == 0:
        found += [filled([round(xs[0]) - 1], body, cells(*past))] if whole_number(xs[0]) else []
        found += [filled([round(xs[1])], body, cells(*past))] if whole_number(xs[1]) else []
    if after["vel"][2] == 0:
        found += [filled(cells(*xs), body, [round(zs[0]) - 1])] if whole_number(zs[0]) else []
        found += [filled(cells(*xs), body, [round(zs[1])])] if whole_number(zs[1]) else []
    return found


def usable(row, before, after):
    if any(row.get(k) for k in ("speedAmplifier", "jumpBoostAmplifier", "slownessAmplifier", "teleport")):
        return False
    if after["softCollision"] or "sprinting" not in before or "sprinting" not in after:
        return False
    if head_stopped(row, before, after) and not whole_number(after["pos"][1] + tall):
        return False
    if after["wallCollision"] and not sides(before, after):
        return False
    return not any(t["onGround"] and not whole_number(t["pos"][1]) for t in (before, after))


def convert(path, most):
    save = json.load(open(path))
    ticks, rows = save["debug"], save["rows"]
    count = 0
    while count < min(len(rows), most) and usable(rows[count], ticks[count], ticks[count + 1]):
        count += 1
    seen = ticks[: count + 1]
    blocks, free = set(), set()
    for tick in seen:
        free |= filled(*(cells(*side) for side in box(tick)))
        if tick["onGround"]:
            blocks |= under(tick)
    for before, after, row in zip(seen, seen[1:], rows):
        if before["onGround"] and not after["onGround"] and "JUMP" not in row["keys"]:
            free |= under({"pos": [after["pos"][0], before["pos"][1], after["pos"][2]]})
        if head_stopped(row, before, after):
            xs, ys, zs = box(before)
            blocks |= filled(cells(*xs), [round(after["pos"][1] + tall)], cells(*zs))
        if after["wallCollision"]:
            for side in sides(before, after):
                blocks |= side
    return seen, rows[:count], sorted(blocks - free)


out = ["""from Rattlecraft.Game.SineTable use sines
from Rattlecraft.Game.World use World
from Rattlecraft.Replay.Compare use Seen, block, follows, seen, starts
from RattleIntegers.Integer use negsuc, pos
from std.Bool use false, true
from std.List use List, [], ◌∷◌
from std.Path use refl, ◌≡◌
"""]
total = 0
for n, name in enumerate(names):
    file, _, most = name.partition(":")
    seen, rows, floor = convert(f"{root}/{file}", int(most or 10**9))
    total += len(rows)
    lines = []
    for row, tick in zip(rows, seen[1:]):
        keys = sum(held[k] for k in row["keys"] if k in held)
        flags = tick["onGround"] + 2 * tick["wallCollision"] + 4 * tick["sprinting"]
        numbers = [bits(v) for v in tick["pos"] + tick["vel"]]
        lines.append("seen " + " ".join(map(str, [keys, bits32(tick["yaw"]), *numbers, flags])))
    first = seen[0]
    start = " ".join(str(bits(v)) for v in first["pos"] + first["vel"])
    title = f"tas-{n}"
    out.append(f"""
floor-{n} : World
floor-{n} ={listed("block " + " ".join(f"({whole(v)})" for v in b) for b in floor)}

{title} : List Seen
{title} ={listed(lines)}

{title}-agrees : follows sines floor-{n} (starts {start} {"true" if first["onGround"] else "false"} {"true" if first["sprinting"] else "false"}) {title} ≡ true
unfolding floor-{n} {title} sines Rattlecraft.Game.SineTable.rows
{title}-agrees = refl
""")
print("".join(out), end="")
print(f"{len(names)} recordings, {total} ticks", file=sys.stderr)
