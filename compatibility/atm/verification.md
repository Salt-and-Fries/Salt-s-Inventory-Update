# ATM gameplay and visual verification

This is a chronological log. An open item describes the state at that milestone. Use the [coverage report](coverage.md) and [per-target evidence](progress.csv) for the latest decisions.

The branch starts at `a874d400`. A linked check applies to its recorded checkout.
The original audit remains in [targets](targets.csv). [Progress](progress.csv)
records implementations separately from acceptance. Tests run on GitHub-hosted
Linux. Screenshots use Xvfb and software rendering. The Actions artifact retention
period is five days. Do not use software-rendered frame times to predict player FPS.

[Pack startup and frame measurements](pack-performance.md) covers the large
menu handshake, scene timings and sampling constraints. [Create Fly](create-fly.md)
tracks the separate Fabric ports and paired comparisons.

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

[Paid travel, sockets and editing](waystones.md) records the follow-up runs.
At `fb01715a5`, Core now closes a displaced vanilla menu before publishing a
captured desktop session. The old editor had otherwise stayed active behind
the sockets. A hosted callback, API opening or in-progress session transition
keeps ownership of its own menu. The probe checks cursor return on both sides.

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
to that menu. The [CC evidence](cc.md) records why the turtle keeps its
live native inventory, the exact loader pins, keyboard and pointer events,
item transfers and the scope of subsequent media checks.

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

## Login and recipe discovery

- The [ATM10 8.8 stall](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51149766027) at `5a1750d3` reached the client login and
  began the desktop handshake at 19:40:32 UTC. Core rejected the connection at
  19:40:35, while the integrated server finished sending JEI data and announced
  the player at 19:40:37. All four stack samples showed the render thread drawing
  the disconnect screen. Its server thread was waiting between ticks. The client
  deadline used the world's clock, which is synchronized during join. At
  `075f5c60`, each version sends Hello immediately and counts the existing
  timeout in local ticks with the player's chunk loaded. [Protocol tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51155771017)
  include a long load, a valid late reply, an actual timeout, and rejection after
  expiry. [ATM10 at 075f5c60](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51155778349) completed the handshake and all 54
  checks, including the chest pickup, JEI item search, station closes, resource
  reload and save. It captured 11 frames and enumerated 1,262 menu keys.
  This verifies the recovery path for this launch. The menu count describes
  registry entries, many of which still need separate interaction tests.
- The [ATM11 run at 3253e468](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51150342295) recorded 1,038 menu keys and
  1,024 registered screen factories. Those counts include vanilla and inherited
  menus. They establish registration only. The search probe found a crafting
  table in the item data while the selected tab displayed a different ingredient
  type. The screenshot read “No results”. JEI now offers items first among the
  ingredient types. A pinned default still takes precedence. The [full pack
  rerun at 60bcf1a0](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51153622050) passed 54 checks with 11 captures. The item
  tab is selected and the first result is the vanilla crafting table. Character,
  Inventory and the recipe browser coexist. The guidebook and trash tab have
  separate hit areas. This run covered an AE2 Sky Stone Chest pickup, Drive,
  Sophisticated barrel, Powah Furnator, resource reload and save. It did not
  exercise every registered menu or prove trash recovery.

## Workstations and inventory

- The [original Aether II screens](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51143418361) and [desktop comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51150325384)
  share the furnace and smoker artwork, hourglass outline, crafting cells, altar
  circuit, purifier plumbing, Arkenium Forge preview, rename field and hammer.
  The Artisan's Bench output bevel extended four GUI pixels beyond the first
  crop. The [revised run at b6c9f147](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51155249738) kept the complete 26-pixel
  well, showed the recipe list, clicked its first choice and consumed one of
  three stone on the server. It passed 102 checks with 18 captures. The test
  includes dragging Inventory before opening Guidebook, smelting, crafting and
  confirming the renamed iron sword. Charms and full processing cycles need
  additional coverage.
- Crafting on a Stick uses ordinary vanilla station menus. [Original 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51152440089)
  and [original 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51152447643) retain the mod's nine handheld openings.
  [The first 1.21.1 run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51151138435) and [26.1.2 run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51151144769) exposed an
  unlocked backing item through the wheel. The synchronous item opener now
  binds the actual inventory slot. A transformed stack can replace the original
  at open, then only that instance is authoritative. On removal, the publisher's
  store-items predicate also requires the original slot. The [1.21.1 rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51154180141)
  at `ae63e2f6` and [26.1.2 rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51155242139) at `b6c9f147` each passed
  108 checks and produced 15 captures, including wheel release and restoring
  seven cobblestone to the center slot on the offhand copy. [Lock tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51154499505)
  cover duplicate activation, replacement by an equal stack and nested failures.
  See [the station comparisons](portable-stations.md) for the later Curios
  opener, exact source replacement checks and paid anvil takes.
- **Upstream exclusion** for Crafting on a Stick on NeoForge 1.21.11.
  Both Modrinth candidates, [1.21.0.3](https://modrinth.com/mod/Tg5fXO1x/version/N1ySP0g0)
  and [1.21.0.4](https://modrinth.com/mod/Tg5fXO1x/version/1MPqh4Vt), declare
  the required Minecraft range `[1.21,1.21.2)` in `META-INF/neoforge.mods.toml`.
  The version tags include 1.21.11 in error. Keep the original target row so a
  new build can be considered without changing the audit.
- [Cosmetic Armor](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51148590965), [Better Advancements on 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51148368085)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51150333825) exercised the player panels and return path.
  [Apothic Attributes on 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51150667880) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51151121670) covered
  panel data, filtering and a readable modifier tooltip near a screen edge.
  [Dark Mode Everywhere](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51154002686) exposed reduced contrast on small header
  controls. [TrashSlot on 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51152454869) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51152463269) reached
  the tab but did not deposit the cursor stack. Inventory and Creative contexts
  now resolve the shared player menu. Check both again with real actions.
- AE addon [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51153474568) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51153483215) at `5fe83100`
  exercised the two Reaction Chamber gauges and linked handheld routes.
  [Original 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51153490775) and [original 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51153498476) supplied the
  comparisons. A passing interaction check still left the Quantum Crafter
  clipping player inventory, truncated titles, and missing arrows on the
  wireless filter. Follow up with populated cells and new captures.
- Mounted storage [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51151564264) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51151556542)
  at `41af1525` kept both barrels through settings and disassembly.
  [1.21.11 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51155015518) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51155009541) at `86823ea2`
  exercised horse slots and barrels. [26.1.2 without SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51150691203) and
  [with SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51151130306) exposed an upstream saddle-slot cast. The correction
  requires an exact match to the affected bytecode. Keep all three 26.x
  versions open until the constructor and saddle checks both pass.


## Interaction follow-up

These later checks supersede the corresponding open questions in the first captures.
Each run records its own tested revision. A passed case applies to that configuration.

- At `4309f28b`, the [ATM10 reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51162928390) registered 1,259 menus and
  [ATM10 with SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51162943461) registered 1,263. SIU adds Accessories, Aether,
  Curios and Ministrosity. All 24 changed factories are vanilla entries. The
  79 checks include Creative manual focus, filtering and secondary click.
  Earlier [ATM11 reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51159099339) and [ATM11 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51153622050)
  both registered 1,038 menus with 24 vanilla factory changes. That comparison
  predates Creative coverage. [ATM11 Creative](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51162951355) hit a duplicate
  Mercurial List Filter in Theurgy. The [reference attempt](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51162935915)
  separately ticked an uninitialized survival recipe book. Recheck both.
- [Dark Mode](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51156704583) improved header contrast. [TrashSlot 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51161079623)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51162215604) each passed 58 checks including the empty glyph,
  modifiers, deposit, recovery, drag and reopen. [Tool Belt 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51161168415)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51161175895) exercised the real radial swap. Also check the
  [separate belt slot](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51157735156) when testing equipment configurations.
- AE2 family [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51163341154) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51163349857) at `bdc60cd1`
  against [original 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51163359596) and [original 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51161751383)
  show the equipped helmet and working toggles, Matter Ball selection and
  release-specific color wheel defaults. The test network connects a drive
  directly behind the radio before exercising linked terminals. Recheck after
  sharing the Forge protocol and moving the header controls.
- [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51160623532), [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51161715041) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51163202623)
  exercised the repaired equipment route including the saddle and llama.
  These use a narrow match on the affected In Motion implementation.
  The moving storage notes track per-version exceptions.
- Energized Power [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51162747784) and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51162909096) opened
  22 stations and checked nine setting changes. The comparison reads the server
  block entity because the original menu's cached getters reflect client sync.
  [Native layout tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51162138293) check stable machine width when changing
  panels. More layouts, fluid and portable interactions remain in scope.


## Pack screens and focused regressions

- ATM10 8.8 at `5468c4e0` passed [82 checks and 14 captures](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51166661906).
  The [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51162928390) has 1,259 registered menus. The four extra
  entries in SIU were the equipment and companion routes. The Dark Mode
  Everywhere footer clears the lower Creative tabs. A registry count does
  not establish gameplay coverage.
- ATM11 1.0.0 [without SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51165849557) stopped on the duplicate Theurgy
  Mercurial List Filter while populating Creative. The narrow Theurgy
  correction at `71096de2` passed [82 checks with 14 captures](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51166295145)
  including both filters and the Hermetica. Later footer positioning needs
  the same full-pack review.
- [AE2 on 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51167379446) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51167386609) at `34c17de1`
  passed 574 and 496 checks including the pattern amount operations. Compare
  [original 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51167115249) and [original 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51161751383).
  The [crafting tree](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51169055549) at `48b8fede` exercised settings and
  return against [the original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51168974480). Additional JEI and Forge
  paths remain open.
- Energized Power at `ea903893` passed [1,098 checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51168336520).
  The [original stations](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51166304859) and [first paired review](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51167244214)
  exposed an Advanced Fluid Pump issue. Its lower two meters intersected
  the removed inventory band. [The expanded comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51167902561)
  measures changed pixels within the chosen crops. [Layout checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51167752806)
  cover the additional meter row. Review all four gauges, their targets
  and the held-item reopen path against a fresh original.
- [Mounted backpacks on Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51167250577) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51167257636)
  at `27904175` exercised the Create route. In [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51168603651)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51168612845) the detached parent made an iron backpack open
  with 36 client slots against 92 on the server. At `1b639d0f` the
  [ATM10-version](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51171979341) and [ATM11-version](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51171986222) isolated
  runs passed with parent-aware menu construction. Compare [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51168956057)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51168965946) without SIU.
- ReFoxed [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51169212261) at `a8c21ca2` covered sorting on the
  older release. [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51168586101) at `314169c2` and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51171993508)
  at `1b639d0f` covered player, chest and quick-stack behavior. The latter
  includes the two-line tooltip. [Ordinary sorting](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51168621927) ran without
  that integration.
- Crafting Tweaks at `1b639d0f` passed both [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51171932517) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51171942697) with matching [original 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51171950447) and
  [original 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51171956111) controls. The 26.1.2 balance frames show
  the native three icons in the original order, attached to the left of
  the separated 3×3 grid, with two five-brick stacks. Rotation and clearing
  checked the authoritative grid and item counts.


## Interaction and visual review

- At `93c57a82`, [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51173436617) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51173443443)
  reached the desktop with 82 and 85 checks, respectively, and 14 captures
  each. The supported scope is the exercised inventory, tabs, sidebar and
  overlays on those builds. A boot with those scripts and resource packs
  does not establish compatibility for all pack screens.
- Crafting Tweaks at `d65281a5` passed [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51175570259),
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51175577526) and the [API contract](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51175584665). Right-clicking
  the result consumed 16 of 17 logs and produced 64 planks. The full cursor
  and unrelated carried item cases left the recipe and cursor intact.
  Remaining work includes 2×2 shortcuts, other providers and compression.
- At `bdb8ab01` the [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51176272812) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51176280141)
  Energized Power runs clicked each advanced pump gauge with both buckets.
  The indexed checks required the selected tank to change by 1,000 mB and
  each other tank to stay empty. [Comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51179623957) paired 135
  states. The pump retained its four separate gauges in one row. The
  aligned static body comparison shows differences on three auto crafters
  and five solar panels. Animated states and hover need separate review.
  The indexed controls and alignment comparison measure different things.
- [Fuel Goes Here on Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51173612088) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51173619337)
  at `a1e55869` exercised default, forced-tag and occupied fuel slots.
  [Fancy Tab Sections](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51174720250) at `2b27a178` included mouse,
  arrow-key and collapsed tooltip behavior against its [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51172112440).
  Storage sorting reruns on [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51178038843) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51178046666)
  at `ceffe651` covered item movement and server authority.
- More Overlays at `887822f0` passed 27 checks per version on
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51177525177) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51177518245). Visual review found that
  1.21.1 shaded empty slots but left a 3D item model above the shade.
  A new check compares the rendered brightness of a nonmatch and a match
  against the unfiltered frame. The [26.1.2 run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51179638271) passed it.
- The original Fabric Decoration Table ran on [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51178703430) and
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51178710084) at `9ee58ca4`. The new inherited material
  rendering passed the [modal unit cases](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51179617618), [Fabric
  1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51179658645) and [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51179651885) at `415ad47d`.
  [Fixture routing](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51179603522) checks the complete profile lists as well
  as the Fabric-only combinations. [Fabric staging](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51179610564) checks
  dependency and processed JAR identity failures before launching.

- The [1.21.1 brightness check](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51179630069) and [Decoration Table](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51179645810)
  also passed at `415ad47d`.
- At `98eac85f` [Ender IO 8.2.15-beta](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51179857544) and [9.0.8-alpha](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51179864352)
  opened the 27 original default-world stations without SIU. Ender IO gates
  the NIARD block behind `EIOFeatureFlags.NIARD`. The first attempts to
  use that block in a default world timed out in both originals. The
  [opt-in NIARD case](#experimental-niard-range) uses fresh experimental worlds.

## Ender IO workstations and held items

- At `d7108033`, the [geometry tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51183914644), [1.20.1 Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51183921867),
  [1.21.1 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51183929250) and [26.1.2 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51183934917) passed.
  Real block use opened 21, 27 and 27 default stations respectively. The block
  position must be delivered to the native three-argument menu factory. The
  earlier two-argument path passed a null buffer and disconnected the client.
  EnderCore's editable fields and updates now follow the owning SIU session.
- Compare [Forge original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51182457270), [ATM10 version](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51183941948) and
  [ATM11 version](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51183950712) with their desktop counterparts using the
  [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51186520198), [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51186526416) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51186532829)
  paired captures generated at `01c3571c`. Each overview samples the center of
  the screen at GUI scale. The detailed pairs and individual captures retain
  the rest of the screen. Images are evidence for human review only.
- Tests expanded and collapsed the Alloy Smelter I/O panel, checked height
  restoration and, on NeoForge, checked mode and redstone state on the server.
  On 26.1.2 the [original wheel path](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51181134063) also timed out. The desktop
  now delegates wheel input to the hovered picker. The original comparison uses a
  click and dismisses the native chooser. Picker location and selection by click
  still need separate checks. The wired charger retains its equipment and
  offhand independent of the detached inventory. In ATM11 the overview exposed
  a stray bevel there and missing obelisk filter hints. Recheck both after
  `410fd6c0` with the original slot art enabled.
- `fa390af4` opened 15 shift-use filter items across ten registered menu types,
  checked the backing slot on both sides and checked release on close.
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51185840032) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51185832665) passed. [1.21.1 pairs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51187143245)
  and [26.1.2 pairs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51187150747) compare with the originals at `339aa0e2`.
  The first layout retained an outer border and a redundant corner on redstone
  filters. `410fd6c0` separates controls from the border, keeps the back arrow
  on the options row and excludes filter entries from storage operations.
  These captures predate that change. Conduit owners, ghost contents, editing,
  server persistence, dye selectors and the coordinate selector remain separate.

## Player shortcuts, book buttons and terminals

- At `1964ef92`, Inventory Essentials passed [79 checks on 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51184145112)
  and [86 on 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51184152185). Both cover locked sources, full targets,
  deduplication, cancel and focus changes, armor swaps and real dropped item
  totals from inventory and a selected storage window. 26.1.2 also checks bundle
  drag. The [desktop contract](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51184131403) passed. On 1.20.1 the initial outside
  action called a missing budget method. [Corrected unit check](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51185323067)
  at `d32e3a10`. This does not establish gameplay on that loader.
- The Patchouli button at `6608b50e` passed [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51181964602) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51181971400). [1.21.1 pairs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51185460835) and [26.1.2 pairs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51185468006)
  compare the book, badge and tooltip with original captures at `8267b256`.
- The AE2 addon [1.21.1 run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51181984368) at `6608b50e` included 619 checks and
  98 captures. The [26.1.2 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51184194159) at `1964ef92` passed 502 checks
  with 76 captures alongside [74 original frames](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51184200409). Green tint
  preview and confirmation were observed on both clients. The server assertion
  distinguishes preview from a committed change. [Omni Cells layout checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51187135970)
  passed at `0a885073`. The later [portable ABI check](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51187470414) failed
  on newer clients, so the layout result alone cannot establish compatibility.

## Ender IO machine controls and filters

- `410fd6c0` retains the relocated ghost icons and strips the extra charger
  bevel. [Geometry](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51187869009), [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51187891883),
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51187884631) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51187876970) were exercised separately.
  See the [charger and obelisk pairs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51189459291).
