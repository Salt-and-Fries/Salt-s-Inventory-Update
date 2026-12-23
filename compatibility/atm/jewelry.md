# Iron's Jewelry

The `jewelry-<version>` and `reference-jewelry-<version>` profiles use the
pack's exact Jewelry, Iron's Lib, Curios, GeckoLib and applicable Atlas API
files. The reference uses the publisher's screens with no SIU installed.
The comparison uses an isolated world at GUI scale 2.

| NeoForge target | Jewelry | Original | SIU |
| --- | --- | --- | --- |
| 1.21.1 | 2.0.2 | [6f0f0586](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51261279901) | [d02c0213](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51267141910) |
| 26.1.2 | 2.0.2.1 | [6f0f0586](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51261284520) | [601148c7](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51266136522) |

## Station and guide

Use the guide, turn a page and return to the world. The guide remains an
ordinary native screen. Use the station block to open the 47-slot menu.
The desktop keeps the scrollable pattern rail at left, the felt and result
together, and the localized details to the right. Player inventory opens
separately. The menu controls the number and placement of sockets.

Compare `jewelry-gemset` with `jewelry-band`. The band and gemstone sockets
give way to a single centered socket. In `jewelry-preview`, four gold ingots
complete the band, the result is available, and Mining Speed and the gold ring
remain visible. The 1.21.1 model rotates and 26.1.2 shows the item sprite.
The first comparison exposed a clipped lower border on the rotating preview.
The template now measures 1.21.1 tooltip components individually and 26.1.2
text lines with their original heading gap whenever Jewelry refreshes its cache.
The updated captures above show the complete lower border on both versions.

## Server behavior

Each desktop run switches the pattern twice through its real rail buttons,
checks the server's active sockets, makes a gold ring and checks the resulting
inventory balance. Pattern changes require an active authenticated session,
a registered pattern available to that player and a valid socket count before
the publisher may clear old ingredients. Native slot-state updates return to
the same hosted menu and screen.

These checks cover the initial unlocked options. Scrolling a long unlocked
list, more complex data-pack patterns and multiplayer contention still need
additional evidence.
