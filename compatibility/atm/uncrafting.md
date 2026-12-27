# Twilight Forest uncrafting table

## Menu and interactions

The block `twilightforest:uncrafting_table` opens `twilightforest:uncrafting`
with 56 slots. The native work surface overlays nine ingredient previews
(slots 2–10) on the nine assembly wells (11–19). The former retain the
publisher's ghost rendering. A click on the visible first cell must reach
assembly slot 11. Slot 0 takes the item to uncraft and 1 is the result.
The final 36 slots belong to the separate player inventory.

[UncraftingWindow](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/UncraftingWindow.java)
keeps the 135 × 54 assembly strip below the raised recipe button and a
27 × 63 output strip beside it. This preserves the three pairs of selector
arrows, XP cost, translucent ingredients, output frame and book toggle clear
of the title bar. The attached book stays to the left in the reviewed
captures. Inventory remains independently accessible below the table.
The six clicks and both wheel directions on each selector must change the
corresponding server cursor. Forge uses the upstream single-axis callback.
Later releases route vertical scrolling through the matching upstream
operation because their screen reads the horizontal axis.

Start with an iron pickaxe, four oak planks and zero levels. The first
ingredient pickup must fail without consuming the pickaxe. Grant 30 levels,
repeat the pickup and compare the debit to the actual server cost. Check
that the server owns exactly three ingots across the player and assembly
inventories. Return the recovered ingot to the grid, take the reassembled
pickaxe, then make a crafting table. Both results must end in player slots
with the original XP debit, no loose planks, sticks or ingots and an empty
cursor, input, preview, assembly grid and output.

On 4.8 and later, grant the crafting table recipe, open the book, focus its
search field, type `crafting table`, click the displayed recipe and verify
four single planks in the assembly grid before closing the book. Forge
4.3.2508's `UncraftingScreen` extends `AbstractContainerScreen` directly
and has only the six selectors. The original [51955714735](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955714735) and
desktop [51955711404](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955711404) both exposed the mistaken assumption of a book.
On this release, place four planks with four separate right clicks in cells
11, 12, 14 and 15, then require the same result and server balances.

## Hosted evidence

Both clients use the pinned files in [uncraft.py](../../qa/atm/uncraft.py).
The two pack versions use their release locks as isolated fixtures. ATM10
8.8 sets both `disableUncrafting` and `disableUncraftingTable` in
`config/twilightforest-common.toml` and hides the block in
`kubejs/client_scripts/RecipeViewer.js`. ATM11 1.0.0 hides the same block
in `kubegroovy/client_scripts/recipe_viewer/hide_items.groovy`. A viewer
hide rule alone does not establish a server-side disable. Leave both
packs' scripts and settings intact. The focused profiles exercise the
table with the feature enabled.

| Target | Release | Game checkout | Original | SIU | SIU checks / captures | Frame review |
| --- | --- | --- | --- | --- | --- | --- |
| 1.21.1 NeoForge | 4.8.3345 | `9c014927e` | [51954987147](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51954987147) | [51954983480](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51954983480) | 83 / 8 | [51955724687](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955724687) |
| 1.21.1 Fabric | 4.8.796 | `850dad2b2` | [51955721562](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955721562) | [51955718143](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955718143) | 83 / 8 | [52023496384](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023496384) |
| 26.1.2 NeoForge | 4.9.4068 | `9c014927e` | [51954994064](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51954994064) | [51954990661](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51954990661) | 83 / 8 | [51955728310](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955728310) |
| 26.1.2 Fabric | 4.9.855 | `875311807` | [52023842572](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023842572) | [52023839194](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023839194) | 83 / 8 | [52026007514](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026007514) |
| 26.2 NeoForge | 4.10.4067 | `879e2e430` | [52025612118](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025612118) | [52025608295](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025608295) | 83 / 8 | [52026342257](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026342257) |
| 26.2 Fabric | 4.10.854 | `879e2e430` | [52025620221](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025620221) | [52025615734](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025615734) | 83 / 8 | [52026338675](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026338675) |
| 26.3 NeoForge | 4.11.4066 | `879e2e430` | [52025627311](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025627311) | [52025623982](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025623982) | 83 / 8 | [52026335081](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026335081) |

