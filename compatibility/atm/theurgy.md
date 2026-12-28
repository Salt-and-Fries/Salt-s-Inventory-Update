# Theurgy and Theurgy KubeJS

## Published surfaces

| Release | Source inspected | Editor owner |
| --- | --- | --- |
| Forge 1.20.1, 1.31.0 | 9530571 | Empty `MenuTypeRegistry`. No filter item, menu or screen implementations. Item effects, tooltips, JEI categories and Modonomicon pages remain upstream. |
| ATM10 NeoForge 1.21.1, 1.80.1 | 10062765 | `theurgy:list_filter` and `theurgy:attribute_filter` |
| ATM11 NeoForge 26.1.2, 1.119.0 | 9648857 | Both filters in embedded CodeDefinedGUI 1.13.0 |
| NeoForge 26.2, 1.118.1 | 8871342 | Both in CodeDefinedGUI 1.13.0, without the JEI sample message |
| NeoForge 26.3, 1.122.0 | 9648861 | Both in CodeDefinedGUI 1.15.0 |

Theurgy KubeJS releases 5399967, 8838118 and 8838096 contain five, ten and nine classes respectively. Inspection of these class lists and the plugin and client entry points found derivative item builders, wrappers, recipe schemas and item renderer registration. None registers its own menu, widget or screen. The runtime checks below cover both scripted materials through the base inventory and tooltip paths.

The 1.21.1 creative tab initializer and both 26.1.2 and 26.2 initializers repeat the list and attribute filter entries. The correction targets the duplicate pair in the two releases where NeoForge rejects it during development. The 26.3 publisher build omits the repeats. The original editor captures ran without JEI. Separate desktop captures exercise the two releases with a JEI ghost handler.

## Ownership and layout

The desktop retains the original filter panel below the title including its mode indicators, attribute chooser, add button and confirmation. The player inventory moves to its own window. The 1.21.1 templates exclude eight transparent pixels at the right of each face to center the visible artwork. Filter samples are virtual. The source lock follows the held slot, including the original hand on the newer menus. The legacy item opens from the main hand and its menu decodes a stack copy.

The server routes only the registered message types to the active filter menu for this player. Original handlers read that menu during the synchronous desktop action and use the ordinary owner for non-desktop actions. CodeDefinedGUI 1.13.0 on 26.2 omits `SetFilterGhostSlotMessage`, though 26.1.2 includes it. Checking the actual class keeps the optional browser action separate from ordinary ghost clicks. The initial 26.2 registration failure [51350481931](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51350481931) exposed this difference.

## Hosted evidence

The no-SIU and SIU cases use each item, change the deny-list or match-all mode, put a single sample of coal into the control, recover all three original coal, add an attribute rule, confirm, reopen, and inspect the persisted result. The desktop cases also check the active server menu and source protection.

| Version | Original | Desktop |
| --- | --- | --- |
| 1.21.1 | [51350903900](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51350903900) | [51351908677](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351908677) before the transparent-margin adjustment, [51353032882](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51353032882) after |
| 26.1.2 | [51350911786](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51350911786) | [51351915934](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351915934) |
| 26.2 | [51351650880](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351650880) | [51351635440](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351635440) |
| 26.3 | [51351658511](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351658511) | [51351924005](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351924005) |

Original runs 1.21.1 and 26.1.2 used `b295b146`, and 26.2 and 26.3 originals and expanded desktop checks used `9e874371`. The revised legacy layout test [51352956478](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51352956478) and its 1.21.1 client both ran at `01367759`. The initial layout test [51351621057](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351621057) used that same desktop revision. Original 26.2 and 26.3 initially failed during startup because `ItemRegistry` loads a Modonomicon base class despite the optional dependency declaration. The fixtures now supply the matching book mod and GeckoLib. See [51348679291](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348679291) and [51348687793](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348687793).

Compared empty and loaded list and attribute editors in the 1.21.1 [51354367381](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51354367381), 26.1.2 [51356773410](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51356773410), 26.2 [51353316366](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51353316366) and 26.3 [51353323765](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51353323765) review sheets. Both generations retain the original grid, mode markers, reference item and rule controls, trash and confirm buttons. The modern palette follows CodeDefinedGUI. The desktop title replaces the native label band and no embedded player slots remain.

## Creative tabs

The isolated profiles enter Creative after both filter editors. The SIU client uses the page controls and clicks the Theurgy tab. The original comparison selects the same category through Minecraft’s native tab selection method. Each test checks for a single copy of each filter. On 26.x, it also checks the Hermetica at the end of the publisher’s generator so that a premature return cannot hide a missing item.

| Minecraft | Original | Desktop |
| --- | --- | --- |
| 1.21.1 | [51910807745](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910807745) | [51910803533](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910803533) |
| 26.1.2 | [51910824673](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910824673) failed at Creative | [51910819949](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910819949) |
| 26.2 | [51911505255](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51911505255) failed at Creative | [51911501369](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51911501369) failed at Creative |
| 26.3 | [51910832267](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910832267) | [51910828533](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910828533) |

