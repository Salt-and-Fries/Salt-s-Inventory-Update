# Generator Galore

[GaloreMenus](../galore/src/main/java/com/salts_inventory_update/compat/nativewindows/GaloreMenus.java) resolves the generator types after registration on both sides. Each match requires the mod's namespace, a `_generator` suffix and a block of the same name. Their constructors receive the block position. The 8× and 64× blocks use their base generator's menu. Looking for a distinct menu for each multiplier misses this relationship.

[GaloreWindow](../galore/src/main/java/com/salts_inventory_update/compat/nativewindows/GaloreWindow.java) leaves rate, tank, flame, fuel, energy and charging slot in a single native coordinate system. The four combinations of tank and charging slot fit the 164 × 57 area starting at (6, 15). The [first paired inspection](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869771354) showed that the battery cap was missing. Its four by two pixels start at (140, 13) in the native caption band. They now sit in a separate crop directly over the gauge, so the title still appears only once. All three hosted iron-generator captures contain the expected six dark outline pixels in that sample. The burning frame shows the flame and remaining stack adjacent to the detached inventory.

## Packaged checks

[Generator profiles](../../qa/atm/galore.py) open fifteen real generators per target. They include copper, iron, gold, diamond, emerald, obsidian, netherite, culinary, enchantment, ender, halitosis, honey, magmatic, netherstar and potion. Copper, iron and gold have only one machine slot on 1.20.1. The NeoForge runs also probe the iron 8× and magmatic 64× variants and check their base menu IDs.

| Target | Mod | Original | SIU | Passing steps and assertions | Frames |
| --- | --- | --- | --- | ---: | ---: |
| 1.20.1 Forge | 1.2.5 | [2e3852ba2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51378278473) | [d58f5a07b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870312404) | 141 | 18 |
| 1.21.1 NeoForge | 1.7.0 | [2e3852ba2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51378286294) | [d58f5a07b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870304973) | 157 | 20 |
| 26.1.2 NeoForge | 1.8.0 | [2e3852ba2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51378294428) | [d58f5a07b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870308682) | 157 | 20 |

The iron generator accepts four coal from the player inventory. The probe waits for combustion, Shift-clicks the remaining three coal and verifies the server balance, live burn and empty cursor. These focused runs use the integrated server. The initial visual checks cover empty liquid tanks and charging wells.

### Active lava fuel

On `88095c978`, [1.20.1 Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876497057) passed 154 steps and assertions with 19 frames. [1.21.1 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876500406) and [26.1.2 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876503910) each passed 170 steps and assertions with 21 frames. The player empties a lava bucket into the magmatic generator and opens it with an empty hand. Both sides must report remaining lava and generated energy. The empty bucket cannot enter the battery slot. The 26.1.2 frame shows lava against the lower gauge marks, the rate between gauges and the empty charging well.

### Charging a battery

On `610013965`, the hosted clients also loaded Powah 5.0.11 on [1.20.1 Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880160211), 6.2.10 on [1.21.1 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880163462) and 7.0.4-alpha on [26.1.2 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880166541). The Forge run passed 160 stages and assertions with 20 captures. Both NeoForge runs passed 176 with 22 captures each. The player picks up a starter battery verified at zero energy, places it in the charging well and Shift-clicks it back after the client reports positive energy. The integrated server checks that exactly one battery contains energy, the returned bucket is still present, and the well and cursor are empty.

Both NeoForge `gg-charging` frames show lava, 40.0 FE/t between the gauges, the cap over the energy gauge, a battery with its charge bar inside the well and a single bucket in the separate inventory. The older Powah versions log a missing `minecraft:block` model parent on the separate starter energy cell. Its upstream `energy_cell.json` uses `block`, changed to `block/block` in 7.0.4-alpha. The starter battery renders normally. Third-party generator definitions and a dedicated server remain outside this sample.
