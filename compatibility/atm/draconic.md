# Draconic Evolution

## Opening and ownership

The [hosted fixture](../../qa/atm/draconic.py) opens thirteen placed blocks through normal use and three held-item screens through the mod's bindings. It uses the ATM10 file set on NeoForge 1.21.1 and a separate release on Forge 1.20.1. These are isolated launches. A matching pack version identifies the dependencies, not coverage of a full modpack.

Ten registered menu types account for twelve block routes. The two gates share one type and both detector grades share another. [DraconicMachines](../draconic/src/main/java/com/salts_inventory_update/compat/draconic/DraconicMachines.java) keeps the original opening data and the actual menu. Block position alone cannot establish ownership. Check that the server menu belongs to the player, still refers to the same live machine and is valid in the current level. Controls go through the visible desktop session, with a narrow set of fields and commands for the specific machine. Spectators cannot operate them. A second nearby machine, a closed menu or a different guest cannot inherit a click.

Brandon's Core uses the tile's accessing players for synchronization. Checking only the vanilla active menu loses a player as soon as SIU hosts the panel. The companion hook recognizes the exact live desktop viewer while leaving ordinary tile viewers intact. On close, verify the player has left the tile's viewer set, the cursor is empty and the inventory menu has resumed.

CodeChickenLib (CCL) supplies the widgets, textures, gauges, list clipping and input. The [hosted screen](../draconic/src/main/java/com/salts_inventory_update/compat/draconic/DraconicWindow.java) removes the duplicate title and inventory, translates mouse positions into panel coordinates and honors nested scissors on the capture target. CCL queues new children until first draw. For player anchors and hidden detector rows, inspect that queue at construction so the very first frame uses the correct geometry. Refresh hover on entry to scrolling controls before clicking. The foreground inside an expanded filter must take precedence over anything it covers.

## Reproduce the desktop interactions

Right-click each machine in reach with an empty hand. Compare its named `de-` capture with the original at the same GUI scale. Expect one SIU title, native machine artwork and a separate, independently movable player inventory. Close the window and check ownership again after each case.

| Route | Actions and observable outcome |
|---|---|
| Generator | Hover and leave the redstone control. Check that the tooltip clears. Cycle the generation mode forward and backward. Change redstone mode. Try coal in the charge slot, place one in a fuel slot with right click, then retrieve it. All three coal must be accounted for. |
| Energy Transfuser | Cycle the north face in both directions and toggle balanced mode. Reject the wrong item in a charge slot without changing the cursor. |
| Flux Gate and Fluid Gate | Focus each rate field, replace its text and use that row's apply button. Verify maximum 135 and minimum 47 independently on the server and in the panel. |
| Disenchanter | Supply an enchanted diamond pickaxe, one plain book and experience. Select the offered enchantment. Take exactly one enchanted book. Check the pick has lost the enchantment and the book input and result cells are empty. |
| Mob Grinder | Toggle area, item and XP collection and the entity match rule. Expand the filter, confirm the covered capacitor cannot be clicked, then collapse it. Put an iron sword into the external weapon cell and pick it back up. |
| Entity Detector and Advanced Entity Detector | Change range, pulse and match settings. Expand the filter. Click the former range position and verify that both client and server retain the pre-expansion value. Collapse and check that the settings return. |
| Energy Core | Raise and lower the tier on an unassembled core. Toggle guide and legacy render modes. Open the native color editor, change each color, and close it. Sliders and confirmation controls should stay in the window and the original controls should return. |
| Draconium Chest | Compare all 26 columns, five furnace inputs, capacitor and 3×3 crafting area. Toggle redstone, change and confirm the color, then select the second feed option. Store and shift-return one oak log. Craft planks from it and exercise the constrained transfer below. |
| Fusion Crafting Core | Use the six-injector setup below. Open the Wyvern Axe recipe, choose the Fusion category and exercise both a failed and successful transfer. Confirm that Craft starts the native charging sequence. |
| Reactor Stabilizer | Build the cold assembly below. Right-click a stabilizer, exercise fuel insertion and removal, then charge, toggle the fail-safe and select an output mode. Only the clicked stabilizer may change. |

### Inventory capacity and virtual slots

**Chest.** Place one log in the grid. Fill the player's inventory with 35 stacks of 64 stone and one stack of 63 planks. Shift-click the four-plank result. CCL stops at the first accepting destination zone, so a single available space could consume a whole recipe. [DraconiumChest](../draconic/src/main/java/com/salts_inventory_update/compat/draconic/DraconiumChest.java) checks that the full result fits first. Expect the log, result, storage, player inventory and cursor unchanged. Free one stone stack and repeat. Expect 67 total planks and an empty result. Use JEI to fill the crafting table recipe, then count the four grid planks and the remainder again. Neo's tenth crafting wrapper entry aliases the result and has no independent take callback. Its wire index must remain present but inactive and inaccessible.

