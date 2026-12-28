# Installing SIU in ATM10 and ATM11

Choose the row that matches your instance. Each GitHub Actions download contains the two SIU mods from a successful full-pack client run plus a `SHA256SUMS` file. The Minecraft version in **both** filenames must match your pack. Use the files together from the same run. A branch build can have the same version string as a different build.

| Pack | Minecraft | NeoForge | Java | Core | Compatibility |
| --- | --- | --- | --- | --- | --- |
| ATM10 8.8 | 1.21.1 | 21.1.268 | 21 | `salts_inventory_update-1.21.1-NeoForge-0.1.7.jar` | `salts_inventory_compat-1.21.1-NeoForge-0.1.4.jar` |
| ATM11 1.0.0 | 26.1.2 | 26.1.2.130 | 25 | `salts_inventory_update-26.1.2-NeoForge-0.1.7.jar` | `salts_inventory_compat-26.1.2-NeoForge-0.1.4.jar` |

## Tested downloads

The builds below were played at [`34c944929`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/commit/34c9449292f79093fc47cdadfb291d54ed749c08). GitHub may require sign-in. Artifacts expire on January 11, 2027. These are working-branch builds. They contain no pack dependencies.

| Pack | Two JARs and SHA256SUMS | Full client result |
| --- | --- | --- |
| ATM10 8.8 | [Download for 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52384877632/artifacts/18088816946) | [814 checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52384877632) |
| ATM11 1.0.0 | [Download for 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52384883443/artifacts/18089470515) | [612 checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52384883443) |

## Installation

1. Install the complete pack using your launcher. Keep its normal scripts, configs, resource packs and bundled dependencies. Close Minecraft before adding mods. Back up existing worlds, player data and configuration together.
2. Extract the matching SIU download outside the instance. The `SHA256SUMS` file lists the expected digest of each JAR. On Windows you can compare it with the output of `Get-FileHash -Algorithm SHA256 *.jar` in the extracted folder.
3. Move older copies of the two SIU mods out of the instance. Copy the two new JARs into the instance's `mods` folder. Keep the ZIP, checksum file and test artifacts outside that folder. Single-player uses the same installation for the integrated server.
4. For multiplayer, stop the server and install the same pair into the matching server pack. Give each player that pair for their own client instance. Use the server pack's own dependencies and settings. Client-only UI mods stay on the client. The optional controller companion is separate.
5. Start Minecraft and open a new world or a backup copy. Use the Inventory binding to open the desktop. Run `/saltsinventory help` for the guide or `/saltsinventory config` for settings. Look under **Controls → Key Binds → Salt's Inventory Update** for conflicts.

## First play and upgrades

Open a chest and an inventory, move an item, close the workspace and reopen it. Check the same stack after reconnecting. With a crafting window visible, open a recipe in JEI and try Move Items. Try a machine that has an attached control or upgrade panel. Some editors and pickers intentionally keep the publisher's full screen. See [pack checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/blob/compatibility/atm10-atm11/compatibility/atm/pack-checks.md) for examples.

If an update changes the pack's mod list, check the [version ledger](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/blob/compatibility/atm10-atm11/compatibility/atm/progress.csv) before assuming the same coverage. For a rollback, restore the backed-up world, matching mods and configuration together. If a menu fails, record the pack version, SIU hashes, screen name, GUI scale and opening steps. Include any relevant sanitized client and server log messages.

## Known limitations

The full-pack checks used an integrated server. Dedicated-server testing covered smaller multiplayer scenarios. The GitHub runners used software rendering. Performance on your hardware, especially with shaders, may differ.

Both packs include Oracle Index. Its bundled search libraries target Windows. On Linux the wiki opens but search can be unavailable. The hosted search test used additional Linux libraries that are absent from the SIU downloads. See [the compatibility report](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/blob/compatibility/atm10-atm11/compatibility/atm/coverage.md) for verification scope and limitations.
