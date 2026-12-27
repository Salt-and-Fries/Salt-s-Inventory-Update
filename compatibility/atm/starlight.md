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

## Gatekeeper dialogue and trading

The Gatekeeper is a Monster. The hosted encounter switches the test world to Easy for this NPC only. Peaceful removed it before conversation on [the first run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52079659307). The probe waits for the complete localized introduction, asks to trade, reads the refusal and ends the conversation. The server verifies that the Gatekeeper released the visitor with the payment untouched. A command then grants the vanilla Ender Dragon advancement. This exercises the publisher's permission check without scripting a boss fight.

The next conversation grants one challenge loot bag. [The first trading attempt](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081298297) mistook that reward for an inventory change during scrolling. [Another](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081304851) had picked up raw iron when replacing a previous machine. Running the encounter first isolates payment from those block drops. The test now requires exactly one bag after permission and retains it through the sale.

The original merchant shows seven offers. SIU uses [the four-row trading design](../../docs/markdown/vanilla-merchant-window-restyle-1.20.1.md) above a separate player inventory. Scroll down, back to the first offer and down again. Select offer five, verify both input stacks and the offered result, take the result and put it in inventory. On close, the publisher must report one additional use and no current trader. The server checks the result and payment slots again.

## Books and Creative sections

The Starlight Tablet and Seeking Eye use the publisher's standalone screens. The probe scrolls the tablet nine units and returns with Up. For the Eye, it waits for the animated stars, clicks a live category, checks for an entry, clicks Back and verifies the category is cleared. Neither action should consume the held item or create a storage session.

Both [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082627904) and [Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082634943) passed the dialogue, merchant, machine and standalone checks at `d39ebce8a` before failing the final Creative Shift-click. Compare the corresponding originals [52082631533](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082631533) and [52082638581](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082638581). The standalone profile did not load a separate test-only Shift override. The updated probe uses the same physical Shift action as the original. It first selects Blocks, then adds Tools & Utilities while retaining Blocks and a clear cursor.

The [vessel cases](vessels.md) cover Banyin chest boats, Jinglestem chest rafts, signs and suspended signs on both loaders. The original mixed-creative test on [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51220830236) checked Eternal Starlight's section buttons and Shift selections alongside independent furniture filters. See the [corresponding native captures](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51219424649).

## Combined results

Each SIU run at `6fd5443ae` passed 154 checks with 25 captures. The `categories-section-shift` pair shows both selected icons and the same arrangement of the visible blocks. The SIU pointer remains on the Tools & Utilities selector and shows the localized Shift hint. On both loaders the running alloy furnace shares 332 fuel, 272 coolant and 108 arrow pixels with the original. The catalyst shares 88 active pixels. The fixed machine regions and three-ingot result have zero changed pixels after alignment. Raw completion differences of 1,528 pixels on NeoForge and 1,444 on Fabric include byproduct rolls, animation and the original title's descenders.

| Loader | Original | SIU | Paired review |
| --- | --- | --- | --- |
| NeoForge | [52082631533](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082631533) | [52083733655](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083733655) | [52084552268](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52084552268) |
| Fabric | [52082638581](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082638581) | [52083737055](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083737055) | [52084699304](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52084699304) |

The automated pixel checks cover the storage and machine artwork. Dialogue, offer selection, books and Creative sections use action and state checks with side-by-side captures. These runs use the selected publisher releases and their dependencies on an integrated server. They do not exercise an actual dragon fight or a second connected player.
