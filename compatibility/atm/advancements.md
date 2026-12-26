# Better Advancements

[CharacterLaunchers](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/CharacterLaunchers.java) registers the [Character tab](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/AdvancementTab.java) when Better Advancements is present. Its real button and the publisher’s `addToInventory` option own the action and availability. A left click opens the native tree. The Character window remains the return target. Creative and spectator players do not get the tab. A carried item blocks the action.

The publisher’s button starts 28 GUI units left of the top-right corner and 28 above the frame. The final four rows of its 32-high artwork normally sit under the frame. SIU clips the backing to the same 28×28 target so it leaves the title and close controls clear. The translated tooltip uses the desktop tooltip pass outside that clip. All twelve inspected `gui/tabs.png` assets have SHA-256 prefix `1d4ec8e1bd26e6`. In the [26.3 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51896049805) and the moved 26.3 Fabric window, the book, backing, top-right corner and tooltip keep the same relative alignment.

## Hosted comparisons

The [profile](../../qa/atm/advancements.py) enables the optional button for these isolated tests. The installed pack settings are unchanged. Each desktop run includes the original inventory view, Character, the moved tab and the opened tree. The probe grants Stone Age, checks for one attachment, exercises hover and a secondary click, opens a populated tree and checks ownership on return. It toggles the option and changes game modes. Inventory and Creative resume checks use the publisher button’s press handler to enter the child screen. The Character check uses its actual desktop coordinates.

Each cell links the tested revision followed by its passing stages and assertions. The last column uses Forge on 1.20.1 and NeoForge thereafter.

| Minecraft | Better Advancements | Fabric | Forge or NeoForge |
| --- | --- | --- | --- |
| 1.20.1 | 0.6.0.73 | [ee58345ec](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897142246) 48 | [a2fda832e](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51896029450) 50 |
| 1.21.1 | 0.4.3.21 | [a2fda832e](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51896036626) 50 | [969e1b24a](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51148368085) 50 |
| 1.21.11 | 0.4.8.54 | [ee58345ec](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897161628) 50 | [ee58345ec](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897158146) 50 |
| 26.1.2 | 0.6.0.76 | [ee58345ec](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897170606) 50 | [3253e4683](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51150333825) 50 |
| 26.2 | 0.6.0.72 | [ee58345ec](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897167733) 50 | [ee58345ec](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897164714) 50 |
| 26.3 | 0.6.0.81 | [a2fda832e](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51896043076) 50 | [a2fda832e](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51896039664) 50 |

The [1.20.1 Fabric original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897920897) shows no tab even with the preference enabled. That file ships the widget and config but lacks the later Fabric inventory hook in `GuiOpenHandler`. The reference opens Minecraft’s advancements screen, which the mod replaces. SIU honors the explicit opt-in with the same publisher button and checks that the native inventory still has none. The [1.21.1 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897924149) and [26.1.2 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897927435) originals each open the tree by clicking the inventory widget.
