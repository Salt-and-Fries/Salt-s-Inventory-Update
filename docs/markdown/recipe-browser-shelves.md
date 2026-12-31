# Recipe browser shelves

Install matching Salt's Inventory Update and Salt's Inventory Compatibility jars for the same Minecraft version and loader. Pick a browser and install its required dependencies. If you use the controller workspace, update Salt's Inventory Controlify alongside Core and install the matching upstream Controlify. Replace older copies of the SIU jars.

## Versions targeted by Compatibility

| Minecraft | Loaders | [JEI](https://modrinth.com/mod/jei/versions) | [REI](https://modrinth.com/mod/rei/versions) | [EMI](https://modrinth.com/mod/emi/versions) |
| --- | --- | --- | --- | --- |
| 1.20.1 | Fabric, Forge | 15.74.0.227 | 12.1.785 | 1.1.24 |
| 1.21.1 | Fabric, NeoForge | 19.69.0.457 | 16.0.799 | 1.1.24 |
| 1.21.11 | Fabric, NeoForge | 27.53.0.109 | 21.11.816 | No upstream release |
| 26.1.2 | Fabric, NeoForge | 29.47.0.111 | 26.1.819 | No upstream release |
| 26.2 | Fabric, NeoForge | 30.47.0.239 | 26.2.820 | No upstream release |
| 26.3 | Fabric, NeoForge | 31.16.0.87 | 26.3.824 | No upstream release |

The browser versions above identify the native controls targeted by this port. Other releases may change those controls. You only need a single browser. Core also works without a browser.

For REI on 26.3 Fabric, the matching development dependencies are Architectury 22.0.5 and Cloth Config 26.3.159. If you use a newer Architectury release, check its Fabric API requirement. Architectury 22.1.9 requires Fabric API 0.164.0 or newer.

## Using the desktop

- Use the edge tabs to fold either side independently. Drag the inner strip to change its width. SIU remembers the layout per browser and world. Enabling Global Pins shares it across worlds.
- On **1.21.1**, closing the last window returns you to gameplay. Opening another window restores the shelves with each side open or folded as you left it. Recipe and Uses windows count as windows. SIU leaves **H** free on this version. Other versions still support the recipe browser key (default **H**).
- A shelf covers any overlapping window. Fold it to reach the controls underneath. Moving the window does not move the shelves.
- Type in the search field at the bottom right. The grid, paging controls, favorites or bookmarks, settings and recipe actions follow the selected browser. An empty favorites panel can look different from an empty item list.
- Left-click an entry for recipes or right-click for uses. The compact window is movable. Use the browser's own categories, workstations, page buttons and recipe actions. Transfer availability depends on the recipe, available items and active crafting menu.
- To replace the tabs, drag strips and grips, see the [resource pack guide](../../artwork/README.md#recipe-shelf-controls). The same 21 PNGs work on all six versions.

## Maintaining the port

Core owns the screen edges, placement, pointer capture and persistence. Compatibility owns browser-specific controls and calls into the installed provider. Controller navigation uses screen coordinates for shelves and window coordinates for recipe slots. Keep those coordinate spaces separate when changing workspace scaling. The 26.x targets share the extraction-based shelf implementation. Earlier targets use their corresponding graphics APIs.

Use the [hosted shelf profiles](../../qa/README.md) for the affected browser and loader. Compare the expanded, folded, resized and recipe frames with the matching original browser. Check that a covered window cannot take the shelf's clicks and that folding exposes it again. Verify search input, tooltips and recipe navigation after resizing.
