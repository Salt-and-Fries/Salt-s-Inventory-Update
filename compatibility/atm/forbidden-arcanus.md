# Forbidden and Arcanus

## Ordinary worlds

The Hephaestus Forge and Clibano use their native opening data, including the block position, and retain the original menus, recipes, progress indicators and side trays. Only machine slots remain in their desktop windows. On 26.x the Clibano's material browser sits beside the furnace at full size when the visible area allows. At narrower widths it joins the scrollable surface so that material buttons remain reachable. The server checks the actual furnace and selected output, with separate codecs for the 26.3 selection type and the earlier alternate representation. Material quantities refresh for live viewers.

| Runtime | Original | SIU | Inspection |
| --- | --- | --- | --- |
| Forge 1.20.1 | [90b03e5e](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51303739332) | [52062362958](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062362958) | No desk registrations in this release |
| ATM10 version | [31ce77a9](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51311381496) | [77797819](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51312232380) | Grey forge, side trays and furnace compared. Fuel placement and retrieval verified. Desks disabled |
| ATM11 version | [31ce77a9](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51311387579) | [c1dce517](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51314405137) | Forge side trays and dark Clibano artwork retained. Separate browser aligned alongside furnace. Iron quantity advanced from two to four, selection and clearing checked on both sides |

### Forge progression

The hosted world builds the real 9×9 pattern and opens the forge through
its block interaction. The desktop verifies that inactive sockets have no
hit target, places one of three coal in the center and takes it back. It
closes the menu and configures the same base at tier five, then opens it
through the block again. The tier comes from `tier` in Forge 1.20.1, a
separate registered block in 1.21.1, and `forge_tier` on 26.x. The script
checks the server's copy after inserting one Artisan Relic into the fourth
socket and after retrieving it. The relic, all three coal and both cursors
are accounted for. This exercises the completed upgrade state. Creating
the upgrade with a ritual remains outside this check.

On `96273d75a`, Forge 1.20.1 passed [52062366045](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062366045) and [52062362958](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062362958)
with 66 desktop checks and seven captures. On the same revision, 1.21.1 passed [52062372647](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062372647) and [52062369379](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062369379) with 74
desktop checks and eight captures. Both newly placed forges needed one
activation before opening. The 26.1.2 pair [52062378982](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062378982) and [52062375646](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062375646)
passed with 97 checks and 13 desktop captures. In both comparisons
`fa-enhancer` preserved the fourth socket, four gauges, indicator colors
and side trays of the original. The separate inventory held the three
coal. The older Clibano in [52061349399](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061349399) and [52061346253](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061346253) also retained
its fuel cell and the gold-rimmed output without the player section.
On reload both clients report publisher warnings for some unused models,
including the reinforced Deorum tool models on 1.21.1 and the Clibano
main block texture on 26.1.2. The machine artwork remained visible.

## Material browser and closed menus

A 26.x viewer can miss a material that is added and consumed between
two visible updates. The publisher keeps its row at zero. SIU used to
skip a zero delta, changing the item positions after reopening or
receiving a later update. The 26.1.2 and 26.2 adapters now insert every
snapshot row, including zero. The 26.3 adapter uses the publisher's
`copyFrom`. They keep the object referenced by the live scrolling list.
The hosted fixture adds and consumes an Arcane Crystal in one server task
and checks both sides for four Iron and zero Arcane Crystal, in that order.

* 26.1.2 at `ed5294a08` passed [52060530260](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060530260) and [52060526810](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060526810) with the
  original and desktop browsers. This first pass predates the depletion
  check. A second desktop run [52061324320](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061324320) at `54a086c6b` also
  passed the depletion case. Selecting Iron, clearing it and then choosing the last alloy
  after scrolling through eleven materials and three alloys all reached
  the server. Closing and reopening preserved the selection.
* 26.2 at `54a086c6b` passed [52061330879](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061330879) and [52061327527](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061327527). The desktop
  included 83 checks and 12 frames. `fa-depleted` shows the crystal in
  the second cell. In `fa-alloy` the same last two ingots and selected
  border appear above the lower rail in both clients.
* 26.3 at `54a086c6b` passed [52061337155](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061337155) and [52061333976](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061333976) with the
  same checks and counts. In `fa-reopened` the list returns to the top
  with the fourth row partly visible above the rail, as in the original.
  The server and client still agree on the selected alloy. The magnifier
  at the foot of this texture has no corresponding text widget in the
  publisher's `MaterialListComponent`.

