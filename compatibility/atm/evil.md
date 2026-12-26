# EvilCraft

## Installation and ownership

[The EvilCraft profiles](../../qa/atm/evil.py) load EvilCraft and Cyclops Core without Integrated Dynamics. [Version pins](../../qa/atm/cyclops.py) use the ATM10 8.8 and ATM11 1.0.0 files on 1.21.1 and 26.1.2. Each route opens through a block or item interaction. [EvilMenus](../cyclops/src/main/java/com/salts_inventory_update/compat/cyclops/EvilMenus.java) registers six machines and three item menus. The four Exalted Crafter variants share one menu. [The item source](../cyclops/src/main/java/com/salts_inventory_update/compat/cyclops/mixin/EvilOwnerMixin.java) comes from the publisher’s active container. The desktop checks that the client and server lock the held item while it is open.

## Layout and interactions

[The layouts](../cyclops/src/main/java/com/salts_inventory_update/compat/cyclops/EvilClient.java) account for the publisher’s initialization offset. The Blood Infuser, Spirit Reanimator, Sanguinary Environmental Accumulator, Spirit Furnace and Colossal Blood Chest keep their four upgrade sockets on the left. The Blood Chest has no such rail. The machine region retains the blood gauge, input and result. Both chest screens leave the player’s equipment and inventory to the desktop. In the 26.1.2 Colossal Blood Chest comparison the four upgrade cells, gauge ticks and nine by five grid are all visible. [The fixture](../../functional-tests/src/main/java/org/siu/fixture/EvilFixture.java) places a hollow casing around the Spirit Furnace and Colossal Blood Chest before opening each controller.

The 1.21.1 Wooden Exalted Crafter keeps its inner three rows beneath the crafting grid, result, Clear, Balance and return controls. Those rows belong to the item. The lower three inventory rows and hotbar in the original screen belong to the player. The Primed Pendant has its own smaller plate. Origins of Darkness keeps the full parchment, including the page corners. Next and Previous exercise the book controls and check the rendered page and contents after returning.

The expanded probe installs a first-tier Promise, checks that the second socket unlocks, empties a blood bucket and runs the published dark power gem recipe. A working frame requires actual progress. The completed frame requires a gem and a decrease from 1,000 to 750 mB. The server checks the tank, consumed gem, empty machine slots, returned bucket, result and removed Promise. The crafting sequence uses an oak log, splits its four planks between two cells, balances them and checks that Clear transfers the entire stack to internal storage.

### Two version differences

* In the [original 1.21.1 window](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902117656) and [initial desktop run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902113769), the work arrow and top Promise agree. The desktop glass above the fluid appears white. These releases draw the translucent gauge texture themselves, overwriting the opacity of the plate underneath in the off-screen framebuffer. The [legacy glass hook](../cyclops/src/classic/java/com/salts_inventory_update/compat/cyclops/mixin/EvilGaugeGlassMixin.java) uses the [same alpha handling](../cyclops/src/classic/java/com/salts_inventory_update/compat/cyclops/GaugeGlass.java) as the Cyclops Core gauge. It changes only the overlay of a hosted menu. The framebuffer check samples the rose-colored glass and its dark scale marks during an active recipe.
* The 1.20.1 and 1.21.1 `EmptyFluidContainerInTankTickAction` keeps an empty bucket in slot zero when processing one full bucket. The later ItemAccess implementation spawns a changed container at the machine and clears the slot. Waiting for a bucket there failed on 26.3 [without SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902126907) and [with SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902121900). The check now follows the publisher’s behavior for each version and accounts for one bucket across the player inventory and nearby drops.

## Hosted evidence

Links identify the tested revision. Passing and frame counts refer to the desktop and include setup and teardown. Empty cells have no linked run.

| Minecraft | Loader | EvilCraft | Cyclops Core | Original | Desktop | Passing | Frames |
| --- | --- | --- | --- | --- | --- | ---: | ---: |
| 1.20.1 | Forge | 1.3.7 | 1.22.5 | [85d5a71fb](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51308449866) | [9cb85d156](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51318656771) | 162 | 19 |
| 1.21.1 | NeoForge | 1.2.103 | 1.30.4 | [da23acd34](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902117656) | [da23acd34](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902113769) | 186 | 25 |
| 1.21.11 | NeoForge | 1.2.62 | 1.25.5 |  |  |  |  |
| 26.1.2 | NeoForge | 1.2.114 | 1.31.8 | [c224c0802](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903112501) | [c224c0802](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903109276) | 184 | 25 |
| 26.2 | NeoForge | 1.2.98-1108 | 1.30.0-1143 |  |  |  |  |
| 26.3 | NeoForge | 1.2.98-1243 | 1.30.0-1260 | [c224c0802](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903105771) |  |  |  |

The 19-frame runs cover empty machines, item locks, a return toggle and a complete crafting operation. The 1.21.1 expanded run on `da23acd34` also shows all four planks in the last internal slot after Clear, with the gem and empty bucket in the detached inventory. The 26.1.2 pair on `c224c0802` shows the empty slot and the ejected bucket at the lower left of the world in both views. The original and desktop glass retain their tint, scale and thin red fluid level. These builds precede the legacy gauge correction and automated glass check. A single working recipe does not establish every processing state, multiplayer concurrency or the effects of custom pack recipes.
