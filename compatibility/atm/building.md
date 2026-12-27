# Building tools, world overlays and settings

`building` and `reference-building` install the same publisher artifacts from [the audited releases](route-files.csv). The reference client runs without SIU. The tests move from Creative to survival in the same world and use real mod-list configuration factories with a pause screen as their parent. They exercise the paths inside an integrated client and server. Full-pack key remaps and multiplayer latency need separate evidence.

## What the player sees

* **Measurements** adds its tape to Tools and Utilities. The search result transfers to the hotbar. The test uses the tape on a block, aims two blocks away and uses it again. It checks the publisher's unfinished and finished boxes, including the 1 × 1 × 3 bounds. The yellow outline remains in the world when the player opens and closes inventory. Vanilla dims the world behind the inventory. SIU keeps the world visible around the smaller movable inventory. Switching to the building block clears the box.
* **Bridging Mod** owns the world target and placement preview. A normal ray must miss at the test gap. With one cobblestone in hand, the assist finds a target. Its registered toggle removes the target, leaves air intact and displays the disabled message. Re-enabling finds it again. Holding Use fills the near end of the gap. The server must see exactly that block and an empty hand and cursor. The HUD, off message and placed block match the original captures.
* **Additional Lights** adds a Creative category. Global Search finds the Soul Wand. Holding Shift replaces its hint with the publisher's instructions. Release restores the hint. A successful pickup and placement leave the wand in the designated hotbar slot on both sides. The blue category label in global results follows each loader. Forge and NeoForge mark the category itself searchable and omit that label. Fabric retains it. The [first 1.21.1 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52102626432) exposed an incorrect expectation of a label on all loaders. The revised check requires its absence where the loader omits it. The indexed 1.20.1 release is Forge only.

## Category controls in Additional Lights 3.x

The publisher adds two buttons to `CreativeModeInventoryScreen` beside the tab's search box. An SIU inventory has its own Creative grid, so those screen-specific controls were missing. The Compatibility attachment uses the original button factory, icon styles, localized hover text, saved flags and sorting routines. It reserves a 30-pixel strip immediately before the editor. The controls receive input only in their own tab. SIU keeps its own tab positions and title controls. Its fixed grid leaves the hotbar on the HUD.

Core exposes one opt-in [Creative category contract](../../docs/markdown/desktop_window_api.md). The loader owns the category index where one exists. On Fabric the publisher's category filters the global search by membership. Ordering starts with a private list of the matching entries, sorts colors inside each type group and then reverses the groups when enabled. The native tab contents remain untouched. The window reuses its ordered view until the source, query, catalog generation, owner or settings change.

The checks compare every entry, including offscreen rows. They scroll, reverse the groups, require the scroll offset to reset, sort colors, open an ordinary tab, return to the lights, filter to one wand and restore the original full order. The tests also inspect the publisher's `additional_lights_client.json` at each setting change. Reopening a tab proves in-session persistence. Checking the file confirms the saved flags without claiming a separate game restart.

The [first 26.3 reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52104657706) showed why a physical input check matters. Legacy button 0 was accepted by both the initial SIU attachment and its own probe, but SDL left is 1. Both now use the platform's left-button constant. The earlier desktop run is excluded from acceptance.

## Registered settings

Bridging opens its actual YACL screen, including its Features, Visuals, Fixes and Debug tabs. Measurements uses the loader's configuration system on NeoForge and Forge Config API Port on Fabric 26.x. Its 1.20.1 Forge build does not register a configuration menu. Fabric 26.x Additional Lights offers a dedicated fire-crafting switch. The test changes the visible switch, cancels, reopens it and requires its original value. Each settings screen must return to the same parent. SIU also checks Core's entry and, on Fabric, Compatibility's entry. Both Fabric entries show the same SIU settings and return without losing the game. This tests registered factories directly, not navigation through every mod list or changing all options.

In the 1.21.1 NeoForge and 26.2 Fabric section screens, selecting Client opens the two color selectors, Text Size, Line Width and Line Width Max. The probes require each label to have an active control beside it and return one level at a time. The paired frames show matching yellow color selections, numeric boxes, a width slider and the Undo, Reset and Done buttons. The test leaves these values untouched.

The later runs exercise Cloth Config through its own registered demo. Both the collapsed and expanded frames show the same fields, key bindings, color swatches, reset buttons, search and footer. Toggling the narrow left strip expands the publisher's category tree and moves the form right. The test checks both the expanded state and the physical position of the divider, then collapses it and leaves without saving.

On Fabric 26.x the same runs also enter `/config showfile measurements CLIENT` in chat. The probe requires a new message with an `OPEN_FILE` segment labelled `measurements-client.toml` and a target ending in that same filename. It leaves the link unopened. The 26.1.2 pair confirms matching feedback and the same five fields in the port's editor.

## Forge Config API Port on Fabric

