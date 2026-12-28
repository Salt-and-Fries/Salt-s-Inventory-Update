# Native reference captures

Use the `packaged` suite of the GitHub-hosted `remote.yml` workflow. Run each integrated
profile and its `reference-` counterpart on separate runners. For example, compare
`powah-26.2` with `reference-powah-26.2`. The workflow invokes
`python -B -m qa.atm.reference --profile PROFILE` under the same Xvfb setup as the
packaged client. The accepted profiles are listed in `qa/atm/reference.py` under
`PROFILES`. Staging is shared with the packaged client to keep pack settings, upstream
files and loader versions identical.

The Gradle init script compiles the observer in its own source set. The client uses
the staged upstream mods plus this observer. The observer and evidence verifier reject
loaded SIU modules. No SIU classes are used to construct native menus.

Each session creates a disposable flat survival world with the same seed, screen size
(1280 × 900), GUI scale (2), placement coordinates, client use packets and settling
intervals as the corresponding integrated cases. The chest case picks up a stack through
the original screen and checks the server cursor and player inventory. Tank cases use
the native gauge to empty and refill a water bucket, check both server and client state
and capture the tooltip. Normal runs end with the player inventory after a resource reload.

## Comparing captures

Match each PNG by filename to the packaged SIU run. Before comparing, check both commit
SHAs and the versions in `results.json`. Native results include the menu identifier,
screen class, slot count, GUI scale and timing of each frame. The native `run.json`
records frame hashes. The time includes setup and waits and is unsuitable for an FPS
comparison. A successful capture only verifies that the native route and framebuffer
were available. Review the actual images and gestures separately.

## Powah comparison

The first SIU runs used commit `37602d606e1dfebec3ca5133b32edc6b07cac4dc`. The first
native runs used `c71e79b722c9dd40beea9f56f68fa64c6466852f`. Both native runs failed
after collecting nine usable opening frames each.

| Minecraft / NeoForge / Powah | Native | SIU |
| --- | --- | --- |
| 26.2 / 26.2.0.90 / 8.0.1-alpha | [51135149056](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51135149056) | [51132841389](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51132841389) |
| 26.3 / 26.3.0.100 / 9.0.0-alpha | [51135156991](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51135156991) | [51132848420](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51132848420) |

The 18 paired machine frames preserve the native Energy Cell slots, the wide Energy
Hopper panel, the Discharger's seven battery wells and the dark Ender Cell with all
twelve channels. The Discharger reads `0/4k FE` and `4M FE/t` in both versions of
both clients. The Furnator fuel slot, Magmator and Thermo Generator gauges, Player
Transmitter card and status light and Solar Panel's short red fill also match.
SIU moves the title into the frame, keeps the configuration tabs attached on the right
and separates the player inventory. No clipped machine artwork, overlapping titles or
duplicate player slots were visible in these opening frames at scale 2.

The first cable fixture clicked the north block boundary of an isolated cable, outside
its actual outline. With no selected arm, Powah sent the 8-byte position alone.
`CableMenu` tried to read another 4 bytes for the direction and disconnected on both
versions. SIU opened the default North side. The native observer retains the original
synthetic case under `--cable-boundary`, after reload, and fails on disconnection.
For gameplay, both fixtures now raycast from the player's eyes to a cable arm connected
to a Basic Energy Cell and check the non-default South side.

All four connected-arm runs passed at `dc2e537f7156047b4f1ba50e8f47295beaf0746a`.
The four cable frames show the same left selector, centered South label and right
settings button. SIU surrounds the entire original row with a frame and title bar.
Each run also completed the other nine machine openings, closes and resource reload.

| Minecraft | Native | SIU |
| --- | --- | --- |
| 26.2 | [51137430300](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51137430300) | [51137446446](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51137446446) |
| 26.3 | [51137437052](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51137437052) | [51137454623](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51137454623) |

These focused comparisons do not establish filled-machine behavior, reactor assembly,
tab or channel interactions, tooltip accuracy, other GUI scales or full-pack performance.

## Stationary Sophisticated Storage tanks

The native runs below used `317b36d89508638bb873bb5ddb40376edf77b8ec`. The paired SIU
runs used `503bfd1f86b0125e80e8b82fc84655b6fadb97a2`. All four native clients opened
the tank, filled it with a water bucket in survival, put away the empty bucket to hover
the fluid, retrieved the water and reopened the inventory after reloading resources.

| Minecraft | Native | SIU reviewed here |
| --- | --- | --- |
| 1.21.1 | [51141242770](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51141242770) | [51138786237](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51138786237) |
| 26.1.2 | [51141249199](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51141249199) | [51138794855](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51138794855) |
| 26.2 | [51141256869](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51141256869) | Pending comparison |
| 26.3 | [51141265366](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51141265366) | Pending comparison |

In both pack versions the SIU body retains the 18 × 90 gauge, two pairs of bucket
slots, vertical arrows, ghost buckets and left upgrade tab. Only the player inventory
moves out. The water reaches one eighth of the gauge and the hover reports 1,000 mB
out of 8,000 mB. These frames cover the stationary tank without upgrades. Pump controls,
vehicle storage and mounted storage require separate comparisons.

## AE2 add-ons

The first native captures used `b341e6ba6f137dbcf1bf21262efb0b8a0b7dc049` with
the exact AE2 and add-on releases from the corresponding pack. The first integrated
ATM11 pass used `1eae01ae0f946faf646205a72ee7fce08fe5e853`, after
[the original Reaction Chamber crash](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51140788622)
exposed missing routing for AE2 Addon Lib tank updates. The first integrated ATM10 pass
used `42939be42f278b049553dbf07ce80d27a756e30d`.

| Minecraft | Native | SIU reviewed here |
| --- | --- | --- |
| 1.21.1 | [51140215441](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51140215441) | [51143754418](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51143754418) |
| 26.1.2 | [51140223599](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51140223599) | [51143402332](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51143402332) |

All 18 ATM11 opening pairs were inspected at scale 2. The Reaction Chamber keeps its
two gauges and clear controls, nine inputs, output and four upgrades. The two Advanced
Pattern Providers retain four rows and one row respectively, plus the separate nine-slot
return inventory. The Quantum Crafter keeps nine sets of gears and enable controls, 18
outputs and five upgrades.

