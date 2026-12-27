# The colony builder suite

## Scope

The two hosted profiles load the five UI projects, three resource providers and JEI. [The pins](../../qa/atm/colony.py) come from ATM10 8.8 for NeoForge 1.21.1 and separate publisher releases for Forge 1.20.1. Both use an integrated server on GitHub Actions. The Forge client uses development mappings, so packaged production mappings still need independent confirmation.

| Project | ATM10 file | Forge file | Integration |
| --- | --- | --- | --- |
| MineColonies | 10369528 | 10457983 | Seven server menus and original BlockUI navigation |
| Domum Ornamentum | 9394376 | 7585567 | Architect’s Cutter, independently gated |
| Multi-Piston | 7097877 | 5204918 | Original BlockUI settings and save action |
| Structurize | 9680037 | 10458658 | Original Shape Tool, Build Tool and style selector |
| BlockUI | 9137005 | 7541343 | Keeps XML layout, native scale, input and close handling |
| Byzantine | 9002815 | 9002815 | Nile in the Build Tool style selector |
| Stylecolonies | 9447179 | 9447135 | Hive in the same selector |
| TownTalk | 5653504 | 5355511 | Built-in Town Talk sound resource pack |

Inspection of both TownTalk releases found only the mod class, `DefaultSoundProvider` and its `DirectorySpec` class. Neither release registers screens, menus or HUD elements.

## Design and ownership

* The rack, grave, building and citizen windows retain publisher slot behavior and the original opening buffer. Without the position buffer the rack failed to construct in [51339164184](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51339164184). Only genuine storage participates in storage operations. The citizen window keeps the portrait, name and equipment. A scoped portrait guard prevents a second nameplate from overlapping the Forge helmet and last storage columns. The long-name fixture uses Florence Woodbridge. Closing a citizen session clears only its own tooltip owner.
* The Cutter preserves the icon chooser, material inputs and output as a single unit. The fixture selects a second icon and checks the result. These inputs are excluded from bulk storage operations.
* Crafting, furnace and brewing use separate layouts with the original recipe switch and Done control. The lower bottle extends into the native inventory-label band. Two adjacent regions retain it without the label. The first cut clipped the bottle in [51342357215](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51342357215).
* Teaching uses ghost samples and a recipe preview. The hosted handlers bind transfer and recipe switching to the exact lesson and validate the decoded recipe before applying the native teaching calls. The Forge bridge intercepts only those two publisher sends for an active lesson. Placing wheat samples produces a bread preview without consuming the seven real wheat. The JEI tests use the transfer button for an emerald block and glass, checking the resulting samples on both sides. Red sand and sand are both valid for the glass preview.
* Multi-Piston and the Shape Tool open standalone BlockUI windows without a container inventory. The XML controls use a separate scale and native input owner. The fixture opens both, clicks the piston range field, enters 5, saves, verifies the server value and returns to play.

## Reviewed evidence

| Target | Original with JEI | SIU with JEI |
| --- | --- | --- |
| NeoForge 1.21.1 | [51347070336](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51347070336) at `b0bad47c` | [51345179851](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51345179851) at `a274058c` |
| Forge 1.20.1 | [51347062887](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51347062887) at `b0bad47c` | [51345456220](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51345456220) at `52734cd8` |

Both originals recorded 18 frames. Each SIU run recorded 19 frames and passed 121 checks. Review of the original and desktop captures showed one inventory, readable names and unobstructed teaching controls. The recipe browser sits beside the lesson and leaves the complete preview and Done button visible after transfer. Forge uses the furnace category ID in JEI. The earlier smelting-ID expectation in [51343944257](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51343944257) failed even though the preview transfer succeeded.

The settlement fixture creates a colony, worker and levelled buildings with publisher APIs, then opens inventory and teaching views through the publisher’s request paths. This exercises live menus without simulating colony progression. These runs do not prove every XML page, permissions on a dedicated server, all brewing recipes, worker acquisition of a saved recipe, every scale or the complete ATM10 pack.

## Build Tool and resource providers

Both releases register the golden Build Tool as `structurize:sceptergold`. The first fixture used an item model path. [The failed desktop run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51380633757) shows the previous Shape Tool still in hand. The corrected fixture uses the registered item and opens Switch Pack from the initial builder. It types two queries in succession, checks the filtered rows, cancels back to the builder and cancels again to gameplay. The server must still own only the player inventory. The client checks that Town Talk appears in the available resource packs. Audio playback is outside that assertion.

| Target at `6610c4fc2` | Original | SIU |
| --- | --- | --- |
| NeoForge 1.21.1 | [51869300080](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869300080) | [51869307027](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869307027) |
| Forge 1.20.1 | [51869303640](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869303640) | [51869309954](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869309954) |

Each original recorded 21 frames. Each desktop recorded 22 frames and 131 passed checks. The NeoForge Nile and Forge Hive pairs show the same icon, Select control, authors, search field and category spacing at GUI scale 2. The initial NeoForge builder selects a random installed style. Its preview controls align across both runs despite different initial styles. No SIU session appeared over the world preview. These checks cover discovery and cancellation, leaving actual placement of a selected blueprint untested.

## Saving the lesson and collecting the result

The bakery rejects ordinary bread and an unrelated emerald-block recipe as new lessons. Previewing either verifies transfer only. The worker can learn to pack nine wheat into a hay bale. The fixture uses JEI to fill that recipe, confirms the building has no matching lesson, clicks the visible Done control, then resolves the bakery's saved recipe tokens through the colony recipe manager. The client and server must each report exactly one matching recipe. Seven real wheat remain untouched throughout. The first NeoForge runs with this lesson were [52093929351](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52093929351) original and [52093925763](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52093925763) SIU at `9b4e8f653`. Worker execution of the learned recipe remains outside these checks.

At `edc93ffeb` both clients also reopen the rack, grave, building and citizen after depositing seven wheat. Each must show the stock in the same cell. Withdrawing the stock returns all seven to the player, leaves the cell and cursor empty and balances against the live server. The Architect’s Cutter uses the second variant in the first group. Two brick blocks produce a gate preview with its own material data. The player takes one normally, parks it in the inventory and Shift-clicks the next. Both results must match the exact stack from the server preview, including the decoration. The material inputs, output and cursor must then be empty.

| Target | Original | SIU | Frame review |
| --- | --- | --- | --- |
| Forge 1.20.1 | [52094621528](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52094621528) | [52094617579](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52094617579) | [52097048598](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52097048598) at `0e5e0abb6` |
| NeoForge 1.21.1 | [52094613582](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52094613582) | [52094609764](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52094609764) | [52096210167](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096210167) at `3e27ffedb` |

Each desktop passed 205 checks and captured 29 frames. Each original captured 28. The comparison checks the gate controls, stock cells, equipment, brewing bottles, teaching grids and JEI previews after moving each interface to its SIU position. All 920 pixels of the citizen name matched. The Forge portrait floats a second copy of the name across the ninth cell and helmet. The covered parts of the desktop were checked against the adjacent empty cell and the unobscured helmet pattern, including both eyes.

On both loaders the Multi-Piston controls and the Hive and Nile icons, filters and Select buttons matched. On Forge the world behind the translucent description changed the blended edges of 77 Hive and nine Nile samples by one channel level. The reviewer records these counts separately, requires exact opaque text and rejects larger differences. NeoForge showed no edge differences. These comparisons cover the controls a player uses to choose a style. They do not compare every building or require identical terrain.
