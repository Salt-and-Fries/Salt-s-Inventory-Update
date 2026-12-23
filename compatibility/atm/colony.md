# The colony builder suite

## Scope

The two hosted profiles load the five UI projects together with JEI. [The pins](../../qa/atm/colony.py) come from ATM10 8.8 for NeoForge 1.21.1 and separate publisher releases for Forge 1.20.1. Both use a local integrated server on GitHub Actions. The Forge client uses development mappings, so packaged production mappings still need independent confirmation.

| Project | ATM10 file | Forge file | Integration |
| --- | --- | --- | --- |
| MineColonies | 10369528 | 10457983 | Seven server menus and original BlockUI navigation |
| Domum Ornamentum | 9394376 | 7585567 | Architect’s Cutter, independently gated |
| Multi-Piston | 7097877 | 5204918 | Original BlockUI settings and save action |
| Structurize | 9680037 | 10458658 | Original Shape Tool |
| BlockUI | 9137005 | 7541343 | Keeps XML layout, native scale, input and close handling |
| TownTalk | 5653504 | 5355511 | Sound resources only, excluded from the UI profiles |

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
