# Mouse Tweaks

## Input ownership

Mouse Tweaks contributes gestures to existing inventories. The [optional Core mixins](../../versions/1.21.1/fabric/src/main/java/com/salts_inventory_update/mixin/client/mousetweaks) expose the desktop through the publisher's custom container interface. The input bridge resolves the visible slot at the pointer. It distinguishes physical slots from virtual recipe or filter cells and hides covered targets. Player storage remains a transfer destination when its own window is closed. The desktop keeps the server authoritative across multi-click drags and temporarily suspends the handler during camera movement, window operations, popups or pointer capture. Compatibility does not add another screen or a second gesture handler.

The [release pins](../../gradle/mouse-tweaks-targets.json) match the full SHA-512 digests for [ATM10 file 5637846](https://www.curseforge.com/minecraft/mc-mods/mouse-tweaks/files/5637846) and [ATM11 file 7840778](https://www.curseforge.com/minecraft/mc-mods/mouse-tweaks/files/7840778). Neither pack export provides a Mouse Tweaks config override.

## Packaged Core checks

The hosted `<minecraft>:<loader>:mouse-tweaks` profile exercises the released mod on a vanilla chest and a custom API window in a client with an integrated server. Checks include collecting matching stacks, Shift-dragging, revisiting a slot with the right button, stopping at an empty cursor, fractional wheel movement, closed inventory transfers and respecting disabled options. The crafting burst checks that one remaining recipe makes one table, leaves all 20 unrelated stone in place and clears the cursor. The 1.20.1 targets also check rejection of a batch containing a stale slot reference.

| Target | Publisher release | Packaged Core | Passing stages and assertions |
| --- | --- | --- | ---: |
| 1.20.1 Forge | [2.25.1](https://modrinth.com/mod/mouse-tweaks/version/7JVXOe3K) | [b95a4f925](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51937873783) | 91 |
| 1.20.1 Fabric | [2.26](https://modrinth.com/mod/mouse-tweaks/version/mjuG4AYd) | [90b0b94d5](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885509494) | 91 |
| 1.21.1 NeoForge | [2.26.1](https://modrinth.com/mod/mouse-tweaks/version/9I21YYxf) | [b95a4f925](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51937876996) | 89 |
| 1.21.1 Fabric | [2.26](https://modrinth.com/mod/mouse-tweaks/version/ylmBQ38A) | [b95a4f925](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51937880103) | 89 |
| 1.21.11 NeoForge | [2.30](https://modrinth.com/mod/mouse-tweaks/version/bSiQNj2W) | [90b0b94d5](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885513180) | 101 |
| 1.21.11 Fabric | [2.30](https://modrinth.com/mod/mouse-tweaks/version/i1duwnJl) | [511bdc58e](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887843191) | 101 |
| 26.1.2 NeoForge | [2.31](https://modrinth.com/mod/mouse-tweaks/version/Vd1fgVcT) | [b95a4f925](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51937883202) | 101 |
| 26.1.2 Fabric | [2.31](https://modrinth.com/mod/mouse-tweaks/version/EBIKCzuP) | [511bdc58e](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887846690) | 101 |
| 26.2 NeoForge | [2.31](https://modrinth.com/mod/mouse-tweaks/version/rokwij6O) | [90b0b94d5](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885516580) | 101 |
| 26.2 Fabric | [2.31](https://modrinth.com/mod/mouse-tweaks/version/jOiTBIaB) | [511bdc58e](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887850184) | 101 |
| 26.3 NeoForge | [2.31](https://modrinth.com/mod/mouse-tweaks/version/f4tPRGDq) | [90b0b94d5](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885519828) | 101 |
| 26.3 Fabric | [2.31](https://modrinth.com/mod/mouse-tweaks/version/LeMuMhLv) | [511bdc58e](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887854699) | 101 |

All four `b95a4f925` runs follow the wheel precedence fix. Their packaged reports identify the released mod, Core JAR and seven captures each. They verify server item conservation, ordinary transfers, disabled wheel input and the single crafting output. The 26.1.2 run also checks bundle selection and restoration. Older versions exercise the Artifice item selector separately below. In the Forge 1.20.1 artifact the sanitizer replaced one stage name with a redaction marker. The separate `batch-invalid-source-rejected-before-first-click` assertion and packaged job result remain visible.

The [earlier 1.20.1 Fabric gameplay check](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50893358670) and [26.2 Fabric Raised pairing](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50893442961) are historical evidence. The table tracks fresh gameplay for this review.

The `<minecraft>:<loader>:mouse-tweaks-absent` profile skips publisher fixture preparation. It checks the staged mode and the loaded mod list, requires the optional adapter to be absent, and confirms normal pickup, return and Shift transfer to the hotbar on the integrated server. The [1.20.1 Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883823908) and [26.3 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883827187) runs on `8c2d2cb89` each passed 28 steps and assertions. Both recorded `-Absent` in the packaged command and no Mouse Tweaks release in the loaded modules.

## Selecting item contents

The [Artifice comparison](artifice.md#selection-with-mouse-tweaks-installed) showed an unwanted transfer of seven bullets on a single wheel event. The [desktop wheel handler](../../versions/26.1.2/fabric/src/main/java/com/salts_inventory_update/client/InventoryDesktopScreen.java) now lets a filled bundle or registered item selector claim the gesture before Mouse Tweaks. The ordinary chest check exercises the same wheel in that session. The 1.21.11 and 26.x Core profiles also insert five stone into a bundle, select them, move away, extract them and check the final inventory and cursor on the server.

The follow-up 1.20.1 runs at `43f0bc650` on Forge ([51941408142](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51941408142)) and Fabric ([51941412299](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51941412299)) each passed 91 checks. Both explicitly reject the stale batch before processing its first click.

## Pack behavior

The pack probe uses the actual Sky Stone Chest and its existing 32 dirt. The wheel moves three items into the player inventory and brings all three back. A right drag revisits the first slot and leaves stacks of two and one with 29 on the cursor. The remaining stack goes in the third slot. A left drag collects all 32 back to the cursor for the ordinary inventory transfer. The client waits for acknowledgments and the integrated server verifies the three chest cells, player count and cursor after each action.

The [ATM10 8.8 hosted run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883282324) at `5cdda0a69` loaded Mouse Tweaks 2.26.1 and AE2 19.2.20. The SIU phase passed 255 stages and assertions with 41 captures, including all 15 wheel and drag checks. The `pack-mouse-split` frame shows two dirt and one dirt in adjacent cells with 29 visible on the cursor. The [ATM11 1.0.0 run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883285905) on the same commit loaded Mouse Tweaks 2.31 and AE2 26.1.16-beta and passed 103 stages and assertions with 16 captures. The same 15 checks and split-stack frame confirmed matching behavior. Both full-pack runs predate the item-selection priority change. See [Artifice](artifice.md#selection-with-mouse-tweaks-installed) for focused evidence on `90b0b94d5`.

The harness drives the released mouse callbacks and the desktop wheel handler. Physical hardware input, remote network latency and custom mod settings remain outside the pack checks.
