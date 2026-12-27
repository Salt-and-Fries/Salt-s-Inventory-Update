# Village wagons, shipwrecks, journals and structure lookup

The [hamlets profiles](../../qa/atm/hamlets.py) group five projects by
their actual player interactions. They use pack files on the two matching
NeoForge releases and [pinned publisher files](../../qa/atm/hamlets.json)
elsewhere. The ATM11 profile adds ChoiceTheorem's 26.1.2 release. These
are isolated comparisons, independent of full pack acceptance.

## What each release supplies

| Project | Targets | Source and interaction |
| --- | ---: | --- |
| ChoiceTheorem's Overhauled Village | 12 | The mesa decoration pool uses `ctov:village/mesa/deco/wagon`. Its east-facing double chest occupies 1,1,2 and 1,1,3. Each side rolls `ctov:chests/village/village_badlands_house`. |
| Lithostitched | 12 | With seed parity breaking enabled by default, the active resource for `minecraft:shipwreck/rightsideup_backhalf` should be the publisher replacement except on NeoForge 26.2. Its treasure chest at 6,4,12 sits below the `treasure_chest` marker. |
| When Dungeons Arise | 5 | Both loaders on 1.20.1 and 1.21.1 plus NeoForge 26.1.2 contain the Greenwood Pub stairs template `greenwood_pub/greenwood_pub_stairs_2`. Its lectern at 4,1,2 holds a ten-page writable journal. The discovery is `dungeons_arise:find_greenwood_pub` under `dungeons_arise:wda_root`. |
| Mo' Structures | 5 | Fabric 1.20.1 and both loaders on 1.21.1 and 26.3 contain `castle/dungeon/b/b1`. The east-facing frame at 1,2,3 holds Don's six-page Prison Log. The 1.20.1 Fabric build also supplies `mostructures:root`. |
| What Is This Structure? | 12 | The server registers `/wits`. It searches the player's current structure starts and sends the result to Minecraft chat. |

All releases in each of these four template groups have matching archived
template bytes within the group. For the shipwreck, the SHA-256 of the
publisher file is `54d7c3c496c48f613e9e09d2aea559512e2146cbf635c84cd31f90bf261261fc`.
The corresponding vanilla resources differ on all six Minecraft versions.

### NeoForge 26.2 shipwreck

