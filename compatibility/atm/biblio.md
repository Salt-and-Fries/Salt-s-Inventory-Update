# BiblioCraft Legacy, BiblioWoods and BiblioBiomes

## Ownership and artwork

[Menu registration](../biblio/src/main/java/com/salts_inventory_update/compat/nativewindows/BiblioMenus.java) uses the publisher's opening buffer with the placed block position or the actual hand holding the slotted book. BiblioCraft relocated its packages and moved the station inventories to NeoForge resource handlers for 26.1.2. The current handler-backed menus expose their position directly to SIU through a source mixin. Each menu keeps the original item filters, shift-transfer behavior and block validity checks. SIU can sort the homogeneous racks and shelves. Machine inputs, the three label positions, armor comparisons and the slotted book are excluded.

The [window definitions](../biblio/src/main/java/com/salts_inventory_update/compat/nativewindows/BiblioWindow.java) retain the following native regions. All coordinates are relative to the original screen. The ordinary 27 inventory cells and nine hotbar cells stay on the player side.

| Menu | Retained region, x, y, width, height | What must survive |
| --- | --- | --- |
| Bookcase | 16, 16, 144, 43 | Two offset rows of eight |
| Cookie jar | 31, 21, 114, 47 | Eight separate wells |
| Disc rack | 7, 33, 162, 18 | Single row of nine |
| Shelf and tool rack | 52, 14, 72, 56 | Four spaced positions |
| Potion shelf | 52, 14, 72, 56 | Three rows of four |
| Label | 34, 25, 108, 37 | Three display positions |
| Fancy armor stand | 79, 7, 64, 72 | Stand 0–3 and player equipment 40–43, with silhouettes |
| Fancy crafter | 16, 16, 144, 79 | Toggles, recipe preview and eight supply cells |
| Printing table | 16, 6, 147, 64 | Mode button, grid, operand, progress, result and Clone XP bar |
| Slotted book | 15, 0, 146, 126 | Leather binding, explanatory text and protected valuables slot |

The two recipe grids handle empty-cell toggles before ordinary mouse pickup. Only visible, valid, nearby sessions accept custom messages for their own block. The server checks the slot range, stack presence, printer mode, amount and available experience before mutating the original menu or block. The book test stores a diamond, checks both source locks, closes and reopens the same item and verifies the stored contents on both sides.

## Hosted checks

The [release profiles](../../qa/atm/biblio.py) use real blocks and items on an integrated server. The [first shelf failure](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872230462) was an ordinary world interaction. Clicking the front of a 1.6.x potion shelf swaps contents even when both slots are empty. [Sneaking](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873203260) bypasses the shelf menu. The final probe turns the shelf to click its frame, sneaks only for the label and clicks the upper face of the stand to avoid the equipment swap.

| Release | Original | Desktop | Scope |
| --- | --- | --- | --- |
| 1.21.1 NeoForge 1.6.5, ATM10 | [6ae3b7ae6](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874019823) | [6ae3b7ae6](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874029752) | 180 passing steps and assertions, 27 captures |
| 1.21.1 NeoForge 1.6.6 | [6ae3b7ae6](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874023005) | [6ae3b7ae6](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874033122) | 180 passing steps and assertions, 27 captures |
| 26.1.2 NeoForge 1.7.1 | [6ae3b7ae6](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874026565) | [d48a699fb](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872595578) | 180 passing steps and assertions, 27 captures |

Each comparison pairs all eleven opening frames and the inventory after resource reload. The [ATM10 release](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875092550) shows complete cookie jar and disc wells and both armor columns. The [1.6.6 release](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875096418) keeps the three label positions, all eight crafter supply cells and the full Bind button. The [1.7.1 release](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874948653) keeps the four shelf and rack positions and the entire book binding. Loaded and toggled states are desktop-only frames.

The stand, book, recipe grid and printing table captures show the two armor columns, complete parchment and text, disabled recipe cell, and unobstructed Clone control. The checks exercise valid item placement, Shift retrieval, server balances, both grid toggle directions, printing mode, held-item protection, close and resource reload. They do not cover every custom recipe or dedicated-server concurrency.

### Live recipes

The printer's native XP button requests the **full** recipe cost even when the tank is partly filled. That can charge the player twice for part of a recipe. The server now caps the charge at the unpaid amount and checks the player's actual balance against that amount. A creative player pays no XP.

