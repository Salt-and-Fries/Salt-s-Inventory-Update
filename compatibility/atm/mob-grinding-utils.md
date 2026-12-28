# Mob Grinding Utils

The two audited releases have the same five menu faces. Each uses the original opening payload and menu. SIU moves the heading to the title bar and separates the player inventory. The fan and masher need only their work slots and the fan's button. In the other three windows, a second crop keeps the tall right-side controls aligned with the gauge, machine slots and status text. All visible controls use the publisher's hit targets and values.

| Route | Hosted action and state check |
| --- | --- |
| Mob Fan | Toggle area visibility |
| Mob Masher (`saw`) | Pick up one Sharpness upgrade in the player inventory, place it in the real masher slot and verify its count |
| Absorption Hopper | Set the Down output to items, increase Y offset and toggle area visibility |
| Entity Spawner | Increase Y offset and toggle area visibility |
| XP Solidifier | Set push direction to North and switch power on |

The authenticated active menu selects the machine. Controls reject stale block entities, wrong locations, spectator input and invalid button IDs. The Forge release uses four packet discriminators, with world and player checks for the two messages containing those fields. Its native toggles run on the matching block entity. The NeoForge release uses one position and button payload and the original `buttonClicked` handler.

## GitHub evidence

| Release | Original `b0bad47c` | Packaged SIU `7cf4eb73` | Review `89f986fd` |
| --- | --- | --- | --- |
| Forge 1.20.1 file 5131447 | [51347085509](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51347085509) | [51348048749](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348048749) | [51349174839](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51349174839) |
| ATM10 NeoForge 1.21.1 file 6804869 | [51347078443](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51347078443) | [51348055468](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348055468) | [51349181771](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51349181771) |

All four clients passed. [Geometry and message checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51346593420) passed at `8bfb268d`. The six reviewed sheets show matching before and after states, complete control groups, visible area outlines and the detached inventory beneath the masher during transfer. Buttons appear lighter on the desktop, with legible labels in both states. The probes confirm authoritative state after each action. They do not exercise mob spawning, sustained XP conversion, every orientation, latency under multiplayer load or other mods modifying these machines.

## Loaded machines and live XP

The [machine fixture](../../functional-tests/src/main/java/org/siu/fixture/GrindingFixture.java) returns the blade through the masher slots before breaking the machine. In [52122309183](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52122309183) the hopper correctly collected that loose blade along with the three test items. With an isolated source it must now capture three dirt and export all three downward into the barrel. The spawner check inserts the egg, jelly and three upgrades into their own slots and rejects a misplaced ingredient. The solidifier must refuse a mould in the result slot, retain it in the input and convert 1,000 mB of XP into one jelly. The player retrieves the jelly and retains the empty bucket. The area outlines, controls and output remain visible with the player inventory detached.

Both initial SIU clients passed the machine state checks but the tank appeared empty even under a correct tooltip. The original gauge has 192 bright pixels on Forge and 216 on NeoForge. Old comparisons [52201324146](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52201324146) and [52201320334](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52201320334) found zero on the desktop. The first translation restored the correct shape, but [52202198853](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52202198853) and [52202024476](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52202024476) still showed the sky blending through the liquid.

On NeoForge the tank widget and Actually Additions use the same raw quad convention. [Their shared correction](../versions/1.21.1/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/NativeFluidQuadMixin.java) preserves the opaque tank under the animated fluid. On Forge [the inline renderer](../versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/GrindingFluidMixin.java) needs the capture offset at each of its four vertex calls and keeps the publisher's cutout when uploading the batch.

NeoForge original [52197803522](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197803522) at `25d4b0fed` and SIU [52202020408](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52202020408) at `53156d780` passed. Review [52202617846](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52202617846) at `563df41a1` found 216 XP pixels on each side before conversion and none after. All scale pixels matched. The animated liquid had an integer mean channel difference of at most six. The SIU client reported 115 checks and 16 frames.

Forge original [52197811384](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197811384) at `25d4b0fed` and SIU [52202352481](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52202352481) at `563df41a1` passed. Review [52203233059](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52203233059) found 192 XP pixels on both clients for each filled frame and zero on both after conversion. Scale artwork matched exactly and animated fill differed by at most eight in the integer mean channel comparison. The SIU client reported 115 checks and 16 frames. The fixtures do not establish long-term throughput or actual mob spawning.
