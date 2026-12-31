# ATM10 exploratory window and item QA

The target is Minecraft 1.21.1 on NeoForge with SIU Core and Compatibility. The starting revision was `0f89ceafb`. Each experiment uses a disposable world. The tests use focused selections of ATM10 mods, so a pass applies to the named interaction and configuration.

## How the earlier reports guided the investigation

- The sorting, Mouse Tweaks, recipe transfer and Sawmill reports all involved the difference between a visible slot and the inventory that pays for an action. The earlier output fixes at `a320f7ee3` and `0f89ceafb` prompted tests at capacity boundaries and on slots that refill immediately.
- The rapid reopen, duplicated menu, death, upgrade, B key and save/reload reports pointed to confusion between a physical item or block and its current window. The group and backpack changes at `a750e22ac` and `c715fdafd` prompted replacement, relocation, lock and group-membership experiments.
- The Chisel overlay, storage settings, shelf filtering and text entry reports showed why the topmost visible control must own its input. The layout and search changes at `df2575df2` and `5bd1ab70f` led to tests with overlapping windows and editors. The Relics change at `be1947332` suggested checking whether other modded menus expose samples as real items.

These are earlier fixes used as leads. The results below concern this pass.

## Predictions recorded before the player pass

| Risk from previous playtests | Player experiment | Failure signal |
| --- | --- | --- |
| Shift-clicking a saw loses the result when the next craft appears | Give the Sawmill 32 logs and select four planks. Leave only one plank of free space, then try room for five. Repeat with a focused destination and a hidden Inventory. | More logs consumed than full batches received, a stack on the ground, or a replacement output collected as inventory |
| Double-clicking treats a recipe as ordinary storage | Collect planks from a second window while a matching output is ready. Rapidly click the result itself. | Ingredients consumed by collection or a rapid click swallowed |
| Ghost slots in filters look like real items | Try transfers and Astral Space drops on configured samples in a modded window. | A copied sample becomes a real stack, or real items disappear into the sample |
| Backpack B competes with search and vanilla controls | Keep a backpack in Inventory. Type B in a recipe book, then click away and use the backpack key. Switch between a book, shelf and native search. | Unwanted backpack toggle, a movement key escaping an editor or typing in an inactive field |
| Attached controls overlap other windows | Put a recipe book over a stocked chest. Try clicking, Q and number keys in the overlap. Reverse the stacking order and drag across the book. | An item underneath moves, or a covered control captures the top window's click |
| A picker hides an editor but leaves it focusable | Open a Chipped workbench material picker. Press Tab and type while the search field is hidden. | An invisible search changes the result list |
| Linked windows forget members | Leave and return to unloaded chunks without quitting. Compare with replacing a block in place. Try a transient group member and an Inventory plus Character group. | Valid storage stops reopening or an unverified replacement opens |
| Remembered bag identity follows the slot | Move a pinned bag, replace it with a second one and try B via the hovered slot and the default provider. | The first bag loses its layout or the second inherits it |
| Suspended windows disagree with their server session | Interrupt a mounted inventory with another screen and return using E. | First key closes a visually absent window or creates a second session |

## What the player sessions showed

The [Sawmill session](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52992608513) and [backpack session](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52992608654) ran on GitHub at `cc8e03d58`. That revision staged inputs, items and captures around the starting implementation. I used computer use to interact with the hosted clients frame by frame. Each action followed inspection of the previous frame. Both runs successfully recorded the experiments, **including the failures below**. The temporary control workflow and fixture setup were removed before validation.

| Severity | Experiment and observation | Change and verification |
| --- | --- | --- |
| High | Sawmill frames 3–4. I split 32 oak logs, loaded 16, selected the four-plank recipe and Shift-clicked with a single plank of space. The saw went from 16 logs to 15. The player went from 63 planks to 64. Three planks were missing from the transfer. | The native quick move accepted a partial insertion before consuming a whole recipe. SIU now checks the actual player slots before each native multi-item batch for modded recipe menus. The mod still performs each paid craft. GitHub checks both 1 and 5 free spaces, the counts on the server, and the full subsequent run. |
| High | Backpack frames 2–4. I typed B then E in the crafting book. Search read “be”, a bag opened and Inventory closed. | Desktop keyboard ownership now includes book search. Clicking another field or entering camera mode releases the old field. The focused book receives input before backpack, Inventory and controller shortcuts. The hosted regression sends both key and character events with a bag available. |
| Medium | Backpack frames 6–9. Two title drags stopped at the edge of the book. A drag into clear space moved the same window normally. | The active drag, resize or scrollbar gesture continues across the book. The overlap check moves the title across the guide and confirms its final position. |

