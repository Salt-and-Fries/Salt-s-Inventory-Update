# Immersive Engineering

This integration covers the ATM10 1.21.1 NeoForge build (12.4.2-194, Curse file 6733669) and 1.20.1 Forge (10.2.0-183, file 6206989). The upstream screen still owns its metal textures, gauges, filter slots, tooltips and controls. The desktop supplies a title, player inventory and window chrome. Block, cart, equipment and formed-structure opens use the original factories. The registration and optional JEI paths are in `compatibility/engineering`.

## Single blocks, cart and equipment

- `engineering` places both crates, crafting table, circuit table, logic unit, item and fluid sorters, item batcher, toolbox, workbench, cloche and both turrets. It opens a crate minecart through entity interaction. The actual open uses the wooden crate type. Its 12 iron ingots and session closure on entity removal are checked separately.
- The item batcher's filter, mode and color controls make real server changes without consuming the copper sample. The NeoForge crate editor keeps a name ending in “ 42”. Host bounds include the turret add row, workbench blades and equipment lid while excluding the original player tray. Held item names take precedence.
- The handheld toolbox, maintenance kit, revolver and paired speedloader/revolver use actual held-item opens. The two-cylinder case needs both hands protected. Core's `DesktopItemSources.registerMultiple` validates the complete group before acquisition and releases it as one session. Individual source registrations continue to use the same ownership checks.
- The first NeoForge probe [51347428774](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51347428774) disconnected at the circuit table. IE's open callback serialized a null value before the first broadcast and its ordinary updates have no window address. For registered detached IE menus alone, omit IE's open callback, initialize its fields before reading them, then forward the publisher's computed dirty entries through session-addressed fragments. Drop the listener on close. Native opens keep their ordinary path. A charged circuit table, client update and listener ownership are checked in game.

## Multiblocks and JEI

- `iefactory` builds the publisher's structure palette, forms each machine and interacts through block use. Both releases exercise coke oven, alloy smelter, both blast furnaces, assembler, squeezer, fermenter, refinery, arc furnace, automated engineer's workbench and mixer. NeoForge adds shelf, radio tower and chunk loader. The shelf side switch normally sits beside the player inventory. It now sits immediately below the two crate banks. Switching from a 27-slot front crate to an empty back displays the translated empty state.
- [51354359679](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51354359679) and [51354351640](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51354351640) exposed two-pixel crops on the automated workbench and mixer. The adjusted panels retain the full final row and suppress only the conflicting inventory labels. The assembler recursion and mixer output controls are exercised on the server.
- `iejobs` adds JEI. A real transfer button calls IE's own assembler handler. The server checks visibility, cursor state, slot type, count and a single pattern bank before applying any item samples. The first jobs at [51356738977](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51356738977) and [51356748419](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51356748419) transferred a nine-iron pattern but opened recipes on a catalog drag. The assembler, item batcher and both sorters now explicitly advertise ghost input. The assembler scenario checks canceled drag, application to a second tray, ordinary recipe click and a stale transfer after close. Other profiles remain runnable without JEI.

## Hosted evidence

Runs are listed as original and desktop. The captures were compared by layout and state, including the held-item screens, shelf side switch, machine controls, JEI catalog and filled pattern.

| Profile and build | Forge | NeoForge |
| --- | --- | --- |
| engineering, 77842f2e | [51353751034](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51353751034) and [51353764670](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51353764670) (203 checks) | [51353743467](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51353743467) and [51353757602](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51353757602) (207 checks) |
| iefactory, b374efb3 | [51356764119](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51356764119) and [51356731477](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51356731477) (139 checks) | [51356755638](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51356755638) and [51356724579](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51356724579) (179 checks) |
| iejobs, original 253a2004, desktop 22c256bf | [51355561643](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51355561643) and [51358721040](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51358721040) (47 checks) | [51355547156](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51355547156) and [51358727434](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51358727434) (47 checks) |

The early Forge runs in the table above used the hosted development remapper, including the signature metadata handling needed for the original signed archive after [51345155384](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51345155384). They do not prove a production-obfuscated Forge install. These are focused integrated-server runs at one display size. They do not cover every recipe, every fluid/filter state, long-running production cycles, dedicated multiplayer or a complete pack playthrough.

