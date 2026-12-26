# Iron Furnaces

## Routes and ownership

The [three release profiles](../../qa/atm/furnaces.py) open iron, copper, silver, gold, diamond, emerald, obsidian, crystal, netherite, million, allthemodium, vibranium and unobtainium furnaces, plus the wireless heater. Each tier has its own menu ID. The active recipe, augment panel, generator and factory share the same 19 machine slots. The heater has one. The [binding](../iron-furnaces/src/main/java/com/salts_inventory_update/compat/nativewindows/IronFurnaceMenus.java) preserves the real block position and menu. It classifies the 36 player slots even on older loaders where the mod wraps the inventory in a Forge handler. Fuel, output, upgrades and processing inputs have different insertion rules, so the desktop never sorts these slots together.

The [window](../iron-furnaces/src/main/java/com/salts_inventory_update/compat/nativewindows/IronFurnaceWindow.java) keeps the publisher's positions and textures for every mode. The native title band is removed except in factory mode, where it holds the top input row. The desktop title uses the ordinary SIU text style, including for the Million furnace whose upstream heading changes color. The heater retains the full link well and energy bar. The gear follows the upstream player preference when switching furnaces. It opens on the right when there is too little room on the left. Height is constrained to the viewport independently of the machine.

## Hosted evidence

| Release | Original | Desktop | Passing steps and assertions | Captures |
| --- | --- | --- | ---: | ---: |
| 1.20.1 Forge 4.1.8 | [db7713274](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870850100) | [17aae73f9](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873212702) | 207 | 36 |
| 1.21.1 NeoForge 4.3.2, ATM10 pin | [db7713274](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870843084) | [17aae73f9](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873215899) | 207 | 36 |
| 26.1.2 NeoForge 4.4.2, ATM11 pin | [db7713274](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870846563) | [ac468a98b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875255362) | 201 | 34 |

- All three profiles checked opening, slot ownership, input/output automation, top side, redstone mode, augment controls, generator and factory transitions, auto-split state and close. The 26.1.2 UI uses a standalone gear and a shorter settings panel. Its controls end after the redstone row.
- The Forge and 1.21.1 probes also exercised comparator threshold. All three expanded profiles covered moving to the edge, burning coal, smelting raw iron, Shift-collecting the result, generating energy, inserting 12 raw iron into the splitting factory, inserting a heater item and Shift-collecting it. The server checks confirm the expected settings and conserved balances. The factory image shows six independent stacks of two.
- The [1.21.1 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872947453) pairs the 14 native opening frames and the post-reload inventory with desktop revision `2b703b11d`. The expanded drawer projects below the furnace and needs its own finished right edge. A three-pixel strip from the furnace's native bevel closes that gap. The flipped, collapsed tab initially showed the same cut edge in the factory frame. The later `17aae73f9` captures show a complete bevel beside both the factory and generator.
- The [first expanded run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870836325) exposed two test setup faults. It had attempted to move a locked window. Replacing the upgraded furnace also dropped augments into the player's hand and changed the next use into a world action. The fixture now opens unlocked for the movement check and clears each outgoing container before replacing it.

The [first expanded 26.1.2 attempt](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872148471) created an item stack during test registration, before NeoForge bound item components. The fixture now waits for a live player before constructing those stacks. The rerun shows the expanded drawer on the right with all controls inside the bevel, then the separate gear and six populated factory inputs.

These runs use packaged mods on an integrated server. Cross-player settings, external energy networks, remote heater pairing, localizations, extreme viewport sizes and dedicated-server concurrency remain outside these isolated probes.
