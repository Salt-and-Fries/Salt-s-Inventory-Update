# Pocket Storage

The supported releases use different Java packages but the same menu
`pocketstorage:psu_container`. [Fixture pins](../qa/atm/pocket.py) select
the 1.20.1 Forge build 28, CurseForge file 4689362, and 1.21.1 NeoForge
1.2.5 from ATM10 8.8, file 6834323.

## Design and interactions

* Use the native tier title, the original two rows of four numbered cells
  and the full-height paging arrows. The hosted region begins at (7, 18)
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

## Remaining checks

Still exercise operator inspection, offhand opens, simultaneous viewers,
large counts and the NeoForge drop key on a server. In particular, open
the same storage UUID from two permitted clients, modify different cells,
close one window and verify the remaining view and the saved counts after
reconnecting. Repeat with the pack's normal resource packs, input bindings
and GUI scale.
