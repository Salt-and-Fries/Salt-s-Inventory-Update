# Eternal Starlight on Minecraft 1.21.1

The ATM10 NeoForge release is [9932331](https://www.curseforge.com/minecraft/mc-mods/eternal-starlight/files/9932331). The separate Fabric release is [9932328](https://www.curseforge.com/minecraft/mc-mods/eternal-starlight/files/9932328). Both use 0.9.2-hotfix. Each publishes three container screen classes and three standalone screen classes. The Gatekeeper can also open Minecraft's merchant menu.

## Machines and storage

The three [window definitions](../versions/1.21.1/common/src/main/resources/salts_inventory_compat/native-windows/project-everything.json) preserve the publisher's machine artwork and put the player inventory in a separate window. Real block use and server-side pickup and return checks cover 93 projected slots across the five tested blocks.

| Block | Owned slots | Player actions and server observations |
| --- | --- | --- |
| Golem Steel Crate | 36 | Recount while open and check release after close. Exchange seven raw iron with the first slot. |
| Crystalborn Catalyst | 15 | Shift-click three red crystal shards into a powered catalyst. Observe a positive charge with shards remaining, then discharge and an empty fuel slot. |
| Alloy Furnace | 14 | Use two raw iron input slots and saltpeter powder. Shift-click blue ice and coal. Observe the work arrow, heat, cooling and fuel. Collect three ingots from the large result well. |
| Waxed and Oxidized Alloy Furnaces | 14 each | Check the same projection and exchange in both block variants. The recipe run uses the unmodified furnace. |

Earlier pickup and return evidence includes NeoForge [51221008436](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51221008436) with [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51221003696) and Fabric [51902714210](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902714210) with [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902720052). Pickup and return did not exercise destination priority.

### Shift-click routing

In [the initial catalyst run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076014716), the active transfer target was the player inventory. SIU moved the shards to the hotbar as requested. The revised probe uses the actual window focus control before Shift-clicking. After that correction the catalyst worked, but both [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076891947) and [Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076895426) exposed a distinct routing fault. Coal went into ingredient slot 3, leaving the furnace idle. Compare `failure-starlight-alloy-power` to the original `starlight-alloy-running` on [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076017818) and [Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076024075).

The first nine ingredient slots accept fuel and coolant, so a first-fit insertion cannot express the publisher's rules. When Eternal Starlight is installed, [FuelRouting](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/FuelRouting.java) delegates the validated Shift-click to `AlloyFurnaceMenu` through the native gesture policy. The publisher tries fuel slot 9 first, coolant slot 10 next, then the ordinary ingredients. The same menu handles all three furnace variants. Minecraft and the mod continue to evaluate fuel compatibility and recipe data.

The probe checks blue ice in slot 10 **before** adding coal. The server checks six raw iron remaining, spent coolant and fuel, exactly three collected iron ingots, no carried stack and no changed container owner. Each of the two dimslag rolls may yield zero, one or two items. A paired image review compares the static wells and primary result, while requiring shared active gauge pixels relative to the idle artwork. The two byproduct quantities and exact animation tick can differ.

At `5bfb2b1e4` each SIU run passed 112 checks with 11 frames. Both `starlight-alloy-running` frames show cooling, active fuel and the progress arrow. The completed result matches the three ingots collected on the server.

| Loader | Original | SIU |
| --- | --- | --- |
| NeoForge | [52078074281](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078074281) | [52078070135](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078070135) |
| Fabric | [52078080349](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078080349) | [52078077352](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078077352) |

## Other routes

The [vessel cases](vessels.md) cover Banyin chest boats, Jinglestem chest rafts, signs and suspended signs on both loaders. The original mixed-creative test on [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51220830236) checked Eternal Starlight's section buttons and Shift selections alongside independent furniture filters. See the [corresponding native captures](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51219424649).
