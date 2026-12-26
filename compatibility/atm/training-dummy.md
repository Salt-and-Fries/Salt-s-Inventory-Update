# Training Dummy

[Training Dummy 1.12.0](../../qa/atm/trainingdummy.py) enters through the spawner item and the placed entity's stick interaction. The ATM11 lock supplies file 10267960. The parallel 1.21.1 port uses file 10267966 outside ATM10. Curios 9.6.1 and 15.0.1 come from the corresponding pack locks.

The [initial 26.1.2 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51893352015) shows the tall empty middle and secondary rim from the automatic crop. The [layout](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/WorkstationWindows.java) keeps the six native armor and hand slots in one column. The right side centers the original control group below the optional accessory grid. The tested body measures 190 by 114 GUI pixels. The same source regions handle the widgets, hit testing and item wells. Neither the player inventory nor the original caption is drawn twice.

| Minecraft and setup | Original | Desktop | Side by side |
| --- | --- | --- | --- |
| 1.21.1 NeoForge with Curios | [51894012489](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894012489) | [51894009243](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894009243) | [51894570325](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894570325) |
| 26.1.2 NeoForge with Curios | [51894018984](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894018984) | [51894015762](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894015762) | [51894573599](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894573599) |
| 26.1.2 NeoForge without Curios | [51894026683](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894026683) | [51894022338](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894022338) | [51894576915](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894576915) |

The captures used `86d7e98bb` and the reviewer used `ba3cc4769`. Each desktop run passed 34 checks and recorded seven frames. The paired states show opening, equipping an iron helmet, changing Per Hit to Total, changing health from 20 to 35, clearing a real glowing effect and reopening. Both sides opened the publisher's settings layer and returned to the underlying menu. The [server checks](../../functional-tests/src/main/java/org/siu/fixture/DummyFixture.java) inspect the entity and player inventory after closing. The 52-slot and 42-slot cases include 36 player slots. The 10 extra Curios slots have their own well art. The gear column, field, buttons and settings icon remain visible without Curios.

These isolated runs used integrated servers. They do not exercise external skin files, more than 40 accessory slots and the resulting pagination, or two different players editing one entity.
