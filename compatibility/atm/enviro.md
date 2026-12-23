# Environmental Core, Environmental Tech and ValkyrieLib

The [isolated fixture](../../qa/atm/enviro.py) uses the ATM10 files for NeoForge 1.21.1 and the publisher's Forge 1.20.1 releases. Although the latter filenames contain `neoforge`, their manifests declare Forge 47.1 or newer. The [registry check](../../functional-tests/src/main/java/org/siu/fixture/EnviroFixture.java) on both originals and desktop clients found exactly six active menu types across these namespaces. Assets and classes for Crusher, Crystallizer and Solar Distiller ship inside Environmental Core, but `ECMachinesModule` registers only three processing machines. The check also requires those three dormant blocks to remain absent.

| Owner and menu | Slots | Verification |
|---|---:|---|
| `envirocore:assembler` | 46 | Keep the five inputs around the central position, result, four modifier wells and stack switch. Change the stack size. Open side configuration and change a face. |
| `envirocore:lens_grinder` | 38 | Check the two visible lens categories, enter a category, select a recipe and change the mode. |
| `envirocore:memory_programmer` | 38 | Check the scrolling category and program rows, select a program and change the mode. |
| `envirotech:void_miner` | 37 | Open the Litherite controller. Retain status, cost, program slot and two exterior buttons. Open Auto and Drops, returning each time to the same active menu. |
| `envirocore:rgb_controller` | 0 | Use the held item. Check the publisher's color panel, close it and verify the item remains in hand. |
| `valkyrielib:info_tablet` | 0 | Use the tablet. Confirm the guide opens directly and closes without a desktop session. |

The [machine templates](../enviro/src/main/java/com/salts_inventory_update/compat/enviro/EnviroWindows.java) keep the original panels, controls and gauges as a group. The 36 player slots stay outside each machine. The 12-pixel tabs remain on the left edge. The controller title identifies the placed tier. In the paired frames the two held tools retain their native layout. The controller check covers one representative of eight tiers sharing the same menu.

[Session routing](../enviro/src/main/java/com/salts_inventory_update/compat/enviro/EnviroMenus.java) accepts only controls offered on the registered menu. The server reuses ValkyrieLib's original block-position and reach checks on the actual open tile before dispatch. Changes to sides are sent while their owner is active because a title-bar close can bypass the vendor's close keys. The checks confirm the server sees side changes before the tab closes, then verify that the real slot is usable again.

Two failures were specific to hosting. [Forge controls](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51353300021) could appear to change without updating the machine. The Forge bridge claims each supported tile message from its own menu or local dialog and preserves the original channel discriminator. Also, the publisher clipped category lists to the physical display, leaving a blank rectangle when rendered into the desktop framebuffer. [NeoForge's initial run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51353293218) accepted mouse actions even with invisible rows. The hosted list now clips through Minecraft's GUI stack. The probe requires painted and contrasting pixels in both the category and recipe views.

## GitHub Actions

| Target | Original | SIU | Paired captures |
|---|---|---|---|
| Forge 1.20.1 | [b295b146](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51350896623) | [3b131d43](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51355129437) | [a7cdf629](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51357838904) |
| NeoForge 1.21.1 | [b295b146](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51350889124) | [3b131d43](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51355137546) | [a7cdf629](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51357393409) |

Both final desktop profiles recorded 130 entries and zero failures in integrated-server worlds. The scope excludes a complete powered mining cycle, automatic construction and demolition, saving a custom color to a linked device, external links and concurrent dedicated-server viewers. To check those gameplay paths, form a loaded miner, assign a program, inspect live drops, and verify the two dialogs after changing GUI scale. Check construction and demolition in a disposable world. Apply an RGB preset to a compatible device and reconnect to verify the saved value.
