# Environmental Core, Environmental Tech and ValkyrieLib

The [isolated fixture](../../qa/atm/enviro.py) uses the ATM10 files for NeoForge 1.21.1 and the publisher's Forge 1.20.1 releases. Although the latter filenames contain `neoforge`, their manifests declare Forge 47.1 or newer. The [registry check](../../functional-tests/src/main/java/org/siu/fixture/EnviroFixture.java) on both originals and desktop clients found exactly six active menu types across these namespaces. Assets and classes for Crusher, Crystallizer and Solar Distiller ship inside Environmental Core, but `ECMachinesModule` registers only three processing machines. The check also requires those three dormant blocks to remain absent.

| Owner and menu | Slots | Verification |
|---|---:|---|
| `envirocore:assembler` | 46 | Keep the five inputs around the central position, result, four modifier wells and stack switch. Change the stack size. Open side configuration and change a face. |
| `envirocore:lens_grinder` | 38 | Check the two visible lens categories, enter a category, select a recipe and change the mode. |
| `envirocore:memory_programmer` | 38 | Check the scrolling category and program rows, select a program and change the mode. |
| `envirotech:void_miner` | 37 | Open each of the eight controller tiers. Retain status, cost, program slot and two exterior buttons. Open Auto and Drops, returning each time to the same active menu. |
| `envirocore:rgb_controller` | 0 | Use the held item. Check the publisher's color panel, close it and verify the item remains in hand. |
| `valkyrielib:info_tablet` | 0 | Use the tablet. Confirm the guide opens directly and closes without a desktop session. |

The [machine templates](../enviro/src/main/java/com/salts_inventory_update/compat/enviro/EnviroWindows.java) keep the original panels, controls and gauges as a group. The 36 player slots stay outside each machine. The 12-pixel tabs remain on the left edge. The controller title identifies the placed tier. In the paired frames the two held tools retain their native layout. Each tier opens the same menu with its own placed controller as owner.

[Session routing](../enviro/src/main/java/com/salts_inventory_update/compat/enviro/EnviroMenus.java) accepts only controls offered on the registered menu. The server reuses ValkyrieLib's original block-position and reach checks on the actual open tile before dispatch. Changes to sides are sent while their owner is active because a title-bar close can bypass the vendor's close keys. The checks confirm the server sees side changes before the tab closes, then verify that the real slot is usable again.

Two failures were specific to hosting. [Forge controls](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51353300021) could appear to change without updating the machine. The Forge bridge claims each supported tile message from its own menu or local dialog and preserves the original channel discriminator. Also, the publisher clipped category lists to the physical display, leaving a blank rectangle when rendered into the desktop framebuffer. [NeoForge's initial run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51353293218) accepted mouse actions even with invisible rows. The hosted list now clips through Minecraft's GUI stack. The probe requires painted and contrasting pixels in both the category and recipe views.

## GitHub Actions

| Target | Original | SIU | Paired captures |
|---|---|---|---|
| Forge 1.20.1 | [b295b146](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51350896623) | [3b131d43](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51355129437) | [a7cdf629](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51357838904) |
| NeoForge 1.21.1 | [b295b146](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51350889124) | [3b131d43](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51355137546) | [a7cdf629](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51357393409) |

Both final desktop profiles recorded 130 entries and zero failures in integrated-server worlds. The scope excludes a complete powered mining cycle, automatic construction and demolition, saving a custom color to a linked device, external links and concurrent dedicated-server viewers. To check those gameplay paths, form a loaded miner, assign a program, inspect live drops, and verify the two dialogs after changing GUI scale. Check construction and demolition in a disposable world. Apply an RGB preset to a compatible device and reconnect to verify the saved value.

## Eight Void Miner tiers

The expanded fixture at `ccb223b95` visits Litherite, Erodium, Kyronite, Pladium, Ionite, Aethium, Nanorite and Xerothium. Each placed controller opens with one program cell and its cost, progress and unformed status. Both Auto Utility and Minable Drops must return via Back to the same controller without duplicating or retiring the owner. The original client checks the same screen and menu objects. Both SIU runs recorded 208 checks and 41 captures each.

| Target | Original | SIU | Panel and tab comparison |
|---|---|---|---|
| Forge 1.20.1 | [52115045703](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52115045703) | [52115041058](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52115041058) | [52117775542](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52117775542) |
| NeoForge 1.21.1 | [52115053362](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52115053362) | [52115049679](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52115049679) | [52117778978](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52117778978) |

The original [52115992930](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52115992930) and [52115988799](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52115988799) comparisons measured 14 different pixels inside the crossed tools on every tier. The 48×48 construction sprite occupies six GUI units, or 12 pixels at scale two. The center of every output pixel falls between four source texels. A translated drawing can sample a different one. The reviewer now requires every sample from **each** client to match a possible texel from the same locked ValkyrieLib archive, with the game's `position_tex_color` alpha cutoff and the correct pixel from the underlying nine-slice button. The 14 differences on each icon were all explained by these boundaries. The remaining tabs, gauges, status and both dialogs matched exactly. Earlier machine side and recipe checks remain desktop-only. These unformed controllers do not exercise a powered mining cycle.

## Fabric 1.20.1

The [4.0.4.0 Fabric release](https://modrinth.com/mod/58d5Rm2F/version/DeN9TEO5) includes an Information Tablet model and translation. The entry point loads the library modules and finalizes consumers' creative tabs. It has no tablet registration. The `editors` clients at `b96e246e1` both loaded ValkyrieLib and checked the live item, menu and creative tab registries. None has an entry owned by this namespace. The eight frames exercise the adjacent libraries. They do not represent a Fabric port of the Forge Environmental machines.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Fabric | [52361688280](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52361688280) | [52361682134](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52361682134) | [52362669420](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52362669420) |