### Scrollbar release

At `46364b234` the 26.2 original [52062730340](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062730340) and desktop [52062727308](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062727308)
both reached the bottom but left `scrolling` set after mouse release.
In the pinned 26.1.2 and 26.2 releases the screen forwards presses and
drags, and the list clears its flag only on the next press. On 26.3 both
classes have a release handler. The 26.3 original [52062736522](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062736522) cleared
the flag correctly. The final Stygian Steel Ingot tooltip lists four
copper, two iron, two gold and four asterite ingots.

The compatibility mixin is packaged only for the two earlier releases.
The active desktop template clears the gesture on its own browser.
It still forwards the normal release to the native screen. The regression
probe moves the pointer back up after releasing, checks the bottom
position and hovers the selected alloy. A lingering drag fails the
original at the end of the check so a diagnostic hover can still be saved.

The original 26.1.2 also failed in [52063194985](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063194985) alongside the pre-fix
desktop [52063191819](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063191819). After the correction at `6629a25cf`, both original
clients still failed specifically on the capture flag in [52063788356](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063788356)
(26.1.2) and [52063793970](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063793970) (26.2). The corresponding desktop runs
[52063785092](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063785092) (111 checks and 16 captures) and [52063791248](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063791248) (102 checks
and 14 captures) passed. Both `fa-tip` frames show the last ingot, all
four ingredient lines and its selected border. On 26.1.2, resizing to
960×780 at scale three moved the browser into the horizontally scrolling
window. Scrolling back to the first row and selecting Iron worked there.
At 1280×900 and scale two the detached browser returned with that same
selection on both sides of the connection. On 26.3, [52063782309](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063782309) on
the same commit passed 102 checks with 14 captures. The publisher's
own release handler preserved the scroll position and complete tooltip.

## Experimental desks

The ordinary 1.21.1 desk is disabled by its block implementation. In 26.x the desks require the publisher’s `forbidden_arcanus:preview` feature. The separate `fapreview` profiles activate the published feature on disposable worlds only. They leave pack and ordinary profile settings unchanged.

On 26.1.2 the [original Wand Desk](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51312239588) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51314412201) retained the original artwork and right-edge ribbons. Both spell and wand editing tabs opened. The desktop crafted the spruce variant from an oak wand and consumed the materials on the server with an empty cursor. The Research Desk has no live menu provider in this version even with preview enabled.

The 26.3 preview pair at `ed5294a08` confirmed the publisher's Research
Desk block entity returns no menu even when the feature is present.
The Wand Desk switches both ways and makes a spruce wand. The spells
tab in [52060537260](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060537260) and [52060533696](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060533696) retained the same six squares,
central wand and active ribbon. The original `fa-crafted` frame revealed
a layer difference. The publisher draws its creation effect over the
read-only center item. SIU placed that item on top of the orb. The
26.2 pair [52061380216](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061380216) and [52061377380](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061377380) showed the same issue on a
different frame of the effect. Research Desk refusal, tab changes and
the basic recipe also passed on 26.1.2 in [52061374297](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061374297) and [52061371240](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061371240).

The 26.x adapter handles that display during capture, immediately
before the publisher extracts the active tab. The original effect can
then cover the wand. The three ingredient slots still use the desktop
interaction path, including drag previews. The crystal and ingot cells
reuse the publisher's material highlight. The extra probe places an
Arcane Crystal pommel and Deorum Ingot transition as well as the spruce
base. It compares each material component on the resulting wand to the
component provided by the corresponding ingredient, then checks input
slots, player counts and the cursor. The `fa-parts`, `fa-crafted` and
`fa-finished` frames separate the input, creation and settled states.

The preview probes passed with 44 desktop checks and eight captures
per target. The 26.1.2 original [52063799819](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063799819) and desktop [52063796979](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063796979) and
the 26.2 original [52063805524](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063805524) and desktop [52063802567](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063802567) ran at `6629a25cf`.
The 26.3 original [52062359529](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062359529) ran at `96273d75a` and desktop [52063144265](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063144265)
at `3296a7f43`. In all three comparisons the luminous orb or star is
in front of the wand. The exact animation phase varies by frame.
`fa-parts` on 26.3 shows the highlighted crystal and ingot above the
spruce base. `fa-finished` shows the completed wand with the effect gone.

These are isolated version checks. Additional release, locale, multiplayer, recipe and state coverage remains open. The compact fallback and roomy browser/desk placements passed the focused layout checks at [c1dce517](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51314397332).