ExtendedAE's Vacuum Interface still shows two active rows and five dimmed rows. The
Crystal Assembler, Circuit Slicer, ME Canner and Pulverizer retain their distinct output
layouts, progress art and ghost images. The Extended Drive's two slot banks, the two
Interface variants' page and filters, the I/O Port's two banks and five upgrades,
the Molecular Assembler's job and crafting grid, the Extended Pattern Provider's
four rows and returns and the Ingredient Buffer's four rows remain visible above the
separate player inventory. The Wireless Connector shows its disconnected state, cost
and channel count. The Wireless Hub retains its two groups of four link controls.

Seven titles were shortened beside the window controls in this first SIU pass. These
were both Advanced Pattern Providers, both ExtendedAE Interface variants, the Extended
Pattern Provider, the Extended Molecular Assembler and the Wireless Connector.
The follow-up uses the free second line on those panels for controls when needed.
Opening frames alone cannot establish action routing, recipe transfers, active
networks, larger GUI scales or the corrected title clearance.

All 20 ATM10 menus opened and closed. The three layouts unique to this run were
compared side by side, along with both Advanced Pattern Providers, the Extended
Interface and the Extended Molecular Assembler. The Extended Inscriber retains its
job number, three connected inputs, output arrow, five toolbar actions and four
upgrades. The MEGA Pattern Provider keeps two pattern rows, a row of returns and
four actions. Its title also needed the second line for the window controls.

The MEGA Interface preserves its two rows of filter arrows and two rows of stored
items. Its first SIU frame lost the native Stored Items caption when the player
inventory was trimmed. The corrected frame allows nine more pixels for the caption
at y = 145 and closes at y = 154, before the first player well. The blank row between
the two banks belongs to amount controls and must remain free. The related MEGA EMC
Interface has the same geometry, but its AppliedE-only route still needs a live check.
In the Forge 2.4.6 release, `ForgePlatform` and `ForgePlatform.Client` guard the
registration and screen with `isAddonLoaded(Addons.APPLIEDE)`. The Fabric 2.4.6
archive omits this document. The NeoForge 4.11.0 `MEGAMenus` initializer checks
`Addons.APPLIEDE.isLoaded()` before creating the menu. Neither pack ships AppliedE.

In [the first Expanded AE Minecraft 1.21.1 profile](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51147727549)
at `031080bec8c8c9dcd328b9dae087a88a83b2e2f3`, all 22 native block interactions and
the resource reload finished, but verification failed. Expanded AE 2.1.4 registers
an I/O Port factory with its own name. That factory constructs AE2's `IOPortMenu`,
which passes its own type to its superclass. For the `expandedae:exp_io_port` block
the actual native screen is AE2's `IOPortScreen` and the menu is `ae2:ioport`.
The Expanded Pattern Provider uses AE2's `PatternProviderScreen` with menu
`expandedae:exp_pattern_provider`. The verifier now checks those exact combinations.

### Hosted interaction review

All four jobs at `41af1525bd5644f69972ced334d4a88e578728f7` passed. They use the
pack's exact AE dependencies and a small powered network in a clean world. These are
separate from the full-pack runs. The counts below separate assertions from pictures.

| Minecraft | Native reference | SIU client | Checks passed | Native / SIU frames |
| --- | --- | --- | ---: | ---: |
| 1.21.1 | [51151682270](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51151682270) | [51151582611](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51151582611) | 295 | 46 / 50 |
| 26.1.2 | [51151688700](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51151688700) | [51151571527](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51151571527) | 253 | 41 / 45 |

- Native and hosted clients used the held Wireless Crafting, Pattern Encoding and
  Pattern Access Terminals. The crafting grid, output, search, scroll bar, upgrades
  and toolbar remain together. The SIU layout leaves equipment and the player model
  to Core. The Settings, Magnet and Trash buttons sit below the output. Each opens
  its own panel and returns to crafting. The five settings and their disabled states
  are visible. The four encoding tabs changed modes, including the distinct processing
  and smithing grids. The empty access catalog has a wider search box below its title.
- Both clients changed the Vacuum Interface X offset from zero to one, checked the
  server state and returned. The native layout's six values, paired arrows and back
  tab remain visible. Config Modifier keeps its mode and numeric entry. Pattern
  Modifier cycles through all four pages with server confirmation. Its mode is
  displayed below the title. The Clone page retains the target, output and four
  blank pattern wells.
- SIU filled and drained the Reaction Chamber input through its visible gauge in
  survival. The server held 1,000 mB and then zero with the expected bucket in hand.
  The output remained empty. This had [failed on the preceding revision](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51148604122)
  because the native gauge widgets were dropped during desktop layout.
- The comparisons exposed two shortened titles in Area Config and Portable Cell
  Workbench, missing mode pointers around the Magnet Filter grids, and a missing
  texture on the hovered Expanded Pattern Provider return slot on 1.21.1.
  These runs predate those corrections. They do not cover a populated remote
  catalog, pattern crafting, changing every setting or a multiplayer reconnect.

### AE2 follow-up comparisons

The native runs below used `ef4e8de8`. The packaged runs used `a54b1fef`.
Both pairs opened the same addon versions from the pack locks at GUI scale 2.
The checks column excludes capture records.

| Minecraft | Native reference | SIU client | Checks passed | Native / SIU frames |
| --- | --- | --- | ---: | ---: |
| 1.21.1 | [51155980841](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51155980841) | [51156303618](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51156303618) | 333 | 51 / 53 |
| 26.1.2 | [51155988839](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51155988839) | [51156310709](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51156310709) | 288 | 46 / 48 |

The Reaction Chamber now has an independent native bucket reference. Both
clients filled the left gauge, held an empty bucket, drained the same gauge
and recovered the water bucket. The right gauge stayed empty. The 1.21.1
Magnet Filter comparison shows both directional markers pointing at the
correct mode buttons, with the original pair of 9 × 3 filter banks.

