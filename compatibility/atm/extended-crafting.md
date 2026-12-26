# Extended Crafting

The [hosted profile](../../qa/atm/extcraft.py) opens fifteen publisher menus on an integrated server. The reference client runs the mod without SIU. Both clients use the same [recipe fixture](../../functional-tests/src/main/java/org/siu/fixture/ExtendedCraftingCase.java), Cucumber and Crafting Tweaks. The standalone configuration preserves the publisher’s recipes. Pack scripts may replace them.

| Target | Extended Crafting | Cucumber | Original | SIU |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge | 6.0.10 | 7.0.16 | [1ec465005](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940829867) | [1ec465005](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940826480) |
| 1.21.1 NeoForge | 7.0.9 | 8.0.16 | [1ec465005](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940816351) | [1ec465005](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940812680) |
| 26.1.2 NeoForge | 8.0.3 | 9.0.8 | [1ec465005](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940823169) | [1ec465005](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940819823) |

Each original recorded 22 captures. Each desktop recorded 288 passing steps and assertions with 31 captures. Each desktop case checks menu identity, slot count, desktop session, separate inventory and closure.

## Windows and interaction

[ExtendedCraftingWindows](../extended-crafting/src/main/java/com/salts_inventory_update/compat/nativewindows/ExtendedCraftingWindows.java) keeps the artwork and slot positions of the four manual and four automatic tables, the Ender and Flux Crafter pairs, the Crafting Core, Quantum Compressor and Flux Alternator. The three memory buttons keep the row beside the original caption. The SIU title replaces that caption. The narrow 5×5 Crafting Tweaks controls have their own crop at the left edge. The Alternator’s lone gauge is centered in the minimum window width. [ExtendedCraftingMenus](../extended-crafting/src/main/java/com/salts_inventory_update/compat/nativewindows/ExtendedCraftingMenus.java) checks the action, menu, visibility, block position and recipe index before forwarding the player’s request to the server machine.

* The desktop probes craft four planks from one log, toggle the Basic Auto Table, then save, select and clear its second memory. All eight tables exercise [balance, rotate and clear](crafting-tweaks.md) against server inventories.
* The Elite Table and Ultimate Auto Table each take a 7×4 Crystaltine recipe against the lower-right corner. The probe supplies 28 ingredients through the menu. A wrong row stride would leave the corner empty or prevent the preview. On the 1.21.1 Elite pair, both grids show three empty rows, two Nether Stars on the center line, the three-button column above the arrow and four ingots in the result well. The player takes these ingots directly. The Ultimate player pauses the table, which receives 250,000 FE, checks its preview and empty output, then resumes it. Processing must consume energy and advance progress. The 26.1.2 pair shows the same bottom four rows and four-ingot preview with the collection slot below. SIU preserves the charge bar on the left and keeps Crafting Tweaks above the preview.
* The Quantum Compressor’s limit button allows storage of seven diamonds without a catalyst. Both 1.20.1 frames show empty wells after storage, so the check also reads the machine’s stored count. Clicking Eject returns all seven to the right-hand output and clears the internal balance.
* Both clients Shift-click each completed result and compare the exact inventory increase, empty input and output slots, and empty cursor with the server. These cases exercise working tables and material recovery. They do not simulate every catalyst, energy network, Ender or Flux recipe.
