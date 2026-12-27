# Waystones

ATM10 8.8 and ATM11 1.0.0 ship `inventoryButton = ""`. Installing SIU leaves the opt-in button off. The [isolated profiles and publisher file IDs](../../qa/atm/README.md#optional-waystones-inventory-launcher) cover six Minecraft releases, each with the audited Waystones release on Fabric and on Forge or NeoForge. Only the test instance opts in, seeds the destination and uses a short travel cooldown. The two NeoForge pack targets retain the pack's original Waystones and Balm binaries, plus Shogi for ATM11.

## Ownership and opening paths

* The [Character attachment](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/WaystoneButton.java) uses the original publisher button and callbacks. Its portrait position follows the configured survival and creative offsets, clamped to protect equipment and other controls. The tested creative override of (82, 27) maps to (52, 54). The default visibility setting, charges, activation list and network requests belong to Waystones.
* The 1.20.1 launcher opens `waystone_selection`. Later launchers use `inventory_selection`. The destination selector, its group controls, the confirmation prompts and the name editor retain their original screens. The editor menu is `waystone_settings` on 1.20.1 and `waystone` on later versions. The [native-only list](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/NativeOnlyMenus.java) also matches the available sharestone, scroll, warp stone, portstone and administrative selectors across these releases. Static menu coverage does not demonstrate every item or group action.
* The legacy Warp Plate and the newer Manage Modifiers screen contain real item sockets. Their [shared layout](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/WaystoneLayout.java) keeps the five native cells and connecting artwork in one region, above a separate SIU inventory. The UUID-derived Galactic identifier remains visible at the right. Its letters and colour vary between worlds.

The publisher archives for all 12 targets contain the same `inventory_button.png` (SHA-256 prefix `3dc52840afcc9502`). The menu texture `warp_plate.png` in 14.1.21 and `waystone_modifiers.png` on later releases also match (`f40ff8762ab9876f`). The separate 14.1.21 JEI recipe texture is not the menu background. These matches justify sharing the crop. The button rules, editor fields, menu names and server transitions still need release-specific checks.

## Findings

The [original 26.1.2 screen](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878926789) showed an eight-glyph identifier starting at native x = 123. The [first populated desktop comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878923638) started the crop at x = 125, removing part of the first glyph. The shared crop includes the whole identifier and shadow. Geometry coverage checks that the sockets and label survive without pulling the old title or player slots into the body.

The 1.21.1 Fabric and 26.1.2 NeoForge pilots [51878929840](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878929840) and [51878923638](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878923638) reached the hosted modifier inventory from the native editor. Both successfully moved a diamond into and back out of a socket. After close, the desktop was gone but the client still held a native menu. Capturing a native `ServerPlayer.openMenu` before vanilla executed also skipped the displaced menu's normal close. Core now closes a displaced native menu after validating the replacement and before publishing its new session. It preserves the separate desktop transition path and excludes a temporarily bound desktop menu. Vanilla retains its own cursor return, inventory synchronization and close packet.

The expanded 1.20.1 test puts three gold ingots on the editor cursor and asks the server to open a barrel through `ServerPlayer.openMenu`. It repeats the handoff through Balm's actual Warp Plate provider. Both client and server must see three returned ingots, an empty cursor and the player inventory as the bound menu after each switch. Fabric passed both. Forge [51880706703](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880706703) passed the barrel, then failed **both** handoff checks through Balm. Its later close and cursor cleanup checks also failed. The initial Forge run [51880065014](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880065014) passed the first 89 stages, before the two explicit handoffs were added.

Two Compatibility hooks intercepted Forge's extended opener before its own cleanup. The Create hook was active even without Create. The Sophisticated hook could intercept the same method when installed. Core now owns Forge's extended opener. Ordinary calls use the actual constructed menu and opening bytes. A replacement first validates the new desktop menu and uses the normal native close for a displaced editor. An authenticated desktop transition keeps its existing owner until Core commits the replacement. A detached API session does not assume that its caller intends to replace a native screen. Fabric's Porting Lib has a distinct entry point. The Forge test additionally keeps a two-ingot desktop cursor and an oak log in the 2×2 crafting grid while opening the Warp Plate. Forge normally removes the player menu here, which would return both stacks prematurely.

On Fabric 26.3 [51880614530](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880614530), the fixture typed `CourtyardAtrium`. The SDL edit box reads a translated keycode for Backspace and End, while the confirmation shortcut reads the physical key. The [hosted keyboard helper](../../functional-tests/src/main/java/org/siu/fixture/CreativeInput.java) now uses the release's input constants and translates SDL scancodes for editing. The assertion still requires the exact name `Atrium`, the native editor closing, and the updated activation list on both sides.

The 26.3 NeoForge attempt [51881619746](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51881619746) passed renaming but failed the first original-button assertion. The log shows Balm registering `waystones:common` as `LOCAL`. FancyModLoader 12.0.12 names the config using that lowercased type. The isolated profile now writes `config/waystones-local.toml` on this target. Fabric 26.3 and all earlier targets continue to use `waystones-common.toml`. No pack settings are changed.

The original and SIU fixtures use Waystones' list synchronization after server activation. Omitting it had left the client unaware of Courtyard even though some selectors could read it from the server. The test starts with five levels, cancels a named return, pays for nearest travel in survival and checks both positions. On 26.x the selector can open while a cooldown is active. The destination row owns the countdown. On the earlier releases the launcher itself rejects early use. The profiles check recovery without changing the normal pack rules.

## Hosted evidence

Older verification covered the original buttons on NeoForge [51136245433](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51136245433) and [51134586809](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51134586809) and placement tests [51133496048](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51133496048). The first paid journey on Forge [51878917158](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878917158) passed 69 steps on `7c69b5cde`, including the editor and the one-level charge. Its [original comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878920423) predates the added Warp Plate case.

The [geometry suite](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880233156) ran five tests on `7b48c4bdb`, including the full eight-glyph rectangle, all socket bounds and exclusion of the player inventory and duplicate title. All five passed. Additional captures below are from GitHub's isolated integrated server. Desktop stage counts include setup and teardown and exclude the capture records. A dash indicates no separate original launch on that target. Every desktop profile also captures the publisher's original inventory button in game before opening the SIU Character window.

| Target | Original run and revision | Desktop run and revision | Passed desktop stages |
| --- | --- | --- | ---: |
| 1.20.1 Fabric | — | [51880709972](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880709972) `6eb66449f` | 109 |
| 1.20.1 Forge | [51880068352](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880068352) `fb01715a5` | [51882285958](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51882285958) `64b441bec` | 114 |
| 1.21.1 Fabric | [51878933064](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878933064) `7c69b5cde` | [51880062045](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880062045) `fb01715a5` | 90 |
| 1.21.1 NeoForge | — | [51880589086](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880589086) `deb322b1c` | 90 |
| 1.21.11 Fabric | — | [51880600387](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880600387) `deb322b1c` | 90 |
| 1.21.11 NeoForge | [51881216280](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51881216280) `6aa035e7e` | [51880596358](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880596358) `deb322b1c` | 90 |
| 26.1.2 Fabric | — | [51880592218](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880592218) `deb322b1c` | 92 |
| 26.1.2 NeoForge | [51878926789](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878926789) `7c69b5cde` | [51880058791](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880058791) `fb01715a5` | 92 |
| 26.2 Fabric | — | [51880608365](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880608365) `deb322b1c` | 92 |
| 26.2 NeoForge | — | [51880605147](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880605147) `deb322b1c` | 92 |
| 26.3 Fabric | — | [51881616105](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51881616105) `864333861` | 92 |
| 26.3 NeoForge | — | [51883085693](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883085693) `bcd1c6db0` | 92 |

The 1.20.1 Forge captures show the native Warp Plate recipe with four active outer cells, ongoing attunement, an attuned shard at the centre and the diamond inserted above it from a separate player inventory. The corrected 1.21.1 Fabric capture shows the full eight-glyph identifier and the three gold ingots returned when the editor yielded to the hosted sockets. The 26.1.2 NeoForge capture shows the separate inventory, diamond in the upper socket and the original connector artwork. Both journeys exercised a keyboard rename to Atrium after closing, with a server read and a client activation-list check.

On 1.21.11 the wider name field and lack of the 1.21.1 pencil button match the original. The visibility selector, Manage Modifiers icon and Save button retain their positions. The 26.2 Fabric cooldown capture shows the red countdown inside the disabled Courtyard row. Its NeoForge counterpart retains the five connected modifier sockets and the entire green identifier. The 26.3 Fabric rerun preserves the connector artwork, upper diamond and all three returned ingots in the hotbar.

## Extended menu regression checks

On NeoForge the two-argument `ServerPlayer.openMenu` also carries the publisher's opening bytes. Every supported release already has a [Core hook](../../versions/1.21.1/fabric/src/main/java/com/salts_inventory_update/mixin/server/ServerPlayerMixin.java) for this exact overload. A second hook was enabled whenever Sophisticated loaded. Its broad selector also matched unrelated mods. Depending on which hook ran first, this allowed an opening to bypass native cleanup or a rejected provider to run again against the temporarily bound menu.

Only Core now handles this overload. A rejected request outside an authenticated transition still falls through to the normal loader. During a transition, the hook returns an empty result to keep the existing session. The separate Fabric Sophisticated player extension remains necessary because its target method is different. Three unregistered 26.x AE2 copies of the NeoForge hook were also removed. The common, navigation and native patch configurations do not register them, and both AE2 plugins return no extra mixins. The AE2 builders, packet routes and native screen patches remain in place.

The Forge correction in `64b441bec` passed the expanded [51882285958](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51882285958) test with all 114 stages and 13 captures. The launch log now shows the Core opener and Quark's distinct two-argument feeding trough hook. The Forge tanks and vehicles run [51882289795](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51882289795) passed 170 stages. The fluid tooltip reads 1,000 mB out of 8,000 mB, and the moving barrel's Settings page retains its contents, side controls and separate player inventory. The separate mounted storage run [51882293148](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51882293148) passed 65 stages.

The NeoForge storage profiles exercise the decline while a real Sophisticated tank or moving barrel is live. The harness uses the loader overload inside an authorized transition to request a vanilla lectern, which is not a desktop window. It requires one factory invocation, an empty result, the same owner inside the transition and the normal inventory binding afterward. The client must retain the original window. Subsequent transfers and settings actions still use that owner.

All five NeoForge runs below passed on `47a79654a`, including the server and client rejection checks. Counts include the existing storage interactions in each profile.

| Minecraft | Owner during rejection | Hosted run | Passed stages | Captures |
| --- | --- | --- | ---: | ---: |
| 1.21.1 | Tank | [51882712332](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51882712332) | 173 | 26 |
| 1.21.11 | Moving barrel | [51882719047](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51882719047) | 87 | 14 |
| 26.1.2 | Tank | [51882715678](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51882715678) | 193 | 28 |
| 26.2 | Tank | [51882722204](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51882722204) | 69 | 9 |
| 26.3 | Tank | [51882725635](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51882725635) | 69 | 9 |

## Shogi cooldowns and rule editing

Waystones 26.x uses Shogi for its cooldown rules. The paid warp retains
its one-level charge, ten-second timer and normal expiry. The red
countdown appears in the Courtyard destination row. The checks reject a
second journey while it is active and require recovery after 210 ticks.
These [isolated profiles](../../qa/atm/waystones.py) use the following
[publisher files](../../qa/atm/waystones.json) and [ATM11 lock](../../qa/atm/pack11.json).

| Target | Shogi release | CurseForge | Hosted file | Timed warp |
| --- | --- | --- | --- | --- |
| 26.1.2 Fabric | 26.1.2.12 | [8978485](https://www.curseforge.com/minecraft/mc-mods/shogi/files/8978485) | [u9XumgCL](https://modrinth.com/mod/bi4iCmsw/version/u9XumgCL) | [51880592218](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880592218) |
| 26.1.2 NeoForge | 26.1.2.12 | [8978486](https://www.curseforge.com/minecraft/mc-mods/shogi/files/8978486) | ATM11 file 8978486 | [51880058791](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880058791) |
| 26.2 Fabric | 26.2.0.8 | [8978488](https://www.curseforge.com/minecraft/mc-mods/shogi/files/8978488) | [kjPMnetX](https://modrinth.com/mod/bi4iCmsw/version/kjPMnetX) | [51880608365](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880608365) |
| 26.2 NeoForge | 26.2.0.8 | [8978487](https://www.curseforge.com/minecraft/mc-mods/shogi/files/8978487) | [UCEWNmEF](https://modrinth.com/mod/bi4iCmsw/version/UCEWNmEF) | [51880605147](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880605147) |
| 26.3 Fabric | 26.3.0.3 | [8978492](https://www.curseforge.com/minecraft/mc-mods/shogi/files/8978492) | [9gkJoFhj](https://modrinth.com/mod/bi4iCmsw/version/9gkJoFhj) | [51881616105](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51881616105) |
| 26.3 NeoForge | 26.3.0.3 | [8978491](https://www.curseforge.com/minecraft/mc-mods/shogi/files/8978491) | [wFw6qDQV](https://modrinth.com/mod/bi4iCmsw/version/wFw6qDQV) | [51883085693](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883085693) |

The NeoForge archives match the hosted SHA-512 pins. Fabric packaging
differs between distribution sites, but every member has identical
contents within each target pair. Across all six releases these files
have identical SHA-256 digests, shown with their first 16 digits.

| File | SHA-256 prefix |
| --- | --- |
| `net/blay09/mods/shogi/common/command/ShogiCommand.class` | `4246e7324cd7c2b6` |
| `net/blay09/mods/shogi/common/effect/server/cooldown/ShogiCooldowns.class` | `574accb2ac32e4be` |
| `net/blay09/mods/shogi/common/effect/server/cooldown/ShogiCooldownsAccess.class` | `660940d3bf45cb57` |
| `assets/shogi/lang/en_us.json` | `12eb8424e7b0198f` |

[ShogiCooldown](../../functional-tests/src/main/java/org/siu/fixture/ShogiCooldown.java)
enters the game-master commands in chat with `@s` as the target, using
the separate key `siu:journey_probe`. Set and Add each apply 120 seconds.
Reset removes that key alone. The probe checks each translated response
and the remaining server ticks before proceeding with the paid journey.
In the original clients [52048805535](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048805535) and [52048812834](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048812834)
on `d64483807`, chat showed the command, duration and affected player
count. Desktop attempts [52048802019](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048802019) and [52048809169](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048809169)
received the same first reply but timed out. They resolved the expected
translation during startup. The observer now resolves it when comparing
the live chat messages, after language resources have loaded.

Waystones 26.2 and 26.3 register a Balm settings screen using Shogi's
`RuleEditBox`. Its structure and the popup key bindings differ between
those releases, but each version has identical Fabric and NeoForge
implementations of the editor and popups. The 26.1.2 jars lack these
controls.

The [editor probe](../../functional-tests/src/main/java/org/siu/fixture/ShogiEditor.java)
opens the Waystones settings factory, searches for `warp requirements`
and edits the inventory rule. The suggestion selects `cooldown_cost`.
Completing the token and typing an opening parenthesis shows the
identifier and duration parameters. Escape cancels the draft. Reopening
shows the original three-point cost again. No custom rule is saved.
Across matching captures the two rules, selected suggestion, parameter
help and reopened text remain in the publisher's settings screen.

| Target | Original | Desktop | Desktop checks / frames |
| --- | --- | --- | ---: |
| NeoForge 26.1.2, commands | [52048805535](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048805535) | [52049783465](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049783465) | 110 / 18 |
| Fabric 26.3, commands and editor | [52049808942](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049808942) | [52049805683](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049805683) | 122 / 23 |
| NeoForge 26.2, commands and editor | [52049802735](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049802735) | [52050778182](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52050778182) | 122 / 23 |

The 26.1.2 and 26.3 desktops and both editor originals ran at `c67de9cbf`.
The NeoForge 26.2 desktop ran at `7bbe35614` after correcting an
unrelated Modular Routers build failure. The paired reviews are
[52050527572](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52050527572) (26.1.2), [52051718364](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051718364) (26.2) and [52050531184](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52050531184) (26.3).


## Coverage limits

These isolated launches exercise an integrated server and one player. They do not establish dedicated-server behaviour, custom server rules, cross-dimensional travel, simultaneous edits by several players or every destination-group command. The two full packs keep their own disabled launcher setting.