Area Config, Advanced Pattern Encoder and Portable Cell Workbench use a
second row for desktop controls. The titles, return tabs, cell socket and
working area remain clear. The Expanded Pattern Provider hover shows the
native blue highlight over the middle return slot. Quantum Crafter preserves
the original localized title “Quantum Crafter T.” and moves search to its
own line above four complete rows. Both versions checked title clearance,
search bounds and catalog height. The catalog was empty in these captures.

### Powered terminals, mounted parts and Quantum Armor

The SIU runs and 1.21.1 native run used `bdc60cd1`. The 26.1.2 native run
used `83a0cda5`. These are targeted, pack-pinned clients at GUI scale 2.

| Minecraft | Native reference | SIU client | Checks passed | Native / SIU frames |
| --- | --- | --- | ---: | ---: |
| 1.21.1 | [51163359596](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51163359596) | [51163341154](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51163341154) | 549 | 82 / 84 |
| 26.1.2 | [51161751383](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51161751383) | [51163349857](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51163349857) | 478 | 72 / 74 |

- The clients withdrew all 17 iron ingots from the powered wireless network
  and returned them. The cursor, repository and server count changed together.
  The 1.21.1 Expanded AE encoder showed its six pattern quantity controls in
  Processing and removed them on return to Crafting.
- The earlier 1.21.1 [native](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51159834795)
  and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51159840860)
  frames at `622346d4` cover 19 cable-mounted parts. These include the MEGA
  Cell Dock, four Advanced AE parts, Expanded AE's encoder, and 13 ExtendedAE
  parts. The paired frames show the tag syntax legend, mod text fields, two
  threshold inputs, precise bus instructions, enabled rows, toolbars and card
  sockets. Five titles were shortened by desktop controls. The wireless
  Extended Pattern Access Terminal used a shorter translation. These runs
  predate the title and Wireless Crafting footer corrections.
- The [26.1.2 Active Formation Plane failure](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51160513730)
  occurred during the first server snapshot. Its placement mode had not
  loaded yet. The SIU rerun opened all 17 mounted parts including the plane
  with its host-supplied placement mode. The Void Cell mode changed to Matter Ball.
- Both native and hosted Quantum Armor screens show the equipped helmet in
  the same selector. The host keeps the four read-only selectors visible.
  Toggling Portable Workbench off and on changed the equipped item on the
  server. The palette retained each release's initial color and return arrow.
  Comparing these frames does not establish that editing and persisting a
  custom tint works or that every bus and upgrade action has been exercised.

### Terminal labels, pattern amounts and Crafting Tree

| Minecraft | Native reference | SIU client | Passed / native frames / SIU frames |
| --- | --- | --- | --- |
| 1.21.1 | [51167115249](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51167115249) at `7e39a43c` | [51167379446](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51167379446) at `34c17de1` | 574 / 84 / 86 |
| 26.1.2 | [51161751383](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51161751383) at `83a0cda5` | [51167386609](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51167386609) at `34c17de1` | 496 / 72 / 74 |
| 1.21.1 with Crafting Tree | [51168974480](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51168974480) at `48b8fede` | [51169055549](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51169055549) at `48b8fede` | 583 / 90 / 92 |

The first two comparisons show the full Smart Annihilation Plane, Precise
Storage Bus, Threshold Level Emitter and Active Formation Plane titles and
the wired and wireless Extended Pattern Access names. The wireless crafting
footer retains its label and all three buttons inside the frame. On 1.21.1
Expanded AE's ×2 control took the pattern from 3 raw iron and 2 ingots to
6 and 4. The ÷2 control restored 3 and 2. Both server amounts matched.

The Crafting Tree pair requested one iron block using a powered ME network
and a pattern provider. Both displayed the nine-ingot dependency, a 27-byte
plan and a disabled Start button with no CPU. Opening Settings preserved all
three toggles and returning twice restored the same confirmation and stock.
The hosted settings panel removes the unused space under the third toggle.
Its white hammer was hard to see on the return tab at `48b8fede`. In
[51173720104](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51173720104)
at `a7bbfb66`, the white hammer sits on a dark, boxed tab beside the three
toggles. The same menu still owns the graph on return. These cases do not
demonstrate execution on a CPU, export to a file or a large graph.

That 1.21.1 job passed 603 checks and captured 96 frames with AE2JEIIntegration
1.2.1 and JEI 19.76.1.484. The two hovered + buttons showed **Move Items**
and **Encode pattern**. Crafting spent nine of 17 ingots on the grid, leaving
eight in the drive. Clearing it restored all 17. Encoding the same recipe
made nine ghost entries with an iron block preview and all 17 ingots still
on the server. The recipe browser partially overlapped the terminal's right
tabs in these captures. The test closed the browser before using those tabs.

The follow-up [51181984368](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51181984368)
at `6608b50e` passed 619 checks with 98 frames. Both terminals were
eligible recipe targets before their first click. At 640 × 450 GUI units,
each terminal occupied x=141 through 387 and the browser started at x=396.
That left eight clear pixels between the windows. The transfer tooltips,
terminal tabs and top-right controls stayed visible through both moves.
This placement applies to untouched, unpinned defaults with room to move.
The two images do not establish clearance on a narrow or hand-arranged desktop.

Comparing [1.21.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51179673380)
and [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51179666230)
at `415ad47d` with those 1.21.1 captures and
[26.1.2 hosted](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51181992293)
at `6608b50e` showed the same palette, four armor selectors, preview and
confirmation button. Selecting a hue alone produced `10a517` on 1.21.1.
Both 26.1.2 captures stayed at `000000` because brightness started at zero.
That run's 502 passing checks therefore did not establish a visible tint
change. The follow-up scenario selects brightness too, requires a different
green value and verifies the preview stays local until confirmation.
At `1964ef92`, both [original 51184200409](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51184200409)
and [SIU 51184194159](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51184194159)
showed the same green sample and equipped helmet on 26.1.2. All 502 hosted
checks passed with the stricter assertion.

### 1.20.1 Forge

