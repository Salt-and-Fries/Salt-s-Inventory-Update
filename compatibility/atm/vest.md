# Utility Vest

ATM10 ships [Utility Vest 1.3.1](https://www.curseforge.com/minecraft/mc-mods/utility-vest/files/8978519) and Curios 9.6.1+1.21.1. The hosted profiles use those two pins on NeoForge 21.1.268. A fixture data file assigns the existing Curios body slot to players in both isolated runs. It ships with neither SIU JAR.

| Profile | Hosted evidence | Scope |
| --- | --- | --- |
| `reference-vest-1.21.1` | [dc8ac94f](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295908061) | Original inventory, worn vest, wheel and filter in seven frames |
| `vest-1.21.1` | [70e6e634](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51294730738) | 35 passing vest checks and seven frames |

The original Netherite vest has five nine-slot hotbars and 36 player slots. Those 36 are backed by a NeoForge wrapper. Resolving its inventory identity removes a duplicate player grid and lets each real source stay protected. The `vest-stored` pair shows the same three diamonds in the top-left bank cell, with the desktop player window detached and the hotbar at the bottom of the HUD. Generic sorting would rearrange hotbar assignments, so both vest views omit sorting.

The Leather vest's single-row `vest-template` pair shows the original three diamonds in the player's first inventory cell and the matching filter in the top-left template cell. The probe checks the server after setting and clearing the template. The worn route opens from the actual Curios position, checks the source lease and its release, then holds the mapped radial key, scrolls and releases. Both `vest-next` images show the same selection indicator, native tooltip and wheel.

All ten registered bank and filter menus share the same row geometry. These checks exercise the two endpoint sizes. Intermediate tiers, full-pack key conflicts, remapping and multi-player reconnects still need separate verification. For each intermediate tier, configure the last hotbar position and its filter, switch hotbars while wearing the vest and reopen after reconnecting. Verify that the selected bank and template remain in the intended positions and no items are consumed by filter edits.
