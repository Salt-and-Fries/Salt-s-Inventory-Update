# Patchouli

## Optional survival inventory button

The original guide replaces vanilla's recipe-book button when `inventoryButtonBook` identifies a loaded book. SIU puts that same 20 × 20 widget above the inventory so that the crafting window keeps its own recipe controls. [PatchouliButton](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/PatchouliButton.java) reads the active configuration, reserves space clear of the title row and trash tab, and drops its widget when the inventory is hidden, the player is in creative or spectator mode, or the configured book is unavailable. The book icon and animated unread badge remain Patchouli's. The desktop adds an item tooltip and rejects an opening click when the player is carrying a stack.

The [isolated profiles](../../qa/atm/patchouli.py) provide an external **Workshop Notes** guide and select Shift lookup. The original runs open it from vanilla inventory. The SIU runs try a carried crafting table first, return the table to its slot, then use the button with an empty cursor. Next they hover the table and hold Shift for the **Workbenches** entry. Both closing paths preserve the inventory window. The last server check verifies the table, guide and cursor.

| Target | Original | Desktop |
|---|---|---|
| 1.20.1 Forge | [760bf6e85](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945267773) | [ac26c102f](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901353112) |
| 1.20.1 Fabric | [ac26c102f](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901368352) | [ac26c102f](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901357034) |
| 1.21.1 NeoForge | [605a1da41](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946125367) | [605a1da41](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946121843) |
| 1.21.1 Fabric | [760bf6e85](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945271264) | [ac26c102f](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901360577) |
| 26.1.2 NeoForge | [605a1da41](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946132711) | [605a1da41](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946129121) |
| 26.1.2 Fabric | [760bf6e85](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945274829) | [ac26c102f](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901364434) |

The [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946869305) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946872846) NeoForge comparisons cover the book, badge and hover states. Both preserve the category icons, parchment and progress bar. The 1.21.1 icon has a square button frame, while 26.1.2 leaves the guide unframed in both clients. The older Forge and Fabric hover frames show the highlighted icon with its unread mark just below vanilla crafting. SIU preserves that presentation above the inventory and shows **Workshop Notes** and **1st Edition** alongside it. The title bar and first row remain clear. The 1.20.1 Fabric entry view retains the native page spread and back control. The original runs have four frames each. The `ac26c102f` and `605a1da41` desktops passed 35 steps and checks with seven frames each.

## LaserIO 101 in the packs

Neither pack sets an inventory guide or changes the default Control lookup. Leave both settings untouched. The [ATM10 lock](../../qa/atm/pack10.json) carries LaserIO 1.9.11 with Patchouli 1.21.1-93. The [ATM11 lock](../../qa/atm/pack11.json) carries LaserIO 1.10.2 with Patchouli 26.1-94. Both LaserIO releases include `laserio:laseriobook` and a Laser Node entry with the `laserio:laser_node` crafting recipe.

The [pack fixture](../../functional-tests/src/main/java/org/siu/fixture/PatchouliFixture.java) gets the guide stack from the publisher's API. It opens the held book, checks its ID, then hovers the node with the physical Control key on the hosted display. It checks the book and entry IDs, inventory contents, cursor and absence of an unconfigured guide button. Full-pack evidence is tracked separately from the isolated guide configuration.
