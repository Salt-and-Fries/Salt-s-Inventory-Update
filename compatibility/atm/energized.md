# Energized Power

ATM11 1.0.0 includes the NeoForge 26.1.2 release. The [profile](../../qa/atm/energized.py) uses the ATM11 file lock for that route and [publisher file pins](../../qa/atm/energized.json) for the other eleven. The 1.21.1 backport uses the newer 3.0 line. Its 1.21.11 counterpart remains on 2.15.

| Game | Loader | Release | Publisher file | Desktop evidence |
|---|---|---|---|---|
| 1.20.1 | Fabric | 2.15.22 | [8109999](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/8109999) | [51886415251](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886415251) `ab6d2f852` · 810 checks · 108 frames |
| 1.20.1 | Forge | 2.15.22 | [8110004](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/8110004) | [51894063600](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894063600) `268d63f73` · 827 checks · 112 frames |
| 1.21.1 | Fabric | 3.0.13 | [10118663](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/10118663) | [51886418453](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886418453) `ab6d2f852` · 1035 checks · 144 frames |
| 1.21.1 | NeoForge | 3.0.13 | [10118784](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/10118784) | [51892897089](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51892897089) `b2a76d9fe` · 1066 checks · 150 frames |
| 1.21.11 | Fabric | 2.15.12 | [7495066](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/7495066) | [51887380915](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887380915) `434001bb4` · 810 checks · 108 frames |
| 1.21.11 | NeoForge | 2.15.14 | [7728078](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/7728078) | [51888714951](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888714951) `46354c71d` · 827 checks · 112 frames |
| 26.1.2 | Fabric | 3.0.13 | [10118689](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/10118689) | [51886425041](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886425041) `ab6d2f852` · 1035 checks · 144 frames |
| 26.1.2 | NeoForge | 3.0.13 | [10118801](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/10118801) | [51892900259](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51892900259) `b2a76d9fe` · 1066 checks · 150 frames |
| 26.2 | Fabric | 3.0.13 | [10118706](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/10118706) | [51885440570](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885440570) `8b6b7157d` · 1035 checks · 144 frames |
| 26.2 | NeoForge | 3.0.13 | [10118829](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/10118829) | [51886428100](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886428100) `ab6d2f852` · 1035 checks · 144 frames |
| 26.3 | Fabric | 3.0.13 | [10118768](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/10118768) | [51886345939](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886345939) `ab6d2f852` · 1035 checks · 144 frames |
| 26.3 | NeoForge | 3.0.13 | [10118851](https://www.curseforge.com/minecraft/mc-mods/energized-power/files/10118851) | [51889934385](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51889934385) `f1216e221` · 1035 checks · 144 frames |

## Fluid cursor regression

After packet discovery changed on NeoForge, [1.21.1 at `f1216e221`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51889930813) recorded 1,044 passing checks and 22 failures. The newly registered meter receiver filled the tank and replaced the water bucket with an empty bucket, then called `broadcastChanges()` before returning. The detached menu synchronizer cleared this temporary cursor before the adapter copied it to the player. This lost the bucket. The four pump wells and the small tank each failed fill, drain and both server assertions. Each machine then failed to return the bucket. All three JEI transfers passed in that run.

The [payload API](../../docs/markdown/desktop_window_api.md) now provides `withNativeCursor` for synchronous actions that keep the same menu. A scoped guard preserves the native cursor during intermediate broadcasts. The callback receives a copy and the player keeps the original until successful return. The adapter commits the result only against a live session, leaving the publisher's update suppression untouched. A receiver exception preserves the cursor without undoing unrelated machine mutations. The Ars storage lectern's quick move also calls `broadcastChanges()` within its receiver, so its click path shares the guard. Navigation still has separate ownership rules.

At `b2a76d9fe` NeoForge 1.21.1 [51892897089](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51892897089) and NeoForge 26.1.2 [51892900259](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51892900259) each completed all 1,066 checks and 150 captures. This includes the 22 previously failing checks, the server's reading after every tank and pump interaction and all three JEI transfers. Each water bucket returned to the inventory after draining the selected well.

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

The desktop and original profiles stage JEI on Forge 1.20.1 and NeoForge 1.21.1, 1.21.11 and 26.1.2. Each requests an emerald block recipe without handing the player any emeralds. A successful transfer must update all nine ghosts and the preview, retain the original physical log and leave both cursors empty. Other focused profiles omit JEI to keep optional loading covered.

The next fixture selects the second recipe before transferring on Advanced and Elite. It reads the active index from the server block and verifies both backing grids directly because the publisher's screen getters depend on synchronized client fields. It then steps through the remaining empty recipes and wraps back to the log and four-plank preview. At `5e4aef6a7`, Forge 1.20.1 [51888419795](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888419795) original and [51888426432](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888426432) desktop passed the three-pattern cycle. NeoForge 26.1.2 [51888422980](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888422980) original and [51888429983](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888429983) desktop passed the same check and the seven-pattern Elite cycle. At `46354c71d`, NeoForge 1.21.11 [51888718379](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888718379) original and [51888714951](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888714951) desktop both show the number 2 over the active recipe control, all nine emeralds, the preview and the physical log in the first player cell. The five red machine cells match the original output-only slots.

## Hosted comparisons

The [frame reviewer](../../qa/atm/FrameReview.java) pairs captures with matching profile and module pins under `review-<original>-<desktop>`. It verifies the presence of each Energized Power frame, aligns machine artwork and independently measures the left-side rail and replacement I/O panel relative to the machine. It uses the native dimensions of each variant for loaded crafters, toggles and pump interactions. The guide page is measured without translation. JEI's two independent recipe browsers retain full-resolution sheets, with machine comparisons after transfer. Counts include animated content, hover and carried items. Review these differences in context.

| Target | Original | Desktop | Paired comparison | Exact machine bodies | Exact left rails | Exact guide pages |
|---|---|---|---|---|---|---|
| 1.20.1 Forge | [51886703338](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886703338) `9d78dbcce` | [51885838293](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885838293) | [51887616741](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887616741) `56e64c2bb` | 91/105 | 4/4 | 3/3 |
| 1.21.1 NeoForge | [51887056602](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887056602) `0e026286d` | [51885842283](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885842283) | [51888357869](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888357869) `370b59e09` | 119/142 | 7/7 | 3/3 |
| 1.21.11 NeoForge | [51888718379](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888718379) `46354c71d` | [51888714951](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888714951) | [51889924185](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51889924185) `f1216e221` | 91/105 | 4/4 | 3/3 |
| 26.1.2 NeoForge | [51886706782](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886706782) `9d78dbcce` | [51885850251](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885850251) | [51887800236](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887800236) `511bdc58e` | 117/142 | 7/7 | 1/3 |
| 26.1.2 NeoForge, second pattern | [51888422980](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888422980) `5e4aef6a7` | [51888429983](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888429983) | [51889927561](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51889927561) `f1216e221` | 116/142 | 7/7 | 3/3 |
| 26.2 Fabric | [51886412021](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886412021) attempt 2 `ab6d2f852` | [51885440570](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885440570) | [51887620145](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887620145) `56e64c2bb` | 118/139 | 7/7 | 3/3 |

The NeoForge 26.1.2 side panel explains the repeated difference of 2,592 body and 10,952 panel pixels on both I/O views. The centered pointer lands on the desktop Back side. It displays a tooltip over that cube and highlights the corresponding input and output in blue and orange. Two 18-unit highlights at 2× account for all 2,592 body pixels. The pointer sits in empty space on the original. All four pump wells stayed aligned, including the two moved from the lower row. Solar charge levels differed by up to 384 pixels and crafter states include the one-slot hover, carried log or JEI pointer.

The same 26.1.2 original's back capture showed page one while the desktop correctly showed the cover. Both clients observed the new page number. Each original navigation frame still showed the previous page, consistent with delayed rendering on the runner. The second-pattern comparison matched all three pages on NeoForge 26.1.2 even with the original six-tick settling interval. Later fixtures wait 14 stable ticks to reduce the chance of capturing a previous frame. The NeoForge 1.21.11 pair exercised that longer delay. Both second-pattern comparisons matched all 72,576 pixels of the Advanced Auto Crafter body after transfer.

A cross-check against the publisher's 3.0 classes found 18 distinct screens using the menu-relative fluid handler across 20 machine IDs. Tank count bounds match the four pump wells, two on each of the advanced crusher, advanced pulverizer, filtration plant and stone solidifier, and one on every other interactive route. Creative Fluid Tank uses its own position-based selection message. The later checks below exercise a tank, a two-gauge solidifier, the four-gauge pump, powered smelting and lectern use. These comparisons do not exercise custom recipe sets or simultaneous edits by multiple players.

At `8b6b7157d`, guide navigation passed in NeoForge 1.21.1 original [51885433775](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885433775) (143 frames) and Fabric 26.2 desktop [51885440570](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885440570) (1,035 checks and 144 captures). Both screens show the native page-one links, arrows and Done button. The original image has a highlighted forward arrow under the pointer. These are different targets, so they provide navigation evidence only. Fabric 26.2 original attempt [51886412021](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886412021) failed on an HTTP 403 from Gradle's distribution host before Minecraft started. Attempt 2 completed on the same revision, including the three matching guide frames above.

The competing recipe at `672cdf429` passed on the Forge 1.20.1 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885172111) (104 frames), NeoForge 26.1.2 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885181816) (140 frames) and Fabric 1.21.11 [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885178550) (804 checks and 105 captures). In the Advanced Auto Crafter comparison, the initial ghost log returned four oak planks, and the cycle button changed the result to four spruce planks. The physical log returned to the first inventory position. The ghost stayed in the upper-left pattern cell.

