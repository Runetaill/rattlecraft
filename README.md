# Rattlecraft

Proofs about Minecraft 1.8.9 parkour that a machine has checked, written for [Rattle](https://github.com/anthropics/rattle) and its proof checker AnTT.

## What is proved

**`five_blocks`** ([src/FiveBlocks.antt](src/FiveBlocks.antt)): with nothing overhead, no input gets a player over a flat gap of 5 blocks, whatever the run-up. It covers every combination of W, A, S, D, jump, sneak and sprint, every yaw a float can hold, in every tick, and every shape of floor on one level.

**`four_blocks`** ([src/FourBlocks.antt](src/FourBlocks.antt)): a gap of 4 blocks can be crossed. The checker plays 17 ticks of W and sprint with one jump, from a player who stands still, and the player lands on the far side.

**`five_down`** ([src/FiveDown.antt](src/FiveDown.antt)): with the landing one block lower, a gap of 5 blocks can be crossed. The checker plays 26 ticks: from standing still with the middle of the player 2.44 blocks before the edge, two sprint jumps in a row, each with W and sprint in the jump tick and W, A and a turn of 45 degrees in the air.

**`six_down`** ([src/SixDown.antt](src/SixDown.antt)): with the landing one block lower, no input gets a player over a gap of 6 blocks, whatever the run-up.

**`five_roofed`** ([src/FiveRoofed.antt](src/FiveRoofed.antt)): with a ceiling over the run-up that leaves 2 blocks of air, a flat gap of 5 blocks can be crossed. The checker plays 21 ticks: from standing still with the middle of the player 2.56 blocks before the edge, four sprint jumps in a row, each with W and sprint in the jump tick and W, A and a turn of 45 degrees in the air. The ceiling ends the first three jumps early, so the push of a sprint jump comes four times within a few ticks.

**`six_roofed`** ([src/SixRoofed.antt](src/SixRoofed.antt)): no input gets a player over a flat gap of 6 blocks, whatever the run-up and whatever the ceiling, as long as it leaves at least 2 blocks of air.

### Exact conditions of `five_blocks`, `six_down` and `six_roofed`

- In `five_blocks` the floor is any set of full blocks on one level, none of them in the 5 columns of the gap. In `six_down` the near side is any set of full blocks on one level and the far side any set of full blocks one level lower, with none in the 6 columns of the gap, and none on the lower level before it. In `six_roofed` the floor is any set of full blocks on one level with none in the 6 columns of the gap, and any set of full blocks may hang above it, over the run-up, the gap and the far side, at any height that leaves at least 2 blocks of air above the floor. There are no other blocks: no walls, no other steps, and a ceiling only in `six_roofed`. With a ceiling the claim of `five_blocks` is wrong, as `five_roofed` shows.
- All blocks are as slippery as stone. There is no ice, slime, soul sand, water, ladder, web, potion effect, knockback or piston.
- The player starts at rest on the near side, at most 8,388,608 blocks from the gap, with a normal hitbox. In `six_roofed` the top of the hitbox is at most 1.80001 blocks above the floor.
- The run lasts at most 4,194,304 ticks, about 58 hours. 1.8.9 rounds both ends of the hitbox on their own in every tick, so a hitbox can get wider over time, and the proof has to limit how much.
- "Crossed" means: on the ground, with the front of the hitbox at or past the edge of the far side.

## What you have to trust

- **The model of the game.** [src/Game/Tick.antt](src/Game/Tick.antt) is written by hand. It is compared bit for bit with the movement model of [ParkourCalculatorMod](https://github.com/Runetaill/ParkourCalculatorMod) on random floors, keys and yaws; four of these comparisons are in [src/Replay](src/Replay) and run with every check.
- **How close that model is to the game.** The tick also replays 80 recordings from the 1.8.9 client, 3,834 ticks, and every position, speed, ground, wall and sprint flag is the same to the last bit. The recordings are the test captures of ParkourCalculatorMod: the game's own `EntityPlayer` moves in them, the keys and the sprint rules come from the mod. What they do not show:
  - The captures hold no blocks. Floors, walls and ceilings are rebuilt from where the player stood or was stopped, so the recordings test the movement on these blocks, not which blocks were there.
  - None of these ticks has the player sneaking. That part is only compared with the mod's model.
  - Ticks with potions, teleports, ladders, slabs, trapdoors or unloaded chunks are outside the model. A recording ends before the first one, and a capture with fewer than eight ticks before it is left out.
  - In five captures the last digit of x or z differs from some tick on. The mod versions that made them built the hitbox anew from the position when they resumed a simulation, the game does not. With such rebuilds put in, the model gives every recorded digit to the end. Four of these recordings end before the first difference, the fifth is left out because it differs after three ticks.
- **The sine table.** [src/Game/SineTable.antt](src/Game/SineTable.antt) holds the 65,536 values that Java computes for the game.
- **Sneaking at an edge.** The game pulls a sneaking player back in a loop without a limit. The model stops after 1,000 rounds of 0.05 blocks.
- **The checker**: AnTT, with its built-in arithmetic on whole numbers. No axioms are added here.

## Check it

This needs x86-64 Linux, git, a C compiler and [rustup](https://rustup.rs). The checker takes about 15 minutes and 9 GiB of memory to build once, the check itself a few seconds.

```bash
./setup.sh
./check.sh
```

The check is passed when it ends with exit status 0 and `0 not` admitted.

## Where to find what

| Path | Content |
| --- | --- |
| `src/Game` | the movement tick: keys, sprint, jump, collisions, step up, sneaking |
| `src/Replay/Big0` to `Big3` | ticks of the mod's model that the tick has to match |
| `src/Replay/Game0` to `Game3` | ticks recorded in the 1.8.9 client that the tick has to match |
| `src/Proofs/Units`, `Sizes`, `Signs` | bounds that rounding never passes, in steps of 1/65536 block |
| `src/Proofs/Table`, `Turn`, `Push` | the most that keys, yaw and a sprint jump add to the speed |
| `src/Proofs/Blocks`, `Ways` | how one level of blocks stops a move, with the step up at an edge |
| `src/Proofs/Body` | how far and how wide a hitbox gets |
| `src/Proofs/Course` | the exact heights of a jump, and the farthest and fastest a player can be in each tick |
| `src/Proofs/Phase`, `Steps`, `Falling`, `Jump` | a player always stands on the near side, is at one tick of a jump, or has fallen; every tick keeps it that way |
| `src/Proofs/Drop`, `Beyond` | the floor with a lower far side, and why that side stops nothing until the front of the hitbox reaches it |
| `src/Proofs/Sink`, `Edge` | the fall past the edge, height by height, joined with the phases above |
| `src/Proofs/Roof`, `Each` | the floor with blocks overhead |
| `src/Proofs/Exact` | heights that a landing restores to the last bit, although a ceiling can stop a jump anywhere |
| `src/Proofs/Lids`, `Climb` | how a floor and a ceiling stop a move up, down and sideways, with the step up at an edge |
| `src/Proofs/Cover`, `Shelter` | the farthest and fastest a player can be in each tick of a jump that a ceiling may cut short, and the proof that every tick keeps it that way |
| `tools` | writes the sine table and the ticks of the mod's model from its Java classes, finds the jumps of `four_blocks`, `five_down` and `five_roofed`, and turns the mod's captures into replays (`captures.py`, the captures and their last ticks are listed in `captures.txt`) |

## How the proofs work

The heights of a jump are always the same few floats, so the checker computes them. The sideways speed depends on the keys and the yaw, so it is only bounded: a player who has just landed moves at most 19080/65536 blocks per tick, and from there every tick of the next jump adds at most a known push. Added up over a whole jump, the front of the hitbox stays short of 5 blocks, and the landing speed is back under the same bound. So more jumps in the run-up do not help.

With a lower landing, everything up to the edge stays the same: as long as the front of the hitbox is short of 6 blocks, the far side stops nothing, so the proof for one level still holds there. A player who misses the near side then falls through at most four more known heights before the feet are below the top of the lower blocks. In that time the front gets no farther than 5.63 blocks. Below that top a player can only fall.

With a ceiling, a jump can end after any number of ticks, so the heights are no longer a fixed list. The proof uses the free jump as an upper limit instead: a ceiling only makes a jump lower and a landing earlier. That allows more jumps in a row, so a player lands faster than on open ground, and the bound for the front of the hitbox at the last landing grows to 5.81 blocks. It is still short of 6. The farthest landing that `tools/Ceiling.java` finds has the front at 5.58 blocks.
