# Mystical Agriculture and Mystical Automation

[The hosted fixture](../qa/atm/mystical.py) pins Cucumber and Mystical Agriculture for each target. Both NeoForge fixtures also load the pack’s Mystical Agradditions. ATM10 lacks Mystical Automation, so that fixture adds the published 1.0.9 port separately. ATM11 uses the pack’s 2.0.8 build.

| Target | Cucumber / Agriculture | Agradditions / Automation | Original | SIU |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge | 7.0.16 / 7.0.24 | absent | [51270852113](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51270852113) | [51272892872](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51272892872) |
| 1.21.1 NeoForge | 8.0.16 / 8.0.30 | 8.0.16 / 1.0.9 | [51270840800](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51270840800) | [51272881564](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51272881564) |
| 26.1.2 NeoForge | 9.0.8 / 9.0.12 | 9.0.5 / 2.0.8 | [51270846287](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51270846287) | [51272887204](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51272887204) |

Original runs used `8fad47ac`. SIU runs used `1a4a0992`. All six isolated clients passed. [Layout and selector tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51271175181) ran on `87251ec3`. These are focused cases, independent of the full modpack launches.

## Windows and ownership

- The Enchanter retains its input and output strip. The Tinkering Table keeps the native augment positions around the central item. After inserting a tool the fixture checks its active slots, then removes it and checks the reset.
- The Seed Reprocessor, Soul Extractor, Harvester, Soulium Spawner and powered furnaces use the publisher’s gauge, progress, fuel and upgrade areas. The mask stops before the upgrade well on the title line. The legacy Inferium Furnace uses Minecraft’s FurnaceScreen. The Ore Infuser belongs to the 26.1.2 fixture.
- The Infuser and Enchanternator retain the full selector strip. The tests select a setting and click it again to clear it, with server confirmation. The Crafter, Infusion Altarnator, Awakening Altarnator and Enchanternator use virtual recipe slots. The player enters an ingredient with a stack of three logs, sees one template item, returns the unchanged stack and clears the template. The Crafter also previews four planks.
- The Farmer and Fertilizer keep their original progress and slot positions. The player inventory has its own window for each machine.

The Cucumber menus need their opening buffer even when a handler could otherwise identify the block. Skipping that data failed at the Tinkering Table in [51271200979](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51271200979). The native menu now reads the publisher’s original opening data. Only registered machines expose a source position through `DesktopNativeBlockSource`. The session binds the actual block entity, so another machine at the same position cannot inherit the session. Selector handlers check the matching machine, position and allowed range. Recipe writes accept only original ghost slots. Real item gestures stay on the publisher’s menu.

The expanded replacement and removal checks passed at `6e45aef2` on 1.20.1 Forge [51280737684](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51280737684), 1.21.1 NeoForge [51280726556](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51280726556) and 26.1.2 NeoForge [51280732262](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51280732262). These exercise the transition from an open machine to an invalid physical source, including a new block entity at the same coordinates.

## Further checks

In a pack, drag a matching JEI recipe into a powered Crafter, provide ingredients through its real input inventory and verify that production consumes only those ingredients. Repeat with a second machine open and after reopening the first one. Check the upgrade and energy tooltips before and after a GUI-scale change. The automated ingredient test covers the recipe template. It does not establish sustained production, automation under load or independent JEI transfer acceptance.
