# Flux Networks

`fluxnetworks:flux_menu` has no slots. Its opening data identifies the device or configurator, and Flux Networks exchanges the screen while retaining that same provider menu. Keep this ID on the native path in `NativeOnlyMenus`. Replacing the menu on each tab would sever its live server viewer, and adding a player inventory would change the original layout.

| Target and file | Original | SIU | Paired captures |
| --- | --- | --- | --- |
| 1.20.1 Forge 47.4.0, 7.2.1.15 (5234697) | [646c40de](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51359656333) | [2ba8df3c](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51361543197) | [8c7b07c0](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51363022015) |
| 1.21.1 NeoForge 21.1.268, ATM10 8.0.0 (6089446) | [646c40de](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51359649187) | [2ba8df3c](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51361551105) | [8c7b07c0](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51363011587) |

The `fluxgrid` profiles in `qa/atm/fluxgrid.py` reproduce eight openings. Use the Plug, Point, Basic, Herculean and Gargantuan Storage, and Controller with an empty hand. Use the Flux Configurator against a non-device block and the Admin Configurator in air. Both handheld routes open the administration screen but retain their respective provider.

Each SIU run recorded 70 passes and 18 frames. The probe toggles controller Power Surge on and off, checks the device on the logical server after each change and visits Selection, Wireless, Connections, Statistics, Members, Settings, Create and Home using the original tabs. The menu owner stays unchanged, there is no duplicate desktop session and closing releases the provider. In the paired home screens the tab strip, information and toggles match. On 1.21.1 the long default Gargantuan Storage name runs past the end of its edit field in both originals and SIU. The native host preserves that upstream behavior.

These checks cover the unconnected dashboards and local owner. They do not exercise real power transfer, administrative mutations, cross-player permission changes or a populated network.