The first reference at `1b639d0f` captured eight frames in
[51171923592](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51171923592).
The paired SIU run at `a5f1e8ae` passed 83 checks with ten frames in
[51173504428](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51173504428).
The Advanced Pattern Providers, Encoder and Quantum Crafter preserved their
slot groups, upgrades and controls without the joined player inventory.
Comparing Advanced AE 1.3.6's filled and drained Reaction Chamber frames
shows the same two gauges, bucket indicators and tank levels. The hosted
screen now attaches to incoming tank updates after its gauges are initialized.
Both bucket transfers were confirmed against the server.

[Original 51182809570](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51182809570)
at `fb3a89a0` captured 86 frames. [Hosted 51181977667](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51181977667)
at `6608b50e` failed the armor toggle because its initial upgrade list was
empty. Earlier steps demonstrated all four Giga Pattern Provider pages.
Each showed 72 active slots, a page indicator and the appropriate previous
or next controls. On each turn all 72 centers hit the active page and the
server selected the same page. The Extended Pattern Provider title cleared
its wrench on the desktop. ExpandedAE's processing mode retained all six
quantity controls. Doubling three raw iron and two ingots gave six and four
respectively, and halving restored the initial values on the server.

### Fabric AE2 load order

At `fb3a89a0`, [native 51182801287](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51182801287)
captured 43 frames while [SIU 51182793526](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51182793526)
crashed before opening a world. ExtendedAE 1.0.2 calls `WUTHandler.addTerminal`
while AE2 initializes its add-ons. The handler builds a stack of AE2WTLib
15.2.1's `UNIVERSAL_TERMINAL`, still null if ExtendedAE initializes first.
Both logs identify Fabric Loader 0.19.5. Its `ModResolver.resolve` sorts the
chosen mods by id. `FabricLoaderImpl.setup` shuffles that list only in a
development environment. Both `aefabric-1.20.1-fabric` fixtures now use
`fabric.debug.disableModShuffle=true` to keep the shipping order
(`ae2wtlib` before `extendedae`). No mod entrypoint is replaced or skipped.
Randomized developer launches can still hit this upstream dependency.

The shipping-order pair [original 51187897851](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51187897851)
at `410fd6c0` and [SIU 51187507964](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51187507964)
at `24e988bb` passed with 43 and 44 frames respectively. SIU passed 289
checks. The Magnet Filter retained 54 slots and the five controls between
its two halves. The wired and wireless Extended Pattern Access frames also
showed a visual defect missed by the title assertions. The wrapped Close
button overlapped the first filter icon by seven by three GUI pixels.
The updated checks reserve both filter icons and search fields on Forge
and Fabric 1.20.1.

### Universal wireless terminal

The fixture links a real universal item with Crafting, Pattern Encoding
and Pattern Access installed. Each transition clicks the native selector,
checks the destination screen and held item's current terminal, then reads
the same item on the server. SIU also checks that only one session is open.
The Fabric 1.20.1 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51190568587)
at `d62c95da` passed with 47 frames. [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51191785064)
at `b6810291` passed 309 checks and captured 48 frames. The left cycle
button remained available across all three modes. The Encoding screen
wrapped its two lowest toolbar buttons into an outer column beside the
shorter desktop panel. The right-side view cells, upgrade rail, mode tabs
and 17 stored ingots were retained.

On 1.21.1, [the original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51195551226)
and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51195544617)
at `653ed0fc` passed with 102 and 108 frames respectively. SIU passed
663 checks. The popup stays immediately to the left of its native selector,
including when the shorter Encoding toolbar wraps onto a second column.
All three icons appear on their own backing. The selector's expanded
hit area now follows its live composite bounds. Opening each popup,
checking which desktop window owned the pointer and clicking the target
on the following frame passed for all three destinations. Pattern Access
kept the ME Drive heading, provider entry, upgrade rail and search field.

The same [26.2 SIU pilot](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51191791533)
at `b6810291` exposed two duplicate-session failures and a server tick
exception. WTLib 26's selector sends an AE2 hotkey. Opening globally
left a Pattern Access menu reading Crafting settings from the changed
item. The new path resolves that selector's registered terminal name
inside its originating item menu and requests a session replacement.

The [ATM11 pilot](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51194322175)
at `9600578c` exposed a second failure. ExtendedAE and WTLib register
the same hotkey for their two distinct Pattern Access terminals. Resolving
the first matching name could select an uninstalled card. The 26.x adapter
now reads the selected terminal definition at the native button callback,
before the duplicate hotkey discards its identity. The 26.1.2 SIU case
installs both cards together and checks each menu and the server's
selection. The unmodified reference keeps the three standard cards.

The [26.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51193238033)
continued the terminal buttons below the native toolbar, in the space
beside the player inventory. The shorter desktop panel now places the
selector beside that toolbar when the original column would overhang.
The [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51200148153)
and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51200154286)
SIU runs at `1dee5119` each passed 95 checks with 24 frames. In both
Encoding and Pattern Access, the three icons remain within the height
of the detached terminal. The tests checked overlap, pointer ownership,
single-session replacement and server selection on all three modes.
Loss of the wireless link during switching remains untested.

### Portable Omni Cells

The [26.3 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51190239950)
at `9fcd5a22` and [26.3 SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51188926776)
at `8717fed9` show the same 17 iron ingots, empty grid after withdrawal, then 17 on
redeposit. Both retain six upgrade sockets and the five native toolbar
actions. SIU moves Search below its independent title and keeps the
upgrade rail inside the detached terminal by displaying five rows in
place of the original three. The server checks cover the iron stock
and carried item. Fluid withdrawal and the other cell tiers were not
exercised by this sequence.

The ATM11 [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51228090724)
and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229731716)
also passed the 1k cell sequence with Omni Cells 1.1.7. The empty
catalog after withdrawal and the restored iron count after deposit
match. The desktop's six upgrade slots remain inside the right rail
with the player inventory detached.

