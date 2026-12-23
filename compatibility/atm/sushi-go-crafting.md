# Sushi Go Crafting

## Routing

Project 452500 uses Titanium's `titanium:addon_container` and `BasicAddonScreen` for four machines. The menu ID alone cannot identify a Sushi machine. The common binding and client matcher check the concrete container and one of the four exact provider names under `com.buuz135.sushigocrafting.tile.machinery`. The matcher has no hard references to Sushi or Industrial Foregoing. Titanium's optional button mixin resolves the hosted owner only during the original widget call. Other Titanium providers keep their own routing and absent mods require no substitute classes.

| Provider | Retained design and behavior |
| --- | --- |
| `CoolerBoxTile` | Five columns and four rows of cold storage, including all well borders. |
| `FermentationBarrelTile` | Input, original fermentation indicator, arrow and output in a compact row. |
| `RiceCookerTile` | Two-by-two input, fuel well, indicator, arrow and cooked output. |
| `RollerTile` | Six recipe choices on the left, with a separate region for the bamboo mat, ingredient and weight controls, spices and craft button. |

The roller's last food choices extend down beside the publisher's player grid. Keeping the entire bottom strip would duplicate that grid. An independent interactive region keeps the six food targets usable with SIU's inventory detached. The publisher responds to the selected food by relocating the ingredient cells. SIU retains the full mat and the publisher's current slot coordinates. The cutting board handles insertion and slicing in the world.

## Hosted evidence

The isolated fixtures use `reference-sushi-<version>` and `sushi-<version>`. The original ran at `f6ad044e` and SIU at `4b29a80a`. The 1.21.1 pair uses the ATM10 pin. The other two exercise separately supported releases.

| Target | Publisher file | Original | SIU | Paired review |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge | 5638169 | [51367788101](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51367788101) | [51368467711](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51368467711) | [51369668576](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51369668576) |
| 1.21.1 NeoForge | 9341475 | [51367773805](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51367773805) | [51368459252](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51368459252) | [51369676437](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51369676437) |
| 26.1.2 NeoForge | 9342143 | [51367780344](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51367780344) | [51368451198](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51368451198) | [51369683895](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51369683895) |

All six clients opened the four machines through placed blocks. Each roller run clicked recipes 2 through 6 and then returned to recipe 1. Each click checked the selected food against the mod's food list on the client and integrated server. The three paired reviews showed the same input counts, selected tab outlines, changing ingredient silhouettes, mat and lower controls in those states. Closing the machines and reloading resources also passed.

These checks do not complete a timed recipe. For a longer play check, load a matching recipe in the roller, change weights, add spices and craft. Switch recipes with incompatible ingredients present and verify their return. Run a full fermentation and rice cooking cycle, then move partial ingredients through the cooler and reopen it after leaving the world.
