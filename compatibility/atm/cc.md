# CC: Tweaked

## Release selection

ATM10 8.8 lists [CurseForge file 5714512](https://www.curseforge.com/minecraft/mc-mods/cc-tweaked/files/5714512) for 1.113.1 and ships 1.120.2 in the export's overrides. Both have the same mod ID. The [1.21.1 NeoForge fixture](../../qa/atm/cc.py) restores both files. It requires the pack's NeoForge 21.1.268 and the selected mod version 1.120.2. The `ccnext` fixture stages the independent 1.122.0 release on the same loader. ATM11 1.0.0 has no CC entry. Its 26.1.2 targets are separate optional integrations.

The [full ATM10 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875184809) and [full ATM10 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876421580) both reported `1.113.1` and `1.120.2` as candidates in `atm10-staging.json`, and the loaded module as `1.120.2` in `results.json`. The [earlier failed startup log](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875181418) identifies the selected runtime file as `cc-tweaked-1.21.1-forge-1.120.2.jar`. The candidate array records available versions. It does not establish class ownership, so the current profiles also verify the code source of `ComputerScreen`.

[Release pins](../../qa/atm/cc.json) record the publisher's Modrinth IDs, filenames and SHA-512 digests. These releases use the same `-forge-` filename convention for Forge 1.20.1 and NeoForge on newer targets. Each loader has its own archive. For isolated CC sessions the Fabric runtime is raised to the required API versions 0.116.18 on 1.21.1 and 0.166.2 on 26.3.

| Minecraft | Forge or NeoForge | Fabric |
| --- | --- | --- |
| 1.20.1 | [1.122.0](https://modrinth.com/mod/cc-tweaked/version/YFHKowXT) | [1.122.0](https://modrinth.com/mod/cc-tweaked/version/ShvSkb4Q) |
| 1.21.1 | [1.122.0](https://modrinth.com/mod/cc-tweaked/version/2jhB1Ii4) and the ATM10 pair | [1.122.0](https://modrinth.com/mod/cc-tweaked/version/KN2WFTly) |
| 1.21.11 | [1.117.1](https://modrinth.com/mod/cc-tweaked/version/iIvmFQ8o) | [1.117.1](https://modrinth.com/mod/cc-tweaked/version/IikPYYtH) |
| 26.1.2 | [1.120.0](https://modrinth.com/mod/cc-tweaked/version/AX1iOJxi) | [1.120.0](https://modrinth.com/mod/cc-tweaked/version/D9kw3xjO) |
| 26.2 | [1.120.2](https://modrinth.com/mod/cc-tweaked/version/1U0YeDMe) | [1.120.2](https://modrinth.com/mod/cc-tweaked/version/P99UehrV) |
| 26.3 | [1.122.0](https://modrinth.com/mod/cc-tweaked/version/dNPuF2s9) | [1.122.0](https://modrinth.com/mod/cc-tweaked/version/6Vr5Iwam) |

## Window ownership

[ComputerCraftWindows](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/ComputerCraftWindows.java) hosts the physical printer and disk drive. The printer keeps the entire 160 × 45 area starting at (8, 21). The oversized ink well sits left of a full-height print indicator, with six cells for paper and six restricted cells for output. The disk window centers its 26 × 26 rim under a header wide enough for its title and two controls. Both windows use the separate SIU player inventory. The printer must reject a blank sheet placed in the output tray.

The [publisher's ATM10 sources](https://maven.squiddev.cc/cc/tweaked/cc-tweaked-1.21.1-common/1.120.2/cc-tweaked-1.21.1-common-1.120.2-sources.jar) explain the boundary for [native screens](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/NativeOnlyMenus.java).

- `ComputerServerMessage.handle` checks the player's current menu and its exact container ID. `ServerComputer` sends terminal changes only to viewers whose open menu points at that computer. Detaching a terminal into an SIU session would lose both its input destination and the live stream of screen changes. This also applies to file transfers.
- A standard computer has nine invisible hotbar slots. The off-hand pocket has a hidden input widget and captures the player's mouse. A lectern pocket projects the player's look direction onto the in-world terminal. A printout has one invisible slot plus a server-controlled page. None exposes a standalone storage grid.
- A turtle combines the terminal, two side controls, a selected-slot marker, 16 storage cells and two upgrade sockets with its player inventory. The 54-slot menu remains under CC ownership so the terminal, keyboard and storage actions continue to target one live turtle. This retains the publisher's integrated player grid and prevents a duplicate SIU inventory. Separate desktop movement of this grid would require a different synchronization contract.

## Hosted evidence

The first expanded probes used `3da82ef32`. The [Forge 1.20.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877529739) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877532867) show the same item and complete rim in the disk socket. The [ATM10 dual-file original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877523141) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877519846) retain both printer rows, the oversized ink socket and the full connecting arrow. The original printer and drive report 49 and 37 menu slots respectively. The desktop omits the repeated player rows.

Each desktop passed 86 steps and assertions and produced ten images. The real CraftOS shell echoed text on normal, advanced and command computers and both turtle tiers. The advanced computer reported a click at (6, 4), drag and release at (8, 5) and wheel down at (6, 4). Both turtles moved a stack from the first storage cell to the last. The client and integrated server verified item counts and an empty cursor. These are focused installations. The ATM10 pair tests the two competing JARs together without the rest of that pack.

The [26.3 Fabric pilot](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877526405) stopped at the Gradle profile allowlist before launching Minecraft. The two launchers now share the Python profile catalogue.

### Lectern input and media

The [dual-file run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878996154) on `cf34c5b3a` reported `cc-tweaked-1.21.1-forge-1.120.2.jar%23184!/` as the source of the screen class. Its one failed assertion reproduced a real control defect. With a fixed crosshair on the pocket computer's lectern the terminal received a click at (14, 11) and a wheel event at (13, 10). The unmodified publisher code translated a zero-based hit into a one-based Lua event for clicks but passed the raw cell for scrolling. All twelve release JARs above have the same call in `PocketComputerLecternScreen`. ATM10's older 1.113.1 JAR has no such screen.

[ComputerLecternWheelMixin](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/ComputerLecternWheelMixin.java) adjusts each coordinate at that single client call only if it still exactly equals the raw hit. It preserves the event's direction, an already corrected cell and CC's own ray calculation. A Lua program on the live terminal compares the two events. The [first Forge injection](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51879973595) failed during CC registration. Forge could not load the generated Mixin arguments class. The correction uses the two integer arguments directly. The original standalone captures also exposed a test setup problem on [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878385385) and [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878999403). The native probe now looks up handheld items when equipping them in-world after registration and requires an active server menu.

The 180 passing stages and assertions on the same desktop run included the native command computer, both pocket tiers, off-hand typing, both lectern readers, page turns and a file transfer. The advanced terminal runs a clipboard-pasted Lua receiver, handles a file drop and displays the delivered name and contents. The equipped turtle capture shows both side controls, the selected sixteenth slot, crafting table and pickaxe together. The printed book's second page stays inside the paper and cover. The SIU printer shows the complete white ink-to-output arrow between the well and both paper rows while a page is active.
