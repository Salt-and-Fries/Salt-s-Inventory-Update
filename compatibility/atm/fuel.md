# Fuel Goes Here

## Who chooses the slot

The publisher changes Shift-click in the standard furnace menus and,
on 1.21.1, in Iron Furnaces. A fuel can also be smeltable. Its tag,
the current contents of the fuel slot and its remaining capacity all
matter. SIU should send the same click through the authorized target
menu while the item is still in the separate inventory.

The earlier implementation invoked `quickMoveStack` once. The Forge
[52069521766](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52069521766) and NeoForge [52069527845](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52069527845) desktops at
`dcf9a067a` passed the empty, full and incompatible cases, but left
one oak log in the player inventory when the fuel slot had room for
only two. Both the client and server recorded that error. Compare
`fuel-partial` in original Forge [52069524968](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52069524968) and original
NeoForge [52069530867](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52069530867). In each original, Shift-click fills the
fuel stack to 64, then moves the last log to smelting input.

[FuelRouting](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/FuelRouting.java)
opts those three menu types into the existing native gesture policy
when Fuel Goes Here is present. The server still checks the authorized
session, source lock and matching player slot. It calls
`menu.clicked(QUICK_MOVE)` so the menu can re-evaluate its routing after
a partial fill. The handler doesn't implement a second fuel test or a
custom retry loop. Iron Furnaces already uses that gesture policy for
its wrapped player slots. Its partial case passed on the initial run.

## Comparison fixture

The same [test-only tag](../../functional-tests/fuel/forced_fuels.json)
adds oak logs to the publisher's reloadable forced fuel set on both
clients. This lets the test drive a known dual-use item without changing
pack recipes. [FuelTransfer](../../functional-tests/src/main/java/org/siu/fixture/FuelTransfer.java)
seeds exactly three items in main inventory slot 9 and a dirt block in
the output slot. Blocking output keeps fuel counts stable. Each transfer
checks the item types and counts, output, empty source and cursor on
both clients and the integrated server.

| Frame suffix | Start | Expected result |
|---|---|---|
| `forced` | Oak logs and empty fuel | Three logs in fuel |
| `normal` | Birch logs and empty fuel | Three logs in smelting input |
| `full` | 64 oak logs in fuel | Input gets all three, fuel stays full |
| `other` | Five charcoal in fuel | Input gets all three, charcoal stays at five |
| `merge` | Four oak logs in fuel | Fuel increases to seven |
| `partial` | 62 oak logs in fuel | Fuel reaches 64, input gets one |

Use `fuel-` for vanilla and `fuel-iron-` for Iron Furnaces. Smoker
and blast furnace controls use ordinary coal. Forge 1.20.1 uses file
4579966. NeoForge 1.21.1 uses pack files 6003423 and 7034259.
The latter mixin explicitly excludes generator and factory modes.
The comparisons show the input above the fuel, output on the right,
a detached player inventory and an unobstructed recipe button on the
vanilla machines. On the Iron Furnace the settings gear stays attached
to the left. These interactions cover ordinary machine mode and routing,
without a cooking cycle or tests of all modded fuels.

## Hosted comparison

The first policy change corrected NeoForge [52070413059](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52070413059)
at `1d5fe4507` (122 checks, 20 frames), including the Iron Furnace.
At that revision Forge [52070409879](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52070409879) put birch logs in fuel.
The 1.20.1 server honored the native gesture policy on the source
menu only. That missed the furnace when the click originated in the
detached inventory. The directed path now resolves the matching
physical inventory slot in the authorized target, using the same
lookup as the five later versions. Its native menu receives the click.
Forge [52071917334](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071917334) at `dd0717fd1` passed 82 checks with
13 frames. In both final desktops the server and client agree with
the original. The `normal` frames show three birch logs above an empty
fuel slot. The `partial` frames show one oak log above a full stack.

The 1.20.1 native role tests run from the Fabric test source set even
for the shared server code used on Forge. The original Forge selection
[52071909363](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071909363) discovered no tests. The mapped Fabric run [52072684492](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072684492) at
`9a873a122` passed seven tests with no skips. The packaged Forge furnace
regression [52071920303](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071920303) at `dd0717fd1` passed separately.
