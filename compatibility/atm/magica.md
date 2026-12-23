# Ars Magica Legacy

The applicable releases are [Forge 1.20.1 version 1.5.0](https://www.curseforge.com/minecraft/mc-mods/ars-magica-legacy/files/5581795) and [NeoForge 26.1.2 version 1.7.1](https://www.curseforge.com/minecraft/mc-mods/ars-magica-legacy/files/9233093). The latter is the ATM11 file. Each hosted profile adds GeckoLib and Patchouli to a fresh installation. Neither profile represents every mod in a pack.

| Release | Original client | Packaged SIU desktop | Interaction evidence |
| --- | --- | --- | --- |
| 1.20.1 Forge | [5edae11c](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51290376434) | [1647b2b8](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51293059562) | 55 passing Magica checks, nine captures, including the legacy obelisk |
| 26.1.2 NeoForge | [a01182da](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288825479) | [1647b2b8](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51293053875) | 69 passing Magica checks, ten captures, including the arcane book |

## Window decisions

Both Spell Book banks and the Rune Bag use position-specific slots, so their title bars omit generic sort controls. Rift retains the ordinary storage tools.

* **Rift.** The fixture builds a valid Self + Rift spell and casts it. The resulting nine storage slots use SIU storage with a separate player window. The hosted run deposits three diamonds, checks server contents and confirms an empty cursor on return. The spell HUD and portal effect still draw in the game world.
* **Spell books.** Crouch-use opens the publisher's book. Preserve the full spread, active spell names on the left and the reserve grid on the right. The ordinary and arcane editions use the same menu. The matching held item's translated name fills an empty upstream title. Opening, real spell insertion, closing, reopening, player and server source protection and release are covered.
* **Rune Bag.** Keep both dark rows and the bag icon. Each socket accepts a specific color. Attempts to place a rune in an adjacent color or a stone in the first slot must fail the native placement predicate. The original and desktop captures show the selected first rune in the same position.
* **Inscription Table.** The 220 × 165 original surface keeps the search bar, paper socket, name field, shape strip and lower area. The hosted run focuses the name, types `Arcana`, closes and checks the server block. Forge saves ordinarily through the original screen's close path. A detached window forwards completed edits while that exact hosted menu owns input, including release after a drag.
* **Obelisk.** Forge exposes one fuel socket below the heat indicator. The small window keeps the entire indicator and socket centered under its title. The NeoForge file has no matching obelisk menu.

## Limits

The fixture does not progress through the skill tree or automate every spell, unlock, recipe drag or customization screen. Verify by researching a new component, arranging and removing it on the table, closing and reopening, and inspecting the saved combination. For the HUD, change the selected spell in both book variants, cast with low mana and check the selected icon and mana bar while moving an unrelated window. Repeat the linked table check with a second player on a dedicated server.
