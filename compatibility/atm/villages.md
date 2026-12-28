# Village loot, journals and signs

The [villages profiles](../../qa/atm/villages.py) stage the original releases
and their required libraries. Each profile pairs the same structures in an
ordinary Minecraft client and a client with SIU. The player uses the placed
block, opens the inventory or editor and interacts with the recovered items.
The tests exercise actual templates in controlled worlds. They do not search
for naturally generated villages or predict biome placement.

## What players open

| Project | Source in the release | In-game check |
| --- | --- | --- |
| Villages and Pillages | `village_witch/house/medium/medium_house_01` | Open the witch barrel, pick up and return its rolled loot. Turn the house's east-facing oak wall sign towards the player, edit it and check the saved text on the server. |
| Formations Nether | `basalt_hut1` | Open the actual hut barrel. Check slot contents, cursor and server storage after returning a stack. |
| YUNG's Extras | `desert/misc/chillzone` | Open the oasis chest and restore its generated loot. |
| Hellish Trials | `nether_trial/nether_trial_corridor_2_trap` and `nether_trial/nether_trial_corridor_3` | Move the original bucket in the dispenser and return it. Recover the 15-page journal from its item frame and turn the page. |
| Dungeon Crawl | `Loot.getLootTable` and `Loot.setLoot` | Invoke the publisher's first-stage chest generator with its primary and secondary themes, then open and restore loot. No Fabric release is assumed. |
| Towns and Towers | `kaisyn:outpost/camps/beach/base_plate` | Move the exact journal from chest slot 13 into player inventory, then open and close it. |
| Formations Overworld | `mushroom_hut1` | Remove the mushroom hut journal from its frame, collect it and open the recovered book. |

The [fixture](../../functional-tests/src/main/java/org/siu/fixture/VillageSites.java)
approaches each frame in its original structure, sends a player attack and
collects the matching drop. After reading, the server must have one matching
book in the player's hand and an empty cursor. The sign uses Minecraft's
editor. The paired pictures show the same saved word, page breaks, page
numbers, navigation arrow and Sign and Done controls. No desktop menu
remains open under the book. The storage comparisons retain all 27 chest
or barrel slots, the dispenser's nine wells and the beach chest's diamond
cross. SIU separates player storage. Random barrel rolls differ between
launches, so each server compares against its own original stack.

Formations is the supporting structure library. Its template and loot-table
editors belong to the publisher's development tools. The mod checks the
loader's development flag before enabling them. They are outside the
ordinary player routes. This matters in a hosted development client, which
can reach the editor hooks even when it loads packaged jars.

## Hosted results

| Target | Commit | Original | Desktop | Checks / frames |
| --- | --- | --- | --- | ---: |
| NeoForge 1.21.1 | `67eb25862` | [52039711291](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039711291) | [52039707552](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039707552) | 81 / 13 |
| NeoForge 26.1.2 | `67eb25862` | [52039717355](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039717355) | [52039714256](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039714256) | 81 / 13 |
| NeoForge 26.3 | `153b89eea` | [52040441661](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040441661) | [52040438660](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040438660) | 52 / 8 |
| Fabric 1.20.1 | `f97c3368a` original, `6fd3ba5ad` desktop | [52041917056](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041917056) | [52043488943](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043488943) | 74 / 12 |
| Forge 1.20.1 template control | `509a84543` | [52044193128](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044193128) | [52044189917](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044189917) | 81 / 13 |
| NeoForge 26.2 | `98b3cb1c8` | [52044894078](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044894078) | [52044891055](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044891055) | 59 / 9 |
| Fabric 26.1.2 templates | `4648786d1` | [52053079860](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053079860) | [52053076865](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053076865) | 74 / 12 |
| Fabric 26.2 templates | `4648786d1` | [52053085957](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053085957) | [52053082855](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053082855) | 52 / 8 |
| Fabric 26.3 templates | `4648786d1` | [52053093444](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053093444) | [52053090558](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053090558) | 52 / 8 |
| Fabric 26.1.2 production | `f365ad2af` | [52055012025](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52055012025) | [52055008898](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52055008898) | 75 / 12 |
| Fabric 26.2 production | `e602b3fae` | [52056114558](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056114558) | [52056111497](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056111497) | 53 / 8 |
| Fabric 26.3 production | `e602b3fae` | [52056120583](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056120583) | [52056117670](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056117670) | 53 / 8 |
| NeoForge 1.21.11 template control | `7755a14d8` | [52046336840](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046336840) | [52046333677](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046333677) | 52 / 8 |
| Fabric 1.21.11 template control | `2dd67f5ea` | [52046571202](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046571202) | [52046568329](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046568329) | 52 / 8 |
| Fabric 1.21.1 | `58767490d` | [52047885449](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047885449) | [52047881874](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047881874) | 74 / 12 |

