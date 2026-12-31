"""Writes src/Game/SineTable.antt from the 65536 bit patterns on standard input."""
import sys

bits = [int(line) for line in sys.stdin]
assert len(bits) == 65536
out = ["""-- The table of sines that Minecraft 1.8.9 fills with `(float) Math.sin(i * Math.PI * 2.0 / 65536.0)`.
-- Written by `tools/table.py`. Each number holds 256 floats of 32 bits, the first in its lowest digits.

from Prim.Native.Nat use ℕ, ◌%◌, ◌*◌, ◌/◌, ◌^◌
from RattleIeee.Float use Float
from Rattlecraft.Game.Java use f32
from native.List use get_or
from std.List use List, [], ◌∷◌

pub word : ℕ → ℕ → ℕ
word row i = row / 2 ^ (32 * i) % 2 ^ 32

unfoldable pub rows : List ℕ
rows =
"""]
for r in range(256):
    n = sum(bits[r * 256 + i] << (32 * i) for i in range(256))
    out.append(f"    {hex(n)} ∷\n")
out.append("""    []

unfoldable pub sines : ℕ → Float
unfolding word
sines i = f32 (word (get_or rows (i / 256) 0) (i % 256))
""")
sys.stdout.write("".join(out))
