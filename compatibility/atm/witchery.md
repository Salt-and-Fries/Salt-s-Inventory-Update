# Witchery workstations and inventory

[WitcheryMachines](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/WitcheryMachines.java) keeps the opening position and the original menus. The wheel registers as `spinning_wheel_menu` on Fabric and `spinning_wheel` on NeoForge. The oven also places jar, fuel and output in a different menu order on Fabric. The tests identify the underlying container slot so each input reaches the intended well. These slots have distinct purposes and cannot be sorted as a chest.

[WitcheryWindow](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/WitcheryWindow.java) centers the original working area below a single title. The oven keeps 108 × 58 pixels starting at (34, 14), down to the lower jar well. The wheel keeps 92 × 55 from (42, 14) and the distillery keeps 125 × 56 from (25, 15). The original arrows, flame, enlarged result cell and jar positions stay aligned with native input. The altar is a live, zero-slot power display. It stays in the publisher’s screen and must return to the player without leaving a desktop session behind.

## Packaged evidence

All six gameplay runs used `9415e5f1750423e17da5b5cc9912ea1e61135662`. Each desktop report contains 73 passing checks, 11 captures and zero failures. The comparisons pair frames by state. Timing of the flame, randomized byproducts and pointer hover can differ across worlds.

| Game | Witchery | Original | SIU | Side by side |
| --- | --- | --- | --- | --- |
| Fabric 1.21.1 | 0.3.7 with Trinkets | [Original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870170743) | [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870174208) | [Comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870931280) |
| NeoForge 1.21.1 | 0.5.43 | [Original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870177487) | [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870180751) | [Comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870937271) |
| NeoForge 26.1.2 | 0.6.5 | [Original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870164091) | [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870167544) | [Comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870934277) |

The [coven profile](../../qa/atm/witchery.py) opens each block in a world. It loads a birch sapling, a jar and coal, waits for burning and wood ash, then Shift-clicks the result and checks the server balance. It inserts a Dream Weaver in the wheel and a jar in the distillery, checks both ends of the session, closes each screen and reloads resources. The comparison shows a full lower jar well, centered arrows and unobstructed machine cells above the separate player inventory. The altar keeps its red and black display and power text. The wheel and distillery have insertion coverage only. Complete processing with a powered altar, alternate languages and dedicated multiplayer still need coverage.

The separate NeoForge inventory profiles cover the lock, rejected moves, unlock and server balance, creative navigation and the colored tab and group labels. See 1.21.1 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51203474174) and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206725901) and 26.1.2 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51203480075) and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206731516). The workstation evidence does not cover trading or optional banners.
