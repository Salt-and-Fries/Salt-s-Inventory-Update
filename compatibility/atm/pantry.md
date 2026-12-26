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

## Cooking Pot

* The [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914383295) and [initial desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914378559) showed the right edge of the meal rim missing in SIU. The white pixel at native x144 is part of the pot in all eight textures. The crop now includes that column while keeping the book button, heat and meal gauges, serving bowl and result in their original proportions.
* Open the real recipe book, search for cooked rice and click its entry with no ingredients. Match the ghost positions and verify that actual slots remain empty. Legacy pot recipes infer a bowl from the result. The newer recipe display shows only rice and result for this recipe. Requiring an explicit bowl ghost [failed upstream](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51915332605) and [on the desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51915336706). The checks distinguish the two displays and still use a real bowl to collect the meal.
* The exterior recipe page can overlap an already open Inventory. Placement preserves a clear position, protects recipe browser space and moves a conflicting page into free space where available. In the 26.3 Fabric pair, `pot-book-ghost` shows two ghosts. At GUI scale 2 the page ends at screen x454, four GUI pixels before Inventory begins.
* Close the book, load rice and an empty bowl by clicking the player and pot slots, observe active cooking and the served dish, then Shift-click the output. Both probes check the integrated server’s inventory and consumption.

## Supplementaries

* **Safe, Sack and Lunch Basket** retain the publisher’s storage rows. In 1.20.1 both variable-size screens share a menu ID. Later releases separate them. The probes check each block and transfer a single item both ways, with a carrot for the basket. The inventory is a distinct window during the desktop checks.
* **Pulley Block** keeps the open end of the publisher’s coil. On 26.1.2 the [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917411774) has the missing-texture checkerboard at the center. The Compatibility GUI atlas also loads the publisher’s slot directory. The desktop probe checks five sprite identities and transfers a real rope. When Supplementaries delegates the rope tag to Farmer’s Delight, the probe uses that registered item.
* **Notice Board** uses a writable book containing “SIU notice”. On 26.1.2 the [first populated board](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51915784624) emitted a Moonlight picture-in-picture state the native projector could not draw. The adapter preserves the publisher’s drawer, lighting, clip and scale. The original and desktop display the same three wrapped lines. The player can retrieve the book with Shift-click.
* **Cannon** accepts gunpowder and returns it. Selecting the third notch changed the visual meter but [left the server unchanged](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917407859) on desktop teardown. The original screen sends yaw, pitch and power in `onClose`. Its hosted removal now runs the same submission while the authenticated session is still open and suppresses the parent screen close for that submission only. The server check reads the actual block after closure.
* **Present and Trapped Present** keep the gift slot and seal. The ordinary gift uses adjacent source regions so the ribbon starts at native y10 and the paper starts at y15. This keeps the entire bow while leaving the title to the header.
* **Red Merchant** uses [SIU’s merchant layout](../../docs/markdown/vanilla-merchant-window-restyle-1.20.1.md) and the publisher’s translated red offer label. The original shows seven offers. The desktop shows four and scrolls to the fifth, back and down again. Both probes use that merchant’s actual randomized prices, verify selection, pay, collect the correct result, verify the offer use count and close the session.

## Hosted evidence

Links identify the tested checkout. Check counts and frame counts are for the desktop run. Open the original and desktop captures with the same label to compare them.

| Game and loader | Original | Desktop | Checks | Frames |
| --- | --- | --- | ---: | ---: |
| 1.20.1 Forge | Pending | Pending | — | — |
| 1.20.1 Fabric | Pending | Pending | — | — |
| 1.21.1 NeoForge | [44ece6328](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917415824) | [627c3b9dd](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918238484) | 213 | 35 |
| 1.21.1 Fabric | Pending | Pending | — | — |
| 1.21.11 Fabric | Pending | Pending | — | — |
| 26.1.2 NeoForge | Pending | Pending | — | — |
| 26.1.2 Fabric | [44ece6328](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917411774) | [627c3b9dd](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918235306) | 214 | 35 |
| 26.2 Fabric | Pending | Pending | — | — |
| 26.3 Fabric | [c7f1e5655](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917141823) | [c7f1e5655](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917138254) | 42 | 8 |

The probes exercise the listed menus with an integrated server. They do not establish arbitrary multiplayer gift recipients, cannon firing, all configurations of variable storage, or every mod-only sign and drawing editor.