At `35f4ae872`, the [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51904099184)
and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51904102543)
both used a 256k portable cell for a mixed-resource exchange. Right-click
with a water bucket and the first row shows 17 iron ingots followed by
one bucket of water. The cursor holds an empty bucket. Left-click the
water and it disappears, leaving all 17 ingots and one water bucket
on the cursor. Both runs verify the exact fluid amount on the integrated
server and return the bucket to the original inventory slot. The upgrade
rail, 9-column catalog and liquid count match the publisher screen.
The detached inventory is below the taller storage panel. The desktop
suite passed 770 checks and recorded 128 frames across the add-ons.

The same mixed exchange ran on these additional NeoForge releases.
The original fixtures used `77df2d024` and the desktops used `51b59c95d`.
Counts cover each desktop add-on profile. Six frames per run cover the
1k and 256k Omni menus and the four changes to their contents.

| Minecraft | Original | Desktop | Checks | Frames |
| --- | --- | --- | ---: | ---: |
| 1.21.1 | [51905372698](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51905372698) | [51906030711](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51906030711) | 881 | 152 |
| 26.2 | [51905380811](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51905380811) | [51906034000](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51906034000) | 112 | 27 |
| 26.3 | [51905388611](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51905388611) | [51906037996](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51906037996) | 112 | 27 |

On 1.21.1 and 26.2 the empty bucket and the water count are visible together in
`ae2-omni-drain`. On 26.3 the filled bucket and the remaining stack of
17 iron match in `ae2-omni-fill`. All three desktops keep the five left
controls and six upgrade sockets clear of the search bar and inventory.
These two capacities exercise the shared portable menu. Intermediate
sizes and other fluid types were not separately tested.

The [Forge original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51189651740)
at `6985d490` timed out on opening the portable cell after 34 other
frames. The screen stayed null, so this run supplies no native Forge cell
comparison. Omni Cells 1.1.6's storage handler returns no client inventory
while AE2 15's portable host requires one during construction. SIU supplies
an empty client view only for that detached portable host. The physical
contents remain on the server.

[The reordered original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51193231992)
at `ba4bf78f` reached 100 other frames and reproduced the missing Omni
screen as its final failure. [The Forge SIU run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51192858336)
did confirm the server-backed withdrawal and deposit. That run failed
separately on the Expanded AE pattern naming flow.

The [later Forge original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51231263222)
repeated that exact timeout. Both original receipts and the passing
[desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206118755)
list Forge 47.4.0, AE2 15.4.12 and Omni Cells 1.1.6. Their source SHA-512
values for both publisher jars match, and each run uses its integrated
server. Both exceed the Omni manifest minima of Forge 47.1.3 and AE2
15.0.10. The publisher's `AEUniversalCellHandler.getCellInventory`
returns null outside the logical server while AE2's
`PortableCellMenuHost` constructor requires a non-null result.

The [Forge desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51906027443)
at `51b59c95d` passed 722 checks with 127 frames, including the 1k iron
exchange and the 256k water round trip. The legacy portable screen has
separate left buttons and a framed six-slot rail. The filled bucket,
17 ingots and detached player inventory are visible together. The
upstream opening failure still prevents a stock Forge visual comparison.

For a narrower artwork comparison, Forge Omni Cells file `8050975`
registers `MEStorageScreen` with the AE2 screen resource
`terminals/portable_universal_cell.json`. Its fields match
`terminals/portable_fluid_cell.json` from AE2 file `9357405`, including
the portable cell title, three rows, fluid mode, base terminal, disabled
autocrafting and tooltips while carrying an item. The
[original portable fluid template](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082618646)
appears in `ae2-source` for Ars Énergistique. Compare it to
`ae2-portable_omni_cell_256k` in the desktop run above. Both keep the
cell spacing and controls left of the grid. The desktop has five rows,
six sockets, an additional help control and search below the title.
The original sample has three rows, three sockets and four buttons.
This comparison covers the shared template only. The live Omni opening
failure remains reproducible on the original client.

### Installed Forge check of Omni Cells

Installed Forge 47.4.0 reproduced the original problem outside userdev.
The production receipts in [52385698987](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52385698987) at `cd580e497` and
[52387014503](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52387014503) at `ecf83905e` show the same AE2 15.4.12
and Omni Cells 1.1.6 JARs (SHA-256 prefixes `b9c5928893a20` and
`c3222ad905ddb`). The original recorded 144 frames, confirmed both
sides held the 1k cell without sneaking, then timed out with the
player menu and no screen. Keep that failure visible. A successful
paired Forge Omni capture cannot be produced from this original.

The installed SIU client passed 1,054 checks with 163 captures across
the profile. In `ae2-omni-withdraw` and `ae2-omni-deposit`, the 17 ingots
leave and return to the first slot. In `ae2-omni-drain`, the next cell
contains one bucket of water. In `ae2-omni-fill`, the bucket is full and
the water entry has cleared. All four server assertions and stowing the
bucket passed. The detached inventory remains below the panel. The
search field, six upgrade sockets and five controls are independently
reachable. Compare the Forge template in [52082618646](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082618646) for the grid
and the working 1.21.1 Omni original in [51905372698](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51905372698) for the controls,
upgrade count and water exchange. These references establish the layout
and the SIU client proves the interaction. Neither is a stock 1.20.1
Omni opening.

### Expanded AE naming and Forge teardown

The [Forge original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51193231992)
at `ba4bf78f` and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51203499630)
at `e093315e` show the same Set Name frame, purple return tab, editable
`Crusher feed` text and Set button, with the window controls clear of
the tab. The hosted path now gives the original Expanded AE Ctrl and
middle-click handler the processing slot before the amount editor handles
ordinary middle-click. The server retained the name. The reference
then failed to open Omni Cells. The desktop run completed 637 checks
and captured 111 frames, but the JVM exited with a native fault in
`libawt_headless.so`. The [earlier run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51199575659)
at `406358fb` also faulted after its 621 checks and 106 frames.

The [follow-up Forge desktop run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206118755)
at `a99b5ec8` exited cleanly after 667 checks and 117 frames. The hosted
Ctrl gesture now opens its own X11 display, releases Ctrl and closes the
connection while Xtst remains loaded. This isolates native input from
GLFW's connection and leaves the game free to manage its own display.
The added Insert and Export Card actions changed individual slots, bulk
selection, both hotbar filters and reset state on the server.

### Wireless card editors

