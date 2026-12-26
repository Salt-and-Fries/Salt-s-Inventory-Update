# Security Craft

## Routes and designs

Project 64760 ships 1.10.2.1 for Forge 1.20.1 and NeoForge 1.21.1, 1.21.11, 26.1.2 and 26.2. NeoForge 26.3 uses 1.10.2.1-beta4. The six file IDs in target order are 8336490, 8336498, 8336503, 8336505, 8611828 and 9139293. The 1.21.1 fixture uses ATM10's file lock. Other targets are standalone pins in `qa/atm/security.py`.

`SecurityCraftMenus` opts into publisher construction and preserves the original checks. `SecurityCraftWindows` retains the device artwork, excludes duplicate player cells and uses the original control geometry. The template contains 18 device menu types. Its registration count exceeds the number of player routes exercised below.

| Device | Retained behavior |
| --- | --- |
| Alarm and security sea boat | The modifier opens block and entity module rows respectively. The boat test crouches to edit, checks the exact entity and backing module inventory, then fits a Smart Module. |
| Projector and disguise module | Preserve the negative-X block-state page, property buttons, preview and editor as one composition. The projector's live updates stay with the publisher. On the hosted disguise screen the publisher's save routine runs on actual selector changes. Only its parent screen teardown is suppressed during that save. A replacement selector detaches the previous slot listener. |
| Keycard reader | The card slot and linking control stay in their original positions. Usage and settings messages retain the original codec, validated menu, position and player context. |
| Scanner and trading station | Ghost writes must reach the client display inventory. The scanner's first ten cells and the station's payment and reward cells use the exact block entity and owner. Real payment or confiscation slots remain normal slots. SIU keeps the optional confiscation grid on the right. |
| Laser, trophy system and camera | Preserve directional switches, the projectile list, module hints and lens wells. The directional check requires an installed Smart Module. |
| Block pocket manager and change detector | Keep version-specific controls and history panel. The detector omits the inventory caption before joining the lower strip. |
| Reinforcer, keycard holder and briefcase | Retain mode and contents under the original source stack. The briefcase storage policy excludes the player's cells. |
| Keypad furnace, smoker and blast furnace | Keep the recipe button, cooking area, flame, progress arrow and complete result well under each original menu. |
| Reinforced lectern | Remains the original book interface. |

The server keeps the locked item identity for the three hand-backed containers. The client may have a reconstructed copy. The scanner's browser action is scoped to a loaded, matching, owned block entity and a genuine sample slot. A physical stack remains in the player's inventory when used as a sample.

## Hosted evidence

The first three desktop device runs included scanner sampling, a projected stair block, lens and Smart Module insertions, linking a card and assigning three emeralds as a trade sample. The second set of original runs added the sea boat and changed a stair facing inside the disguise module before closing and reopening it. Run identifiers link to the source artifacts and commit.

| Target | Desktop through trade, `74d7b572` | Original with boat and disguise, `aa983a26` |
| --- | --- | --- |
| Forge 1.20.1 | [51370778925](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370778925) | [51373772274](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51373772274) |
| NeoForge 1.21.1 | [51370763935](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370763935) | [51373765120](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51373765120) |
| NeoForge 26.1.2 | [51370772415](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370772415) | [51373779300](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51373779300) |

The [ATM10 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51372526956) showed faded module hints turning almost white against the world. The Forge trophy image showed the same symptom. On those two versions the publisher draws the hint with half opacity onto an opaque panel. Its default blend settings replaced the destination alpha, so the desktop blended the world back in. `SecurityModuleBlendMixin` preserves accumulated opacity for that upload under the exact hosted owner and restores the publisher's blend settings in a finally block.

The expanded desktop runs cover the real boat modifier path, one module insert, source release and a saved stair orientation. [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51378210049) on `2e3852ba` confirmed south-facing stairs after reopen. Forge constructs the screen before creating its session snapshot, so the observer attaches during initialization and checks the live owner when saving. The new trophy capture also shows the original amber icon. [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51375966969) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51375978629) on `ce207b45` passed before that lifecycle adjustment. Both also canceled a JEI drag, applied a crafting table to the second scanner filter, checked that the original diamond sample survived and verified an ordinary recipe click. The scanner frames retain the full sample stack on the player side.

## Sea boat sessions

At `992122f10` the expanded desktop run passed on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51380406127). On 26.2 [51380380773](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51380380773) and 26.3 [51380390375](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51380390375) the publisher's `CustomizeBlockMenu.stillValid` cast a sea boat's module inventory to a block entity. The two preceding modern releases checked the position recorded at opening, which can outlive a removed boat.

