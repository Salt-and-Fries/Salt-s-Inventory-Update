# Advanced AE equipment and AE2 Addon Library

## What to compare

Equip a Quantum Helmet with a working upgrade. Use the mod hotkey for
configuration, switch the upgrade off and on, open the palette, change
the hue and confirm. Close both windows. Use the same hotkey and palette
button again. Inspect `ae2-armor-reopen`, confirm without editing, then
preview a different color and close without confirming. The upgrade,
selected armor slot and first saved color should survive. Check the
portable workbench separately. This is a single equipped helmet test
and does not measure network latency with several remote players.

| Release | Original armor | SIU armor | SIU machine and addon suite |
|---|---|---|---|
| Forge 1.20.1 | [52070570562](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52070570562) | [52070567045](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52070567045) | [52064794819](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064794819) |
| NeoForge 1.21.1 | [52069222169](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52069222169) | [52070560726](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52070560726) | [52066702166](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066702166) |
| NeoForge 26.1.2 | [52069228852](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52069228852) | [52070563731](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52070563731) | [52066708124](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066708124) |

The two NeoForge originals **failed** the exact restoration assertion.
They remain useful references for native artwork and initial actions.
The 1.21.1 picker presented `27cc30` after the server saved `28cc30`.
The 26.1.2 picker had no selected piece and showed black even though the
helmet was green. The corresponding SIU failures were [52069218414](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52069218414) and
[52069225581](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52069225581). This matters because the player can confirm what appears
to be an unchanged swatch.

## Selection and color

Advanced AE remembers a player inventory index, while the style screen
uses menu positions. On 26.1.2 the slot update can also arrive after
initialization. The hosted style screen resolves the publisher's selected
or remembered piece against occupied Quantum Armor slots before picking
a fallback. The palette keeps the original RGB value while its color
remains unchanged. This avoids truncating a channel in a round trip
through HSV. Slider movement still uses the publisher's conversion. Both
changes apply to the desktop armor picker only on the two NeoForge
releases. Forge keeps its original picker and Apply to all behavior.

All three SIU armor runs at `573b71c5e` passed 64 checks with 11 captures
each. The header leaves Style Config clear of Back, overflow and Close.
The preview bar, hue and value controls, four selectors and confirmation
remain visible without adding a duplicate inventory. The two modern
reopens show the same green hex value the server saved. Reconfirming
kept that value, and abandoning a different preview did not change it.

## Dependency boundary

The three Advanced AE releases bundle AE2 Addon Library 1.0.4, 1.0.3 and
26.1.3-alpha respectively. The library supplies runtime helpers, widgets
and packet infrastructure. The publisher owns the windows. Expanded AE
1.4.3's optional Advanced AE integration also references the library's
item and block registry definitions. Those references add no standalone
screen. The machine runs above exercise the actual Reaction Chamber,
including a bucket round trip, server readback, invalid targets, bounds
and a different menu. The armor runs exercise the style and upgrade
actions independently of unrelated card editors. Earlier chamber runs
were [51206118755](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206118755), [51181984368](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51181984368) and [51184200409](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51184200409).
