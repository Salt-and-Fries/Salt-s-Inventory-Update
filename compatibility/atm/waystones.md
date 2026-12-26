# Waystones

ATM10 8.8 and ATM11 1.0.0 ship `inventoryButton = ""`. Installing SIU leaves the opt-in button off. The [isolated profiles and publisher file IDs](../../qa/atm/README.md#optional-waystones-inventory-launcher) cover six Minecraft releases, each with the audited Waystones release on Fabric and on Forge or NeoForge. Only the test instance opts in, seeds the destination and uses a short travel cooldown. The two NeoForge pack targets retain the pack's original Waystones and Balm binaries, plus Shogi for ATM11.

## Ownership and opening paths

* The [Character attachment](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/WaystoneButton.java) uses the original publisher button and callbacks. Its portrait position follows the configured survival and creative offsets, clamped to protect equipment and other controls. The tested creative override of (82, 27) maps to (52, 54). The default visibility setting, charges, activation list and network requests belong to Waystones.
* The 1.20.1 launcher opens `waystone_selection`. Later launchers use `inventory_selection`. The destination selector, its group controls, the confirmation prompts and the name editor retain their original screens. The editor menu is `waystone_settings` on 1.20.1 and `waystone` on later versions. The [native-only list](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/NativeOnlyMenus.java) also matches the available sharestone, scroll, warp stone, portstone and administrative selectors across these releases. Static menu coverage does not demonstrate every item or group action.
* The legacy Warp Plate and the newer Manage Modifiers screen contain real item sockets. Their [shared layout](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/WaystoneLayout.java) keeps the five native cells and connecting artwork in one region, above a separate SIU inventory. The UUID-derived Galactic identifier remains visible at the right. Its letters and colour vary between worlds.

## Findings

The [original 26.1.2 screen](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878926789) showed an eight-glyph identifier starting at native x = 123. The [first populated desktop comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878923638) started the crop at x = 125, removing part of the first glyph. The shared crop includes the whole identifier and shadow. Geometry coverage checks that the sockets and label survive without pulling the old title or player slots into the body.

The 1.21.1 Fabric and 26.1.2 NeoForge pilots [51878929840](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878929840) and [51878923638](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878923638) reached the hosted modifier inventory from the native editor. Both successfully moved a diamond into and back out of a socket. After close, the desktop was gone but the client still held a native menu. Capturing a native `ServerPlayer.openMenu` before vanilla executed also skipped the displaced menu's normal close. Core now closes a displaced native menu after validating the replacement and before publishing its new session. It preserves the separate desktop transition path and excludes a temporarily bound desktop menu. Vanilla retains its own cursor return, inventory synchronization and close packet.

The original and SIU fixtures use Waystones' list synchronization after server activation. Omitting it had left the client unaware of Courtyard even though some selectors could read it from the server. The test starts with five levels, cancels a named return, pays for nearest travel in survival and checks both positions. On 26.x the selector can open while a cooldown is active. The destination row owns the countdown. On the earlier releases the launcher itself rejects early use. The profiles check recovery without changing the normal pack rules.

## Hosted evidence

Older verification covered the original buttons on NeoForge [51136245433](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51136245433) and [51134586809](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51134586809) and placement tests [51133496048](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51133496048). The first paid journey on Forge [51878917158](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878917158) passed 69 steps on `7c69b5cde`, including the editor and the one-level charge. Its [original comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878920423) predates the added Warp Plate case.

The [geometry suite](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880233156) ran five tests on `7b48c4bdb`, including the full eight-glyph rectangle, all socket bounds and exclusion of the player inventory and duplicate title. All five passed. Additional captures below are from GitHub's isolated integrated server. Desktop stage counts include setup and teardown and exclude the capture records.

| Target | Original run and revision | Desktop run and revision | Passed desktop stages |
| --- | --- | --- | ---: |
| 1.20.1 Forge | [51880068352](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880068352) `fb01715a5` | [51880065014](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880065014) `fb01715a5` | 89 |
| 1.21.1 Fabric | [51878933064](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878933064) `7c69b5cde` | [51880062045](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880062045) `fb01715a5` | 90 |
| 26.1.2 NeoForge | [51878926789](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878926789) `7c69b5cde` | [51880058791](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880058791) `fb01715a5` | 92 |

The 1.20.1 Forge captures show the native Warp Plate recipe with four active outer cells, ongoing attunement, an attuned shard at the centre and the diamond inserted above it from a separate player inventory. The corrected 1.21.1 Fabric capture shows the full eight-glyph identifier and the three gold ingots returned when the editor yielded to the hosted sockets. The 26.1.2 NeoForge capture shows the separate inventory, diamond in the upper socket and the original connector artwork. Both journeys exercised a keyboard rename to Atrium after closing, with a server read and a client activation-list check.

## Coverage limits

These isolated launches exercise an integrated server and one player. They do not establish dedicated-server behaviour, custom server rules, cross-dimensional travel, simultaneous edits by several players or every destination-group command. The two full packs keep their own disabled launcher setting.
