# ATM pack gameplay and timing

These runs use ATM10 8.8 on NeoForge 21.1.268 and ATM11 1.0.0 on NeoForge
26.1.2.130. The [hosted setup](../../qa/atm/pack.py) pins files and stages
pack overrides. The [original client](../../qa/atm/reference.py) and
[desktop client](../../qa/atm/client.py) have different observers.
Full pack here describes the installed distribution. Each scenario exercises
a selection of routes, with other mods and their UI hooks present.

## Interactions found only with other mods installed

* The [automatic native window](../../versions/1.21.1/fabric/src/main/java/com/salts_inventory_update/client/automatic/AutomaticNativeWindow.java)
  builds a detached copy of a screen. Inventory add-ons installed player
  widgets on that copy and could change the measured size of a small stove
  into a full-screen window. FTB, Dark Mode and InvTweaks ReFoxed now
  identify their own player-only controls on those copies. The real inventory
  retains its buttons. The stove also respects the recipe-book visibility
  set by FastBench. Compare the original failures in [51906692772](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51906692772) and
  [51906697606](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51906697606) with the focused combined run [51912449656](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912449656).
* Mouse Tweaks used a server-oriented data getter while taking a snapshot
  of Easy Villagers' client menu. Auto Trader stepping now reads the
  synchronized value via the slot adapter. Different trades can have equal
  prices. The probe checks the selected server offer against all three
  displayed stacks. The 1.21.1 interaction run [51912186152](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912186152) passed.
* The CC disk probe could issue two clicks fast enough to trigger vanilla
  double-click collection and leave a disc on the cursor. It now separates
  the gestures and verifies retention. The printer probe also left dye in
  the active hand. The crop fixture clears that hand and aims at the pot
  before use. See [51912182604](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912182604) for the focused CC run.
* The live Mystical Agriculture recipe is decoded as a basic crop on the
  client. Compare its recipe ID and growth duration to the server's actual
  MysticalCrop. The original client passed [51914558589](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914558589). Run [51914563137](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914563137)
  reached the growth preview but failed the collection checks. The observer
  now holds Shift while clicking the result. Run [51916331922](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916331922) passed all
  407 in-game checks but failed the receipt because it never emitted the
  expected window assertion. The probe now checks the concrete automatic
  native window for Botany Pots menus. The focused run [51917970518](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917970518)
  passed 276 checks including basic and hopper pots.

### ATM10 desktop confirmation

[Run 51917953803](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917953803)
at `6b8779c49` passed 408 checks and recorded 64 captures. The
[comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919273460)
pairs 36 states with the original client at `cac40e9e3`. In
`host-inferium-preview` both sides show Tier 1, Mystical Agriculture and a
growth time of 00:52. The desktop pot and separate inventory remain clear
of the FTB controls and Dark Mode button. See [the crop case](hosted.md)
for the server checks. The two launches used different runners and cannot
establish a timing delta. These results precede the new equipment shortcuts.

## ATM11

The SIU run [51910368445](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910368445) at `30befc81b` passed 217 checks with 32 frames.
The separate original client [51910376791](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910376791) reached Creative and failed there.
Theurgy's duplicate Creative entry was reproducible without SIU in
[51910824673](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910824673) on 26.1.2 and [51911505255](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51911505255) on 26.2. The adjustment applies
only to the affected development clients. No original Creative pass is
claimed. Compare the successful desktop with the earlier original states
only where the observer reached the same action.

### One paired sample

Run [51914584730](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914584730) at `cac40e9e3` used [paired staging](../../qa/atm/paired.py)
on a single GitHub-hosted runner. The original measured the world and
inventory only. SIU completed the desktop scenario with 32 frames captured.
The clients ran sequentially in separate game directories at 1280 × 900,
GUI scale 2, 9 GiB heap limit. Each timing window lasted about 20 seconds.
There were 1,038 original menu types and 1,039 with SIU.

| State | Frames | Median ms | p95 ms | Render CPU ms/frame | Render KiB allocated/frame | Total GC ms |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Original world | 352 | 54.97 | 72.25 | 18.10 | 1954 | 0 |
| SIU world | 369 | 51.45 | 70.32 | 18.21 | 1874 | 0 |
| Original inventory | 315 | 60.44 | 81.51 | 19.63 | 2163 | 118 |
| SIU inventory | 370 | 50.23 | 71.58 | 17.56 | 1640 | 161 |

