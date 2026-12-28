# MonoLib, PolyLib and CorgiLib

## What the existing dependent mods establish

I compared the retained fixture digests to [route-files.csv](route-files.csv) and checked the loaded mod IDs in the hosted results. All 16 selections below match the listed file exactly. Each linked feature report includes the comparisons and gameplay limits for the corresponding consumer.

- [Dis-Enchanting Table](disenchant.md) used MonoLib 4.1.2 on eight targets. Its tests exercise processing and transfers. The two 1.21.11 releases use MonoLib 3.2.0 and need separate evidence.
- [Steve’s Carts](steves.md) used PolyLib 2000.0.3-build.143 on Forge and 2100.1.0-build.183 on NeoForge. The cart data packet has to select the right detached menu. The cart and stationary machines are independent of a newly registered standalone panel.
- [Oh The Biomes We've Gone](inherited.md) used all six CorgiLib files for crafting, chest boats and native sign editing. There was no emergency notice in those captures.

| Client | MonoLib | PolyLib | CorgiLib |
|---|---|---|---|
| 1.20.1 Fabric | [51871840244](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871840244) | — | [51912460293](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912460293) |
| 1.20.1 Forge | [51871833266](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871833266) | [51370489805](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370489805) | [51912453526](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912453526) |
| 1.21.1 Fabric | [51871844090](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871844090) | — | [51912468320](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912468320) |
| 1.21.1 NeoForge | [51870584497](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870584497) | [51370483160](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370483160) | [51912217308](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912217308) |
| 1.21.11 Fabric | — | — | [51912475543](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912475543) |
| 1.21.11 NeoForge | — | — | [51912223994](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912223994) |
| 26.1.2 Fabric | [51871847406](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871847406) | — | — |
| 26.1.2 NeoForge | [51870587929](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870587929) | — | — |
| 26.3 Fabric | [51871851063](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871851063) | — | — |
| 26.3 NeoForge | [51871836739](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871836739) | — | — |

## Additional routes

The [libhooks profile](../../qa/atm/libhooks.py) groups the applicable libraries on each release. The [observer](../../functional-tests/src/main/java/org/siu/fixture/LibraryHooks.java) runs the same steps on a clean upstream client and an SIU client. The desktop checks that the player returns to the inventory menu with an empty cursor and no extra sessions. The SIU-only notice check deliberately carries an emerald during the interaction. The following cases are independent of the pack’s normal settings.

**MonoLib.** All ten supported files expose `/monolib data main_hand item_id`. The observer equips one diamond through the integrated server, types the command and checks the new chat component for both the item ID and the copy action with the matching value. It avoids changing the clipboard. The eight 4.1.2 files also expose a read-only `/monolib config get debug` query. The 3.2.0 command registry contains the data command alone. Neither 26.2 loader has a MonoLib release in the audited routes.

**PolyLib.** The observer acts as a small consumer with one button, a click count and a tooltip. PolyLib supplies the actual modular screen, button skin, hit test and tooltip drawing. The 1.x releases take a `GuiProvider` in the screen constructor. On 26.x the observer calls the real `ConfigPanelRegistry.registerModularGui` and opens the resulting entry. This case covers a registered module without a keyboard shortcut. The fixture does not add a settings screen to a shipped build.

**CorgiLib.** The Forge screen-init listener and Fabric after-init listener in 1.20.1 add an announcement widget. On Fabric 1.21.1 the listener calls `EmergencyAnnouncementScreen.createAlertWidget` and pressing the icon opens a separate screen. The matching NeoForge archive defines this factory but has no call to it. Both 1.21.11 archives lack that screen. Only the reachable widget paths use a temporary local announcement record. Its URL is an invalid example and the observer never clicks the external action, acknowledges a live notice or edits delivery preferences. After the sample it restores the original future and reopens an ordinary pause screen. Remote announcement delivery, opt-in chat announcements and server administration commands are outside this observation.

The first comparisons on `dd96be622` show the item ID in both command replies, the suggestions above the chat box and the same PolyLib tooltip advancing from zero to one click. The Forge pause menu also shows the red-bordered announcement at bottom right with separate Dismiss and Example actions. The ordinary pause menu is clear after restoration. These first profiles precede the inventory action check.

| Client | Revision | Original | SIU | SIU checks / frames |
|---|---|---|---|---|
| 1.20.1 Forge | `dd96be622` | [52119783367](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52119783367) | [52119779538](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52119779538) | 37 / 10 |
| 26.1.2 NeoForge | `dd96be622` | [52119799534](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52119799534) | [52119795848](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52119795848) | 30 / 8 |

## Inventory announcements

The publisher adds a child during screen initialization. The desktop draws and dispatches its own windows, so a child can exist without appearing or receiving clicks. Inventory probes [52121503562](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52121503562), [52121511182](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52121511182) and [52121496149](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52121496149) exposed this on both 1.20.1 clients and Fabric 1.21.1.

The [notice handler](../corgilib/src/main/java/com/salts_inventory_update/compat/corgi/DesktopNotice.java) finds the publisher's current child again after resize. The optional loader hooks paint it before the windows. A read-only `DesktopWorkspace.backgroundHit` query distinguishes three outcomes. A covering window or popup keeps its input. An exposed widget accepts an ordinary left click. A carried stack, drag or other blocked input cannot activate the notice or fall through to the world. This keeps the publisher's link, dismissal action and lifetime with the original child. Legacy buttons retain their original scrolling labels.

In Fabric 1.21.1 CorgiLib 5.0.0.10 the original Back and Don't Show Again buttons overlapped at GUI scales 2 and 3. A click at the center of Back could dismiss the announcement. [The release-specific layout](../versions/1.21.1/fabric/src/main/java/com/salts_inventory_update/compat/CorgiNotice.java) fits the two original hit targets under the link and preserves their actions. The observer opens the notice at scales 1, 2 and 3 and returns using Back.

## Release comparisons

Each review pairs the original and SIU clients. The inventory overlap check is recorded separately below. The 26.3 NeoForge client initially stopped at dependency resolution in [52197229300](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197229300) and [52197225125](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197225125). The audited MonoLib requires at least .99. The profile now uses .100 and has a [pin check](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52198370317).

| Client | Client revision | Original | SIU | Review | SIU checks / frames |
|---|---|---|---|---|---|
| 1.20.1 Forge | `47c9ae060` | [52196909789](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52196909789) | [52196906344](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52196906344) | [52198391532](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52198391532) | 41 / 11 |
| 1.20.1 Fabric | `47c9ae060` | [52196917622](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52196917622) | [52196913661](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52196913661) | [52197851808](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197851808) | 41 / 11 |
| 1.21.1 Fabric | `47c9ae060` | [52196924887](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52196924887) | [52196921112](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52196921112) | [52197847920](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197847920) | 48 / 14 |
| 1.21.1 NeoForge | `30a28c309` | [52197176363](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197176363) | [52197171554](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197171554) | [52198396406](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52198396406) | 33 / 9 |
| 1.21.11 NeoForge | `30a28c309` | [52197185623](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197185623) | [52197180807](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197180807) | [52198400375](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52198400375) | 30 / 8 |
| 1.21.11 Fabric | `30a28c309` | [52197194831](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197194831) | [52197190314](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197190314) | [52198404424](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52198404424) | 30 / 8 |
| 26.1.2 NeoForge | `dd96be622` | [52119799534](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52119799534) | [52119795848](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52119795848) | [52120925245](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52120925245) | 30 / 8 |
| 26.1.2 Fabric | `30a28c309` | [52197204538](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197204538) | [52197199264](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197199264) | [52198408322](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52198408322) | 30 / 8 |
| 26.2 NeoForge | `30a28c309` | [52197213050](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197213050) | [52197208758](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197208758) | [52198412632](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52198412632) | 19 / 5 |
| 26.2 Fabric | `30a28c309` | [52197221182](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197221182) | [52197217380](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197217380) | [52198417145](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52198417145) | 19 / 5 |
| 26.3 NeoForge | `f094bc656` | [52198379426](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52198379426) | [52198375255](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52198375255) | [52198997174](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52198997174) | 30 / 8 |
| 26.3 Fabric | `30a28c309` | [52197237261](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197237261) | [52197233524](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197233524) | [52198421402](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52198421402) | 30 / 8 |

## Overlap and held-stack check

At `6a1304d95` the test unlocks the inventory with its title control and drags the last slot over the original button. Pressing the button location must pick up the emerald in that slot. Place it back with a right click to avoid collect-all on fast clients. Return the window to its original position, pick up the emerald and click the exposed notice. The inventory must stay open with the stack on the cursor. After placing it, the server must have exactly one emerald in slot 35 and an empty cursor. A final click with no item activates the announcement normally. The desktop-only covered captures show the inventory above the 1.20.1 alert and completely covering the smaller 1.21.1 icon. The comparisons below use the same originals as the table above.

| Client | SIU | Review | SIU checks / frames |
|---|---|---|---|
| 1.20.1 Forge | [52201312621](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52201312621) | [52203031036](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52203031036) | 51 / 12 |
| 1.20.1 Fabric | [52201309230](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52201309230) | [52202031967](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52202031967) | 51 / 12 |
| 1.21.1 Fabric | [52201316624](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52201316624) | [52202028235](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52202028235) | 58 / 15 |

## Magic Particles Lib

The library registers NeoForge’s native ConfigurationScreen even though its spec has no values. The hosted clients invoke that factory, assert an empty spec, inspect the title and Done control and verify return to the same parent. Files 10019550 (1.10.0) and 8685297 (1.8.0) ran on `0cdf92d44`.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 26.1.2 | NeoForge | [52294027539](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52294027539) | [52294021399](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52294021399) | [52294921153](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52294921153) |
| 26.2 | NeoForge | [52294038711](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52294038711) | [52294033259](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52294033259) | [52294631319](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52294631319) |

On 26.3 the publisher’s 1.11.0 (10019576) fails during Vulkan pipeline creation before the menu in both [52294049947](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52294049947) and [52294044040](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52294044040). The essentia stream shader lacks explicit locations for user inputs and outputs. The 26.3 NeoForge client checks both the source path and SHA-256 before adding locations to each matching stage in memory. It leaves different sources and vertex and fragment calculations unchanged. SIU [52299323711](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52299323711) on `a9a8c658c` passed with software Vulkan (40 checks, 11 captures). The native configuration screen matches the preceding release. The older library bundled with Occultism passed [52299335954](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52299335954) and the absent case passed [52299329643](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52299329643). The upstream 1.11.0 launch failure prevents a direct Vulkan comparison. That first check covered shader loading and the configuration screen. The live stream needed a second correction.

### Live essentia stream on 26.3

The stock OpenGL client also fails shader translation before the menu in [52381000592](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52381000592). Both backends use SPIR-V validation. For the original appearance, use the same publisher effect on 26.1.2 with 1.10.0. Original [52385432395](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52385432395) and desktop [52385438759](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52385438759) at `782fb5f28` show the tapered magenta ribbon beside the individual particles in `editor-stream`. See the [paired captures](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52386316697). This is a comparison against an earlier working release. There is no successful stock 1.11.0 frame.

Review of [52384849666](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52384849666) and [52384855369](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52384855369) at `34c944929` showed only droplets even though the initial color check passed. In 1.11.0 the stream still compares depth with less than or equal. Minecraft 26.3 and the other updated library pipelines use reversed depth. [The client correction](../versions/26.3/neoforge/src/main/java/com/salts_inventory_update/compat/particles/mixin/EssentiaDepthMixin.java) changes that comparison for the 1.11.0 stream only. The new check requires a continuous band of saturated pixels. Scattered dots cannot satisfy it.

With `fe059bcfc`, Vulkan [52386228945](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52386228945) and OpenGL [52386234819](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52386234819) each passed 43 checks with 12 captures. Both show the solid taper and trailing particles against the sky, then the centered configuration title and Done button over the blurred scene. The working 26.1.2 effect passed the same check in [52386310729](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52386310729). Also exercised on 26.3 were the earlier bundled library in [52386241347](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52386241347) and a client without the library in [52386247774](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52386247774). These are software drivers on Linux.
