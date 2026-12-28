# Creative items, variant labels and publisher settings

The `catalogitems` and `reference-catalogitems` scenarios use the
published files selected by [the release inventory](route-files.csv).
The reference starts without SIU. Both clients build real Creative tabs,
open a category, scroll to the publisher's entries, search, hover the
first result, carry one item and put it in an unused hotbar slot. The
server must own that exact stack and the cursor must be empty. An
unexpected menu type from the sampled publisher fails the probe so a
new dedicated screen cannot silently inherit this evidence.

## Which surface owns each action

| Publisher | Route and distinguishing detail |
|---|---|
| Connected Glass | Its own Creative category. Clear Black Stained Glass Pane also appears in global Search with the blue category name. |
| Factory Blocks | Building Blocks. The entries share the name Factory Block. Individual secondary lines such as Dotted Rusty Plate distinguish textures. |
| Laser Bridges & Doors | Redstone Blocks. The first named result is Laser Fence Source Block. Deimos supplies the separate settings screen. |
| Wither Skeleton Tweaks | Combat for the blade, Ingredients for the skull fragment. The blade uses the normal equipment tooltip. |
| AllTheCompressed | The first tier of Acacia Log shows a localized total of nine blocks. The legacy JEI class declares an ID but adds no category or screen. |
| Ranged Pumps | Its own tab. Search uses the qualified item ID to avoid unrelated results containing “pump”. In survival, using the placed block returns the operating state and the tank and energy line via chat. |
| Repeatable Trial Vaults | The mod adds a reset hint to the vanilla trial key and ominous trial key. The check counts it once on each and requires zero on unrelated items. |

Factory Blocks and Laser Bridges append to long vanilla lists. The
initial [52090699666](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52090699666) desktop and [52090703588](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52090703588) reference
incorrectly expected the first slot to be owned by the publisher.
The probe now verifies the actual first entry and advances by complete
rows using the wheel. It still requires a matching visible cell.

On `ceae7bd34` the initial three categories matched on both pack
versions. Compare [52092068059](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092068059) with [52092064596](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092064596) for
1.21.1 and [52092074982](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092074982) with [52092071447](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092071447) for 26.1.2.
The native Search page includes the hotbar below the grid. SIU uses
the live HUD hotbar and a shorter title-bar field that scrolls the
typed query. The blue owner line sits above the gray Factory Blocks
variant in both. Those runs stopped at the Deimos preview and count
as partial observations only.

## Settings outside the desktop

The scenario opens the same Deimos factory as the publisher's config
link. The Laser Bridges field starts at 15. Deimos previews the value
on each tick via `DeimosConfigScreen.tick`, so entering 12 changes the
live value before Done. Cancel reloads the file. A separate edit must
survive Done and reopening, followed by restoring the initial value.
This exercises the config itself without requiring another mod-list
launcher.

For Fusion, the harness adds a resource pack with no artwork, a
compatible vanilla format and a Fusion minimum version of 99.0.0.
The warning must come from Fusion. Cancel leaves the pack available.
Confirm moves it to the selected list. Removal followed by closing
must leave the active resource packs unchanged.

## Pack file differences

On ATM10, Wither Skeleton Tweaks file `6751432` and audited release
`pUJycDBS` have identical classes, assets and mod metadata. Their
archive manifests differ and the two recipe files differ in line
endings. Repeatable Trial Vaults file `8020541` adds a Brazilian
Portuguese translation and changes the version from 1.0.2 to 1.0.3
relative to `5643915`. Their class files and reset tags match.
These are archive comparisons, separate from the exact files launched
in the isolated scenarios.

## Global Search correction

The first valid original searches found Dotted Rusty Plate on
[1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092929819) and
[26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092938254). Desktop
[52092925721](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092925721) and [52092934195](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092934195)
returned no hits despite finding the same block by its common name.
The modern desktop discarded native matches whose name or ID did
not contain the text. It also skipped the global index refresh when
it built a new catalog. The 1.20.1 implementation scanned all names
and IDs itself, bypassing tooltip indexing entirely.