The first fix on 1.21.11 and later validated the live entity, its identity in the player's current world, the publisher's owner check and Minecraft's interaction range with the original four-block allowance. The same rule now lives in `SecurityDeviceAccess` and also covers the two older releases. Forge uses the original eight-block radius. Compatibility must be present on the server for this fix.

All four desktop runs at `a0382918c` passed. They opened a boat using the modifier while crouching, installed a Smart Module, closed and reopened the editor, checked the installed module and removed the boat while editing. Both `security-boat-reopen` and `security-boat-release` passed on [1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869400637), [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869397586), [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869391664) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869394548). The 26.1.2 active frame shows all four sockets, the amber module, the enabled indicator and the external option controls.

## Live device permissions

The original validity checks generally test block type and reach. A block of the same type can occupy the position after replacement. A player can also lose ownership while the menu is still displayed. `SecurityDeviceMenuMixin` now rechecks the loaded block entity's identity and the publisher's access rules on the server before accepting the original validity result. It allows the keycard reader and change detector's authorized guests. The cooking devices still admit players who used a valid code and the public scanner and trading interfaces remain public. Each device retains its own disabled and denylist checks.

At `2b703b11d`, the test transferred a reader to a different owner while a linked card was in the editor. The old menu became invalid and exactly one card returned to the original player. Replacing a projector with another of the same type also invalidated its session. Boat reopening and automatic closure after removal passed on these targets too. See [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872137911) with 205 checks, [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872134555) and [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872141298) with 216 checks each. Changing the owner during the test does not simulate two simultaneous network connections.

### Owner-only storage and selector artwork

Storage modules add ordinary physical cells to the scanner, trading station and block pocket manager. Their constructors choose the slot list based on the current owner and enabled modules. Compatibility closes any menu whose owner access or storage state no longer matches that list.

The 1.21.1 desktop run [51873137863](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873137863) at `9b63c5101` passed 239 checks and saved 29 frames. It installed a Storage Module on a paired scanner, sampled one diamond without consuming the three on the player, fitted a dyed lens, retrieved two gold ingots from the final confiscation cell and verified the transfer on the server. Changing ownership made the expanded scanner close.

The original 1.21.1 fixture initially looked up the expected lens before item registration and timed out in [51873141364](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873141364). With the lookup deferred to gameplay, [51874016599](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874016599) at `6ae3b7ae6` passed and saved 26 frames. The two `sc-storage-active` frames show the same ten sample cells, dyed lens, 27 confiscation cells and final item counts. The desktop keeps the full three-column storage bank beside the controls.

The original selector bevel was a three-sided extension of the old inventory frame. Leaving it inside the new window drew a disconnected outline. The desktop run's `sc-projector-active` and `sc-held-disguise_module-loaded` now show all three stair properties, both page arrows and the 3D preview inside one continuous frame. The disguise reopened with the changed facing.

### Named reader guests and expanded device grids

At `f0ce702f3`, [51874918115](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874918115) on Forge 1.20.1 passed 268 checks with 32 frames and [51874921650](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874921650) on NeoForge 1.21.1 passed 279 checks with 34 frames. Two earlier launches at `7c683e145` failed to compile an unrelated probe before reaching the game. The later launches include its correction.

* The reader first lost its original owner. The server checked that access was invalid, then granted the same player access through an Allowlist Module within the same task. That guest retained the editor. A Denylist Module then overrode the grant, closed the editor and returned exactly one linked card.
* The trading station with a Storage Module placed two diamonds in the bottom-right reward stock slot. The original five payment inputs, two distinct banks of eight stored stacks and sample controls stay together. Combining the banks for sorting would mix payment with rewards.
* The block pocket manager added 56 construction cells after the 36 player slots. Older loaders present the same placeholder inventory for multiple managers. The server now identifies each grid by its manager and sorts only the construction cells. Both runs moved three wall blocks from the final cell into the first using Sort, then Shift-clicked them back into the player inventory. Both expanded menus released on an ownership change.

Reviewing `sc-walls-active` and `sc-walls-sorted` exposed part of the original Inventory caption beside the final row and dropped items from the preceding test. The crop now excludes that caption. The fixture removes old drops before placing the next device. The scanner fixture also uses the underlying contents list. On 1.21.11 and later the publisher wraps that list in a separate container, as [51874425408](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874425408) on 26.1.2 revealed. The server distinguishes expanded storage by comparing the first real cell's backing container to that of the filters. A lens uses its own container.

The expanded scanner, trading station, pocket manager, guest reader and boat checks passed at `a28671be6` on [1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875396096), [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875399487) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875403115), each with 268 checks and 32 frames. On 1.21.1 the updated [51875752720](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875752720) at `70543525d` passed 279 checks with 34 frames. `sc-walls-sorted` confirms the caption fragment and dropped stock are gone. Its [layout tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875748576) passed too.

