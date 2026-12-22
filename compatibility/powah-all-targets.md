# Powah! windows across supported targets

Compatibility has adapters for eleven menu layouts and twelve opening routes.
Ender Gate opens the Ender Cell menu and keeps its own title. All routes use
the installed Powah menus. Core and the public API are unchanged by these ports.

| Minecraft | Loader | Reviewed Powah release | Evidence at the time of the port |
| --- | --- | --- | --- |
| 1.20.1 | Fabric | 5.0.11 | Prior focused live checks retained |
| 1.20.1 | Forge | 5.0.11 | Prior focused live checks retained |
| 1.21.1 | NeoForge | [6.2.10](https://www.curseforge.com/minecraft/mc-mods/powah-rearchitected/files/8011715) | ATM10 8.8 version, prior live checks |
| 26.1.2 | NeoForge | [7.0.4-alpha](https://www.curseforge.com/minecraft/mc-mods/powah-rearchitected/files/8025339) | ATM11 1.0.0 version, prior live checks before sharing the implementation |
| 26.2 | NeoForge | [8.0.1-alpha](https://www.curseforge.com/minecraft/mc-mods/powah-rearchitected/files/9549141) | Publisher JAR inspection and shared adapter |
| 26.3 | NeoForge | [9.0.0-alpha](https://www.curseforge.com/minecraft/mc-mods/powah-rearchitected/files/9561184) | Publisher JAR inspection and shared adapter |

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
- New native tank clicks are preserved: left-click fills from the shared cursor
  or fills an empty carried container; right-click drains into it. The original
  item/fluid capability rules stay in charge. Cursor results are committed
  through SIU's public shared-cursor API.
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
long titles and high-resolution transparency masks. The live suite also needs
all twelve real openings, server-side action results and visual review at
each supported target. Compare captures of the filled and drained tanks,
the channel selector, the activated reactor and the moved exterior buttons
against their original positions and the gallery below. Use the current
GitHub run and commit for acceptance.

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
