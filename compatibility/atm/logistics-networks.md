# Logistics Network

The [hosted fixture](../../qa/atm/logistics.py) exercises the actual wrench, node, held items and monitors. The [desktop integration](../logistics/src/main/java/com/salts_inventory_update/compat/logistics) handles the node editor, clipboard, recipe card, pattern setter and five filter variants.

## Scope and behavior

The node and clipboard keep the channel strip, six upgrade and six filter positions, visibility settings and bottom controls. The theme picker moves inside the reduced editor so its close button remains visible after removing the player grid. A filter's full detail view replaces the samples while open. The recipe page uses the same rule. Each view measures its active panel before laying out the cells, which avoids rebuilding the filter's extra-area list for each of 81 slots.

Filter and clipboard samples are virtual. A portable editor locks its exact source item, including an inventory shortcut or the original wrench for a nested clipboard entry. The server checks the live session, target entity and slot bounds before invoking the original action. Each window receives its own channel snapshots and network lists. The adapter observes per-channel changes because the publisher broadcasts them only to players using the vanilla menu. On Forge the initial rows also arrive separately from the opening packet.

The Network Manager remains a native workstation with its own temporary wrench slot, directory, file browser and graph transitions. The server rack links two networks through three channels per side and has no inventory. The Mass Placement tool uses a world selection and a confirmation page. All three remain native, as verified in the desktop captures. The camera-driven node graph and editors returning to a live graph also stay under the mod's control. A wrench drawn from Curios without a verified source slot stays native to avoid locking an unrelated hand.

## Live sender, capacity and recovery

In the [route fixture](../../functional-tests/src/main/java/org/siu/fixture/LogisticsFixture.java) two real nodes connect barrels two blocks apart. A player uses the wrench, chooses the network and channel 1, selects Sender and places a three-coal sample in the first filter. The server checks the editor’s live state, empty cursor, all three sample items still in the player’s inventory and five excluded redstone still in the source at each stage.

| State | Source coal | Destination coal |
| --- | --- | --- |
| Disabled with a valid sample | 3 | 0 |
| Enabled long enough for transfer | 0 | 3 |
| Paused and restocked | 3 | 3 |
| Enabled with receiver full | 3 | 64 |
| Space made for two coal | 1 | 64 |
| Remaining fixture coal removed while sender stays enabled | 0 | 6 |

The fixture uses stone in all 26 remaining slots to prevent a second stack from hiding an overflow. The last three rows account separately for all 61 temporary coal. No transfer packet inserts items for the sender. Node ticks perform the transfer.

| Target | Original | Desktop | Paired review |
| --- | --- | --- | --- |
| 1.20.1 Forge | [52092723032](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092723032) | [52092719352](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092719352) | [52093918584](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52093918584) |
| 1.21.1 NeoForge | [52092708509](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092708509) | [52092704976](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092704976) | [52093370829](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52093370829) |
| 26.1.2 NeoForge | [52092736901](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092736901) | [52092733206](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092733206) | [52093922192](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52093922192) |

All six runs use `3c9f8d86a`. Each desktop passed 200 checks with 26 captures. The paired views show channel 1 highlighted, the first filter occupied, six upgrade positions and both footer controls above the separate inventory. Opening the network picker hides the player cells until the user returns to the node. The disabled and enabled states stay legible after the sender is paused and resumed.

## GitHub evidence

The following pairs at `c173bc4e` cover empty and configured filters, recipe and clipboard edits, a wrench on a barrel with a real network, and opening the native monitors.

| Game and loader | Publisher | Original | SIU |
| --- | --- | --- | --- |
| 1.20.1 Forge | 1.4.0 | [51317603493](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317603493) | [51317596131](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317596131) |
| 1.21.1 NeoForge | 1.18.1 | [51317573060](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317573060) | [51317565429](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317565429) |
| 26.1.2 NeoForge | 1.14.0 | [51317588701](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317588701) | [51317581310](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317581310) |

The tests verify a medium filter blacklist and a recipe's blocking setting with three coal returned to the player, the clipboard channel and visibility, and server readback of the node's network and selected channel. They also check release of held sources on close. The node and clipboard captures show the full settings picker, and the network directory contains the seeded barrel network. The [layout checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317557418) exercise both filter heights, detail pages, settings and button bounds.

The follow-up runs at `37f8faa6` include the Pattern Setter's temporary “Applied!” message. In the original it shares the inventory caption line. The desktop keeps it above both sample slots and the Input and Output buttons, clear of the detached inventory. The comparison sheets show the message appearing in that position on all three versions, with the empty state and native monitor also captured. The action exercises feedback with no conversion provider installed.

| Target | Original | SIU | Side by side |
| --- | --- | --- | --- |
| 1.20.1 Forge | [51322688504](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51322688504) | [51322682425](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51322682425) | [51323647064](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51323647064) |
| 1.21.1 NeoForge | [51322662679](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51322662679) | [51322655960](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51322655960) | [51323634905](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51323634905) |
| 26.1.2 NeoForge | [51322675782](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51322675782) | [51322669283](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51322669283) | [51323640937](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51323640937) |

These runs use the pack's publisher files in isolation. Remaining checks include actual pattern conversion with a compatible pattern provider, nested graph transitions, worn wrench behavior and multiple players editing the same node.