The initial release coverage at `5580072fe` used the Forge 1.20.1 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884191579) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884187827), Fabric 1.21.11 [51884194899](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884194899), NeoForge 1.21.1 [51884198334](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884198334) and Fabric 26.1.2 [51884202954](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884202954). Each 2.15 desktop recorded 784 checks and 101 captures. Each 3.0 desktop recorded 999 checks and 135 captures. These predate the competing recipe fixture. The Forge pump comparison retains the red missing-cobblestone warning below the socket and all three side controls, while moving the lower gauges beside the upper two. The loaded teleporter comparison keeps the matrix centered and drops only the inventory portion.

For this Forge pair, comparison [51886937041](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886937041) at `1337161a3` matched 94 of 99 EP bodies exactly after translation. All four measurements of the three-button furnace rail were identical. Each of the other five bodies was a crafter state differing by 1,024 pixels, the area of one hovered slot. The post-reload inventory was paired separately and the final world-only capture is desktop-specific.

The first NeoForge 1.21.11 JEI build [51885846443](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885846443) failed during compilation. The runtime bridge had gained the delegation method without opting into `RecipeBrowserNativeTransfer`. Revision `0e026286d` corrects that provider declaration. In [51887376875](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887376875) the basic crafter passed, but the two advanced actions each failed client and server state checks. The original split registration used `Class.getResource` on the compatibility module to test for an optional class in a different module. Revision `46354c71d` uses the actual mod class loader without running the class initializer.

