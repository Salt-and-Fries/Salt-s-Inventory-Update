# Extreme Reactors and ZeroCore

The `reactors` profiles build actual multiblocks, wait for assembly and use each port or controller on its structure. They cover 19 block openings across 18 menu types. The Reprocessor output port and waste injector share a menu and have opposite transfer directions.

| Target | ZeroCore / Extreme Reactors | Original | SIU | Paired review |
| --- | --- | --- | --- | --- |
| Forge 1.20.1, 47.4.0 | 2.1.48 / 2.0.97 | [22c256bf](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51358762608) | [264f6d2d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51365359615) | [afa51260](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51366961205) |
| NeoForge 1.21.1, 21.1.268 | ATM10 2.4.21 / 2.4.28 | [22c256bf](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51358753944) | [264f6d2d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51365350679) | [afa51260](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51366967533) |

## Window ownership

* `NativeOnlyMenus` leaves 12 dashboards with ZeroCore. They have no inventory. These are the five machine controllers, reactor and turbine redstone and fluid ports, reactor fluid access and control rod, and the Energizer power port. The probe starts and stops the reactor and checks server state, and verifies that closing the other panels releases the original menu.
* `compatibility/reactors` hosts the reactor solid access port, three FE charging ports, Fluidizer solid injector and Reprocessor access menu. ZeroCore wraps even the player slots in a combined handler. Identifying the owner by slot container would expose a second inventory or lose machine slots. `ExtremeMenus` maps the real slot groups and retains native quick transfer. `ExtremeWindows` keeps the directional arrows, ejection controls, status light and guide buttons with their original hit areas. Its geometry excludes temporary slot coordinates in the title strip while ZeroCore lays out the controls.
* The server checks the open session and the assembled machine before dispatching an offered control. The wire action contains a whitelisted control index and discard flag. The original part supplies the command and position. The two loader generations have different command dispatcher signatures. In particular the Forge dispatcher expects the originating side. The NeoForge readiness and container data hooks address the live hosted port even when vanilla has returned to the player's inventory.

## Evidence and scope

Each SIU run recorded 233 passes and 24 captures. Toggle the solid access port to output and back, check direction on both sides, try invalid inventory items, then deposit Cyanite in the waste injector and shift it back. Confirm that no invalid placement or close consumes the cursor. Paired capture checks included the NeoForge Fluidizer, reactor access and charging screens and the Forge Reprocessor and turbine charging screens. Native slotless panels retained full size. Inventory windows show only their port controls and wells.

The focused fixtures do not exercise a loaded FE battery, sustained reactor production, deliberately destructive dump operations or competing networked players. `qa/atm/reactors.py` lists the exact IDs and screen names for manual rechecks.