## Immersive Energistics

File 6131911 adds four items to AE2's main tab through `BuildCreativeModeTabContentsEvent`. It uses the two underlying mods' wire and grid systems without a separate connector menu. The `mewires` pair at `077456c1c` loads the beta alongside ATM10's Immersive Engineering 12.4.2-194, AE2 19.2.20 and GuideME 21.1.22. See original [52358580957](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52358580957), desktop [52358574681](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52358574681) and paired review [52359842123](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52359842123).

The desktop recorded 102 checks and 22 captures. Compared the populated AE2 tab, search results, owner labels, hotbar placement and JEI for ME Wire Coil, Dense ME Wire Coil, ME Connector and ME Relay. The regular and dense coils can both match the same phrase. The check uses the actual registry identity to select the intended result. Each transfer reaches the server, and each R lookup shows the corresponding shaped recipe and result tooltip. The evidence covers the UI. It does not measure AE2 network throughput or wire physics.

## Alloy production and storage

At `33a174602` the formed alloy smelter takes one gold ingot, one silver ingot and one coal from player inventory. The observer waits for heat and at least half of the real recipe time, using the same four synced values as the native flame and arrow. It leaves the timer alone. The fuel and arrow are visible while both inputs are still present. Two electrum ingots appear on the right, then in the first player cell on collection. Server and client require all four station slots and the cursor to be clear with the exact two ingots in inventory. This is a single completed batch, without a continuous automated supply. Both pairs were reviewed at `a9f6fabc3`. Forge ran the installed 47.4.0 client with the signed original. The SIU profiles reached 154 checks and 18 captures on Forge, 194 and 22 on NeoForge.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52375932764](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52375932764) | [52375926358](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52375926358) | [52377346871](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52377346871) |
| 1.21.1 | NeoForge | [52375920671](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52375920671) | [52375914042](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52375914042) | [52377224870](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52377224870) |


## Mobile crate names and installed builds

The NeoForge minecart is a menu provider for another object. The screen uses the provider's title as the initial value for its editable crate name. Its thirty-character limit truncates the vehicle name, and the native field can then send an unintended write on initialization. In [52382274670](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52382274670) the server accepted **Freight 42** but reopening showed the truncated vehicle title again.

The server handler's `openingTitle` hook defaults to the provider. Only the editable IE cart opts into the name of the actual inventory owner. It reads the crate from the authoritative menu before the initial snapshot. The vehicle still supplies the original interaction, source identity and removal check. No extra packet or client name cache is needed. The desktop labels the storage by its contents' name, so the vehicle's own name is independent. Forge has no editable row and keeps its normal vehicle title.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52375665945](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52375665945) | [52383854014](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52383854014) | [52385186454](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52385186454) |
| 1.21.1 | NeoForge | [52376988532](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52376988532) | [52383848594](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52383848594) | [52384861044](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52384861044) |

The Forge 47.4.0 client uses the installed, signed mod. The desktop at `22147976f` passed 203 checks with 24 captures on Forge and 217 with 27 captures on NeoForge. The fresh NeoForge cart stays unnamed after the first open. Type **Freight 42** in the editor, close and reopen. Compare `ie-cart-edit` and `ie-cart-reopen` for the saved text, the new window label, the unchanged twelve ingots and the empty cursor. Removing the entity closes the session. The original has the same narrower brown edit field, with the long default title clipped. The charge gauge, batcher controls and fixed crate editor were checked separately.

### Recipe transfer and samples

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52376963161](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52376963161) | [52380990236](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52380990236) | [52382280190](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52382280190) |
| 1.21.1 | NeoForge | [52376975668](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52376975668) | [52381016889](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52381016889) | [52381928890](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52381928890) |

Both desktop runs at `90ef37066` use the player lookup route. The three rows of iron ingots appear in the first pattern on the left. The detached inventory stays clear of the transfer button and the server verifies the filled pattern. The item batcher accepts a dragged ghost sample, releases it on cancellation and keeps the real item. The Forge run additionally verifies [JEI 15.20 favorites and sorting](jei.md#bookmark-and-sort-controls-across-jei-releases). Its earlier [52375671784](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52375671784) and [52375677997](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52375677997) failures exposed unremapped mouse fields and rectangle methods in the observer.
