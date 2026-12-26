# Powah! windows across supported targets

Compatibility has adapters for eleven menu layouts and twelve opening routes.
Ender Gate opens the Ender Cell menu and keeps its own title. All routes use
the installed Powah menus. Core and the public API are unchanged by these ports.

| Minecraft | Loader | Reviewed Powah release | Evidence at the time of the port |
| --- | --- | --- | --- |
| 1.20.1 | Fabric | [5.0.11](https://modrinth.com/mod/KZO4S4DO/version/6beFT60p) | 151 hosted checks and 22 frame pairs |
| 1.20.1 | Forge | [5.0.11](https://www.curseforge.com/minecraft/mc-mods/powah-rearchitected/files/6828054) | 151 hosted checks and 22 frame pairs |
| 1.21.1 | NeoForge | [6.2.10](https://www.curseforge.com/minecraft/mc-mods/powah-rearchitected/files/8011715) | ATM10 8.8 version, 145 hosted checks including a cable face edit |
| 26.1.2 | NeoForge | [7.0.4-alpha](https://www.curseforge.com/minecraft/mc-mods/powah-rearchitected/files/8025339) | ATM11 1.0.0 version, 145 hosted checks including a cable face edit |
| 26.2 | NeoForge | [8.0.1-alpha](https://www.curseforge.com/minecraft/mc-mods/powah-rearchitected/files/9549141) | Packaged client and native comparison passed at `c3e7f28a` |
| 26.3 | NeoForge | [9.0.0-alpha](https://www.curseforge.com/minecraft/mc-mods/powah-rearchitected/files/9561184) | Packaged client and native comparison passed at `c3e7f28a` |

The two latest ports cover releases published after the November 2, 2026
review. The ATM audit found no matching 1.21.11 or newer Fabric release in the
[Modrinth releases](https://modrinth.com/mod/powah/versions) and
[CurseForge releases](https://www.curseforge.com/minecraft/mc-mods/powah-rearchitected/files/all).

## NeoForge 26.x port

The [shared implementation](powah/src/main/java/com/salts_inventory_update/compat/powah)
and its mixin manifest are included only in the three reviewed NeoForge 26.x
builds. Bootstrap requires both NeoForge and Powah. The mixin plugin checks for
each target before applying it. The cable opening hook runs on both sides.
Packet redirection, tank interaction and atlas reloads are client-only.

| Release | Inspected publisher JAR SHA-1 | Required mods in addition to NeoForge |
| --- | --- | --- |
| 7.0.4-alpha | `be3142e30305d4992d3569d966f42d684d7f54af` | Cloth Config and GuideME ≥ 21.1.7 |
| 8.0.1-alpha | `6f934f74f6fa33ff5fe60619b2d65ca304523a54` | Cloth Config and GuideME ≥ 21.1.7 |
| 9.0.0-alpha | `4f52453f62bef348e51b075c6e89b51302daa63a` | Cloth Config and GuideME ≥ 26.3.7-alpha |

In all three JARs, the menu registry, eleven concrete menus, eleven concrete
screens, network packets, cable and Ender Gate opening code, and container
artwork match byte for byte. The 8.x base menu uses Minecraft's renamed
fallback block entity registry. The 9.x texture helper uses Minecraft's newer
render pipeline type. The native screen still submits its draw through
`GuiGraphicsExtractor`.

Powah 9 recognizes mouse buttons 1 and 3 for tank fill and drain. Earlier
releases use 0 and 1. SIU forwards the original button data and the Powah hook
receives the resulting drain flag. Remapping the event in Compatibility would
break 26.3 input.

The original screen references and approved designs in the local
`output/powah-window-design/` gallery show why the adapter keeps the
machine panel intact. The player inventory is
separate. Every non-cable panel has the original right-side energy and
redstone controls. The reactor adds a left-side generation button. The cable
keeps both controls inside its compact face selector. Long titles widen the
frame around the centered machine. Transparency masks and palette samples use
logical 256-pixel atlas coordinates even for higher-resolution resource packs.
Pin, lock and Shift-sort icons use the same control state mapping as AE2.

## Modern adaptations

- The native working atlases are identical across the reviewed 5.x through
  9.x publisher jars. The approved gray/teal frames, native slot artwork,
  channel strips, gauges and attached controls retain their layout.
- The 26.1.2 release renames container classes to menus and exposes the owning
  tile through `blockEntity`. Reconstruction and cable-face retention use
  these actual names. Native image color access, dynamic frame registration
  and the NeoForge reload-listener event match the newer client APIs.
- The modern packets are typed payload records. Compatibility uses the
  publisher's stream codecs, checks the authenticated owner, position, face,
  channel and applicable menu, and invokes its original action handlers.
- The original tank handler chooses whether to transfer fluid from the
  carried container or drain into it. Powah's item and fluid capability rules
  stay in charge. SIU commits the result through its public shared-cursor API.
- The 1.21.1 native fluid draw bypasses GUI capture, so its publisher renderer is
  reused on the final surface with native tint and fill. The 26.x renderers
  already use the new GUI extractor and need no duplicate overlay.
- Binding cards retain their native bound-player data components. Ender Cell's
  hidden upgrade helper remains usable through quick move without adding a
  visible helper slot. Non-container guide and world interfaces retain their
  original handling.

## Hosted verification

[PowahLayoutTest](powah/src/test/java/com/salts_inventory_update/compat/powah/PowahLayoutTest.java)
covers frame dimensions, separation of player and helper slots, hit mapping,
long titles and high-resolution transparency masks. The
[world fixture](../functional-tests/src/main/java/org/siu/fixture/PowahFixture.java)
supplies identical blocks, fuel and click targets to a client without SIU
and to the packaged Core 0.1.7 and Compatibility 0.1.4 clients.

All four GitHub Actions runs below passed on
`c3e7f28aa987ce0be60f815cd61e6168bdae6ce7`. Each integrated-server SIU
run recorded 141 passing steps and checks plus 22 captures. Each reference
recorded 21 captures. The paired sets cover twelve opening routes, eight
changes of state and the inventory after resource reload. SIU also captured
the world after closing. Both 26.3 clients recovered from a swapchain
resize warning before producing the 1280 × 900 evidence at GUI scale 2.

| Minecraft | NeoForge, Cloth Config, GuideME | Native | SIU |
| --- | --- | --- | --- |
| 26.2 | 26.2.0.90, 26.2.171, 26.2.2-alpha | [Reference 51143939031](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51143939031) | [Gameplay 51143924270](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51143924270) |
| 26.3 | 26.3.0.100, 26.3.172, 26.3.7-alpha | [Reference 51143946178](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51143946178) | [Gameplay 51143931464](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51143931464) |

### Capture review

Compare files with matching `powah-` names in the run artifacts. The table
records the pairs reviewed by eye. Both clients on both releases executed
all cases. The SIU checks require the expected window definition, positive
dimensions, a captured session, and closure. The eight action checks require
a change from the initial machine state and confirm the result on the
integrated server. Screen images alone cannot prove that a machine accepted
an action.

| Capture suffixes | Reviewed pairs | Observations |
| --- | --- | --- |
| `energy_cell`, `cell-redstone` | 26.2 | Both energy slots keep the lightning stencil. The exterior right tab changes from dark to red when the machine enters ON mode. The face grid above stays aligned. |
| `energy_discharger`, `energy_hopper` | 26.2 | All seven battery wells sit under the striped display on the discharger. The hopper keeps its shorter, display-only panel. Both titles fit alongside SIU's overflow and close buttons. |
| `ender_cell`, `cell-channel`, `ender_gate`, `gate-channel` | 26.3 | Both teal strips show twelve positions and move the bright outline from 1 to 2. The gate retains its own title, restricted face grid and 2k FE/t rate. The cell shows 4k FE/t. The fixture checks the actual tile type to distinguish these two users of one menu. |
| `furnator`, `furnator-active` | 26.3 | Moving eight coal to the central well leaves seven visible after ignition. The burn indicator fills and the bolt turns red. The count stays inside the original slot. |
| `magmator`, `magmator-active` | 26.3, active also 26.2 | The bolt changes color and the orange lava texture starts at the base of the right tank. The empty bucket returns to the cursor. |
| `thermo_generator`, `thermo-active` | 26.2, active also 26.3 | With magma below the machine, a water bucket changes 0 FE/t to 80% (48 FE/t). Both clients show blue water within the lower tank and the empty bucket on the cursor. Both tank actions produced stored energy. |
| `player_transmitter` | 26.3 | The antenna is intact above the card well. The long title clears the overflow controls and the native face selector remains attached. |
| `solar_panel` | 26.2 | The red fill starts at the left edge. Both captures read 1,200/80k FE and 320 FE/t with the same active faces. |
| `energy_cable` | 26.2 | Clicking the south arm opens the compact South row. Both in-panel controls and the full Starter title are visible. There is no second exterior redstone tab. |
| `reactor`, `reactor-auto`, `reactor-active` | 26.2, active also 26.3 | The client places 36 Basic reactor blocks and opens the formed structure through its west shell. The left generation tab turns red. Eight uraninite produce the green vertical fuel column beside the thermometer. Both side tabs, three input wells and the native reactor illustration remain clear. |

SIU moves the title into the drag area and keeps the original working panel
at its native scale. The separate three-row inventory appears below the
machine for item interactions. The HUD hotbar stays available. The 26.2
post-reload comparison shows one SIU inventory and no remaining machine
window. This checks recovery after closing the machines. It does not
exercise reloading during a transfer.

### Isolated ATM10 and ATM11 versions

The original and SIU runs used identical files from the pack locks.
The paired comparison jobs joined 21 captures each from `7955cd8d`.
I inspected the paired sheets for both versions.

| Minecraft | NeoForge, Cloth Config, GuideME | Original | SIU | Paired captures |
| --- | --- | --- | --- | --- |
| 1.21.1 | 21.1.268, 15.0.166, 21.1.22 | [51195629883](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51195629883) | [51195617393](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51195617393) | [51197243406](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51197243406) |
| 26.1.2 | 26.1.2.130, 26.1.170, 26.1.17-beta | [51195636723](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51195636723) | [51195623676](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51195623676) | [51197249621](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51197249621) |

Both layouts preserve the seven battery wells, the two distinct Ender
titles, all twelve channel indicators, the redstone button and the
reactor's left generation tab. Both active Thermo Generators read 80%
and 48 FE/t. The isolated 1.21.1 draw also includes both liquid columns
inside their original gauge bounds. The SIU Furnator and Magmator show
an outlined bolt at rest and a colored bolt when running. The original
1.21.1 showed a colored bolt even before receiving fuel. The active
captures and server checks establish actual generation independently
of a particular animation frame.

A second pass on `25690399` added a click on the cable's left face
control. The probe checks all six initial modes, opens the connected
South arm and requires only South to switch from ALL to EXTRACT on both
client and server. Each SIU run passed 145 checks and captured 23 frames.
Each unmodified reference client captured 22 frames.

| Minecraft | Original | SIU |
| --- | --- | --- |
| 1.21.1 | [51197810585](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51197810585) | [51197798509](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51197798509) |
| 26.1.2 | [51197817813](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51197817813) | [51197804483](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51197804483) |

For follow-up runs use `powah-` and `reference-powah-` with a Minecraft
version, adding `-fabric` for Fabric. The follow-up interaction runs below
are separate from the full-pack checks.

## Minecraft 1.20.1 live comparisons

The loader versions use separate published binaries. Forge 47.4.0 ran with
Architectury 9.2.14 and Cloth Config 11.1.165. Fabric Loader 0.19.5 used Fabric
API 0.92.11+1.20.1, Architectury 9.2.14, Cloth Config 11.1.136 and the embedded
Team Reborn Energy 2.2.0. Both runs used the regular mod's opening actions.

| Loader | Original | Packaged client | Paired evidence |
| --- | --- | --- | --- |
| Fabric | [bdf4ce12](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51198163927) | [1dee5119](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51200130429) | [22 pairs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51201392877) |
| Forge | [1dee5119](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51200136408) | [4a9a0cff](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51202261148) | [22 pairs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51203614762) |

Reviewed all 21 Powah pairs and the post-reload inventory pair on each loader.
The SIU-only final world frame confirms desktop dismissal. The generator
fixtures use a bucket on the block, then reopen the menu. Powah 5 lacks the
later tank action packet. A dismantled Furnator can return coal to the selected
slot, so the Forge fixture stows it before equipping the next bucket. The
reactor check requires the complete structure and consumption of all 36
pieces even if another drop lands in the hand.

Both versions kept the cable direction, side controls, Ender Gate title,
channel selector, discharge cells, generator gauges and reactor controls.
Changing the South cable face left the other faces alone. The active reactor
shows a green bar with the generation tab attached to its left. Lava, water
and fuel were visible in the same places as the originals, with the player
inventory separate. Forge showed 80% (48 FE/t) on the active Thermo Generator.
Fabric showed 66% (2 FE/t). Each matched its own reference. Empty-generator
animation samples differed in brightness, and Fabric's empty Thermo Generator
showed a zero rate in SIU while the reference had a blank panel. The loaded
rates, tank state and returned buckets were verified. Other scales, resource
packs and separate remote players remain outside these focused runs.

## Powered interaction and lifecycle checks

The paired runs use the installed mod's menus and controls. The last column
repeats the desktop actions and adds a complete transmitter close and reopen,
card extraction, GUI scale changes, a live resource reload and reactor drags.

| Target | Original | Desktop | Frame comparison | Extended desktop |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge | [51926588794](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51926588794) | [51927587954](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927587954) | [51928489561](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928489561) | [51929860160](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929860160) |
| 1.20.1 Fabric | [51926595568](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51926595568) | [51927491543](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927491543) | [51928493621](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928493621) | [51930549775](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930549775) |
| 1.21.1 NeoForge | [51926580731](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51926580731) | [51927487629](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927487629) | [51928497639](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928497639) | [51929863348](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929863348) |
| 26.1.2 NeoForge | [51927498242](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927498242) | [51927494732](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927494732) | [51928501726](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928501726) | [51930543286](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930543286) |
| 26.2 NeoForge | [51927505622](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927505622) | [51927501921](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927501921) | [51928505310](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928505310) | [51930546417](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930546417) |
| 26.3 NeoForge | [51926573827](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51926573827) | [51927483832](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927483832) | [51928341881](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928341881) | [51929856856](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929856856) |

Originals ran at `234bf76bd` or `20b64632e`. Paired desktops ran at
`20b64632e` except Forge at `52776b366`. The extended runs at `98edc701f`
(Forge, 1.21.1 and 26.3) and `6a75422ca` (the other three) passed 190
checks with 28 captures per 1.20.1 loader, 198 with 30 on each newer target.

- Bind the card in hand and place it in the transmitter from the separate
  inventory. The small status indicator changes from red to green above the
  card in both interfaces. Close all windows, use the same transmitter again
  and retrieve the card. Powah's owner lookup must resolve to the same player
  before and after removal, with one card and no carried duplicate.
- Focus the Ender Cell before Shift-clicking the upgrade. With the player
  inventory focused, quick move can legitimately route to the hotbar.
  The consuming slot is hidden. Check the source item, cursor and exact
  capacity increase on the server. The channel strip and energy panel remain
  visible, including the new capacity.
- On 1.21.1 and later, fill a running generator again and right-click the
  gauge with the empty bucket. Compare the residual fluid, live gauge,
  empty bucket and filled bucket. The 26.3 Thermo Generator pair shows
  80% and 48 FE/t with the same blue column. Both Magmator captures retain
  the short lava column. 1.20.1 uses world fills as described above.
- At GUI scale 3 drag the powered reactor into the upper left corner.
  Disable generation mode with its left attachment, reload resources, drag
  to the lower right corner and enable it again. Both attachment bounds
  stay inside the viewport, including the 14-pixel left and 22-pixel right
  extensions. Confirm both mode transitions on the server and return to scale
  2 with stored energy and the same live reactor.

The transmitter check reopens the block within the same world. Disconnect,
server restart, alternate artwork and separate remote players still need
their own evidence.

## Historical baseline

The November 2026 runs on 1.21.1 and 26.1.2 passed 125 focused live assertions each using the original
publisher jars and unchanged shipping Core jars. Checks cover all twelve
opening routes, dimensions, complete native slot/control mapping, exclusion of
embedded player cells, all-face and individual-face controls, three redstone
modes, non-default cable faces, Ender Cell/Gate channels, energy-item transfer,
binding-card validation and component preservation, active generation, formed
Reactor controls, tank fills, native quick-move upgrades and window lifecycle.

The native tank fill/drain action was checked separately on Reactor, Magmator
and Thermo Generator, including the returned bucket and empty-tank state.
Saved image checks verify visible fluid color and the last fill row. The full
window galleries and active captures were visually inspected.

This is focused affected-window verification, not a complete gameplay suite.
Dedicated multiplayer, every tier/automation configuration, alternate resource
packs and optional mod combinations were not exhaustively tested.

The local November archive under `output/powah-all-targets/` includes
`verification.json`, `compatibility-table.md`, `1.21.1-all-windows.png`
and `26.1.2-all-windows.png`. These captures and dated checks are outside
version control.
The [1.20.1 implementation report](powah-1.20.1.md) retains the baseline evidence.

Those checks predate the shared adapter. They establish a comparison baseline
only. Fresh GitHub results are required for the current builds and full packs.