The six paired artifact receipts match the SHA-512 of the selected port file on both sides. The first three pairs reuse Dank Storage and [Elevator](elevators.md) so a real mod provides the registered file. Both the chat input and reply were compared. The command name and case of the type argument follow the respective releases. The link must use the matching lower-case filename, including the `.toml` extension.

| Client and file | Original | SIU | Commit | Original frames | SIU checks / frames |
|---|---|---|---|---:|---:|
| 1.20.1 / 7260491 | [52108271669](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52108271669) | [52108267872](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52108267872) | `57e6eab3c` | 18 | 139 / 19 |
| 1.21.1 / 7213608 | [52108279211](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52108279211) | [52108275381](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52108275381) | `57e6eab3c` | 13 | 45 / 14 |
| 1.21.11 / 7337130 | [52108286359](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52108286359) | [52108282813](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52108282813) | `57e6eab3c` | 13 | 45 / 14 |

The commands were `/config showfile dankstorage client`, `/config elevatorid server` and `/config showfile elevatorid SERVER` respectively. The Measurements cases below cover 26.1.2 file 8218664, 26.2 file 8292030 and 26.3 file 8938808. The 26.3 command runs before the first tape use, including in the settings-first comparison.

## Forge Config API Port on NeoForge

These five library releases do not register a player-facing screen in a normal installation. The only class referring to a screen in each indexed archive is `ForgeConfigAPIPortNeoForgeClient`. There are no bundled archives or independent menu, key or command registrations. The release identities match [the recorded SHA-512 values](route-files.csv).