The pack-version comparisons are [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040476584)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040479878).
The ATM10 pin uses Villages and Pillages 2.0.0 file 9028199. The reviewed
2.0.1 file 10467137 has the same house template and barrel table. The
runtime evidence applies to the pack pin. YUNG's Extras and the Formations
files on 26.1.2 supplement the ATM11 lock with published releases.
The 1.20.1 Fabric comparison shows the same diary text and navigation,
all nine dispenser wells, the same journal in the center of the beach
chest and the saved word on the house sign. The narrow desktop dispenser
shortens its heading to leave room for the controls. This comparison uses
the earlier development-compatible Formations release described below.

The [1.21.1 Fabric pair](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048787536)
loaded the Formations library and used Fabric API 0.116.14 to meet Cristel Lib's
minimum of 0.116.12. Both clients retained the upper-left bucket,
the centered journal surrounded by diamonds and the sign text. The
three journals kept their native page counters and controls. Random
barrel contents varied without affecting the slot layout.
On 26.2 the original and desktop Dungeon Crawl chests both retain all
27 cells, as do the beach chest and two barrels. The two journals and
the witch-house sign keep Minecraft's native editors.

## Development and publisher limits

On 1.21.11 the publisher's development-only
`dev.RespawnAnchorBlockMixin` targets a method taking `Level`.
Minecraft's actual parameter is `ServerLevel`. Both clients fail
during startup on NeoForge file 7359604 ([52044887753](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044887753) original,
[52044884484](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044884484) desktop) and Fabric file 7359600 ([52045547154](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045547154)
original, [52045543801](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045543801) desktop). The mod's mixin plugin limits
the affected class to development. These failures cannot establish
the behavior of a normal installed game.

The `villagesdata` control keeps the three other mods present and
loads just the published mushroom hut, basalt hut and barrel loot
table from files 8897484 and 8858626. Its receipt records source
and resource hashes. The original `villages` scenario still requires
the three Formations releases. A production check needs a normal
installed launcher and the matching loader. Loading release JARs
under Gradle's development client leaves the editor hooks active.
Both template controls retained the journals' page lengths, four
diamonds around the beach book, all 27 barrel slots and the edited sign.

The 1.21.11 desktop and original receipts identify 8897484 for the
mushroom hut and 8858626 for both the basalt hut and its barrel loot.
These are the exact add-on archives used in the 26.1.2 production
comparison below. In each archive the NeoForge metadata declares
`lowcodefml`, all three mixin lists are empty and the Fabric
`onInitialize` entry point calls only the resource generators when
Core Lib is present in development. Neither add-on supplies a
player screen. These results cover the shared journal and barrel
interactions on both loaders. See the production runs below for the installed library.

In the library itself, files 7359600 and 7359604 gate
`FormationsDev.initDevTools`, the template renderer and structure-void
highlighter on development mode. The template and loot-table editors
belong to those tools. The ordinary `StructureTemplateMixin` applies
placement processors. It does not replace the player menu. The controls
therefore establish no editor or world-generation coverage.

On Fabric 26.1.2 the [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52052000643)
and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051997317)
fail in the two add-ons' `registerGenerators()` methods. The shared
files 8897484 and 8858626 use the old Fabric intermediary
`net/minecraft/class_1935` in their generator code. That class name
is absent on 26.x. Both `onInitialize` methods call these generators
only when Core Lib is loaded in a development environment. The
development mixins need Core Lib for the editor. The separate 26.x
Fabric template controls exercise the two huts without any of the
three Formations libraries. The original `villages` profiles keep
the three jars and Core Lib.

