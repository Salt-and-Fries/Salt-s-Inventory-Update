# The Aether

The original Aether uses a standard empty opening payload for the Book of Lore. Forge invokes an optional data writer even when it emits no bytes. Core now accepts that case, still rejecting unexpected nonempty payloads. The book no longer needs a Forge interceptor. The station windows keep their separate native artwork and action areas. The lore window keeps the pages and item socket together, with Prev. and Next controls beneath the text. The player's inventory belongs beneath the window, outside both pages.

## Hosted controls

| Target | Original | SIU |
|---|---|---|
| 1.20.1 Forge | [51278674463](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51278674463) | [51278487169](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51278487169) |
| 1.21.1 NeoForge, ATM10 files | [51278481063](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51278481063) | [51277251211](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51277251211) |
| 1.20.1 Fabric | [51277767331](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51277767331) | [51280743462](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51280743462) |
| 1.21.1 Fabric | [51277761541](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51277761541) | [51280748611](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51280748611) |

Compared all four pairs at GUI scale 2. The Altar and Freezer retain their recipe button, fuel, arrow and enlarged result. The Incubator retains its vertical gauge. The native Zanite Shovel entry wraps to the same lines in each of the hosted pages. All four desktop runs exercised real block and item use, server insertion, next and previous page, item conservation, closing and inventory after resource reload. Each reported 57 passing checks and 9 frames. The original observer resolves the shovel after registration so it cannot cache air during mod construction.

## Processing and equipment

At `69c7447da` the original and desktop clients ran three complete survival cycles. The player loaded the input and fuel slots through the screen. The tests waited for real progress at one and two thirds and checked the outcome on the server. No ticks were skipped.

| Machine | Input and fuel | Expected result |
| --- | --- | --- |
| Altar | Blue Berry and one Ambrosium Shard | Enchanted Berry |
| Freezer | Ice and one Icestone | Packed Ice |
| Incubator | Blue Moa Egg and two Ambrosium Torches | One baby Moa near the machine, no item output |

| Target | Original | Desktop | Desktop checks / frames |
| --- | --- | --- | --- |
| 1.20.1 Forge | [51919666123](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919666123) | [51919662807](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919662807) | 105 / 21 |
| 1.21.1 NeoForge | [51919659632](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919659632) | [51919656129](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919656129) | 105 / 22 |

In the paired frames the Altar and Freezer keep the original flame, horizontal arrow and enlarged output. The Incubator's vertical gauge progresses through the change to the second torch. The final frame shows the consumed egg and fuel. The server separately checks the baby Moa. [Equipment and Cloud](wearables.md) covers the ring, hidden groups, provider changes and Fabric renderer differences.

## Recipe book placement

The hosted clients unlock one published recipe for each machine. Clicking the native green book opens the catalog on the left. Clicking its recipe transfers the ingredient to slot zero. Server checks confirm the input left Inventory, the fuel was untouched and the cursor is empty. Each test then closes the catalog, takes the input back and runs the full manual cycle.

| Target | Original | Desktop | Desktop checks / frames |
| --- | --- | --- | --- |
| 1.21.1 NeoForge | [51920850111](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51920850111) | [51921829353](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921829353) | 129 / 28 |
| 1.20.1 Forge | [51922350345](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51922350345) | [51922346435](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51922346435) | 129 / 27 |
| 1.20.1 Fabric | [51922356940](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51922356940) | [51922353794](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51922353794) | 130 / 28 |
| 1.21.1 Fabric | [51922363509](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51922363509) | [51922360217](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51922360217) | 129 / 28 |

The first [desktop comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51920846668) showed only Packed Ice in the Freezer. The original had already picked up a ring for Cloud, unlocking the Ice Ring recipe through the publisher's inventory advancement. Both clients now run Cloud first. In the paired Freezer frames the two tabs, available Packed Ice and unavailable Ice Ring match. Both place Ice and leave Icestone in the player inventory.

