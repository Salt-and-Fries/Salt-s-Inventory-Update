# Architectury screen events

Architectury supplies screen lifecycle events and widget access. The
subscriber owns the actual interaction. The same library also exposes
unrelated registration, networking and input APIs. The evidence here
covers the paths the audited inventory screens use.

## FTB Library on 1.x

All six FTB Library archives in the [sidebar scenarios](ftb-sidebar.md)
register `FTBLibraryClient.guiInit` with Architectury's
`ClientGuiEvent.INIT_POST`. On an eligible screen this handler passes a
`SidebarGroupGuiButton` to `ScreenAccess.addRenderableWidget`.
The desktop substitutes a single [inventory attachment](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/FtbSidebar.java)
for the original inventory host. Opening another window must not clone
the group. These runs exercise the installed subscriber and its native
launcher controls rather than relying on a mod list.

The file IDs below correspond to the Architectury SHA-512 digests in
[route-files.csv](route-files.csv), matched to the files in both run
receipts. Compare `ftb-inventory` in each pair. The three groups begin
in the upper left, the 1.20.1 layouts show nine icons, and the later
ones show eleven. There is one set of controls, with the same hovered
map tooltip. The vanilla dimmer and desktop world backgrounds differ.
The original and desktop tests both open the server trash menu from
there. See the sidebar notes for the other launchers and upstream
JEI differences.

| Minecraft and loader | Architectury file | Original | Desktop |
|---|---|---|---|
| 1.20.1 Forge | 5137938 | [52061892630](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061892630) | [52061889449](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061889449) |
| 1.20.1 Fabric | 5137936 | [52058287423](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058287423) | [52067718756](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067718756) |
| 1.21.1 NeoForge | 9608861 | [52066438190](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066438190) | [52066434825](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066434825) |
| 1.21.1 Fabric | 9608862 | [52066459152](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066459152) | [52066455710](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066455710) |
| 1.21.11 NeoForge | 7339257 | [52058299454](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058299454) | [52065136951](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065136951) |
| 1.21.11 Fabric | 7339256 | [52058305478](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058305478) | [52065139912](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065139912) |

## 26.x consumers

FTB Library on 26.x no longer requires the Architectury sidebar bridge.
[Stellaris](stellaris.md) 2.0.11 on Fabric 26.1.2 uses
`MenuScreenRegistry` in `StellarisFabricClient` to associate its
publisher menus and screens. [52069829870](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52069829870) used the exact
Architectury 20.2.20 artifact 10515986. It passed the tablet,
research, production and cargo flow. The [52069832965](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52069832965)
original lost its occupied output in the publisher laboratory. This
is a partial native comparison. NeoForge [52069806704](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52069806704)
instead uses ATM11's 20.2.19.

The six [Reborn](carving.md) desktop runs load the target 26.x
Architectury files. Neither Chisel nor Cryonic Config in those
releases directly references the screen API. The carving results
establish coexistence only.

### Direct observation

On Fabric, `MixinScreen` forwards initialization to
`ClientGuiEvent.INIT_POST`. The NeoForge adapter
`EventHandlerImplClient` forwards `ScreenEvent.Init.Post` to that
same API. The [compass scenarios](compasses.md) load the matching
standalone libraries. Their [observer](../../functional-tests/src/main/java/org/siu/fixture/ArchitecturyScreens.java)
registers with the public API for each real transition and checks
that the callback and its `ScreenAccess` both name the opened screen.
It removes itself in a `finally` block and checks for listener
retention. The observer adds no widgets.

Opening a compass selector and opening inventory from the world each
initialize one Minecraft screen. Adding Character to an existing
desktop must initialize none. The separate `compass-character` frame
requires both windows on the same desktop without an open server
container. There is no standalone Character window in the original.

| Minecraft and loader | Architectury file | Original | SIU |
|---|---|---|---|
| 26.1.2 NeoForge | 10515987 | [52075244263](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075244263) | [52075241438](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075241438) |
| 26.1.2 Fabric | 10515986 | [52074766298](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074766298) | [52074763051](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074763051) |
| 26.2 NeoForge | 10516037 | [52075800597](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075800597) | [52075797491](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075797491) |
| 26.2 Fabric | 10516036 | [52075794357](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075794357) | [52075791192](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075791192) |
| 26.3 NeoForge | 10516099 | [52074772937](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074772937) | [52074769661](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074769661) |
| 26.3 Fabric | 10516098 | [52076172567](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076172567) | [52076169491](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076169491) |

All listed desktop pairs have separate inventory and character frames
with no duplicated post-init event. See [compasses](compasses.md#comparison-results)
for the specific commits and capture counts.
