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

## Learned patterns and changing the recipe

Both clients at `2eb2fc68f` use the publisher's player data to teach
five additional patterns. Nine choices exceed the eight visible rows.
Both desktop runs passed 65 checks and captured 14 frames.

| Target | Original | Desktop | Paired images | Measurements at `3ed0feef7` |
| --- | --- | --- | --- | --- |
| 1.21.1 | [52099019237](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099019237) | [52099015991](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099015991) | [52099665936](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099665936) | [52100543299](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52100543299) |
| 26.1.2 | [52099027262](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099027262) | [52099022599](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099022599) | [52099669457](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099669457) | [52100547045](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52100547045) |

After reopening the station, scroll down one row, drag the thumb to
both stops and choose Bane Ring at the bottom. Deposit five ingots in
its first socket. Switching to Rhinestone Amulet must return those five
to the one remaining ingot in the inventory. The four-socket layout then
accepts six gold and three individual diamonds. The probe inspects
the amulet's real pattern and part materials and takes the output.
The server and client must agree on exactly the first ring and the new
necklace, empty station slots, no leftover payment and no carried item.

In `jewelry-amulet` the chain, three rhinestones and active result line
up with their native centers. The preview shows all four ingredients,
quality and armor values down to the bottom border. The rotating model
can face away on 1.21.1. The 26.1.2 preview shows the static item sprite.

Each comparison checks ten station frames. The 54 × 292 pattern rail and
302 × 122 work surface match exactly after translation and accounting
for one native overlay. In `jewelry-change` the original Diamond tooltip
obscures 1,096 pixels. The review retains that raw count and checks the
covered 92 × 12 rectangle against the empty amulet sockets in the native
`jewelry-completed` frame. It also checks for a clean gray surface where
the original heading moved into the desktop title bar.

All eight details panels matched in width, height and measured bright
pixels despite changes in the world behind the translucent background.
The completed amulet preview was 230 × 396 on 1.21.1 and 230 × 362 on
26.1.2, with zero differences among 6,300 and 9,648 measured pixels
respectively. The rotating 1.21.1 model gets a separate gold visibility
check. Both guide views were paired without pixel assertions.

Check additional data-pack patterns and contention between two connected
players separately.
