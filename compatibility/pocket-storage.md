# Pocket Storage

The supported releases use different Java packages but the same menu
`pocketstorage:psu_container`. [Fixture pins](../qa/atm/pocket.py) select
the 1.20.1 Forge build 28, CurseForge file 4689362, and 1.21.1 NeoForge
1.2.5 from ATM10 8.8, file 6834323.

## Design and interactions

* Use the native tier title, the original two rows of four numbered cells
  and the full-height paging arrows. The hosted region begins at (7, 17)
  and measures 162 by 76. Its player slots belong in SIU's inventory and
  hotbar. The two-pixel gutters between storage buttons are inert.
* The publisher's menu contains only the 36 player slots. The storage grid
  lives in its own item handler. The current screen's scroll offset maps a
  visible button to the handler index. The server checks the session,
  index and gesture flags before invoking the publisher's cell operation.
  This retains the original count, locking, overflow and modifier rules.
* A held item opens with the original provider, opening bytes and exact
  source stack. Operator inspection enters after the original permission
  and UUID checks and has no physical source. The server supplies the
  opening snapshot and publishes bounded updates when the underlying
  handler revision changes. Each viewer tracks its own last revision.
  The newer version also supports the publisher's drop key.

## Hosted evidence

Original screens at `571d3806` passed on [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51259368811)
and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51259363124). All four tier items opened.
The observer inserted twelve ingots, took half, returned one and put the
other five back into the inventory. Tier four first scrolled to the next
row and used cell 11. The paired captures show the same count, cell
number, empty-cell glyphs and arrows on both loaders. The desktop frames
separate the player inventory without changing the button pitch.

The [NeoForge unit checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51258753571) cover index and gesture
validation. Initial expanded desktop runs [51260565113](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260565113) and
[51260559746](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260559746) caught a fixture focus error. With the inventory
focused, shift-click correctly moved five ingots to the hotbar. The
updated observer focuses Pocket Storage before checking that all twelve
ingots reach the handler. The [Forge rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51261910076)
at `fdde6ad9` passed all 94 recorded stages, checks and captures,
including the server-side shift transfer. The
[NeoForge rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51263321466) at `d3a681cc` passed the same 94 records
after a missing Jewelry dependency prevented the earlier compilation.

## Offhand, inspection and live changes

The expanded [PocketFixture](../functional-tests/src/main/java/org/siu/fixture/PocketFixture.java)
opens the same tier-four unit in the offhand, checks the correct physical
slot lock and withdraws access by removing that item on the server.
The player then runs the publisher's operator inspection command against
the same UUID. That window must have no source lock.

A second server player holds a separate publisher menu on that UUID and
deposits three stacks of copper into cell 1. The original shows the new
192 count when the unit is reopened. SIU also shows the live update
without reopening. The inspector takes 64 into inventory. The peer then
adds eight gold ingots to cell 2 and leaves. The `pocket-live` frame
shows 128 copper and eight gold in the remaining window. Reopening the
actual unit and checking the server confirms the last-page iron count,
player payment, both shared cells and empty cursors.

NeoForge's original screen sends Q to a hovered cell and also passes
the key to the focused control. In [the diagnostic run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52084110836)
a single Q removed **two** copper from 128 on both the client and server.
[52085028752](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085028752) independently records 128 to 127 for a fresh hover
and 127 to 125 after selecting that same cell. SIU handles the action once
on each path. [52085290344](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085290344) verifies 128 to 127 after the inspection
transfer, then 127 to 126 on a fresh offhand view. Both clients account
for every copper ingot in storage, the player's inventory and loose items.
The Forge release has no drop-key handler.

## Paired review

The top bevel begins at y=17, one pixel above the first arrow. Keeping it
in the artwork restores the full grid without moving button or cell hit
boxes in the publisher's coordinates. All 13 matched states on each
release have zero changed pixels across the 324 by 152 physical pixel
grid at GUI scale two. The title ink also matches, including all 224
pixels of the shorter inspection caption. The initial comparisons
[52085549980](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085549980) and [52085896669](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085896669) included the extra inspection
window controls in the title region. The revised checks stop at the
first control while requiring the complete caption.

| Target | Original | SIU | Checks / frames | Paired review |
| --- | --- | --- | --- | --- |
| Forge 1.20.1 | [52083729861](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083729861) | [52084685841](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52084685841) | 111 / 16 | [52086143136](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52086143136) |
| NeoForge 1.21.1 | [52085028752](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085028752) | [52085290344](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085290344) | 119 / 16 | [52086277924](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52086277924) |

The peer is a second server identity with no network connection.
Two remote clients, reconnecting through a dedicated server and running
with the complete pack's resource overrides remain separate checks.