| NeoForge target | File | Why the sample settings screen does not apply |
|---|---|---|
| 1.21.1 | [7213611](https://www.curseforge.com/minecraft/mc-mods/forge-config-api-port/files/7213611) | `includeTestConfigs()` returns false. |
| 1.21.11 | [7337129](https://www.curseforge.com/minecraft/mc-mods/forge-config-api-port/files/7337129) | `setupDevelopmentEnvironment` exits on a production loader. |
| 26.1.2 | [8218662](https://www.curseforge.com/minecraft/mc-mods/forge-config-api-port/files/8218662) | Same environment check. |
| 26.2 | [8292028](https://www.curseforge.com/minecraft/mc-mods/forge-config-api-port/files/8292028) | Same environment check. |
| 26.3 | [8938806](https://www.curseforge.com/minecraft/mc-mods/forge-config-api-port/files/8938806) | Same environment check. |

The later versions check `NeoForgeCommonAbstractions.isDevelopmentEnvironment` before registering an `IConfigScreenFactory`. Both a non-production loader and the explicit `forgeconfigapiport.isDevelopmentEnvironment` system property are required. The hosted development clients leave the property unset. The [1.21.11 probe](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52110277919) first assumed the loader alone would enable the sample. The [26.3 probe](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52110300323) also assumed a `SERVER` category, renamed to `SYNCED` in this loader. The new check loads the real port registry, inspects every runtime category for its sample file and independently checks the loader for its screen factory. Other mods can still offer their own configuration screens through NeoForge. The Fabric releases have distinct client code and need their own evidence.

## Paired GitHub runs

| Client | Original | SIU | Commit | Original frames | SIU checks / frames |
|---|---|---|---|---:|---:|
| 1.20.1 Forge | [52104762000](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52104762000) | [52104758599](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52104758599) | `cf8389763` | 17 | 57 / 19 |
| 1.21.1 NeoForge | [52104755150](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52104755150) | [52104751754](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52104751754) | `cf8389763` | 18 | 59 / 20 |
| 26.1.2 Fabric | [52105294938](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52105294938) | [52105289730](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52105289730) | `75c5e2f68` | 24 | 77 / 27 |
| 26.2 Fabric | [52104768738](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52104768738) | [52104765544](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52104765544) | `cf8389763` | 24 | 75 / 27 |
| 1.21.1 NeoForge, client fields | [52106215042](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52106215042) | [52106211447](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52106211447) | `a0e46a211` | 19 | 61 / 21 |
| 26.2 Fabric, client fields | [52106221687](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52106221687) | [52106218510](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52106218510) | `a0e46a211` | 25 | 83 / 28 |
| 26.3 NeoForge | [52105446136](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52105446136) | [52105442631](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52105442631) | `d487dc538` | 24 | 76 / 26 |
| 1.20.1 Forge, Cloth | [52107204021](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52107204021) | [52107200397](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52107200397) | `46f39cb14` | 20 | 62 / 22 |
| 1.21.1 NeoForge, Cloth | [52107211703](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52107211703) | [52107207583](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52107207583) | `46f39cb14` | 22 | 66 / 24 |
| 26.1.2 Fabric, Cloth and file link | [52107662465](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52107662465) | [52107658429](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52107658429) | `504d437ec` | 30 | 89 / 33 |
| 26.2 Fabric, Cloth and file link | [52107746447](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52107746447) | [52107669855](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52107669855) | `8d2471ba7 / 504d437ec` | 30 | 93 / 33 |
| 26.3 NeoForge, Cloth | [52107654770](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52107654770) | [52107650591](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52107650591) | `504d437ec` | 28 | 83 / 30 |
| 26.3 Fabric, settings first | [52108445458](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52108445458) | [52108441891](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52108441891) | `fe72936c2` | 30 | 95 / 33 |
| 1.20.1 Fabric | [52109813401](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109813401) | [52109809988](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109809988) | `d0460ac20` | 17 | 56 / 20 |
| 1.21.1 Fabric | [52109820405](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109820405) | [52109816909](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109816909) | `d0460ac20` | 21 | 68 / 24 |
| 1.21.11 Fabric | [52109827171](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109827171) | [52109823983](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109823983) | `d0460ac20` | 22 | 70 / 25 |
| 1.21.1 NeoForge, Config API Port | [52110270351](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52110270351) | [52110266839](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52110266839) | `7bc6ce71a` | 22 | 69 / 24 |
| 1.21.11 NeoForge, Config API Port | [52110923293](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52110923293) | [52110919872](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52110919872) | `ceb42125a` | 23 | 71 / 25 |
| 26.1.2 NeoForge, Config API Port | [52110944606](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52110944606) | [52110940993](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52110940993) | `ceb42125a` | 28 | 82 / 30 |
| 26.2 NeoForge, Config API Port | [52110937722](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52110937722) | [52110933986](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52110933986) | `ceb42125a` | 28 | 86 / 30 |

The NeoForge runs show the five Measurements fields, the single fire-crafting switch on newer releases and the expanded Cloth Config settings on both clients. The port supplies no separate sample editor. The older Fabric pairs show the same expanded Cloth list, Measurements editor and bridge controls within each version. The 1.20.1 screens use the brown background. The two 1.21 versions dim the game behind them. Both clients finish with one block placed in the gap.

Earlier 26.1.2 NeoForge [52104647310](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52104647310) and [52103900842](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52103900842) show the original and SIU order buttons and the world, with 62 desktop checks and 23 desktop frames. These pilots preceded the mod-list controls and do not establish their behavior.

On 26.2 Fabric and 26.3 NeoForge, enabling the operator tab in the controlled world makes the SIU tab strip span two pages. The title now shows page arrows, the two order buttons, a scrolling text editor, the overflow menu and Close. In the returned category frame the two toggles are green and the editor is empty. Searching for Soul Wand returns one item and scrolls the query horizontally without covering an icon. The profile verifies the gaps and restores the operator-tab preference.

## Fabric 26.3 render failure

The [original run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52105452740) and [first desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52105449483) both stopped during the preview. Measurements 6.0.0 file 8907263 registers its submit-node callback after translucent terrain. Measuring a previously unused digit can upload a bitmap glyph. RenderPearl rejects this upload inside an open render pass. Both logs identify `MeasurementBox.drawText`, `Font.width` and `FrontendCommandEncoder.copyBufferToTexture`.

Compatibility redirects that registration only on Fabric 26.3 with the affected release and event. Fabric supplies the same level render context at `COLLECT_SUBMITS`, after creation of the pose stack and before preparation of the frame. The original callback still submits the measurement once. No digits are preloaded, and normal rendering errors remain visible. The failing original stays reproducible in `reference-building-26.3-fabric`.

On `504d437ec`, Fabric 26.3 [52107666255](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52107666255) completed 93 checks and 33 frames, including the previously crashing preview, finished tape, inventory, bridge, settings and file link. Fabric 26.2 [52107669855](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52107669855) completed the same 93 checks and 33 frames without the event change. Both show the yellow outline and a numeral at the lower edge. As in the 1.21.1 original, that close viewpoint crops the nearest number. These frames prove rendering resumed. They do not establish full label readability or a completed 26.3 Fabric original run.

The `fe72936c2` pair opened the settings before the tape. The original could then complete the preview. This order displays numeric options early and can warm the font atlas. It supplies a complete visual reference, while the cold preview remains the normal regression case. Both runs also moved the observer two blocks back and one block sideways after measuring, then returned to the original position before bridging. The matching frames show a yellow **1** beside the short edge and **3** centered under the long edge, clear of the hotbar. The annotations reappear intact after closing inventory. Both clients show identical Client fields, fire-crafting toggle and file-link feedback. The original first-use crash remains a publisher issue when SIU is absent.

With the original tape-first order restored, [52109452560](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109452560) on `c8d64c935` passed all 95 checks with 33 frames on Fabric 26.3. The cold SIU readout, inventory transition and one-block bridge match the complete settings-first reference. This is the regression run for the render-pass correction.

### NeoForge 26.3 field placement

On the initial reference [52110930307](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52110930307) the detail screen was active before its field positions were available. The shared probe now waits for the Line Color row to be positioned and still requires every editable field. Both clients at `43915d6ef` completed the scenario, original [52112009426](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52112009426) and desktop [52112005785](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52112005785) (86 checks and 30 frames). See [52112853775](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52112853775) for the paired views. The opt-in development sample and its factory were absent in the ordinary loader configuration.