- The initial native filter runs on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51188318460) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51188326792) put seven diamonds and a water bucket into ghost
  slots without consuming them. On [both](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51188300896) [desktop runs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51188309516)
  the original Back button closed the vanilla menu while leaving the SIU session
  alive. The opted-in native widget hook now routes the action to the owner.
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51190443804) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51190449714) passed cursor, source lock,
  inversion, close and saved filter checks. Compare [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51191894444)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51191639747). These runs predate the coordinate editor.
- [27 stations on 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51190455378) and [27 on 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51190461464)
  opened from their blocks, with menu IDs checked. The alloy smelter exercise
  changed modes and redstone settings on the server, selected a new value from
  the picker and dismissed it without losing the machine, then expanded and
  collapsed the I/O scene. [Original 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51190468074) and
  [original 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51190474885) supplied [paired 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51192065577) and
  [paired 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51191797722) captures. The picker extends outside the frame,
  armor slots remain next to the charger and the relocated obelisk retains
  its filter icon. The NIARD requires experimental content absent from the
  default pack worlds.
- The [first selector run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51191633100) exposed an invalid wildcard menu
  binding. Corrected the type in `975ecf95`. The [next attempt](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51192943512)
  then failed client reconstruction. The original selector passes an empty
  string for a new sheet and writes the same boolean as an existing printout.
  The desktop now recognizes the empty name. [Native 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51193219902)
  opened, named and printed a sheet. [Native 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51193226250) stopped at a
  two-argument character constructor, which changed to one argument.

## Inventory overlays, portable sources and equipment

- [Source leases](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51189267912), [menu resilience](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51189274413) and
  [the API contract](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51189281188) passed at `00f7bdab`. Worn backpacks
  on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51190258914) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51189584745) exercised the Curios
  source lock, hotkey, forced replacement and release.
- [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51187485098) and [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51187493154) at
  `24e988bb` covered tank installation, transfer, removal and reopening.
  [1.21.1 pairs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51188933047) and [26.1.2 pairs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51188939603) show the
  reserved columns. A server rebuild had left the client at 68 slots when
  there were only 64. Fabric also needed column updates before the slot
  payload so storage could not overlap player cells. [Fabric 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51190779578)
  and [Fabric 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51190787070) each passed 98 checks with 15 frames at
  `35afbf02`. [Slot grid tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51193322264) covered visible cells.
- At `975ecf95` backpack stash interactions passed on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51192968658)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51192975015). The [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51192826492) [views](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51192833389)
  additionally showed a preview. Later runs cover previews and chest slots.
- Transmog's server preview was correct but local recalculation could erase
  it during a fuel update. The station also needed its opening data bound
  after registration. The [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51192981813) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51192987970)
  runs exercised 38 checks and six frames each against [original 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51187417807)
  and [original 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51187433037). The helmet retained the golden
  appearance on the character while remaining a diamond helmet.
- Better Advanced Tooltips passed [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51189288089) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51189293927) against [original 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51187448436) and
  [original 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51187463404). [Pairs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51190821080) [for both](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51190827655)
  distinguish the plain Oak Log label from category lines and the advanced ID.

## Portable AE2 and addons

- [Portable ABI](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51188735937) and [ledger validation](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51188741733)
  passed at `8717fed9`. [Omni Cells on 26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51188926776) exercised
  17 iron ingots out and back with six upgrade slots and five toolbar
  controls. [Original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51190239950) and [paired views](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51191645725)
  show the desktop's five-row minimum for the upgrade rail.
- [Original 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51190562118), [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51190556207),
  [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51193238033) and [Fabric 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51190568587) exercised universal
  terminal switching. [Desktop Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51191785064) and the [layout rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51192993969)
  passed. On [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51191791533) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51192956285) the previous
  terminal read a setting unsupported by the new selection. WTLib uses an
  AE2 hotkey for this operation on those versions. `05c0582f` routes the
  request through the source session. [Style checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51194316059)
  cover the Quantum Armor title.
- The [Forge original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51189651740) stopped while constructing the Omni
  Cells client host with server-only storage. [Desktop Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51190270986)
  progressed through the portable cell but failed opening ExpandedAE's
  name editor. A desktop success cannot establish original-game parity
  for a view the upstream build cannot display.


## Sessions, held items and attachments

- At `cbd1c776`, [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51194198099) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51194192541) exercised 27 default Ender IO stations and a real
  item and energy conduit bundle beside the smelter. Both followed the face hit, changed tabs,
  toggled the extraction state, opened a nested filter and came back. The [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51194212089)
  and [desktop comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51195825832) on 1.21.1 show the same channels and individual controls.
  The comparison also exposed an incorrect I/O panel. The window grew but the player grid
  was still visible where the 3D preview belonged. EnderCore renders this scene during
  the caption pass on 1.21.1. `661f2c78` suppresses just the label flag and checks both
  the dark background and rendered block. [26.1.2 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51195819827) uses a separate scene renderer.
- [Coordinate input](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51194224286) first reached the wrong server menu, then [lost keystrokes](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51195420985).
  The desktop now ignores the constructor's initial text notification. An absolute edit
  can replace an adjacent unsent edit to the same field on the same session. Other commands
  preserve their order. The server uses the actual sheet and hand. The original scripts
  [on 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51197267926) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51197274095) and the desktops [on 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51197256197)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51197262435) passed at `527f5e0e`. [Paired sheet](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51198681493) and [printout](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51198675639)
  captures accompany the ghost resource, paper consumption, rename and closure checks.
- [1.21.1 signal filters](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51198650896) passed at `d28d2587`. The [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51198669790)
  and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51198657753) failed the dye wheel interaction. Minecraft's 26.1.2
  container screen can end scrolling without dispatching to the hovered child. The
  original uses its existing clickable picker. The explicit desktop template now
  forwards presses and scrolling inside the owning session with the same inverse geometry.
  [Native 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51200958254), [desktop 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51200951927), [desktop 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51200964134)
  and the [two](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51201000456) [machine runs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51200994707) passed at `875640eb`. Timer, count,
  single channel and both double-channel changes require server state. The server preserves
  the active signal and live count.
- [Stash previews](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51196952205) and [overlap](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51196958106) passed at `fea2ff17` with 59 checks
  per release. [Tank and mounted storage checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51196704661) passed. [Powah Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51200130429)
  and [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51202261148) on 1.20.1 exercised reactor assembly with incidental pickups,
  bucket filling and transfer. The [Fabric review](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51201392877) contains 22 paired views and a standalone world capture.
- [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51199830537) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51199836657) inventory scans at `32f73f8b` each passed 29
  checks with six frames. The inspection context now reports the owner's top so that
  scan information clears both the title and screen edge. The 26.1.2 fixture checks
  the complete Curios build string. [Relics on 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51198644577) retains the localized
  research hint. A native 1.21.1 deposit could change the carried item without
  advancing the player's menu revision. Core now compares the already published
  stack while the inventory is active, even with zero detached menus. [Live transfer](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51200969627)
  and snapshot tests for [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51200975618), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51200982010) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51200987540)
  passed at `875640eb`.
- Creative catalog render scopes preserve the original item renderer and clean up after
  nested draws and exceptions. [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51199672624), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51200757976) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51200763287)
  ran the shared tests on Fabric. The earlier NeoForge selections found zero tests.

## Pack routes and new machine families

- [ATM10 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51198998772), [ATM10 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51198986420) and [ATM11 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51198992449)
  at `85fe7ce5` exposed an audit error. Macaw's registered example chest is not used
  by the drawer counter. Both installed StorageTileEntity factories call ChestMenu.threeRows.
  The desktop runs passed server pickup and return but failed the exact menu assertion.
  `4443421f` corrects the type. [ATM11 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51199004164) stopped earlier on the duplicate
  Theurgy creative entry. `77b037c1` orders original ATM11 block checks before Creative
  and retains that failure as a failure.
- [54 original Mekanism routes](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51200124523) at `1dee5119` include the four tiers of factory,
  personal storage, tanks, machinery and QIO. The fixture checks the exact menu for each
  block. This establishes the original layouts only. Multiblocks, held devices, Robit,
  nested configuration windows and linked networks require further work.
- [Refined Storage 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51199581063) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51199586259) recorded the original
  stations at `406358fb`. Late registration of a Fabric compile dependency in `5878701b`
  broke project configuration even on other loaders. The [initial layout run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51201380570)
  and the [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51201387038) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51201575426) clients never reached validation.
  Moving registration before Loom resolution restored the [four-target suite](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51202244247)
  at `4a9a0cff` with 16 executed cases. The [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51202249520) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51202255215)
  gameplay jobs still failed. The latter transferred items through the grid but could
  not return the cursor through an obscured cell. Pattern Grid also consulted a client
  property during server slot classification.


## Pack workstations and control regressions

- `826b3f37` passed the [ATM10 client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51205339285) with 138 checks and 19 frames
  and [ATM11 client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51205345651) with 85 checks and 15 frames. These use the complete
  locks and overrides, with a bounded set of actions. Both opened the Macaw drawer
  counter as a three-row chest, moved a stack of 32 and checked its server balance.
  ATM10 also covered the Handcrafted drawer and smoker and two Storage Delight blocks.
  [Original ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51205120034) and the [paired captures](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51207501539) show the
  separate inventories. The [ATM11 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51205125762) now records the block
  frames but still fails on Creative with Theurgy's duplicate Mercurial List Filter.
  No successful paired run is claimed for the failed baseline.
- [Mekanism](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51202610728) showed that a successful open could still leave an automatic
  layout. Dormant virtual slots at the origin intersected the template. `21096cad`
  uses screen-supplied slot geometry and hit testing. [508 checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51204904503) passed,
  including the smelter cursor round trip, redstone mode and a non-fallback layout on
  each of 54 station routes. [Comparing the four overview sheets](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206443858)
  revealed duplicate headings and omitted rows for separator modes, QIO sorting and
  other status text. Those cases and the upgrade panel need their own action checks.
- `ea732d9d` restored Refined Storage grid transfers, pattern mode and the cursor
  path on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51203962837) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51203968690). The first priority
  comparison used an unsupported server property getter. Reading the synchronized
  data slot instead passed on original NeoForge [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206163131) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206168978) and Fabric [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206175067) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206181734).
  [Fabric 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51205187260) exposed a missing grid watcher target. The grid
  callback belongs only to the newer release. Desktop priority editing still left
  the parent on [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206188774), [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206195352)
  and [Fabric 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206206607). These runs failed.
- [Lootr 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51204178993) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51204184631) counted zero viewers
  during an open session and minus one on close. The original predicate compares
  the player's current menu. `a99b5ec8` applies that synchronous test to visible
  desktop chest menus and restores the prior menu in a finally block. The
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206125337) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206131965) recount and close probes passed.
- `a73c93ff` restores Witchery's creative group name when the desktop supplies a
  stack copy. [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206725901) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206731516) passed at `b961fcb0`.
  Relics' drag listener observed the previous cell when another handler consumed
  the move. Querying the mapped cell at the actual lookup restored the two-cell
  preview and 36 + 36 server result at `3a4bdf35` ([original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51205038839),
  [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206858462)).
- FastWorkbench passed original [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206150547) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206157294)
  cases but failed on desktop [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206138295) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206144174).
  Its result slot ignores normal writes. The real output can be taken even when
  the client shows nothing. `09a452a7` adds the scoped result-container update.
- [Ender IO 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51203299018) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51203305204) passed at `661f2c78`.
  The checks cover the picker backdrop and center as well as the station frames.
  [Filter pairs on 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51203621582) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51203628174) are separate.
- AE card and Curios cases passed [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51205549033) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51205554692)
  at `0b17c453`. After changing the hosted modifier fixture to own its X11 connection,
  [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206118755) also exited cleanly at `a99b5ec8` with 667 checks and 117
  frames. The later [style test](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51207973591) includes the picker's footer.


## Cursor, dialog and machine state

- FastWorkbench suppresses writes to its result slot. On the two pack versions,
  [the table](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51208333730) and [its 26.1.2 counterpart](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51208339270) displayed
  the authoritative result at `09a452a7`, exposing the independent 2×2 player
  menu problem. SIU now applies this rule to the exact crafting result on
  both packet paths. [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51209878170) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51209883581) at
  `d96aff17` passed 40 FastWorkbench-specific checks apiece. The seven frames
  per run include the Character grid and workbench. Compare the
  [original 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206150547) and [original 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206157294) outputs.
  The [Forge original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51900247398)
  and [Forge desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037660303)
  both suppress the crafting book while keeping the grid, arrow and output visible.
  For restored controls and directed output transfers see [the later checks](ftb-sidebar.md#crafted-output-and-the-chest-with-the-same-title).
- After fixing the checked exception declaration in the API fixture, the
  [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51209466027), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51209454656), [1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51209482221),
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51209459866), [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51209471973) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51209477541)
  contract jobs passed at `f3903d2b`. The [later 26.3 NeoForge build](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212078872)
  exposed an incompatible active-screen accessor. `3cf61e70` moved that check
  behind the existing per-version desktop client. [26.2 API](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51213156986)
  and [26.3 compatibility](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51213151481) passed. Neither job is a live FastWorkbench test.
- Mekanism `10.7.19.85` can send two dependent messages per action. The
  [initial upgrade run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51207472574) lost the second, leaving the server
  tracker stale. Ordered handlers opt in to delivery after the previous
  acknowledgement. The menu owns the queue and invalidates it on replacement.
  [528 checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51209432138) at `f3903d2b` included installing eight upgrades,
  retrieving and returning the extra one, untracking, gas mode state and QIO sorting.
  The frames exposed clipped side tabs and labels. The panel now moves native
  attachments clear of its shadow and the text scissor is translated once.
  [546 checks and 67 frames](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212337094) at `9c672e84` add label pixel
  checks and server-confirmed Digital Miner and QIO drive page navigation.
  [Compare](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51213734069) with [60 original frames](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51210625645).
  These checks cover an empty dashboard. A populated network is a distinct case.
- Just Enough Crafting Tables needs per-window neighbor replies. The API now
  resolves a hosted menu only on its owner thread with its live session,
  token and type. [Native 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212563569) and [native 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212569479)
  at `dc71f38a` include selecting and removing a new adjacent barrel. The
  [first SIU 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212084551) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212089964) runs failed on
  neighbor and slab actions. [Forge layout tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51213282512) after
  `af12ccd2` corrected the [legacy registry access error](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212072437).
  Gameplay acceptance remains open.

## Refined Storage

- The priority child lost its parent reference and only one of two edits
  persisted. The [early run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206719909) and [intermediate rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51210075264)
  distinguish the symptoms. Restoring the publisher's field name and routing
  ordered edits in the owning dialog fixed both. A [separate compile
  failure](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51211050090) was caused by an obsolete panel method name.
  The [compatibility suite](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212066617) passed after the correction.
- At `9c672e84`, the powered grid checks passed on NeoForge
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212430091) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212366797), and Fabric
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212373454) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212379060). Each ran 214 checks and
  produced 29 frames. They exercise 18 block routes, deposit and extraction
  of 32 stone, detector filters, four pattern modes with server slot checks
  and both priority edits through Back. [NeoForge 1.21.1 pairs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51213740226)
  and [26.1.2 pairs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51213745137) use the updated native reference runs.
- The security card's late client slots required setup before the first
  snapshot. The [first attempt](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206737198) failed. Reviewing [the repaired
  1.21.1 UI](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51210344228) and [26.1.2 UI](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51210349871) exposed a missing
  portable meter and a title spacing issue. Six cable mounts and six held
  devices, including transmitter binding and item retention, passed 128
  checks with 14 frames each at `9c672e84` on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212435905)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212384530). See [1.21.1 pairs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51213757354) and
  [26.1.2 pairs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51213764625).
- Add-ons have separate acceptance. [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212106496) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212111719) failed on the Flow Grid's initial delivery at
  `87164ba3`. The editor also accessed the cursor after a session change.
  `fdccc48e` routes the callback through its live owner and adds separate
  insert, export and magnet cases. The older 1.20.1 generation remains open.


## AE network and tool screens

- A back navigation check initially outlived its Flow sample. The
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51209170560) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51209176723) native fixtures at
  `fda8f151` add a fresh iron event while inspecting the copper graph.
  [The desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51209465130) still lost mouse side clicks. Restoring them on
  non-slot controls and clearing the banner fixed navigation. [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51209889275)
  passed 814 checks at `d96aff17` and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212355184) passed 703 at
  `9c672e84`. The menu list, graph, amount picker and return screens are
  separate frames.
- The analyser, color picker and profiler run in their publisher's own
  screens. [1.21.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51210311098) and [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51210316116)
  provide the comparison. The initial SIU radio transfer attempted to click
  without opening Character. With the separate inventory present, [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212348961)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212342551) passed 51 checks apiece at `9c672e84`, including
  installation and removal of both booster cards and power readout recovery.
- The FE and chemical terminal layouts and optional Applied Flux toolbox
  bridge are in `01840302`. [Style checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212061631) passed and the
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212834027) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212876372) packaged pilots at
  `5b91e234` have [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212827617) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212868648)
  upstream references. These pilots do not cover every special resource.


## World and station follow-up

- At `826b3f37` the [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51205339285) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51205345651) clients
  passed 138 and 85 checks and saved 19 and 15 frames respectively. These
  checks cover a selection of routes in the normal packs, including furniture
  in ATM10. The [ATM10 reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51205120034) has a [comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51207501539).
  The [ATM11 reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51205125762) stopped on the duplicate Theurgy
  Mercurial List Filter in creative. SIU handled this case. The affected
  native creative comparison is still incomplete.