**Controls that worked.** Two quick clicks on the Sawmill output spent two logs and gave eight planks on the cursor. Typing B in Sophisticated's own search correctly narrowed the bag view without closing it. These were comparison cases.

## Further findings from the two review rounds

The following issues were identified by following the same input, transfer and persistence paths in code. These are distinct from the three live reproductions. Some are preventive fixes for behavior that depends on the installed mod and slot implementation.

| Severity | Affected behavior and underlying cause | Resolution |
| --- | --- | --- |
| High | A take-only custom output could accept a partial directed move and refill from `onTake` before the destination was verified. Rolling back the visible stack cannot undo the ingredient cost. | Require full batch capacity for these directed transfers. If a handler accepts less than advertised, revert before charging inputs. A plain custom output fixture checks both a nearly full hotbar and successful delivery. Ordinary storage and furnace stock retain partial movement. |
| High | A recipe preview can look like matching stock during collection. Display-only filter slots can also look like physical storage to shared gestures and Astral drops. | Exclude recognized consuming previews from matching gestures and registered virtual slots from cross-window extraction, insertion, drag distribution, collection and Astral deposits. Keep native filter interactions. Exercise the saw, Create and Ender IO plus ordinary Relics Q and Ctrl+Q drops separately. |
| High | A book and stocked window could both handle the same coordinate, affecting pickup, Q, Mouse Tweaks and scroll handling. | Use the frontmost painted control for input. Check a chest over and under the book, the server stack, and the controller text-field bounds. |
| Medium | The book's old size cache could disagree with its actual dimensions. Treating the entire left margin as a tab would also block visible cells in gaps. | Use the native widget dimensions, panel, visible category tabs and open overlays. Keep the larger placement margin independent of click areas. |
| Medium | A visible but unfocused book accepts the chat key T. While renaming or typing a Creative search it could take focus from that editor. | Prioritize active Anvil and Creative fields. The Anvil regression types “test” with a visible Character book and checks the output name on the server. |
| Medium | Tab could focus Chipped's hidden search under the material picker. | The open picker consumes focus navigation until it closes. The Mason Table scenario checks that the choice and search state are retained. |
| High | Sophisticated's large upgrade result selector could lose grid-area clicks to the empty-cell handler, and scroll could reach the storage grid. A compact bag could clip the picker. | Give the native selector a modal popup, route input and controller regions to it, and place it within the viewport without resizing the bag. Exercise the real selector with 54 staged results, filtering, scrolling, selection and Escape. |
| High | Links remembered a weak block entity reference beyond the lifespan of its chunk. Simply refreshing that reference could also open a newly placed container. | Allow dormant sources to rebind after a chunk change only with compatible stored block data. Retain the identity check in resident chunks. Reject a replacement barrel in the hosted test. |
| High | Access checks for a double chest could cover just the nearer half, including when restoring a hidden session. | Recheck access and backing identity for both halves. Verify that a denied far half and a locked far half each prevent restoration. |
| Medium | Discarding a temporary entity or item on save could split the two durable storage members it connected. | Preserve the relationships between persistent members when writing the group. Check a temporary bridge, a separate pair and an isolated survivor. |
| Medium | Character had no persistent link endpoint of its own, so a dormant chest could require Inventory to be open first. | Give Character a separate graph node backed by the existing player credential only for link packets. Inventory and Character can have different peers. Verify a three-member group, then remove Inventory and open the chest from Character. |
| Medium | An item backpack was keyed by opening data that included its slot and access route. A moved bag could lose its layout and a replacement could inherit it. | Use the contents UUID for the active item bag and nested bag. Retain the separate lock on the outer stack. Compare the original, replacement and relocated bag, including lock release. |

## Verification history

All builds and Minecraft checks used GitHub Actions. The computer-use viewer displayed hosted frames and forwarded player inputs. Minecraft and the test runners stayed off the local machine.

