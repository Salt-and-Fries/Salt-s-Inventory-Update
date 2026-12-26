# Aspen workbench, chest boat, signs and copper anvil

The `inherited` profiles exercise Oh The Biomes We've Gone (BWG) on
all six published SIU targets. Everything is Copper accompanies BWG
on Forge 1.20.1 and NeoForge 1.21.1. The latter uses ATM10's exact
provider, library and JEI files. The profiles launch small instances
with the same files for each original and desktop comparison.

| Minecraft | Loader | BWG release | Everything is Copper release |
| --- | --- | --- | --- |
| 1.20.1 | Forge | [1.8.3](https://www.curseforge.com/minecraft/mc-mods/oh-the-biomes-weve-gone/files/9875258) | [1.20.1-2.3.4](https://www.curseforge.com/minecraft/mc-mods/everythingcopper/files/5043529) |
| 1.20.1 | Fabric | [1.8.3](https://www.curseforge.com/minecraft/mc-mods/oh-the-biomes-weve-gone/files/9875252) | No matching file |
| 1.21.1 | NeoForge | [2.6.4](https://www.curseforge.com/minecraft/mc-mods/oh-the-biomes-weve-gone/files/9839882) | [1.21.1-2.4.5](https://www.curseforge.com/minecraft/mc-mods/everythingcopper/files/6958511) |
| 1.21.1 | Fabric | [2.6.4](https://www.curseforge.com/minecraft/mc-mods/oh-the-biomes-weve-gone/files/9839877) | No matching file |
| 1.21.11 | NeoForge | [4.4.3](https://www.curseforge.com/minecraft/mc-mods/oh-the-biomes-weve-gone/files/9871071) | No matching file |
| 1.21.11 | Fabric | [4.4.3](https://www.curseforge.com/minecraft/mc-mods/oh-the-biomes-weve-gone/files/9871063) | No matching file |

## Which component owns each action

The workbench and anvil both use vanilla menu IDs. The server uses
the mod's subclass. The probes check the server class and validity
after a real block use. A standard crafting table or iron anvil would
show similar screens while missing the mod-specific behavior.

* BWG's `BWGCraftingTable` creates a `WorkBenchContainer`. Its validity
  check accepts the source wood block. The player moves one oak log
  from inventory to the crafting grid, then takes four planks.
* `CopperAnvilMenu` keeps the publisher's experience cost and wear
  handling. The profile places a sword, types into the name field,
  takes the renamed sword and checks that the player spent one level.
  In both cases the result goes back to the original player slot.
  No stacks may remain in the input, output or cursor.
* BWG 1.8.3 and 2.6.4 use a `BWGChestBoatEntity` with an Aspen variant.
  BWG 4.4.3 registers an Aspen type and item on the vanilla chest boat.
  The same player first crouches to store seven emeralds, then boards
  the boat to retrieve eleven diamonds. The desktop uses quick transfer.
  Reopening checks the boat's actual inventory and the player's totals.
* Standing and hanging Aspen signs keep their original editors. A
  right-click opens the matching editor with no desktop container.
  After entering `Aspen`, closing must save the text on one face and
  leave the other blank on the server.
* The weathering station interacts with items in the world. Its GUI
  asset alone does not indicate a menu. The mod supplies a separate
  `everythingcopper:weathering` JEI category. Looking up exposed copper
  must yield the copper block transformation and preserve its input,
  output and water slots. The desktop recipe browser must leave the
  inventory visible and return the unchanged sample.

These checks cover a representative wood and a fresh copper anvil.
They do not depend on a random wear event, every oxidation stage,
every wood species or a pre-existing saved world.

## Hosted comparisons

The first paired checks at `60e4180ce` used BWG and Copper without
JEI on [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51911519266)
and BWG on [Fabric 1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51911533029).
The [NeoForge original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51911522536)
and desktop both show the edited sword name and a cost of one level.
The desktop moves the price above the slots and gives the player a
separate inventory window. Both mounted views keep the Aspen boat
title and the same two occupied corners of its 9 × 3 grid. The
[Fabric original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51911536454)
and desktop show the log in the upper left with four planks ready.
The desktop places the recipe book next to the result. Those runs
predate the separate sign and weathering probes.

The [Forge reference launch](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51911529646)
stopped before entering the world. BWG, CorgiLib and Oh The Trees
You'll Grow ship SRG method names in their mixin annotations without
refmaps. Their class references had already been remapped for the
named Forge development runtime, leaving the annotation selectors
pointing to the wrong namespace. The hosted Forge remapper now
uses the exact three archive hashes to translate 20 constants in
ten classes. Every edit must round-trip to the original bytes. The
normal installed game uses the original published files.

At `8724b3fb5` the [1.21.1 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912217308)
passed 100 checks with 12 frames. The [1.21.11 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912223994)
passed 69 with nine frames. The water, fresh copper and exposed
copper appear in the same order and spacing as the upstream JEI
page, with the player's inventory clear of the browser's left rail.
The standing and hanging editors keep the peach-colored Aspen wood,
the original post or chains and the text centered on the board.
Both sign saves reached the server.

The [1.21.1 reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912220609)
and [1.21.11 reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912227722)
reached the standing editor but missed the hanging sign. Those
reference probes had mounted the boat first. Dismounting moved
the player's eyes directly above the sign, where its ceiling support
blocked the click. Both launchers now approach the sign from the
same distance and mount the boat last.

## Completed comparisons

The last two original NeoForge profiles ran at `cb2016e42`. The
remaining four originals ran at `dd735624c`. Desktop runs used
`8724b3fb5` on NeoForge and `2f2b7deef` on Forge and Fabric.

| Target | Original | Desktop | Desktop passes / captures |
| --- | --- | --- | --- |
| 1.20.1 Forge | [51913373631](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51913373631) | [51912453526](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912453526) | 100 / 12 |
| 1.20.1 Fabric | [51913378894](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51913378894) | [51912460293](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912460293) | 69 / 9 |
| 1.21.1 NeoForge | [51912818277](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912818277) | [51912217308](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912217308) | 100 / 12 |
| 1.21.1 Fabric | [51913383035](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51913383035) | [51912468320](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912468320) | 69 / 9 |
| 1.21.11 NeoForge | [51912822958](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912822958) | [51912223994](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912223994) | 69 / 9 |
| 1.21.11 Fabric | [51913387092](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51913387092) | [51912475543](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912475543) | 69 / 9 |

The six pairs show the same Aspen sign background, text and post
or chain in both editors. The crafting window keeps the log in the
top left and the four planks beside the result arrow. The recipe
button sits beside the output on the desktop. The 1.20.1 boats use
the shorter “Boat with Chest” title in both captures. Later versions
include “Aspen”. In each pair the top-left diamonds move to the
player inventory and the bottom-right emeralds remain in the boat.
Both anvil releases preserve the name, the single-level price and the
three slots. Each JEI page shows water, copper and exposed copper
from left to right. The shorter desktop page clears the inventory,
including the category tabs on the left.