- [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51214956915) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51214950291) layout tests passed.
  [Direct station updates](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51214028753) bypassed the expected result snapshot
  during a JEI fill. The fix at `c6e3449d` restored the correct result, but
  the [slab test](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51215795778) also had to pick up its trapdoor and wait for
  the server reply before replacing the table. At `6c70a2c4` both
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51217294557) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51217303995) passed 67 checks with nine
  captures apiece. Compare [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212563569) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212569479)
  originals. This includes item conservation, pickup, return and side changes.

## Machines, storage and network tools

- Mekanism at `5fde224f` transferred a live QIO inventory with 832 distinct
  variants via the drive array. The [packaged client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51213727629) passed
  563 checks including server counts on pickup and replacement. The
  [expanded run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51215409016) added Generators and More Machine, passing 842
  checks. The [first comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51215403628) identified two shared classes.
  CNC Lathe and CNC Rolling Mill use the original electric machine screen.
  The [corrected reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51216829794) and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51216835446) at
  `603b02b3` have a [comparison sheet](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218509037). The desktop checks
  include search, expansion and shrinking without losing the filtered result.
  These 85 block setups do not include the later formed structures.
- Refined Storage route comparisons include the [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51216847018)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51216852649) NeoForge monitor and machine runs at `0d8b0a46`
  with 134 checks and 15 captures apiece. The Fabric equivalents at
  `603b02b3` passed on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51216863904) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51216875263),
  with [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51216858186) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51216869569) references.
  The [magnet editor](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51215807886) exposed a loss of physical item identity
  during an upgrade transition. `34e5b699` carries the actual wireless grid
  through the child menu. Both [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218841909) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218847365) source lock tests passed on `84ad49ed`, as did
  the [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218855347) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218860692) standalone addon
  scenarios with 118 checks and 21 captures each. The latter runs include
  re-opening the editor, retained filter state and server-side validation.
- Named Forge AE tool runs initially failed to resolve production selectors.
  See [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51213553958), [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51213547798) and the remapping
  evidence in [the reference notes](../../functional-tests/atm-reference/README.md).
  The pinned remap at `f3624cd3` passed [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51216510440) and
  [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51216504060) checks. Named tests leave production SRG unproven.
  Source cell names and labels now resolve in [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51216516346)
  and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51216523249). A [Fabric booster](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51215667001) run also
  checks the corrected power display. [Arcane style checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218935982)
  passed. The [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218870511) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218880859) originals
  establish that the essentia storage bus uses `ae2:storagebus`. Both
  [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218875830) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218885979) SIU tests originally
  expected a different identifier.


## Equipment, creative tabs and machine controls

- The creative catalog checks on `84ad49ed` passed on [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218890956),
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218895543) and [1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218900320). The later bootstrap
  lacked the test's stone item. Using registered sand and oak log for the
  same assertions passed on [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51219792363), [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51219797579)
  and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51219802924) at `cb2854aa`. Compare the original
  [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51219424649) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51219435552) categories with the first
  [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51219430123) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51219441882) captures. Closing a
  four-pixel gap at the join and centering the tabs passed on
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51220830236) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51220846145) at `bb4836db`.
  The Starlight [native](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51221003696) and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51221008436) fixtures
  include the crate opener count after detaching and the waxed and
  oxidized alloy furnaces.
- The formed boiler, matrix, evaporation plant, tank and SPS ran in
  [native](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218942414) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218865641) clients with
  [paired frames](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51220346704). Generators added the turbine and reactors.
  Two of the [extended run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51220808540) checks treated casing block IDs
  as menu IDs. The [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51220803185) identified
  `industrial_turbine` and `fission_reactor`. Both paths now use the same
  explicit mapping. [9e5868eb](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51222775599) recorded 999 passes and 125
  frames. The [comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51224513434) shows the fission controls, gauges,
  rate input and statistics with the player slots removed. This is an empty
  reactor and does not establish behavior at high load.
- The first [handheld run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51222770443) found that registering desktop menus
  bypassed automatic item binding. The six devices now bind their physical
  source, including the dashboard across its frequency page. With Generators
  absent, [5789758a](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51224079119) passed 130 checks with 17 frames including
  the Robit's pickup toggle, server state, page changes and entity removal.
  See the [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51223481567) for comparison.

## Storage and network addons

- The Refined Storage route and addon passes on `84ad49ed` covered
  [routes](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218961082), [routes](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218967557), [routes](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218979239),
  [routes](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218985228), [addons](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218954589) and [addons](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218973528)
  alongside the NeoForge runs above. After the equipment and Flow seam
  corrections, [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51222786301) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51222792017) each recorded
  118 passes and 21 frames on `9e5868eb`. See [layout review](../refined-storage.md).
  The [classic original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51223033258) required the connector heads. The
  [desktop run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51221782653) also exposed a zero-slot grid at snapshot
  validation. The classic factory now follows the publisher's initial
  layout until the screen is initialized. The [focused tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51223491397)
  cover an earlier revision and cannot validate the factory change.
- The opt-in catalog inspection checks session identity. Scan regression
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51220824618) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51220840927) passed. The arcane
  [1.21.1 pair](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51222480983) and [26.1.2 pair](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51222486594) include
  interruption, crafting pickup, substitutions and the emitter. The localized
  bus and terminal titles were checked again on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51223109417)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51223114390) at `dce5ea9c` with 168 checks and 22 captures
  each. Vis consumption and automated essentia transfer remain open.
- Construction Stick settings require a held shortcut on the older release.
  The [native](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51222459939) and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51222465035) attempts exposed that
  difference. The corrected [native](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51223886185) and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51223892267)
  case passed at `0755b89a`. The later [native](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51222470262) and
  [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51222475582) cases consume a click. See the ledger for the scope
  of the linked-stack, tooltip and persistence checks.


## Held devices, automation and storage

- On `862c85e1` the [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51225304140) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51225309072)
  Mekanism runs exercised the expanded 95-machine set, including formed
  structures and reactor logic changes. The [device comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51225592722)
  covers the earlier Robit and six handhelds without Generators. Robit's
  taller navigation rail reserves room below some shorter pages.
- The Module Tweaker hotkey opens a plain menu. The [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51224880041)
  worked, the [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51225288073) initially bypassed the session and an
  [extra-data factory](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51226761277) then required bytes the server never sends.
  `7df886ed` separates plain and extended opens on both sides. The [first
  run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51228085533) captured the UI but lacked the required close assertion.
  [Full device checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229505731) on `75791610` include the close assertion,
  Options popup, item controls and Robit. The [19-frame comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51230652432)
  shows the native equipment and hotbar on the Tweaker and separate player
  inventories on storage windows. See the full frames for off-center panels.
- A stale client hand reference also affected Mahou Tsukai. Compare the
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51222917877) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51222928880) original Mystic Code screens
  with the first [older](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51222923282) and [newer](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51222933696) ownership
  failures. On `862c85e1` the [older](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51225293626) and [newer](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51225298728)
  checks passed, 39 checks and four captures each. The server keeps strict
  item identity when the client replaces its stack during synchronization.
  The two pairs use ATM10's 1.36.31 and ATM11's 1.36.38. In all four
  `mahou-scroll` frames the three socket rims have the same spacing and
  the third holds the scroll. The three rejected dirt stay in the first
  player inventory cell, shown below the detached socket row on the desktop.
  Each desktop run also checks re-opening, off-hand use, release after close
  and an authoritative replacement by another stack of the same item.
- Forge 1.20.1 Mahou Tsukai 1.34.81 revealed a separate scroll problem.
  [The first desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903406218)
  failed to pick up dirt while a fresh spell scroll occupied the neighboring cell.
  [The control](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51905133296)
  picked up all three dirt, rejected them at the first spell socket, returned
  them and placed the scroll in the third socket.
  [The desktop trace](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51905129040)
  showed pickup reaching the correct unlocked cell and the server repeatedly
  sending the untouched scroll and cursor. A fresh scroll has no caster name.
  The publisher omits that key when writing the Forge capability but reads
  an absent key as an empty string, so a copy differs from its source.
  [The 1.20.1 Forge hook](../versions/1.20.1/forge/src/main/java/com/salts_inventory_update/compat/mahou/mixin/ScrollMahouStorageMixin.java)
  preserves a missing name during deserialization. An explicitly empty string
  remains empty and an existing name survives the copy. No desktop revision
  or ownership check changes.
  [The rerun on 21d936e14](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51906666649)
  passed 55 checks and captured six frames. Client and server both checked
  all three names and compared the actual inventory stack to its copy. The
  scroll occupies the rightmost socket and all three dirt remain in the first
  player cell, as in the control. Reopening preserved the scroll. Replacing
  the offhand code released its session. The same Forge revision
  [without Mahou](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51906670374)
  passed 60 checks and captured 11 frames using Fuel Goes Here.
- Construction Sticks with Refined Storage use the release-specific bind
  gesture. The [older original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51227656373) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51227661342) use
  crouch on a controller. The [later original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51226092072) and
  [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51226097566) use the item directly. A [ledger failure](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51225840308)
  exposed a renamed fixture path, corrected in the [rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51226071315).
  [26.3 Fabric controls](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51225834764) passed with the recipe child changes.

### Refined Storage

- The [classic Forge grid](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51224507983) on `eae463a1` passed 267 checks with
  32 frames, including powered deposit and extraction. See the
  [comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51225845396) against [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51223033258). Adding the
  five handhelds gave [37 original frames](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51224874076) and
  [331 desktop checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51225829664). The [next pass](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51227650597) on
  `8e16341b` and its [comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229065945) revealed a one-pixel
  discontinuity. See [the layout notes](../refined-storage.md).
- Four original Cable Tiers runs exposed the disk interface's use of the
  destructor getter, on NeoForge [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51225570015) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51225576492)
  and Fabric [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51225581243) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51225586921). The first desktop
  correction missed an overloaded constructor. See the [first](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51227301590),
  [second](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51227296135), [third](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51227671996) and [fourth](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51227666730)
  failures. The replacement redirects only the incorrect getter in a matching
  constructor with one allowed invocation. The tag dialog also needs a hover
  before clicking the ghost filter. See [initial](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51228789533) and
  [second](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51228795667) attempts. The corrected original runs on
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229931512) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51231054347) preserve upstream behavior.
  Both NeoForge runs on `75791610` passed 376 checks each,
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229511172) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229516322), including the checkbox
  and return with the player's 32 stone intact. See the [first comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51231060358).
  Both Fabric runs at `cd875672`, [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51231162969) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51231168853),
  passed. ExtraStorage and Extra Disks are included only where available.
- Classic Forge addons have separate menus and network messages. The
  [initial baseline](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51231092914) reached the editors. The
  [desktop run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51231772284) failed on the two handheld upgrade factories
  after 330 passing checks. The original release distinguishes an absent
  buffer from an empty one. `3ae48c15` restores the missing-buffer case for
  those two factories. [RS layout and contract checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51231777580) on
  `2b3d9045` alone did not catch the issue.
- Step Crafter's first original openings on NeoForge [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51230627569)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51230622276) and Fabric [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51230832291) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51230837805) passed. The [older](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51230826886) and
  [newer](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51230821591) NeoForge desktop cases passed, but visual inspection
  caught clipped upgrades and a missing monitor panel. `5588f780`
  [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51232048395) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51232043197) show the enlarged
  monitor and all eight upgrades. That run also exercises the requester
  editor from a ghost slot through confirmation on the server.
  [Layout tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51232139086) passed at `1546dcc5`.

### Full packs

The packaged clients at `cd875672dac2a46ca7fb8d2b4b0ad32079ce7f98` ran the
full pack smoke scenarios. [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51231099233) passed 138 checks with
19 captures. [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51231104748) passed 85 with 15 captures. Counts exclude
framebuffer records. Both include the AE2 shared cursor, Sky Stone Chest,
Drive, resource reload and final save. These results predate newer adapters
and only establish the scenarios exercised. They do not establish full pack
interaction coverage, dedicated-server behavior or performance parity.


### Simple Magnets and Rechiseled

- The first [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51227911552) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51227917205) magnet runs
  confirmed server toggles but exposed blank headers and storage controls
  over ghost filters. The next pass restored each translated title and
  excluded the nine samples from storage actions. New copy checks then
  failed for the handheld on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229521938) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229533673).
  On a client inventory replacement, the dummy slots read the old item
  even though the server had the correct stack. Renewing the client-side
  reference fixed both [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51231042228) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51231048261) on
  `3233a985`. Each run passed 81 checks and recorded 10 images. The
  [older](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51232144931) and [newer](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51232053720) comparisons include all
  three menus, changed controls, item filters and inventory after reload.
  Both filters retained all 13 player items through set and clear.
- [Rechiseled's original UI](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51232038159) has an oversized input cell,
  an integrated preview, search, and shape and palette controls. The
  [expanded original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51233345418) also exercises Chisel All. The first
  [desktop run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51233350609) passed the generic harness but failed the
  per-profile evidence requirement because the staged scenario list was
  repeated in Java and lacked the new entry. Keep the hosted initializer
  as the single owner of that decision.

### Furniture and creative tooltips

- Original observations failed plan checks because the received plan
  included the Refined Sticks flag even when false. This affected
  [appliances](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51226566516) on [both](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51226576788) versions, [magnets](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51227140406)
  on [both](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51227145760), the tier scenarios on NeoForge [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51227162415)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51227167861), Fabric [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51227173934) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51227179758), and [AE addons](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51227285184). The plan producer now
  specifies the flag. The [plan suite](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51228251800) and [dialog tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51228257081)
  passed. Five appliances on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51228273469) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51228278915)
  at `b1ed11b1` passed 109 checks each, including recipes and XP.
  See [1.21.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51227922411) and [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51227928411).
- The original workshop's computer resets manual power without a generator.
  [First](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229071229) and [second](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229076743) timeouts led to
  [generator](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51230641948) [fixture](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51230647392) corrections. A light
  generator powered the [older](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51231650921) case. The [newer](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51231655976)
  case needed to unwrap the publisher's Optional mailbox. Both
  [initial](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51231881069) [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51231886599) runs failed to compile
  because a helper was missing from that intermediate revision. The
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51232723389) desktop and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51232718631) original passed
  on `bf6a0562`. The [26.1.2 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51232728173) exposed differences in
  search control identification.
- The Jade category line agreed with the original but the search line
  needed further work despite green runs. Compare [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51232899374)
  with [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51232908767) on 1.21.1 and [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51232904225) with
  [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51232913652) on 26.1.2. Keep presentation acceptance open.


### Combined fixtures and follow-up checks

- `e9bc38f5` pairs the magnet and chisel port cases in one isolated
  environment. The [Fabric staging checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51234336542) passed. Three
  superseded desktop launches on [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51234347259), [Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51234359518)
  and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51234370967) were cancelled after the missing Java
  scenario gate was diagnosed. `cda2fb34` removes that duplicate list
  and forwards the initializer decision to the harness. The independent
  post-run checks still require each original screen, server action and
  screenshot in the selected profile.
- On Forge the [held upgrade reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51232333481) and [updated desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51233402803)
  passed, including the direct item route. The [RS suite](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51233408998)
  passed at `3ae48c15`. Additional amount-dialog comparison is pending.
- Step manager search passed but rename did not reach the focused input on
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51232918918). The [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51232967639) confirmed the expected
  behavior. The hidden edit button retained keyboard focus even when
  the text box was active. The updated [older case](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51234025231) at
  `471334af` passed. The [newer workshop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51233946540) and [layout suite](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51233957040)
  passed at `c9fa133c`.


### Core Lib, two other chisels and inventory controls

- In the [1.21.1 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51235991772) and [Fabric comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51235996914)
  widget clicks succeeded even though the stone choices were invisible. Core Lib
  had computed GL scissors from the height of the entire display. The adapter now
  uses the active capture dimensions. The preview in [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51234834490)
  instead needed the local coordinates of the submitted picture transformed
  before intersection with the host clip. The original model callback remains
  with the original renderer. The input cell is centered inside the larger well.
- The corrected [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51237377948) and [Fabric 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51237383344)
  runs at `b248f388` passed. After the 26.3 desktop visibility check switched
  to the cross-version implementation, the [picture tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51238091956) and
  [NeoForge 26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51238096447) passed at `9ed96b68`. The hosted
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51238435926), [Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51238441373) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51239555388)
  comparisons now count visible stone choices on loaded, selected and bulk
  frames. The 1.21.1 pair has 25 choices on each side in each state. Counts
  alone cannot verify model animation, hit targets or scrolling.
- On Forge 1.20.1, [both widgets lost actions](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51234824274). The leading
  SimpleChannel byte selects the Core Lib envelope, then a four-byte index
  identifies the actual action. [Magnets recovered](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51237368107) but the
  held chisel showed empty cells. Its NBT-backed input can be replaced without
  notifying the recipe listener. The client now refreshes when the input item
  changes. This target requires a separate replay.
- The two unrelated publishers with mod ID `chisel` in these packs have
  different menus. Compare [Reborn](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51235583386) and [Chisel 3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51235588404).
  Reborn has 60 actual output slots and a separate compact layout. Chisel 3
  uses 54 selectable variants, native recipe packets and a machine picker.
  The probes now select a variant after loading the 13-stone input.
- The [Jade and catalog pilot on 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51235065821) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51235071264)
  passed at `e45d4e35`, as did the [ledger](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51235059411).
  The [1.21.1 Workshop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51233951858) complements the earlier 26.1.2 run.

