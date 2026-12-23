# Trash Cans and Wireless Chargers

The [disposal fixture](../../qa/atm/disposal.py) pairs these SuperMartijn642 Core Lib consumers to compare a container route with a menu-free route. It opens each block in the world. [Pins](../../qa/atm/disposal.json) distinguish ATM10's Wireless Chargers 1.0.9a from the newer charger release.

## Containers

[TrashCanWindow](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/TrashCanWindow.java) retains the publisher's disposal wells, filters, mode icons and energy row. It removes the native title and player inventory. When the item history has content and pickup is enabled, the original retractable six-cell panel attaches outside the right edge. Check the arrow and the revealed stack after deleting an item, including at a screen edge.

| Variant | Total slots | Sample slots | Interaction |
|---|---:|---|---|
| Item | 52 | 1–9 | Toggle allowlist, copy an emerald without taking it, delete by click, expand history and Shift-click to recover |
| Liquid | 46 | 1–9 | Toggle allowlist, copy a water bucket, restore the carried bucket and clear the sample |
| Energy | 37 | None | Toggle limit, increment to 11,000 and decrement to 10,000 FE/t |
| Ultimate | 63 | 3–11 item, 12–20 fluid | Exercise both filters and the limit, then target this machine with SIU focus, Shift-click a real stack into it and recover the stack by click |

The [menu adapter](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/TrashCanMenus.java) marks only the sample rows virtual. Normal transfers use the mod's real menu. No trash wells, batteries, filters or history entries are sortable. The server's hidden history slots only become active if the original slot permits pickup, so the client widget cannot override the recovery option. Control packets are restricted to the relevant variant and the active block. The original block handles all filter and energy mutations.

The first Ultimate scenario placed focus on the inventory. The observed move to the hotbar was correct for that destination. The revised probe explicitly selects the can before Shift-clicking, then verifies recovery, the seven-emerald total and an empty cursor.

## Standalone chargers

Basic and Advanced Block and Player Chargers use a 66 × 72 Core Lib widget with no menu. Leave it in the publisher's ownership. Open all four, turn on area highlighting, cycle redstone and confirm both values on the server. Closing must return to the normal inventory menu with an empty cursor and no SIU session. The review found the indicator, toggle and redstone button in the same positions on both original and compatibility launches.

## Hosted evidence

| Target | Original | SIU without JEI | Paired captures |
|---|---|---|---|
| 1.21.1 NeoForge | [35635fbd](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51342970111) | [a9522091](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51344628964) | [a44a5e51](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51345920529) |
| 26.1.2 NeoForge | [2b7c058e](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51341586625) | [a9522091](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51344637031) | [a44a5e51](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51345926807) |

| Target | Original | SIU | Paired captures |
|---|---|---|---|
| 1.21.1 NeoForge with JEI | [34087d9d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51349525819) | [7cf4eb73](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348035315) | [afe0317e](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51350615534) |
| 26.1.2 NeoForge with JEI | [34087d9d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51349531468) | [7cf4eb73](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348041413) | [afe0317e](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51350621756) |
| 1.21.1 Fabric | [b295b146](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51350918774) | [34087d9d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51349539567) | Individual captures |
| 26.1.2 Fabric | [b295b146](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51350926128) | [34087d9d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51349553472) | Individual captures |

With JEI enabled in the NeoForge fixtures, open Ultimate and try a crafting table in the first item filter and a lava bucket in the first liquid filter. Cancel a drag, then complete it. Check the sample against the server, hover over it and clear it without taking a real stack. Compare `bin-jei-item-applied` and `bin-jei-lava-applied` to the empty filter rows. The paired captures retain the publisher's filter labels and energy controls with only the desktop title above the panel.

The same isolated profile passed on Forge 1.20.1 [5e96c1f0](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51346062535) and NeoForge 1.21.11 [5e96c1f0](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51346069103), 26.2 [5e96c1f0](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51346075466) and 26.3 [5e96c1f0](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51346082350). These checks use integrated servers and normal recovery settings. They do not measure long-term energy throughput or exercise every possible third-party battery or gas handler.
