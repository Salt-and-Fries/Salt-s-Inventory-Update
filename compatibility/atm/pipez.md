# Pipez extraction arms and filters

The [publisher pins](../../qa/atm/pipez.py) cover Forge 1.20.1 and five
NeoForge releases. The item arm opens directly. The universal arm has a
separate type rail. Both profiles place a barrel on the south side, install
the Ultimate Upgrade and target that connected arm. This matters on Forge,
which checks the player's aim on the server.

## What owns the input

The [template](../pipez/src/main/java/com/salts_inventory_update/compat/nativewindows/PipeWindow.java)
keeps the original filter rows, selection, scrollbar, mode buttons and text
fields. Only the universal window adds the connecting tabs on the left.
The editor has 36 player cells and no machine slots. Its item and destination
wells are native controls. The detached inventory must remain the only
physical player grid.

The original [52035347356](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035347356)
adds a sample before native quick move. The detached player click originally
lost that step in [52035343438](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035343438). The focused pipe now sees a physical Shift-click
on its matching unlocked player cell before the normal transfer. The extractor
calls `addQuickFilter`. The editor invokes only `onInsertStack(ItemStack)`,
so optional Mekanism overloads do not need to load. A directed transfer API
call and a Shift-click with the inventory focused both leave the pipe unchanged.

Several actions replace the menu. For example, the first repaired sample
in [52036482595](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52036482595) replaced session 6 with 7. The [server bridge](../pipez/src/main/java/com/salts_inventory_update/compat/nativewindows/PipeSessions.java)
validates the current pipe, face, message kind and type index, then lets
the publisher open its successor. The checks require that the old window
is gone and verify stock and filters on the new server menu.

## What to look for

* Compare `pipe-controls` in [52038021020](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038021020) and [52038017890](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038017890). Both show
  diamond, emerald and gold, the three mode icons and enabled edit controls.
  The desktop keeps the rail out of the title and the inventory below it.
  Scroll down one row and back, select the saved stone entry, edit and
  cancel, then remove only stone. Check redstone, distribution and inversion
  independently on the server.
* In the editor, Shift-click emerald, Shift-click the well to clear, then
  copy five carried gold ingots and return them. Cancel must leave the original
  stone row intact. The paired checks at `67eb25862` passed on 1.21.1
  ([52039736187](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039736187) and [52039733131](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039733131)) and 26.1.2 ([52039742279](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039742279) and [52039739175](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039739175)).
* Edit diamond and copy the marked Filter Destination Tool into the second
  well. Clear with an empty click and copy again. The first field must
  remain diamond. Submit, reopen the same arm, and check the exact barrel
  position and north face only on diamond. One tool must remain in inventory.
  The fixture uses the publisher's setter to prepare the tool. Marking a
  block out in the world is separate from this screen test.
* Only publisher files 4916633 and 8351631 include the JEI plugin and
  `FilterScreenGhostIngredientHandler`. The native check calls the live JEI
  target. The desktop cancels a drag, drags a crafting table from the real
  browser, opens its recipe and submits the editor. The desktop tooltip in
  `pipe-jei-applied` follows the pointer over the sample. No physical table
  appears. Files 8351633, 8351634, 8630085 and 9027386 lack that plugin.
  They retain the physical sample and typing paths.