### Refined Storage, Step Crafter and Occultism

- Refined Storage equipped controls rely on the loader's input event. Simulating
  the binding alone timed out on [the original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51234845954) and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51234866677).
  After exercising the real handler, [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51236438326) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51236433474)
  passed at `fc9aa3d7`. See the [1.21.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51237388745) and
  [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51236428290). The [gauge pilot](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51239082682) passed separately.
- Native widget actions are scoped to a visible, open, authenticated session
  on the client thread. The [scope tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51236532534), [RS suite](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51236691069)
  and [prior AE2 recipe paths](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51236695984) passed. Recipe transfers into
  pattern and wireless grids reached the server on [1.21.1 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51236842737),
  [1.21.1 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51236854111), [26.1.2 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51236848839) and
  [26.1.2 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51236859441) at `00ff8957`. The browser obscured some
  upgrade sockets on its second invocation. Limit placement vetoes to new
  encroachment on neighboring windows. The [geometry cases](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51238352553)
  and [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51238357600) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51238362927) gameplay clearance
  checks passed at `7922d12a`.
- An occupied Step pattern must paint the encoded output, not just the generic
  item. The desktop now gives the original renderer a clipped, occupied cell
  while retaining drag previews and input. Directly populating machine storage
  missed the network listener in both [native](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51235085054) and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51235079694).
  Installing through the pattern slot allowed the [26.1.2 native](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51236832383)
  and [1.21.1 native](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51237804238) order cycles. The [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51236837602)
  also needed a fresh output request once the session existed. The resulting
  previews reached submission but did not dismiss on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51238451774)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51238446658). Closure and cancellation need distinct checks.
- A missing recipe viewer in the reduced Occultism launch caused a
  [world transition failure](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51234856746). The older desktop lacked shift
  input in the [transfer fixture](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51234871569). Corrected machine pilots
  passed on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51237529959) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51237535562) after the
  [initial comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51237524823) showed duplicate labels and lost cell
  artwork. [Controller, remote and wormhole originals on 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51239041234)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51239046053) establish additional work, not acceptance.


### Carving, tool previews and storage transfers

- `fa01c563` refreshes the Forge Rechiseled recipe after the held input
  changes. The native Forge and Fabric palettes have 25 choices. Both the
  [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240696772) and [Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240423193) paired reviews now find
  all 25 in each loaded, selected and converted capture on 1.20.1.
  On 1.21.11 the [NeoForge comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51242429152) and
  [Fabric desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240721564) passed. The [Fabric original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51241165035)
  needed the mapped screen origin in place of the Forge-only getters, then
  [passed](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51242424235). 26.x Fabric launches use the original mod file.
  After correcting the [26.3 evidence check](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51239590054), the
  [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51242068133) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51242073088) hosted reruns on
  `4ddabb49` passed. See the [26.2 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51243358108) and
  [26.3 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51243362975) paired reports.
- Two different projects use the same Chisel identifier. Their profiles now
  use `reborn` for Chisel Reborn and `teamchisel` for Chisel 3. The fixture
  lock records the actual project, file, version and hash for each of the
  12 Reborn and four Chisel 3 builds. The [first profile check](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51242924223)
  caught an incomplete reference allowlist. The [corrected check](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51243101678)
  passed. The [Reborn comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51242088132) shows all 60 cells, the
  enlarged input and the inventory after selecting a variant in ATM10's
  release. The separate [Fabric 26.1.2 pilot](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51242955480) passed.
- [Chisel 3 on 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240865698) exposed a missing renderer for its
  custom picture state. `055fb48b` moves the destination and clip while
  preserving the model-space rotation, center, zoom and shape. Its
  [desktop rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51242317426) and [comparison with the original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51243353196)
  show the selected stone variant, updated preview and the Auto Chisel
  with the player tray removed. Machine template picking, narrow window
  placement, search, repeated conversion and lifecycle behavior need more coverage.
- At `282bd0f9`, Step Crafter's ordered cancellation and preview dismissal
  passed on [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240870912) and [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240876241).
  The [Fabric 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51242186764) and [Fabric 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51242191629)
  checks passed at `c3a951db`. Refined Storage addon fixture checks include
  processing, smithing and stonecutting transfers, a locked duplicate
  stack and fluid substitution. See [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240881131),
  [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240886237), [Fabric 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51242077885)
  and [Fabric 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51242082846). Transmitter fixtures now place
  a live machine. See [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240437813), [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240890951),
  [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240895348), [Fabric 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240900216)
  and [Fabric 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240905102).
- Occultism satchel [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51239061654) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51239066684)
  pilots exercise real hand use against [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51239051162) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51239056529) originals. The initial controller, remote and
  wormhole [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51241501154) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51241506286) captures on
  `b46a6273` exposed edge and side-tab clipping. The subsequent change
  includes a separate JEI transfer and cursor round trip through the
  owning session. It needs independent confirmation.
- [Original Dank on 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240982259) required Shift on the mouse
  event as well as in keyboard state. [The rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51242181819) passed.
  Initial [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240987106) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240991423) desktop runs
  exposed the missing automatic source lock and a closed inventory in
  the input fixture. The [1.20.1 Fabric original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51241516397) required
  Forge Config API Port at launch. Pending reruns remain separate from
  the successful [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51241511266) and [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240976923)
  original captures.


### Creative search, carving and the two production packs

- The [Forge tab comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248060576) and [NeoForge tab comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248065592)
  pair the original [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51245137952) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51245144116) clients with
  [SIU on Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51245150303) and [SIU on NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51245156252) at `e2fd3e0b`.
  Selecting the search tab and immediately typing found the same three ATM Star
  results with All The Tweaks and XyCraft, and one crafting table with XyCraft.
  Both kept their results visible. The SIU title bar has a shorter field that
  scrolls horizontally. The player tray remained separate after resource reload.
- [Rechiseled on NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51243520414) and [Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51243525506) exposed a
  one-pixel translation in both axes. `b040d1c2` centers the 18-pixel item cell
  in the native 26-pixel well while retaining the entire hit target. Gameplay
  passed on [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51244241483) and [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51244246669). The [fresh comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51245308564)
  shows all 25 visible choices, zero offset and zero differing pixels in each
  1,600-pixel comparison area in three states. That measurement covers the
  selected crops, not whole frames.
- At `0c8bb22f`, [ATM11 1.0.0](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51245556206) passed 85 checks with 15 captures.
  [ATM10 8.8](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51245550992) reported eight failures in the new Rechiseled
  Chipped and Create routes. In both cases the input loaded and the native
  palette rendered. No characters reached the selected Core Lib text field.
  Selection, bulk conversion and the server inventory assertion then failed.
  `2fb8b3b0` reads the widget's live focus and exercises typing and clearing
  in isolated clients too. These additions need a new pack run.
- [Reborn on Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51242949522) and [Team Chisel on 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51243902080)
  passed, including a real picker choice and one point of tool wear on the
  Auto Chisel. The [1.21.1 launch](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51242943562) timed out during loading
  because CTM needed a later NeoForge build. Using the pack's 21.1.268
  resolved the [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51247256611) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51247251607) runs on
  `dfde9182`. [Launcher diagnostics](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51247241744) now detect the loading
  report without waiting for the game timeout. Station regressions passed on
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51243122955) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51243128031).

### Network storage, carried items and summoned entities

- On `0a565218` [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51243106823) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51243112240) reproduced
  a real cursor loss. An immediate menu broadcast overwrote the withdrawn
  stack before commit. `cf39d21f` delivers the original mouse action in its
  owning session before broadcasting. Both [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246525420) and
  [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246530842) isolated clients at `44bbae6b` passed 74 assertions
  each with nine captures, including repeated, partial and full storage
  interactions, JEI and closure. Newer [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248029404) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248034889) search scenarios exposed a second bug. A click on
  Clear could withdraw the previous frame's hovered emeralds. `10840d4d`
  resolves the widget at the current pointer and preserves the original
  search refocus after Clear.
- The satchel [first](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51243540482) and [second](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51243530422) tray placements
  ran while locked. The fixture now unlocks the tray during input and
  restores the prior setting at dismissal. [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248039847) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248045219) passed 108 and 144 checks respectively on `76e768e6`.
- The [old entity route](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51244230336) needed the entity hit location.
  The [new original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51244235933) crashed while drawing an invalid timed
  transporter. After the [first](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51244539224) and [second](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51244533644)
  desktop attempts, `bf0126ec` separated a timed normal Foliot from a permanent
  transporter. [Classic original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246591449), [modern original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246596228),
  [classic SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246601560) and [modern SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246606465) passed on
  `44bbae6b`. Labels and bar ends were refined after review. Additional
  [modern filter checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248055382) passed while [classic editing](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248050012)
  lost focus after mode changes and required a fix.
- [Functional Storage, Titanium and Dank Storage](drawers-dank.md) details the
  native and desktop comparisons. The [shortcut unit case](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51247246694)
  and [drawer centering case](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248845240) passed. The [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248126751),
  [Fabric original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248152353) and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248131761) all cleared an empty
  reserved cell while auto sorting was on. The follow-up covers both switch
  states. The first Fabric check [on 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248147347) used the other state.

### Pylons, data models and hosted launch constraints

- [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246551126), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246556474) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246561677)
  supplied the native pylon views on `44bbae6b`. The [modern automatic route](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246572160)
  opened, while [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246566881) fell back to the full publisher screen
  for all five pylons. Versions 4 and 5 wrap both kinds of slots with the same
  dummy inventory. `ea50443c` unwraps the real inventory for tray classification
  and cross-window transfer, retaining the original controls and owner line.
- Hostile Neural Networks [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246535871), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246541029) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246546271) passed alongside the [unit checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246519861).
  The expanded [first](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51245540821) and [second](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51245545887) reference
  clients resolved the directive before item registration and interacted
  empty-handed. Resolving it at use time fixed the [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248013518),
  [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248019059) and [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248024385)
  originals. Hosted comparisons are available for [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249116927),
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249121967) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249126957).
- The earlier `16248166` launches for [storage](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246093417),
  [storage on 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246098699), [Forge data models](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246103449)
  and [both](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246108092) [NeoForge clients](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246113258) hit a missing
  legacy Prism refmap. Runs cancelled for that common defect or superseded
  by a new fixture do not count as passes. The corrected `44bbae6b`
  evidence is linked above.


### Pack exercises, inventory fit and native controls

- Core Lib's focus handling passed on [ATM10's loader](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249530677),
  [ATM11's loader](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249535716), [1.20.1 Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249540595)
  and [26.1.2 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249545654) at `2fb8b3b0`. These are isolated clients.
  In [the whole ATM10 client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250488611), Create and Chipped search passed.
  Three Chipped checks still failed. The screenshot showed Smooth Stone Mini
  Tiles ahead of Stone Mini Tiles, while the test clicked the first match
  and asserted the second. At `c570556e` the driver locates the exact item in
  the visible list and clicks its button. The original result and server
  assertions remain.
- The Auto Chisel picker kept the stone query with a 360-unit-wide desktop
  at GUI scale 3 and after resizing to 1280×900 at scale 2. Reviewed
  `carving-narrow-search` and `carving-resize-open` on
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250703705) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250708835), `99a739d3`.
- [Pylons on 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249106760) passed including the harvester tool.
  On [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249101628) a synthetic shift modifier produced an ordinary
  pickup. The shared hosted input driver now holds Shift through the
  display and supplies the event modifier. Repeated on
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250411359) and [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250416002), both passed.
  Compare [Fireproof Boats and the Occultism books](occultism.md).
- Cooking for Blockheads [layout tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249219095), original
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248753915) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249785731) kitchens, and SIU
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250420399) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249229005) kitchens passed.
  A [previous fixture](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248758575) reused the oven and its fuel. Replacing
  the old block before constructing each case keeps the fuel test independent.
- Occultism network clients [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249676926) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249682034)
  passed. Step Crafter [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249696880) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249701230)
  each recorded 150 checks and 32 captures with batch crafting. The originals
  are [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249706086) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249711461). A tall grid could
  still cover the newly opened inventory. At `e0f26198` the initial placement
  considers window and HUD bounds without moving locked or pinned inventory.
- The [Hostile Neural Networks](../hostile-neural-networks.md) client now
  replays occupied slots to its original screen. This fixes a stale
  “No Data Model Found” panel missed by inventory checks alone. See the
  fresh desktop runs on [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250058929), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250064907)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250071099) and their paired
  [legacy](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51251646409), [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51251650661) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51251654956)
  version comparisons.
- Desktop widget owner and payload tests on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51251637229)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51252504346) passed in the Fabric source sets. The
  [NeoForge selection](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51251641804) found no tests. The initial
  [drawer](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51252870964) and [Apotheosis](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51252876278) jobs at
  `dc0b6c6a` stopped during configuration because the new Titanium
  mixin manifest lacked the legacy Forge refmap. Added it in `c8f83d7d`.
  Two cancelled jobs provide no gameplay evidence.


### ATM10 client, transfer modes and machine controls

- [ATM10 8.8](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51253304318) at `c570556e` passed all 180 checks, with 31
  captures. The selected Chipped entry, output and payment assertions passed.
  This full pack launch exercises a defined set of screens.
  The later adapters need fresh pack runs.
- [Placement tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51253786087) passed, but the live checks still detected
  overlap on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51253790906) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51253796078).
  Newly created windows start with dragging locked. Initial placement now
  respects the explicit move, lock and pin opt-outs. The [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51255026209)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51255031768) Step Crafter checks at `f4d0a379` both passed.
- The [initial Industrial Foregoing attempt](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250498017) timed out.
  With per-provider geometry, [1.20.1 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51254040216) and
  [26.1.2 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51254045340) shared-source tests, [layout tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51254050456)
  and a [26.1.2 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51254055987) passed. The dissolution chamber now
  has real server checks for side configuration, redstone and upgrades. See
  [the original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51254350262) and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51255612301) on 1.21.1, and
  [the 26.1.2 rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256003248) with the relocated help control.
- [Cooking for Blockheads](../cooking-for-blockheads.md) selection stalled
  on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51252674119) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51252520992) before deferred Balm
  registration. [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51254906010) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51254910758) recipe
  selection and bread delivery passed at `efa6e0a2`. The added cutting
  board case then found a missing result preview in both clients
  ([1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256289691), [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256294287)), while both originals
  ([1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256303799), [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256308900)) showed the result.
- Energy Meter originals on [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51252658847), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51252653897)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51252663855) exercise the actual block use path. Forge's
  [mode and restore](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51253920641) passed. Both new versions initially
  crashed at the missing slot hit test ([1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51253909525),
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51253915311)). The control-only screen now reports no slot.
  A second pass ([1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51254896819), [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51254902015)) caught
  a bad assertion on the display copy of the setting. The driver now
  reads the actual block entity on the server, independently of the client.
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256084709) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256089440) passed at `6175e0d6`,
  including Graph, Redstone, Configuration, and the two-use monitor opening.
  The original external monitor currently offers no controls. Its desktop
  repeats the original item's work-in-progress message. Verify live
  nonzero readings, all directions, edited limits and guide return separately.

### Machine controls and container transitions

* **Pipez**. Both the original and desktop use a connected extraction arm
  with an Ultimate Upgrade. The Forge interaction depends on where the
  server sees the player looking. After the [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256780982) and
  [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51257444555) failed to open, aiming at the arm enabled the
  [original opening](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51258207965). The driver switches tabs, opens Add,
  cancels back to the extractor, reopens, types `minecraft:stone`, submits
  and checks the filter on the server. Resolving character input against
  the screen subclass linked an absent optional Mekanism type in the
  [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51258738746). Resolving on the base Screen preserves the
  upstream override without linking optional classes.
  The extended reference passes on `7a3ff93f`
  ([Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260016029), [ATM10 version](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260005351),
  [ATM11 version](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260010450)). Corresponding desktop passes are
  [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51258955271), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51258728626) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51258734223).
  This checks packet ownership across a successor menu. See the
  [Pipez interaction review](pipez.md) for further control, scrolling,
  sample, destination and persistence checks.
* **Torchmaster**. The [NeoForge original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260032196) and
  [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260021377) on `7a3ff93f` show one title, matching
  description and eye states, with a separate desktop title bar. Each
  transition is checked against server state including the return to
  the starting value. The [Fabric reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260037058) and
  [Fabric desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260027099) initially stopped at the interactive
  dependency installer. The [reference retry](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260900036) uses a pinned
  owo-lib archive alongside the same Torchmaster jar. The client-only
  light settings and world highlights are separate behaviors.
* **Energy Meter**. [Legacy desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51257231061) at `19a1caab`
  restored the translated single title after a [missing common kitchen
  interface](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256094449) was corrected in `d4657aa6`.
* **Cooking for Blockheads**. The cutting board produced planks on
  the server but showed an empty preview on the desktop. A menu-scoped
  update now reaches the kitchen preview before recording the remote slot.
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51257760434) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51257765292) passed at `20746e8f`
  against the [first](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256303799) and [second](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256308900) originals.
  The oven runs include 200 cooking ticks and real output
  ([1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51258222396), [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51258227300)). The
  [1.21.1 reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51258212725) passed. The [26.1.2 reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51258217455)
  missed the thin basket outline. [Retesting](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260041950) after clearing
  dropped items and aiming at the basket passed. The [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256757135)
  and [Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256763148) legacy book runs predate the last translation change.
