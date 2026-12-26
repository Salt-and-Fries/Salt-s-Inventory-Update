# Transmog

The [hosted profiles](../../qa/atm/transmog.py) load the publisher's table
and inventory appearance code. NeoForge 26.1.2 takes file 8125263 from the
[ATM11 lock](../../qa/atm/pack11.json). The [other pins](../../qa/atm/transmog.json)
include the two separate 1.21.1 releases. ATM10 does not install Transmog.
The 26.3 NeoForge release needs loader 26.3.0.119. All twelve publisher
files use the same table atlas. The three item cells, fuel slot, charge
meter, plus sign and arrow belong together above the separate player window.

## Regression found after reopening

The original SIU stations already handled a late fuel sync. Opening data
identifies slot 3 as the output. The reconstructed
[client result](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/TransmogResult.java)
takes the server snapshot without triggering a local preview recalculation
against stale fuel. Placement and pickup rules still belong to Transmog.

At `3165de2ed`, [51918332394](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918332394) and [51918335785](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918335785) on 1.20.1 and
[51918339192](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918339192) and [51918342596](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918342596) on 26.3 each passed the initial 53
desktop checks. [51918345800](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918345800) captured the original Forge route. These
checks verified normal pickup, equipping the transformed helmet and changing
appearance modes. They did not exercise a second transaction at the same table.

At `145f11992`, [the original 1.21.1 game](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918563971)
removed the appearance on Shift-click. [The desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918561163)
timed out with the diamond helmet and preview still present. The generic
quick move cleared the result, triggering a preview rebuild. Core correctly
rejected the unexpected source mutation before the table could consume a charge.
The [menu binding](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/TransmogOpening.java)
now selects the publisher's quick move for normal Shift-click. Targeted transfers
cannot bypass the output's payment. The other slots retain ordinary targeted
routing. Both the server registration and client factory install the same policy.

## Hosted results after the fix

At `56b773921`, each of the following desktop jobs passed 69 checks and
captured 11 frames. Each original job captured 10 frames. The 1.21.1
original above ran the same reference fixture before the SIU-only fix.

| Loader and game | Publisher file | Desktop | Original |
| --- | --- | --- | --- |
| Forge 1.20.1 | 5285008 | [51919475729](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919475729) | [51919479448](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919479448) |
| Fabric 1.20.1 | 5285006 | [51919482906](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919482906) | |
| NeoForge 1.21.1 | 6010596 | [51919464840](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919464840) | [51918563971](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918563971) |
| NeoForge 26.1.2 | 8125263 | [51919468807](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919468807) | [51919472237](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919472237) |
| Fabric 26.3 | 10019992 | [51919486238](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919486238) | |

The following port checks exercised the same 69 assertions and 11 frames
after the shared fixture compiled again. Earlier attempts at `b008be9aa`
stopped in another scenario's source before Minecraft opened.

| Loader and game | Publisher file | Desktop | Revision |
| --- | --- | --- | --- |
| NeoForge 1.21.11 | 7589736 | [51920596360](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51920596360) | `e6df23b69` |
| Fabric 1.21.11 | 7589731 | [51921138512](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921138512) | `6952b6e53` |
| Fabric 26.1.2 | 8125266 | [51921147088](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921147088) | `6952b6e53` |
| NeoForge 26.2 | 8840365 | [51921150792](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921150792) | `6952b6e53` |
| Fabric 26.2 | 8840369 | [51921154002](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921154002) | `6952b6e53` |
| Fabric 1.21.1 | 6010592 | [51921825994](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921825994) | `0787ea6df` |
| NeoForge 26.3 | 10019999 | [51921822682](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921822682) | `0787ea6df` |

Both of the last two rows required a retry after HTTP 502 responses
from the NeoForge Maven service during setup. Neither earlier attempt
reached the gameplay fixture.

Paired reviews [on 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51920047651)
and [on the ATM11 pin](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51920044460)
found zero differing pixels out of 26,752 in the working area of each
of the six table states after one rigid translation of four pixels right
and 68 up. The charge gauge and all four slots align. After Shift-click the
plain diamond helmet appears at the end of the hotbar and the golden donor
remains in the inventory. In IN_WORLD the character wears the gold model
while the equipment cell still displays diamond.

## What the hosted checks exercise

1. Open a real transmogrification table. Place a diamond helmet, a golden
   helmet and one amethyst shard. Require a preview and three charges.
2. Pick up the transformed item, return the golden helmet, verify two charges
   and equip the diamond helmet. Verify its actual item and appearance data
   on both sides.
3. Compare the character model under OFF and IN_WORLD, then compare the
   head slot icon under IN_WORLD and EVERYWHERE. For example, the first
   Forge run detected 67 and 762 gold-colored model pixels and 0 and 200
   gold-colored icon pixels. This measures visible change at the hosted
   resolution. It does not establish identical shading across skins or GPUs.
4. Recover the helmet, close and reopen the same table. Require the two
   remaining charges. Insert the transformed helmet with no appearance
   donor and confirm a plain diamond preview.
5. The desktop sends an explicit targeted transfer, waits for acknowledgement
   and verifies the unchanged preview, item counts and charge. Then both
   clients Shift-click the real result and require one charge, one plain
   diamond helmet, one golden helmet, no input, no preview and empty cursors.

The [shared fixture](../../functional-tests/src/main/java/org/siu/fixture/TransmogFixture.java)
sets render modes in memory. This exercises the resulting screens and
item data, without testing a configuration editor or persistence through
a game restart. The runs use an integrated server and the default assets.

