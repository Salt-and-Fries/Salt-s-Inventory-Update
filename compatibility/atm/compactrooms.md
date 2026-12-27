# Compact Machines

[The focused profiles](../../qa/atm/compactrooms.py) cover two different releases. Forge 1.20.1 uses 6.0.3, [file 6000230](https://www.curseforge.com/minecraft/mc-mods/compact-machines/files/6000230). NeoForge 1.21.1 uses 7.0.89, [ATM10’s file 9805199](https://www.curseforge.com/minecraft/mc-mods/compact-machines/files/9805199). The inventory audit cited [7.0.81](https://www.curseforge.com/minecraft/mc-mods/compact-machines/files/7621553) as an example build for that target. Static comparison found identical upgrade menu, upgrade screen, Back packet and panel texture files in both NeoForge releases. The earlier release uses a different preview renderer without a closeable scene.

## Opening paths

* Forge has the Personal Shrinking Device guide and a full-screen machine preview. The block handles upgrades directly. There is no Room Upgrades menu on this release.
* NeoForge has a different full-screen preview. Its Room Upgrades button and the in-room keybinding require the publisher’s experimental feature flag. The focused fixture opts the disposable world into the bundled Basic Templates and Room Upgrades data packs. Installing Compatibility leaves the world’s feature selection alone.
* On both versions the publisher owns preview rendering, camera input, teleportation and device behavior. The fixture uses the device on a real tiny machine, enters the dimension, leaves with the same device and requests a preview with an empty hand. A gold block inside the room gives the renderer a recognizable subject.

## NeoForge inventory

The menu transmits an isolation flag, a room code and an inventory. Keep that data on the publisher’s opening path. The desktop retains the nine upgrade cells. They accept one approved component item per cell and do not participate in bulk storage operations. The original player slots are tinted on this screen. The separate player inventory keeps its usual SIU appearance and does not duplicate those slots.

The original quick move returns the uninserted remainder. In vanilla a nonempty return value can request another transfer of the same item. A rejected or partly accepted stack therefore makes a poor return value. [A generic transfer](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873815309) correctly rolled back because the server adds an instance UUID to the tool when it enters an upgrade slot. Compatibility uses the native menu’s real slot ranges for a bounded move. The slot handler keeps its insertion and removal callbacks and the transfer returns the original stack only after the source count has decreased.

An in-room opening omits the preview arrow. An opening from the preview keeps it outside the upper left corner. The window scales the original 32-pixel blue texture with the same four-pixel fixed edges, preserves the white caption, and uses SIU’s control positions and sprites. In 7.0.89 the native Back button sends `PlayerRequestedRoomUIPacket` to an empty server handler. The desktop requests a return from the authenticated session. The server records the originating block using the publisher’s player attachment. It checks the current room, dimension, block identity, reach and individual close before asking the same block to send its current preview.

[The original keybinding timed out](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872961174) in the tiny room. The server sets both `CURRENT_ROOM_CODE` and `CURRENT_ROOM_DEBUG_INFO` on entry, but only the latter has a synchronization codec. The publisher's client checks only the former. The Compatibility client reads the synced room code when the direct value is absent, leaving the keybinding's dimension and feature checks intact. The reference fixture verifies the missing direct value and sends the publisher's isolated-menu packet with that same synchronized room identity. The SIU fixture uses the unbound key mapping via a temporary test key.

The publisher bakes the preview asynchronously. Arrow and reset input waits until the camera exists. The client bridge installs the completed scene on the client thread. A second block-data packet can install another scene directly. Both paths hand the current scene to the preview for cleanup. It releases the scene’s rendering buffers when a menu replaces the screen or the result arrives too late. Escape retains the publisher’s own cleanup.

## Evidence

| Target | Original | SIU |
| --- | --- | --- |
| Forge 1.20.1 | [51872074050](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872074050) at `b94446193` | [51872222235](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872222235) at `a2abf4377` |
| NeoForge 1.21.1 | [51873818970](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873818970) at `81bc1add0` | [51876050111](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876050111) at `e31e6ac22` |

The Forge runs predate the addition of the gold marker. At GUI scale 2 both show the same handheld guide, text wrapping, room floor and device button. The desktop run passed 24 checks including opening and closing both views, entry and exit, and post-reload inventory. The NeoForge desktop passed 45 checks including in-room access, scene release, rejection of emeralds, insertion, Back, persistence after reopening and removal. Both `room-upgrades` frames show the same tree cutter installed in the first cell. [An earlier desktop capture at `f6ae70967`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875088703) showed cyan cells where a partially transparent blue background was composited over a second copy of the panel. The corrected decoration gives the frame an opaque backing and composites the captured row only once. In the final capture the nine darker blue cells match the reference and the exterior return arrow is clear of the controls. The `room-back` frame shows the gold marker and room floor rendered again.

The repeated Forge [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52090030914) and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52090026807) runs at `33ab23697` include the marker. The desktop passed 21 checks with four frames. The [comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52091042874) at `47785be32` confirmed the gold block in both rooms and measured zero changed pixels in the guide and preview device control. The random room code and surrounding world are excluded.

The checks are scoped to disposable integrated servers. A stock pack, a dedicated server, concurrent edits by multiple players and world persistence after a restart need separate evidence.
