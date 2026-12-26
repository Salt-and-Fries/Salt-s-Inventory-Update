# Just Enough Crafting Tables

## Shared station window

The full station and slab use the same 100-slot menu. Slot 0 is the
result. Slots 1–9 belong to the station, 10–63 to the selected storage
view and 64–99 to the player. The desktop keeps the station grid,
arrow, result and configurable icon strip at native spacing. Inventory
has its own window. The storage panel stays attached to the side set
by the publisher, including its tabs above the title and its footer
when search or paging is available. Empty tab positions fall through.

The [1.21.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212563569)
and [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212569479)
show the oak log and four-plank result before clearing the grid.
Changing the selected barrel replaces the storage view while leaving
that recipe intact. The station discovers and selects a new barrel
to the north and chooses a remaining inventory when it disappears.
The earlier [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51217294557)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51217303995)
desktop runs exercised the same actions, JEI rejection and transfer,
and taking the slab output with no attached storage.

## Hosted reproduction

Run `stations-<version>` or `stations-<version>-fabric` with the
`packaged` suite. Prefix either with `reference-` to inspect the
publisher screen. The [release pins](../../qa/atm/stations.json)
cover the four Fabric builds and both loader endpoints. The NeoForge
1.21.1 profile adds the matching station port to ATM10's JEI pair.
The NeoForge 26.1.2 profile uses the station included in ATM11.

At `eb732b382`, [Fabric 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903620747),
[Fabric 26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903628548)
and [NeoForge 26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903624770)
each passed 83 checks with 11 frames. The east barrel shows five
ingots. The north tab appears separately from the west and east pair.
The JEI transfer shows four ingots in a square, one left in storage
and a single iron trapdoor in the result slot. The test takes that
result, closes the window and attempts the old transfer again. The
remaining ingot must stay in the barrel.

The [Forge launch](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903617027)
failed before Minecraft opened the station. The hosted runtime selector
allowed an override only for Classic Pipes. It now reads the selected
Forge fixture's runtime, just as the other loaders do. The station
requires Forge 47.4.28. Release builds retain their existing baseline.

## Reopen and rediscovery

Keep the recipe in the grid, switch to the east barrel and close.
Reopen by clicking the same block in the world. The selected side,
oak input and four-plank output must all survive in a fresh session.
The [first reference replay](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51904924611)
revealed that the player's sightline ran through the west barrel.
The fixture now positions the station south of the player and uses a
real block ray for both openings.

Once the station is open, add four barrels to occupy all six directions.
The publisher's discovery logic considers vertical neighbors as well as
horizontal ones. Select all six tabs and compare each distinct item
count on the client and integrated server. Remove the extra barrels
and verify the original two tabs remain usable. The test restores
the original floor below the station.

At `bcffeaf7f` the [Forge original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51906146762)
shows six barrel tabs spanning the attached panel, the selected tab
raised and five ingots in its top-left cell. The desktop [1.21.1 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51906149823)
and [26.1.2 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51906154353)
runs passed 115 checks and recorded 13 frames each. The desktop keeps
the same two-tab and six-tab positions. The four action icons sit to
the right of the output. The inventory and recipe browser no longer
occupy the space below and beside the station.

## Storage initialization

The [Forge desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51906143042)
opened a blank west barrel. Switching sides restored the contents.
The station receives a separate view packet which can arrive before
the desktop registers the new menu. Its `initializeContents` replaces
slots 10–63 with the current client view, discarding the matching
values in the desktop's opening packet. The station now copies active
neighbor slots from the authoritative opening snapshot into that view
before initialization. Later selection, filter and page updates still
use the publisher's versioned view protocol.

## Station controls

The two NeoForge pack fixtures include the pack's Crafting Tweaks
and Balm. All four Fabric fixtures, Forge and NeoForge 26.3 use the
station with JEI alone. The locked release IDs are listed below.

| Minecraft | Fabric | Forge or NeoForge | Crafting Tweaks and Balm on NeoForge |
| --- | ---: | ---: | --- |
| 1.20.1 | 10416097 | 10416098 | — |
| 1.21.1 | 10416080 | 10416081 | 8697050 and 10032224 |
| 26.1.2 | 10416065 | 10416066 | 9423830 and 10032237 |
| 26.3 | 10416074 | 10416075 | — |

The [1.21.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51906132043)
shows three Crafting Tweaks controls beside the matrix and an empty
position where the station's own Clear normally appears. The initial
fixture tried to press the hidden icon. The [26.1.2 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51906135672)
also revealed that visible controls sent no updates in a station-only
installation. Their routing mixin had required Extended Crafting.
The button hook now recognizes the station independently. The grid
must have the exact station type, all 100 slots and nine contiguous
inputs backed by its crafting container. The native buttons retain
their spacing and their Shift variants.

The extended scenario toggles source order and repeat crafting in
both directions, verifying the server's choice and restoring the two
defaults before moving items. It clears one log through whichever
Clear is visible, moves five ingots from the east barrel into the
matrix and uses Store to return them to their original inventory.
At both points the test checks every slot in both barrels, the matrix,
the player inventory and the cursor. The Crafting Tweaks scenario
then balances seven and three bricks, rotates the five-brick stacks
and clears all ten while retaining the selected storage.

### Paired runs on `3863002a4`

| Minecraft | Original | Desktop | Passed checks | Desktop frames |
| --- | --- | --- | ---: | ---: |
| Forge 1.20.1 | [51907903101](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51907903101) | [51907898777](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51907898777) | 134 | 16 |
| NeoForge 1.21.1 | [51907912408](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51907912408) | [51907907654](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51907907654) | 144 | 19 |
| NeoForge 26.1.2 | [51907921212](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51907921212) | [51907916978](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51907916978) | 144 | 19 |
| NeoForge 26.3 | [51907931725](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51907931725) | [51907927680](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51907927680) | 134 | 16 |

Each pair confirms a different visible state. On Forge the west
barrel now shows seven cobblestone at first open. On 1.21.1 the
connected-first chest and green repeat arrow appear below Store,
with the five ingots and four-plank preview still visible. On 26.1.2
Rotate puts the two five-brick stacks in the second and third cells
of the top row. The three buttons fit between the barrel panel and
the grid. On 26.3 the selected east barrel again shows five ingots
after Store. Both Store and Clear turn gray with the matrix empty.

The Fabric runs at `ffc8e6685` each passed 134 checks and captured
16 frames. [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51909632178)
keeps all six barrel tabs and raises the selected sixth tab above
the five ingots, matching the Forge original. [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51909636323)
shows the green Repeat arrow with four planks ready.
[26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51909640065)
shows the five ingots in the grid and nine nuggets in the result
before Store. Both use the station's own Clear icon with Crafting
Tweaks absent. [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51909644168)
matches the earlier transfer view, with one ingot left in storage,
four in the grid and the trapdoor ready. The right-hand JEI rail
leaves the station controls clear.

The tests use barrel inventories and the default left-hand panel.
They confirm the Repeat setting reaches the server. They do not
exercise a long continuous crafting job, unusually large inventories,
custom panel placement or all combinations of add-ons.