**Fusion.** Place six Wyvern injectors facing west four blocks east of the core in two rows of three. Start with three coal in the catalyst cell and a book in the output. Put a diamond axe, one Draconium Core, two Draconium Ingots, two Basic Energy Relay Crystals and one Wyvern Energy Core in the player inventory. Fill all but one other space with stone. The JEI transfer must preserve every original stack and leave all injectors empty. Free another space and retry. Check the catalyst, each injector, returned coal and book, and player inventory. [FusionTransfer](../draconic/src/main/java/com/salts_inventory_update/compat/draconic/FusionTransfer.java) plans on copies, accounting for locked slots, variant data, capacity and injector tiers before changing the real inventories. Select Craft and confirm the server enters its crafting state. Supply half the required energy to each of the six injectors, then the balance. Wait for the real completion and collect the Wyvern Axe.

**Reactor.** Place four inward-facing stabilizers four blocks from the core along the four horizontal axes. Open the north stabilizer. The six fuel cells represent the core's fuel quantities and cannot be treated as normal storage. Put in two Awakened Draconium Ingots one at a time and remove both. Check zero remaining fuel, two ingots on the shared cursor and none left in inventory. Return both to the core and select Charge. Expect 288 fuel, `WARMING_UP`, inaccessible fuel cells and an empty cursor. Toggle the fail-safe. Open the redstone panel, choose inverse temperature and close it. North should be `TEMP_INV` and south should remain `TEMP`. The bound component comes from the server's original click, not an arbitrary position supplied by a client. The fixture stops before powered activation.

## Routes that retain the original screen

Do not detach a grid when the cells themselves select or change the tool being configured. These screens rely on DE's active menu, slot identity and screen transitions. The zero-slot machine relies on native widget state. Check that no SIU storage session is opened and that closing each screen restores the inventory menu and cursor.

| Route | Reproduction and checks |
|---|---|
| Tool configuration | Hold a Wyvern Pickaxe with a Wyvern Shovel in inventory. Use the configured Tool Config key. Select the shovel and compare the selected identity on the client and server. Select the original pick again. Neither tool should move. |
| Module installation | Hold the pick, keep the shovel nearby and add one Wyvern Speed Module. Use the Tool Modules binding with Shift. Shift-click the module and switch from pick to shovel and back. Check one installed module and no spare module or copied tool. |
| HUD editor | Reopen Tool Modules. Use the HUD button next to the configuration control. Close the editor and verify both client and server have returned to the player inventory, preserving the pick and installed module. |
| Advanced Dislocator | Hold the device, carry three Ender Pearls and use the Dislocator GUI binding. The fixture temporarily binds J and restores the previous binding. Add one unit of fuel and toggle blink. Check one fuel and two remaining pearls on the server. |
| Celestial Manipulator | Right-click the block. The screen has zero slots. Choose Time, open the signal panel and select the second mode. Confirm the tile's weather flag is off and mode is 1. Return to Weather. |

## Hosted evidence

Run the `packaged` suite on GitHub Actions with `reference-draconic-1.20.1` or `reference-draconic-1.21.1` for originals, and the corresponding `draconic-` profile for SIU. See [placement and binding setup](../../functional-tests/src/main/java/org/siu/fixture/DraconicFixture.java) and `DraconicProbe` in [the gameplay harness](../../functional-tests/src/main/java/com/salts_inventory_update/functionaltest/InWorldGameplayHarness.java).

| Target | All 16 originals | Initial desktop controls |
|---|---|---|
| Forge 47.4.0, DE 3.1.2.621, Brandon's Core 3.2.1.302, CCL 4.4.0.528 | [16f99de8](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51323673234) | [0275904d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51329062487) |
| NeoForge 21.1.268, DE 3.1.4.633, Brandon's Core 3.2.1.309, CCL 4.6.1.529 | [16f99de8](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51323666948) | [0275904d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51329056272) |

The initial desktop runs each passed 283 Draconic checks with 59 captures. They exercised the generator, transfuser, gates, disenchanter, grinder, detectors, energy core and Fusion. Chest, reactor, held-item and sky controls were still native opening and return checks in that revision. Expanded filter review exposed visible detector settings behind the list. The subsequent chest pilots on [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51331323960) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51331317573) showed the same deferred-child problem in the chest's lower row and an inventory-capacity assertion failure. Neo also returned the shifted log to the hotbar. Those runs are failure evidence only.

The [1.20.1 chest failure](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51335948690) exposed a separate server fault. Core routed a registered native quick move through generic slot callbacks. A failed postcondition after the recipe took the log could not undo recipe side effects. Core now honors a registered native handler for default quick moves after validating source access and slot locks. Explicit desktop destinations still take the existing path. On [547e9623](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51337928401) and [547e9623](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51337934005) both capacity checks passed. Review of the captures found the chest's feed row visible, the expanded detector list clear of the settings, and reactor fuel, charging and redstone controls in their corresponding states.