* **Dank Storage**. The [1.20.1 Fabric desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51254621360) and
  [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256284689) exposed the same mistake in the expected
  slot count. The plain Fabric slot splits 97 items into 64 and 33.
  [Reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51257884652) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51257890062) now check that
  split, with [both](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51257236921) [1.21.1 runs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51257242227) recorded
  in [the storage notes](drawers-dank.md).
* Additional opening paths and measurements are in [Apotheosis](apotheosis.md)
  and [Industrial Foregoing](industrial.md). The [original transport
  run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260137816) used seven conveyor and three transporter upgrades.
  The [Forge machine run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260132841) includes the three additional
  Black Hole forms. These are original-game observations only.

* [Fabric desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260894969) also passed the original lantern
  toggle and restore sequence in `29fbbaf7`. The ATM10-version
  Industrial [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260595598) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260590378)
  passed the machine profile at `56cbba75`. This excludes the
  separate Infinity and transport profile.

### Item sources and original input paths

* **Pocket Storage**. The original [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51259368811) and
  [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51259363124) runs opened each tier, paged through the largest
  inventory and returned a single item from a split. The first desktop runs
  on [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260565113) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260559746) transferred to the
  hotbar because the player inventory had focus. After focusing the intended
  target, [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51261910076) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51263321466) passed, including
  the server count. See [Pocket Storage](../pocket-storage.md).
* **Pipez**. [1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260905098) still requires the modifiers argument
  on character events. The driver now constructs the correct input record.
  Desktop [1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51262303407), [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260909578) and
  [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51262309004) passed filter entry, verification and return.
* **Baubley Heart Canisters**. [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260570313) includes the second
  hand and source checks. The [26.3 compilation](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260585352) caught the
  changed swing signature. [Animating the bow](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51261887162) still did not
  send an attack to the server. Pressing the attack key through Minecraft
  restored the opening in both [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264275102) and
  [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264281170) at `f5a6e6c7`.
* **Balm catalogs**. Eagerly resolving a non-pack launcher pin prevented
  [Farming](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260987840) and [unrelated Jewelry](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260997830) jobs from
  starting. Resolve dependencies only for the requested loader and use
  the pack archive when available. The expanded market search, clear,
  purchase and delivery references passed on [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264264229),
  [ATM10 version](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264269626) and [ATM11 version](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51263288472).
  [Market layout tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264252221) and the [26.1.2 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264718466)
  also passed. Check pack-specific offers and client scaling separately.
* **Iron's Jewelry and Artifice**. [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51261892801) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51261898668) could not resolve Jewelry before the exact
  CurseMaven modules were added to the repository filter. The
  [original 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51261279901) and [original 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51261284520) station
  and guide paths passed on the [first](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51262975679) and
  [second](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51262981583) desktops at `1f241eed`. The preview lost its
  bottom border in the 1.21.1 capture. Recheck both after the height fix.
  Artifice's flintlock and musket share a 41-slot gun menu. Earlier checks
  wrongly expected the item ID as the menu ID. Corrected original runs on
  [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264706437), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264700633) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264711786).
* **Industrial Foregoing**. The Forge archive now includes the Titanium
  mixins ([577 checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260918992)). The base [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264308435)
  and [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264302981) profiles check MIFA as well as the Mycelial
  generator tint after a white rectangle was observed only on the desktop.
  [1.21.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264286740) passed the placed backpack and ghost actions.
  In the 26.1.2 beta the [original client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264292068) remained stale
  after copying a transporter filter. The [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264297648) requires
  live updates including replacement and removal.
* **Evidence collection**. Fabric Maven returned HTTP 502 while Gradle
  configured unrelated projects, including [this 26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51263277684).
  A single retry now retains the first configuration log and only applies
  to transient Fabric Maven gateway failures before Gradle starts a task.
  [Hosted staging and retry tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264246252) cover retry exhaustion,
  missing artifacts and rejection after task execution.


### Attachments, item sources and machine state

* **Easy Villagers** at `5d1680bf`. The [ATM10 target](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51267730308)
  and [ATM11 target](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51267723998) passed the packaged routes, including
  server checks after both Auto Trader order arrows, populated machines
  and cycling the merchant. [Layout and control contracts](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51267718512)
  also passed. The trader uses the ordinary merchant menu. Its cycle
  attachment receives keys only on the owning foreground window. The
  [earlier reference validator](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51267147238) mistook the second capture
  for a different menu. Both views now require the vanilla merchant ID.
* **Iron's Arms ’n Artifice** at `37e2d1d6`. [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51268053064)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51268039930) exercised both firearms, held-slot locks,
  socket restoration, selection and clearing from inventory and storage.
  Compare the [original musket and flintlock](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51268046518) with the complete
  176-pixel preview aperture. A barrel can approach the left edge as the
  preview rotates. [Forge original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51268064805) also passed.
* **Desktop API**. The [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51268028985), [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51268034439)
  and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51267125241) Fabric contracts passed after the test fixture
  supplied item components for headless wheel checks. The first two
  targets also needed the live attachment list on the owner. The
  [26.3 window controls](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51267747867) exercised world clicks and holding
  an attack. [Vigor Bow](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51267753199) separately timed out entering sneak
  before its punch. The hosted driver now sends the actual Shift binding.
* **Mekanism** at `d02c0213`. The [machine run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51267136321) and
  [devices without Generators](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51267130693) passed on NeoForge 1.21.1.
  Afterward, `d8166668` shared the viewer and transport state across both
  loaders. [QIO framing tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51268397835) cover ordered assembly.
  Retest both endpoints together because the new fragments carry an offset.
  The [first Forge compilation](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51267741767) rejected injection into
  an interface. `da5bd229` moved caption handling to the owning screen.
* **Industrial Foregoing**. The [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51266126074)
  confirms that filter edits reach the server before the source client
  refreshes. Reloading the chunk reveals the correct result. The desktop
  requires an immediate update. See [interaction notes](industrial.md).
* **XyCraft**. [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51268023372), [ATM10 target](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51268012205)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51268017646) originals at `37e2d1d6` opened the Fabricator,
  Soaryn Box and Collector. Both NeoForge releases also opened Buffer.
  The driver used the installed blocks and separately confirmed that the
  engineering table was disabled by the world feature set. On NeoForge
  the same restriction applied to Proto and Charger. The driver records
  blocked interactions separately and checks both logical sides. These
  observations apply to default worlds. See the [opt-in probes](xycraft.md)
  for experimental features. The separate 26.1.2 release runs outside ATM11.


### Machine sources, cursor conservation and native controls

* **XyCraft**. [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51272869816), [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51272864417) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51272875569) originals at `1a4a0992` exercised all three
  redstone choices and copied a recipe from a stack of four ingots.
  The [first ATM10 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51270115001) found invisible panels.
  Correcting the doubly translated clip restored the controls but left
  [washed out artwork](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51274831672). [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51270125410) also showed the
  wrong tint. Keeping the underlying plate's opacity fixed both.
  [Forge's failed copy](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51271829416) exposed a second issue. Forge commits
  the menu cursor after a native action, so clearing that cursor could
  discard the original stack. `ca2de03f` restored the previous cursor for
  recipe copies and left committed storage results with their session owner.
  [Forge desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51275419047) at `02e2d93b` and [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51275604469)
  at `21924dd0` passed the openings, mode changes and recipe checks.
  [26.1.2 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51271823139) exercised the same inputs at `92406710`.
  Reviewed [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51276822939), [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51276817329) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51274101004) side by side. The Collector, Box and Fabricator
  preserve the native hex panels. The redstone controls are outside the
  frame, the recipe preview shows nine nuggets, and four ingots are back
  in inventory. Both newer releases retain the five Buffer columns.
  [XyCraft Machines](xycraft.md) covers tank assembly, the Ore Tap and
  opt-in worlds separately.
* **Mystical Agriculture**. [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51272892872), [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51272881564)
  and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51272887204) passed on `1a4a0992` after preserving the
  upstream opening factory and binding the server window to its original
  block. These runs predate the removal and replacement probes.
* **Iron's Spells**. After [the initial failure](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51271835563),
  `b791ad03` reconstructed the Scroll Forge from its opening position.
  On newer clients a single quill press emits two button commands. Queue
  both for the same authenticated menu and refresh the state ID after
  acknowledgement. [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51275424769) passed at `02e2d93b`, including
  socket selection, inscription and extraction. Reviewed the [paired
  images](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51276792749) against [the original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51272898483). The
  [Forge pilot](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51275818363) still disagreed on server preview state.
* **Industrial Foregoing**. The [Forge original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51274112178) and
  [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51274106527) at `6b52dacb` covered the attachment hovers.
  [ATM10 equipment](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51274118293) and [ATM11 machines](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51274123967)
  passed too. See [Industrial Foregoing](industrial.md).
* **Mekanism**. At `21924dd0`, [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51275806797) and
  [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51275801207) each ran 158 checks, including JEI transfer
  to the selected QIO grid, clearance and conservation. See
  [Mekanism](mekanism.md) for the separate machine coverage.
  The [placement test](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51275408455) passed at `02e2d93b`.
* **QuarryPlus**. [Gradle configuration](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51274658666) rejected a newer
  Fabric Loom dependency before launching any affected clients.
  `22697706` selected compatible compile inputs. [Layout tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51275413866),
  [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51275430746) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51275436467) passed at `02e2d93b`.
  Compared [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51276785599) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51276780295) with
  the original clients at `21924dd0`. The control reversals and filter
  contents were visible. Missing debug separators and stale client updates
  on rapid replacement require follow-up despite the green input checks.
* **RFTools and XNet**. [Original ATM10 machines](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51275610624)
  at `21924dd0` covered 53 physical openings. The Screen requires
  sneak-use for configuration. [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51275616180) stalled replacing
  the first shield with the second. Map each tier to its real shared
  menu and require the old projector to disappear before placing a new one.
  Keep the scanner recipe panel, quantity buttons and machine controls
  beside the player inventory as distinct native regions.


### Full-pack openings, special machines and shared player inventories

* **Pack smoke tests**. Both production clients with their full mod lists
  ran at `6ba51b3c`. [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51278498511) recorded 180 checks and 31 captures.
  [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51278504061) recorded 85 checks and 15 captures. Neither log reported
  a declined template or a failed template callback. These counts cover
  the scripted routes on that revision. They exclude later integrations,
  most recipe paths and the remaining usability and performance work.
* **Aether and spell books**. Compare [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51278487169) with its
  [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51278674463), [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51277251211) with its [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51278481063)
  and both Fabric clients at `6e45aef2` ([1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51280743462), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51280748611))
  with the [older](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51277767331) and [newer](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51277761541) stock clients.
  See [Aether](aether.md) and [spell books](spellbooks.md) for remaining cases.
  Two active spell-station viewers passed on [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51280720702)
  at `6e45aef2` and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51278662546) at `f12b5d27`.
* **Mystical Agriculture**. Removal and replacement scenarios at `6e45aef2`
  passed on [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51280737684), [ATM10 versions](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51280726556) and
  [ATM11 versions](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51280732262). See [station coverage](../mystical-agriculture.md).
* **QuarryPlus**. At `6e45aef2`, [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51280715212) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51280709438)
  on 26.1.2 produced [32 paired frames](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51282283845). Reviewed populated
  storage before and after resize, the Mover labels and help states.
  [Fabric 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51282289626) and its [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51282295041) passed at
  `ca14ae1c`. [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51280686859) could not open an expanded module because
  its factory reads the selected hand and supplies an empty opening payload.
  `49bf5963` allows the hand-backed factory for this menu only. Recheck
  against the [original missing-row case](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51278065675) after the unrelated
  router compilation failure. See [QuarryPlus](../quarryplus.md).
* **RFTools and XNet**. [Initial visual comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51278651450) exposed
  duplicate player slots through McJtyLib wrappers and an unused card slot
  over the crafting panel. The harness now checks all 36 physical owners
  and reports template fallback as an error. [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51280692674),
  [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51281338711) and [Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51281344447) found the Composer and
  Screen cut through module rows. The controller's stock drawing also
  includes an 80-pixel strip west of the declared image. `978c92fd`
  keeps complete columns and both router lists. [Scanner](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51277229284)
  exposed a custom picture type on 26.1.2. `ca14ae1c` retains the scan mesh
  and camera with a transformed screen quad. The [unmodified NeoForge client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51282272577)
  still showed tier one after a creative break, before placing tier two.
  Keep the tier transitions open pending server and client state checks.
* **Ars and Occultism**. [Lectern](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51279739692) and [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51279751278)
  at `92dfb463` exercised the search text and slider on 1.21.1.
  [Spirit filters](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51282457013) passed again at `0b2a407a`. A populated
  Warp Nexus dispenses the item instead of opening its editor. Revisit
  [original Nexus](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51282469389) and [remote lectern](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51282451603) openings.
* **Additional interfaces**. [Gadget manager](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51282439898) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51281333223)
  originals show the Template Manager needs a container route. The older
  Modification Table wraps inventory slots. Confirm both clients through
  real upgrades and template actions. The [Forge compile](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51282445801)
  failed on the router settings constructor. `3b200fe5` resolves the
  publisher constructor at runtime. [Forge Mekanism](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51281322407)
  retained 37 items on the cursor after a stale menu revision rejected
  their return. Keep item conservation and stale-revision rejection in
  the regression checks.


### Machine banks, held editors and remote owners

* **McJtyLib, XNet and RFTools**. [Control geometry](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51283549624) and
  [paired 1.21.1 captures](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51285265691) covered all 53 placed machine
  variants. `978c92fd` keeps XNet's 80-pixel extension and the vertical
  controls. `2ec52623` translates raw gradients in the original render
  passes. [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51286384888), [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51285704600) and
  [26.1.2 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51284016557) opened all stations and verified the timer
  against both client and server. The [Fabric original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51286390359)
  uses the same station list. With `6d389b91`, [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288007668)
  and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288024085) runs on 1.21.1 added crafting card, filter,
  tablet and redstone information via held use. [Review](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51289766041)
  compares that pair. The empty 1.21.1 scanner lost its axes, the crafter
  split its output frame and the projector sliced through its control
  column. Recheck `6b4746c0` for these, the custom tooltips and clipping.
  The empty 26.1.2 publisher preview is black. A populated scan is needed
  to verify that path. With explicit placement updates the 26.1.2 NeoForge
  [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51287990281) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51287999182) both got past all
  shield openings but timed out on client removal after the server cleared
  the block. Track that independently of connected tablets and tool editors.
* **Modular Routers**. At `d7e47eac`, [ATM10 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51282831274)
  and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51282843451) included Mekanistic Routers.
  [ATM11 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51282837074) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51282850115) included
  installed and held openings. The expanded [Forge desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51287618797)
  passed at `1d84e2d3`. Follow-up [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288746988),
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288730919) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288739553) publisher runs cover
  nested editors. The [1.21.1 help rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288715091) exposed an optional
  highlight list. `6b4746c0` retains the text for untargeted help.
  On 26.2.0.90 the [publisher alone](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51285698132) references a removed
  event class. Check the replacement foreground registration separately.
* **Gadgets and controls**. Initial comparisons on [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51284258075),
  [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51284010523) and [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51286396512) exposed the missing
  modification list. The [clip tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51286379080) used Fabric's test
  sources after the [Forge task](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51285259418) had none. The held filter
  then exposed a [missing opening buffer](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51286894419). The
  [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288839193) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288961142) exercised moving
  the pointer before a player click and saving a named template. Repeat
  after simplifying to the shared native payload path. [Forge QuarryPlus](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51284950539)
  reopened the default filter despite the publisher's missing tag.
  [Fabric comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51284004160), [Pylons Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51284956571) and
  [Pylons NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51283747628) provide additional focused evidence.
* **Ars and Mekanism**. The [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51284233660) and [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51284239620)
  originals showed sneaking into the Nexus uses the dispenser, while its
  destination selector stays native. The [1.21.1 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51287143104)
  passed on `d96c8dd0` including the held Warp Index. Investigate the
  [Forge Nexus](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51287165514) setup and equipped Index. Magica
  [Forge original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288040189) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288032589) exercised
  inscription and held editors. The [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288825479)
  and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288818858) added a real Self + Rift cast with inventory
  transfers at `a01182da`. The Forge cursor revision [regression](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51284638524)
  passed. The [next QIO run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51284968605) conserved the items but
  lost search text on shrink. Both [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51287150186) and
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51287157545) passed with resize persistence at `d96c8dd0`.


* **Routing follow-up**. The [26.1.2 router rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288722876)
  passed with 259 checks and 28 captures including the help popup.
  [Integrated Dynamics on 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51286875170) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51286881354)
  opened with SIU absent. `4033fcde` implements the pack adapters.
  Verify the scoped value changes from `10e2182a`. The [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288976028)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288832197) LaserIO publisher checks now distinguish
  the inventory after reload from a card editor. `5edae11c` supplies
  the desktop routes. Neither registration nor these original-only
  captures count as desktop acceptance.


### Cable parts, projection and item ownership

* The [1.21.1 scanner rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51290107615) at `6b4746c0` passed the
  RGB axis assertion, and the captures show the complete orange output
  border and four projector panels. [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51290114212) could not load
  the synthetic argument class. `b27f524b` uses a direct render redirect
  for both legacy clients and removes the bottom line from the control
  bank. The [tablet owner unit](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51291294900) covers distinct cards.
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51291301860) and [26.1.2 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51291308084) showed normal
  use of a creative screen does not open it. `2b410c98` uses the same
  sneak action as the regular screen. The [26.1.2 NeoForge trace](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51290101321)
  confirms the old shield **and** its live block entity remained client
  side. Inspect the prediction before testing a fix.
