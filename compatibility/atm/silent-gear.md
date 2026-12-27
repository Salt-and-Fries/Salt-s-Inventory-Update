# Silent Gear, Silent Lib, Silent's Gems and Metalworks

## Desktop routes

Use the native machine face above the player's slot grid. Keep the last row down to y=82 inclusive for the Work button and the Starlight Charger's structure level. The desktop supplies the title and separate inventory. This preserves the Material Grader's rating area, Metal Press energy gauge, Charger's gauge, Salvager outputs, Paint Mixer swatch and mixer controls. The older Forge release calls the charger Material Charger and uses the Metal Alloyer block. The NeoForge Alloy Forge still opens the `metal_alloyer` menu. Forge has no Crude, Super or Paint Mixer. There is no Paint Mixer in Gear 4.1.6.1 on 1.21.11.

* The publisher's Crude Mixer client factory constructs the shared menu using the Super Mixer type. Minecraft chooses the screen using the transmitted type, while the desktop relies on the reconstructed type. The dedicated factory checks the native six-slot, two-field descriptor and passes the Crude Mixer type to the same publisher constructor. Original observations explicitly check the upstream alias. The desktop requires the correct Crude Mixer menu.
* Work changes use the active machine's original channel and the publisher's field-1 setter. Forge uses discriminator 14 on `network`, NeoForge 1.21.11 uses `alloy_maker_update` and the other NeoForge builds use `toggle_work_mode`. Only a valid, visible, nonspectator session of the expected menu class can change the flag. Hosted checks turn each switch off, check server state, restore it and check the server again.
* In the ARGB releases the publisher's RGB labels lose opacity. The hosted-only correction restores the Charger's dark structure caption and the Grader's white rating without affecting ordinary screens. The hosted capture checks actual caption pixels. The 1.21.11 renderer emits `#3f3f3f` for the `#404040` source. The Forge title fallback uses the same translated block labels as the original grader and salvager when their raw container keys have no translation.
* The Blueprint Book keeps all six rows, native hover and selection artwork. A Ctrl-click on an occupied blueprint sends only the page slot. The server resolves the identical source stack in the player's inventory and applies the publisher's selection method. Ordinary clicks retain native behavior. The original Forge fixture first reads the book through its inventory API, since the initial inventory tag mutation otherwise prevents the publisher from locating the source slot. The desktop case starts with a fresh book. The handheld checks verify source locking on both sides and release after closure.
* Silent's Gems 4.7.0 on Forge provides the Flower Basket and Gem Bag. Both use the native held-item grid, with only their own storage cells available to sorting. In the five audited NeoForge releases the menu registry is empty. Loading those builds alongside Gear exercises absence of the earlier two menus.

## Hosted evidence

These are individual GitHub packaging and gameplay runs with the matching publisher fixtures in `qa/atm/silent.py`. The comparison jobs pair screenshots from the source runs named in each row. They do not relaunch either game.

| Target and Gear version | Original | SIU | Reviewed comparison |
| --- | --- | --- | --- |
| 1.20.1 Forge 3.6.8 | [51335428771](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51335428771) | [51337235799](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51337235799) | [51338766186](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51338766186) |
| 1.21.1 NeoForge 4.2.7 | [51333903340](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51333903340) | [51334363934](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51334363934) | [51335351317](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51335351317) |
| 1.21.11 NeoForge 4.1.6.1 | [51334706060](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51334706060) | [51336205140](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336205140) | [51337521166](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51337521166) |
| 26.1.2 NeoForge 4.2.3 | [51334975527](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51334975527) | [51334982545](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51334982545) | [51336237833](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336237833) |
| 26.2 NeoForge 4.3.1 | [51334990021](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51334990021) | [51335004378](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51335004378) | [51336244745](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336244745) |
| 26.3 NeoForge 4.4.4 | [51334997257](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51334997257) | [51335011014](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51335011014) | [51336251551](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336251551) |

The [first Forge comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336792109) exposed the two untranslated keys. The replacement pair and the title assertions confirm Material Grader and Salvager are readable. The reviewed pairs show the gauge fills, grid positions, paint strip and switch lettering retained without duplicating inventory rows. The selected blueprint highlight remains in the grid. The control pictures show opposite switch states, with the server assertions establishing the changes. [The focused unit job](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336199009) covers geometry, channels, discriminator, invalid modes and lengths. The 26.3 hosted profile uses NeoForge 26.3.0.115 for the publisher's minimum.

## Loaded machine probes

The first loaded attempts on `5e56318c4` timed out before processing on
both the [original Forge client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031528755)
and [its desktop counterpart](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031525344).
The same failure appeared on 1.21.1 ([52031535134](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031535134) and [52031532026](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031532026))
and the 26.1.2 original [52031541505](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031541505).
The placement fixture for ordinary containers had already put 32 dirt into
slot zero. The three processing fixtures now start with empty inputs, and
all ingredients enter through player inventory clicks.

The three paired runs at `bd600ece6` passed.

| Target | Original | Desktop | Desktop checks / frames |
| --- | --- | --- | ---: |
| Forge 1.20.1 | [52033351090](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033351090) | [52033347403](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033347403) | 181 / 24 |
| NeoForge 1.21.1 | [52033358105](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033358105) | [52033354740](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033354740) | 185 / 27 |
| NeoForge 26.1.2 | [52033364787](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033364787) | [52033361403](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033361403) | 185 / 27 |

In every run the grader consumed iron and glowing dust. The item grade
matched the machine's own last attempt on the client and server. The
result is random, so identical grades between launches are not expected.
The 26.1.2 original showed no rating text at completion. The desktop
displayed a legible white “SS” below the arrow. Both other desktops showed
“C” there. The Metal Press produced two sheets from one iron ingot and
the Salvager returned four gold ingots and one redstone dust from a clock.
The progress arrows, press gauge and output slots remained visible in
their original positions with the player grid separate. Both harnesses
checked the products in the machine and again after Shift-click collection,
including empty input slots and cursor.

## Scope and follow-up

The ATM10 lock uses [Gear 4.2.7](https://www.curseforge.com/minecraft/mc-mods/silent-gear/files/10371407) in place of the audit's [4.2.6](https://www.curseforge.com/minecraft/mc-mods/silent-gear/files/10096442). Static comparison found matching machine menus, screens and book selection classes. The runtime rows refer to the pack build. Forge also needs Curios loaded because Forge's game-test discovery resolves a Gear method signature containing a Curios type.

Silent Lib supplies shared screens and debug overlays, without an independent machine menu. Silent Gear Metalworks [1.21.1](https://www.curseforge.com/minecraft/mc-mods/silent-gear-metalworks/files/7897500) and [26.1.2](https://www.curseforge.com/minecraft/mc-mods/silent-gear-metalworks/files/9635273) supply integration data for Productive Metalworks. Neither inspected add-on JAR registers a separate menu. The focused Gear profiles load Silent Lib and Gems. Metalworks recipe use remains a separate pack check.

Remaining checks include a formed Starlight Charger, other materials and
languages, two equal held books, offhand selection, optional recipes and
dedicated multiplayer. In the matching pack, charge valid materials with a
formed structure and compare the completed readouts. Open two identical
books in turn and confirm Ctrl-click only changes the original source.
Check the Metalworks recipe and translated labels after a resource reload.
