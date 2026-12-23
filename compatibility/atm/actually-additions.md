# Actually Additions on ATM10

The [profile](../../qa/atm/actual.py) pins ATM10's 1.21.1 NeoForge release, Actually Additions 1.3.26, and Patchouli for the booklet. Its route table records 27 placed blocks, five held items and the booklet. Multiple blocks intentionally share the same menu. For example the single and double crushers use two slot counts and the Fluid Collector and Fluid Placer use different titles on the same panel.

## Layout and ownership

[ActuallyWindow](../versions/1.21.1/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/ActuallyWindow.java) keeps each original work surface and removes the duplicated inventory. The Coffee Machine water gauge and split or automatic insertion controls remain attached on the left. On the Void Sack the deletion well and filter row use their own regions. The two chargers retain their dedicated equipment cells. The player inventory remains separately movable.

[ActuallyMenus](../versions/1.21.1/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/ActuallyMenus.java) distinguishes native filter cells from storage. A ghost click must preserve its source, but a nested real filter must be returned exactly once. Only the Traveler's Sack's 28 normal cells are sortable. Sack controls require an owned, visible session and the exact locked source stack. The held-menu mixin binds saves to the original stack so changing selected hotbar slots cannot redirect the write. Firework Box retains its original standalone controls. The Crafter on a Stick uses SIU's normal crafting route. The booklet stays in Patchouli.

## Reproduce and verify

* Open each source in the route table. Check the screen or menu, slot count and projected machine cells. On the chargers, check the equipment column as well. Confirm the player inventory cells do not appear a second time.
* Toggle automatic split on the Powered Furnace and Double Crusher, change the Vertical Digger mode, and change the Ranged Collector filter. Verify the server's state after each change.
* Use both sacks, the filter and the blue drill. Check selected-slot locking and release. Test the sack toggles, real nested filter insertion and removal, and ghost samples without consuming the source. Sneak-use the drill, install a speed upgrade, close and reopen. Verify the same upgrade on both client and server.
* Open and leave the booklet, Firework Box and Crafter on a Stick. Confirm no residual session or cursor item.

The [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51342962912) and [initial desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51339673006) passed. [Paired review](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51344171944) showed that both 50-pixel fluid surfaces truncated their titles to the same prefix. A [first adjustment](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51346054891) still clipped the last letters. The adapter now centers the original panel and reserves the measured title and exact compact controls, capped at the publisher's 176-pixel panel width for unusually long names. [The rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51347442736) passed 242 Actually Additions checks and captured 47 frames, including the full displayed titles and drill persistence. These are focused integrated-server interactions. They do not establish every machine's full processing cycle or every language and display scale.
