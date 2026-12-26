# Enderthing and Ender Storage

## Coverage

[Profile pins](../../qa/atm/enderlinks.py) use ATM10’s Ender Storage and CodeChickenLib files on NeoForge 1.21.1 and ATM11’s Enderthing file on NeoForge 26.1.2. The other files are separate publisher releases. The two mods have independent registration and do not share inventories.

| Target | Enderthing | Ender Storage | Original | SIU |
| --- | --- | --- | --- | --- |
| Forge 1.20.1 | 1.4.6 | 2.11.0.188 | [51870463785](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870463785) | Pending |
| NeoForge 1.21.1 | 1.5.3 | 2.13.0.191 | [51870453204](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870453204) | [51872954444](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872954444) |
| NeoForge 1.21.11 | 1.9.1 | 2.14.0.194 | [51870467233](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870467233) | [51873587149](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873587149) |
| NeoForge 26.1.2 | 1.10.3 | — | [51869763934](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869763934) | [51872950900](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872950900) |
| NeoForge 26.2 | 1.11.2 | — | [51870316038](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870316038) | [51873590843](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873590843) |
| NeoForge 26.3 | 1.12.0 | — | [51870319410](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870319410) | Pending |

The original captures use `6f6ffd7c1` on the 1.x versions, `1097dd487` on 26.1.2 and `d58f5a07b` on 26.2 and 26.3. These are focused integrated-server profiles with each publisher's real items and opening paths. Forge uses development mappings.

The desktop profiles at `e3dbdd894` passed 88 checks on 1.21.1 and 59 on 26.1.2. At `bda33abab`, 1.21.11 passed 88 and 26.2 passed 59. At GUI scale 2 the 1.21.1 private pouch shows the owner in the caption, clear of its controls. On 1.21.11 the same passcode and sample occupy the original positions, with all four prompts readable. The 26.2 pack retains the first-cell seven-emerald stack and all 27 wells above the separate Inventory.

## Menus and state

* **Assign Passcode** stays on the original screen. Its 36 locked slots sample player items. The preview, manual text input and Set button target the server's current passcode menu. The hosted fixture clicks seven emeralds, types 314 and clicks Set. It verifies the new key and the unchanged sample count. From 1.21.11 onward the publisher supplies RGB to four ARGB labels. The native screen displays an empty panel around the input field. A client mixin restores their opacity. The screenshot check samples the four label rows separately, away from the input border, preview and Set button.
* **Global and private Enderthing inventories** share `enderthing:key`. The native opening data identifies the pack's protected inventory slot. Compatibility uses the publisher's locked slot to protect that same item on both sides of a detached session. A block opening supplies no such slot. The fixture deposits the emeralds through the pack and reads the same key through a chest. The original profile seeds a key chest. The desktop profile sneak-uses a configured Ender Key on a vanilla Ender Chest, lifts and replaces the stack, then applies an Ender Lock to the block. It checks the contents again through the converted chest.
* **Ender Chest and Pouch** share `enderstorage:ender_item_storage`. The opening data carries the original frequency and size. The owner name, when present, appears in the window caption. The original screen draws it at the far end of the same row as the title. The fixture deposits through a chest and reads through the matching pouch. A second pouch on the same colors with a player owner must open a separate empty inventory. CodeChickenLib retraces the server player's aim to identify the clicked part. [The initial attempt](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869760055) sent the correct block hit with the player looking elsewhere. Aiming at the chest before use fixed the original interaction.
* Both storage windows keep the native slot grid and use the publisher's quick move. Inventory is an optional window. [An early probe](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870481069) assumed it was already visible. [The next run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871830019) opened it and Shift-clicked before focusing storage. The seven emeralds correctly went to the player’s hotbar. The fixture now opens Inventory as needed and selects the intended destination using Focus. The desktop probe checks the menu type, a unique hit target for every storage cell, exclusion of all 36 player cells from the storage window and server-side stack counts after transfer.

The profiles cover the default Ender Storage capacity. Nondefault sizes, changes to the frequency during an open session, private Enderthing player bindings, multi-user access on a dedicated server, production Forge mappings and complete pack behavior require separate evidence.
