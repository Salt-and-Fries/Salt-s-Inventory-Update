# Crafting Tweaks

## Layout and input

The SIU-free [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51892663655),
[NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51171950447),
[26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51171956111)
and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51892666623)
workbenches put three buttons beside the 3×3 grid. The desktop draws
the same 16×16 atlas regions at 18-pixel intervals outside the frame.
Rotate, balance and clear follow the input rows. Opening the recipe book
moves the column to the right edge. Closing the book returns it to the
left. The separate Inventory remains available for output and returns.

The 1.20.1 rotation pair shows the two five-brick stacks in the second
and third positions. The 26.3 balance pair shows the same totals in the
first and second positions. On the [26.3 Fabric book capture](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51893629319)
the tabs, recipe grid and opposite control column remain visible together.
Shift-clicking the relocated top button moves the two stacks back. On
[26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894183600)
the `table-buttons` and `table-hotkeys` frames show that switching modes
removes the column without moving the workbench or leaving active clicks.

Minecraft 26.3 uses SDL button values. The attachment now compares
against Minecraft's input constants for both primary buttons and
secondary output clicks. It also honors the publisher's option to
hide the standard recipe book button. The existing Core suppression
rules let other mods retain their own independent preference.

## Hosted checks

The [fixture pins](../../qa/atm/craftingtweaks.json) cover six releases
on Fabric and Forge or NeoForge. The two pack targets use the locked
Crafting Tweaks and Balm files. The other profiles use checked publisher
archives. Use `tweaks-<version>` or `tweaks-<version>-fabric` for the
desktop, with `reference-` prepended for the SIU-free screen.

* Begin with seven and three bricks. Check balance, rotation and clear
  on the client and server. Repeat with real Kuma mouse and keyboard
  bindings. The test restores each binding after delivery.
* Fill all 36 slots and spread ten bricks over nine cells. Ordinary
  clear must leave the inputs in place. Shift-clear must produce exactly
  ten dropped bricks before the fixture restores the original inventory.
* A brick on the cursor blocks crafting. Right-clicking the output with
  an empty cursor consumes 16 of 17 logs for 64 planks. Clicking again
  with the full stack preserves both cursor and input. Normal primary
  clicks and secondary clicks with stack crafting off each consume one.
* On 21.x and later, the publisher's server-side refill handler restores
  one log, then all six available logs, using the preceding plank recipe.
  Crafting Tweaks 18.x supplies no equivalent server handler.
* Reopen the workbench in hotkey-only, button-only and disabled modes.
  Verify accepted controls and unchanged stacks for inactive controls.
  Check that the guide reappears after restoring the preference.

The initial [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51892647655)
and [Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51892650754)
checks uncovered a version difference in the test's cursor expectation.
Core 1.20.1 keeps a copy of the player's cursor in each session. The
fixture checks that copy against the authoritative stack, including count
and components. Later releases require the session's temporary cursor to
be empty after a mutation.

The workbench checks passed on `97b889e7c` with 120 checks and 13 captures
on 1.20.1 [51894177393](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894177393) and [51894174313](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894174313).
Versions with server refill recorded 129 checks and 14 captures on
1.21.1 [51894180480](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894180480), 26.1.2 [51894183600](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894183600) and
26.3 Fabric [51894186923](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894186923). These runs predate the Character,
two-table and Extended Crafting tests.
