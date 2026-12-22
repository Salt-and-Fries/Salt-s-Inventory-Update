# ATM gameplay and visual verification

The branch starts at `a874d400`. A linked check applies to its recorded checkout.
The original audit remains in [targets](targets.csv). [Progress](progress.csv)
records implementations separately from acceptance. Tests run on GitHub-hosted
Linux. Screenshots use Xvfb and software rendering. The Actions artifact retention
period is five days. Do not use software-rendered frame times to predict player FPS.

## Pack integrity

| Revision | Runs | Evidence |
| --- | --- | --- |
| `2e62d98c` | [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51131267662) | Verified export 8.8, 498 downloads, 4,002 override files, 494 JARs, one resource pack and four shader archives. Both CC: Tweaked candidates remain installed. |
| `2e62d98c` | [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51131274759) | Verified export 1.0.0, 324 downloads, 3,292 override files, 317 JARs, one resource pack and six shader archives. |
| `c7c28d33` | [Staging checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51132169301) | The [first check](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51131792407) counted every project as a mod. Now checks 563 distinct mods, two resource packs and six shader projects independently, and rejects damaged or mismatched exports. |
| `adcc908e` | [Worklist](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51135857396) | Original project and target counts, unique identifiers and implementation references. |

## AE2 and terminal addons

ATM11's AE2 26.1.16-beta changed two client methods. The
[first native check](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51130864129)
showed that SIU refused to activate. The two reviewed replacement fingerprints
preserve the publisher's slot background and network tooltip logic. Slot highlights
now use the native callbacks, including custom sizes. The
[updated probe](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51132177812)
at `c7c28d33` accepted both pack releases and both prior build pins, verified
transformed instructions and rejected an altered menu. Client hooks total 60 for
ATM10 and 61 for ATM11. Each has 17 common hooks.

[Addon archives](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51133250024)
at `937b106a` exercised eight files. Added Vacuum Interface and Set Work Area
for both packs, Pulverizer on ATM11, and the MEGA Cells EMC interface on 1.20.1
Forge and 1.21.1 NeoForge. The two legacy universal terminal fragments and the
pattern modifier inventory are inherited includes. Check their full screens in
game. The EMC interface requires the publisher's AppliedE integration.

## Powah

The [shared adapter](../powah-all-targets.md) passed geometry checks on
[26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51131687915),
[26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51131695076)
and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51131702081).
[Control sprites](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51131709624)
also passed on 26.3 Fabric at `58cffa48`.

The [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51132841389)
and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51132848420)
packaged profiles at `37602d60` opened ten menus each via client use, captured
the frames, closed sessions and reopened inventory after resource reload.
The first [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51135149056)
and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51135156991)
native references at `c71e79b7` captured nine frames before a synthetic isolated
cable hit disconnected the native client. The opening buffer lacked a direction.
Check a connected cable with a non-default face before accepting this route.
Reactor construction, Ender Gate attachment and active machine actions need
separate checks.

## Waystones

The pack defaults leave the inventory button off. The enabled fixtures change
only their temporary configs. [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51134586809)
at `4eaa8e8d` passed the native and Character button, selector, server menu,
secondary click, creative offsets and disable/re-enable checks. At GUI scale 2,
the icon sat inside the lower-right corner of the portrait, with the same
two-line tooltip as vanilla. Creative offsets moved it six GUI pixels up and
left. The selector preserved its empty-list feedback. The first
[1.21.1 run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51134578935)
treated lowercase `any` as the name of a destination. That version requires
`ANY` for selection. A named destination has a distinct confirmation screen.

## Full installations

The initial [ATM10 client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51132833701)
at `37602d60` selected CC: Tweaked 1.120.2. The client failed during startup
when Omega Config attempted to register with Architectury. The tail of a crash
log alone cannot establish the initiating failure. Compare early diagnostics
against a matching run with both SIU JARs absent. Neither pack is accepted yet.
