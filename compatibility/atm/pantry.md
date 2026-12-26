# Farmer’s Delight and Supplementaries

[Pantry](../../qa/atm/pantry.py) selects the [publisher files](../../qa/atm/pantry.json) and the corresponding Moonlight releases. The [Fabric launcher](../../qa/atm/fabric.py) loads Refabricated, a separate port with different artifacts. The NeoForge 1.21.1 profile uses the Farmer’s Delight file in ATM10 8.8. Supplementaries is 4.1.8 standalone and 4.1.7 in the pack.

| Game | Forge or NeoForge | Fabric |
| --- | --- | --- |
| 1.20.1 | Farmer’s Delight 1.3.4, Supplementaries 3.1.45 | Refabricated 2.5.8, Supplementaries 3.1.45 |
| 1.21.1 | Farmer’s Delight 1.3.4, Supplementaries 4.1.8 | Refabricated 3.3.6, Supplementaries 4.1.8 |
| 1.21.11 | — | Refabricated 3.6.16 |
| 26.1.2 | Supplementaries 4.0.4 | Refabricated 3.6.32, Supplementaries 4.0.4 |
| 26.2 | — | Refabricated 3.6.30 |
| 26.3 | — | Refabricated 3.6.32 |

The 1.21.11 Fabric [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918894146) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918890352) both hit a development-only remapper failure before loading the world. Refabricated introduces two cooking enum entries through its class tweaker. The hosted fixture now asks Loom to remap the pinned publisher binary once, verifies both extensions survive in the named namespace and checks that a single copy is loaded. Players install the regular release in a normal Fabric instance. In the passing 1.21.11 pair the ghost pot has the same meal and both signs retain the native editor.

## Cooking Pot

* The [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914383295) and [initial desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914378559) showed the right edge of the meal rim missing in SIU. The white pixel at native x144 is part of the pot in all eight textures. The crop now includes that column while keeping the book button, heat and meal gauges, serving bowl and result in their original proportions.
* Open the real recipe book, search for cooked rice and click its entry with no ingredients. Match the ghost positions and verify that actual slots remain empty. Legacy pot recipes infer a bowl from the result. The newer recipe display shows only rice and result for this recipe. Requiring an explicit bowl ghost [failed upstream](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51915332605) and [on the desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51915336706). The checks distinguish the two displays and still use a real bowl to collect the meal.
* The exterior recipe page can overlap an already open Inventory. Placement preserves a clear position, protects recipe browser space and moves a conflicting page into free space where available. In the 26.3 Fabric pair, `pot-book-ghost` shows two ghosts. At GUI scale 2 the page ends at screen x454, four GUI pixels before Inventory begins.
* Close the book, load rice and an empty bowl by clicking the player and pot slots, observe active cooking and the served dish, then Shift-click the output. Both probes check the integrated server’s inventory and consumption.

## Canvas signs

The two red canvas signs use dedicated screens through 26.1.2. Refabricated for 26.2 and 26.3 renders the dyed board inside the vanilla editors. Both are standalone editors. Use a bare hand on each placed sign, enter “Rice”, close the editor and check that exactly the edited face contains the message on both sides. On 26.3 the probe reads `SignTextSlot.FRONT` and `BACK` through the new API. Compare `canvas-hanging` in the 26.3 pair. The chain, red canvas, text and Done button match. The low contrast between gray writing and dark red canvas is also present in the original.

## Cabinet and food overlays

* Farmer’s Delight opens a vanilla three-row chest from its Oak Cabinet. Its own opener counter checks `player.containerMenu` on a timer. An SIU menu can still be in use when that field points back to the player’s inventory. [StorageOpenersMixin](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/StorageOpenersMixin.java) runs the publisher’s synchronous predicate against visible sessions belonging to the same player. This retains the original tile identity check. The cabinet probe moves a pumpkin pie both ways, hovers the returned pie, requires the localized placeable hint once and checks the server’s actual open block state before and after closing.
* The HUD fixture applies Comfort and Nourishment to an injured player with zero saturation and 14 hunger points. Peaceful regeneration refilled the bar during the [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51920856566) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51920853258) captures. The disposable world switches to Easy while the effects are active and returns to Peaceful on cleanup.

## Supplementaries