* [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51291314506) passed on `a732aac5` using an equipped Warp
  Index with the [same native shortcut](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51291327251). The
  [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51290133639) and [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51290120643) router reruns include
  full help and nested editors. [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288707602) progressed past the
  missing event and then called an obsolete numeric field API.
  The [Gadgets Forge original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51289354465) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51289347424)
  exercised the simplified native filter route.
* The original installed cable parts opened on [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51291507492)
  and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51291514371) at `ba7b5dbd`. `3bacb35b` includes the
  writer shared by Tunnels and Crafting and the addon terminal layouts.
  Test nested settings, configured networks and actual transfers before
  acceptance. [Utility Vest original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51292691125) and
  [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51292682978) need a fresh check of the inventory banks.
* A [configuration failure](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51291990926) at `ed32b19b` prevented
  launching the LaserIO and RFTools batch on every loader. The
  `a66b9976` correction declares the required Legacy Forge refmap.
  Those earlier jobs provide no gameplay evidence.


### Terminal, display and equipment follow-up

* The [1.21.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51293822614) and [26.1.2 Fabric original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51293028302)
  opened the four configured tablets on the sneak-use correction.
  [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51292530161) and [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51292523646) on the preceding desktop
  revision attempted to include slot 7 from the placed machine in the
  handheld screen. This caused an automatic layout fallback. `a1c71054`
  keeps the tablet's live display with its two-pixel rim and excludes all
  machine and inventory cells. Its native interior is 128 pixels on older
  versions and 150 on 26.x. The [shield trace](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51293815804) recorded air
  on both sides before the client reverted the state. The next original
  compares a vanilla furnace with the same creative break sequence.
* **Integrated Dynamics**. At `a66b9976` both machine suites passed
  ([1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51292547735), [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51292541964)) against the
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51292553601) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51292559387) originals. Review
  found a missing right-hand guidebook page on 1.21.1. `229a8179`
  adds forward and backward actions and checks both halves. The
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51293801668) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51293808598) original cable
  suites also exercised nested settings. Repeat with populated storage.
* The [26.2 speed editor](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51293021679) round-tripped 12.5 on the server
  with its restored numeric predicate. [Forge Magica](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51293059562)
  and [26.1.2 Magica](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51293053875) exercised Rift and the positional
  sorting policy. [Astral](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51294111499) passed on desktop. The
  [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51294117491) reached a standalone screen that the observer
  initially treated as a menu. [Utility Vest](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51294730738) passed at
  `70e6e634` with a test-only Curios body assignment. The first
  [stock client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51292691125) missed a wrapped player slot and the
  [first SIU run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51292682978) failed on equip. The [new original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51294724364)
  advanced to the radial, where the same standalone capture issue applied.
  Verify body slot availability under actual pack data.
* See [Direwolf20 integrations](direwolf20.md) for the three Gadgets
  comparisons. [LaserIO 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51293829947) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51293835981)
  passed at `a4f2164f`. [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51293841361) rejected the modern
  wheel signature. `ce15a9da` separates that hook. The original Just
  Dire Things runs reached all 28 menus on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51294103868) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51294097430). Desktop work remains distinct from these baselines.


### Hosted control checks and linked devices

* [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295102826), [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295096197) and
  [Fabric 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295088647) produced 66 desktop frames each on
  `229a8179`. The [original 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51293822614) monitor tablet and
  desktop both display the 128-pixel live area and the two side buttons.
  The larger Fabric monitor retains the 150-pixel display. The remote
  is a monitor, so its backing machine slots cannot act as click targets.
  Check installed modules, transfer, the remaining controls and the later
  legacy tooltip pass. [McJty layout unit checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295927030) passed.
* The SIU-free [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295569033), [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295580803) and
  [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295587036) NeoForge controls at `471e931c` reproduced the
  ghost block on a vanilla furnace in the machine chunk. Break prediction
  and server removal both reported air before client restoration. The
  [Forge control](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295576108) passed. Keep this open until block
  updates are understood and verified in both drivers.
* [LaserIO Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295265847) passed its controller checks but the
  item panel was blank. The [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295278086) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295271625)
  comparison jobs assembled evidence. Review found additional blank panels
  on ATM10. The correction passes the native pose through the legacy
  graphics wrappers, with a mode-cell pixel assertion.
* Both [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51294084494) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51294090881) network desktops
  stopped on parked slots. Subtracting the slot border from the publisher's
  minimum integer anchor overflowed before the geometry hook. Shared
  capture now retains the index and player flag with an inactive cell
  when the framed rectangle is unrepresentable. [Boundary tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51297530383)
  include real negative origins. [Ordered frame tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51297535189)
  cover the shared terminal assembler. The original [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295914606)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295920558) networks include connected storage.
* [Vest reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295908061) completed the [vest comparison](vest.md).
  [Astral reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295561808) covers the book. [Ars on Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51291321050)
  exercised the equipped Warp Index and [Ars on 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295298976)
  included a secondary lectern. Check the new positional sorting policy.
* [Ledger checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51297037005) passed. A duplicate Groovy variable
  prevented Gradle setup at `1ca2e68a` and `4e147043`
  ([example](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51297043927)). `bd97554e` resolved the collision. The
  subsequent native pointer consolidation removes that declaration.

* [Just Dire Things unit checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51297524524) passed at `bd97554e`.
  The [Astral launch](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51297578602) found the staged Ender Ocular mixin
  registration had preceded its class. The source and source set are
  present together from `d0987103`. Discard the affected early
  Forge and NeoForge launches as gameplay evidence.


### Live terminal grids, ghost samples and manuals

* The original Integrated Dynamics screens [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51298939687)
  and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51298947609) and the corresponding SIU clients
  [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51298926114) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51298932947) at `ecf3208c`
  produced the [first](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51300220176) and [second](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51300226683) comparisons.
  A successful extraction still left a one-column terminal in the first
  attempt. The later full grid and crafting tab runs at `d9998843`
  compare [ATM10 native](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51302513098) with [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51302501373) and
  [ATM11 native](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51302519930) with [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51302506483).
  Scripting was only loaded in the first pack fixture.
* The EvilCraft [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51303513465) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51303520171) desktops
  at `a69e093f` exercised four upgrade sockets and the Exalted Crafter.
  Compare [ATM10 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51302932132) and [ATM11 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51302939794).
  A model transition alone did not settle whether the previous page was
  painted. Keep the extra rendered-page assertion open.
* At `7a504310` the native-action boundary passed [legacy](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51300539190),
  [1.21](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51300547062) and [26 series](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51300553069) contract checks.
  JEI sample press, cancellation, drop, server readback and next click
  ran on [LaserIO](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51300934903) and [Just Dire Things](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51300941247) at
  `b339e5ab`. [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51302526757) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51302533305) cover
  LaserIO at `d9998843`. See the [device notes](direwolf20.md).
* See [Nature's Aura](aura.md) for cache label clearance and
  [Reliquary](reliquary.md) for belt and Tome results.
* CI preparation at `3311494f` retains the first log and retries one
  Fabric Maven read timeout during configuration only. [Hosted checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51305629154)
  cover the pre-task boundary. Dependency failures such as
  [this run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51303946952) carry no gameplay evidence.


### Opening data, pipes and pre-launch dependency resolution

* Registering server callbacks had excluded a menu from the automatic
  transport. Classic Pipes' opening reader then received a null buffer.
  At `fcdf0a58` an explicit `usesNativeOpening()` lets the original
  transport carry the publisher's bytes while retaining server lifecycle
  and quick-move hooks. A declined or unsupported native menu must stay
  with the publisher. Existing custom factories retain their own codecs.
  The updated request, cancellation, Leave One and stock tests at
  `edf3b49b` passed on [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51308736105) and
  [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51308743525). The earlier [Forge null-buffer
  failure](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51306882077) and [NeoForge 26.1.2 compilation failure](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51308753560)
  are not valid gameplay results.
* Modern Dynamics controls were captured using item and fluid pipes,
  attaching and using the south arm. [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51307870705) and
  [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51307877099) originals at `45c5c714` verify a hopper expanding
  three samples to five, diamond custody, high redstone and tab folding.
  [Fabric original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51309372484) uses the upstream 0.7 beta's fixed-width
  numbers and VarInt ordinals. NeoForge uses VarInts for both.
  [First desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51307863602) showed the expanded flyout but incorrectly
  assumed the inventory was already open. The test now opens it by action
  and checks the displayed screen when mounting each subsequent attachment.
* [Amendments](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51308065102) inserted a pickup into a hand owned by a live
  desktop session. The injection at `2c312b69` refuses just that hand.
  The other hand and ordinary item pickup remain available. Compare the
  [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51308057769) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51310214031) originals.
* The initial NeoForge shield patch resolved all four consecutive projector
  placements. [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51303940990) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51303953807) then lost block
  broadcasts after the Inventory Checker. The same lazy attachment access
  occurs in the display and matter transmitter client serializers.
  The four targeted constructors now create publisher defaults before
  level assignment. The [resource expansion error](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51310177999) came from
  nested class names in a processed manifest. Only the top-level mixin
  build can verify the fix. Verify saved filters and color after reload too.
* Prism attempted to resolve all six Fabric API versions even during a
  single dedicated Forge client launch. [Dependency timeout](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51304927744)
  and [unit timeout](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51308714792) prevented compilation. Packaged
  launches at `37bdd0e9` isolate Fabric resolution. `f85310c0`
  also handles an explicit single test task. All aggregate requests still
  resolve the full set of projects.


### Pack terminals, pipe attachments and native editors

* At `77797819` [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51312265588) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51312204774) both reached
  256 checks and 40 frames on the Cyclops network, including the compact grid,
  recipe planner and delivery. [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51313154434) and its [baseline](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51313160211)
  cover the smaller legacy case. Job cancellation and the newer protocol split
  require fresh evidence. A [1.21.11 terminal callback](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51313147903) used a different lambda.
* [Classic Pipes on Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51308736105), [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51308743525),
  [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51312211657), [Fabric 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51313453414) and
  [Fabric 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51313460363) exercised provider, filter and requester.
  The transfer label [1.21.1 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51312246134) and [26.1.2 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51312218906)
  worked. The reference driver looked up the held item before registration.
  The [aim check](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51313441445) exposed the mismatch. Retest with live item lookup.
* Modern Dynamics originals [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51309372484), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51307870705)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51307877099) provided actual pipe arm hits. On the desktop the
  test first had to focus the destination after opening inventory. The
  [server had the correct sample](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51312484951) but the ghost cell was empty.
  The publisher reads the attachment directly and fluid slots never contain
  an item stack. Replicate changed filter resources per session. The
  [26.1.2 retest](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51314123449) confirmed the five unlocked wells, ghost,
  redstone selection and all 13 diamonds. [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51314142888) required a newer
  loader. Only the dedicated fixture now asks for 26.3.0.102.
* The early attachment creation fix passed the [26.1.2 machine run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51312185386)
  with 630 checks and 66 frames, and [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51313277858). On
  [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51313284014) RFTools Base 9.0.4 asked McJtyLib 11.0.6 for an
  IndexModifier on a player inventory wrapper while creating a locked hotbar slot.
  Exercise the targeted card fix separately. Visual review and data reload remain open.
* See [Amendments](amendments.md) and [FTB Filter System](ftb-filter.md).
  [Forbidden 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51312232380) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51312225699) used normal feature
  flags. The [preview](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51313304439) was a separate opt-in. Retest the revised layout.

* The delayed registry lookup restored the [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51314419757) and [standalone 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51314427223)
  Transfer Labels baselines. Modern Dynamics now passed on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51314117340)
  and [1.20.1 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51314129740). The attached Clibano layout passed
  [unit](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51314397332), [regular](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51314405137) and [preview](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51314412201).
  The ATM10 [job controls](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51314235392) and [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51314229984) both passed.


### Tables, terminals and network windows

* Compare the baseline to both FramedBlocks installs. [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51316709725) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51316716681) exercise single, hidden and double storage and powered
  and ordinary saws. [1.21.1 with AE2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51316724297) and [26.1.2 with AE2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51316731099)
  use the same saw menu ID but add input and output slots and two left tabs.
  Native slot counts match. The original arrow discrepancy and the subsequent
  search, scroll, pattern and material checks are covered by the
  [FramedBlocks record](framing.md).
* Twilight Forest hides nine ingredient slots offscreen. Its visible work area
  and raised recipe book are both retained. Compare [original 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51313134011)
  and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317127343), [original 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51313141451) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317133664).
  Neither opening run proves material recovery or all six controls.
* [RFTools 26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51315095102) now opens the crafting card with the actual player
  slot locked. Modern Dynamics 26.3 reaches the same redstone issue in both
  [reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51315107007) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51315101079). Keep this case open.
* [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51315930051), [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51315916994) and [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51315923767)
  Logistics Networks pilots predate the [node, modal and transport checks](logistics-networks.md).
  [Classic Pipes](classic-pipes.md), [Transfer Labels](transfer-labels.md),
  [Forbidden and Arcanus](forbidden-arcanus.md) and [Cyclops](cyclops.md)
  have separate visual and interaction records.
* [Automation 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51316678560), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51316685817) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51316695275)
  give the original screen owners for the factory editor and peripherals where present.
  The portable terminal and programming layers retain their own input and subscriptions.
  Recheck the subsequent functional extensions. Draconic's [reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51315378458)
  and [native baseline with SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51315373244) both predate the desktop pilot.


### Follow-up interaction checks

* The [Twilight Forest desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51318182785) and [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51318189644) on 1.21.1
  exercise all six selectors. Each desktop click changes the corresponding field
  on the real server menu. No successful craft or spent experience is implied.
* [FramedBlocks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51318636645) and [its original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51318643556) exercise two
  recipe choices. [The AE2 variant](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51318623269) changed modes correctly but
  showed the encode arrow in the initial crafting frame. The [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51318630168)
  sets its visibility after the screen has attached. Replaying the current state
  when attaching the native listener fixes the ordering without changing the
  block state. [Current checks](framing.md) verify the arrow in all three states.
* Logistics Networks ran on [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317596131), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317565429) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317581310) with [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317603493), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317573060)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317588701) originals and a [window test](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317557418).
  These cover the node modal and channel choice before the filter snapshot changes.
* Integrated Dynamics passed the changed book and machine checks on
  [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51318650560), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51316189308) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317341147).
  EvilCraft passed [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51318656771), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51316195104) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317347973). The network [26.3 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317329205) and
  [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317334473) include crafting plan and cancellation.
* [26.1.2 Factory Manager](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51318203718) covers the IDE. Advanced Peripherals
  duplicated all player slots in the older [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51318210043) and
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51318197021) runs. Reuse the loader's inventory owner resolver
  and require 36 player slots and a separate card socket on the server.


### Pack release and port evidence

* [FramedBlocks on Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51322392365) and its [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51322399140)
  use a single 27-slot storage menu, including secret storage. The 9.x saw
  has no search field. [AE2 on 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51320194761) and
  [AE2 on 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51320187416) now check the actual encode button's initial
  visibility, the pattern state, and the return to ordinary crafting.
* Twilight Forest's six controls passed on [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51320896074),
  [Fabric 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51321070854), [Fabric 26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51321058496) and
  [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51319820016), alongside the
  [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51320902581), [Fabric 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51321076744),
  [Fabric 26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51321064286) and [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51319827606) originals.
* Modern Dynamics [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51319411242) and its [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51319418889) required
  NeoForge 26.2.0.93. On [26.3 without SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51320214093) the redstone tab
  owned the hit but never opened. Its listener compared SDL left against
  GLFW's zero. [SIU on 26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51322252076) now checks the full motion from
  22×22 to 112×97, the high signal and the return to 22×22. Only the native
  tab listener on that version receives the converted button value.
  The [attachment review](modern-dynamics.md) follows the later fluid,
  clipping, upgrade, transfer and persistence cases.
* [Advanced Peripherals and Factory Manager](automation.md),
  [FTB Filter System](ftb-filter.md), [Logistics Networks](logistics-networks.md)
  and [Just Dire Things](direwolf20.md) have separate records. The Logistics
  setter reruns passed on [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51322682425), [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51322655960)
  and [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51322669283).
* PneumaticCraft [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51321272005) exercised the pressure chamber
  and machine routes before charger probes. [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51322373509) includes
  charger interactions and the corrected publisher decoder.
  [Forge original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51322379201) and [1.21.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51322385977) exercised
  the matching machines. Tool editors and filled upgrade states remain open.


### Crafting, machinery and router controls

* Extended Crafting uses the same Cucumber opening data as Mystical Agriculture.
  [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51326109626), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51325913550) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51325919729)
  each opened 15 machines and tables, checking native menu identity, 36 player
  slots and session cleanup. Pairs for [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51326954783),
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51326947665) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51326940063) precede the gauge
  centering correction. The 26.1.2 overview shows intact machine colors,
  charge columns, result plates, memory buttons and separate inventory.
  Distinguish these checks from a craft or recipe memory transaction.
  Shared Cucumber regression runs covered [bindings](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51324168371)
  and Mystical Agriculture on [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51324175342), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51324181445)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51324187543).
* The remaining Twilight Forest cursor checks passed on
  [26.1.2 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51322644673), [26.2 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51325241693) and
  [26.3 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51325254394). All eight targets have server cursor
  checks. These do not establish XP or item conservation.
* [PneumaticCraft 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51322807532) includes charger actions.
  [Forge pairs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51326794860) and [1.21.1 pairs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51326800972) are available.
  The [expanded tools run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51326103531) covered the 1.21.1 pickers.
  [Window tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51326789069) cover registration and practice nodes.
