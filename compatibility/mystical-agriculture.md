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

## Production and item ownership

At `b83582804` the 1.21.1 original ([52078902931](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078902931), 39 captures) and desktop ([52078899867](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078899867), 239 checks and 40 captures) passed single-cycle production. Both used the pinned JEI, the publisher's transfer handler and real slot interactions. Each run checked what the integrated server held at every transition.

* One Inferium Seed and one coal make two Inferium Essence in the Seed Reprocessor. The old Cucumber screens read progress from the block entity. The newer screen reads synchronized menu data. The running frame hovers the energy gauge. A Shift-click then collects exactly the two essence and leaves the machine inventory empty.
* The Crafter first accepts a manually placed log sample, previews four planks and clears. The JEI recipe for a Block of Emerald must replace the empty pattern with nine emeralds without moving any physical item. Each sample occupies a separate uncollectible cell. The result preview belongs to the hidden result slot. Only the nine real emeralds paid into the lower row and the single coal can be consumed. The checks require the template and preview to survive the craft, a single block on collection and all three original logs left in storage.

[The shared fixture](../functional-tests/src/main/java/org/siu/fixture/MysticalFixture.java) also distinguishes a loose Mining AOE I augment from the Tinkering Table's view of the attachment saved on a Supremium Pickaxe. After installation, taking the tool clears the right-hand slots. Returning it must repopulate the same attachment. Removing the augment separately must leave exactly one loose augment and an unmodified tool. The checks query the publisher's own AugmentUtils API for the attachment.

The Forge original [52080220529](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52080220529) and desktop [52080217340](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52080217340) passed at `834a81110`, with 18 and 19 captures respectively. The desktop passed 118 checks. Both tooltips show Mining AOE I on the Tier 5 pickaxe. The attribute lines are in a different order but the damage and attack speed agree.

## Further checks

Keep a second machine open while revising a recipe, close and reopen the first machine, then check the displayed pattern and current physical stock. Check the upgrade and energy tooltips before and after a GUI-scale change. The isolated single-cycle checks do not measure sustained throughput or automated supply under load.