* **Safe, Sack and Lunch Basket** retain the publisher’s storage rows. In 1.20.1 both variable-size screens share a menu ID. Later releases separate them. The probes check each block and transfer a single item both ways, with a carrot for the basket. The inventory is a distinct window during the desktop checks.
* **Pulley Block** keeps the open end of the publisher’s coil. On 26.1.2 the [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917411774) has the missing-texture checkerboard at the center. The Compatibility GUI atlas also loads the publisher’s slot directory. The desktop probe checks five sprite identities and transfers a real rope. When Supplementaries delegates the rope tag to Farmer’s Delight, the probe uses that registered item.
* **Notice Board** uses a writable book containing “SIU notice”. On 26.1.2 the [first populated board](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51915784624) emitted a Moonlight picture-in-picture state the native projector could not draw. The adapter preserves the publisher’s drawer, lighting, clip and scale. The original and desktop display the same three wrapped lines. The player can retrieve the book with Shift-click.
* **Cannon** accepts gunpowder and returns it. Selecting the third notch changed the visual meter but [left the server unchanged](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917407859) on desktop teardown. The original screen sends yaw, pitch and power in `onClose`. Its hosted removal now runs the same submission while the authenticated session is still open and suppresses the parent screen close for that submission only. The server check reads the actual block after closure.
* **Present and Trapped Present** keep the gift slot and seal. The ordinary gift uses adjacent source regions so the ribbon starts at native y10 and the paper starts at y15. This keeps the entire bow while leaving the title to the header. The [1.20.1 Forge pilot](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919199221) showed that the original seal packet updated the block but hid the entire desktop, retaining a live session. The [1.21.1 NeoForge pilot](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918782058) also lost the transaction because Supplementaries requires the same menu in `player.containerMenu`. Both native controls now route through [the authenticated session](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/PresentActions.java). Only the note and recipient travel from the client. The server derives the sender, gift and block, then calls the publisher’s update method. Closing the gift must leave Inventory open. Reopening an ordinary public gift and removing the stack must clear the sender and note.
* **Gift reopening** also depends on opener ownership. The [first working seal](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51920683119) stored the text and left Inventory open. Reopening failed. The publisher’s periodic recount could forget the detached user, leaving a negative count after closure. The shared predicate includes Moonlight’s container counter and its Supplementaries 1.20.1 predecessor. The gift probes require the block to report unused after either seal.
* **Standalone editors** keep their original screens. [SupplementaryEditor](../../functional-tests/src/main/java/org/siu/fixture/SupplementaryEditor.java) enters “Rice” on the Speaker Block, Doormat and upper Way Sign, and presses a real drawing cell on the Blackboard. A single oak sign item attaches to a fence first. The 1.20.1 registry path is `sign_post`. The tests check the local edit and server copy after closing. The abstract text holder editor belongs to the mat and sign. `WelcomeMessageScreen` is a startup compatibility warning outside gameplay. It has no menu or desktop inventory.
* **Red Merchant** uses [SIU’s merchant layout](../../docs/markdown/vanilla-merchant-window-restyle-1.20.1.md) and the publisher’s translated red offer label. The original shows seven offers. The desktop shows four and scrolls to the fifth, back and down again. Both probes use that merchant’s actual randomized prices, verify selection, pay, collect the correct result, verify the offer use count and close the session.

## Hosted evidence

Links identify the tested checkout. Check counts and frame counts are for the desktop run. Open the original and desktop captures with the same label to compare them. The 42-check profile predates the canvas probes. The 213 and 214-check profiles predate gift sealing and unwrapping.

| Game and loader | Original | Desktop | Checks | Frames |
| --- | --- | --- | ---: | ---: |
| 1.20.1 Forge | [0bb502713](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919202165) | Pending | — | — |
| 1.20.1 Fabric | Pending | [627c3b9dd](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918241568) | 213 | 35 |
| 1.21.1 NeoForge | [0787ea6df](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921801757) | [0787ea6df](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921798722) | 281 | 45 |
| 1.21.1 Fabric | Pending | Pending | — | — |
| 1.21.11 Fabric | [52a1694e4](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51920486362) | [e6df23b69](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51920679997) | 56 | 10 |
| 26.1.2 NeoForge | Pending | Pending | — | — |
| 26.1.2 Fabric | [44ece6328](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917411774) | [627c3b9dd](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918235306) | 214 | 35 |
| 26.2 Fabric | [cea8941b3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918901850) | [cea8941b3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918898010) | 42 | 8 |
| 26.3 Fabric | [0787ea6df](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921808541) | [0787ea6df](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921805118) | 61 | 12 |

The probes exercise the listed menus with an integrated server. They do not establish arbitrary multiplayer gift recipients, cannon firing, all configurations of variable storage, or every mod-only sign and drawing editor.
