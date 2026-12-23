# Forbidden and Arcanus

## Ordinary worlds

The Hephaestus Forge and Clibano use their native opening data, including the block position, and retain the original menus, recipes, progress indicators and side trays. Only machine slots remain in their desktop windows. On 26.x the Clibano's material browser sits beside the furnace at full size when the visible area allows. At narrower widths it joins the scrollable surface so that material buttons remain reachable. The server checks the actual furnace and selected output, with separate codecs for the 26.3 selection type and the earlier alternate representation. Material quantities refresh for live viewers.

| Runtime | Original | SIU | Inspection |
| --- | --- | --- | --- |
| Forge 1.20.1 | [90b03e5e](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51303739332) | Pending | No desk registrations in this release |
| ATM10 version | [31ce77a9](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51311381496) | [77797819](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51312232380) | Grey forge, side trays and furnace compared. Fuel placement and retrieval verified. Desks disabled |
| ATM11 version | [31ce77a9](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51311387579) | [c1dce517](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51314405137) | Purple forge and trays retained. Separate browser aligned alongside furnace. Iron quantity advanced from two to four, selection and clearing checked on both sides |

## Experimental desks

The ordinary 1.21.1 desk is disabled by its block implementation. In 26.x the desks require the publisher’s `forbidden_arcanus:preview` feature. The separate `fapreview` profiles activate the published feature on disposable worlds only. They leave pack and ordinary profile settings unchanged.

On 26.1.2 the [original Wand Desk](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51312239588) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51314412201) retained the original artwork and right-edge ribbons. Both spell and wand editing tabs opened. The desktop crafted the spruce variant from an oak wand and consumed the materials on the server with an empty cursor. The Research Desk has no live menu provider in this version even with preview enabled.

These are isolated version checks. Additional release, locale, multiplayer, recipe and state coverage remains open. The compact fallback and roomy browser/desk placements passed the focused layout checks at [c1dce517](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51314397332).
