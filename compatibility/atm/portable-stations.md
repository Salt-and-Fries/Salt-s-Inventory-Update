# Crafting on a Stick

The mod opens nine portable items through seven vanilla menus. The portable
item is the source of access. A desktop menu can outlive the player's
selection of a hotbar slot, and two windows can be open for the same type
of item. The server needs the exact copy that opened each window.

## Ownership and close behavior

- Forge 1.20.1 uses V for a Curios item. Its packet calls the item's use
  method with a main-hand argument even when the real source is in
  equipment. The compatibility hook passes that equipped stack through the
  synchronous call. The hand stays available.
- NeoForge supports an inventory or equipment opener and a selection wheel.
  The publisher can return a replacement stack when opening the menu. The
  replacement becomes the source when the publisher installs it in the
  original slot. Fabric has the modern inventory and wheel routes without
  Curios.
- The scoped equipment opener transfers a reservation only to the matching
  owner's synchronous desktop session. Closing the window, a rejected open
  and a failed callback release the reservation. An invalidated supplier or
  a different stack in the same slot retires the original association. The
  close-time storage search uses the same identity check. An equal second
  copy cannot silently inherit the first one's recipe.

The original failures on [51953236059](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51953236059), [51953221739](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51953221739) and
[51953228654](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51953228654) exposed missed equipment locks and stale sessions. On
the modern releases, replacing the original with an equal item could also
store ingredients in the replacement. The corrected Forge desktop
[51954284943](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51954284943), NeoForge 1.21.1 desktop [51954292141](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51954292141) and
NeoForge 26.1.2 desktop [51954295658](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51954295658) at `0d8167748` verified the
source lock, release and replacement behavior. Seven cobblestone in the
middle of the grid returned loose on Forge and reopened in the same slot on
NeoForge. Forced replacement returned the ingredients to the player once.
The focused [item-source tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51954975915)
also cover nested equipment opens, native fallback, failure and release.

## Visual and interaction review

The crafting grid, loom, grindstone, cartography table, stonecutter,
smithing table and three anvil variants all retain the corresponding
vanilla controls. The original bottom inventory becomes an independent
window. The crafting book control moves to the grid's right. The loom
keeps its pattern and banner areas, the cartography parchment clears the
header and both inputs, and the smithing dummy remains visible beside the
result. The grindstone frame surrounds the vertical inputs. The anvil keeps
its hammer, rename field, two input slots, output and payment label.

| Target | Revision | Original | Desktop | Desktop checks / frames |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge | `9c014927e` | [51955001246](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955001246) | [51954997668](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51954997668) | 136 / 18 |
| 1.21.1 NeoForge | `9c014927e` | [51955008209](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955008209) | [51955004679](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955004679) | 151 / 20 |
| 26.1.2 NeoForge | `9e9c57c03` | [52023451987](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023451987) | [52023447861](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023447861) | 151 / 20 |
| 26.1.2 Fabric | `9e9c57c03` | [52023460198](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023460198) | [52023456064](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023456064) | 133 / 17 |

The fixture places and renames an iron sword, then Shift-clicks the output.
The server charges one of ten levels and returns one named sword. A second
paid take uses a damaged anvil and a fixed server random seed immediately
before the publisher's result action, exercising the break path. The
publisher still rolls wear and handles the payment. These checks supplement
opening every item, crafting with four planks and using an offhand copy
beside an identical one. The equipped source checks apply where Curios is
installed. A fixture initially sent a legacy character event on 26.1.2
([51955011768](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955011768) and [51955014983](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955014983)). The corrected originals
and desktops above use that release's actual character input API.

The two original wheel runs at `946ab659c` ([52024120077](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52024120077) on
1.21.1 and [52024123731](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52024123731) on 26.1.2) used a crafting table and a
loom. Holding V showed the same two choices, highlighted center and
crafting-table tooltip as the desktop captures. Releasing V opened the
original crafting menu in the first client and a detached grid in SIU.
The desktop checked the actual selected slot lock until the grid closed.

## Wear with two anvils open

The original wear lookup checks the main hand first on Forge and prefers
more damaged items in modern releases. With two active desktops that can
break the anvil locked to the other window. During a bound anvil result
action only, the server restricts that lookup to the selected stack.
The publisher retains its normal random roll and payment rules. Opening
another menu or using a standalone anvil leaves the original lookup alone.

At `879e2e430` the Forge 1.20.1 run [52025659258](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025659258) passed 164 checks
with 20 captures. NeoForge 1.21.1 [52025662815](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025662815) and 26.1.2 [52025666706](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025666706)
each passed 179 checks with 22 captures. Fabric 26.1.2 [52025670137](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025670137)
passed 147 checks with 18 captures. The captures show the two distinct
windows. The fixture opens a pristine offhand anvil, then a damaged main
hand one. It seeds the server random source immediately before invoking
the first menu's result action in its selected session. One level buys one
renamed sword, the pristine anvil chips and the damaged anvil remains
locked until its own close. Curios runs repeat this with an equipped
source. This deterministic server probe supplements the ordinary Shift-click.

The remaining modern pairs at `0bcdf60e1` preserved the wheel and native
loom and anvil controls. Both NeoForge desktops passed 179 checks with
22 captures including the equipped anvil pair. Both Fabric desktops passed
147 checks with 18 captures, including the paired handheld anvils. In each
desktop pair the second anvil stays clear of the first result and the
player inventory.

| Release | Original | Desktop |
| --- | --- | --- |
| 26.2 NeoForge | [52027350151](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027350151) | [52027346928](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027346928) |
| 26.2 Fabric | [52027356483](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027356483) | [52027353353](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027353353) |
| 26.3 NeoForge | [52027362544](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027362544) | [52027359469](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027359469) |
| 26.3 Fabric | [52027370140](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027370140) | [52027366356](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027366356) |

The tests use isolated clients with an integrated server. They do not cover
every vanilla recipe and enchantment, remote latency or all possible
third-party equipment providers. The [release audit](verification.md)
documents why NeoForge 1.21.11 remains upstream unavailable.
