# Relics research and Astral Storage

The [isolated profiles](../../qa/atm/relics.py) load Relics with OctoLib,
Curios and Architectury. Each pair starts a fresh world. The references
use the publisher's screens without SIU.

| Release | Original | Desktop | Visual comparison |
| --- | --- | --- | --- |
| Forge 1.20.1, 0.8.0.13 | [52103293518](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52103293518) | [52103290084](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52103290084), 32 checks and 6 captures | [52104982494](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52104982494) |
| NeoForge 1.21.1, 0.12.14 from ATM10 | [52103300238](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52103300238) | [52108540787](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52108540787), 114 checks and 16 captures | [52109460436](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109460436) |

Both originals and the Forge desktop ran at `ae4bc4fe2`. The NeoForge
desktop ran at `7d74b3640`. Review revisions were `d2550e01d` and
`c8d64c935` respectively.

## Research

The prompt follows the hovered player slot. Interrupt the hold, complete
it, inspect the native description and return to the desktop. The same
route runs after rebinding research to K, including a check that the old
binding no longer advances it. The Forge description keeps its intentional
change of scale. Each comparison found 588 slot pixels and 1,196 prompt
pixels for Shift, then 852 for K, with zero differences in the measured
artwork. The two launches can sample different ticks. During a hold, the
original and desktop filled 39 and 23 of 77 columns on Forge and 24 and
30 of 99 on NeoForge. Both started and ended with no progress.

## NeoForge satchels

The desktop resolves the physical player slot and lets the publisher own
the storage operation. The profile covers locked and outside hits, seven
stone deposited, hover, movement, withdrawal, quick transfer, cancellation
and reopening. The offhand checks include single, stack and outside drops.
The rank-five preview leaves the authoritative inventory untouched until
release. The completed distribution accounts for 72 stone as 36 plus 36.
The original and desktop both switch between two different satchels,
putting three diamonds in the second and 36 stone in the first. After
closing, the desktop verifies the two server inventories, clear cursor
and release of the transient client view. Astral drops and the unspread
control have desktop-only frames. The automated pixel checks cover research,
while the bag captures and server receipts document the storage actions.

[An interrupted pickup](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52104640132) targeted the correct
player cell but reached the server after a new player inventory revision.
The [diagnostic run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52106672782) isolated the changes to
`relics:data` on the satchel and necklace. Relics 0.12.14 increments
`retention_time` once per second on each held relic. This can happen
even when the player inventory has no detached menu.

The server now keeps a bounded history of published revisions when a
registered item is present. The [passive metadata rule](../../docs/markdown/api_notes.md#desktopmenubindings)
can account for a single tick on another stack while revalidating an
ordinary pickup. The Relics provider reconstructs only that increment
on a copy and compares the complete result. The hosted probe uses the
publisher's own metric writer on a copy of the populated bag. It accepts
one forward tick and rejects a decrement, two ticks and simultaneous
removal of nested items. Clicked stacks, cursors and quick moves get no
new exemption. These checks use an integrated server and one player.
Independent clients and arbitrary add-on components remain untested here.

The server snapshot suite passed at `e41ad21dc` on
[1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52108993984) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52108990057).
It exercises stale clicked and carried stacks, count and identity changes,
delegate isolation, expiry, rule removal and the absence of extra slot reads
at a stable revision. The initial 26.3 run [52108537432](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52108537432) stopped while
constructing a stone stack with unbound headless defaults. The unrelated
slot witness now uses coal, whose defaults are present in that fixture.
