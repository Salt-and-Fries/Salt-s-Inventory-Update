# Iron's Spells 'n Spellbooks

The [spells profiles](../../qa/atm/spells.py) load 3.16.5, Iron's Lib 2.5.0,
Curios, GeckoLib and Player Animator. The 1.21.1 files match ATM10. The
original clients load the same dependencies without Core or Compatibility.

| Target | Original | Desktop | Comparison |
| --- | --- | --- | --- |
| 1.21.1 NeoForge | [1a4a0992](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51272898483) | [02e2d93b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51275424769) | [compare](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51276792749) |
| 1.20.1 Forge | [1a4a0992](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51272904454) | [4c4954db](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51278060030) | Inspected Scroll Forge preview |

## Station controls

* The Arcane Anvil retains the crystal fringe, hammer, arrows and three
  sockets. Combining a Firebolt scroll with the original upgrade ingredient
  produces a level-two scroll. The desktop title replaces the native label.
* Inscription uses the actual Copper Spell Book in the Curios spellbook
  slot. Its equipment lease lasts for the borrowing menu and releases on
  close. The publisher's quill sends selection and inscription as consecutive
  button actions. Core now preserves their order for the same open native
  menu and supplies fresh authorization when each action becomes eligible.
  Clicking the inscribed socket selects Firebolt for extraction. The entire
  80 by 166 parchment remains attached on the right, including the working
  output below the shortened main pane.
* The Scroll Forge client constructor requires a real tile. The opening
  writer supplies its position. Server selection checks the open menu,
  live block, spell identity, enabled state and learning requirements
  before calling the publisher's recipe method. The test supplies legendary
  ink, paper and a blaze rod, then clicks the first spell card. The three
  visible cards, icons, scrollbar, input diagram and result fit in one
  pane above the separate inventory.
* Using an Eldritch Manuscript opens the original research puzzle. The
  probe cancels it and checks return to the world with the page intact.

Both test paths inspect the resulting scroll, input consumption, empty
cursor and player contents on the client and integrated server. The NeoForge
comparison covers empty, preview and completed states. The full-size pairs
show the complete parchment even where the overview thumbnail cuts off
part of its title.

The first Forge repeat [21924dd0](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51275818363) exposed a missing active
session around the custom payload callback. The corrected Forge run verifies
the selected recipe, result and consumption. A subsequent NeoForge check
[f12b5d27](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51278662546) created two publisher menus for the same block,
released the earlier viewer, then released the later one. It verified
the latest owner remained intact and the active desktop viewer regained
the correct preview. The Forge counterpart [6e45aef2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51280720702) passed
the same 58 checks. Both used one connected player.

## Card identity, handoff and crystal trim

The first Arcane Anvil mask covered all 125 units to the right of the
publisher's title origin. Compare the last hanging crystal in
[51272898483](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51272898483) with [51278662546](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51278662546). Its tip ended at the
top of the title row in SIU. At `1f95c9c90` the mask follows the measured
localized label, capped by the station width.

The longer Scroll Forge route clicks the first card, scrolls exactly one
row and clicks at the same position again. It checks all three visible
choices and verifies that every other card is inactive. The selected
spell's identity and minimum level for the actual ink rarity must match
the output. Dragging the scrollbar to both ends must leave that output
unchanged. The anvil and inscription outputs also require Firebolt by
identity and level.

| Target | Original at `ece093f7d` | Desktop at `419d2dd80` | Review at `ac4af1264` |
| --- | --- | --- | --- |
| Forge 1.20.1 | [52097389126](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52097389126) | [52098317186](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52098317186) | [52099298387](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099298387) |
| NeoForge 1.21.1 | [52097396589](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52097396589) | [52098320368](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52098320368) | [52099294728](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099294728) |

Both desktop runs passed 88 checks and recorded 15 frames. They keep
the original same-player handoff check. A second server identity at the
station opens another real publisher menu and selects the earlier spell.
The preview must change in both menus. Releasing the earlier viewer must
leave the guest's choice in place. Releasing the guest must restore the
connected player's choice, with nothing on the guest's cursor or in their
inventory. The player then takes the exact preview and the server checks
the complete inventory and consumption. This exercises two identities on
one integrated server with one network client.

Each comparison found zero changed pixels in the measured regions of
three anvil frames, three inscription frames and six Scroll Forge
frames. The anvil check excludes only the native label and verifies its
replacement background. It includes the formerly clipped crystal. The
inscription check measures the attached parchment separately. The
research puzzle received a paired capture, without a pixel assertion.

## Further checks

Try simultaneous players using one Scroll Forge, switching schools with
the list scrolled, custom spell packs and translated names. Observe that
only a valid selection produces a scroll. Close either viewer before the
other takes a result and verify consumption exactly once. In a separate
world, finish the research puzzle and check persistence after reconnect.
Those paths remain outside the demonstrated captures.
