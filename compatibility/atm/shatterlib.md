# OctoLib and ShatterLib

The [library profile](../../qa/atm/libhooks.py) loads the pinned project 916747
archive, using Architectury where required. The mod ID changes from `octolib`
to `shatterlib` at 1.21.11. No independent inventory or gear menu is registered
by the library for normal play. The packaged sample screens in later archives
are development tools. The [Relics profiles](relics.md) additionally exercise
the real Forge and ATM10 consumers ([52104982494](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52104982494) and [52109460436](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109460436)).

| Target | Library | Original | Packaged SIU | Paired visual review |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge | 0.5.0.2 | See below | [52219791595](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219791595) | No particle or editor API |
| 1.21.1 NeoForge | 0.6.3.3 | [52220714713](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52220714713) | [52220711144](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52220711144) | [52221573345](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52221573345) |
| 1.21.11 NeoForge | 0.6.0.9 | [52219784400](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219784400) | [52219780733](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219780733) | [52221577115](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52221577115) |
| 26.1.2 NeoForge | 0.7.0.2 | [52220427192](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52220427192) | [52220423360](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52220423360) | [52221581085](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52221581085) |
| 26.2 NeoForge | 0.7.0-beta.1 | [52220441706](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52220441706) | [52220438029](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52220438029) | [52221585103](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52221585103) |
| 26.3 NeoForge | 0.7.0-beta.6 | [52220448816](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52220448816) | [52220445189](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52220445189) | [52221588774](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52221588774) |
| 1.20.1 Fabric | 0.5.0.2 | See below | [52219787920](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219787920) | No particle or editor API |
| 1.21.1 Fabric | 0.6.3.3 | [52220707322](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52220707322) | [52220703616](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52220703616) | [52221592682](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52221592682) |
| 1.21.11 Fabric | 0.6.0.9 | [52220477793](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52220477793) | [52220474168](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52220474168) | [52221596507](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52221596507) |
| 26.1.2 Fabric | 0.7.0.2 | [52220456170](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52220456170) | [52223682964](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52223682964) | [52224806441](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52224806441) |
| 26.2 Fabric | 0.7.0-beta.1 | [52220463118](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52220463118) | [52220459760](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52220459760) | [52221600695](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52221600695) |
| 26.3 Fabric | 0.7.0-beta.6 | [52220434418](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52220434418) | [52220430932](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52220430932) | [52221604379](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52221604379) |

## Screen and HUD lifecycle

OctoLib 0.5.0.2 has a trail-render mixin and configuration serialization,
without this screen particle API or a client settings screen. Its two standalone
profiles check class loading, world entry, native panels, inventory interaction
and return. The older Forge Relics comparison covers the actual UI consumer.

On the other ten targets [a hosted consumer](../../functional-tests/src/main/java/org/siu/fixture/UiParticles.java) emits a
stationary diamond at the same coordinates in the screen and HUD layers.
It waits for library ticks, uses a real PolyLib button, closes the panel,
then waits for both particles to expire. It checks that the screen keys
and HUD particle have left the publisher's collections. A second screen on
1.21.1 exercises the base `Screen.render` hook because PolyLib replaces
that method on this release. Both clients show zero diamond pixels on this
PolyLib panel and 480 on the pause screen.

The paired reviews compare the exact turquoise and highlight masks. The HUD
gave 480 pixels on each target and zero after expiration. Early comparisons
[52221112298](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52221112298) and [52221123859](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52221123859) used an absolute brightness threshold that missed
the clearly visible vignetted sprite in both SIU 26.2 frames. The final reviews
use the color contrast and the same original and desktop frames.

## Fabric 26.1.2

[The earlier comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52221119935)
found zero screen pixels in both clients, despite the active particle and
working HUD. ShatterLib 0.7.0.2 attempts an optional injection inside
`GameRenderer.render`. Minecraft calls the screen from `extractGui` on this
release. NeoForge provides a separate publisher event.

[The Fabric hook](../../compatibility/shatterlib/src/fabric/java/com/salts_inventory_update/compat/ShatterParticles.java) registers the public screen particle
renderer through Fabric's after-extract event only for this build. It leaves
ticks, HUD rendering and cleanup alone. The repaired screen has the exact
480-pixel footprint of the working original HUD. [52221569515](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52221569515) checked the initial
hook without ShatterLib. A subsequent NeoForge compile ([52222501066](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52222501066)) exposed
that the build includes the Fabric source tree. The hook now lives in an
explicitly Fabric-only directory. The table records the repeat Fabric run,
and [52223711676](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52223711676) confirms the 26.1.2 NeoForge client loads without ShatterLib.

## Configuration screens

The [sample consumer](../../functional-tests/src/main/java/org/siu/fixture/ShatterSettings.java) uses the library's own 26.x client
schema, registering it only when the development initializer has not done so.
It opens both constructor-based layouts, focuses search, types `item` including
the inventory key, advances between matches with Enter, then checks Escape
clears, releases focus and exits in three steps. The second layout shows the
configuration sidebar. The paired comparisons found zero changed settings
or navigation button pixels in the measured regions. The test does not
claim that an ordinary player gets a separate Mod Menu entry for this schema.