Inventory median and p95 were lower with SIU in this sample. GC time went
up by 43 ms during the inventory window. Rendering used hosted software
graphics. The sample has a fixed run order and includes startup, world and
cache variability. Repeat these measurements on the release candidate.
It would be premature to infer a general speedup or a player's frame rate.

## Paired measurements with equipment and JEI

At `2e33532e9` both desktop games ran the extended equipment checks.
[ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921350488)
passed 434 checks with 67 captures and
[ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921353845)
passed 233 with 33. The original clients each measured the world and
inventory and captured one inventory reference. These were timing runs,
so the originals did not exercise the full menu sequence. The registry
counts were 1,259 original and 1,263 desktop in ATM10, and 1,038 and
1,039 in ATM11. Counts include registered menus that may be unused.

| Pack | State | Frames | Median ms | p95 ms | Render CPU ms/frame | Render KiB allocated/frame | Total GC ms |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: |
| ATM10 | Original world | 224 | 86.63 | 130.50 | 23.07 | 1650 | 130 |
| ATM10 | SIU world | 198 | 88.66 | 186.41 | 26.80 | 1721 | 77 |
| ATM10 | Original inventory | 275 | 70.16 | 88.25 | 21.31 | 1837 | 0 |
| ATM10 | SIU inventory | 255 | 76.09 | 98.17 | 20.11 | 1671 | 0 |
| ATM11 | Original world | 352 | 54.55 | 73.10 | 20.22 | 1923 | 0 |
| ATM11 | SIU world | 366 | 52.26 | 70.46 | 19.57 | 1887 | 0 |
| ATM11 | Original inventory | 341 | 55.09 | 78.35 | 21.90 | 2011 | 55 |
| ATM11 | SIU inventory | 371 | 51.26 | 69.09 | 18.60 | 1623 | 167 |

ATM10 inventory median increased by 5.93 ms and p95 by 9.92 ms even as
render CPU time and allocation fell. Its world p95 also increased by
55.91 ms. An [earlier ATM10 sample](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886162330)
had inventory medians of 63.50 and 62.32 ms. The direction of the median
changed. The p95 increase in both runs warrants another measurement.
Only seven of the 125 sampled desktop inventory execution stacks in the
newer run were attributed to SIU. The two menu-discovery samples were in
the world trace. Discovery refreshes on the 100-tick mode resend, with
a cached snapshot between refreshes. These observations do not isolate
a cause for the frame-time tail.

ATM11 inventory median fell by 3.83 ms and p95 by 9.26 ms. GC time rose
by 112 ms during that window. The measurements predate the later gift,
cabinet, controller and dark-theme changes. Repeat against the final
assemblies before drawing release conclusions.

## Storage and attachment follow-up

| Pack | Version of SIU | Original | Desktop | Checks / captures |
| --- | --- | --- | --- | --- |
| ATM10 | `342b0230b` | [51932205327](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932205327) | [51932201421](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932201421) | 541 / 84 |
| ATM11 | `342b0230b` | [51932213160](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932213160) | [51932209537](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932209537) | 274 / 39 |
| ATM10 | `248eb8f6a` | [51934625413](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934625413) | [51934621879](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934621879) | 566 / 90 |
| ATM11 | `248eb8f6a` | [51934631886](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934631886) | [51934628529](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934628529) | Crashed opening the bag |

The first two rows include stationary tank controls. The second pair adds
the backpack stash exercise. The ATM10 run checks the live source lock,
contents, release and return to the original inventory. Compare the
[earlier frame set](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934211573)
with the [expanded set](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936246756).
Both ATM11 original runs stopped at Theurgy's duplicate Mercurial List
Filter during Creative initialization. This limits the available baseline.

The ATM11 desktop failure at `stash-open` was separate. With a pending
TrashSlot hint, Balm dispatched a background event for the desktop after
a hosted screen had initialized TrashSlot. The publisher checked that
the screen owned a container before drawing its slot but still tried to
read the container coordinates for its hint. This caused a class cast in
`Hint.render`. The Compatibility change in `2ea4b955b` limits the native
background handler to container screens. It leaves the original pending
hint, user settings and desktop attachment intact. The older event path
through 1.21.1 already takes a container event and needs no change.

