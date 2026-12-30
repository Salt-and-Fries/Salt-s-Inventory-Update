# Cosmetic Armor Reworked

The publisher combines the cosmetic row, equipment, character, crafting and inventory. SIU keeps the four cosmetic cells in a separate window, so the real armor remains available on Character. Each cell retains the original item rules and its small visibility switch. Toggling the overall rendering preference and hiding an individual armor piece are separate controls.

## ATM10 equipment controls

On 1.21.1 pressing the cosmetic launcher while the panel is open brings
that panel forward. The server keeps one session per player for the
native cosmetic inventory provider, including during rapid presses.
The separate cosmetic visibility switch retains its original action.

The focused 1.21.1 profile pins ATM10's `1.21.1-v1-neoforge` and its four button position settings. Aether, Accessories and Curios are present. The original [51950635928](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950635928) and SIU [51950632472](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950632472) passed at `5e80fc0c1`. SIU recorded 139 checks with 13 frames.

* The paired captures show an iron helmet in the actual armor slot. Equipping the diamond appearance changes the avatar without displacing the iron helmet. Hiding that cell leaves the diamond in the cosmetic row while revealing the player's head. Closing and reopening preserves the stored item and the hidden state.
* The desktop checks both button hit areas, a rejected non-armor stack, the full title, Shift transfer, an empty cursor and final server counts. Switching creative and survival exercises the correct launcher in both modes.
* Compare `cosmetic-cloud` and `cosmetic-curios`. The Cloud view moves the two small controls with the narrower model area. Its armor tab remains within the left screen edge. Curios keeps its grid and tab above Character. Opening and closing cosmetic armor returns to the active equipment view in each case.
* With default death rules, the server records one dropped iron helmet and one dropped diamond helmet. After respawn the same launcher opens an empty cosmetic row, with neither a duplicated helmet nor a stale session.

## Forge 1.20.1 without companion tabs

The original [51950629470](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950629470) at `5e80fc0c1` and SIU [51952040597](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51952040597) at `225e12e64` cover the standalone `1.20.1-v1a` launcher and default button positions. SIU passed 129 checks with 11 frames. The original and desktop both show the diamond appearance, then the player's uncovered head with the same item still in the cosmetic slot. The post-respawn desktop shows empty armor slots and the two dropped helmets in the world. The earlier desktop attempt [51950626330](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950626330) stopped in Forge's early font renderer before any gameplay.

The companion setup exercises these equipment providers together. A whole-pack launch and servers configured to retain armor on death need separate evidence.