[Original 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51205131463)
and [original 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51205137348)
at `826b3f37` passed with 126 and 105 frames. In both, the Import Card
toggles positions and the Export Card assigns numbered filters. Right-click
clears a choice. The two small controls beside the rows apply the same
operation to the main grid or the hotbar independently. The Advanced AE
accessory slot opens to the left of the armor map. Its assignment and
removal were checked on the server. Block Picker Amount is a local view
of the wireless terminal. Clicking +16 then −1 changed the saved amount
from 1 to 17 to 16.

The [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51203486916)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51203493318)
desktop pilots at `e093315e` exposed a missing picker style and duplicate
tabs. The wireless parent constructed the view outside AE2's registered
screen factory. They also showed a disconnected Help rail, scaled filter
numbers drawn left of the body, and missing 1.21.1 armor icons. The editor
uses numbered positions in the native wells, with the actual stack names
in tooltips. Item transfers stay in the detached player inventory.

After correcting the picker document, control ownership and marker artwork,
[1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51205549033)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51205554692)
at `0b17c453` passed 791 and 680 checks respectively. The 132 and 108
frames include the selected helmet, second hotbar filter, Curios side
slot with filter 1, and amount 16. The two armor atlases now show the
correct silhouettes. The Help rail meets the body and the filter numbers
sit inside their respective wells. The lower picker buttons still touched
the bottom bevel. The follow-up keeps the six remaining blank rows before
the original player grid and checks all six steppers against the footer.

### Live Flow history and card footer

The [1.21.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51209170560)
and [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51209176723)
at `fda8f151` show 37 copper ingots entering the live network. The
terminal lists the most recent interval, so a second transfer of 37 iron
ingots gives Back a new entry to display. The [26.1.2 desktop reproduction](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51209465130)
still failed Back and title restoration after that fixture correction.
Core intercepted auxiliary mouse buttons before the active API window
could process non-slot clicks.

The [1.21.1 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51209889275)
at `d96aff17` passed 814 checks with 140 frames. The [26.1.2 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212355184)
at `9c672e84` passed 703 checks with 116 frames. Both preserve the copper
heading and chart, estimates tooltip, iron refresh, Back, Forward to the
copper graph and Back to a searchable list in a single session. The pin
now clears the detail banner. The monitor's six buttons wrap to two
columns and the emitter retains all eight amount buttons. Changes to
the curve, interval and threshold reached the server. The card amount
picker's bottom three buttons now have visible footer clearance.

### Access point and network instruments

Compare the [1.21.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51210311098)
and [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51210316116)
at `bfd0a268` with the [1.21.1 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212348961)
and [26.1.2 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212342551)
at `9c672e84`. Each original captured ten frames. Each desktop passed
51 checks with eleven frames. The independent player window supplies
both cards. The original booster well, two left tabs and linking arrow
remain clear. Infinity and Dimension display infinite range with 50
and 100 AE/t respectively. Both return to 16 m and 8 AE/t when removed.
The native analyser, color adjustment child and tick profiler retain
their original controls and close on the server. These cases cover an
unbound analyser and a canceled color change. They do not exercise
cross-dimensional radio range, live overlays or a complete profiler run.

The same radio steps ran on the following original and SIU pairs.
The 1.20.1 pairs also include an unbound network analyser.
Both 26.2 and 26.3 use the continuous side panel and passed 37 checks.
AE2 15 uses a separate panel. Comparing [51214035911](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51214035911) with the Fabric
original exposed a stray one-pixel join at the footer. The new Fabric
capture shows two complete edges with clear space between them and
43 passing checks. No ordinary Forge installation is inferred from the
Fabric result.

| Target | Original | SIU |
| --- | --- | --- |
| 1.20.1 Fabric | [51214042692](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51214042692) `560c8c14` | [51215667001](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51215667001) `e3f4fd31` |
| 1.20.1 named Forge | [51216510440](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51216510440) `f3624cd3` | [51216504060](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51216504060) `f3624cd3` |
| 26.2 NeoForge | [51213578529](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51213578529) `af12ccd2` | [51213572117](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51213572117) `af12ccd2` |
| 26.3 NeoForge | [51213589928](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51213589928) `af12ccd2` | [51213584387](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51213584387) `af12ccd2` |

The 1.20.1 Forge named development launch failed on both [51213553958](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51213553958)
and [51213547798](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51213547798). AEInfinityBooster 2.1.2 contains literal SRG injection
selectors without a refmap. ModDev maps method references but leaves
these strings in the old namespace. Only the QA copy of the pinned
Forge file receives four additional name translations from the same
ModDev mappings. The tool verifies the byte-for-byte inverse, accounts
for repeated injector names and records the exact selectors, original,
intermediate and final hashes in the remap lineage. The resulting
named pair passed with seven original captures and 43 desktop checks.
It includes the same unbound analyser and separate radio frames seen
on Fabric. This cannot establish production SRG behavior.

### Applied Flux and EnderDrives

| Target | Original | SIU | SIU checks and captures |
| --- | --- | --- | --- |
| 1.20.1 named Forge `38c70568` | [51229947108](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229947108) | [51229952418](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229952418) | 63 and 15 |
| 1.21.1 NeoForge `38c70568` | [51229936744](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229936744) | [51229941532](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229941532) | 72 and 18 |
| 26.1.2 NeoForge `69f0ce69` | [51228704211](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51228704211) | [51228710632](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51228710632) | 72 and 18 |

Use a Pattern Provider with a Network Tool in the player inventory.
The induction upgrade well remains just right of the original pattern
and return rows. The partner toolbox retains all nine slots. The
desktop separates it and the player inventory. Installing the card
changed the actual server slot and closing the provider closed its
companion. Using a charged 1k FE cell shows 17 FE and the original
three storage rows beneath search. On NeoForge the Flux Accessor
keeps its compact native controls, including Fast Mode and Output
only, with server confirmation. Exercise bus bindings separately.

