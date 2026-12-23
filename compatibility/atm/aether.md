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

These focused runs do not establish complete processing cycles, recipe transfers, Aether equipment, or a full ATM playthrough. The 1.20.1 Forge fixture uses remapped development classes. It is distinct from both the Fabric port and a packaged game launch. The Aether II runs separately.
