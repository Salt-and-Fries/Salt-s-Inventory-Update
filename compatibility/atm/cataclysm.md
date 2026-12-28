# Cataclysm companion, fusion and boss display

[Version selection](../../qa/atm/cataclysm.py) pins Cataclysm, Lionfish API and Curios. The NeoForge pair uses the actual ATM10 Cataclysm and Lionfish files. All four Minecraft runs used `a5dbc3a62`. The paired reports align frames by state name. Both desktop runs passed 47 checks and produced eleven captures. The original runs each produced nine.

| Target | Publisher | Original | Core and Compatibility | Visual comparison |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge | 3.31 | [51925994518](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925994518) | [51925991128](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925991128) | [51926871268](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51926871268) |
| 1.21.1 NeoForge | 3.33 | [51925986965](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925986965) | [51925983571](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925983571) | [51926746653](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51926746653) |

## What to compare

- [Netherite Ministrosity](../cataclysm-ministrosity-1.20.1.md) opens on ordinary interaction with a tamed pet. The publisher sends an untyped menu. Two internal cells precede the visible five by three grid. The test puts eleven diamonds in internal cell 16 and opens the 51-slot menu. The diamonds appear in the lower right, with legible count text. The three gold rows retain their frame and highlights. The bright title and dark portrait recess separate the live pet from the grid. The desktop check shift-transfers the last stack and removes the pet with its window open to test cleanup.
- [Weapon Fusion](../cataclysm-weapon-fusion-1.20.1.md) opens from the Mechanical Fusion Anvil. The original hammer, red lines, three recessed slots and recipe arrow retain their spacing. SIU moves the title out of the circuitry. Opening the separate player inventory leaves all three cells visible. An Infernal Forge with an Elytra produces a crossed-out arrow and no output. Replacing the Elytra with a Void Core restores the arrow and previews a Void Forge. Clicking the result and returning it to inventory consumes both inputs exactly once on the server, preserves the Elytra and clears the machine. Both retained items are visible after reload.
- Ignis appears with three quarters of its health and the player wears an Ignitium Helmet. The top-center name, segmented bar and armor points match before opening the inventory. With the character window open, the model shows the helmet and the boss bar remains clear of the window. The desktop leaves the world brighter than the publisher's dimmed inventory. The bar and armor points clear when the server removes Ignis and unequips the helmet.

The [shared fixture](../../functional-tests/src/main/java/org/siu/fixture/CataclysmFixture.java) controls setup and expected balances. The publisher owns the menus, recipe, boss packets and helmet model. The encounter disables mob AI to keep the screenshots comparable. This check covers boss tracking and removal, without simulating every attack or testing simultaneous bosses.

## Lionfish API

The four Cataclysm launches above used the audited Lionfish artifacts by SHA-512. Forge file 8095554 is byte-identical to Modrinth CPftDBcY. NeoForge uses ATM10 file 8345326. Both expose the same conditional `OptifineWarningScreen`. The only call site is the first title-screen initialization callback in `ClientSetUp` (nested `ForgeEvents` on NeoForge). It first checks for OptiFine. There is no inventory, server menu or persistent in-game window here. Leave startup and the return to the title screen to the publisher. Neither pack ships OptiFine. These launches verify the normal path including subsequent Cataclysm interactions. They do not exercise the OptiFine-only warning.