Core now uses Minecraft's tag and tooltip search trees directly.
On 1.20.1 the native tab rebuild already refreshes those indexes.
On newer releases a successful tab rebuild publishes the search
tab contents to the session and still refreshes loader-specific
category indexes. The game owns result ordering and index lifetime.
This avoids the former full scan on misses. There is no timing claim.

Each current profile searches the real variant name and
`#factory_blocks:factory`. The tag has 48 entries in each of the
twelve inspected releases. The first tag probe in
[52093954836](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52093954836) sampled the blue line twice. Its screenshot
and the original each contain 1,040 dark-purple glyph pixels. The
probe now measures the tag one text row below the blue owner and
requires both lines.

## Hosted comparisons

The original in each of the next four rows ran at `9b4e8f653`. The desktop at
`edc93ffeb` includes the corrected tag measurement. Each client
used the matching audited file hashes. The counts are for SIU.
All rows cover the first three item publishers plus Deimos and
Fusion. Forge and both NeoForge pack versions also cover Wither Skeleton
Tweaks, AllTheCompressed and Ranged Pumps. Repeatable Trial Vaults
appears on 1.21.1 and the loadable 26.x targets.

On the pack versions the two clients agree on the Immolation Blade
attributes (12 attack damage and 2 attack speed), the compressed
block total of nine, and one gold hint on each trial key. The
placed pump reports insufficient energy and an empty tank with
0 of 32,000 FE. No screen opened. Forge has the older Blazing
Immolation Blade and a stone background on the config screen.
In all four pairs,
the settings field, buttons, pack warning and confirmation remain
publisher-owned and match the original.

| Target | Original | SIU | Checks / frames |
|---|---|---|---|
| 1.20.1 Forge | [52093951022](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52093951022) | [52094632624](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52094632624) | 122 / 33 |
| 1.21.1 NeoForge | [52093937109](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52093937109) | [52094625428](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52094625428) | 144 / 39 |
| 26.1.2 NeoForge | [52093944084](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52093944084) | [52094628999](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52094628999) | 144 / 39 |
| 26.3 Fabric | [52093958342](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52093958342) | [52094636374](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52094636374) | 99 / 26 |


## Repeatable Trial Vaults on NeoForge 26.2