The 1.20.1 [52023821042](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023821042) original and [52023817318](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023817318) desktop
at `875311807` verified the four manual placements, both results and the
XP debit. The desktop capture still reserved the nine-pixel strip above
the output for an absent book. The Forge layout now keeps a single
162 × 54 region starting at (7, 16). The compact desktop at `79e45ab74`
[passed 84 checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025966916),
including the retained height and origin, the six buttons and both wheel
directions for each selector. The paired review [52027003710](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027003710) includes
the crafted output and preview at the compact size.

Review `tf-preview` against `tf-rebuilt` for ghost and live ingredient
contrast and verify the red cost is legible. In `tf-placed`, check the
four occupied cells and the complete result. The original's pointer may
hover the inventory while SIU's separate window has no hovered item.
The original 1.21.1 and 26.1.2 captures show this pickaxe tooltip over
the lower inventory. It is transient and separate from recipe placement.
These checks use one integrated-server player. They do not measure pack
performance or every alternate ingredient and enchantment combination.

## Inherited storage

`TFMenuTypes` only registers the uncrafting menu. The Keepsake Casket
and, since 4.8, the Skull Chest open a vanilla `ChestMenu` with five
rows. Both use the stock SIU storage window. The normal wood chests
derive from Minecraft's chest and use its existing opener tracking.

From 4.8 onwards each casket and skull chest has its own counter whose
`isOwnContainer` compares the player's current menu with that exact
block entity. The active vanilla menu is the player's inventory while
a desktop session is open. The counter could therefore close the lid
during a periodic recount. [StorageOpenersMixin](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/StorageOpenersMixin.java)
also asks the same publisher check about that player's open desktop
menus. This keeps ownership checks, block identity and close behavior
in the original implementation. The 4.3 casket increments and decrements
a count directly and has no such wrapper.

Use the real unowned block. Move all five diamonds from the last cell to
the first. Check 45 storage slots plus 36 player slots, no second copy,
nothing carried, a fully open client lid and one server opener after
several five-tick recount intervals. Close and require the stored diamonds,
a closed lid and zero openers. These checks do not create a death cache or
override the owner's access restrictions.

At `5fa1b9f64`, the 1.20.1 Forge original [52028484993](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028484993) and desktop
[52028481277](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028481277) (99 checks, 7 frames) cover the direct casket count.
The 1.21.1 NeoForge desktop [52028464279](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028464279) and the 26.1.2 Fabric
desktop [52028472843](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028472843) passed 113 checks with ten frames each. The
26.1.2 Fabric original [52028477496](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028477496) and desktop casket frames show
all five rows, five diamonds in the bottom-right cell and the same
title. The desktop moves the player slots to their own window and
keeps controls clear of the first row.

At `b24fdd66b` each additional original captured nine frames and each
desktop passed 113 checks with ten frames.

| Target | Original | Desktop |
| --- | --- | --- |
| 1.21.1 Fabric | [52029850122](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029850122) | [52029846890](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029846890) |
| 26.1.2 NeoForge | [52029856724](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029856724) | [52029853407](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029853407) |
| 26.2 NeoForge | [52029863436](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029863436) | [52029859993](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029859993) |
| 26.2 Fabric | [52029870106](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029870106) | [52029866760](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029866760) |
| 26.3 NeoForge | [52029876906](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029876906) | [52029873706](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029873706) |

Both 26.3 Skull Chest images show the complete 9 × 5 grid with the
five-diamond sample in the final cell. Each also shows five diamonds
in the player's hotbar from breaking the preceding casket. The checks
counted the contents of each block separately. The next fixture clears
the verified casket sample before replacing the block so the hotbar is
independent of drop pickup timing.
