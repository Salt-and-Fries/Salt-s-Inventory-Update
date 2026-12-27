# Crash Utilities

## Inventory ownership

The dashboard and the Players action stay in the publisher’s screens. The latter opens a container with no registered menu type. Its 82 slots represent two people, including two armour columns and two offhand cells. The upper section is the inspected player, the lower section the operator. The older releases use [separate labels](../versions/1.21.1/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/CrashInventoryLabels.java) above each section. The Forge inventory command also selects this viewer when both endpoints have the mod. The NeoForge inventory command opens a four-row chest instead. The Ender Chest command uses three rows throughout. In those chest menus SIU keeps the operator's inventory separate and leaves storage ownership with the command's server menu.

## A second inventory

The [probe](../../functional-tests/src/main/java/org/siu/fixture/CrashUtilitiesFixture.java) saves a synthetic guest in a disposable world under a random UUID and a matching temporary profile. The guest stays offline. Each request therefore exercises Crash Utilities' own fresh load and close-time save. The operator retains 19 gold ingots, iron boots, a spyglass and seven Ender Chest emeralds. The guest starts with 13 iron ingots, a helmet, a compass and three Ender Chest diamonds.

1. Use the Ender Chest command and move all three guest diamonds to the next cell. Close, request again and check both sides.
2. Open the guest inventory by command and move the 13 iron ingots one cell right. Verify the guest inventory after reopening.
3. Send the standard player-view request, move the same stack back left and require the edit to survive another close and reopen. The server verifies each change and checks the original operator inventory. A second live network connection and simultaneous edits are outside this offline case.

## Forge 1.20.1

With 8.1.4 the original [52097333283](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52097333283) and desktop [52097330080](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52097330080) on `15292f80db` completed all three visits. The desktop passed 48 checks and recorded 12 frames. In `cu-guest-view-reopen` the original title crosses the second row of the guest inventory and the operator label falls between panels. SIU shows the synthetic player name and Inventory in the two clear header bands. Both screens show 13 ingots in the restored left cell and retain the correct offhand and armour. This build already saves the guest without Curios.

## Missing Curios

The first two transactions worked in both NeoForge versions. The third exposed two upstream bugs on `15292f80db`.

* 1.21.1 with 9.0.4, original [52097319781](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52097319781) and SIU [52097316101](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52097316101). Closing the guest viewer invoked an absent Curios API before saving. Both servers crashed in `PlayerInvContainer.removed`. The return value of this optional lookup is discarded.
* 26.1.2 with 10.0.1, original [52097326744](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52097326744) and SIU [52097323477](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52097323477). Both servers accepted the change. The saved inventory reopened with all 13 ingots still in the second cell because the publisher put the whole save behind a Curios guard. The failure capture also shows the two correct identities and their distinct equipment.

The server correction is confined to these exact versions with Curios absent. It replaces the unused lookup with an empty optional. In 10.0.1 it also enters the original save branch on close without changing the global Curios flag. The native client check, online-player check, operator access rules and storage calls remain the publisher's. The server runs the fix for this native menu regardless of whether the operator uses an SIU desktop. On `2eb2fc68f`, 1.21.1 ([52098995744](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52098995744)) and 26.1.2 ([52098999512](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52098999512)) each passed 48 checks with 12 frames. In both `cu-guest-view-reopen` captures, the top-left cell holds the restored 13 iron, the lower grid retains the operator's 19 gold, and both equipment columns remain correctly aligned. The longer 26.1.2 title including the possessive suffix also fits the upper header.

## Curios present

The `crashcurios` profile loads only Crash Utilities and the pack release of Curios. Neither release registers a wearable slot on its own. On `2eb2fc68f`, 1.21.1 (original [52099006149](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099006149) and SIU [52099002648](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099002648)) and 26.1.2 (original [52099012600](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099012600) and SIU [52099009198](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099009198)) all failed at the first standard player request. Both releases call `Optional.get()` in `PlayerInventoryRequestMessage.handle` on the assumption that a loaded mod provides a handler for every player.

For these releases and only with Curios loaded, Compatibility checks for an actual handler on the subject of that request after the publisher checks access and resolves the subject. An empty result follows the publisher's empty slot map path. If present, the publisher builds its real slot map as usual. The `crashslots` control loads the pack's Baubley Heart Canisters and requires a nonempty map on the live player before opening the viewer. Both publisher constructors create only 82 player slots even when Curios supplies metadata, so this case checks that the player inventory still works with equipment installed. It does not claim that Crash Utilities can edit Curios slots.

### Final hosted passes on `aab125e1d`

| NeoForge | Curios absent | Curios alone | With equipment | Original with equipment |
| --- | --- | --- | --- | --- |
| 1.21.1 | [52100369842](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52100369842) | [52100373442](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52100373442) | [52100377007](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52100377007) | [52100380336](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52100380336) |
| 26.1.2 | [52100383642](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52100383642) | [52100387549](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52100387549) | [52100391637](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52100391637) | [52100395385](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52100395385) |

All six SIU runs passed 48 checks and retained 12 frames each. Both originals with registered equipment completed all three guest paths with 11 frames each. The paired sheets cover all six guest frames on 1.21.1 ([52101081616](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52101081616)) and 26.1.2 ([52101085674](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52101085674)). For 1.21.1, the original `cu-guest-view-reopen` shows the raw title over the guest grid, while SIU places the actual inspected name in the top header. The SIU `cu-guest-open-reopen` frame shows the command's four-row grid separately. The same 13 ingots are in column two after the command and column one after the viewer edit.
