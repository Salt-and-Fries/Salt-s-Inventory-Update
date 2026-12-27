# Aether II

The two supported NeoForge releases have separate hosted configurations. Minecraft 1.21.11 uses file 7927552, Aether II 1.0-alpha.2.1, Nitrogen 1.2.12 and Cumulus 2.0.11 on NeoForge 21.11.42. Minecraft 26.1.2 takes Aether II 1.0-alpha.4.2, Nitrogen 1.3.5 and Cumulus 2.0.15 from the ATM11 lock. The earlier 26.1.2 reference could not verify the 1.21.11 branch.

## Layout and input

The eight physical workstations use the publisher's menu, renderer and widgets. Each template maps one connected piece of the 176-pixel atlas into the window. The check on machine slot count and bounds protects against using old coordinates after an upstream layout change. The native inventory label, player slots and hotbar stay out of that projection. Inventory opens separately, with the 100 by 22 Guidebook control attached under its lower edge. The attachment uses the publisher's inventory callback, follows the dragged window and releases the player and button when hidden or closed.

The Skyroot table made a crafting table from planks, the Holystone Furnace smelted iron and the Artisan's Bench selected a stone recipe and delivered its result. Each SIU case checked the server after collection. On the Bench the real input, list, scrollbar and result fit above the separate Inventory. The Arkenium Forge keeps its text field, input, socket array, hammer, tier strip and both material slots in one window. The name test typed in the field and confirmed the change on the server.

## Processing and recipe placement

Both clients grant the recipe, open the book with the machine button, select the visible recipe and compare the current input, carried item and inventory with server state. They return the ingredient, reload it by hand and provide fuel through the actual menu. Each machine runs at normal speed and reaches one third and two thirds progress before collection. The checks read the same progress methods used by the native artwork.

| Machine | Input and fuel | Expected completion |
| --- | --- | --- |
| Holystone Smoker | Beef and coal | One cooked beef |
| Amber Hourglass | Zanite shears and golden amber | One Zanite gemstone in the center output, both sides empty |
| Altar | Orange and ambrosium shard | One enchanted orange at the end of the connected path |
| Alkahest Purifier | Irradiated holystone and an Arkenium alkahest canister | Holystone, irradiated dust, the empty canister and two remaining levels of solution |

| Minecraft | Original | SIU | Compared |
| --- | --- | --- | --- |
| 1.21.11 | [51930162102](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930162102) | [51930285179](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930285179) | 178 desktop checks and 38 frames |
| 26.1.2 | [51930159091](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930159091) | [51930155782](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930155782) | 178 desktop checks and 38 frames, [paired sheets](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931136632) |

The native book remained on the left in the compared captures, including the tab strip and active recipe. The projected Hourglass filled from both sides, the Altar path connected to the result and the Purifier retained the green gauge and separate dust output. The comparison covers one complete recipe per machine in the isolated clients.

## Forge and equipment

Pressing the Forge hammer can send rename, upgrade, insert-charms and sound messages. The original renderer updates its preview immediately. Previously the first outstanding desktop request blocked the later messages from that same click. The preview showed three completed tiers and no remaining materials, but the real socket rejected a charm. This occurred in [51931679551](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931679551) on 1.21.11 and [51930927861](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930927861) on 26.1.2. All four channels now use the existing ordered session handler. Each request still requires the matching live Forge, a valid player, a nonempty input and, for upgrades, a tier affordable with the current materials. A closed session cannot deliver a late queued request to another window.

The reruns used a Skyroot Shortsword. Selecting tier three and pressing the hammer consumed seven Arkenium plates and four Corrobonite crystals. The server had to accept Damage I in the new weapon socket before the actual insertion. Another hammer click locked the charm. Taking the sword cleared all 11 machine slots, left one sword with that charm embedded and no loose copy. The three completed tier markers, empty material wells and filled top-left socket match the original captures.

| Minecraft | Original at `561a95fb6` | Desktop at `a64eebf2b` |
| --- | --- | --- |
| 1.21.11 | [51933388851](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51933388851) | [51932887830](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932887830) |
| 26.1.2 | [51933392390](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51933392390) | [51932891359](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932891359) |

Both desktops passed 205 checks with 45 frames. Equipment and Discovery are the two active Guidebook tabs in these releases. The glove test equipped Zanite gloves, visited Discovery, returned to Equipment and moved the gloves back. The original game remembers Equipment on Escape. The native observers reopened Inventory, verified the restored book, clicked the book's own Inventory button and checked normal Inventory again after a resource reload. The yellow Alpha Info icon belongs to the book and remains alongside its Inventory button.

Equipping the gloves also unlocked another recipe for a Zanite gemstone. [51930931155](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930931155) showed that unavailable conversion first in the Hourglass. Both clients now use the same craftability flag that determines the native red background to choose the available shears conversion.

## Returning to a moved inventory

Both [1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934593287) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934596802) reproduced an unexpected switch to vanilla Inventory when leaving the Guidebook. The original callback opens that screen before restoring the carried item and sending the server its return request. Compatibility now waits until the callback has finished. It resumes a retained survival inventory only when the negotiated desktop and publisher cursors are both clear and no inventory mutation is pending.

| Minecraft | Original | SIU at `a2072b09b` | Desktop evidence |
| --- | --- | --- | --- |
| 1.21.11 | [51933388851](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51933388851) | [51935562518](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935562518) | 230 checks and 52 frames |
| 26.1.2 | [51933392390](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51933392390) | [51935566157](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935566157) | 230 checks and 52 frames |

In each comparison, **Guidebook** is the publisher's only extra inventory button. Both native Equipment pages show the same two player views, equipment slots, crafting wells, two tabs and yellow Alpha Info control. The latter still opens its **Alpha Info** tooltip. Clicking Guidebook while carrying gloves on the desktop left them on the cursor and the button visibly disabled. Putting them down restored the button's hover outline. The empty return placed the button at its prior dragged coordinates.

Taking the gloves inside the book before clicking **Inventory** kept the publisher's own carried-item transition. The standard screen showed exactly one pair on the cursor. Putting it back into the original cell cleared the cursor and left one pair in player storage, as confirmed on the server. This exception keeps the publisher's server-side item transfer intact. The comparisons used the two isolated release sets. They do not measure coexistence with every inventory attachment in ATM11.

## Sentry Crate

A Sentry Crate opens a vanilla three-row chest. Its server counter drives
the block's `OPEN` state. The publisher checks whether the player owns
this crate or a containing double inventory. `StorageOpenersMixin` runs
the same check against visible detached windows. It retains no player
or menu between checks.

The 26.1.2 original [52030647008](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030647008) (41 frames) and desktop [52030643570](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030643570)
(245 checks, 53 frames) at `8affcfad6` both show the three native rows,
the full Sentry Crate title and five diamonds in the lower-right well.
The desktop header controls fit above the first row. Moving the five
diamonds to the first well kept the block open with one opener. Closing
returned the count to zero and cleared the open state on the client
while retaining the items. This trial exercised a single placed crate.

The 1.21.11 NeoForge original [52034471652](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034471652) and desktop [52034467870](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034467870) at
`593073be2` repeat the open, transfer, recount and close checks. The
desktop recorded 245 checks and 53 frames. The `sentry-crate` comparison
in [52035368188](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035368188) retains the title, three rows and the lower-right stack
of five with the desktop controls on the right of the header.
