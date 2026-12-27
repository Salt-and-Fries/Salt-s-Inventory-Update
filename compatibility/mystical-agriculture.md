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

## Live recipe validation and output protection

Two separate defects became visible when the probe moved the emeralds through the bottom row with a real drag. The 1.21.1 original [52080207453](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52080207453) and 26.1.2 original [52080213877](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52080213877) completed the craft. SIU [52080204036](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52080204036) and [52080210717](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52080210717) stopped with all nine emeralds on the cursor. The publisher's client constructs an extra recipe inventory and uses it to validate the physical slots. That second inventory never receives the recipe.

* On Automation 1.0.9 and 2.0.8 the open desktop binds the publisher's own input rules to the inventory behind the synchronized samples. The Crafter, both Altarnators and the Enchanternator retain their original slot objects. Tests check a matching input, an unrelated input and cells outside the pattern on both sides. Clearing the sample must remove the previous permission. A real JEI transfer must restore it on all nine cells.
* Cucumber 8 draws translucent input and output hints using a separate global transform. During hosted rendering the 1.21.1 correction applies the window's offset there too. The loaded Crafter now shows the oak log hint in the first lower well and the planks in the square beyond the arrow. Cucumber 9 already respects the current pose.
* On 1.21.1 even an output-only slot accepted three oak logs. This was reproduced with a real click in [52081617831](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081617831) and [52081620920](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081620920). The publisher's 8.0.16 handler enforces its output list on automated insertion. The inherited slot checks only whether the item is valid. [The hosted guard](versions/1.21.1/neoforge/src/main/java/com/salts_inventory_update/compat/mystical/mixin/AutomationOutputMixin.java) checks that same list for the actual backing slot. It is enabled on both sides for an open Automation 1.0.9 desktop session and released on close. The tile's storage and external automation are unchanged. The 26.1.2 control [52081624120](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081624120) already rejected that click with the publisher's 9.0.8 slot.

Both clients exercise the four pattern machines, the Infuser and opposite corners of the Farmer's output grid. The native 1.21.1 comparison checks that the inserted logs are recoverable. SIU and native 26.1.2 must keep all three on the cursor and the output empty. Every case returns the stack to the original inventory cell. The subsequent paid craft confirms that these restrictions preserve real output collection.

| NeoForge | Original at `32ff2e01c` | Desktop at `32ff2e01c` |
| --- | --- | --- |
| 1.21.1 | [52083040355](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083040355), 50 captures | [52083036423](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083036423), 324 checks and 53 captures |
| 26.1.2 | [52083067281](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083067281), 51 captures | [52083063847](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083063847), 333 checks and 54 captures |

The paired comparisons [52083740505](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083740505) (1.21.1) and [52084131161](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52084131161) (26.1.2), along with the earlier 26.1.2 comparison [52083080947](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083080947) at `7388e48ce`, reported zero differing pixels in the sampled energy and fuel columns, recipe hints, result previews and transferred JEI pattern. These checks cover fixed artwork. The players' inventory positions and pointer locations differ between captures.

## Pack artwork and search

Both [full client exports](atm/pack-checks.md) on `e8e030bfe` passed `pack-entro-seeds` and `pack-entro-essence`. In ATM10 [52053596177](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053596177) and ATM11 [52053599173](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053599173) the visible recipe-browser item tab returns the exact Mystical Agriculture IDs supplied by the pack's Mystical Customization crop. The seed cluster and essence use distinct pack artwork in the first result cell, clear of the search field, inventory and character windows. The follow-up crafting-table search survives the equipment panel switch. ATM11 disables infusion for Entro. These checks cover the ingredient overlay, while the isolated runs above cover the machine recipes.

## Further checks

Keep a second machine open while revising a recipe, close and reopen the first machine, then check the displayed pattern and current physical stock. Check the upgrade and energy tooltips before and after a GUI-scale change. The isolated single-cycle checks do not measure sustained throughput or automated supply under load.
