# ATM10 Creative playtest

## Session

I launched the existing CurseForge instance of All the Mods 10 v8.8 on the player's PC. The title screen reported 539 mods, NeoForge 21.1.268 and Minecraft 1.21.1. I created a separate single-player Superflat world called **SIU Creative QA**, used mouse and keyboard input in the game, and saved the world on exit. I used the in-game `/setblock` command to put a crafting table within reach. No local harness, build or automated suite was involved.

The installed Core 0.1.7 and Compatibility 0.1.4 files matched the SHA-256 hashes of the `5bd1ab70f` playtest pair. The version labels alone do not distinguish these files from newer builds. I left the instance's JARs in place and checked the affected paths against `92a3a62d1` before editing the 1.21.1 sources.

## Findings

| Severity | What I did and observed | Cause and change |
| --- | --- | --- |
| High | Double-clicking an oak log in SIU Creative left nothing to put in the hotbar. I saw the same empty cursor on a Handcrafted Acacia Bench. In the pack's native Creative screen, two oak log clicks gave two logs. | The catalog cleared any occupied cursor. A matching primary click now adds one up to the item's own limit. Shift fills the stack. A different item or different stack components still clear it on primary click. |
| High | Middle-clicking an oak log gave 64. Right-clicking the same catalog cell erased the entire stack. Native Creative left 63. A native secondary click over different wood took two logs down to one. | A secondary click removes one held item. With an empty cursor the catalog supplies the original entry. This is separate from the delete slot and physical inventory clicks. |
| Medium | The native pick-block button left a held log alone. Source inspection found that SIU mouse cloning cleared the cursor and a rebound keyboard pick could replace it. | Both bindings now clone only with an empty cursor. The controller's dedicated direct-to-hotbar action retains its existing behavior. |
| Medium | A second timing problem emerged in code review. A catalog edit arriving before the previous server reply could be discarded. | The first edit is predicted. Further catalog edits wait in the existing mutation queue and use the acknowledged stack. This preserves the order of repeated presses without predicting through unrelated physical inventory actions. |
| Medium | A fast straight drag split 32 logs into 16 and 16 on the hotbar, 64 into 32 and 32 across nine backpack slots, and 60 into 30 and 30 in the Creative survival grid. Three logs across three crafting slots left the middle empty and one log on the cursor. I placed that last log separately. | The client visited only sampled positions. It now checks the intervening slots on a straight drag along one standard row or column. It requires a continuous visible grid, the same window, menu and backing container, and eligible placement at every intermediate position. It respects stack and gesture limits. |

The catalog losses were losses from the Creative cursor. I did not see survival storage spontaneously delete items. The computer-use tool can deliver very sparse pointer events. The drag case shows what happens with a jump between samples, not how often a physical mouse will produce one. Diagonal movements, custom spacing and movement between separate windows still use explicitly visited slots.

## Other interactions observed in the installed pack

- Number key 2 put a full stack on the hotbar. Splitting and double-click collecting across the hotbar and a Sophisticated Backpack recovered all 64 logs. Backpack sorting consolidated two half stacks. Searching for stone hid the logs and clearing the filter restored them.
- I narrowed the backpack to four columns, opened its overflow controls, maximized it and returned through the native Creative screen. The desktop windows were present on the next table interaction. Pressing B from gameplay opened the filled backpack and pressing B away from it closed it.
- Two rapid clicks on a crafting table result consumed two of 32 logs and gave eight planks. Collecting from a backpack ignored the unclaimed recipe preview. Another two clicks on the exposed output with eight planks held gave 16 and left 28 logs. I put the planks in the offhand and cleared the grid. The hotbar then held 29 and 31 logs.
- JEI requested a compatible workstation when the table was closed. With the table open, one transfer followed by a double-click put three logs into its grid from the player's closed inventory. Right-clicking the table again closed it. The shelf was collapsed before exiting.
- In this pack, both Creative screens needed a click inside the search box before entering a query. The compatibility attachment explicitly supports manual focus. I left that behavior intact.

## Verification

The manual session above used the installed build. The GitHub Actions checkout for the changes was `1d4a9785f4f53cbcc598b2dd0507f7e60bdd5e66` on `fix/atm10-playtest`. Counts below refer to the checks and steps reported by each focused profile.

| GitHub run | Result | What the evidence shows |
| --- | --- | --- |
| [Window controls](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/53036114427) | 276 passed, 17 captures | The new checks sent two clicks in the same tick, preserved a held stack on clone, removed one over a different catalog item, cleared on a different primary click, capped at 64 and reduced to 63. Dragging across three hotbar slots put 21 in each. Dragging one of those stacks in reverse across three inventory slots put seven in each. The server confirmed 63 logs and an empty cursor. |
| [Sophisticated Storage and Backpacks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/53036114438) | 158 passed, 29 captures | Left and right drag previews, placement, item totals and authoritative backpack contents passed. This job produced the Core and Compatibility JARs. |
| [Mouse Tweaks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/53036153991) | 99 passed, 7 captures | The released Mouse Tweaks adapter handled collection, Shift transfer, right-drag revisits, exhausting the cursor, wheel input and blocked transfer over a popup. |

These checks do not cover all 539 mods or every input device. I did not install the updated JARs in the player's instance. The exact Handcrafted item, the sparse nine-slot backpack drag and crafting-grid drag were observed on the installed build. The new sparse-event regressions use the shared handler on the hotbar and Creative survival grid.