The 26.1.2 original [51875389349](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875389349) recorded 30 frames at `a28671be6`. Its scanner, trading station and pocket manager respectively had 74, 61 and 92 slots with storage. The pocket manager's `sc-walls-active` revealed a second issue. The required materials list sits next to the player inventory and disappeared with it. The desktop now keeps the heading, counts, icons and hover targets together to the right of the construction grid.

The revised 26.1.2 [desktop capture](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876493300) and [layout checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876489841) at `88095c978` restored the missing panel. All 279 desktop checks passed, yet comparing the screenshots still exposed a stale count. The original showed 51 walls remaining after a deposit of three, while the desktop still showed 54. The publisher recalculates in its slot click handler. Desktop transfers can bypass that handler and share a menu state ID, so an open storage manager now asks the publisher to recount at most once per visible game tick. The hosted checks read the actual panel counts after depositing the three walls and again after Shift-clicking them back.

The six hosted runs at `f341092d8` passed both count checks along with the earlier sorting, ownership and access checks. The 26.1.2 `sc-walls-active` and 1.21.1 `sc-walls-sorted` captures both show 51 walls, 35 pillars and 8 chiseled blocks remaining, with all three icons entirely inside the frame.

| Target | Desktop | Passed checks and captures |
| --- | --- | --- |
| 1.20.1 Forge | [51877585598](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877585598) | 272 and 32 |
| 1.21.1 NeoForge | [51877588603](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877588603) | 283 and 34 |
| 1.21.11 NeoForge | [51877591614](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877591614) | 272 and 32 |
| 26.1.2 NeoForge | [51877594689](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877594689) | 283 and 34 |
| 26.2 NeoForge | [51877597953](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877597953) | 272 and 32 |
| 26.3 NeoForge | [51877601015](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877601015) | 272 and 32 |

## Briefcase and passcode-protected cooking

`keypads` is a separate profile so the original sea boat failure cannot prevent comparison of the four protected menus. It uses a freshly owned device, sets up the code through the original controls, confirms it and waits for actual authorization. Both prompts stay native. Only the authorized menu enters the desktop. The briefcase check deposits an emerald, closes the menu, uses the code again and confirms the stored item after reopening. The desktop also checks the exact source lock and release.

The 1.21.1 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870756476) and [initial desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870759686) furnace captures exposed a missing recipe button. All three cooking devices inherit Minecraft's button at x = 20, outside the old crop beginning at x = 45. A second issue affected menu ownership on older Minecraft. Initializing a hosted furnace initialized its recipe book and overwrote the player's active menu. Core already restored the previous menu when setting up a detached book. That scope now includes initialization and resize of the hosted screen itself.

The [original 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870763240) and 1.21.1 reference runs used `06583c849`. The desktop comparison at `875bdb040` passed 110 checks and saved 27 frames on each of [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871873061), [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871864571) and [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871869284). The owner remained the inventory menu at GUI scales 3 and 2. On every cooking device, clicks opened and closed the book. Coal powered the conversion of cobblestone to stone, cod to cooked cod and raw iron to an iron ingot. The result, consumed ingredients and empty cursor were checked on both sides.

The 1.21.1 `lock-briefcase-loaded` frames retain all twelve cells and one emerald in the first cell. The 26.1.2 `lock-keypad_furnace-lit` frames show the button, flame and result well together. The 1.21.1 `lock-keypad_furnace-book` capture shows the recipe panel beside the furnace without covering the machine. Focused unit checks also passed for [layout](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871884205) and menu restoration on [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871880603) and [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871876924).

The same cooking, resize, menu ownership and briefcase sequence passed at `d48a699f` on NeoForge 1.21.11 ([original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872609959), [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872599123)) and 26.2 ([original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872613632), [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872602779)). Each desktop recorded 110 passed checks and 27 frames.

On 26.3 the old fixture used numeric key codes from earlier releases and stalled at confirmation in [51872617289](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872617289). It now uses Minecraft's symbolic Space and Return codes. At `bda33abab`, the original [51873573351](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873573351) produced 23 frames and desktop [51873569862](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873569862) passed 110 checks with 27 frames. Compare `lock-keypad_blast_furnace-lit`. The desktop fits the complete long title, leaves space for the window controls and keeps the recipe button, flame, progress arrow and result slot visible together.

## Scanner passage, disguise pages and guest access

