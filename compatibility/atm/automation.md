# Automation consoles

These comparisons use the `automation` and `reference-automation` hosted clients. The reference observer opens the publisher's screens without SIU. The desktop probe uses a real integrated server, a survival player and the production optional registration path. Forge evidence uses mapped Forge QA inputs. Counts describe individual checks and frames.

## Advanced Peripherals

The Inventory Manager is a small detachable card reader. Preserve the reader, its status label, native tooltips and the single card slot. Provide the player's inventory separately. The original first 36 cells are inventory wrappers. The first desktop runs [51318210043](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51318210043) and [51318197021](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51318197021) displayed the wrapped inventory as a second set of machine cells. Registering the existing loader-specific owner resolver for `advancedperipherals:memory_card_container` fixes both layout and gestures. The probes check ownership on the server, insert one card from a player slot, inspect both stores and put it back. Reviewed desktop frames show one inventory and the same card and ownership label before and after insertion.

ATM10's keyboard and glasses use the original CC terminal. The terminal needs exclusive keyboard focus and the server's live computer registration. The fixture binds a keyboard to a running computer, types into that terminal, exits and checks the computer's echoed input. The glasses retain terminal input and both equipment tabs. The Forge pin has the Inventory Manager, without the ATM10 glasses and keyboard routes.

## Super Factory Manager

Keep the Manager and Tunnelled Manager programming interfaces under the publisher's menu ownership. SFM ties its log subscription to the open server manager. Its code editor, example chooser and logs are layered over that same menu. Replacing the parent with a detached machine would leave SFM looking at another active menu during program and log operations. `NativeOnlyMenus` reserves this exact menu. Other inventories remain eligible for SIU.

The fixture opens both blocks. It exercises the disk slot, nested logs, examples and code editor, Escape to the original owner, the server log subscription and cleanup, and the Label Gun's label action. Compared captures preserve the editor viewport, controls and underlying modal stack. The active program test below uses a fresh disk and two barrels. Very large networks and overwriting a preexisting program remain outside this sample. The test barrel and tank helper has no ordinary registered block item and is outside the player-facing scope.

## Hosted evidence

| Game and loader | Original at `c542b14f` | Desktop | Checks and desktop captures |
|---|---|---|---|
| 1.20.1 Forge | [51320769602](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51320769602) | [51319588176](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51319588176) at `0740d5f3` | 69 checks, 11 frames |
| 1.21.1 NeoForge | [51320775783](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51320775783) | [51319581172](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51319581172) at `0740d5f3` | 96 checks, 17 frames |
| 26.1.2 NeoForge | [51320781985](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51320781985) | [51318203718](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51318203718) at `f868422a` | 49 checks, 9 frames |

SFM 4.34.0 is present on each target. The 26.1.2 trial exercises SFM alone. These are isolated clients at GUI scale 2. They do not establish full-pack performance, concurrent multiplayer use or compatibility with every SFM script.

## Ownership and terminal comparison

The [1.21.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950649056) and [SIU client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950645774) at `5e80fc0c1` recorded 20 and 22 captures respectively. SIU passed 118 steps and assertions. The [hosted comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51952063561) at `225e12e64` pairs all 13 Advanced Peripherals views. These use ATM10's Advanced Peripherals 0.8.2a, with CC 1.120.2 selected in both clients. Inserting an unbound card leaves the label empty of player data. Inserting a card bound with the published item action updates the reader to **Owner: Dev** beneath the same single socket. Returning both cards clears the owner on the client and server.

The glasses show **siuglasses** in the terminal and expose one page at a time. The probe clicks the two original tab widgets and installs a Night Vision Module and CC speaker at overlapping positions. It verifies the separate destinations, empty cursor, original held glasses, and both upgrades after closing and reopening. The two speaker captures retain the header, slot cross, side tabs, power button and terminal. The CraftOS messages differ between boots. The bound keyboard shows the same Escape instruction and binding confirmation in the world on both clients. Typing there appends **keys** to **siuqa42** when the original computer is reopened.

### Forge 0.7.48r ownership

The [original client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950642384) displayed a predicted owner on insertion, then timed out clearing it. The [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950639039) timed out earlier waiting for the bound owner. The server consumes the UUID from the item, so a synchronized card stack contains no owner. This publisher build marks storage dirty without publishing that change. Its block entity reader also retains the previous UUID when the update omits it.

The Forge integration is gated to 0.7.48r. It sends a block update only when the publisher changes the owner. Minecraft 1.20.1 turns empty block update tags into a null payload. The manager's update tag therefore carries an explicit clear when unowned. Only the client reads that marker. Saved NBT, program access and server decisions remain under the publisher's control.

The [intermediate Forge build](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51952295892) at `c41895845` shows **Current Owner: Dev** in the same position relative to the socket as the original capture. Removing the card returns **No Owner** with the socket outline and both cards visible in the detached inventory. The server checks agreed. That run then timed out Shift-clicking the first card. Core was testing the placeholder container on wrapped player slots when choosing transfer destinations. An invalid destination could therefore send the item back to another player cell. Routing now uses the same inventory declarations and physical indices as the layout.

At the same revision, the 1.21.1 [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51952299290) passed 125 checks and stages with 22 frames, including Shift-click in both directions and invalidation after replacement by the same block type. The [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51952302827) recorded 20 frames.

## Live factory programs

The paired pilots typed a program into the editor and used Done. On a real cable joining two labeled barrels to the Manager, the program moved seven emeralds and left three dirt behind. The server checked the `RUNNING` state and the disk contents. Reopening showed the same full program with syntax coloring. Taking the disk changed the Manager to **missing disk**. Both clients also typed **intake** in the Label Gun and accepted it with the native action.

| SFM 4.34.0 | Original | Desktop | Desktop checks / frames | Comparison |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge at `3fcf2914c` | [51953881122](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51953881122) | [51953877637](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51953877637) | 55 / 12 | Reopened editor, matching line, Done and Cancel |
| 1.21.1 NeoForge at `d008a5784` | [51952943156](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51952943156) | [51952939166](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51952939166) | 131 / 25 | [Label Gun, Manager, logs, editor](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51953923437) |
| 26.1.2 NeoForge at `d008a5784` | [51952951408](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51952951408) | [51952947165](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51952947165) | 55 / 12 | [Saved and running, disk out, tunnel](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51953926784) |

The `factory-1.20.1` pair isolates SFM from the original AP owner bug. Combined runs still exercise AP. Both sides of each comparison show the same Manager controls, editor margins and disk socket. The native 26.1.2 short-lived **Loaded from clipboard!** message appears even when Done saved the text, and its long caption extends slightly past the box. Peak tick counters vary between runs. Those counters are not benchmark results.

## Quick transfer and replacement

In AP 0.7.48r and 0.8.2a, inserting a bound card consumes its UUID. A generic storage transfer would correctly refuse an item whose data changed. The [Inventory Manager registration](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/InventoryManagerMenus.java) gives AP the actual player slot for its own Shift-click operation and excludes the socket from generic storage sorting. The desktop still checks the original block identity throughout the session.

At `0d8167748`, [1.20.1 Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51954299789) passed 99 stages and checks with 16 captures. [1.21.1 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51954278341) passed 140 with 25 captures, and its [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51954281727) recorded 24 frames. Both SIU clients left three rejected clay balls in their exact player cell, moved an unbound card in and out, repeated with a fresh bound card, and read the owner on both sides after each action. All three cards returned, the owner cleared, and replacing the open manager by a new manager at the same position closed the stale window. The original Forge clearing failure remains recorded above.
