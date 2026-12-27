# More Red

## Live recipe and stock

On 1.21.1 and 26.1.2, [52045498825](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045498825) and [52045495428](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045495428) at `628d778ec`
reproduced an unpaid second gate. After one paid craft, the server
removed the three remaining stone plates from the player's inventory.
Clicking the cached output still spent five redstone and placed another
gate on the cursor. On the three NeoForge builds the publisher's
`SolderingResultSlot.mayPickup` checks the selected recipe, which can
outlive the supplies.

The Compatibility registration validates the session and asks the
publisher to select the recipe on the server. Only an attached desktop
result slot gets the additional payment check. The same menu listens
for stock changes and calls the publisher's assembly method when the
availability changes. It keeps the selection so putting the plates back
restores the preview. The pickup check covers actions between broadcasts.
Each menu resolves the version-specific recipe class once, with no
per-frame recipe scan. Forge already refuses unaffordable pickups. Its
unavailable preview can remain visible until the next action.

The native and SIU runs take the first result by hand and Shift-click
the remaining three. Each gate costs one plate and four dust for
`and_2_gate` on Forge or five for `and_gate` on NeoForge. The desktop
also interrupts supply, attempts a second pickup without the plates and
restores supply without selecting again. All four gates, the remaining
dust, the empty result and the empty cursor are checked. Compare
`solder-result`, `solder-unpaid` on SIU and `solder-bulk`. The clipped
recipe list, search field where present, arrow and output keep their
native scale. The player grid moves to its own window.

## Filters and machinery

On 1.21.11 and 26.1.2, one sample in the filter and up to 27 unique
samples in the multifilter configure operation. The loader forwards
items straight to its destination. These three menus reserve their
slots from generic storage and crafting on both sides. Native clicks
and directed Shift-clicks still work. The tests verify sample counts,
withdrawals and actual delivery of the first redstone and two more
diamonds into the barrel. The single sample, three full rows of
multifilter cells and loader indicator remain visible without a sort
button. The Stonemill keeps its real output-only policy. The fixture
seeds the output, checks rejection of a stick and retrieves both
cobblestone by Shift-click. It does not simulate milling.

## GitHub Actions

| Minecraft and publisher file | Original | SIU |
| --- | --- | --- |
| Forge 1.20.1 · 4.0.0.4 · 4691333 | [52046574094](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046574094) | [52047486891](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047486891) · 106 / 18 |
| NeoForge 1.21.1 · 6.0.0.3 · 5763286 | [52046577096](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046577096) | [52046558995](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046558995) · 287 checks / 53 frames |
| NeoForge 1.21.11 · 21.11.3 · 7538463 | [52046565320](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046565320) | [52047481215](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047481215) · 189 / 35 |
| NeoForge 26.1.2 · 26.1.2.3 · 8415352 | [52045908561](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045908561) | [52047478542](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047478542) · 251 / 47 |

The hosted profiles also cover other mods. Counts are for the whole
profile. The 26.1.2 original used `9114e5bf0`, the other originals
and 1.21.1 desktop used `2dd67f5ea`. The other desktops used
`d4aaceb41`. Paired reviews are [52048779733](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048779733) for 1.20.1,
[52048413276](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048413276) for 1.21.11 and [52048416358](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048416358) for 26.1.2. See [52047933511](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047933511) for the 1.21.1 paired images.
