# The Bumblezone

## Opening routes

The six [audited releases](targets.csv) cover both loader families on 1.20.1, 1.21.1 and 26.1.2. The Forge and NeoForge files are 9914082, 9947061 and 9947135. The Fabric files are 9914052, 10073222 and 9947100.

- **Honey Cocoon.** In all six published jars the only strict chest references outside `StrictChestMenu` are in `BzMenuTypes`, `BumblezoneClient`, `StrictChestScreen`, `HoneyCocoonBlockEntity` and `LootrCompat`. The first three register or display menus. Both producers use `BzMenuTypes.STRICT_9x2`. The other five heights have menu factories but no opening producer in these releases. SIU supports all six heights through the same cell bounds. `BumblezoneLayoutsTest` covers geometry and inverse hit mapping for all six. In-game checks use the real 18-slot cocoon, put eight honey bottles in it and take them back with inventory and server totals checked.
- **Crystalline Flower.** Place a flower on amethyst, insert a book and spend XP via the native control. Filter to Aqua Affinity, clear with right-click, cycle all four sort modes, select an enchantment and take the result. The server must see exactly one enchanted book, no original book, reduced XP, empty input and output and no carried items.
- **Buzzing Briefcase.** Capture a juvenile bee, sneak-use the held case and test care with and without supplies. Check repeated healing, stinger restoration, growth, nectar, repetition at full status and conservation of supplies. Reopen the case, release the bee and require the same health and care state in the world. The original menu synchronizes its hidden case slot before updating the hotbar at close. SIU keeps that slot off screen and binds the live provider item. Both sides must lock it, release it on close and invalidate a server-side replacement even if its components match.

## Flower state and cost

The original screen shares its catalog, sorted rows, query, sort order and scroll reset flag across every instance. The old adapter restored only the map and invoked the publisher's filtering and sorting code before rendering and clicking. It also chose a first hash key when a packet indicated no selection.

`DesktopNativeTemplate.enterNativeScope` now lets an explicit template bind the right publisher fields around native construction, initialization, resize, input, tick, rendering and removal. Its default returns null. A Flower window owns one catalog and receives the publisher's real packets by menu number. The upstream code still filters and sorts on a data change, search or sort action. The adapter respects an empty selection and the publisher's scroll reset conditions. Leaving a scope restores the previous window or ordinary native screen, including nested calls and exceptions.

| Target | Baseline desktop | Original comparison | Updated desktop |
| --- | --- | --- | --- |
| 1.21.1 NeoForge | [51924694447](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51924694447) | [51925485800](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925485800) | [51925482264](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925482264) |
| 26.1.2 NeoForge | [51924700818](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51924700818) | [51925493042](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925493042) | [51925489703](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925489703) |

Both baselines at `1023f65a1` saw eight distinct sorted list objects across nine observations after a tier change. At `11ed400ca` both clients reused one list across all nine idle observations. Each updated desktop passed 113 checks with 12 frames. This measures list identity, without making a claim about frame rate. `FlowerCatalogTest` separately exercises nested hosts, restoration on a thrown callback and a stable list across 60 idle bindings.

The paired captures show the same tier bar, book, result, search field, single matching row and sorted enchantments. The original pointer sits over Bane of Arthropods in the unfiltered views. The desktop pointer sits outside that list. Both retain the cocoon's two honey-colored rows. The case lid, latches, handle, bee controls and empty cells remain visible before and after reopening. SIU moves the case title to its own bar and separates player inventory from the two block menus.
