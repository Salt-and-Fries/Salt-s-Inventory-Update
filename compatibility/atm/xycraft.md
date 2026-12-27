# XyCraft Machines

The hosted scenarios install the publisher's matching Core, World and
Machines builds. Minecraft 1.21.1 uses ATM10's files. Minecraft 26.1.2
uses the standalone 0.9.2 release with Volumetrics, Pipe Graph and
Context Matters. It is outside ATM11. The Forge release is 0.6.22.

## Ordinary worlds

The `xycraft` profile uses the shipped feature set. It opens the Fabricator,
Soaryn Box, Collector and, on NeoForge, Buffer. The desktop keeps the
machine wells, hex panels and five separate Buffer columns. The redstone
rail stays attached to its Fabricator. The three native mode clicks and
a ghost recipe copied from four iron ingots must reach the correct server
menu while preserving the cursor and returning all four ingots.
See [the earlier comparisons](verification.md#machine-sources-cursor-conservation-and-native-controls)
for the render and cursor fixes. Their original and desktop reviews are
[Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51276822939),
[NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51276817329)
and [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51274101004).

## Experimental worlds

On 26.1.2 the ordinary desktop [52071373377](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071373377) passed 72 checks at
`9d16feb45`, including both logical sides of the Build Tool gate,
a three-mode round trip and a real Fabricator recipe copy.

The Engineering Table is feature-gated on all three targets. NeoForge
gates Charger and ProtoBlock too. The ordinary profile checks the gates.
Only the separate `xyexperimental` fixture enables the publisher's flag,
`minecraft:bundle` on 1.20.1 and 1.21.1 or `xycraft_core:experimental`
on 26.1.2. This leaves existing player worlds and pack settings unchanged.

### Engineering Table and Charger

The player tries an incompatible item in the machine, returns it to
the source cell, inserts a valid item and shift-clicks the result back.
Each return, insertion and retrieval must agree on the server. The
Engineering Table keeps its seven cells together. The tool sits under
the six module cells on Forge and in the middle of the ring on NeoForge.
The Forge crop ends after 84 GUI pixels so the top of the native player
panel cannot appear beneath the tool. The Charger has two nine-cell
banks. The full cell moves from slot 36 to the orange bank at
45 before retrieval. The rejected item remains in the inventory.

The Forge original and desktop at `2e35d5860` were captured in [52071824072](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071824072) and [52071821249](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071821249) with 36 desktop checks and
four frames. The 1.21.1 pair [52071829945](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071829945) and [52071826890](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071826890) includes both
devices and ProtoBlock, with 77 desktop checks and eleven frames.

On 26.1.2 the basic Gauntlet stayed on the cursor in both the original
[52071835445](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071835445) and desktop [52071832820](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071832820). In Machines file 8201475
`EngineeringTableAttachment.isValid` requires `IModuleContainer.ITEM`.
The basic `GauntletItemNewNew` has no such provider. The Improved
Gauntlet still has it. The probe therefore uses the basic tool for the
rejection and the Improved one for insertion.

The Engineering Table passed in the next pair, original [52072691167](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072691167)
and desktop [52072687796](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072687796). Both timed out at the Charger when it did
not move the Creative Cell to the output. This item has two registered
providers on 0.9.2, one for normal capacity and one for infinite power.
The updated fixture uses the full Durable Cell as supplied by
`DurableCellItem.addToCreativeTabs`. It reads the actual handler capacity,
checks the reported charge and requires identical item components in
the output and after retrieval. The 1.21.1 fixture uses the Creative Cell.

At `3b020d4fe` the 26.1.2 original [52073653910](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073653910) and desktop [52073650800](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073650800)
passed. The desktop recorded 69 checks and seven frames. The Improved
Gauntlet appears at the centre of the ring, the basic one stays in the
player tray, and the charged cell reaches the top left orange slot.
Both banks keep their blue and orange outlines. The 1.21.1 desktop
recheck [52073657325](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073657325) at the same commit passed 77 checks with eleven
frames. The Copper ingredient preview still shows both original fluid
sprites and the item icon after the tank change.

### ProtoBlock

In Machines 0.7.53 the first ingredient renderer calls `value()` on a
missing recipe when no row is under the pointer. This broke the first
desktop draw in [52068188848](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52068188848). `XyProtoPreview` defers that widget until
the pointer selects a recipe. The list and its left preview are separate
regions of one scrollable window. Original [52069721647](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52069721647) and desktop
[52069718171](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52069718171) passed at `0489b0794`. The pair shows the same green border
on Copper, the native input and output icons in the blue panel, and
seven visible rows. Both clients select Aluminum, hover Copper, scroll
to another recipe and return to Copper.

In 0.9.2 the original [52069268909](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52069268909) dims the world but displays no controls.
The published `ProtoUI.init` adds no widgets and the menu has zero slots.
The desktop [52069265348](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52069265348) keeps a titled, closable window with the same
empty content. This upstream placeholder has no recipe actions to expose.

## Tank assembly and transfers

The `xytank` profile builds a hollow 3 × 3 × 3 stone shell, targets the
valve with an empty hand, waits for the actual tank to form and uses the
valve again. The real menu has 41 slots. Only machine cells 36 through 39
are interactive in the hosted plate. Slot 40 synchronizes the fluid and
the other 36 remain in the player inventory. The native gauge extends
eight pixels above the nominal canvas. The crop keeps both end caps,
the markers and the original slot arrows. The [ATM10 menu inventory](atm10-menus.csv)
reports an automatic tank at its recorded commit `ea2569646`. The later
dedicated API route supersedes that entry for current installations.

The player places one water bucket, transfers its empty container to the
other side, retrieves one water bucket and returns it to the source slot.
Server checks require exactly 1000 mB after the first transfer, zero after
the second and the initial inventory balance. At `2ef9d9f04` each desktop
passed 38 checks with five frames.

| Target | Original | Desktop |
| --- | --- | --- |
| 1.20.1 Forge, positive clock | [52070651912](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52070651912) | [52070648783](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52070648783) |
| 1.20.1 Forge, negative clock | [52070645444](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52070645444) (timeout) | [52070642468](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52070642468) |
| 1.21.1 NeoForge | [52068717754](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52068717754) | [52070654957](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52070654957) |
| 26.1.2 NeoForge | [52069255679](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52069255679) | [52070658005](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52070658005) |

**Server impact on Forge 0.6.22.** In [52069245931](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52069245931) a full tank could
accept an empty bucket but never refill it before timeout. The original
`xynegative` case reproduced this at (6, −61, −9) with an initial clock
of −10473. The publisher uses the Java remainder of the sum of the tank
position hash and game time modulo ten. A negative clock reaches phase
zero to drain a container but cannot reach positive five to fill one.
`TankPhaseMixin` uses the seed's nonnegative residue only at that read in
`TankMultiBlock.tick`. The stored seed, cadence, fluid and inventory logic
stay with the publisher. The positive case retains its original phase.

This corrects all ticking tanks on a server with Compatibility, including
tanks with no open menu or connected SIU player. In the publisher JAR
4788865, `TankMultiBlock.onServerTickEnd` visits every server level and
calls `tick` on each tank in the volume lookup. The hosted runs test an
integrated server. The absence of a player dependency follows from that
call path. The NeoForge implementations alternate operations at five-tick
intervals and do not load this mixin.

### Fluid rendering

The first comparisons found mean water channel changes of 59 on Forge
[52072014234](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072014234) and 1.21.1 [52072017203](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072017203), versus 2 on 26.1.2 [52072020055](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072020055).
At the same position the dry well matched exactly in all three. A second
original state in each diagnostic sheet ([52072772766](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072772766), [52072776365](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072776365),
[52072779834](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072779834)) isolates the animated hexes outside the gauge and the six
differing pixels at the short red graduation tips on the older renderers.
In `tank_markers.png` the shorter mark spans four of sixteen texels.
This ends 22.5 pixels from the start of a 45 GUI unit scale at zoom two.
Forge draws across the full well before the frame, starting at x594.
NeoForge starts at x596, inside the frame. The first Forge check
[52074064373](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074064373) measured from the fluid inset instead of the marker origin.
Only the red and grey of the immediate neighbours can replace each
other at the resulting pixel centres, x616 on Forge or x618 on NeoForge.
The comparison now measures the actual well and bevel, including the
bottom edge. The moving water sample uses the same mean channel test
as Modern Dynamics.

The Forge and 1.21.1 renderers blend their still sprite onto an already
opaque backing. In a captured texture the sprite would replace coverage,
letting the desktop show through a second time. `XyTankFluid` keeps the
publisher's RGB blend, masks only the alpha write during that sprite
and restores the previous mask in a finally block. This does not affect
the separate ProtoBlock preview, regular world rendering or 26.1.2.

The corrected 1.21.1 desktop [52073211978](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073211978) at `897e4d186` passed 38 checks.
The comparison [52073855608](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073855608) found a mean water channel difference of 1
and no dry-well or edge differences. Each empty frame had eight differing
marker-tip pixels across four short ticks. The upper portion of the
filled tank had six across three. The unchanged 26.1.2 pair reviewed in
[52073318391](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073318391) had zero marker differences and a mean water change of 2.

On Forge [52073208715](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073208715) at `897e4d186` also passed all 38 checks.
The final comparison [52074361416](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074361416) found six short-tick tips across
three marks in each frame and a mean water channel difference of 2.
The well matched its original dry appearance after draining.

## Ore Tap

On 26.1.2 the separate `xyore` fixture enables the experimental feature,
aims and uses the actual Build Tool, puts the tool away and clicks a face
of the resulting multiblock. Original [52070406661](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52070406661) shows Ore Slurry,
Steam Vapor Collector and a locked third recipe. The selected recipe page
has a green panel with two buttons on the left and a separate player
drawer. The upper button returns to the recipe list. The native panel
describes itself as temporary. Component 2 from the lower button
returns immediately in the shipped `OreTapMenu.onMessage`.

Desktop [52071370249](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071370249) passed all five transitions at `9d16feb45` with
38 checks and seven frames. Each transition verifies its exact publisher
menu, client and server recipe key, and the absence of duplicate player
slots. The first choice, change button and second choice must retire the
previous session. Closing and using the structure again must restore the
second recipe. The host accepts only an offered key for the current
server-backed menu and checks the recipe's stage against that player.
The producer receives the original packet with its own cursor and
menu. The client keeps the two buttons on the exterior left rail and
the full-width recipe list in the body. The initial paired review
exposed the untranslated title `xycraft.machine.ore_tap`.

The title now falls back to the publisher's translated
`recipe.xycraft.buildings.ore_tap` when needed. Desktop [52072098554](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072098554) at
`488e1d617` passed 47 checks and seven captures. Both the blue chooser
and green selected panel show Ore Tap. Clicking the locked row preserves
the choice and session on both client and server.

After the Productive foundry change shared the legacy fluid layer, the
Forge desktop [52076492907](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076492907) and 1.21.1 desktop [52076489734](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076489734) passed again
on `12a02fdf7`. Reviews [52077741275](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52077741275) and [52077500167](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52077500167) recorded a mean
channel difference of one in each filled tank, with no edge changes.