In the three Fabric controls, the huts show the same three-row layout
with different randomized loot. The beach chest retains its four diamonds
around the book. The native sign editors and journal controls match. The
26.1.2 pair also shows the trial dispenser's first slot, both trial
journal pages and the oasis chest.

### Production Fabric client

The [production launch](../../functional-tests/atm-reference/fabric-production.gradle)
uses Fabric Loader's Knot client, the original Minecraft client archive,
Loom's production libraries and a separately packaged observer. It
loads the same upstream files as the development scenario. The desktop
adds the distribution JARs and checks their hashes and loaded paths.
Both observers require `isDevelopmentEnvironment()` to return false
and report the game and observer code sources. The evidence includes
the release mod versions and does not rely on disabling developer
mixins manually.

All three Fabric 26.x pairs loaded Formations 1.0.4, Nether 1.0.5+b,
Overworld 1.0.5+c and Core Lib 1.1.29 with development mode off.
The two barrels retained all three rows, the beach chest had the book
and four diamonds, and the sign editor kept all four lines. On 26.2
and 26.3 the recovered beach and mushroom diaries had the same pages
and button positions in the [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056647830)
and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056651158) comparisons. The 26.1.2 profiles also reached
page two in the trial journal.
Each profile used real templates and generated loot in a controlled
world. Biome generation and the publisher's development editor remain
outside the production check.

The first pack-target attempts failed before a world opened on `482a4123c`
([52038885105](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038885105), [52038888216](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038888216),
[52038891503](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038891503), [52038894903](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038894903)).
Formations resolves Core Lib's `ClientUtils` and `BasePacket` in development
hooks. Both packs already ship Core Lib. The isolated profiles now include
it with the same release locks.

