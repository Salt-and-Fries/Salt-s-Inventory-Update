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

## Further checks

Try simultaneous players using one Scroll Forge, switching schools with
the list scrolled, custom spell packs and translated names. Observe that
only a valid selection produces a scroll. Close either viewer before the
other takes a result and verify consumption exactly once. In a separate
world, finish the research puzzle and check persistence after reconnect.
Those paths remain outside the demonstrated captures.