The first fix revision `676b55dfc59e22493fcd53a87b88a93b8f552452` passed nine focused jobs with 1,408 passing stages and assertions and 180 captures. The jobs were [core](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52994666481), [sophisticated](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52994666542), [disenchant](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52994666329), [wornpack](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52994666454), [workbenches](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52994666397), [backpack](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52994666423), [relics](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52994666354), [create](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52994666967), [framing](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52994666728). The counts include setup, interactions and assertions, and are not a count of unique test cases.

## Packaged checks on the final code

The tested gameplay revision was `5cc3407bbcb116c754efbba98f6629ece5eb96c1`. Each linked run recorded that checkout. The two JARs for playtesting came from the Sophisticated Storage capture job, Core 0.1.7 and Compatibility 0.1.4.

| Hosted profile and evidence | Passed records | Captures |
| --- | ---: | ---: |
| [Create · storage, samples and native controls](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52995672019) | 397 | 48 |
| [Disenchanting · blocked output and conservation](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52995671049) | 61 | 9 |
| [Ender IO · filter editors and sample slots](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52995739708) | 302 | 33 |
| [Equipped backpack · release, replacement and reopen](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52995670998) | 37 | 7 |
| [FramedBlocks · crafting and extraction](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52995670934) | 117 | 14 |
| [Mounted and portable backpacks · separate ownership](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52995739758) | 58 | 11 |
| [Rechiseled · item, shapes, search and recipe overlay](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52995739687) | 79 | 17 |
| [Relics · research, satchel and Astral drops](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52996672209) | 121 | 17 |
| [Sawmill and Chipped · capacity, collection and picker](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52995670951) | 163 | 23 |
| [SIU windows · books, Anvil, overlaps, plain outputs and links](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52995670885) | 252 | 17 |
| [Sophisticated Backpacks · keys, identity and result selector](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52995671078) | 135 | 16 |
| [Sophisticated Storage · grid, upgrades and linked sessions](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52995670967) | 158 | 29 |
| **Total** | **1,880** | **241** |

Each profile is counted once. “Passed records” includes both scenario stages and specific assertions. The screenshots provide separate evidence for visual review.

### Intermittent Relics failure

**Open, medium severity.** The [first Relics run on this revision](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52995671072) timed out at `relics-denied`. Right-clicking the locked satchel should have picked it up. The screenshot still showed it in Inventory, with an empty cursor and no detached sessions. The stage had already confirmed the correct slot under the pointer. The remaining 60 stages did not run on that attempt.

The [unchanged rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52996672209) passed all 121 records, including `relics-denied`, `relics-restore`, the chest drops and the final Astral inventory count. Only this successful attempt is included in the table. Relics 0.12.14 updates retention every 20 player ticks. SIU requires an unchanged clicked stack for older inventory revisions. The failed log did not include the before and after revisions, so a timing collision is a hypothesis. The inventory checks and test assertions remain intact.

To investigate a recurrence, enable SIU detailed console logging, return from a Relics research page, then repeatedly right-click a locked satchel and place it back. Record the click time and player-menu revisions, whether the pointer hit the bag, and whether the server reported a state mismatch. Keep this separate from right-clicking an unlocked satchel, which should open its overlay.

## Scope and remaining playtests

- These are focused Minecraft 1.21.1 NeoForge scenarios. The full ATM10 pack, every combination of add-ons, other loaders and physical controller input were outside this run.
- For a live chunk unload, link two containers well outside spawn, close them, move beyond simulation and view distance until those chunks unload, return without quitting and open each end. The automated reconnect and resident replacement checks cover different transitions. A container replaced with the same type at the same position while unloaded or offline has no persistent per-block identifier in the saved link data.
- If an older group included Character, open both members together once to establish the server relationship. Old slot-based bag layouts cannot be safely assigned to a particular bag after a swap. Re-pin or re-link the intended bag once.
- The hosted test for the native selector uses staged choices. In a full pack, try a real converter upgrade with several pages, filter it, choose a result, then consume the ingredients. Confirm only the chosen recipe runs.
- Repeat Q and Ctrl+Q in Astral Space over a real slot and a sample-only mod filter in the same play session. The separate filter and satchel runs do not cover their combined stack of mods. Slot protections rely on adapters correctly identifying virtual cells.
- With a mounted inventory and a portable bag open, interrupt play with the quest screen, dismiss it and use E. Check that a single copy of each retained window returns and that closing the portable bag leaves the mounted contents intact. This exact three-mod transition remains a manual check.

