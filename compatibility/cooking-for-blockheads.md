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
The initial book frames predate the search tab outline correction.

## Recipe and cutting board follow-up

| Scope | Original | Desktop | Desktop revision | Passed checks and captures |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge table and books | [51255159755](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51255159755) | [51256757135](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256757135) | `d4657aa6` | 72 and 12 |
| 1.20.1 Fabric table and books | [51255701672](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51255701672) | [51256763148](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256763148) | `d4657aa6` | 72 and 12 |
| ATM10 table, books and board | [51256303799](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256303799) | [51257760434](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51257760434) | `20746e8f` | 95 and 14 |
| ATM11 table, books and board | [51256308900](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256308900) | [51257765292](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51257765292) | `20746e8f` | 87 and 14 |

The cutting board originally marked the result slot as delivered before
sending its ordinary vanilla packet. A desktop player can have multiple
open boards. The visible result stayed blank even though taking it
returned four planks. In the two affected runs [51256289691](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256289691) and
[51256294287](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256294287), only the placement stage failed. After the fix, the
publisher still assembles the output. For the exact open Salt session,
the session synchronizer observes and sends the result. The regular
screen continues to receive vanilla packets. Both new runs showed the
four-plank preview above a separate inventory and verified the final
server inventory and empty cursor. The ATM10 crafting window uses Salt's
standard right-side recipe button. The ATM11 board retains its native
left-side button. The [layout checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256299018) cover
the window cuts.

The 1.20.1 captures exposed an untranslated cooking table key.
The first fix used the block name on that release. The later review
below includes table and book names on both loader families.

## Active oven follow-up

| Fixture | Original | Desktop at `a933f897` | Desktop checks and captures |
| --- | --- | --- | --- |
| ATM10 appliances | [51258212725](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51258212725) | [51258222396](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51258222396) | 119 and 19 |
| ATM11 appliances | [51260041950](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260041950) | [51258227300](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51258227300) | 147 and 23 |

The observer put potatoes and coal into the real oven, waited for active
burning and checked baked output against the server. Both hosted windows
kept the lit flame beside the fuel, the three output wells on the right
and the utensil rail outside the left edge. The first ATM11 original run
[51258217455](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51258217455) timed out opening a fruit basket. The retry at
`7a3ff93f` uses a ray hit on the shallow tray and removes loose items
from the previous appliance before the next empty-hand interaction.

## Additional isolated releases

| Target | Appliances | Table and books | Revision | Passed checks and captures |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge | [51876946668](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876946668) | See initial runs | `9b6e850d4` | 119 and 19 |
| 1.20.1 Fabric | [51876950380](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876950380) | See initial runs | `9b6e850d4` | 119 and 19 |
| 1.21.11 NeoForge | [51876954206](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876954206) | [51876938778](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876938778) | `9b6e850d4` | 119 and 19, 103 and 18 |
| 26.3 Fabric | [51877388813](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877388813) | [51877391999](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877391999) | `853f06766` | 147 and 23, 95 and 18 |

The 1.20.1 Forge electrical upgrade keeps the four utensil wells,
fuel slot, output column and full gauge. Hovering the gauge displays
the same stored energy and capacity as the 1.21.1 original. The
26.3 Fabric runs followed the shared villager fixture repair after
[51876958108](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876958108) and [51876942974](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876942974) stopped before launch.

The first cookbook runs predate two further corrections.
The 1.21.11 table and 26.3 crafting book screenshots showed raw
`container.cookingforblockheads` keys. The publisher hides its title
on the original recipe page. SIU now uses the localized block or item
name for an untranslated table and the localized edition subtitle for
an untranslated book. Existing translated names stay intact.

Cooking 21.11.6 also returns true unconditionally in
`KitchenMenu.stillValid` on both loaders. Only the table's own server
provider binds the original block entity. Replacing that table at the
same coordinates or leaving its reach invalidates the menu, as on
other releases. Books and independent providers keep their own rules.
The hosted checks replace the table after the bread craft, open all
three book editions and check which hand remains locked when identical
crafting books occupy both hands.