The 26.1.2 NeoForge [earlier focused run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51168336520) at `ea903893` recorded 1,098 checks. At `bdb8ab01`, original [51176272812](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51176272812) and desktop [51176280141](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51176280141) filled and drained each advanced pump gauge while requiring exactly 1,000 mB to change in only the selected tank. The Fabric fixture reads EP's own millibucket conversion from its droplet wrapper. The 2.15 screens predate bucket transfer through meters and side I/O. The Creative Fluid Tank already had a separate fluid selector.

The [paired artifact](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51179623957) compared 135 states. In `pairs-001.png` the Advanced Auto Crafter has one bright native hovered slot on the bottom row. At 2× scale that accounts for 1,024 differing pixels, the same count reported for the other two crafters. In `pairs-028.png` the solar charge levels differ at the top of the red fill. The measured 64–192 pixels on tiers I–V correspond to one to three UI rows across a 16-unit meter. Tiers VI and VII matched. Those captures do not show a displaced grid or missing artwork. A moving fill level cannot establish timing equivalence.

## Processing and lectern use

At `9e9c57c03` Forge 1.20.1 ran [52023484705](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023484705) original
(115 captures) and [52023480699](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023480699) desktop (845 checks and 116 captures).
NeoForge 26.1.2 ran [52023492556](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023492556) original (157 captures) and
[52023488633](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023488633) desktop (1,104 checks and 158 captures).

* Start with an empty Powered Furnace. Precharge its actual server energy
  store and put two cobblestone in the player's first inventory cell.
  Transfer them through the UI. The server must spend power to cook them.
  Check the active process, visible progress and two stone in the output.
  Move both back to the player and verify the server balance, empty furnace
  slots and cursor. The charge step supplies test power and does not
  exercise a generator or cable network.
* Place the guide on an empty lectern, use it empty-handed, turn from the
  cover to the first page and take it back with the book's own button.
  Require the book back in the player's possession, an empty lectern and
  no stale window. The Forge captures preserve the full page, navigation
  arrows and take button.
* On 3.0, insert a water bucket into the Stone Solidifier's left meter and
  lava into the right one in separate transactions. Check 1,000 mB in the
  selected tank, zero in the other and the corresponding bucket on the
  cursor. Drain each with a right click. Read both client and server
  values. The 26.1.2 lava comparison retains the full orange fill at the
  right edge. These use the same source-coordinate projection as the
  single tank and the pump's relocated second row.

The paired reviews [52026010893](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026010893) and [52026014527](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026014527) used
`79e45ab74` to compare these two sets of game captures. Both lectern
pages matched in all 144,480 sampled pixels per frame. Both completed
furnace bodies matched in all 34,992 sampled pixels, as did the buttons
on their left. The running furnace differed by 0 pixels on 1.20.1 and
16 on 26.1.2. The solidifier differed by 180 pixels for water and 396 for
lava, returning to an exact match after each drain. The sampler compares
the translated working area. Animated contents and process timing can
change pixels within that area.

