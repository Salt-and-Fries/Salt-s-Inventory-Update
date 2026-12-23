# Cooking for Blockheads

The hosted profiles use the actual ATM10 8.8 and ATM11 1.0.0 versions of
Cooking for Blockheads and Balm for the two pack baselines. Other releases
use the two corresponding publisher archives in
[`qa/atm/kitchen.json`](../qa/atm/kitchen.json). Checksums refer to the
unmodified downloads. Forge and Fabric fixtures keep their original to
runtime remap records. The pack pins are in
[`qa/atm/kitchen.py`](../qa/atm/kitchen.py).

| Minecraft | Cooking for Blockheads | Balm | Loader families |
| --- | --- | --- | --- |
| 1.20.1 | 16.0.17 | 7.3.44 | Forge, Fabric |
| 1.21.1 | 21.1.26 | 21.0.68 | NeoForge, Fabric |
| 1.21.11 | 21.11.6 | 21.11.9.1 | NeoForge, Fabric |
| 26.1.2 | 26.1.2.8 | 26.1.2.16 | NeoForge, Fabric |
| 26.2 | 26.2.0.8 | 26.2.0.10 | NeoForge, Fabric |
| 26.3 | 26.3.0.4 | 26.3.0.4 | NeoForge, Fabric |

## Design and ownership

* Counters, fridges, fruit baskets, spice racks and the newer cookie jar
  use the actual non-player wells. This covers a taller configured counter,
  stacked fridges and colored variants sharing a menu. A chicken sink and
  oven contain special-purpose slots, so neither can be sorted as storage.
* The original oven's utensil tray attaches to the left edge. Fuel,
  flames, inputs, nine processing wells, outputs and the electrical gauge
  stay at their original relative positions. The upgrade shifts cells by
  five pixels. The 1.20.1 client derives previews from the oven. Later
  builds receive the publisher's oven results packet.
* The cooking table and three editions of the book keep native search,
  sorting controls, paging arrows, the listing and the ingredient matrix.
  All 21 recipe cells are virtual. Listing clicks use the publisher menu.
  Ingredient history, locking and favorites use the original screen.
  The raised search tab includes a stepped outline that only makes sense
  on the original frame. The hosted crop removes this remnant and keeps the
  search field and both grids. Feedback originally drawn over the player
  rows moves into the recipe pane.
* Recipes and crafting actions are ordered per authenticated session.
  Registration waits until Balm has populated its menu registry. Early
  lookup had allowed opening and initial snapshots while leaving selection
  requests unregistered. Explicit native bindings preserve the publisher's
  menu opening data. Session-local replies require an active matching menu,
  session ID and packet family. Wide recipe lists use bounded fragments.
  Favorites and ordinary screens retain Balm's normal delivery.
* The server locks the exact held stack during the session. Modern Balm
  providers expose it before encoding the opening data. On 1.20.1 neither
  the hand nor the item is in this data. A synchronous scope around use
  supplies the live hand reference just during acquisition. It restores
  the previous scope even on a failed open. The older network adapter
  uses the original recipe and item list codecs from that release.
* The cutting board has no menu in 1.20.1. In 1.21.1 the custom server
  container opens the vanilla crafting menu type. Newer versions use a
  separate Balm menu with a block position, a 3×3 input grid, recipe
  button and result well. Both routes must consume one log, deliver four
  planks and leave no items on the cursor.

## Initial hosted evidence

| Scope | Original | Desktop | Desktop revision | Passed checks and captures |
| --- | --- | --- | --- | --- |
| ATM10 appliances | [51248753915](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248753915) | [51250420399](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250420399) | `6b7ce2d0` | 115 and 17 |
| ATM11 appliances | [51249785731](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249785731) | [51249229005](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249229005) | `e54cb249` | 143 and 21 |
| ATM10 table and three books | [51252669109](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51252669109) | [51254906010](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51254906010) | `efa6e0a2` | 80 and 12 |
| ATM11 table and three books | [51252276775](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51252276775) | [51254910758](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51254910758) | `efa6e0a2` | 72 and 12 |

The appliance fixtures install the heating unit and preservation chamber
through block use. They confirm menu type, capacities, pickup and return
of the test stack and authoritative quick transfer. The electric gauge
retains the energy tooltip. The book checks open each item through use,
verify both sides of the source lock, select real recipes and verify
release. Shift crafting on the table and crafting book consumes six wheat
for two loaves. On 1.21.1 the observer checks the cursor on the server
and deposits both loaves. On 26.1.2 it verifies direct inventory delivery.
The initial book frames still show the outline corrected in the later crop.

## Acceptance limits

This is isolated coverage. Keep the two pack sessions, offhand and equal
book copies, simultaneous kitchens, ingredient variants, favorite and
sort persistence, recipe history, custom recipes and unusually long lists
open until exercised. For manual review, open a book next to a connected
kitchen, change search and sort, select a recipe with alternatives and
right-click an ingredient to lock it. Resize and scroll while it stays
selected. Queue smelting, check the oven and verify output and feedback
after closing and reopening. Repeat at a higher GUI scale and with
another player taking ingredients during the selection.
