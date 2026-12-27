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

The [libhooks profile](../../qa/atm/libhooks.py) groups the applicable libraries on each release. The [observer](../../functional-tests/src/main/java/org/siu/fixture/LibraryHooks.java) runs the same steps on a clean upstream client and an SIU client. The desktop checks that the player keeps the inventory menu with no carried stack or extra sessions throughout. The following cases are independent of the pack’s normal settings.

**MonoLib.** All ten supported files expose `/monolib data main_hand item_id`. The observer equips one diamond through the integrated server, types the command and checks the new chat component for both the item ID and the copy action with the matching value. It avoids changing the clipboard. The eight 4.1.2 files also expose a read-only `/monolib config get debug` query. The 3.2.0 command registry contains the data command alone. Neither 26.2 loader has a MonoLib release in the audited routes.

**PolyLib.** The observer acts as a small consumer with one button, a click count and a tooltip. PolyLib supplies the actual modular screen, button skin, hit test and tooltip drawing. The 1.x releases take a `GuiProvider` in the screen constructor. On 26.x the observer calls the real `ConfigPanelRegistry.registerModularGui` and opens the resulting entry. This case covers a registered module without a keyboard shortcut. The fixture does not add a settings screen to a shipped build.

**CorgiLib.** The Forge screen-init listener and Fabric after-init listener in 1.20.1 add an announcement widget. On Fabric 1.21.1 the listener calls `EmergencyAnnouncementScreen.createAlertWidget` and pressing the icon opens a separate screen. The matching NeoForge archive defines this factory but has no call to it. Both 1.21.11 archives lack that screen. Only the reachable widget paths use a temporary local announcement record. Its URL is an invalid example and the observer never clicks the external action, acknowledges a live notice or edits delivery preferences. After the sample it restores the original future and reopens an ordinary pause screen. Remote announcement delivery, opt-in chat announcements and server administration commands are outside this observation.
