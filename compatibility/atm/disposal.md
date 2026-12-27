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
| 1.20.1 Forge | [334dd1f1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51379305546) | [5e96c1f0](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51346062535) | Individual captures |
| 1.20.1 Fabric | [ca11f1a8](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51379150479) | [d9d9e573](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51377279073) | Individual captures |
| 1.21.11 NeoForge | [334dd1f1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51379314181) | [5e96c1f0](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51346069103) | Individual captures |
| 1.21.11 Fabric | [ca11f1a8](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51379157707) | [d9d9e573](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51377288376) | Individual captures |
| 26.2 NeoForge | [334dd1f1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51379323184) | [5e96c1f0](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51346075466) | Individual captures |
| 26.2 Fabric | [f2386fbe](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51378682891) | [f2386fbe](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51378645814) | Individual captures |
| 26.3 NeoForge | [334dd1f1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51379332435) | [5e96c1f0](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51346082350) | Individual captures |
| 26.3 Fabric | [ca11f1a8](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51379166051) | [f6ad044e](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51367726900) | Individual captures |

With JEI enabled in the NeoForge fixtures, open Ultimate and try a crafting table in the first item filter and a lava bucket in the first liquid filter. Cancel a drag, then complete it. Check the sample against the server, hover over it and clear it without taking a real stack. Compare `bin-jei-item-applied` and `bin-jei-lava-applied` to the empty filter rows. The paired captures retain the publisher's filter labels and energy controls with only the desktop title above the panel.

Compare `charger-advanced-player` in the 1.20.1 Forge pair. Both keep the vertical charge indicator at the left of the centered panel and the red X above the redstone button at right. Compare `bin-ultimate` in the 26.3 Fabric original with `bin-ultimate-history` on the desktop. The three top wells, two nine-cell rows and energy arrows keep their spacing. Opening the right-hand history leaves both the return arrow and the stack of seven emeralds in view.

The eight additional Forge, NeoForge and Fabric desktop runs for 1.20.1, 1.21.11, 26.2 and 26.3 each recorded 151 passing stages and assertions, 32 frames and zero failures. The reports include the server check for Ultimate item conservation. These versions use the base fixture without JEI. The checks use integrated servers and normal recovery settings. They do not measure long-term energy throughput or exercise every possible third-party battery or gas handler.

## Protecting the recovery history

A partly filled history stack looks like a potential source or
destination for automatic crafting transfers. Returning ingredients
there can delete stock and withdrawing from history can change the
player's recovery choices. The item and ultimate bin menus now mark
themselves as manual storage. Both sides exclude them from automatic
storage and recipe transfers. Direct clicks, intentional quick moves
and the publisher's recovery controls remain available.

At `593073be2`, 1.20.1 Fabric [52034432079](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034432079) (155 checks, 32 frames)
and 26.1.2 NeoForge [52034428799](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034428799) (179 checks, 36 frames) both passed
`bin-item-history-protected` and `bin-ultimate-history-protected` with
nonempty history. They also passed both final item conservation checks.
