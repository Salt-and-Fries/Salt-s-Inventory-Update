# Pylons

The [profiles](../../qa/atm/pylons.py) use Forge 4.3.0 on Minecraft 1.20.1, the ATM10 pin 5.4.2 on 1.21.1 and ATM11 pin 6.0.1 on 26.1.2. Each test places an owned pylon and opens it from the world. The native and desktop routes cover Harvester, Infusion, Interdiction and Expulsion. Both NeoForge releases add Protection.

## Window and ownership

[PylonWindow](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/PylonWindow.java) retains the publisher's work and range buttons, owner and instructions where present, and all nine machine slots. The title moves to the desktop title bar. [PylonSlots](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/PylonSlots.java) handles the inventory wrappers so the player's inventory is separate. The Infusion screen has no range selector. Its own active potion effects line is preserved.

The original menu also wraps its provider. A detached session needs the actual host to distinguish another pylon placed at the same coordinates. [PylonSourceMixin](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/PylonSourceMixin.java) exposes the menu's own block position through the existing Core contract. Removing and replacing each non-Harvester block with the same block state now invalidates the old menu, closes the session and leaves the player menu valid.

## Gameplay checks

- Each work toggle and range change is checked against the actual owner's block entity and live server menu. Restoring work must retain the selected range.
- On the Harvester, one iron hoe moves into the leftmost tool slot and back using Shift-click. The player and menu counts and empty cursor are checked. After disconnecting with the window open, the same save is reloaded. A fresh right-click must show the retained owner, work and range with the hoe still in the player's inventory.
- [PylonFixture](../../functional-tests/src/main/java/org/siu/fixture/PylonFixture.java) creates a second server identity outside the owner's team. It checks permission, routes a real empty-hand use through the game mode and requires that no action be consumed and no menu open. The game mode can return Pass even when the block refuses access. The first [native](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52086274165) and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52086270154) pilots incorrectly required Fail at the game mode level. The fixture additionally requires Fail from the block and confirms unchanged owner, work, range and block identity. This covers denial while the owner has the menu open. It does not exercise a second connected client or team membership.

| Target at `ba050f895` | Native | Desktop | Checks / frames |
| --- | --- | --- | --- |
| 1.21.1 | [52087060720](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52087060720) | [52087064016](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52087064016) | 127 / 18 |
| 26.1.2 | [52087067452](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52087067452) | [52087070719](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52087070719) | 127 / 18 |

The desktop-only saved Harvester view tests persistence. The paired views cover each initial screen, the disabled state, each changed area and the loaded Harvester. In the loaded native view the old range button can still have a white focus border. The desktop moves focus to the inventory action.

The [initial 26.1.2 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088162946) passed. The [1.21.1 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088165930) found 1,148 different pixels on each Harvester screen. Only the original displayed the red instruction to place an inventory above the pylon. The publisher snapshots work status when opening the menu. The first work tick depends on the block position and world time. The updated sequence waits for the actual server block to report `MISSING_INVENTORY` and requires the same value in the menu before editing. The same checks passed on both pack releases at `1027a7305`, with 129 checks and 18 captures on each desktop.

| Target | Original | SIU | SIU checks / frames | Comparison |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge | [52088719491](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088719491) | [52088935316](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088935316) | 108 / 15 | [52089887529](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089887529) |
| 1.21.1 NeoForge | [52088709657](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088709657) | [52088706511](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088706511) | 129 / 18 | [52089585426](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089585426) |
| 26.1.2 NeoForge | [52088716488](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088716488) | [52088713067](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088713067) | 129 / 18 | [52089581722](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089581722) |

The Forge original used `1027a7305` and the desktop used `4c192a8bd`. The Forge review at `815679633` and pack reviews at `e8c5c1b13` found no changed pixels in the 28,512-pixel body or in the corresponding title, work and applicable range text masks. This includes the missing-inventory warning and the iron hoe in the Harvester.
