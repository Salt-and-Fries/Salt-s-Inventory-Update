# Energized Power

ATM11 1.0.0 includes the NeoForge 26.1.2 release. The [profile](../../qa/atm/energized.py) uses the ATM11 file lock for that route and [publisher file pins](../../qa/atm/energized.json) for the other eleven. The 1.21.1 backport uses the newer 3.0 line. Its 1.21.11 counterpart remains on 2.15.

| Game | Loader | Release | Publisher file | Desktop evidence |
|---|---|---|---|---|
| 1.20.1 | Fabric | 2.15.22 | [8109999](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/8109999) | Pending |
| 1.20.1 | Forge | 2.15.22 | [8110004](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/8110004) | Pending |
| 1.21.1 | Fabric | 3.0.13 | [10118663](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/10118663) | Pending |
| 1.21.1 | NeoForge | 3.0.13 | [10118784](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/10118784) | Pending |
| 1.21.11 | Fabric | 2.15.12 | [7495066](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/7495066) | Pending |
| 1.21.11 | NeoForge | 2.15.14 | [7728078](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/7728078) | Pending |
| 26.1.2 | Fabric | 3.0.13 | [10118689](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/10118689) | Pending |
| 26.1.2 | NeoForge | 3.0.13 | [10118801](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/10118801) | Pending |
| 26.2 | Fabric | 3.0.13 | [10118706](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/10118706) | Pending |
| 26.2 | NeoForge | 3.0.13 | [10118829](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/10118829) | Pending |
| 26.3 | Fabric | 3.0.13 | [10118768](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/10118768) | Pending |
| 26.3 | NeoForge | 3.0.13 | [10118851](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/10118851) | Pending |

## Reachable screens

* Inspection of `EPMenuTypes` in both release lines yielded **91 routes in 2.15** (87 blocks, two minecarts and two portable inventories) and **112 in 3.0** (107 blocks, three minecarts and two portable inventories). The MV transformer blocks lack the `mv_` menu prefix. Conveyor sorter menu IDs also differ from the block names. The fixture places the actual block, looks up the expected menu and checks server ownership. It omits the later tier, XP, UHV and turbo additions on 2.15.
* [Machine windows](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/EnergizedPowerWindows.java) preserve each gauge, socket and pattern at its original scale. Upgrade, redstone, comparator and side controls stay attached to the left of their owner. Side I/O replaces the inactive inventory area only on machines that supply that view. The advanced pump extends the top strip to the right with the two lower wells, preserving the order of all four independent click regions.
* Across the four 2.15 releases the 62 PNGs under `assets/energizedpower/textures/gui/container/` are identical. The eight 3.0 releases share all 89 such PNGs. The SHA-256 prefixes of the concatenated sorted relative paths and their hex SHA-256 hashes are `3ed1d4702e51` and `62360cabf6ff`. The families share 52 exact images. Their upgrade pages and some fluid panels differ, so the desktop still draws the installed mod's screen.
* [Inventory Charger and Inventory Teleporter](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/EnergizedPowerSources.java) use their selected main-hand stack. The publisher declines offhand use. A battery or matrix is inserted, checked after reopening and released with the item lock. Live minecart entities supply the cart menus.
* The Energized Power Book opens its own screen directly from the item. The guide fixture uses the real forward and back buttons, checks the page number and closes to an unchanged held item, empty cursor and no desktop session. Lectern use is a separate opening path.

## Menu-relative actions

The 2.15 Advanced Auto Crafter emits dedicated `CycleAdvancedAutoCrafterRecipeOutput` and `SetAdvancedAutoCrafterPatternInputSlots` messages. Registering only the basic pair on that menu left both actions without an owning session. The [modern handler](../energized-power/src/main/java/com/salts_inventory_update/compat/nativewindows/EnergizedPowerActions.java) selects the real native pair when present. The 3.0 receivers accept every tier through `IAutoCrafterMenu`. Side settings and recipe index changes already target a block directly and use the mod's own network.

On 1.20.1 both original receivers check `player.containerMenu`, which normally points to the inventory while the desktop is open. [Legacy routing](../versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/EnergizedPowerActions.java) validates the current session, exact block, level and complete message before invoking the upstream block actions. A template updates only the active nine ghost entries. Forge's [client hook](../versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/EnergizedCrafterMixin.java) claims these messages before they enter the shared `energizedpower:messages` channel. Fabric already uses distinct packet IDs. Normal UI traffic stays with EP.

The [isolated fixture](../../functional-tests/atm-energized/) adds a second one-log crafting recipe to its disposable QA clients only. This gives the cycle button two observable outputs. A real cursor places the ghost log, returns the physical log to the inventory and clicks the native cycle button. The test checks the four-plank result before and after on both sides, independent of recipe ordering. These recipes never enter SIU builds or full-pack fixtures.

## JEI pattern transfer

[The three native menu classes](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/EnergizedPatternMixin.java) opt into the same recipe ownership contract used by MineColonies and Occultism. The owner is attached while the desktop window is open and released on close. Only the tier's real JEI transfer handler can fill its visible pattern. A disabled player grid, hidden pattern, occupied cursor, closed window or stale session cannot accept a transfer. The 1.21.11 JEI bridge now dispatches this existing contract like the other five bridges.

The desktop profile stages JEI on Forge 1.20.1 and NeoForge 1.21.1, 1.21.11 and 26.1.2. It requests an emerald block recipe without handing the player any emeralds. A successful transfer must update all nine ghosts and the preview, retain the original physical log and leave both cursors empty. Other focused profiles omit JEI to keep optional loading covered.

## Hosted comparisons

The competing recipe at `672cdf429` passed on the Forge 1.20.1 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885172111) (104 frames), NeoForge 26.1.2 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885181816) (140 frames) and Fabric 1.21.11 [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885178550) (804 checks and 105 captures). In the Advanced Auto Crafter comparison, the initial ghost log returned four oak planks, and the cycle button changed the result to four spruce planks. The physical log returned to the first inventory position. The ghost stayed in the upper-left pattern cell.

The initial release coverage at `5580072fe` used the Forge 1.20.1 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884191579) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884187827), Fabric 1.21.11 [51884194899](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884194899), NeoForge 1.21.1 [51884198334](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884198334) and Fabric 26.1.2 [51884202954](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884202954). Each 2.15 desktop recorded 784 checks and 101 captures. Each 3.0 desktop recorded 999 checks and 135 captures. These predate the competing recipe fixture. The Forge pump comparison retains the red missing-cobblestone warning below the socket and all three side controls, while moving the lower gauges beside the upper two. The loaded teleporter comparison keeps the matrix centered and drops only the inventory portion.

The 26.1.2 NeoForge [earlier focused run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51168336520) at `ea903893` recorded 1,098 checks. At `bdb8ab01`, original [51176272812](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51176272812) and desktop [51176280141](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51176280141) filled and drained each advanced pump gauge while requiring exactly 1,000 mB to change in only the selected tank. The Fabric fixture reads EP's own millibucket conversion from its droplet wrapper. The 2.15 screens predate interactive fluid gauges and side I/O.

The [paired artifact](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51179623957) compared 135 states. In `pairs-001.png` the Advanced Auto Crafter has one bright native hovered slot on the bottom row. At 2× scale that accounts for 1,024 differing pixels, the same count reported for the other two crafters. In `pairs-028.png` the solar charge levels differ at the top of the red fill. The measured 64–192 pixels on tiers I–V correspond to one to three UI rows across a 16-unit meter. Tiers VI and VII matched. Those captures do not show a displaced grid or missing artwork. A moving fill level cannot establish timing equivalence.
