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

## Essence HUD and dimension travel

The clients drink Essence of the Bees for the normal 75 ticks with Calming Essence in the offhand. The publisher must report that ability active. The cyan overlay appears along the lower edge and remains visible with Inventory open. The Swap Hands key moves the item into the main hand. The publisher marks it inactive and the cyan overlay clears. SIU keeps the original effect behind Inventory.

Both NeoForge pack profiles then place a hive, invoke the publisher's `runGenericTeleport` entry point and return through `teleportOutOfBz`. The real loading screen shows the honeycomb and “Bumbling into the Bumblezone!” on both original and SIU. The first visit reaches the Bumblezone dimension and leaves no stale desktop sessions. Both clients reopen Inventory in the Overworld after returning. These probes cover the two distinct loading implementations. They do not test triggering the hive with a projectile.

| Implementation | Original | Desktop | Desktop checks / frames |
| --- | --- | --- | --- |
| 1.21.1 NeoForge, ReceivingLevelScreen | [51926558835](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51926558835) | [51926555277](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51926555277) | 124 / 18 |
| 26.1.2 NeoForge, LevelLoadingScreen | [51926566409](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51926566409) | [51926562617](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51926562617) | 124 / 18 |

Both pairs ran at `234bf76bd`. The ability probe covers Calming Essence. Other essences use the same activity overlay and may add their own world markers or notifications. The cocoon checks use the ordinary block without a Lootr override.

## Loader comparisons

| Fabric release | Original | Desktop | Desktop checks / frames |
| --- | --- | --- | --- |
| 1.20.1 | [51928114073](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928114073) | [51927333821](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927333821) | 119 / 15 |
| 1.21.1 | [51927343898](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927343898) | [51927340766](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927340766) | 119 / 15 |
| 26.1.2 | [51927351283](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927351283) | [51927348050](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927348050) | 119 / 15 |

The Fabric clients ran at `d4a85227b` except for the 1.20.1 original. A download failure before launch required a retry at `d973e7f44`. The three pairs show matching filtered lists and enchanted output, a populated briefcase that empties on release, and the inserted stack in the first cell of the two-row cocoon. The cyan effect appears with the offhand item and disappears when the player swaps hands. The detached inventory keeps the publisher's lower controls visible. These profiles omit dimension travel, covered above on NeoForge.

### Forge 1.20.1

Both [51927330059](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927330059) and [51927326697](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927326697) failed before the main menu. File 9914082 embeds SRG names in Mixin, MixinExtras, accessor and invoker annotations. InstallerTools remaps the ordinary member references but leaves the annotation strings in their production namespace. The QA remapper now checks the original file digest and the reviewed annotation manifest before translating those selectors with ModDev's own method and field maps. The named copies retain all 107 affected classes and 190 selectors. The receipt records 184 distinct translations shared across those classes. This step affects only hosted named-runtime copies.

With the launcher corrected, the original [51928481688](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928481688) passed at `78d285fd8`. The first desktop [51928477524](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928477524) highlighted Aqua Affinity but produced no enchanted book. Forge sends the action on `the_bumblezone:networking` with SimpleChannel discriminator 4. Fabric sends the menu ID and enchantment directly on a per-message channel. SIU now handles the matching format, checks the active menu ID and validity, rejects unexpected message types and malformed input, and delegates to the publisher's server selection code.

At `0e2ade79a`, Forge [51929557581](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929557581) and Fabric [51929560825](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929560825) each passed 119 checks with 15 frames. Both show the enchanted book in the output slot after selection. The player then takes and stores it under server validation. Side-by-side review also confirmed the populated and empty briefcase, cocoon and offhand effect. The focused unit run [51929554095](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929554095) covered both wire formats, the wrong loader, a different menu ID, the wrong discriminator, truncation and trailing data.
