# Native client tools

## Observable

The published 4.4.1 and 5.4.4 screens initialize Normalize results as checked every time. Turning it off and reopening Settings leaves the actual option off but shows a checkmark. Compatibility initializes the checkbox from Observable's own setting during screen initialization. This avoids a synthetic press, overlay reload or second state store.

The hosted `observable` profile uses the registered key, toggles the sampler on and back off, opens Settings, checks for three numeric fields, disables normalization and opens the screens again. Both the underlying setting and checkbox are checked before restoring the option and exiting. The home controls, field alignment, labels and fresh checkmarks match across all four paired reviews. On reopen only the SIU checkbox still reflects the disabled option. Each packaged run at `284ae4584` passed 28 checks with eight captures. The 1.20.1 Fabric original retried a dependency download failure from [52308194716](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52308194716) at `82d34f80c`. The shared Kotlin staging also passed Fzzy Config regressions [52308217587](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52308217587) and [52308223321](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52308223321).

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52308183260](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52308183260) | [52308177396](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52308177396) | [52309579000](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52309579000) |
| 1.21.1 | NeoForge | [52308172082](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52308172082) | [52308166427](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52308166427) | [52309341252](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52309341252) |
| 1.20.1 | Fabric | [52308742580](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52308742580) | [52308189037](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52308189037) | [52309584647](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52309584647) |
| 1.21.1 | Fabric | [52308205810](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52308205810) | [52308200038](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52308200038) | [52309346795](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52309346795) |


This verifies state across screen opens in one session. No profile recording, upload or external link was invoked.

## Toast Control

The publisher installs its own toast manager. The existing Minecraft layer draws above the desktop. Neither the desktop nor a second adapter needs to enqueue or paint a notification. The QA observers normally clear ambient notifications each tick. The two notification profiles let the installed manager handle them. Each sets the system filter for one dispatch, restores the original value in a finally block and checks admission by identity. The blocked frame stays clear. The allowed two-line reminder has the same position, icon and text in-world and over the inventory in all four paired comparisons. Clearing it leaves the current inventory open. Closing returns to the player menu with no carried item.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52319149620](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52319149620) | [52319141785](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52319141785) | [52320478900](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52320478900) |
| 1.21.1 | NeoForge | [52319163966](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52319163966) | [52319156267](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52319156267) | [52320382837](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52320382837) |
| 26.1.2 | NeoForge | [52319122784](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52319122784) | [52319115721](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52319115721) | [52320389656](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52320389656) |


Original and desktop at `f78294d5e`, 18 checks and six captures per desktop. The table covers Forge 8.0.3, the Modrinth 9.0.1 release and ATM11 10.0.0. The ATM10 9.0.1 file has a distinct hash, tested separately in [52319135507](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52319135507) and [52319129143](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52319129143) with comparison [52320395627](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52320395627). This exercise covers the system filter, default display and manager clear path. It does not exercise every notification category or custom key rebinding.