Both disk types open the native Ender Frequency Selector directly.
Stepping the first color changed the number to 256 in Global mode.
The same orange, white and white columns and value remained after
close, server confirmation and reopen. Then both clients switched to
Private, selected input only and typed 7 after 256. Reopening after
server confirmation showed the same 2567, purple, white and gray
columns, input icon and Private label in each pair. Test Team mode
with two FTB Teams members, including a member leaving the team.
The Forge row used ModDev's named derivatives of the published inputs.

### Additional AE2 resource types

| Target at `cde77adb` | Original | SIU | SIU checks and captures |
| --- | --- | --- | --- |
| 1.20.1 named Forge | [51214267564](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51214267564) | [51214273054](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51214273054) | 39 and 6 |
| 1.21.1 NeoForge | [51214244641](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51214244641) | [51214250425](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51214250425) | 52 and 8 |
| 26.1.2 NeoForge | [51214255970](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51214255970) | [51214261891](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51214261891) | 26 and 4 |

On 1.20.1 and 1.21.1 the portable hydrogen cell shows 0.017 B,
burn time and density. On both NeoForge targets a powered terminal
attached through a storage bus to the prepared laser shows 57 Warden
Souls. The amount, key and tooltip agree with the original and the
laser count remains unchanged. Check chemical recipe transfer and
soul containers separately. The 1.20.1 run uses remapped copies.

Comparing the 1.21.1 Source cell exposed two caption problems. The
desktop inherited the fluid menu title, and both clients displayed
`ars_nouveau.category.source` because the installed Ars Nouveau
version renamed it. Source cells now use their item's localized name.
Only the 1.21.1 renderer falls back to `ars_nouveau.section.source`
when the old translation is absent and the new one is available.
The `f3624cd3` reruns on [named Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51216516346)
and [1.21.1 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51216523249)
show “1k Portable Source Cell” with clearance for every window control
and a resolved “Source” tooltip. Their 41 and 54 checks include both
strings, the actual stored key and server count.

## Applied Thaumaturge

| Version | Original on `d8aaf4a8` | SIU on `dce5ea9c` |
| --- | --- | --- |
| 1.21.1 with Applied Thaumaturge 1.1.1-BETA | [51221286664](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51221286664) | [51223109417](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51223109417) |
| 26.1.2 with the ATM11 1.2.1-BETA build | [51221296556](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51221296556) | [51223114390](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51223114390) |

Each original supplied 21 frames. Each SIU run recorded 168 assertions and
22 frames. Compare the same named PNGs at 1280 × 900, GUI scale 2.

* The Arcane Assembler retains its six gauges, wand, progress display and
  six-slot upgrade rail. Hover shows both the primal capacity and the relay
  state. The available-vis count varies with the loaded chunk.
* The mounted and wireless Arcane interfaces keep the green crafting grid,
  crystal sockets, research feedback and right-side tabs. The separate
  inventory can supply an oak log, collect four planks and leave the server
  grid empty. The inscriber substitution toggle and +100 emitter button
  both change the backing menu.
* The original Essentia buses use generic AE2 titles. SIU distinguishes
  storage, import and export from ordinary buses in simultaneous windows.
  The terminal, wireless variant and 1k cell also retain separate names.
  The cell lists 17 Aer with the Air tooltip. All eleven headers have
  measured title and control clearance.
* Hold the Thaumometer over the 17 clay balls in the wireless catalog.
  Leaving the row interrupts progress. A second uninterrupted hover
  completes the original scan and shows learned aspects. The server
  retains the tool, the seven physical clay balls and all network stock.
  SIU rechecks the visible entry and its serial before calling the native
  scan action. The optional inspection hook does not expose a movable slot.

These focused profiles do not establish automated Essentia movement,
vis-consuming recipes or research synchronization between remote players.

## Applied Construction Sticks

| Version | Original | SIU |
| --- | --- | --- |
| 1.21.1, `0755b89a` | [51223886185](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51223886185) | [51223892267](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51223892267) |
| 26.1.2, `092cdc11` | [51222470262](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51222470262) | [51222475582](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51222475582) |

The Diamond Stick passes through the right-hand linking input and emerges
below the original arrow. The powered Access Point stays at 16 m and 8 AE/t
after the two boosters return to inventory. Both clients check one matching
Shift hint before and after linking. Those checks inspect the real expanded
tooltip text on the isolated hosted display. The screenshots record the
ordinary unmodified pointer state.

Open Stick Options keeps all six controls and color-coded modes in
the author's standalone screen. Restriction advances from None to Left/Right
and survives a server check and reopen without losing the grid link. The
1.5.1 release polls a held key, whereas 3.2.2 consumes a click. The 1.21.1
runs also load ATM10's Invasive Optimizations and compare the AE2 fuzzy key
damage limit to the linked item. No placement, undo, preview or timing
measurement is implied.

## Refined Construction Sticks

The two NeoForge versions use the same six-button Construction Sticks options
screen and different controller interactions. On 1.21.1, Refined Sticks 1.2.2
requires crouching before using the Diamond Stick on the controller. An ordinary
click opened the controller instead, on both clients. The 2.0.7 release in
ATM11 accepts a direct click.

| Game | Commit | Original | SIU | SIU checks |
| --- | --- | --- | --- | --- |
| 1.21.1 | `8e16341b` | [51227656373](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51227656373) | [51227661342](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51227661342) | 148 |
| 26.1.2 | `68d78aac` | [51226092072](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51226092072) | [51226097566](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51226097566) | 147 |

After binding, the options shortcut opened without a container. Side-by-side
review of the options, change and reopen frames showed the same button bounds
and colored labels. Both clients preserved the change from None to Left/Right.
The probe checked the linked and unlinked Shift text and read both the target
position and restriction back from the server stack. This does not cover
building, undo or pulling stock from the linked network.

## ME Requester

The block and terminals share the server's request rows. The two newer
releases allow a configurable number of rows. The desktop sends that count
with each tracker, reads the native request manager and uses the current
screen's footer artwork. The older screen exposes its own sheet and footer.
The scroll rail only participates in the title area and hit testing when
visible. AE2 text widgets report an inset cursor rectangle, so their full
outer bounds are recorded before they are laid out again.