At `173b105e5`, the original and desktop profiles put the connected player inside the live field between paired scanners. Owner exemption and field collision were disabled for this test. The scanner confiscated all three diamonds and left two gold ingots with the player. Reopening shows the diamond filter sample separately from the actual diamonds in the storage grid. The desktop retains all three storage columns and both mode controls.

The six faces of a brown mushroom block exercise both pages of the disguise editor. The first page contains five controls. On the second page the west face changed from true to false. Returning to the first page, resizing the desktop from GUI scale 2 to 3 and back, and reopening the module preserved the edited block state. The arrows, page counter, sample and preview remain distinct from the movable player inventory.

| NeoForge | Original scanner and editor | Desktop scanner and editor | Keypad guest checks |
| --- | --- | --- | --- |
| 1.21.1 | [51947283148](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51947283148) | [51947279816](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51947279816) | [51947609173](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51947609173) |
| 26.1.2 | [51947290129](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51947290129) | [51947286656](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51947286656) | [51947612571](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51947612571) |

Each scanner and editor desktop passed 305 checks with 41 captures. The `7426236e9` keypad runs each passed 152 checks with 36 captures. After cooking, a second server identity took ownership of each device. The real player received the native challenge and could enter the passcode to reopen. With an allowlist module the same user could open directly. Both routes retained the cooked result in the original output slot and the green recipe button. Adding a denylist entry invalidated the open menu, closed the session and prevented a fresh use from opening either a desktop or a server menu.

The reader checks at `3b805b16f` on 1.21.1 ([51948333548](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51948333548)) and 26.1.2 ([51948336954](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51948336954)) also exercise a fresh unlisted, then allowed, then denied guest. Both show the signature, access levels and Link button on an authorized open. Neither an unlisted player nor a revoked player could reopen the setup menu.

These tests use one connected player and a second identity supplied by the loader's fake player factory. Simultaneous remote clients and full-pack behavior require separate evidence.

## Reinforced lectern

The original menu has its own permission-aware book reader. It stays native in SIU. The player places a two-page book through a normal use action, clicks the page arrow, closes, reopens at page two and uses Take Book. The server verifies the empty lectern and exactly one returned book. The original page numbers, arrows, Done and Take Book controls match the desktop runs. No second inventory or desktop session appeared.

| NeoForge | Original at `1509200d0` | SIU at `5ffdf2307` | SIU checks and frames |
| --- | --- | --- | --- |
| 1.21.1 | [51949042932](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949042932) | [51949278138](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949278138) | 328 and 45 |
| 26.1.2 | [51949046759](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949046759) | [51949281470](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949281470) | 328 and 45 |

## Remaining releases

The desktop profiles at `d6fc3c0f3` each passed 317 device checks with 43 frames and 152 keypad checks with 36 frames. The two pack releases above additionally have JEI transfer checks. The other four use the same owner, unlisted, authorized and revoked cases as the pack releases.

| Target | Original device profile | SIU devices | SIU keypads |
| --- | --- | --- | --- |
| Forge 1.20.1 | [51950398520](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950398520) | [51950395264](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950395264) | [51950422755](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950422755) |
| NeoForge 1.21.11 | [51950405753](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950405753) | [51950402161](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950402161) | [51950426092](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950426092) |
| NeoForge 26.2 | [51950412439](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950412439) failed at boat | [51950409129](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950409129) | [51950429378](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950429378) |
| NeoForge 26.3 | [51950419258](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950419258) failed at boat | [51950415757](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950415757) | [51950432772](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950432772) |

Both newer originals crash the server on the first sea boat modifier action. In each report `CustomizeBlockMenu.stillValid` line 133 casts `SecuritySeaBoat` to `BlockEntity`. The full `reference-security` scenario retains this reproducer. Neither failure provides native evidence for the rest of that release. The desktop checks require the complete boat flow on both releases, including the live editor, reopening with the module still installed and automatic release on removal. The amber Smart Module, active indicator, message buttons and cooldown control in those frames match the positions relative to one another in the working 1.20.1 and 1.21.11 original editors.

On 1.20.1 and 1.21.11 the paired captures show the same second book page after reopening, the filter sample alongside the three confiscated diamonds, and the edited west face on the second page of the disguise selector. The keypad challenge stays native on all four releases. Both authorization methods reopen the cooking panel with the result visible. The briefcase retains the emerald and separates its storage from the player grid.

At `8f0818ebe` the independent `reference-securitydevices` runs passed on [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51951568803) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51951572373). They use the same device, held item and lectern cases without requiring a working native boat. Both pairs show page two after reopening the lectern, the same reader signature and levels, the confiscated stack beside the filter bank and the edited west face. The held module keeps the two page arrows below the sample in SIU and leaves the player inventory separate.