On the same ATM11 installation, [51936471212](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936471212) at `2ea4b955b` completed
299 desktop checks and saved 45 frames. The contents after stashing
matched the pre-Creative original at [51934631886](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934631886). The backpack held
eight stone and seven dirt. Reverse transfer, the locked source slot,
release and recovery all passed. See [TrashSlot](inventory-attachments.md#trashslot)
for the isolated event checks. The original Creative failure still
limits comparison later in that run.

## Full pack snapshots before protocol 7

| Pack | Commit | Original | SIU | Results |
| --- | --- | --- | --- | --- |
| ATM10 8.8 | `49093f067` | [51955458983](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955458983) | [51955455292](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955455292) | 83 original images, 732 passed SIU stages and checks, 116 desktop images |
| ATM11 1.0.0 | `993d87127` | [51949918159](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949918159) | [51949914455](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949914455) | 49 images before the original failed, 476 passed SIU stages and checks, 70 desktop images |

The [ATM10 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52024127305)
contains 77 ordinary pairs and six magnet controls with region measurements.
The other 33 frames show desktop-only states, including intermediate
printer and turtle inventory gestures. The ATM11 original failed in
Creative on the duplicate Theurgy Mercurial List Filter. It provides
only a partial reference. The successful desktop route includes the
workaround for the duplicate entry.

The two ATM10 scripts recorded 427.0 s for the original and 608.3 s
for SIU. The corresponding ATM11 scripts recorded 460.8 s to failure
and 409.2 s to completion. These scripts perform different actions and
capture different frame counts. Use the paired measurements above for
frame timing.

### Recheck with the new opening protocol

The normal pack clients at `6fd3ba5ad1c1a1bc33b81a188fa1deff8a294e43`
used packaged Core 0.1.7 and Compatibility 0.1.4. Both reached the
resource reload and final world save. Counts include scripted steps.
These runs cover the pack scenarios, with `completeCoreFeatureSuite=false`.

| Pack | NeoForge | Desktop | Steps and checks | Captures | Scenario duration |
| --- | --- | --- | ---: | ---: | ---: |
| ATM10 8.8 | 21.1.268 | [52043429518](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043429518) | 751 | 118 | 539.778 s |
| ATM11 1.0.0 | 26.1.2.130 | [52043432552](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043432552) | 582 | 91 | 521.294 s |

ATM10 original [52040407087](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040407087) (`153b89eea6a1aa7ce388b4f4c98e3ad42de253c7`)
completed in 504.716 s with 85 captures. Both clients loaded AE2
19.2.20, CC: Tweaked 1.120.2, Colorwheel 1.3.3+mc1.21.1, JEI and
Flywheel. Opening chat with T, typing `/colorwheel alertIncompatiblePack`
and submitting returned “Incompatible shader pack alert is enabled”
in each client without changing the option. This checks command input
and feedback. It does not exercise shader rendering. The two scripts
perform different actions, so total durations cannot establish overhead.

The hosted comparison [52045098125](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045098125) paired the two ATM10 runs.
The original ATM11 Creative failure described above still limits the
comparison for that pack. Recheck both clients on the release candidate.

### Colorwheel ports

The three other Colorwheel 1.3.3 releases use the same read-only
command as ATM10. Each SIU profile passed 17 checks and captured
four frames, including the command entry and the enabled alert
message in the HUD. The matching originals also returned the setting.
These checks do not load a shader pack.

| Target | Runtime companions | Original | Desktop | Comparison |
| --- | --- | --- | --- | --- |
| Forge 1.20.1 | Flywheel 1.0.6, Embeddium 0.3.31 and Oculus 1.8.0 | [52047102360](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047102360) | [52047099207](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047099207) | [52047915465](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047915465) |
| Fabric 1.20.1 | Flywheel 1.0.6 and Iris 1.7.6 | [52047878265](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047878265) | [52047874891](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047874891) | [52048783965](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048783965) |
| Fabric 1.21.1 | Flywheel 1.0.7, Sodium 0.6.13 and Iris 1.8.8 | [52047096363](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047096363) | [52047093369](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047093369) | [52047919019](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047919019) |

The first Fabric 1.20.1 launches ([52047087407](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047087407) and [52047090219](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047090219))
failed during startup. Both clients now use the same matched LWJGL
3.3.2 setup as the Aether fixture. The development launcher change
does not alter the installed mod or its dependency list.

## Configured entries and scripted recipes

On `e8e030bfe` the ATM10 desktop passed 761 checks with 122 captures
([52053596177](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053596177)). ATM11 passed 584 checks with 93 captures ([52053599173](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053599173)).
Both ran the actual client exports. These are scripted scenarios,
not exhaustive playthroughs.

* Both exports declare Entro under
  `config/mysticalcustomization/crops/entro.json`. Mystical Customization
  6.0.2 and 7.0.0 contribute the crop through Mystical Agriculture.
  Search for the seeds and essence separately and require the exact
  `mysticalagriculture:entro_seeds` and `mysticalagriculture:entro_essence`
  stacks on the visible JEI item tab. The pack supplies the artwork.
  The ATM11 definition disables infusion, so the assertion concerns
  actual ingredient visibility. It makes no assumption about the
  existence of a crafting recipe. Returning to the crafting-table
  search and switching equipment panels still preserves the search.
* ATM10's `kubejs/server_scripts/mods/Draconic Evolution/draconic_evo.js`
  invokes Occultism KubeJS 1.11.0 to create both normal and awakened
  Draconium crushing recipes. For each metal, the server resolved
  `allthemods:occultism/crushing/<metal>_dust`, accepted the ingot
  and returned the corresponding dust. The desktop opened the real
  Crusher Spirit category via JEI, found that exact recipe holder in
  a visible placement and returned with a clear cursor. The
  `pack-crush-awakened_draconium` frame shows the ingot, arrow and
  dust inside the native panel and both player windows separately.
  No SIU recipe synthesis or item conversion is involved.
* ATM10 uses the Chipped recipe bridge in Rechiseled. The hosted
  client filtered for Stone Mini Tiles, distinguished the smooth
  stone alternative by item identity, selected and converted the
  second stack. The server confirmed 13 and 5 matching Chipped tiles
  and an empty cursor. File 7524185 advertises 2.0 in its filename
  and reports 1.3 in the loaded mod list.

The archive scan ([51936221307](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936221307), [file digests](route-files.csv))
also covers the Forge releases 6880327 and 5154371 and the 26.1.2
Occultism bridge 8759621 outside these exports. The crop loaders
register data, commands and messages. The scripting bridge supplies
recipe schemas and ritual item types on both releases. The menu
references in the later release include the loader's ModContainer.
The recipe layout belongs to Occultism.

### Isolated generated content

At `fb06ebbff`, [packdata](../../qa/atm/packdata.py) exercised the three
other files with disposable content. The fixture checks for the real
`DummyTooltipItem` class, generated names and translated text. Each
desktop passed 27 checks and recorded five frames. Both clients pick
up the two items, exchange positions, close, verify the two stacks
and empty cursor on the server and reopen to confirm the result.

| Target | Original | SIU | Items |
|---|---|---|---|
| Forge 1.20.1 | [52062006458](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062006458) | [52062003599](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062003599) | Sun Ritual and Sunstone Seeds |
| NeoForge 26.1.2 | [52062013445](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062013445) | [52062009704](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062009704) | Sun Ritual and Moon Ritual |

The paired frame reviews passed on Forge [52063154778](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063154778) and NeoForge
[52063158091](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063158091). The Forge ritual gets its text from a language asset. The newer
builder supplies it through `ritualTooltip`. Both paths keep the
publisher's icon and second line. In `packdata-companion` on Forge
the gold seed icon, red tier five and Mystical Customization attribution
match the inventory original. The tooltip extends outside the
detached inventory without being clipped. No second menu or special
slot owner is needed. These checks exercise generated content and
its display. They do not run a ritual, plant the crop, or test
arbitrary third-party scripts.

### ATM10 quest text and debug overlays

At `7126897d3` the exported pack passed with its original client
([52055403208](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52055403208)) and with the desktop ([52055399864](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52055399864), 773 checks and 124
frames). See [52056929643](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056929643) for the paired review. These are shared UI
contributions. Wrapping them as separate windows would duplicate the
same text or steal focus from the screen that owns it.

* In `pack-quest`, the sidebar opens FTB Quests. Its actual Applied
  Energistics 2 chapter (`07210DDF872160BA`) displays Spatial IO
  (`01F3F0C25BA72BDA`). The title and wrapped paragraphs match the
  English split chapter files under `config/ftbquests/quests/lang/en_us`.
  The map and modal line up in both captures. The cycling reward icons
  can differ. This checks the reader path of FTB Quests Lang Splitter
  1.0.7 in the exported locale.
* In `pack-debug`, both F3 panels display the Fabric renderer line
  with SodiumRenderer on the left and Flywheel 1.0.6 with the indirect
  backend on the right. The live debug lists and captures agree.
  The renderer API in Sodium 8756580 (3.4.1+9125b6dc19) takes precedence
  over 3.4.0 in Iris 8242804. Flywheel from Create 7963363 takes
  precedence over the copies in 7436813 and 8558526. These bundled
  libraries contribute to the existing HUD. The observations cover
  the selected versions in the pack, with shaders off.
