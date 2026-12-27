# Nature's Compass and Explorer's Compass

Both items open the publisher's own top-level selector. Neither opens
an inventory menu. SIU leaves the screen, permissions, search packets,
worker and location overlay with their publisher. A second selector or
an inventory-slot adapter would create competing input owners.

## Original and desktop control

The [shared route](../../functional-tests/src/main/java/org/siu/fixture/Compasses.java)
uses the real held item in survival and opens it through the multiplayer
game mode. Its disposable flat world has seed 424242 and permits
structure generation. With this option off, Explorer's Compass on
1.21.1 initializes `RandomSpreadSearchWorker.finished` to true. The
[world options](../../functional-tests/src/main/java/org/siu/fixture/HostedWorld.java)
leave the previous seed and generation settings intact for all other
fixtures.

Both pairs below ran at `d937a1d70` without the Architectury observer.
The file IDs are the exact pack releases. Each desktop passed 66 checks
and captured 22 frames.

| NeoForge | Nature's file | Explorer's file | Original | SIU |
|---|---|---|---|---|
| 1.21.1 | 7892954 | 7892943 | [52073483782](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073483782) | [52073480486](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073480486) |
| 26.1.2 | 7808597 | 7808575 | [52073490340](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073490340) | [52073487155](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073487155) |

For either item, compare the matching `compass-biome-` and
`compass-structure-` frames. Sorting changes the active category.
Wheel input moves the list. Cancel returns to the world with no saved
location. A new search for `plains` narrows the entries. Selection
enables Search and leaves the other choices visible. The lists use
the same translucent panels, left controls, selection shading and
right scrollbar in each pair. Both item routes showed the inventory
without the location overlay. Returning to the world restored Status,
the target, coordinates and distance above the world on the left.
Crouch-use cleared the target on both client and server.

A selected structure can resolve to different valid villages. For
example the 26.1.2 original and SIU controls found different villages
in the same world preset. Verification matches the held stack's
`minecraft:plains` or `minecraft:village_plains` result, X and Z
against that run's actual server and checks the stack again after
inventory and selector transitions. A fixed map coordinate would be
the wrong acceptance criterion. A standalone selector must have no
container slots and the SIU session list stays empty.

The original control spent 14.46 seconds on 1.21.1 and 15.07 seconds
on 26.1.2 between the first biome selector frame and the structure
reset frame. These are capture timestamps including deliberate settling
delays. They are not server search or rendering benchmarks.

## Action and overlay checks

The extended NeoForge pack profiles press **Search for Next** for
Village Plains and require a second location, then search the group
and require the publisher's group flag on the client and server. In
the disposable world with commands allowed, the real **Teleport**
button must be visible and active before use. The client's and server's
horizontal positions must match the actual search result after travel.
This checks a permitted teleport in single player. It does not simulate
another user's permissions or assume that all servers enable travel.

For example, the 26.1.2 original [52074374358](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074374358) at
`fb5ff535c` reports zero remaining distance at (−544, 400). Terrain
is still arriving in the travel frame. Village structures are visible
by the time the compass resets. The extra actions and overlay checks
took that run to 20.44 seconds from first selector capture to final
reset, about 5.37 seconds more than the original control.

The overlay check samples bright letters with the matching shadow
two physical pixels down and right at scale 2. At least 95% of the
sampled ink must return in the same positions after closing inventory.
At most 5% may remain over inventory or after reset. Both the
[52074367974](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074367974) original and [52074364518](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074364518) desktop
on 1.21.1 initially reported no ink because white text and its shadow
rendered at 252 and 62 in each RGB channel. The 26.1.2 client used
255 and 63. The check recognizes both measured pairs.

## Comparison results