The Forge and Fabric comparisons at `9cd5abf36` also show the ring and ice on both sides. Both Fabric ports preserve the cyan progress bar next to the incubating egg and clear it after hatching. The additional check on 1.20.1 Fabric verifies the installed Sodium renderer.

These focused runs do not establish a full ATM playthrough. The 1.20.1 Forge fixture uses remapped development classes. The Aether II runs separately.

## Bronze Treasure Chest

The Treasure Chest supplies its own lid controller and opener count to
a three-row vanilla chest menu. The publisher's periodic check consulted
only the player's active menu. A detached window could leave that check
with no opener. `StorageOpenersMixin` now gives the publisher an
opportunity to check the exact visible desktop menu too.

On 1.21.1 NeoForge at `8affcfad6`, the original [52030640515](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030640515) (27 frames)
and desktop [52030637147](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030637147) (144 checks, 29 frames) both used a placed
chest prepared in its unlocked state. Both images show the complete
Bronze Treasure Chest title and the five diamonds in cell 27. Secondary
actions move to the desktop overflow menu. Both players moved all five
diamonds to the first cell. The client lid stayed up and the server
counted one opener after several recounts. Closing left the stock in
place, closed the lid and released the opener. Dungeon keys, locked
access and generation of random loot are outside this fixture.

The same opener and inventory checks passed at `593073be2` on the three
other loaders. The original and desktop captures keep the full title,
three rows and the five diamonds in the last well. On SIU the ellipsis
leaves room for the full chest name.

| Minecraft and loader | Original | Desktop | Passed checks / frames |
| --- | --- | --- | --- |
| 1.20.1 Forge | [52034451086](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034451086) | [52034447947](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034447947) | 144 / 28 |
| 1.20.1 Fabric | [52034457561](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034457561) | [52034454360](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034454360) | 145 / 29 |
| 1.21.1 Fabric | [52034464429](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034464429) | [52034460996](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034460996) | 144 / 29 |

Paired sheets [52035361523](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035361523) and [52035364827](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035364827) include `treasure-chest` on
both Fabric versions.

## Embedded title controls and ability tooltips

All six distributions contain Cumulus Menus and Nitrogen. Aether on 1.20.1 suppresses the generic menu list and uses the upper-right T control. The paired views show the same themed title with a vertical action list, then a return to the vanilla title. Later builds use the list. Selecting the first registered entry enables Launch Menu. Cancelling restores the same parent. The choices depend on the host. Aether II offers two choices and Aether offers four on 1.21.1. Background animation and the timing of the selected outline can differ.

The Aether I fixture activates the bundled tooltip resource pack for the hover and restores the prior selection. It waits for the overlay to clear after reloading. Both inventories show one blue Ability line for Double Drops on the Skyroot Axe, with the damage and speed lines below it. Aether II supplies Enchants Nature on the Ambrosium Shard by default. Its Guidebook stays below the inventory. Neither library owns a second player grid.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52299615207](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52299615207) | [52299610489](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52299610489) | [52301137209](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52301137209) |
| 1.21.1 | NeoForge | [52299208545](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52299208545) | [52299213236](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52299213236) | [52300513153](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52300513153) |
| 1.21.11 | NeoForge | [52298437457](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52298437457) | [52298431695](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52298431695) | [52301487639](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52301487639) |
| 26.1.2 | NeoForge | [52298380617](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52298380617) | [52297121897](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52297121897) | [52299375044](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52299375044) |
| 1.20.1 | Fabric | [52299218871](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52299218871) | [52299605276](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52299605276) | [52300763313](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52300763313) |
| 1.21.1 | Fabric | [52299625594](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52299625594) | [52299620279](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52299620279) | [52300839716](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52300839716) |

The hosted receipts link each side to its checkout. Forge and 1.21.1 Fabric use `c6a3a218f`, 1.21.1 NeoForge uses `153e0ce3d` and 1.21.11 uses `42c37add7`. Fabric 1.20.1 compares `153e0ce3d` to `c6a3a218f`. NeoForge 26.1.2 compares `42c37add7` to `18e9ed41f`.