The Creative Fluid Tank uses a separate fluid-type selector on 2.15
and 3.0. Left-click the same meter first with water, then with the cursor
empty. The first click must leave a full bucket. Return it to its source
before clearing. Both sides must confirm the selected water and then
an empty type. In the Fabric 26.1.2 original [52026543073](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026543073) and
desktop [52026539675](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026539675), the first probe incorrectly expected an
initial quantity of zero. EP's `InfinityFluidStorage` retains
`Long.MAX_VALUE` droplets even while its fluid variant is blank.
Use the publisher's `isEmpty()` predicate for this infinite store.
Regular reservoirs still require exact millibucket quantities.

The selector passed on the following hosted clients.

| Target | Checkout | Original | Desktop | Checks / frames | Comparison |
| --- | --- | --- | --- | --- | --- |
| 1.20.1 Forge | `4da328d96` | [52026528924](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026528924) | [52026525078](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026525078) | 855 / 118 | [52027650235](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027650235) |
| 1.21.1 NeoForge | `4da328d96` | [52026536133](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026536133) | [52026532645](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026532645) | 1114 / 160 | [52027646662](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027646662) |
| 26.1.2 NeoForge | `4da328d96` | [52026550199](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026550199) | [52026546684](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026546684) | 1114 / 160 | [52027643099](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027643099) |
| 26.1.2 Fabric | `91b865d8d` | [52027600497](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027600497) | [52027597063](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027597063) | 1083 / 154 | [52029038628](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029038628) |

In the Forge and NeoForge comparisons the cleared tank matched all
34,992 sampled body pixels. The filled-state difference was 15,600
pixels for 1.20.1 and 1.21.1 and 2,060 for 26.1.2. In the 1.21.1 pair,
the desktop water appears brighter blue. The liquid height, gauge ticks,
frame and full bucket on the cursor align. The cleared state, completed
smelt body and guide page match in those three comparisons. Fabric
26.1.2 differs in 2,880 of the 34,992 selected-water pixels. Its cleared
state and all five 144,480-pixel guide and lectern comparisons match.

### Other publisher releases

The same processing, guide and selector scenarios exercise the remaining
eight publisher targets. The frame counts below refer to complete runs.
All twelve desktop targets passed the selector and smelting checks.

| Target | Desktop checkout | Original | Desktop | Desktop checks / frames | Comparison |
| --- | --- | --- | --- | --- | --- |
| 1.20.1 Fabric | `fccb54ae7` | [52030054268](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030054268) | [52030051130](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030051130) | 838 / 114 | [52032054888](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52032054888) |
| 1.21.1 Fabric | `fccb54ae7` | [52030060824](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030060824) | [52030057612](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030057612) | 1,083 / 154 | [52032058708](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52032058708) |
| 1.21.11 NeoForge | `fccb54ae7` | [52030067328](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030067328) | [52030064107](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030064107) | 855 / 118 | [52032062020](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52032062020) |
| 1.21.11 Fabric | `fccb54ae7` | [52030074109](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030074109) | [52030070529](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030070529) | 838 / 114 | [52032065607](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52032065607) |
| 26.2 NeoForge | `dd23e020e` | [52030262210](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030262210) | [52030258761](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030258761) | 1,083 / 154 | [52032068746](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52032068746) |
| 26.2 Fabric | `dd23e020e` | [52030268947](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030268947) | [52030265819](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030265819) | 1,083 / 154 | [52032072319](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52032072319) |
| 26.3 NeoForge | `dd23e020e` | [52032040624](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52032040624) at `ff104faee` | [52030272705](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030272705) | 1,083 / 154 | [52034481192](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034481192) |
| 26.3 Fabric | `dd23e020e` | [52032044258](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52032044258) at `ff104faee` | [52030280080](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030280080) | 1,083 / 154 | [52034484806](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034484806) |

All six comparisons at `ff104faee` matched the five guide and lectern
frames and the cleared tank. The completed smelting panel matched
exactly except for 16 of 34,992 sampled pixels on Fabric 26.2.
Fabric 1.20.1 shows the same lighter desktop water tint as the earlier
Forge-family comparison. Both captures show the red reference lines,
full-height water and full bucket on the cursor. On NeoForge 26.2
the fourth pump well moves from lower right to far right. The four
sets of tick marks, controller strip, relative target and missing material
warning stay legible. Empty wells also have a blue background, so
the scripted checks read all four amounts from both menus and verify
that only the selected well changes by 1,000 mB.

The first 26.3 originals [52030276055](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030276055) and [52030283522](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030283522) stopped at
the first pump fill after 41 frames. They sent the older numeric mouse
button codes. After switching the reference fixture to Minecraft's
left and right button constants in `ff104faee`, both originals completed
all 153 frames. Both comparisons at `593073be2` matched all five
guide and lectern frames and every pixel of the cleared selector.
The fourth well differed in 8 of 58,320 body pixels on NeoForge
and 28 on Fabric. The completed smelting panel differed by 16
pixels on NeoForge and matched on Fabric.
