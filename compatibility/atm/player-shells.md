# Player Shells

The Centrifuge and Shell Forge use the publisher's menus. The last 36 slots are the player's on both releases. The 1.21.1 port wraps player slots in NeoForge handlers, so a test based solely on inventory identity would duplicate them. The desktop keeps two Centrifuge slots and one Forge slot. Its 162 × 55 Forge region leaves room for the modern rename field and Save button. The 130 × 54 Centrifuge region keeps both wells and the energy indicator.

## Hosted procedure

The [machine test](../../functional-tests/src/main/java/org/siu/fixture/ShellFixture.java) supplies energy and a blood sample with the player's identity. The yield varies from one to five DNA. Compare the visible stack to the server's exact count and owner. Supply the configured 64 DNA for creation separately. Creation cooldown is set to one tick per percent for this fixture. The charge check requires the full configured energy cost.

The [transfer test](../../functional-tests/src/main/java/org/siu/fixture/ShellTrip.java) places a second forge and completes the top half of the occupied one. It moves the player to the starting position in front of each door. A use on the upper block opens the mod's in-world wheel. The test never moves the player during a switch. Both clients must observe a single, fully ready destination at the correct position, the camera transition, the arrival and the player inventory. Each leg checks the server before setting up another approach.

* Cancel with the middle button. The occupied forge and seven prismarine crystals in player slot 9 must be unchanged.
* Select the new body with the left button. The crystals must leave the active inventory and the source must become the occupied forge.
* Return through the other door. The first body must carry the seven crystals in their original slot. Reopen the occupied forge. On 26.1.2 save the name `Haven`, check the persisted name and exercise the delay before confirming retirement.
* Retire the unused body. Verify zero progress, an empty cursor and empty machine slot. The first player slot in this menu is index 1 and must still hold the crystals.

The 1.21.1 test uses file 8214750 (0.0.11). Its raw block default represents the upper half, so the fixture explicitly uses the lower state from normal placement. The 26.1.2 test uses ATM11 file 10117155 (1.0.2). These are single-player integrated worlds. They exercise one destination in the same dimension.

## Evidence

Both clients ran `23539bc95`. The paired review ran `951db1213` on those images at 1280 × 900, scale 2.

| Minecraft | Original | Desktop | Paired review | SIU checks | Matched frames |
| --- | --- | --- | --- | ---: | ---: |
| 1.21.1 | [52205592528](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52205592528) | [52205588884](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52205588884) | [52206352969](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52206352969) | 74 | 15 |
| 26.1.2 | [52205599606](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52205599606) | [52205596055](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52205596055) | [52206356927](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52206356927) | 78 | 18 |

All six wheel comparisons found zero differing pixels in the destination's 162 × 76 inventory area. Each return preview contained 71 crystal-colored pixels in its first cell, with zero in both earlier previews. The transparent wheel, avatar, armor slots, hearts and hunger sit clear of the inventory grid. Both arrivals return to the world without a leftover desktop. The native chamber animation can be at different points on arrival.

The Centrifuge retains both wells, arrow and power strip. The Forge uses a single centered input before creation. Its progress and action button stay clear of the detached player inventory. The 26.1.2 edit field and Save button fit within the same width. The paired review includes a desktop-only final-world frame outside the matched count.