Only the two NeoForge pack rows run the extra village controls.
Every 26.x row includes the [Architectury listener and Character
handoff](architectury.md#direct-observation). All listed pairs play
through both searches. The [profile pins](../../qa/atm/compasses.json)
identify the exact releases.

| Minecraft and loader | Revision | Original | SIU | Desktop checks / captures |
|---|---|---|---|---|
| 1.20.1 Forge | `a840b454a` | [52075775199](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075775199) | [52075772210](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075772210) | 68 / 22 |
| 1.20.1 Fabric | `a840b454a` | [52075781600](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075781600) | [52075778426](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075778426) | 68 / 22 |
| 1.21.1 NeoForge | `22ed99269` | [52075238308](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075238308) | [52075235452](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075235452) | 80 / 27 |
| 1.21.1 Fabric | `a840b454a` | [52075788303](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075788303) | [52075785041](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075785041) | 68 / 22 |
| 1.21.11 NeoForge | `70d53ad13` | [52076160168](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076160168) | [52076157033](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076157033) | 68 / 22 |
| 1.21.11 Fabric (saved) | `5bfb2b1e4` | [52078067015](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078067015) | [52078063989](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078063989) | 69 / 22 |
| 26.1.2 NeoForge | `22ed99269` | [52075244263](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075244263) | [52075241438](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075241438) | 82 / 28 |
| 26.1.2 Fabric | `07a899bb0` | [52074766298](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074766298) | [52074763051](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074763051) | 70 / 23 |
| 26.2 NeoForge | `a840b454a` | [52075800597](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075800597) | [52075797491](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075797491) | 70 / 23 |
| 26.2 Fabric | `a840b454a` | [52075794357](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075794357) | [52075791192](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075791192) | 70 / 23 |
| 26.3 NeoForge | `07a899bb0` | [52074772937](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074772937) | [52074769661](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074769661) | 70 / 23 |
| 26.3 Fabric | `70d53ad13` | [52076172567](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076172567) | [52076169491](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076169491) | 70 / 23 |

The two final pack originals took 18.88 seconds and 20.20 seconds,
respectively, across the same capture interval. All four pack
clients reached their own selected location. Reset showed a generated
village in each case. The 26.3 selector starts with Abandoned Camp
variants on both sides. These entries precede Ancient City, which
appears first in the 26.1.2 list. A vanilla recipe toast briefly covers
part of the 26.3 desktop background without changing the list position.

On 1.20.1 the Forge button says **Start Search** and Fabric says
**Search**. Both retain the dark backdrop in each selector. The
1.21.1 Fabric and 26.2 clients show the brighter blurred world. In
all five comparisons at `a840b454a`, the selected Plains row stays
above Snowy Plains and Sunflower Plains. The village overlay disappears
while inventory is open and returns in the upper left on close. On
26.2 the additional Character panel sits below and left of inventory
without covering the held compass or the hotbar.

The 1.21.11 NeoForge selectors have a narrower centered result column.
The 26.3 Fabric comparison has the wider list and Abandoned Camp
entries seen on NeoForge. Each pair kept its own search field, row
width, scroll bar and side controls.

## First use on Fabric 1.21.11

The original [52076166248](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076166248) and desktop [52076163105](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076163105)
both opened Nature's Compass without receiving a populated list.
The server threw in `BiomeUtils.getXpLevelsForBiome` while reading
`perBiomeXpLevels.keySet()`. [CurseForge 7808581](https://www.curseforge.com/minecraft/mc-mods/natures-compass/files/7808581)
and [Modrinth 7w8oJxSS](https://modrinth.com/mod/natures-compass/version/7w8oJxSS)
both designate 2.5.0 for this combination. The later 2.5.1 Fabric
release targets a different Minecraft version.

On first launch, `NaturesCompassConfig.load` calls `save` without
constructing the override map. Its JSON reader supplies an empty
`HashMap` when loading a saved file with that property absent. The
[Fabric initializer](../versions/1.21.11/fabric/src/main/java/com/salts_inventory_update/compat/SaltsInventoryCompatibilityFabric.java)
applies that same default in memory, only when still null on server
startup and only for the exact affected mod version. This leaves the
publisher in charge of file writes, overrides, XP costs, searches and
teleport access. The client opens its selector before the server sends
costs. A client joining a server without this fix cannot correct the
remote server's first-start failure.

`compasses-1.21.11-fabric` keeps the empty game directory for the
reproducer. `compasssaved-1.21.11-fabric` uses the same actions with
an existing configuration, a three-search limit and explicit charges
of two levels for Desert and three for `minecraft:*caves`. Check the
server response for both overrides plus unchanged Plains and verify
the publisher saved the supplied values.

The fresh [52078060843](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078060843) desktop at `5bfb2b1e4` passed
69 checks and recorded 22 captures. It shows the same populated
Badlands-first list and the same independently searchable structure
selector as the saved controls. Both configured clients report
`minecraft:desert = 2` and `minecraft:*caves = 3` in `savedBiomeCosts`.
The probes checked the publisher's effective map after loading and
the client-bound costs of 2, 3, 0 for Desert, Lush Caves and Plains,
respectively. On first launch all three cost zero.

The [saved-profile comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078931576)
pairs the 21 common frames from the two configured clients. The
selectors retain the original columns, selection and target readouts
while the surrounding inventory returns to its normal SIU layout.