Both [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049303376)
and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049299377)
failed the publisher resource check. In Lithostitched 1.8.0
([8944657](https://www.curseforge.com/minecraft/mc-mods/lithostitched/files/8944657),
[UPpXQQpg](https://modrinth.com/mod/lithostitched/version/UPpXQQpg)),
`pack.mcmeta` caps the NeoForge `overlay.breaks_seed_parity` entry at
format 99. The 26.2 data format is 107.1. Fabric 26.2 has no such cap
and the adjacent NeoForge releases for 26.1.2 and 26.3 use 999.
For this specific release the fixture verifies the archived replacement
separately, then requires the live resource to come from `vanilla`
and match 26.2's exact vanilla bytes. A working vanilla chest cannot
establish coverage of the publisher's unavailable replacement.

The paired 26.2 receipts below record `wreck=vanilla` and SHA-256
`7ba7c48bb5c2e28768630ceb5e4aebfac5bca788b453bc22b563793efb106fe6`
on NeoForge. The Fabric pair records `wreck=lithostitched` with the
publisher checksum above. Both pairs show the six-row wagon, three-row
wreck, regional debug setting and fresh `/wits` reply.

## How the captures are produced

- [HamletSites](../../functional-tests/src/main/java/org/siu/fixture/HamletSites.java)
  checks the shipwreck bytes selected by the game. Minecraft's template
  command leaves the marker unprocessed, so the fixture invokes the real
  shipwreck piece's marker handler before opening the chest.
- [Landmark](../../functional-tests/src/main/java/org/siu/fixture/Landmark.java)
  copies the double chest as a pair and checks for generated loot in both
  halves. It expects 54 storage slots plus 36 player slots. The desktop
  picks and returns a stack in the lower half and compares it with the
  server's joined inventory. The wreck uses the three-row chest path.
- The lectern reader receives the actual book. Next and Back must change
  the reader, menu and server's page together before Take Book clears the
  stand. The framed journal uses a different route. Attack the frame,
  collect the item, open the book, turn to the second page, close the
  editor and verify that the held stack still matches the original.
- Both discovery tabs use real advancement criteria. On versions with
  Lithostitched debug options, filter the native screen for `region`
  and, on 26.3, `structure`. Select another mode and restore the original
  via the visible controls. ChoiceTheorem's newer Fabric builds contain
  a `ModMenuIntegration` class but do not list a Mod Menu entry point
  or call it from their other classes. That class alone establishes no
  player settings route.
- [PackChat](../../functional-tests/src/main/java/org/siu/fixture/PackChat.java)
  opens chat through the configured key, enters `/wits` and submits it.
  The test requires a new reply from the command before reopening chat
  for the feedback image. The isolated flat world has no structure start
  there. Placing a template does not register a structure start.

## Hosted comparisons

| Target | Commit | Original | Desktop | Checks / frames |
| --- | --- | --- | --- | ---: |
| Fabric 1.20.1 | `98b3cb1c8` | [52044866367](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044866367) | [52044862789](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044862789) | 55 / 13 |
| Forge 1.20.1 | `9114e5bf0` | [52045943412](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045943412) | [52045940009](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045940009) | 46 / 10 |
| Fabric 1.21.1 | `9114e5bf0` | [52045949606](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045949606) | [52045946492](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045946492) | 54 / 12 |
| NeoForge 1.21.1 | `7755a14d8` | [52046317124](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046317124) | [52046313877](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046313877) | 54 / 12 |
| Fabric 1.21.11 | `d677b8ca0` | [52049295211](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049295211) | [52049291134](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049291134) | 36 / 7 |
| NeoForge 1.21.11 | `af9c47aee` | [52054579064](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054579064) | [52054576125](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054576125) | 36 / 7 |
| NeoForge 26.1.2 before background correction | `98b3cb1c8` | [52044859120](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044859120) | [52044855561](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044855561) | 51 / 11 |
| NeoForge 26.1.2 with background correction | `11ab2b39e` | See original above | [52047072735](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047072735) | 52 / 11 |
| Fabric 26.1.2 | `f8036de82` | [52051994396](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051994396) | [52051991192](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051991192) | 36 / 7 |
| Fabric 26.2 | `c149dc129` | [52051731664](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051731664) | [52051728412](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051728412) | 36 / 7 |
| NeoForge 26.2, vanilla wreck | `c149dc129` | [52051725006](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051725006) | [52051721595](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051721595) | 36 / 7 |
| Fabric 26.3 | `58767490d` | [52047892305](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047892305) | [52047888876](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047888876) | 49 / 10 |
| NeoForge 26.3 | `11ab2b39e` | [52047078582](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047078582) | [52047075631](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047075631) | 49 / 10 |

The double chest shows six rows and the wreck three. The desktop
keeps the complete storage grid separate from player slots. Random
loot differs across worlds. The comparison pairs retain the same page
counters, Done and Take Book buttons and text after going back. The
prison log uses the native signing controls. Fabric 1.20.1 also shows
the second discovery tab for Mo' Structures. The 26.1.2 debug page
displays the filtered region setting and all three visibility choices.
The chat reply appears above the hotbar on both clients.

## When Dungeons Arise advancement limits

The original and desktop runs on `449f8fa53` stopped at the Greenwood
advancement on both NeoForge releases. The journal, chests and WITS query
had already run. See 1.21.1 [52043893271](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043893271) and [52043889623](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043889623), and
26.1.2 [52043900323](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043900323) and [52043896750](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043896750).

The original 26.1.2 log reports an invalid icon for
`find_greenwood_pub`, `find_illager_corsair_or_illager_galley`,
`find_infested_temple_map`, `find_keep_kayra` and `find_thornborn_towers`.
These files use the 1.20.1 icon property `item` where newer Minecraft
expects `id`. Both 1.21.1 distributions contain the same five outdated
icons. The 1.21.1 runs also report missing nodes for Thornborn Towers and
the Fishing Hut. Those nodes reference a separate missing parent,
`find_small_prairie_house`.

The subsequent comparison requires the Lighthouse node under the same
published tab. Fabric 1.21.1 and NeoForge 26.1.2 logged no registered
Greenwood advancement. NeoForge 1.21.1 reported a registered entry, but
the original [52044852259](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044852259) and desktop [52044848924](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044848924)
could not select the associated widget. The probe now checks completed
server progress on any registered entry and requires the widget for any
display the server retained. Both 1.21.1 NeoForge reruns recorded
`registered=true granted=true displayed=false`. Greenwood is required on 1.20.1. No
advancement assets are supplied by the fixture.

When Dungeons Arise 2.1.71 uses the legacy file path
`minecraft:textures/block/mangrove_planks.png` for the background.
26.1.2 treats it as a texture ID and requests
`minecraft:textures/textures/block/mangrove_planks.png.png`. Both
original and desktop captures show a black and magenta grid. The
client-side correction applies only to this root and this malformed
path, and only when that resource is missing and the actual texture
is available. It replaces the root display in the client tree used
by both Minecraft and Better Advancements. The server entry, progress
and rewards remain intact. The other four audited releases of When
Dungeons Arise predate this texture API.

The corrected `tree-dungeons_arise` frame shows the planks behind the
same icons and connecting lines. The desktop also checks that Minecraft
resolved the background to an existing resource. This comparison used
Minecraft's advancements screen. The Better Advancements renderer in
the pack reads the same display, but the comparison did not open that
renderer. On Fabric 26.3, both clients show the same two debug settings,
chat reply, journal title and second page after switching to Fabric API
0.170.0 to satisfy the bundled OmegaConfig dependency. Compare the
26.3 [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047929655)
and [Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048790905)
screenshots.

## Limits

The 1.21.11 NeoForge [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053073743) and
[desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053070642) both failed to find
`lithostitched:region`. Its 1.7.2 NeoForge file 7980815 registers
structure attributes and a level tick handler without a debug entry.
The matching Fabric 7980814 release registers the entry. The NeoForge
control checks for its absence in the unfiltered list and exercises
Minecraft's FPS setting. That control supplies no evidence of a
publisher region overlay on this build.

The controlled placements do not cover biome selection, generated village
paths, positive structure lookup results or all journal pages. For a
production-world check, run `/wits` inside a naturally generated structure
and again outside its boundary. Compare the reported structure with the
actual site. Reopen the wagon after rejoining, read the remaining journal
pages, and verify that debug settings still match their previous values.
