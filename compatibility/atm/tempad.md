# TemPad

The 2.3.4 map uses a standalone location manager. The 3.0.4 app chain uses a menu with exactly 36 player slots and an opening context identifying the live device. The [map and editor probe](../../functional-tests/src/main/java/org/siu/fixture/TempadTravel.java) checks that the publisher owns both the manager and location editor. No second inventory or desktop session opens over either view. The 3.0.4 metronome and wallet instead retain their own workstation and card controls in [dedicated windows](../versions/1.21.1/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/TempadWindows.java).

## Saved point and portal

Use the held item, close, reopen and click the add button. Enter `base` in the actual field and submit it. The server must retain the name, dimension and saved position. The fixture moves the player ten blocks away, then reopens the item, selects the saved row and presses the teleport button. It finds the owner’s actual entry portal and places the player at that opening. TemPad alone handles the transition to the saved destination. The checks require the player at the saved point on both sides, an empty cursor, the original item retained, the inventory menu restored and the saved point still present. On 3.0.4 the fixture funds the item through its chronon handler and requires exactly the configured price of one door to be spent.

| Release | Game commit | Original | Desktop (checks / frames) | Paired review |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge 2.3.4 | `e0764ffa1` | [52094381540](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52094381540) | [52094377702](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52094377702) (34 / 7) | [52095437028](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095437028) |
| 1.20.1 Fabric 2.3.4 | `cab4b0654` | [52095125836](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095125836) | [52095122646](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095122646) (34 / 7) | [52096216519](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096216519) |
| 1.21.1 NeoForge 3.0.4 | `e0764ffa1` | [52094374464](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52094374464) | [52094370798](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52094370798) (70 / 11) | [52095129163](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095129163) |

The legacy panel keeps its location list on the right, details and action buttons on the left. The modern device keeps the app strip, new-location map preview, name and colour controls, grouped location list, details panel and button state. Coordinates vary with the starting position. In the paired modern captures the saved name, selected highlight and four-door charge indicator occupy the same positions. The wallet retains its two orange rows and removes the redundant native player strip. The powered metronome keeps the banks, arrows, full meter and lock control. The [earlier interaction record](verification.md#tempad) includes inserting a programmed card and reopening that same wallet.

## Workstation and wallet travel on 3.0.4

On `3e27ffedb` the [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096222946) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096219861) also passed a second journey. The desktop passed 93 checks with 17 frames. The probe inserts the device in the placed workstation, opens Portal Setup through the second half of the block, selects `base`, closes and reopens it, confirms the saved setting and retrieves the device. With a card for `depot` in the wallet it then searches the map, selects the card result and follows the new timedoor. The server verifies a distinct destination, the second payment, the retained card and the restored inventory.

The paired views in [52097519970](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52097519970) show the same saved row, four offset fields, orientation control and available charge on reopen. The wallet search and selected destination remain in their original positions with the orange selection and Teleport action visible.

The original and desktop 3.0.4 clients both logged missing subtitle translations for the timedoor entry and workstation upgrade sounds. These are publisher resource warnings. These profiles use the Overworld and a single player.
