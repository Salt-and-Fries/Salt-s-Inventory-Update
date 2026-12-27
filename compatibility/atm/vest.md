# Utility Vest

ATM10 ships [Utility Vest 1.3.1](https://www.curseforge.com/minecraft/mc-mods/utility-vest/files/8978519), Curios 9.6.1+1.21.1 and [Reliquary 2.0.87](https://www.curseforge.com/minecraft/mc-mods/reliquary-reincarnations/files/9806968). The current hosted profiles use all three pins on NeoForge 21.1.268. Reliquary's `data/reliquary/curios/entities/entities.json` assigns the body slot to players. The earlier two-mod setup used a substitute data file. That fixture and both of its build declarations have been removed.

| Profile | Hosted evidence | Scope |
| --- | --- | --- |
| `reference-vest-1.21.1` | [dc8ac94f](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295908061) | Original inventory, worn vest, wheel and filter in seven frames |
| `vest-1.21.1` | [70e6e634](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51294730738) | 35 passing vest checks and seven frames |
| `reference-vest-1.21.1` | [9a2e154ab](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52101445031) | All ten menus, worn opening and two radial states on the pack's actual body slot |
| `vest-1.21.1` | [be658eda3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52101865762) | 198 passes and 25 frames including two harness frames |
| Paired review | [4da4a4a56](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52102646243) | 23 matched vest views |

The original Netherite vest has five nine-slot hotbars and 36 player slots. Those 36 are backed by a NeoForge wrapper. Resolving its inventory identity removes a duplicate player grid and lets each real source stay protected. The `vest-stored` pair shows the same three diamonds in the top-left bank cell, with the desktop player window detached and the hotbar at the bottom of the HUD. Generic sorting would rearrange hotbar assignments, so both vest views omit sorting.

The Leather vest's single-row `vest-template` pair shows the original three diamonds in the player's first inventory cell and the matching filter in the top-left template cell. The probe checks the server after setting and clearing the template. The worn route opens from the actual Curios position, checks the source lease and its release, then holds the mapped radial key, scrolls and releases. Both `vest-next` images show the same selection indicator, native tooltip and wheel.

The expanded runs exercise Leather, Iron, Gold, Diamond and Netherite. Each tier opens both its inventory and filter. The eight additional cases target the last cell of the last row. All ten cases reopen the same item, check server persistence and count all three diamonds. A bank owns the deposited stack. A template preserves the real diamonds in inventory during both placement and removal.

The measured areas range from 11,664 to 58,320 grid pixels per frame. Each five-row original has a hovered empty well at screen center. The comparison checks its exact highlight and the corresponding unhovered desktop fill, then compares all other cells directly. The 468 bank title pixels and 288 filter title pixels matched. The two radial states contained 48 and 64 page-number pixels respectively, with 5,464 help glyph pixels each and zero changes.

Full-pack binding conflicts, remapping and multiplayer reconnects still need separate verification. Change the radial key and switch banks while wearing the vest, reconnect and confirm that the selected bank and templates retain their positions.