* The first field-network passes were [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51325708986),
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51323213816) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51323229037). Keep the latter
  two separate from subsequent BBL router title and side changes.
  [JEI icon resolution](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51326667887) covers the catalyst and short title
  fallback. A unit test alone cannot establish recipe transfer behavior.


### Transactions, visual corrections and shutdown

* [Extended Crafting 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51327383574), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51327377014)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51327370415) at `36ec855b` crafted planks from a log
  and checked player output, input consumption, running state, compressor
  limit and recipe save, select and delete against the game server.
  The new 26.1.2 capture centers the Flux Alternator strip. Check charged
  recipes, loaded ejection and large grids separately.
* [Twilight Forest Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51329189365), [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51329182016)
  and [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51329174371) exercise both wheel directions on
  all three cursors, reject an unfunded disassembly and recover a pickaxe's
  three ingots for the displayed XP cost. See [the follow-up](uncrafting.md)
  for reassembly, crafting and release-specific recipe book checks.
* [MFFS 1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51323220052) crashed while attempting to charge an empty
  socket. [Retest](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51328073491) after the empty-stack guard from 5.8.39
  passed. The BBL hybrid handoff passed on [ATM10's version](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51328837666)
  and [ATM11's version](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51326924998).
* The native widget pass now delivers delayed tooltips and checks pointer
  exit on [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51328502090) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51328488727). The
  [Forge pairs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51329791151) and [NeoForge pairs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51329784261) use matching
  original captures. The separate device manager and market need their
  own evidence.
* Draconic filters and Fusion transfers passed on [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51329062487)
  and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51329056272), including the Energy Core palette. See
  [Forge comparisons](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51330354185) and [NeoForge comparisons](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51330360045).
  These precede the Draconium Chest changes.
* [26.2 shutdown trace without SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51326096719) attributed workers
  still alive after game shutdown to Integrated Dynamics
  `IngredientObserver.observe`. This remains a failed launch.


### Editor, observer and protocol checks

* Twilight Forest's wheel and XP checks also passed on
  [1.21.1 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51330505458), [26.1.2 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51330499328),
  [26.2 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51330981528), [26.2 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51330988055) and
  [26.3 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51330994894).
* The 26.2 observer backport passed [IDNet](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51331522810) and
  [two integrated worlds in a single client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51331640762), including work
  on the same pool and normal process exit. See [Cyclops](cyclops.md).
  [Field network checks](fieldnet.md) cover the separate MFFS and BBL routes.
* [Fabric 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51330478399) checked Control Box editing, execution and
  pause. Continue tracking the 1.20.1 state discrepancy separately.
* [Original Shell Forge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51331217708) requires placing a lower
  half explicitly. [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51330974450) has a different default state.
  Both enter via crouch-use, leaving the radial transfer route untouched.
  Opening the original is separate from a hosted transaction.
* Protocol 6 carries individual close intent on the existing authenticated
  packet. Codec round trips for both boolean values passed at `aa52ae7d`
  on [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51332419951), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51332426348), [1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51332433401),
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51332440560), [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51332447063) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51332453511).
  Use matching client and server Core builds. These checks do not invoke
  gameplay handlers.


### Backup recovery, network close and editor return

* Epitaphs at `a5a3e722` saved and restored the player inventory, boots and
  offhand on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51333374643) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51333368134) alongside
  [original 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51333361010) and [original 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51333353656).
  Only 2.4.0 has the operator preview. Death and denied access are separate cases.
* [Dedicated multiplayer](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51332459708) passed at `aa52ae7d` with two
  Fabric 26.3 players on protocol 6. For PneumaticCraft at `d9bd28da`,
  [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51332711584) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51332699863) confirmed practice
  board close returns to the station and closing the desktop leaves it shut.
  See [PneumaticCraft](pneumatic.md) for machine, tool and editor scope.
* [Shells on 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51332719661) now reuse the client registration on the
  integrated server. Both machines open and close. Production is a separate test.
* [26.1.2 circuitry](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51332802229) passed with [native reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51332817657)
  at `12b22ecd`. Control Box edits on other builds remain under investigation.


### Editor ownership and held item tests

* Redstone Pen hooks initially ran before some menu types existed. The editor
  appeared to accept input but no messages reached the server. Registration at
  lifecycle startup in `87a4d5a7` passed program entry, Run and Pause on
  [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51335821392), [Fabric 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51335815126),
  [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51335807360) and [Fabric 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51335827722).
  [Original and hosted 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336799241) include Little Big Redstone.
* Silent Gear held books need the native stack writer. See [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51334370925)
  and [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51334363934) at `a0fbe803` and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51334982545),
  [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51335004378) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51335011014) at `02b8f018`. These checked
  work toggles and page selection before the explicit per-version packet
  assignment. The paired sheets cover [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336792109), [ATM10 version](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51335351317),
  [ATM11 version](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336237833), [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336244745) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336251551).
  Forge showed untranslated machine titles. 1.21.11 used a different
  channel and needed its own follow-up. [Routing tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336199009) at
  `a299d463` cover the channel assignments.
* BBL at `b43c96e2` checked [router fluids, held filter edits and persistence](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51335337481)
  without Mekanism. The first reference report tried to look up a held item
  for an unrelated block. Keep that failure separate from server assertions.


### Shell production

At `a299d463`, [hosted 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336217477) and [hosted 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336224133)
passed the same powered machine cycle as [original 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336210822)
and [original 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336231030). The first probe incorrectly expected
one DNA. Both publisher builds call `nextInt(1, 6)`. The revised test
checks the observed stack against the exact server yield and owner,
then supplies the configured DNA quantity separately and exercises Create.
The [transfer follow-up](player-shells.md) covers cancellation, the two-body round trip and retirement.


### Operator tools, assembly titles and comparisons

* The [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336635593) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336628365) Crash Utilities
  dashboard and packet-owned player viewer preserve two inventories and
  equipment. The 82-cell viewer has no registered menu type. Its original
  lifecycle must close it before a chest session can start. See
  [Forge comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51337759149) and [1.21.1 viewer](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51337622837).
  [1.21.1 command tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51337616484) and [26.1.2 command tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51337513336)
  at `d1eb7a2e` also exercised the ordinary chest and ender chest through
  the mod's operator commands. Compare [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51338771741) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51338777877). These are self-targets. A second online player,
  offline inventory, permissions and Curios are separate coverage.
* The paired Shell Forge sheets on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51337242261) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51337248491) retain the gauge, result well, progress and Create
  controls. The newer release uses the space above progress to rename
  a shell. Epitaphs [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336819268) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336811699)
  retain the recovered stack through resource reload.
* [Silent Gear](silent-gear.md) passed the alternate channel and label
  check on [1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336205140) with [comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51337521166).
  [Forge titles](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51337235799) now use translated block names
  ([new comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51338766186)). See [circuitry](circuitry.md) and
  [field networks](fieldnet.md) for the Redstone Pen and BBL routes,
  [without Mekanism](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51337533518) and [with Mekanism](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51337527574).


### Transfers, operator commands and settlement windows

* Forge 1.20.1 had a [counterexample](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51335948690) to rollback in the
  Draconic chest. A shift-click tried to put four planks in one remaining
  space. The fallback move had already consumed a log when it rolled back
  the planks. In `547e9623`, the default target honors an existing native
  quick-move binding after checking locks, activity, contents and pickup
  rights. [The repeated assertion](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51337928401) kept 63 planks, 2,240 stone,
  one log and the four-plank preview. That run failed later in the HUD.
  The [storage roles](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51337922137), [Forge backpack](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51337948864),
  [Fabric backpack](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51337955429), [tanks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51337962256), [Pipez](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51337968806)
  and [Refined Storage Classic](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51337974956) checks passed.
* The [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51340135274) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51340142083) Draconic originals
  leave the inventory menu active on the transition to the HUD editor.
  Both [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51340120147) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51340127800) passed the new
  interaction assertions but flagged the initial chest layout. The first
  initialization of the grid precedes the final native constraints.
* Crash Utilities `7a64c0c1` opened both inventory commands on
  [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51338759734) and [without SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51338752203). The online viewer
  has 82 cells on this release. The newer open command uses a chest.
  Comparisons cover [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51341594177), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51338771741)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51338777877). The local operator targeted themselves.
  Access to a second player's inventory remains separate.
* Actually Additions `b7ceb914` passed [layout tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51339666168) and
  [234 checks with 46 captures](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51339673006). In `36ede970` the colony
  family passed [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51340154038) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51340148023)
  alongside [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51340167489) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51340160479) originals.
  This pass covered the rack, grave, cutter, BlockUI piston range edit
  and shape tool. It does not establish coverage of settlement buildings.
* Productive originals [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51339440952), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51339448380) and
  [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51339456639) preceded the [Forge desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51340181336)
  and [placement tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51340174253). Expanded hives, foundry fluid
  priority and farm layout require additional passes.
* GitHub rejected a [workflow revision](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51341204353) when its duplicate
  profiles exceeded the expression size limit. `2b7c058e` keeps the
  exact catalogs in the launchers. The [routing test](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51341572792)
  checks exclusive job selection, the reserved profiles and expression
  size. The [Forge comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51341594177) ran through that dispatch.


### Inventory ownership and matched visual checks

* The 8.x and 9.x Crash Utilities operator screens inherited vanilla label
  coordinates on a dual inventory. The generic title covered real cells.
  The two small overrides use the publisher's other-player name and the
  same grid offsets as 10.x. [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51343437876) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51343431436)
  captures on `133924e2` show both headings above the slots. The operator
  still sees both sets of equipment in their original screen. The
  [Forge comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51344644124) includes the inventory command.
* Hephaestus Tools uses three routes on one block. Preserve the opening
  position for the classic table and key drawer, and leave the animated
  camera, HUD and GUI scale under the workbench's native lifecycle.
  The initial contact sheet cropped the left and top edges. Full-frame
  overviews in `6c2f8859` exposed a further issue in [Mastery](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51344177538).
  Build uses an 80-pixel palette but the other tabs put a 96-pixel
  stat panel there. The corrected layout keeps all 96 pixels and both
  exterior hit regions. [Unit checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51344828378) and paired views cover
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51345906388), [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51345899175) and the separate
  [1.1.0 release](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51345913056). The server confirmed each selection.
* See [Draconic](draconic.md) for the captured energy shader and first-frame
  slot constraints, [Actually Additions](actually-additions.md) for the
  filter, Drill and compact title tests, and [Productive](productive.md)
  for the expanded hive, foundry and Modular Bees. [ME filters on 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348315452)
  and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348550756) include the cursor sample and subsequent clear.
  The item count stayed at three while the filter displayed one item.
* [MineColonies and its dependencies](colony.md) cover native teaching
  screens and both JEI lesson types on [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348307684) and
  [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348299229). A [rejected comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51346260329) correctly
  detected that JEI was present only on the SIU side. Both originals now
  perform the transfers with the same JEI pins. TownTalk is audio-only.
* [Mob Grinding Utils on Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348048749) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348055468)
  now use an actual Sharpness upgrade. The harness checks controls on
  the four machines with buttons. Compare [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51349174839) and
  [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51349181771) to the original interfaces.
* [Disposal and charging](disposal.md) includes recovery and filter tests.
  Additional JEI item and lava bucket drag checks passed on
  [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348035315) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348041413).
  [Dis-Enchanting Table](disenchant.md) covers full inventory refusal and
  XP conservation. Its 26.3 Fabric build failed a [26.2 original-only
  launch](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51343963682) in the upstream renderer.
* Neo Vitae [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51345877829), [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51345883713) and
  [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51345890470) originals include twelve blocks and five held items.
  A blank seal rejects every key. The in-world setup supplies the simple
  key and a mini-dungeon room pool. A real generated dungeon, the
  reader on an active ritual, and additional module interactions still
  require separate verification. First SIU passes exposed an Athanor
  border at y=13 above the item at y=14. Each SIU inventory probe now
  requires the intended layout with no fallback.


### Drawer growth, held items and filters

The [earlier drawer comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51349959997) showed the ninth distinct tool part extending behind a previously clear player inventory. Live growth now uses the same placement policy as replacing a short container with a taller one. The test checks both window bounds, the active row count, the title, and the server inventory before and after returning a part. Reviewed visible separation on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51352329781), [the ATM11 release](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51352339484) and [the newer 26.1.2 release](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51352348045). The [placement tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351178907) cover pre-existing overlap and lack of free space. Manually positioned or pinned inventories retain their opted-out placement.

Neo Vitae's [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51350594122), [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51350602228) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51350609606) comparisons follow the one-pixel Athanor well correction. These runs require an active custom layout on every hosted menu and a normal return from each native chooser. They predate the routing component picker and sample checks. Only Spirit Cache is a storage grid. The master node's sample dirt in these first captures was an invalid generic test insertion and has been removed from both launchers.

[Shared held-source tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351051718) and [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351642774) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351627955) engineering scenarios exercise dual cylinders. The original kit's item and menu IDs differ. [Forge reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351379628) and [NeoForge reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351373106) check the actual menu. The [26.2 Theurgy retest](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351635440) checks the two editors on the release without a browser sampling message. [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351924005) exercises the release with that message.

The disposal tests pair the original packs' JEI pins on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51350615534) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51350621756). The Fabric comparisons cover [1.21.1 disposal](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351954344), [26.1.2 disposal](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351946553), [1.21.1 extraction](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351938972) and [26.1.2 extraction](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51351932192). These are release-specific checks, not all combinations of optional mods.

[ATM10 at afe0317e](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51350580363) ran 180 checks and captured 31 frames with the complete staged pack. This predates grouped source leases, live drawer placement and expanded routing controls. Release acceptance remains open.


### Factory, routing and recipe checks

* Environmental Core, Environmental Tech and ValkyrieLib share six active menus. [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51355129437) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51355137546) passed on `3b131d43` after adapting the older control packets and translating the category clip rectangle. See [the registry, control and capture notes](enviro.md).
* Immersive Engineering on `77842f2e` passed [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51353764670) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51353757602) including mobile crate removal. [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51355152245) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51355145578) comparisons cover the portable tools. On `b374efb3`, the [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51356731477) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51356724579) factory profiles passed 139 and 179 checks. Compared [11 Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51358284687) and [14 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51358277874) formed layouts. The Mixer and Automated Workbench now have complete slot frames. The Shelf shows 27 usable cells after installing a crate, then no active cells on the empty side. The earlier Radio Tower setup put part of the structure below the build floor. Browser recipe transfer succeeded but sample dragging still opened a recipe in [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51356748419) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51356738977). Retest separately.
* Neo Vitae on `a41f8d05` passed [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51354537489) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51354529137). Reviewed [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51356788162) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51356781368) stock and hosted routing and machine panels. On 26.3 the input driver sent GLFW button and Escape values to the SDL client. The [rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51357346675) on `a7cdf629` used the game's own constants. Verified the any-item selection, Escape back to the node, template and water samples and clear action, including server state. The match panel leaves a gap above the detached inventory. These runs exercise samples from player inventory. [The JEI follow-up](vitae.md) covers browser drops, recipe transfer and the transition from item to fluid filters.
* See [Theurgy](theurgy.md) for editor and script ownership. The Forge build has no filter menu. The KubeJS release inspections establish where the code lives, with in-pack script behavior still open.


### Portable tools, selling and controllers

* Starcatcher and wd's Selling Bin passed the first desktop action profiles on `646c40de`. The [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51359624268), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51359617995), [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51359611445), [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51359632758) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51359640464) runs include the placed rod and three attachment cells, held box protection, a native tournament journal, translated headers and a bell click verified on the server. The item provider hides the physical stack behind a temporary container. The new item hook binds the actual hand during opening. The stall artwork starts five pixels above the slot origin and ends before the player panel. Reviewed [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51360799855) gear and [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51360791327) journal comparisons. The unmodified bell remained yellow in that comparison. The original driver clicked the bottom edge and did not assert a change. A separate follow-up checks both screens and sells two pearls. The cash-out and tournament states are not covered by the first runs.
* See [ForceCraft](forcecraft.md) for guide, fuel and speed core checks, and [Immersive Engineering](engineering.md) for the browser follow-up. Both [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51358727434) and [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51358721040) now pass the actual JEI transfer and sample drag tests, including cancellation.
* Dyson Cube Project on `e705caa09` ran with Titanium alone. Both [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51360766077) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51360773546) tests form the controllers independently. Destruction of the first structure must finish before placing the next controller in the same space. Verified the power and progress indicators, input and two action buttons against [the pair](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51361835634) and checked subscription changes in the server's saved data. The [powered launch and overlay follow-up](dyson.md) covers both placements, the receiver and the sky display.
* Railcraft 1.4.15 crashed in the [original item detector](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51360431094) when drawing an untextured rectangle with a textured pipeline. The 26.1.2 correction is limited to that call. [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51361105134) and [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51361097077) desktop tests each passed 247 checks, including changing the detector mode and synchronizing a gauge. Keep the original crash recorded as a limitation of the comparison.


### Selling Bin and Starcatcher follow-up

The 26.x bin's entity still counts three slots after the card was removed from its menu. The first player stack went to the hotbar on shift-click. The server transfer now uses the two actual cells and rejects writes to the former card destination. Legacy menus still have a third cell. Native captures stock the input manually. SIU shift-clicks two pearls from the first inventory position. Each press sells one, leaving 50 credit and then one emerald with zero credit. The server also confirms the sound toggle. The stock and SIU bell now show the same state.

