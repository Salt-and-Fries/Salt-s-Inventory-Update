# Lootr storage

[Hosted routes](../../qa/atm/lootr.py) use the ATM10 and ATM11 files on their corresponding NeoForge versions. [Separate releases](../../qa/atm/lootr.json) cover the other targets. Each version uses the publisher’s normal chest, barrel and trapped chest blocks. IDs start with `lootr:lootr_` on 1.x and `lootr:` on 26.x. All twelve archives place trapped chests on the same Lootr chest inventory and opener implementation. The trapped block reads the current opener count for its signal strength.

The original screen on the two pack versions is the vanilla three-row chest. The 1.21.1 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51204190025) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51922329437) show the same nine-by-three grid, visible stack counts and unmodified item icons. The desktop moves the title into its header and puts the player inventory in a separate window. Item placement varies with the generated loot. Compare the contents between the first and second opening in the same run.

## Ownership and interaction

* An ordinary player right-click opens the publisher’s player-specific storage. Lootr checks the active player menu during its periodic recount. [StorageOpenersMixin](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/StorageOpenersMixin.java) lets the publisher check visible desktop sessions for that player, restoring the previous menu before returning. No extra client or server inventory is constructed by the integration.
* The [fixture](../../functional-tests/src/main/java/org/siu/fixture/LootrFixture.java) places the real block and supplies a vanilla dungeon loot table. It records all 27 cells, takes the first populated stack, checks the cursor, moves the stack to an empty player cell, closes and reopens. Both client and server must retain all untouched cells and the same looted stack. The client must keep the opened marker. The server must report exactly one physical opener during use and none after closing.
* The extended probe checks all six redstone faces on the trapped chest after each opening and closing. One viewer should produce signal strength one, with direct signal one only when the query direction is UP. The closed block should have no signal. The server’s current player menu must remain the normal inventory outside synchronous desktop actions.
* The owner check reads the publisher’s saved inventory for the authenticated UUID and requires exact identity with the chest’s backing store. A previously unopened UUID must have no stored inventory. This checks the mapping without spawning a second player. It does not establish two-client concurrency.

In [the 1.21.1 NeoForge trapped chest](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51923231478), taking string from the upper-left cell empties only that cell on reopen. The other stacks stay in place, the title still says “Chest” and Lootr’s “Surprise!” advancement appears. The server checks include two zero and two one redstone states. This run predates the direct UUID lookup.

## GitHub evidence

Counts below refer to the desktop captures. Runs with 70 checks and six frames cover ordinary chest and barrel pickup, markers, persistence and opener counts. They precede the trapped chest and direct UUID checks.

| Game and loader | Original | Desktop | Checks | Frames |
| --- | --- | --- | ---: | ---: |
| 1.20.1 Forge | [04f760fc5](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51898321337) | [04f760fc5](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51898311342) | 70 | 6 |
| 1.20.1 Fabric | Pending | [04f760fc5](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51898314667) | 70 | 6 |
| 1.21.1 NeoForge | [4b589a564](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51204190025) | [3b38fc777](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51923231478) | 107 | 8 |
| 1.21.1 Fabric | Pending | [04f760fc5](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51898318235) | 70 | 6 |
| 1.21.11 NeoForge | Pending | [500db625b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897340064) | 70 | 6 |
| 1.21.11 Fabric | Pending | [500db625b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897343341) | 70 | 6 |
| 26.1.2 NeoForge | [4b589a564](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51204196419) | [a99b5ec8d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206131965) | 70 | 6 |
| 26.1.2 Fabric | Pending | [636af051d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899192560) | 70 | 6 |
| 26.2 NeoForge | Pending | [636af051d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899196463) | 70 | 6 |
| 26.2 Fabric | Pending | [636af051d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899201696) | 70 | 6 |
| 26.3 NeoForge | Pending | [500db625b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897346472) | 70 | 6 |
| 26.3 Fabric | Pending | [500db625b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897349664) | 70 | 6 |