The [1.21.1 ATM10 release](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875443559) and [26.1.2 release](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875446929) passed 211 steps and assertions with 34 frames each on `436ba8868`. A single oak log yields a four-plank preview and removing it clears the result. In Clone mode a plain book and Efficiency I master cost seven XP. A player with two XP can contribute both. Starting the next click with 20 XP leaves 15. The server and client both confirm the full charge, a completed 600-tick copy retaining the master's components, a consumed plain book and Shift retrieval of exactly one copy. The filled frames keep the preview, progress, XP bar and both book wells inside the same panel.

## Independent screens

The editors use standalone Minecraft screens. The driver opens the Big Book, Redstone Book, typewriter page, clipboard, stockroom catalog, fancy sign, clock, trigger editor and typewriter. It requires the original classes, an unchanged inventory menu and no SIU sessions. A second clock layer must return to the parent. The native baselines are [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873737633) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873745171) on `5e8d3926b`.

Typing and closing preserved text on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873741670). The [26.1.2 probe](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873748463) caught a draft reset in the publisher's getter. It reads an empty **output** slot as a reason to reset unfinished work. The 26.1.2 resource handler also returns item copies, so growing and shrinking those copies fails to update the stored paper. The [26.1.2 fix](../versions/26.1.2/neoforge/src/main/java/com/salts_inventory_update/compat/biblio/mixin/BiblioTypewriterMixin.java) makes the draft getter read-only, writes paper changes to the real tray and prevents writing over a completed page.

Both [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874904688) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874901409) passed 59 steps and assertions with 13 captures each on `f0ce702f3`. The probe feeds two sheets, types “Library”, closes, verifies the draft and both sheets on the server, reopens and checks the text, finishes the page and collects it. The server must retain one blank sheet and the player must receive exactly one page. The 26.1.2 reopen frame shows the text on the native sheet.

### Full inventory

The publisher takes a finished page before calling `Player.addItem` and ignores an unsuccessful insertion. Using the typewriter with all 36 slots full could delete the page. The [output guard](../biblio/src/neoforge/java/com/salts_inventory_update/compat/biblio/mixin/BiblioTypewriterOutputMixin.java) applies to versions 1.6.5, 1.6.6 and 1.7.1. With a full bag, only the server may attempt to insert a copy into extra survival storage. The tray is cleared only after success. Creative overflow leaves the page in place. With a free slot the original action runs unchanged.

On `2b0f94a26`, [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875894348) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875898043) each passed 64 steps and assertions with 13 frames. The probe checks the blocked attempt against the server, frees slot 10 and collects the page there. All 35 remaining stacks must survive. This uses survival mode and standard capacity.

The [1.21.1 NeoForge 1.6.6 release](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876507402) passed the combined desktop, recipe and typewriter probes on `88095c978`, with 232 passing steps and assertions and 37 frames. This includes partial XP funding, completed copy, draft persistence and full inventory retrieval.

## Inherited furniture

Both add-ons register wood types through `RegisterBibliocraftWoodTypesEvent`. The supplied models are under the `bibliocraft` namespace. The six inspected archives contain no separate screen or menu classes. The later 1.21.1 [BiblioWoods 1.6.5](https://www.curseforge.com/minecraft/mc-mods/bibliowoods-legacy/files/8292504) and [BiblioBiomes 1.6.4](https://www.curseforge.com/minecraft/mc-mods/bibliobiomes-legacy/files/9324198) still use this wood event and include the same models. Their evidence is archive inspection. The 1.21.1 in-game pair uses the ATM10 pins.

The hosted variant probes require an Undergarden grongle bookcase and a Regions Unexplored baobab or Biomes O' Plenty fir tool rack. They reuse the exact base menu checks, including placement, Shift retrieval and server balances. Both pairs passed on `6ae3b7ae6`, each with 40 desktop steps and assertions and six frames. The [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875100035) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875103785) comparisons pair both block views and the inventory after reload. The inherited bookcase retains the 16 wells and the gap between its two rows. The tool rack retains four separated item positions.

| Target | Loaded add-ons | Original | Desktop |
| --- | --- | --- | --- |
| 1.21.1 NeoForge | BiblioWoods 1.6.2 and BiblioBiomes 1.6.1 | [grongle and baobab](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874039786) | [grongle and baobab](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874036502) |
| 26.1.2 NeoForge | BiblioWoods 1.7.2 and BiblioBiomes 1.7.0 | [grongle and fir](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874046513) | [grongle and fir](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874043257) |