Both of those runs still failed when leaving the HUD editor. Draconic switches directly from a module menu to a screen without a menu, so closing the latter leaves a live module menu behind. The [handoff](../draconic/src/main/java/com/salts_inventory_update/compat/draconic/mixin/DraconicHudMixin.java) uses the normal client close action only when the publisher's HUD button belongs to the exact module screen and menu the player is using. Standalone HUD entry and other menu transitions do not use this callback.

## Follow-up checks

Original launches on [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51340135274) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51340142083) confirmed the HUD editor leaves the module menu open after leaving the editor. The native observer checks and then closes it. SIU verifies normal cleanup without that intervention. The [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51340120147) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51340127800) desktop runs at the same revision also caught a first-frame Draconium Chest clipping warning. CCL updates slot constraints at paint time, after the initial SIU measurement. The [chest adapter](../draconic/src/main/java/com/salts_inventory_update/compat/draconic/DraconiumView.java) updates each distinct slot group after construction and before that measurement.

Both [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51342343344) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51342350311) passed that revision's expanded interaction checks. The [Forge comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51344165026) then exposed a separate visual defect. The generator and detector bars were flat black. Brandon's Core supplies full-window coordinates for the energy shader while SIU paints each machine into a cropped target. [DraconicEnergyMixin](../draconic/src/main/java/com/salts_inventory_update/compat/draconic/mixin/DraconicEnergyMixin.java) translates the original shader rectangle only for the captured panel. The unrotated origin also applies to horizontal bars. Other renderers keep the original calculation.

| Target | Original with charged generator | Desktop | Side by side |
|---|---|---|---|
| Forge 1.20.1 | [b0bad47c](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51347100710) | [b0bad47c](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51347113379) | [d7499409](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348558875) |
| NeoForge 1.21.1 | [b0bad47c](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51347092956) | [b0bad47c](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51347107772) | [d7499409](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348566279) |

These runs passed 389 and 390 Draconic checks respectively, each with 86 Draconic captures. Compare `de-generator` and `de-generator-charged` after filling the real server OP store halfway. The grey texture remains visible above the transition, with red only in the bottom half. An interior sample recorded zero warm pixels in each empty bar, then 49 and 45 warm pixels in the bottom halves and zero in the top halves. Animation phases vary. The chest feed and crafting groups, external grinder sword slot, filter controls and reactor gauges also remained visible in their respective captures.

The fixtures use an integrated server. They do not establish multiplayer timing, energy production over time, long-distance teleport behavior, every filter predicate, reactor shutdown under load or compatibility with every optional equipment mod.

## Shared UI ownership

The paired captures above exercise Brandon's Core 3.2.1.302 with CodeChickenLib
4.4.0.528 on Forge and 3.2.1.309 with 4.6.1.529 on NeoForge. CCL supplies the
modular slot surfaces, gauge artwork and scrolling controls. The HUD action
in the real equipment window opens `HudConfigGui$Screen` from Brandon's Core.
The exit check verifies both menus return to the player inventory. The recorded
charge, clipping and rollback checks apply to those shared controls independently
of the longer Draconic workflows still outstanding.

Both publisher files (5422013 and 7130990) include `ContainerPlayerAccess`
and a private `registerPlayerAccess` command builder. Neither
`BCUtilCommands.register` invokes that builder. There is no command route to
test there. The separate contributor settings screen checks the player's actual
contributor properties. This review does not grant an entitlement or claim a
contributor-only session. The 1.21.11 CCL release requires separate evidence.

## Powered fusion from recipe to pickup

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52377213476](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52377213476) | [52380995687](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52380995687) | [52383095162](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52383095162) |
| 1.21.1 | NeoForge | [52377202861](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52377202861) | [52377197677](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52377197677) | [52378560279](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52378560279) |

NeoForge passed 447 desktop checks at `a9f6fabc3`. Forge 47.4.0 passed 446 at `90ef37066`, after correcting the installed observer's Efficiency and key input lookups exposed by [52377208356](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52377208356) and [52378946463](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52378946463). Each desktop recorded 90 captures.

The original setup loads the six ingredients and catalyst on the server. The desktop setup also exercises the full-inventory rollback and JEI transfer. Both press the publisher's Craft button and charge the actual injectors through Brandon's Core. Compare `de-fusion-ready`, `de-fusion-started`, `de-fusion-half` and `de-fusion-finished`. The craft button gives way to charging at zero, the halfway display reads 50%, then the ingredient rails clear and a single axe remains below the empty catalyst slot. The server must consume every ingredient and the catalyst, clear injector energy and produce the correct item. Check the picked-up axe and the preserved inventory independently. The test supplies power directly, so it does not measure a particular generator or cable network.