The initial 1.21.1, 26.1.2 and 26.3 runs used `5ad41e6a8`. The 1.21.1 and 26.3 pairs show both filter icons in the second row and matching item order. The stationary pointer hovers a different item because SIU moves the hotbar out of the Creative grid. NeoForge 21.1.268 inserts each parent entry into a set. A repeated insert is harmless there. The 26.3 Theurgy release emits each filter once.

The original 26.1.2 run captured both empty and edited filter panels before throwing on the second Mercurial List Filter. Both the original and SIU reproduced this exception on 26.2 at `60e4180ce`. The earlier 26.2 runs [51910811636](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910811636) and [51910815925](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910815925) failed during compilation. The new focus guard needed the 26.2 `minecraft.gui.screen()` accessor, fixed at `280218d25`. In the reviewed NeoForge loaders 26.1.2.130 and 26.2.0.93, `EventHooks.onCreativeModeTabBuildContents` throws on duplicate parent entries only outside production. These hosted runs use that development loader. They do not establish a production crash. The shared NeoForge mixin in `2c1432988` applies only on 26.1.2 and 26.2. It passes the original output through in production. Under development validation it removes only a repeated, component-identical, count-one `theurgy:list_filter` or `theurgy:attribute_filter` in parent-and-search visibility. The set lasts for one invocation of Theurgy’s generator. Independent tabs, different components and all other entries still pass through.

## JEI filter samples

The 26.1.2 [51910253150](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910253150) and 26.3 [51910256807](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910256807) desktop profiles at `df3c5d9df` each passed 85 checks and produced ten captures. Both editors accept the same sample as the original JEI ghost handler. The test finds a crafting table in the catalog, drags over the first reference cell, cancels outside and checks the cell remains empty. It repeats the drag and drops a single virtual sample. The server must see that sample and no real crafting table in the player inventory. An ordinary click still opens the catalog recipe view. A normal click with three coal replaces the crafting table with a one-coal reference. All three real coal return to inventory before confirming and reopening the filter.

The captures show the catalog keeping the crafting table and the cell displaying one matching item with its tooltip. At 1280 × 900, the initial right-hand catalog position covered part of the attribute editor’s confirm button. The default placement now reserves space for the editor and the browser controls. The 26.1.2 [51911494145](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51911494145) and 26.3 [51911497879](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51911497879) repeats at `60e4180ce` each passed 94 checks with 11 captures, including Creative and browser clearance. The images show the entire confirm and trash controls beside the catalog with no manual repositioning.

## Mercurial Wand and block overlays

All of the following profiles passed at `614f99bba` with the publisher’s default HUD enabled. Counts cover both filter editors, the wand and the Creative category.

| Minecraft | Original | Desktop | Desktop checks and captures |
| --- | --- | --- | --- |
| 1.21.1 | [51912949868](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912949868) | [51912929891](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912929891) | 77 and 10 |
| 26.1.2 | Creative fails upstream | [51912934102](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912934102) | 102 and 14 |
| 26.2 | Creative fails upstream | [51912939500](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912939500) | 78 and 10 |
| 26.3 | [51912953998](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912953998) | [51912945599](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912945599) | 102 and 14 |

The test equips the wand, places a Mercury Catalyst, aims at it and opens inventory. The lower-left “Cycle selected direction” line appears in the same position in the original and SIU 1.21.1 views. The newer releases also draw the catalyst title and 0 / 50000 Mercury Flux at the top center. The test waits for a server-provided line in Theurgy’s snapshot at that exact position. In the paired 26.3 captures, vanilla dims both overlays behind its inventory and SIU leaves them legible behind the smaller inventory. The desktop strip at the top edge crosses the tooltip border but leaves the text clear. After closing and looking away, the publisher discards the old position and snapshot. The wand hint remains and the server still sees one wand and an empty cursor.

The first post-correction 26.1.2 run [51912200199](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912200199) passed at `8724b3fb5`. At that revision the 26.2 build [51912196939](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912196939) stopped in a separate copper fixture, corrected in `56f347929`. The four desktop runs above include the Creative check again. The successful 26.2 tab shows both filter icons and the test finds the later Hermetica. Dedicated multiplayer, other HUD settings and full-pack overlay combinations still need separate evidence.

## Forge 1.20.1 book, material and recipe browser

The Forge release has no filter editor. The standalone [Modonomicon route](modonomicon.md) exercises its Hermetica overview and two-page introduction. It also obtains a real iron sulfur stack from the publisher’s `theurgy:liquefaction/alchemical_sulfur_iron_from_ingots_iron` recipe. The checks retain its `#forge:ingots/iron` source, confirm the translated three-argument tooltip, send R over the inventory cell and inspect the actual Liquefaction category and recipe ID. The original screen is JEI’s RecipesGui. The desktop uses the SIU recipe browser with JEI’s own card layout beside the inventory. Closing the browser must leave the inventory available and preserve the sulfur on both sides.