## Loader follow-up

| Target | Cookbook at `53c34ba2a` | Passed checks and captures | Appliances at `148c448ef` | Passed checks and captures |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge | [51877888938](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877888938) | 93 and 17 | See previous runs | |
| 1.21.1 Fabric | [51877892647](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877892647) | 116 and 19 | See retries below | |
| 1.21.11 NeoForge | [51877882218](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877882218) | 116 and 19 | See previous runs | |
| 1.21.11 Fabric | [51877885578](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877885578) | 116 and 19 | [51878299219](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878299219) | 119 and 19 |
| 26.2 NeoForge | [51877899362](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877899362) | 108 and 19 | [51878310013](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878310013) | 147 and 23 |
| 26.2 Fabric | [51877902886](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877902886) | 108 and 19 | [51878313850](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878313850) | 147 and 23 |
| 26.3 NeoForge | [51877906189](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877906189) | 108 and 19 | [51878317778](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878317778) | 147 and 23 |

Both 1.21.11 loaders confirmed table replacement closes the old session.
In the NeoForge screenshots the title reads **Cooking Table** above
the wheat recipe and **Crafting Book** while matching books occupy
both hands. Only the selected offhand source was locked on both sides.
On Forge 1.20.1 the translated **#NoFilter Edition** heading fits
beside the controls. The 1.21.1 Fabric board shows four planks next
to the vanilla recipe button. The 26.3 Fabric Chicken Sink matches
the original 26.1.2 feed cell, gap and five output cells.

The first 26.1.2 Fabric [cookbook](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877896081)
and [appliance](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878306412)
launches stopped because the shared runtime's Fabric API 0.155.0
was too old for Balm 26.1.2.16. The 1.21.1 Fabric
[appliance launch](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878302869)
stopped at Loom's asset download.

At `a2aa43c8b`, the [26.1.2 Fabric appliances](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51879096012)
passed 147 checks with 23 captures using Fabric API 0.155.3 and the
same Balm release. The server confirmed the oven output.
The [1.21.1 Fabric appliance retry](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51879099119)
passed 119 checks with 19 captures on that same revision.
The [26.1.2 Fabric cookbook](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51879347004)
passed 108 checks with 19 frames at `82a072a6c`.

## Reopening appliances

Both clients closed a populated double fridge and opened the same lower
block again. The last slot still held three carrots, with no copy in the
matching slot of the other half. The desktop then quick-transferred that
stack and checked the server count. Closing an oven during baking also
created a fresh session on return. That menu received a live result
preview while the potato was still baking, retained two of the three
original coal and eventually showed one baked potato in the output.

| Minecraft | Original | SIU | Desktop evidence at `7638c3549` |
| --- | --- | --- | --- |
| 1.21.1 | [51933106325](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51933106325) | [51933103040](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51933103040) | 125 checks and 21 frames |
| 26.1.2 | [51933112963](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51933112963) | [51933109458](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51933109458) | 153 checks and 25 frames |

The reopened captures line up with the originals at the fridge's
lower-right well and the oven's first processing well. The utensil tray
remains connected to the left side of the oven. In both electrical
variants the pointer revealed the publisher's energy count. These runs
used an empty electrical store and normal fuel for the cooking cycle.

## Acceptance limits

This is isolated coverage. Keep the two pack sessions,
simultaneous kitchens, ingredient variants, favorite and
sort persistence, recipe history, custom recipes and unusually long lists
open until exercised. For manual review, open a book next to a connected
kitchen, change search and sort, select a recipe with alternatives and
right-click an ingredient to lock it. Resize and scroll while it stays
selected. Queue smelting, check the oven and verify output and feedback
after closing and reopening. Repeat at a higher GUI scale and with
another player taking ingredients during the selection.
