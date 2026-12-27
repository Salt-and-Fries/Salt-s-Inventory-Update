# Torchmaster

The [lantern profiles](../../qa/atm/lantern.py) exercise three different routes. Only one opens a menu. [TorchVolume](../../functional-tests/src/main/java/org/siu/fixture/TorchVolume.java) uses the crosshair and block interaction for both the Mega Torch and Dread Lamp, then checks the publisher's active range display at the placed position.

* **Forge 20.1.9 on 1.20.1** has no Feral Flare Lantern menu. The [release](https://www.curseforge.com/minecraft/mc-mods/torchmaster/files/5849456) still needs its world overlays. An empty-hand click enables the volume and location marker. Using red dye changes the color and leaves the dye intact on the server. Sneaking and using the empty hand again removes both markers. The native messages remain visible with SIU.
* **21.1.13 on 1.21.1** opens a standalone settings screen for each light. The player enables the overlay, selects the next color, confirms, returns to the world, reopens the settings, disables the overlay and presses Escape. The check requires the bound light position, range, selected color, volume and location flags to agree with the live overlay. Each release also opens and closes the player inventory while the overlay is active. These controls require no SIU container session.
* **Feral Flare Lantern on 1.21.1** uses [LanternWindow](../versions/1.21.1/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/LanternWindow.java). The slotless window moves the translated title to the frame and keeps the original description and eye button. Both eye toggles go through the publisher's menu and return the server to its initial value. Closing releases the session.

## Hosted results

All captures used `8c0d39456`. The [reviewer](../../qa/atm/FrameReview.java) at `e8c5c1b13` compared the corresponding original and SIU states.

| Target | Original | SIU | SIU checks / frames | Comparison |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge | [52087846378](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52087846378) | [52087849695](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52087849695) | 36 / 10 | [52089566286](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089566286) |
| 1.21.1 NeoForge | [52087853046](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52087853046) | [52087856814](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52087856814) | 50 / 19 | [52089569960](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089569960) |
| 1.21.1 Fabric | [52087860685](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52087860685) | [52087864091](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52087864091) | 50 / 19 | [52089573532](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089573532) |

The measured controls and caption masks matched exactly. Each Forge message had 3,348 ink pixels on enable and recolor, and 1,540 on hide. Both 1.21.1 editions retained 792 title pixels in each lantern state and 3,280 caption pixels in each settings view. The reviewer uses rendered text shades after the [first comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089106719) searched for the wrong white and gray. World views check the presence of the colored overlay on both clients. They do not require identical animation phases. Inventory overlay frames are additional SIU checks.