The published file is unavailable for this loader and version despite the
26.2 tag. [CurseForge 8444064](https://www.curseforge.com/minecraft/mc-mods/repeatable-trial-vaults/files/8444064)
and [Modrinth KrYsDsfu](https://modrinth.com/mod/repeatable-trial-vaults/version/KrYsDsfu)
have the same SHA-512 as the audited file. Its `META-INF/neoforge.mods.toml`
requires Minecraft `[26.1.2, 26.2)`. The next NeoForge release
[8906040](https://www.curseforge.com/minecraft/mc-mods/repeatable-trial-vaults/files/8906040)
requires `[26.3]`. Both the [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095946866)
and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095943459)
at `754d789fe` stopped before the title screen with the same loader error.
No Trial Vault interaction is credited to either run.

The fixture excludes only 8444064 on NeoForge 26.2, before staging the
remaining publishers. The ledger test checks the advertised pin independently
of the installed set. It also checks that 8444064 remains installed on
26.1.2 and that Fabric 26.2 retains 8444060, which requires Minecraft
`>=26.1.2`. A replacement file will be staged by default.


## Remaining loader comparisons

The other eight pairs use the same category, transfer, tag, Deimos and
Fusion checks. Reviewing the side-by-side frames showed the original
darkened world behind vanilla Creative and an undimmed world behind
SIU. Both retain the pane and fence icons, blue owner, Dotted Rusty
Plate detail, tag line and matching selected Fusion pack after
confirmation. Deimos keeps its stone backdrop on Fabric 1.20.1 and
the translucent world on later releases. The four 99-check rows
also show the gold reset line for both kinds of trial key.

| Target | Original | SIU | Checks / frames |
|---|---|---|---|
| 1.20.1 Fabric | [52095967815](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095967815) | [52101066359](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52101066359) | 81 / 20 |
| 1.21.1 Fabric | [52095974650](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095974650) | [52097052170](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52097052170) | 99 / 26 |
| 1.21.11 Fabric | [52095995222](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095995222) | [52095991805](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095991805) | 77 / 20 |
| 1.21.11 NeoForge | [52095953844](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095953844) | [52095949945](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095949945) | 77 / 20 |
| 26.1.2 Fabric | [52095981594](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095981594) | [52095978118](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095978118) | 99 / 26 |
| 26.2 Fabric | [52097059777](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52097059777) | [52097055935](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52097055935) | 99 / 26 |
| 26.2 NeoForge | [52096861978](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096861978) | [52096857915](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096857915) | 77 / 20 |
| 26.3 NeoForge | [52095961044](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095961044) | [52095957611](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095957611) | 99 / 26 |

Runs use `754d789fe` except both NeoForge 26.2 jobs (`a4d22ed06`),
both Fabric 26.2 jobs and the 1.21.1 Fabric desktop (`0e5e0abb6`),
and the 1.20.1 Fabric desktop (`f728ec02b`). The initial Fabric 26.2
[original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095988446)
and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095985030)
required a newer loader for Deimos 2.9 file 10042925. Only the QA runtime
for that profile moves to Fabric Loader 0.20.1.

On Fabric 1.20.1 [52095964321](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095964321) timed out after picking up the
Connected Glass pane, with one item still on the cursor. A traced repeat
recorded menu zero, slot 36, quantity one and an empty cursor after
placement. After removing the trace, [52098799489](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52098799489) reproduced
the timeout on `206d26051`. [52099837801](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099837801) showed why the server
rejected the placement. The client sent hotbar slot 36 at inventory
revision 1 while the server had already published revision 2 for the
newly picked-up cursor.

The 1.20.1 client now queues a placement until its Creative cursor
reply arrives. It keeps the server's normal revision and slot checks.
A different menu, inactive or changed slot, mismatched cursor or timeout
invalidates the pending gesture. [52101055103](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52101055103) covers the reply
guard. In uninstrumented gameplay on `f728ec02b`, Fabric
[52101066359](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52101066359) (81 checks, 20 captures) and Forge
[52101070014](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52101070014) (126 checks, 33 captures) both placed the original
pane, then repeated pickup and placement in a single input step. Both
confirmed two panes on the server, an empty cursor and no outstanding
clicks. [52097226158](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52097226158) was the earlier traced success only.
Forge `itemtabs` [52101074143](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52101074143) also passed 109 checks with 33
captures on that revision.

## Maiden's MerryMaking

File 7234238 supplies Spring, Fall and Winter tabs. Search for Easter Card, Candy Corn and Gingerbread Cookie and move each to the hotbar. The ATM10 file 10285725 has a single winter tab. Use Mug of unheated Cocoa and Horse-Drawn-Sleigh there. In survival, hover the first item without moving the pointer. Holding Shift replaces the hint with the dusty card or cold cocoa description. Releasing Shift restores the prompt. The NeoForge settings section returns to its pause parent. The native item art and seasonal names survive the move to SIU's tab strip and HUD. The sleigh item check does not measure driving or flight.

At startup [52359836046](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52359836046) and [52359822944](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52359822944) needed GeckoLib for GeoEntity and GeoItem. The isolated fixtures now include the matching library (4.8.6 and 4.9.6). Both original and desktop passed at `38e99db70`, with 50 checks and 13 frames on Forge and 44 checks and 11 frames on NeoForge.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52360696037](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52360696037) | [52360689956](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52360689956) | [52361809627](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52361809627) |
| 1.21.1 | NeoForge | [52360683622](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52360683622) | [52360677365](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52360677365) | [52361815574](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52361815574) |

