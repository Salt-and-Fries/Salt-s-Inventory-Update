# Iron’s Lib

The original inventory audit calls this a shared library. The early pack menu
snapshots also say `automatic`. Neither establishes that the block will open a
desktop session. In [52281403597](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52281403597), [52281381016](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52281381016) and [52281392740](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52281392740) the table
opened its own screen and SIU never got a session. The pinned builds have a
specific fitting workflow and a separate, non-container player statue editor.

## Fitting a helmet

[IronMenus](../irons-lib/src/main/java/com/salts_inventory_update/compat/ironslib/IronMenus.java)
binds the exact `irons_lib:transmog_menu` on the physical sides where the
mod is present. Sorting is off. The 36 ordinary storage slots use SIU
Inventory. The four working armor slots (36–39) and input (40) stay in the
native panel. The armor silhouettes still guide placement when empty.
The title uses the translated block name because the original screen hides
an unresolved inscription table title.

[IronWindow](../irons-lib/src/main/java/com/salts_inventory_update/compat/ironslib/IronWindow.java)
keeps the live character preview, Apply button, decorative rule and three
rows of scrollable styles. The picker sits outside the left edge only while
the chosen style accepts a dye. Its nested hex editor reports keyboard focus
to SIU even though the parent does not list it among its children. In the
paired `iron-hex` frames the text, swatch and selection agree at `#2ea47c`.
The editor accepts the inventory shortcut as text. Reset releases focus.

NeoForge uses normal menu actions. On Forge the original channel sends an
Apply discriminator, menu number and color. Compatibility accepts only this
message for the visible, active and still-valid table owned by a non-spectator.
The publisher applies the style and checks permissions. The hosted developer
identity can select a dyeable style. Production account tiers remain untested.

## Hosted verification

The `irontable` runs at `a043a1966` use upstream files 10346675, 10346678
and 10346683 respectively. Each desktop run has 64 passing checks and 18
captures. The pairs match 17 interaction frames, excluding the final world.
Use the block, pick up the helmet from inventory, insert it, scroll, select
a dyeable style, change and reset its color, recolor, apply, select removal
and apply again. Check the actual style and RGB on both sides. Move the
same helmet through the head slot and back to the bag with an empty cursor.

The other route uses a placed two-block statue with a seeded owner. Change
pose and mirror, close with Escape, verify server state and crouch-use to
reopen. The original pose editor stays native. The fixture does not check
acquisition or skin downloads.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52288994393](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52288994393) | [52288989221](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52288989221) | [52290204674](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52290204674) |
| 1.21.1 | NeoForge | [52288877332](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52288877332) | [52288870371](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52288870371) | [52289739757](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52289739757) |
| 26.1.2 | NeoForge | [52288888968](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52288888968) | [52288883006](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52288883006) | [52289744929](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52289744929) |