The audited [Forge 1.0.4](https://www.curseforge.com/minecraft/mc-mods/formations/files/6789339)
and [Fabric 1.0.4](https://www.curseforge.com/minecraft/mc-mods/formations/files/6789355)
list 1.20.1. Both are built against 1.20.2. The development
`ServerLevelMixin` calls `TemplateManagerSaveData.init`, which resolves
`SavedData.Factory` (`class_18$class_8645` on Fabric). Minecraft 1.20.1
lacks that type. The `153b89eea` Forge runs [52040428115](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040428115)
and [52040424426](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040424426) and Fabric runs [52040435540](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040435540)
and [52040431592](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040431592) stopped during world creation. The publisher's
`FormationsMixinPlugin` excludes those developer hooks in production.
See the installed Forge and Fabric results below for both releases in production.
The focused profiles use the publisher's unmodified 1.0.2 builds
([Forge](https://www.curseforge.com/minecraft/mc-mods/formations/files/4862060),
[Fabric](https://www.curseforge.com/minecraft/mc-mods/formations/files/4862075))
with the same Overworld and Nether data and interactions.

On Forge, reverting to the earlier library cleared world creation but
[52041910115](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041910115)
could not open the first barrel. The original client remained in the
inventory menu. With Core Lib present, the publisher's development
initializer registers `ContainerOpenIntercept`. Its `RightClickBlock`
listener cancels every client click and ordinary non-editor server click.
The class bytes match in all six listed Forge 1.20.1 files. The production
initializer does not run these tools. This failure says nothing about
whether player clicks work in an installed production pack.

The separate `villagesdata-1.20.1` control keeps the other seven mods and
all interactions. The hosted runner extracts the original mushroom hut
from file 6792379 and the basalt hut plus its loot table from file 5550420
into the disposable observer resources. The receipt records the archive
and member hashes. The control rejects a loaded Formations library or
either Formations mod. It cannot verify the library, its world generators
or loading the full Formations jars. The original `villages-1.20.1`
reproducer is still available. In the Forge development remap, Towns and
Towers reports `0.0NONE` because the manifest version is lost. The control
checks file 4923828 and the remapped archive against the lineage receipt.
Both successful controls recorded matching hashes for all three extracted
resources. The barrel and chest faces preserve their three rows, the
dispenser has its bucket in the first well and the diary pages and sign
match the original. The live Dungeon Crawl chest comes from the installed
Forge mod and its loot generator.

For the Forge 1.20.1 add-ons, files 6792379 and 5550420 likewise
declare `lowcodefml` and empty mixin lists. Their captured resources
exercise the same shared barrel and journal routes. The [installed Forge check](#installed-forge-1201) below subsequently loaded the library
and add-ons together.

Hellish Trials 1.0.7.1 also logs four loot-table parse failures on both
1.20.1 loaders. Its normal, treasure and two vault tables use `value` for
the nether bridge loot reference. The 1.20.1 reader requires `name`.
The same diagnostic appears without SIU. The selected bucket is stored
directly in the dispenser, and the journal is carried by its frame.
Neither path establishes that those four pools award loot.

Remaining manual checks include structure processors such as witch-house
brewing ingredients, biome generation, simultaneous users and other
languages. In a naturally generated 1.20.1 world with the 1.0.4 library,
visit a basalt hut and mushroom hut, verify
the original barrel contents and read the recovered journal. Check both
the loaded structures and the saved player inventory after rejoining.

## Installed NeoForge 1.21.11

The full `villages-1.21.11` runs at `4a52dcfc3` use the pinned 21.11.44 installer. Both report `SIU_VILLAGES NeoForge production=true`. The launcher loads file 7359604 with the Overworld and Nether modules. The client reached both 27-slot barrels and the beach chest. The four diamonds still surround the central journal. The server confirmed item movement, retained the pages of both books and saved the sign. The 53 desktop checks and eight captures include changing random loot, so compare slot boundaries and item identity within each run. These actions use placed structures and do not measure world generation frequency.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.21.11 | NeoForge | [52362034597](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52362034597) | [52362028292](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52362028292) | [52363353471](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52363353471) |


## Installed Fabric

The `villagesprod` pairs at `4f82e5b20` load the unchanged Formations releases 6789355 and 7359600 with the production intermediary client and remapped observer. Both runs recorded development mode off. The earlier 1.20.1 development failure did not recur on this client. The observer resolves names for its own reflective lookups from the matching Loom mappings. Its world setup uses the registry directly to keep the flat test site below the build limit.

The 75 checks and twelve frames on 1.20.1 and 53 checks and eight frames on 1.21.11 cover the basalt barrel, witch-house sign, chest journal and mushroom diary. The older version also includes the trial trap and diary page change. Random barrel contents varied across launches. The side-by-side images showed the original slots and journal positions with a separate player inventory on the desktop. World generation and the four loot pools mentioned above remain outside these comparisons.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Fabric | [52365209762](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52365209762) | [52365204256](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52365204256) | [52366260585](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52366260585) |
| 1.21.11 | Fabric | [52365196793](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52365196793) | [52365190321](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52365190321) | [52366266787](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52366266787) |


## Installed Forge 1.20.1

The `villagesprod-1.20.1` pair at `e6fe44d86` ran the official Forge 47.4.0 installer. Both clients reported production mode, Formations 1.0.4 (6789339), Overworld 1.0.5 (6792379) and Nether 1.0.5 (5550420). Only the test observer was remapped. The receipts verify the installed JAR bytes, including the two SIU releases on the desktop. Earlier runs [52371961837](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52371961837) and [52371968118](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52371968118) exposed a metadata discrepancy. Forge reports `0.0NONE` for Towns and Towers 4923828. The verifier requires that exact report and also reads `Implementation-Version: 1.10.2` from the pinned archive.

The original [52373581090](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52373581090) and SIU [52373706776](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52373706776) passed. The desktop recorded 82 checks and 13 captures. Comparison [52374808138](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52374808138) shows the separate barrel and chest grids, the same one-page mushroom and beach journals, the second page of the trial journal, the 3×3 dispenser and the saved witch sign. The barrel loot varies with generation. The four Hellish Trials table errors described above persist in both clients. The fixture places the publisher's content directly and does not test biome distribution.