| Target | Original | SIU at `cdc5032c` | SIU checks and captures |
| --- | --- | --- | --- |
| 1.20.1 mapped Fabric 1.1.4 | [51229758198](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229758198) | [51229763339](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229763339) | 349 and 55 |
| 1.20.1 named Forge 1.2.1 | [51231263222](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51231263222) at `c1b259a0` (partial) | [51229752838](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229752838) | 705 and 124 |
| 1.21.1 NeoForge 1.5.1 | [51229737089](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229737089) | [51229742522](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229742522) | 864 and 149 |
| 26.1.2 NeoForge 1.5.2 | [51228090724](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51228090724) at `7df886ed` | [51229731716](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229731716) | 753 and 125 |

In each pair, disable the first row, copy three oak logs to the ghost cell
and put the real stack away. Type 37 and 8 and click Submit. Open the
mounted terminal, replace 37 with 41, press Enter and re-enable the row.
On the two modern targets the linked wireless item turns it off again.
The backing block, source inventory and both cursors were checked between
actions. The edited frames match the original control spacing and status
strips. SIU shortens the terminal caption before its controls, leaves
the search box and wireless sockets intact and separates the inventory.

The Forge original reached 118 frames, including the basic wireless
terminal on a powered grid, before reproducing the separate upstream
Omni Cells issue above. That job failed at the final portable cell.
For the remaining checks,
connect two requesters with different row counts, edit the last row,
filter until the scrollbar disappears, then clear the filter. Move the
window, change GUI scale and verify the same row and correct requester
are still targeted. Have a second player edit a different row, then
disconnect and reconnect while a request is running.

## Step Crafter

The five device menus share Refined Storage’s transport. The Step Crafter
holds an actual encoded pattern. The Step Requester instead copies a
resource from the cursor. Its third field controls the batch size. Both
editors belong to their opening menu, including when the desktop hosts
other terminals. The two managers discover a device on the same powered
network. The monitor has its own task list on the left.

Initial captures on `a0e27e45` ([51230826886](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51230826886) and [51230821591](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51230821591)) exposed
two missing upgrade cells and a clipped task list. Retaining the full
two-column side panel and the native task area corrected both.
On `276b9b78`, [51232967639](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51232967639) accepted keyboard input, while [51232918918](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51232918918)
left the initial machine name unchanged. Step's own name box had focus
while the screen still pointed to the edit button. Its screen now
receives keystrokes whenever the visible inner field owns focus.

Both NeoForge pilots on `471334af` passed 106 checks with 22 captures
including reload (1.21.1 original [51234030789](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51234030789), desktop [51234025231](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51234025231),
26.1.2 original [51234020000](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51234020000), desktop [51234015389](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51234015389)). The probes entered
**Copper line**, checked the authoritative name, inserted an oak-log
pattern, Shift-clicked to configure 11 and 48, and checked the stored
thresholds. A plain click on the requester edited 11, 48 and 7 without
moving the 32 stone. Both manager searches hid their groups and restored
them when cleared.

Those passes still exposed an artwork fault. The original rendered oak
planks with amount badges. The desktop displayed the encoded pattern
itself and 26.1.2 omitted its badges. Refined Storage normally decides
which item to show by inspecting the current Minecraft screen. A desktop
window must query its own screen. The occupied-slot renderer now asks
the original pattern screen for its output and uses Step's amount and
status painter. The real stack stays in the machine slot for transfer,
drag and hit testing.

The desktop comparisons on `282bd0f9` ran 133 checks each on NeoForge.
The 1.21.1 pair used original [51237804238](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51237804238) and desktop [51240870912](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240870912).
The 26.1.2 pair used original [51236832383](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51236832383) and desktop [51240876241](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240876241).
Both desktop pattern cells showed oak planks, the original threshold
badges and the warning marker. The complete pattern and requester
tooltips extended beyond the compact frame. Earlier 26.1.2 captures
had clipped the immediate tooltip at the frame and let the generic
one overlap it.

Alt-clicking offered planks in the crafting grid. SIU dismissed a trial
request with no server task, returned to the same grid, then submitted
37 with the original amount dialog. Submission and closure issue two
packets in the same input event. Both must reach the server in order
for the dialog to return. The monitor showed the 37-plank task and
its red missing-log row, matching the native task list and scrollbars.
The visible Cancel button removed the task on the server.

Fabric clients on `c3a951db` ran the same 133 checks on 1.21.1
([51242186764](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51242186764)) and 26.1.2 ([51242191629](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51242191629)). In both captures the plank
badges, requester and pattern tooltips, missing-log task and Cancel
buttons matched the NeoForge layouts. The Fabric originals at
`7afdddc1` (1.21.1 [51248136956](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248136956), 26.1.2 [51248142054](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248142054)) confirmed the
same thresholds, resource artwork, full task list and warning marker.

The extended NeoForge case at `10840d4d` ran 150 checks on each desktop.
The 1.21.1 pair used original [51249706086](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249706086) and desktop [51249696880](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249696880).
The 26.1.2 pair used original [51249711461](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249711461) and desktop [51249701230](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249701230).
Start a batch of four planks while storage is empty. Deposit a log by
clicking the grid and wait for the offered oak planks to show four.
Verify the finished task left the queue and only four planks remain
on the server. Withdraw them into the player's inventory and verify
the storage is empty again. The second order for 37 remains available
for cancellation from the monitor. The original and desktop captures
agree on the output, quantity tooltip, Alt shortcut and amount dialog.
At the tested 1.21.1 size, raising the player window can cover the
middle of the tall grid. The first cell and the crafting tools remain
accessible. Fabric batch delivery, multiple simultaneous requesters
and persistence across restarts still need checks.

## Adding a case

Add a case label and block ID to `qa/atm/reference.py` and its integrated counterpart
in `InWorldGameplayHarness.addStagedClientInteractions`. Keep the GUI package expectation
in `SCREEN_PACKAGES` and the required integrated frame in `qa/atm/client.py`. The Powah
case list already comes from the packaged profile. For a nonstandard opening state,
add preparation in `NativeReference.place` or a dedicated interaction after the normal
open step. The `Client` and `ModernGame` sources isolate version-specific Minecraft calls.
