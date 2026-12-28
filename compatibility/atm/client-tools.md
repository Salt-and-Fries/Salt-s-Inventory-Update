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
