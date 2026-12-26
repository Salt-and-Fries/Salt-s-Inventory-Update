# Hostile Neural Networks

The hosted `neural` scenarios use the three available SIU targets. The original
launcher runs without SIU. The desktop launcher loads packaged Core and
Compatibility. The fixture records exact dependencies in `neural-fixtures.json`
and loaded versions in `run.json`.

| Minecraft and loader | HNN and Placebo | Original | First full desktop comparison | Paired review |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge 47.4.0 | [5.3.3](https://www.curseforge.com/minecraft/mc-mods/hostile-neural-networks/files/5895036) and 8.6.3 | [51248013518](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248013518) | [51246535871](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246535871) | [51249116927](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249116927) |
| 1.21.1 NeoForge 21.1.268 | [6.6.0](https://www.curseforge.com/minecraft/mc-mods/hostile-neural-networks/files/9712530) and 9.9.4 | [51248019059](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248019059) | [51246541029](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246541029) | [51249121967](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249121967) |
| 26.1.2 NeoForge 26.1.2.130 | [7.1.0](https://www.curseforge.com/minecraft/mc-mods/hostile-neural-networks/files/9921384) and 10.0.2 | [51248024385](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248024385) | [51246546271](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246546271) | [51249126957](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249126957) |

The originals at `76e768e6fcaa500cd63124c2ed54c05937f1ec76` supplied 18, 48 and
48 comparison frames respectively. The desktop runs at
`44bbae6b9315d05b6dc5c742839042d1ddaae03b` added one final world capture each.
The [geometry and text tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246519861) cover the first full
desktop revision. The comparisons at `ea50443c` caught a model preview defect
despite successful item synchronization. See the follow-up below.

## Visual and interaction decisions

- The Simulation Chamber retains its black panel, cyan instrument edges, energy
  gauge and animated text. The model holder stays attached on the left. The
  newer redstone and simulation controls attach on the right. Captures show the
  energy tooltip and populated, unpowered status. The fixture reads mode
  changes back from the authoritative machine.
- The Loot Fabricator retains the prediction selector, nine choices, preview and
  output slots. Fixed mode keeps its own control outside the frame. Queue mode
  adds Clear and the queue grid, sized for the actual translated heading.
  Both NeoForge probes select, reset, append, remove, clear and repeat a drop.
  The exact pack releases of Potions Master add Bezoar as choice 18 for Sheep.
  Both original selectors expose a third, empty page. The hosted selectors
  compute the last addressable index and clamp the page when data changes.
  Both probes select choice 18 and check the server result.
- The Data Center keeps its 25 model holders, input and output grids, power
  meter and redstone control. An incomplete shell reports the invalid layers
  below the instrument instead of relying on a floating tooltip. A model
  right-click opens the publisher's configuration editor on the exact owner.
  Back and the original close callback restore that same desktop session.
  The editor uses the same full-page correction as the Fabricator.
- The Deep Learner uses the original four model slots and keeps the animated
  subject and previous/next controls attached on the left only when applicable.
  Forge uses the native global entity projection, so its placement needs the
  host's render offset. The 26.1.2 picture transform follows the projected
  window. The 26.1.2 text replay restores the reveal budget when multiple
  rendering passes consume the same formatted sequence.
- The fixture opens the learner from both hands and, with Curios on NeoForge,
  from its actual equipment shortcut. It checks the selected source's lock
  and release on both sides. An equipped learner uses a lease on the exact
  Curios stack. Ordinary hands use Core's existing item source handling.
  Full frames preserve the original model HUD. The centered comparison
  thumbnails alone can crop this upper-left display.
- The Fabrication Directive's reachable interactions copy settings on normal
  use and apply them on crouch-use. The tests check two fabricators, the
  stored queue, redstone state and publisher tooltip. The registered
  `fab_directive` menu has no screen factory or item opening route in these
  releases. The upstream [1.21 item](https://github.com/Shadows-of-Fire/Hostile-Neural-Networks/blob/1.21/src/main/java/dev/shadowsoffire/hostilenetworks/item/FabDirectiveItem.java)
  and [26.1 item](https://github.com/Shadows-of-Fire/Hostile-Neural-Networks/blob/26.1/src/main/java/dev/shadowsoffire/hostilenetworks/item/FabDirectiveItem.java)
  leave in-air use to the base item.

## Follow-up and limits

The offhand and worn captures on the first full desktop comparison showed
populated slots alongside "No Data Model Found". The menu had received its
initial contents before the screen installed its model listener. On hosted
open, the template now replays only occupied model callbacks once, without
writing back to the inventory. The test inspects the screen's model count,
selected model and empty-text state on each opening path. A shadow also
keeps the dialog's color-cycling model label legible against the world.

The corrected desktop runs used `0ebf4e70f5d367ffe0ee991de442bd275021af57`.
The paired reviews at `a8038a03306c00ce9711a620afd78841d4610bb6` use the
originals above. The new offhand and worn frames show an animated sheep,
its statistics and the model tier with both physical model slots occupied.
The NeoForge queue editor also retains its shadow as the label cycles color.

| Target | Desktop | Checks passed | Captures | Paired review |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge | [51250058929](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250058929) | 78 | 19 | [51251646409](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51251646409) |
| 1.21.1 NeoForge | [51250064907](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250064907) | 198 | 49 | [51251650661](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51251650661) |
| 26.1.2 NeoForge | [51250071099](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250071099) | 198 | 49 | [51251654956](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51251654956) |

## Powered Data Center

Both NeoForge profiles at `9e9c57c03` ran the publisher's controller for
300 processing ticks. On each desktop 215 checks passed and 54 frames were
saved. The Forge 5.3.3 release has no Data Center. Reviewing its original and
corrected captures confirmed the Simulation Chamber energy tooltip, offhand
learner model, two model indicators on the HUD and the second drop page.

| Minecraft | Original | Desktop |
| --- | --- | --- |
| 1.21.1 | [52023468373](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023468373) | [52023464278](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023464278) |
| 26.1.2 | [52023476748](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023476748) | [52023472509](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023472509) |

The fixture first opens the unformed controller, changes redstone mode,
selects the sheep, edits and clears its queue, then selects orange wool twice.
Back and Escape both return to the same controller. Reopening the editor
shows both choices. The unformed shell message is visible inside the
controller window and the desktop editor avoids drawing that status through
its overlay.

Both initial originals ([51955701392](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955701392) and [51955707997](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955707997)) and
both desktops ([51955698322](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955698322) and [51955704698](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955704698)) correctly
rejected plain glass. Both JARs' `data_center_wall` tag requires black stained
glass or one of its listed replacements. With the tagged glass, obsidian
floor, hollow interior and 7 × 7 × 7 shell, the engine accepts one prediction
matrix but reports insufficient energy. The UI agrees with the server.
After 40,000 FE enter through NeoForge's energy interface, the first model
uses 96 FE per tick. The input disappears, the progress strip advances
and the 4 × 4 output grid receives exactly one overworld prediction and
32 orange wool. The server confirms 11,200 FE left and the second queue
entry selected. The client shows both result stacks in the first two output
cells on the same background as the original. This charge is under one
pixel of the gauge's eight-million FE capacity.

At `879e2e430` the 1.21.1 original [52025634712](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025634712) and desktop
[52025630935](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025630935), and the 26.1.2 original [52025641892](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025641892) and desktop
[52025638545](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025638545), repeated the cycle with 4,000,000 FE. Both pairs show
the half-height red fill beside the active sheep model and after completion.
Each desktop passed 215 checks with 54 captures. The engine spent 28,800 FE
over 300 ticks and retained 3,971,200 FE, with the same outputs and queue
advance as the low-energy case.

These are isolated clients with an integrated server. Remaining checks include
full-pack performance, dedicated-server latency, concurrent processing of
multiple models and alternate artwork, languages and scales. For a manual
check, refill several models, switch between their queues during processing,
resize the windows and reconnect. Check that each queue resumes at its own
entry and the inputs, output stacks and remaining energy persist.