The original [51906946723](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51906946723) and desktop [51906942346](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51906942346) at `d57a47291` show the iron source, green Common tier, Metals type and both modifier hints. The hover tooltip covers the lower card while the pointer stays on its source slot. The follow-up [51909838313](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51909838313) at `4db9b09c5` passes 42 checks and records eight frames. It moves the QA pointer away for the unobstructed recipe capture. The SIU and original layouts show the same three five-second conversions, consuming an ingot, raw iron or ore. Holding Shift changes the slot art to an ingot and expands the text. Ctrl shows the usage line and wrapped hint. Both release back to the usual tooltip. The lower-left browser controls originally covered part of the last inventory column at 1280 × 900. The follow-up [51911490532](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51911490532) at `60e4180ce` passed 43 checks with eight captures. The controls now sit clear of every slot and the three recipe cards remain visible.

Two unrelated Forge data errors also appear in [51906946723](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51906946723) without SIU. Theurgy’s `accumulation/lava_from_crystallized_lava` and `accumulation/water_from_crystallized_water` recipes omit `evaporantAmount` and the publisher serializer rejects them. The iron liquefaction recipe used here loads successfully. Compatibility leaves the pack’s recipe data intact.

## KubeJS material builders

`derivatives` installs a QA-only script in an empty hosted game directory. It follows ATM10’s startup item registration pattern with vanilla sources so each publisher release can run independently. It builds copper ingot sulfur and wheat niter, uses the release’s tier setter, and lets the mods generate item names, textures and tooltips. The fixture checks the translated text, swaps both items by ordinary inventory clicks, closes, inspects the server inventory and empty cursor, then reopens to confirm the client sees the same result. No script is installed by either shipping JAR.

| Release | Add-on file | Hosted inventory and swap | Modifier checks |
| --- | --- | --- | --- |
| Forge 1.20.1, 1.1.0 | 5399967 | [51908051476](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51908051476) | [51910600101](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910600101) |
| NeoForge 1.21.1, 1.6.0 | 8838118 | [51908044029](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51908044029) | [51910604646](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910604646) |
| NeoForge 26.1.2, 1.6.0 | 8838096 | [51909156914](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51909156914) | [51910608720](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910608720) |

The first two desktop runs used `2693a2d79`. The ATM10-pin [original inventory](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51908047754) at that revision shows the same generated items, colors, variable text, line breaks and Shift and Ctrl hints as the SIU inventory. The 26.1.2 run used `1005939c0`. KubeJS and the add-on are supplemental on that target. The first launch [51908056290](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51908056290) stopped during startup when KubeJS 8.0.9 loaded `TextIcons` without `BATIcons`. The standalone fixture now includes the ATM11 lock’s Better Advanced Tooltips file 9148547 even though upstream metadata marks the dependency optional.

Initial modifier probes [51909824777](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51909824777), [51909828752](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51909828752) and [51909833957](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51909833957) continued to show the unmodified tooltip because the new scenario lacked the hosted QA key poll hook. With that scenario registered at `158d16188`, each release passed 43 checks and captured nine frames. The harness checks the extended and usage keys for both materials, releases the modifier, requires the original text to return and repeats the item swap. The captures show source items replacing the jar artwork under Shift and wrapped usage text under Ctrl. The desktop retains both hints and the right edge of the tooltip is visible at the tested resolution.

These isolated runs do not execute all the scripts and resource overrides from the full packs.

## Code Defined GUI releases

The standalone `theurgygui` profiles pass an additional published library
through normal JarJar selection. Both clients check the resolved mod version
and carry the same JEI and Mezz Config versions. The base pack profiles keep
their original dependency sets. On 26.2 the copy nested in Theurgy file
8871342 is byte-identical to file 8600627 (SHA-512
`1de253f4581df6f81a9aabcb3305f9c50b948f6cc427345ec4747527a79e78b195166c66df6e809a499973314e483d95bf9e75d4a06951e838e6611007891b2c`).

| Minecraft | Code Defined GUI | Original | Desktop | Review |
| --- | --- | --- | --- | --- |
| 26.1.2 | 1.15.0 (10115062) | [52209746461](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209746461) | [52208862325](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52208862325) | [52210509779](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52210509779) |
| 26.2 | 1.13.0 (8600627) | [52209754546](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209754546) | [51912939500](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912939500) | [52210604217](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52210604217) |
| 26.3 | 1.17.0 (10115064) | [52209750537](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209750537) | [52208870542](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52208870542) | [52210608383](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52210608383) |

The original 26.1.2 development client [52208866498](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52208866498) opened both editors,
then rejected the duplicate creative entries. The isolated launcher now
checks the installer SHA-256 and the production profile on 26.1.2 and 26.2.
The original clients at `9463a83af` opened the creative tab and asserted one
entry per item. This also passed with the ATM11 nested copy in [52209758056](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209758056).
The SIU clients still exercise the development correction. The desktop
revisions were `48f5a69d5` for standalone releases and `614f99bba` on 26.2.
Paired reviews used `e2d20c9aa`.

Both standalone runs passed 102 checks and recorded 14 frames each.
The filter panels preserve the sample grid, mode lights, rule selection,
clear and confirm controls. JEI ghost actions have separate desktop captures.
The additional [Occultism owners](occultism.md) exercise the pack's own
versions. No separate editor is added for the library itself.
