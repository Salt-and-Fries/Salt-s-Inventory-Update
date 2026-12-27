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

## Paid recipes and live controls

The extended probes use the original block outlines, including the low Roller, and inspect both the player inventory and the actual machine through the integrated server. Each legacy desktop run at `a07b3d637` passed 159 checks with 33 frames. Originals at `34b5da480` and paired reviews at `071a0ab51` use the same publisher files.

| Release | Original | SIU | Side by side |
| --- | --- | --- | --- |
| Forge 1.20.1 | [52086924733](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52086924733) | [52086462488](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52086462488) | [52087674940](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52087674940) |
| NeoForge 1.21.1 | [52086928262](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52086928262) | [52086458740](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52086458740) | [52087678708](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52087678708) |

* The Cooler refuses stone in the last cell, combines two cooked rice portions of 20 and 30 units and returns the combined 50 to the player.
* A full water bucket gives one empty bucket. The Fermentation Barrel rejects draining through its fill-only gauge, consumes one bean and 250 mB, and releases one randomized sauce portion. The second bucket raises the tank to 1,750 mB. The third stays full with the two empties accounted for.
* The Rice Cooker consumes two diagonally placed ingredients, one charcoal and 1,000 mB of water. The player retrieves 100 units of cooked rice.
* Changing Maki to Onigiri returns the incompatible salmon. Both mouse buttons change the nori weight. Closing and opening the Roller preserves selection, weight, ingredients and spice. One click produces one Onigiri, counting inventory and dropped items together. The nori, rice and soy balances change from 3, 50 and 20 to 1, 44 and 19.

The legacy Titanium sprite blit blended water over an opaque panel, then lowered the captured alpha so the world showed through a second time. Original comparisons [52086281523](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52086281523) and [52085892711](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085892711) measured maximum mean channel differences of 53 and 54 in the same 22 × 12 water region. Preserving the existing panel alpha for that blit reduced both to 1. Each static comparison found zero changed pixels across the Cooler cells, barrel input, arrow and output, cooker body, bamboo mat and six tab interiors. The paired views show the inventory detached below the machine, with the selected food edge and lower craft controls intact.

## 26.1.2 beta behavior

This optional port pairs Sushi 0.6.7, file 9342143, with Titanium 4.0.19, file 10306885. It is separate from the ATM11 default mod list. The native tank simulates an exchange using an item access that cannot replace a bucket with another item. The server already accepts cursor replacements. During a hosted click or tooltip, Compatibility simulates one bucket against an isolated replaceable slot and leaves actual transfers to the publisher's packet. In the original client, the probe requires a rejected click on both sides before closing the screen and using that exact bucket on the block.

Both [52085515550](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085515550) and [52085511279](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085511279) reached fermentation and found an unconsumed bean. In the unmodified game, [52086921037](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52086921037) then confirmed all three accounting errors after closing and reopening each machine. Two fermentation cycles used 500 mB but left both beans and discarded the second sauce yield. Two charcoal stayed in the cooker after cooking. The Roller produced one Onigiri with all three input amounts unchanged. The original `-unpaid` captures and server assertions document these failures. Titanium's inventory returns an item snapshot. These Sushi methods modified that snapshot without writing the new value back.

### Server scope and opt-out

With Compatibility installed on the server, the exact Sushi 0.6.7 and Titanium 4.0.19 pair on 26.1.2 now writes the publisher's changed snapshots back to their original slots. The barrel and cooker run on server ticks, even without a player looking at them. The Roller accounts for both ingredients and spices on the server when crafting. These changes apply to the machines themselves, including use through ordinary menus. They leave recipes, timing, transfer automation and the shared Titanium inventory implementation untouched. The server JVM flag `-Dsalts_inventory_compat.disableSushiAccounting=true` restores the original accounting on restart. The separate client-side bucket preview continues to work.

At `ee7bf3d29`, [52087938767](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52087938767) passed 180 checks with 37 frames. Two successive cycles removed exactly two beans and 500 mB while accumulating both independent sauce yields. The cooker retained one of two charcoal. Crafting removed two nori, six rice and one soy unit. Closing and reopening all three machines confirmed the changed balances on both sides. With the opt-out, [52087942949](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52087942949) passed 182 checks with 37 frames by explicitly requiring the three original discrepancies to persist. That case demonstrates the opt-out and cannot certify correct accounting.

The comparison [52088703085](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088703085) found zero changed pixels across the measured static regions, including both Roller states, and a mean water color difference of zero. Compare `sushi-roller-reloaded-unpaid` with `sushi-roller-reloaded` to see the original three nori become one after a paid craft. The title, bamboo mat, selected tab and weight indicators remain in place.

A dedicated server and save reload across separate launches remain outside these focused probes.