- 1.20.1 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51363625617), [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51363937853), [comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51365647708)
- 1.21.1 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51363579912), [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51363945625), [comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51365655746)
- 26.1.2 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51363595346), [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51364240788), [comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51365663404)
- 26.2 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51364264015), [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51364247404), [comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51365671900)
- 26.3 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51364271127), [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51364255539), [comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51365679985)


### TemPad

[Forge original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51366183336), [Forge desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51369643993), [Fabric original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51366190172), [Fabric desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51369651816). The 1.20.1 item sends its location list into a standalone ConsolidatedScreen, with no menu or inventory to split. Both 2.3.4 releases return with the held item intact.

ATM10 3.0.4 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51368300573) and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51369636337). The card wallet keeps the two orange rows between its original rims. Its backing inventory identifies the held stack. The powered metronome keeps both banks, arrows, full meter and lock. The native screen saves a change only from onClose. A hosted lock click now submits the same packet immediately, suppressing the parent screen teardown only during that call. The run confirmed the change on the server while the desktop stayed open. The fixture funds the final startup tick before using the block. The teleport application keeps its native redirection context. See [TemPad travel and app coverage](tempad.md) for the named-point and portal checks.


[The programmed card check](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51371395118) also passed on ATM10. The player inserts a card with a direct destination, closes the wallet and opens that same held wallet again. Side-by-side captures are available for [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370737901), [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370971929) and [Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370746079). This run checks persistence of the stored destination. Travel between dimensions remains separate.

### Corail Tombstone

The Compendium, Configuration and Knowledge of Death pages have no item menu to split. Each is opened through the registered key mapping and its post-tick listener. The mod deliberately changes the GUI scale while a page is open. On these runners it uses scale 3 and restores scale 2 when the page closes. Each run checks return to the player's inventory menu. In the ATM10 comparison the grave preview, page navigation, scroll area and alignment scale occupy the same positions in both captures.

The `tombstone` profiles now also cover recovery during a live chest session. At `875311807` the 1.21.1 original [52023828206](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023828206) and desktop [52023824442](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023824442), and the 26.1.2 original [52023835499](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023835499) and desktop [52023831689](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023831689), reproduced the same key HUD and grave particles. Each desktop passed 38 checks with eight captures. The player's survival death closes the chest. After the real Respawn button, the server resolves the grave from the owner's new key and finds all 11 emeralds and five offhand iron ingots there. The fixture approaches the grave and waits through Corail's first 30 ticks. A normal block interaction consumes the key, removes the grave and returns the exact two stacks with no extra drops. The reopened chest retains all three diamonds. The desktop keeps its inventory window independent before and after recovery. These isolated runs do not exercise a different player's permissions, abandoned graves or cross-dimension recovery.

The same recovery passed on the other three releases at `79e45ab74`. Forge 1.20.1 paired [52025985931](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025985931) with [52025982897](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025982897), NeoForge 1.21.11 paired [52025993066](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025993066) with [52025989737](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025989737), and NeoForge 26.2 paired [52026000459](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026000459) with [52025996743](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025996743). Each desktop passed 38 checks with eight captures. The standalone pages, key HUD, grave and reopened chest matched the originals, with transient advancement toasts at the upper right on 26.2.

- 1.20.1 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51371762625), [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370536374), [comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51373530357)
- 1.21.1 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51371743831), [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370505001), [comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51373537501)
- 1.21.11 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51371778050), [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370550905), [comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51373545344)
- 26.1.2 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51371754201), [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370521493), [comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51373553745)
- 26.2 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51371770741), [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370565385), [comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51373560227)


### Modern Industrialization and add-ons

See the [machine, pipe and add-on follow-up](modern-industrialization.md) for active recipes, the empty filter warning, quick moves, multiblock status and the direct ME editors. The runs below document the earlier stages.

* Fabric 1.20.1 with MI 1.8.6 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51376549893), [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51376559600), [paired views](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51378453605). The hammer, electric furnace and bronze fluid input hatch opened and closed in a world without the two add-ons. This older renderer draws locks and fluids in its own pass. The hatch title was shortened despite room in the original face. The next layout allows the title to use the original body width.
* NeoForge 1.21.1 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51372510518) and [opening checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51372519509) with both ATM10 add-ons. The [comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51373787358) shows an absent water texture on the solar panel and a clipped ME priority button. The machine screen draws those fluids and configured channels in the slot pass, even with an empty item stack. The template now opts into the native slot artwork and brings the priority button into the row above the cells. The cooking arrow, electricity, meters, shape switch, invalid structure panels and side attachments remain under the original renderer.
* [The first input run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51375024452) failed at startup on the hammer packet. Four upstream actions expose their container number as `containedId` or `containerId` instead of `syncId`. The receiver now resolves the precise accessor at registration, validates the actual menu number, and lets the original receiver run in the matching session. The three Overdrive actions are scoped to machine menus when AE2 and Overdrive are present.
* [Corrected desktop run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51378202218) on `2e3852ba` opened 14 routes, checked all six priority button bounds and changed all six interval fields through the mouse wheel. Each server block reported 41 ticks after starting at 40. All three input types disabled Smart Pull. The solar water texture and priority glyph are visible in the revised captures. The array and beacon were tested in the incomplete structure state only. Live reactor data, pipe changes, the channel editors and the external recipe integrations require further verification.

* [NeoForge channels](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51380349186) and [Fabric machines](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51380354932) on `992122f1098742b313d6ac8684f65b3e09a0b728` recorded 24 and five frames respectively. For the configured NeoForge ME input channels, one scroll step changed three ingots to four and 1,000 units of water to 2,000. Right-click cleared each configuration. The server confirmed the changed amounts and clear operations. See the [paired report](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51380362589). These checks leave the priority and direct amount editors open for further interaction testing.

* The FTB-specific filtering previously embedded in the machine layouts is gone. FTB registers its sidebar with the desktop. The player owns it, so measuring machine content never includes a viewport-sized sidebar. At `5c5faf389` the [1.20.1 Fabric original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51913701927) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51913693367) produced four and five frames, with 45 desktop checks. The [paired images](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914580026) show the furnace retaining all three upgrade cells, the hammer keeping its central pad and the bronze hatch title clearing the two buttons.
* The [1.21.1 NeoForge original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51913706030) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51913697685) at the same commit produced 15 and 24 frames. All 215 desktop checks passed. Across the [four comparison sheets](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914575452), each detached machine has no FTB group. The inventory retains the shortcuts after resource reload. The furnace has its fourth upgrade cell on this release. Both ME rows in the mixed hatch retain the original spacing. Smart Pull, the priority icon and the input arrows stay separate. The invalid-structure messages on both processing arrays and the beacon match upstream. Those views do not exercise running multiblocks.

### Audit corrections

The [Forge 1.20.1 Warp Nexus](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51298702673) belongs to Ars Additions. Its bound scroll acceptance and original destination selector are covered in [the Ars notes](ars.md). The baseline listed Forge [Torchmaster 20.1.9](https://www.curseforge.com/minecraft/mc-mods/torchmaster/files/5849456) alongside the 1.21.1 lantern settings. That earlier JAR implements the Feral Flare Lantern block and ticker without a use method, screen, menu provider or container menu. There is no matching 1.20.1 lantern panel to host. This observation applies only to that panel.


## Experimental NIARD range

The separate `niard` profiles enable the publisher feature for disposable test worlds. Normal pack worlds retain their existing feature sets. After using the block the player shows the radius, changes it from five to four and back to five, then hides the overlay. Server checks follow each action. Both desktops passed 37 checks with seven captures.

| Target | Original | Desktop at `ac4af1264` | Paired captures |
| --- | --- | --- | --- |
| ATM10 Ender IO 8.2.15-beta | [52099291144](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099291144) | [52099283742](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099283742) | [52099930107](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099930107) |
| ATM11 Ender IO 9.0.8-alpha | [52097534774](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52097534774) | [52099287501](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099287501) | [52099933864](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099933864) |

The original 8.2.15-beta client timed out at Hide ([52097527010](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52097527010)). The publisher omits the hidden default from block data but reads a missing range as seven. The original now explicitly checks five on the server and seven on that client. Compatibility writes the omitted range in this exact release, keeping five on both sides. The change preserves explicit values and leaves the interpretation of existing saves alone. The later release reads its default correctly. The early desktop probes ([52098298170](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52098298170) and [52098295071](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52098295071)) assumed a cropped title. They now locate the actual button from the input well.

## Hephaestus Tools crafting through collection

After visiting Modify and Mastery, select the second Build tool again if needed. The fixture reads the publisher's assembly and creates the requested iron parts with its material factory. Move each part from inventory to its own input. Check the Sledge Hammer tooltip before pressing output. An empty backing slot is expected at this point. The publisher creates the actual tool in response to the click.

The original [52374070960](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52374070960) and desktop [52374065791](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52374065791) reached collection on 26.1.2, then the observer timed out even with a single carried tool on the desktop. Direct in-memory comparison of the preview and the new item was unreliable. At `5f0144103`, both clients encode the complete stacks with the owning registry and require matching saved components on preview, pickup and storage. Each checks a single result, six empty machine cells, no remaining materials and a clear cursor on the server. This also passed the prior 1.21.1 case. It checks saved state without assuming identical transient objects.

Each SIU run passed 94 checks with 13 captures. The `33a174602` comparisons show the Sledge Hammer tooltip over the stats, the emptied assembly, and one tool in the first inventory cell. On ATM11 the last palette row projects below the dark backing on both clients. The icons stay clear of the separate inventory. Keyed drawer expansion, compaction, all three tabs and the native workbench camera transition remain in the same profiles.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.21.1 | NeoForge | [52375297257](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52375297257) | [52375291138](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52375291138) | [52376360136](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52376360136) |
| 26.1.2 | NeoForge | [52375285131](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52375285131) | [52375279440](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52375279440) | [52376255383](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52376255383) |


The separate Hephaestus Tools 1.1.0 release on 26.1.2 with Titam Library also passed. Original [52375308815](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52375308815), desktop [52375302948](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52375302948) and comparison [52376261137](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52376261137).

## Cross-version verification after pack capture

The complete build runs JUnit in source sets and versions outside the individual gameplay scenarios. Its first run [52385067428](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52385067428) stopped at the old 1.20.1 test signature for `moveSlotStack`. Normal transfer uses both `sortExtraction=false` and `onePerSource=false`. After supplying those arguments, [52387119737](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52387119737) uncovered two more calls to a removed method. Those cases now call `usesNativeQuickMove` directly with the original source, slot and destination. The following build [52389040390](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52389040390) passed the quick-move tests before stopping in 1.20.1 Fabric Compatibility.

The equipment lease unit test used a Java proxy for a Minecraft container. Proxy initialization loaded ItemStack before the 1.20.1 registry bootstrap, also breaking a subsequent AE2 toolbox test. A real container with bootstrap required an active FML loader on 26.3 NeoForge in [52391580063](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52391580063). The superseded build [52391574749](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52391574749) was cancelled. The final [fixture](../shared/src/test/java/com/salts_inventory_update/compat/EquipmentSlotLeasesTest.java) uses independent container objects whose inventory operations fail immediately. A lease should only distinguish owners and slot keys. Replacement, repeated close, invalidation and independent slot coverage remain intact.

The hosted [build script](../../.github/ci/build.sh) now asks Gradle to continue independent tasks after a failure. Failed tasks still fail the job and stop downstream release checks. This lets one failed run report several affected versions together.

## Production JAR boundaries and metadata

After the equipment fixture change, [52392848585](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52392848585) passed 239 Compatibility tests. The full build [52392843228](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52392843228) reached the packaged AE2 language audit and rejected 25 additions missing from the reference. The review accounted for 12 slot selection and filter labels, nine Arcane and Essentia titles and four EMC titles. The [reference](../ae2/src/main/resources/META-INF/ae2-desktop-reference.json) at `a82bcc814` records the new keys and the adapted file digest. Both the check of the original translation digest and the check of every adapted key remain in force.

Build [52396712125](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52396712125) then found Fabric Loader symbols in the Forge 1.20.1 Compatibility JAR. Forge reuses the shared native window plugin from the Fabric source tree. Even unreachable release checks left Fabric Loader in that class's constant pool. At `26151936c` the [Fabric plugin](../versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/fabric/FabricWindowPlugin.java) owns the Model Gap Fix, Memory Settings and Iris Search checks. Its package, including the two client hooks formerly in the shared tree, is excluded from native loader compilation. Model Gap Fix already had its own Fabric source set. All three configurations point directly at the new plugin. The [JAR checker](../../tools/verify-module-boundaries.py) still rejects Fabric Loader in a native JAR.

Inspection of the release requirements also found 21 new Mixin configurations missing the project's `minVersion` declaration. These now specify 0.8, like their peers. The source audit reports all omissions in one pass. The final archive audit still checks the version format, plugins, reference maps, classes and loader declarations. The older build [52399715804](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52399715804) and the interim pack runs [52400227541](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52400227541) and [52400232535](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52400232535) were superseded and cancelled. They do not contribute any passes.

The following packaged profiles at `26151936c` exercised the split using Minecraft 1.20.1. Counts are successful stages and assertions. Capture totals include the return to gameplay.

| Loader | Integration | Run | Checks | Captures | Reviewed state |
| --- | --- | --- | ---: | ---: | --- |
| Fabric | [Memory Settings](launcher.md) | [52399721007](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52399721007) | 18 | 4 | Proceed, Open guide and Stop showing remain available. The prompt stays closed after resource reload. |
| Fabric | [Iris Search](graphics.md#fabric-1201) | [52399726051](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52399726051) | 29 | 8 | Filtering to BSL leaves the search field clear of Shaders Enabled and the result selectable below it. |
| Fabric | Model Gap Fix | [52399731378](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52399731378) | 20 | 5 | Searching for indent in the native YACL editor returns Item quad indent with the Default and macOS tabs intact. |
| Forge | Fluid Sourcelink | [52399736274](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52399736274) | 25 | 4 | The shared plugin still selects the arrow repair. JEI shows the recipe and 1,000 mB tooltip beside the inventory. |

The new source check caught one more file in [52400569105](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52400569105). The 26.1.2 BiblioCraft descriptor had a nested `mixinextras.minVersion` of 0.5.0. Searching the text for the key missed the absence of the independent top-level Mixin version. The source check reads the parsed object. Revision `1d7c373ba` adds the missing 0.8 declaration and leaves MixinExtras at 0.5.0. This was the only change from `b1b88791b` and affects the ATM11 target only.

Build [52404143779](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52404143779) passed the source checks and found a different problem in the Forge 1.20.1 JAR. Its manifest listed 43 configurations, while the TOML declared 21. Forge had been activating the additional hooks through a second manifest named after Feeding Trough. Editing that file could leave the declared list stale. A third, unused, manifest contained just four entries.

Revision `9448d50c4` moves the effective order into [mods.toml](../versions/1.20.1/forge/src/main/resources/META-INF/mods.toml). The [shared build](../../build.gradle.kts) uses it for both development launches and the production manifest. The extra merge and both duplicate manifest files are gone. The ExtendedAE generator adds its entry to the descriptor if needed. The packaged manifest must still match the declared set, and every registered config must be present. The source fixture in [52407583310](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52407583310) parses the TOML, checks uniqueness and the initial order of Sophisticated and AE2, and checks that version-specific configs are included. All 25 tests passed.

Forge 1.20.1 [52407594439](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52407594439) passed 25 checks with four captures using the new list. The display test at the same revision [52407588784](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52407588784) reached the registered configuration editor and failed a [resize and cancel case](display-options.md#cancel-after-resizing). The client log confirms that the Borderless Window mixin was applied.

At `9448d50c4`, [52407578194](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52407578194) passed 4,891 JUnit cases with no skips, all 13 archive tests and the Forge manifest and API checks. Both companions resolved against their matching Core. The complete workflow failed during the last metadata audit. The shared [Glass Boots](client-tools.md#restrictions-and-connectedtexturesmod-ctm) descriptor requested a Forge reference map in the 1.21.1 NeoForge archive. Forge needs the map to resolve the runtime method names. NeoForge on 1.21.1 uses the named methods directly. The Java hook is still shared. Each loader now owns its descriptor, including the correct Java level, and only Forge requests the map.

The general validation at `c7087266b` [52407879995](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52407879995) passed 197 Python tests, source feature parity and 445 JUnit cases without skips. The 26 ledger tests also ran separately at [52407874309](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52407874309), including the new check that each pack download matches the client run in its comparison. The ledger suite is part of the 197.

The ATM10 job [52410036938](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52410036938) was cancelled when the Glass Boots correction superseded its revision. The replacement [52410292039](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52410292039) at `22124c0c8` passed 819 checks and retained 134 captures. The review [52412395832](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52412395832) paired 95 of them with the original client, including the ME Drive, printer, creative search, quest panel and tank tooltip. Both Infuser recipes and their close actions passed. The [installation guide](installation.md) links to the two JARs from this replacement run.

The complete build [52410286698](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52410286698) checked out `22124c0c8adb0b51b5d5719c4699c88d0071b1bd`. All 4,891 JUnit cases executed with zero skips, failures or errors. The 13 archive tests passed. The production checks covered all 12 targets for Core, Compatibility and Controlify, verified the two consumers against Core and checked all 36 JARs for QA exclusions, licenses and checksums. The final metadata audit passed for all 36, including the Forge manifest, BiblioCraft version declaration and loader-specific Glass Boots reference map.
