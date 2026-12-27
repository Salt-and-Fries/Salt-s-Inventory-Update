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

## Skill search, drag and persistence

The later profiles unlock the actual skill registry, name an inscription `Arcana`, search for Self and drag it to the first shape group, then find Rift and drag it into the spell grammar. They check both placements before and after closing. The server's saved spell and the reopened screen must agree. The publisher's hollow desk requires a ray to its actual outline on reopen.

The [first Forge drag](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099040900) stopped after search. The 1.5.0 screen returns false on a primary skill press and starts a drag on the first motion. A desktop window only captures motion for a consumed press. Compatibility now consumes that specific skill press on the live hosted table. The publisher still processes drag, release and ordinary right-click actions. The new Forge run also rejects stone as obelisk fuel, inserts two Vinteum dust and checks the lit state and one remaining dust.

| Release | Original | Desktop | Desktop evidence |
| --- | --- | --- | --- |
| Forge 1.20.1 | [2eb2fc68f](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099044960) | [be658eda3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52101887262) | 115 passes, 19 frames |
| NeoForge 26.1.2 | [2eb2fc68f](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099036394) | [aab125e1d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52100366494) | 122 passes, 19 frames |

Each desktop run includes two harness frames. The runs retain `inscription-start` and `inscription-restored` at default placement. They unlock the title, drag the window to the original position and lock it again, so a second comparison can separate sprite sampling from a misplaced drop target. The [NeoForge review](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52100918443) matched all 15 work surfaces, including both spell books, the two rune states and both populated inscription areas. A 14 × 4 strip covers the blinking caret while a field has focus. The surrounding text is compared.

The [initial Forge comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52102820772) found different skill pixels even after the second placement. This renderer draws 64 × 64 skill textures at 16 GUI units, or 32 × 32 pixels here. Each pixel center is exactly between adjacent source texels. The 640 × 450 original projection and the 220 × 165 captured surface can choose opposite neighbors. The actual 1.5.0 Self sprite, for example, has a black column at source x=8 and a golden column at x=9.

The [Forge review at c720f73ea](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52103598950) compared both source receipts to the pinned publisher archive. It required the same sprite to explain every pixel of each changed cell, using only the four adjacent texels at the exact sample center. Transparent texels must expose the correct background. A moved icon, missing icon and altered pixel all failed the negative controls. The raw differences were 2,481 on both the initial and named tables, zero on Self search, 531 on Self placement and Rift search, 852 on Rift placement and 3,333 after reopening. All were explained by those sample boundaries. The remaining eight frame regions matched exactly, including both heat indicator states.

## Limits

The fixture does not progress through the skill tree or automate every spell, unlock, recipe drag or customization screen. Verify by researching a new component, arranging and removing it on the table, closing and reopening, and inspecting the saved combination. For the HUD, change the selected spell in both book variants, cast with low mana and check the selected icon and mana bar while moving an unrelated window. Repeat the linked table check with a second player on a dedicated server.
