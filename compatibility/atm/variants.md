# BetterBlockZ, DecorZ and Z Core

## Routes by release

The `variants` and `reference-variants` scenarios start in Creative.
They open the real publisher category, search, inspect the tooltip,
pick up an item and transfer it into an unused hotbar slot. The
server checks the stack and cursor. The rest runs in survival with
that item. The paired frames show the publisher's own selector,
including the selection outline, block model, tooltip and hover
position. This is an independent screen. It has no player inventory
to split or server container to replace.

| Target | Inputs from [the audit](route-files.csv) | Original | SIU | SIU checks / frames |
|---|---|---|---|---|
| 1.20.1 Forge | BetterBlockZ 0.2.10 `jU3M3Rc4` | [52096551786](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096551786) | [52099426517](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099426517) | 61 / 13 |
| 1.21.1 NeoForge | BetterBlockZ 0.2.10 `7E52UnH3` | [52096545013](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096545013) | [52099430145](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099430145) | 61 / 13 |
| 26.1.2 NeoForge | BetterBlockZ 8552312, DecorZ 8552302, Z Core 8552289 | [52097911215](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52097911215) | [52099416582](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099416582) | 54 / 13 |

The desktops ran on `a65bca0df`. The first two references ran on
`47ece2852`, the last on `1f95c9c90`. Only the last set contains
DecorZ. These comparisons use the publisher bindings without Curios.

The older clients use V to open a dark five-column panel with a
large preview above the grid. Hovering the second Agon swatch
changes the preview to light gray. The newer client uses G for a
compact five-column panel with a separate tooltip. Amber Core and
the black Cyber Light Cover both retain publisher guidance in
Search. The survival picker is exercised with Amber Core. The
checks include Escape, wheel, middle-click reset, reopening, hover,
selection and matching main-hand counts on the server.

## Wheel input and inventory ownership

Holding the configured modifier matters. Z Core reads the active
key mapping during world input. Sending a press and wheel together
sometimes changed the selected hotbar slot instead, as in
[52096558673](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096558673). Holding the binding for its own tick made that
path reproducible. In [52098307645](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52098307645) SIU then opened its
standalone hotbar on Left Alt, clearing the publisher's modifier.
Compatibility now asks [DesktopHotbarChord](../../docs/markdown/api_reference.md#desktophotbarchord)
to leave the world gesture alone only while its actual mapping is
down and the held item belongs to a registered family. Z Core's own
registry identifies participating blocks. The two older versions
use the same family snapshot as the slot adapter. Right Alt with
the variant held and Left Alt with an empty hand still opened and
dismissed the standalone hotbar.

On 0.2.10 the publisher also supports modified wheel input in an
inventory. Its handler expects an AbstractContainerScreen and sends
a raw slot number for the current menu. In SIU, the hotbar and
several open containers can have distinct owners. Both initial
desktops timed out on this action after the world gestures passed,
see [52096548486](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096548486) and [52096541904](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096541904).

The 1.20.1 and 1.21.1 [DesktopItemVariants](../../docs/markdown/api_reference.md#desktopitemvariants)
contract registers interchangeable neighbors on both sides.
Compatibility supplies the publisher's ordered lists, key mapping
and unsafe-slot check. Core transmits the session, slot index and
direction. The server resolves the current item and its neighbor,
checks slot identity, access, source locks, capacity and cursor
state, and preserves count and custom data. The newer Z Core
release has no corresponding inventory wheel handler. Its native
world input remains intact.

In the older pairs, the native inventory and detached SIU hotbar
both advance from light gray to gray. The SIU-only extension opens
a chest and a barrel at once. Each has seven Agon blocks in slot
zero with a distinct custom name. The fixture submits an invalid
direction, wheels over the chest, closes it and attempts another
request against the retired owner. The physical chest alone changed
variant. Both names, both counts, the player stack and empty cursor
were confirmed on the integrated server. This does not exercise
every block texture or a second connected player.
