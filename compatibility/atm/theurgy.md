# Theurgy and Theurgy KubeJS

## Published surfaces

| Release | Source inspected | Editor owner |
| --- | --- | --- |
| Forge 1.20.1, 1.31.0 | 9530571 | Empty `MenuTypeRegistry`. No filter item, menu or screen implementations. Item effects, tooltips, JEI categories and Modonomicon pages remain upstream. |
| ATM10 NeoForge 1.21.1, 1.80.1 | 10062765 | `theurgy:list_filter` and `theurgy:attribute_filter` |
| ATM11 NeoForge 26.1.2, 1.119.0 | 9648857 | Both filters in embedded CodeDefinedGUI 1.13.0 |
| NeoForge 26.2, 1.118.1 | 8871342 | Both in CodeDefinedGUI 1.13.0, without the JEI sample message |
| NeoForge 26.3, 1.122.0 | 9648861 | Both in CodeDefinedGUI 1.15.0 |

Theurgy KubeJS releases 5399967, 8838118 and 8838096 contain five, ten and nine classes respectively. Inspection of these class lists and the plugin and client entry points found derivative item builders, wrappers, recipe schemas and item renderer registration. None registers its own menu, widget or screen. This is static evidence only. A script-defined item may still participate in the base mod's render or tooltip path.

The 1.21.1 creative tab initializer and both 26.1.2 and 26.2 initializers repeat the list and attribute filter entries. The existing ATM11 correction targets the duplicate pair involved in the full-pack creative startup error. The 26.3 publisher build omits the repeats. The isolated profiles have no JEI and cannot rule out duplicate-tab behavior in other combinations.

## Ownership and layout

The desktop retains the original filter panel below the title including its mode indicators, attribute chooser, add button and confirmation. The player inventory moves to its own window. The 1.21.1 templates exclude eight transparent pixels at the right of each face to center the visible artwork. Filter samples are virtual. The source lock follows the held slot, including the original hand on the newer menus. The legacy item opens from the main hand and its menu decodes a stack copy.

The server routes only the registered message types to the active filter menu for this player. Original handlers read that menu during the synchronous desktop action and use the ordinary owner for non-desktop actions. CodeDefinedGUI 1.13.0 on 26.2 omits `SetFilterGhostSlotMessage`, though 26.1.2 includes it. Checking the actual class keeps the optional browser action separate from ordinary ghost clicks. The initial 26.2 registration failure [51350481931](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51350481931) exposed this difference.

## Hosted evidence

The no-SIU and SIU cases use each item, change the deny-list or match-all mode, put a single sample of coal into the control, recover all three original coal, add an attribute rule, confirm, reopen, and inspect the persisted result. The desktop cases also check the active server menu and source protection.

| Version | Original | Desktop |
| --- | --- | --- |
| 1.21.1 | [51350903900](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51350903900) | [51351908677](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351908677) before the transparent-margin adjustment, [51353032882](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51353032882) after |
| 26.1.2 | [51350911786](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51350911786) | [51351915934](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351915934) |
| 26.2 | [51351650880](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351650880) | [51351635440](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351635440) |
| 26.3 | [51351658511](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351658511) | [51351924005](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351924005) |

Original runs 1.21.1 and 26.1.2 used `b295b146`, and 26.2 and 26.3 originals and expanded desktop checks used `9e874371`. The revised legacy layout test [51352956478](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51352956478) and its 1.21.1 client both ran at `01367759`. The initial layout test [51351621057](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351621057) used that same desktop revision. Original 26.2 and 26.3 initially failed during startup because `ItemRegistry` loads a Modonomicon base class despite the optional dependency declaration. The fixtures now supply the matching book mod and GeckoLib. See [51348679291](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348679291) and [51348687793](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348687793).

Compared empty and loaded list and attribute editors in the 1.21.1 [51354367381](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51354367381), 26.1.2 [51356773410](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51356773410), 26.2 [51353316366](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51353316366) and 26.3 [51353323765](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51353323765) review sheets. Both generations retain the original grid, mode markers, reference item and rule controls, trash and confirm buttons. The modern palette follows CodeDefinedGUI. The desktop title replaces the native label band and no embedded player slots remain.

Still open are actual browser drags on supported releases, cancellation and tooltip transitions, world overlays and key interactions, and confirmation under both normal full-pack configurations.
