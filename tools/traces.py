"""Writes an AnTT module that replays recorded ticks on the model, from the lines of tools/Trace.java."""
import sys

name = sys.argv[1]
cases, case = [], None
for line in sys.stdin:
    kind, *rest = line.split()
    if kind == "CASE":
        case = {"blocks": [], "ticks": []}
        cases.append(case)
    elif kind == "B":
        case["blocks"].append([int(v) for v in rest])
    elif kind == "S":
        case["start"] = [int(v) for v in rest]
    else:
        case["ticks"].append([int(v) for v in rest])

z = lambda v: f"pos {v}" if v >= 0 else f"negsuc {-v - 1}"
listed = lambda items: "".join(f"\n    {i} ∷" for i in items) + "\n    []"
out = [f"""-- Ticks that the mod's own movement model played, replayed here bit for bit. Written by `tools/traces.py`.

from Rattlecraft.Game.SineTable use sines
from Rattlecraft.Game.Tick use Player
from Rattlecraft.Game.World use World
from Rattlecraft.Replay.Compare use Row, agree, block, row, standing
from RattleIntegers.Integer use negsuc, pos
from std.Bool use true
from std.List use List, [], ◌∷◌
from std.Path use refl, ◌≡◌
"""]
for n, c in enumerate(cases):
    x0, y0, z0, x1, y1, z1 = c["start"][:6]
    out.append(f"""
world-{n} : World
world-{n} ={listed(f"block ({z(x)}) ({z(y)}) ({z(w)})" for x, y, w in c["blocks"])}

rows-{n} : List Row
rows-{n} ={listed("row " + " ".join(map(str, t)) for t in c["ticks"])}

replay-{n} : agree sines world-{n} (standing {x0} {y0} {z0} {x1} {y1} {z1}) rows-{n} ≡ true
unfolding world-{n} rows-{n} sines Rattlecraft.Game.SineTable.rows
replay-{n} = refl
""")
sys.stdout.write("".join(out))
