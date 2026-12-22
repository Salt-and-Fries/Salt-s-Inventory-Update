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

## Initial full installation failure

The initial [ATM10 client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51132833701)
at `37602d60` selected CC: Tweaked 1.120.2. The client failed during startup
when Omega Config attempted to register with Architectury. The tail of a crash
log alone cannot establish the initiating failure. Compare early diagnostics
against a matching run with both SIU JARs absent. Neither pack is accepted yet.

## Cross-mod findings in the two full packs

Earlier evidence below is retained for the exact checkout that produced it.
Each entry covers only the interactions described. Any required rechecks on
newer commits remain open.

- [ATM10 startup](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51138203412) and [ATM11 startup](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51132826364) both failed
  inside Advanced AE's injection into the AE2 crafting CPU menu. The earlier
  Architectury message appeared later in the failure. SIU was replacing a
  method's instruction list while retaining linked nodes. Mixin kept the old
  list and encountered 108 or 104 elements before the added instructions.
  SIU now detaches each original instruction and repopulates the original list.
  [Both releases](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51139133933) passed the cached-list and addon injection
  probe at `37465096`.
- The [ATM11 native reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51138453971) at `6d00505a` and
  [ATM11 with SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51139124975) at `37465096` entered a flat world, opened
  inventory, moved a stack from an AE2 Sky Stone Chest, opened an ME Drive,
  a Sophisticated Storage barrel and a Powah Furnator, reloaded resources
  and reopened inventory. SIU's run recorded 348 loaded modules including
  the observer. Observer elapsed times were 385 s native and 342 s with SIU.
  These are single runs on different machines with different observers. They
  do not establish a frame rate or a speedup. The original inventory's
  Aether II Guidebook and TrashSlot buttons were absent from the SIU frame.
  FTB's controls were visible. Check JEI availability through SIU's own window.
- The [first ATM10 reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51135142758) reached the world, and the
  [second](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51138447774) reached inventory. JEI delayed the render loop past
  the former step deadline. The [first ATM11 reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51135136263) had
  the same problem on resource reload. The observer checks readiness before
  timing out and allows five minutes for full-pack loading work. Ordinary
  actions still have a 45 s deadline.
- Both original addon profiles at `b341e6ba` captured the supplied block
  lists on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51140215441) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51140223599).
  The [style checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51140796630) at `3bad5544` include Advanced AE.
  Opening the [Reaction Chamber](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51140788622) exposed a separate missing
  AE2 Addon Lib fluid update packet. This is a server crash and remains
  a release blocker until its packet and live menu are verified.

## Inventory controls

[Waystones 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51136245433) at `080ef016` passed its 24 checks with
`ANY`. The native icon, empty-list feedback and offsets matched the intended
survival and creative layouts. Neither pack enables that setting by default.

[FTB 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51138154124) and [FTB 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51138161115) at `024d64cd`
each recorded 33 FTB checks and seven sidebar captures. The 4 by 3 grid and
Map tooltip matched the native controls. The editor expanded with Inventory,
cancelled pending selections and ignored release outside the grid. Opening
the real FTB Chunks map and returning restored Inventory. A furnace without
Inventory did not get a duplicate sidebar. [Shared checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51138186876)
cover the registration and placement paths. Other provider screens and
restricted server commands need direct checks.

[Sound button geometry](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51140623865) and [CC workspace geometry](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51140611134)
passed at `102acd4d`. The first gameplay run for Extreme Sound Muffler
[failed to compile](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51140599519) after a partial harness edit. The new
probe is a sibling of the Waystones probe. Its behavior still needs to pass.

## CC: Tweaked

[Native CC](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51141475647) at `f220a0cf` tested both ATM10 JARs side by side.
The selected release is 1.120.2. The printer keeps the oversized 26-pixel
ink rim, two six-slot trays and the entire 25 by 45 printing animation.
The disk drive retains its own 26 by 26 rim around one slot. The shared
[upstream source archive](https://maven.squiddev.cc/cc/tweaked/cc-tweaked-1.21.1-common/1.120.2/cc-tweaked-1.21.1-common-1.120.2-sources.jar)
defines the slot coordinates and terminal ownership. ComputerServerMessage
requires the live player menu and ServerComputer sends terminal updates only
to that menu. Force the native terminal route while validating a safe way
to detach the turtle grid. Test the actual echo and item route before
acceptance. Pocket modes, printout pages, uploads and paste remain open.

## Sophisticated Storage and Powah

- Hosted tanks passed on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51138786237), [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51138794855),
  [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51138170964) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51138179127). The first two also exercised
  the netherite upgrade rail and empty-cursor tooltip. A pump switch was
  detached on the opposite edge. The [updated 26.1.2 test](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51140811619)
  checks alignment, disable and re-enable against the server. Moving menus
  require separate entity and settings checks. The [six-version check](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51140097813)
  found a mapping mismatch in the horse panel. The correction uses the
  existing loader accessor.
- [Powah 26.2 native](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51137430300), [hosted](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51137446446),
  [26.3 native](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51137437052) and [hosted](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51137454623) at `dc2e537f`
  passed on the real connected south arm. See the
  [frame review](../../functional-tests/atm-reference/README.md) for all
  20 comparisons. The unconnected synthetic click is retained as a
  separate diagnostic.

## Follow-up evidence for the ATM releases

- The first ExtendedAE interaction on [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51141906699) uncovered another
  startup failure. ExtendedAE 2.2.44 inherits the export bus synchronization
  method that the older build overrode. Commit `42939be4` respects that
  inheritance. The separate [ATM10 addon profile](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51143754418) passed, as did
  the [ATM11 profile](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51143402332) at `1eae01ae`. Both profiles opened the
  Reaction Chamber without the missing packet failure. Fluid changes, title
  clearance and packet rejection are additional checks on later revisions.
- [Extreme Sound Muffler on ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51141922260) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51142089532)
  passed 29 checks per profile. [CC on ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51141938765) exercised real
  terminal echo, turtle movement and printer slot rejection. The drive's label
  was truncated. The [rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51144329764) after centering the socket and
  reserving translated title space passed.
- Powah on 26.2 ([original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51143939031), [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51143924270)) and 26.3
  ([original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51143946178), [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51143931464)) passed at `c3e7f28a`.
  This set includes assembled reactors, connected cables, gate and cell
  controls and powered generation.
- [Aether II on 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51143418361) is an original-screen reference.
  Its [26.1.2 source](https://github.com/The-Aether-Team/The-Aether-II/tree/624b8fada58b)
  and [1.21.11 source](https://github.com/The-Aether-Team/The-Aether-II/tree/c5c99f1bae39)
  agree on the station slots. The newer forge evaluates tier costs through
  registry access. Check the four button messages against the owning menu,
  then check the resulting server item. Guidebook tabs keep their original
  equipment session and full-screen lifecycle.
