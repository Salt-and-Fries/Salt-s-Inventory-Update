# Energy Meter

The [meter fixtures](../../qa/atm/meter.py) use Forge 1.20.1 release 1.0.1 and the NeoForge 0.6.0 releases shipped by ATM10 and ATM11. The first right click forms a controller. The next opens that controller's own menu. The meter has no item slots. [MeterWindow](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/MeterWindow.java) keeps the readouts and the corresponding controls in one movable window. [MeterControls](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/MeterControls.java) routes the publisher's commands to the matching live menu on the server.

## NeoForge

Both independent clients switched from Split to Transfer, then to Consume. They configured all five exposed faces as inputs. The test offered a simulated 125 FE and then a real 125 FE on each side. The front accepted zero on both attempts. The server and the displayed total each reached **625 FE**. The difference between a 125 FE/t readout and Idle in the two 1.21.1 `meter-powered` captures reflects the sampling interval. The total remains visible on both.

The attached Configuration, Graph and Redstone tabs stay within the native hit region above the right pane. The question mark opens GuideME at `energymeter:interface.md`. Back returns to the exact same menu with the same total. Reset clears the total on both sides. Shift-clicking the center disconnects all five faces and the final action restores Split.

| Target at `7388e48ce` | Original | SIU | SIU checks / frames |
| --- | --- | --- | --- |
| 1.21.1 | [52081602435](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081602435) | [52081598273](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081598273) | 66 / 12 |
| 26.1.2 | [52081608561](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081608561) | [52081605608](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081605608) | 66 / 12 |

The extended sequence pauses and resumes the graph. It exercises Analog, Threshold, Control and Off, switches between linear and logarithmic scales, and switches from Instant to Smoothed and back. Typing a transfer limit of 250 and pressing Return sets the limit on the server. Entering 0 removes it. Invert changes the signal from 0 to 15 and back on both ends.

The Invert checkbox used black ink over the nearly black Redstone panel. [MeterCheckboxMixin](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/MeterCheckboxMixin.java) gives only its active border and mark white ink in the desktop. Disabled controls keep their original gray. On each release the paired review measured **388** recolored pixels when checked and **192** when unchecked. The selected control artwork, labels and total otherwise matched exactly. The review excludes the live graph and transient rate and status from static comparisons. Hover is positioned over the same element on both sides.

| Target at `17d4f0305` | Original | SIU | SIU checks / frames | Paired review |
| --- | --- | --- | --- | --- |
| 1.21.1 | [52085538829](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085538829) | [52085534972](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085534972) | 110 / 16 | [52086481264](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52086481264) |
| 26.1.2 | [52085546204](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085546204) | [52085542649](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085542649) | 110 / 16 | [52086485129](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52086485129) |

The External Monitor opens a distinct menu. Its original screen leaves only a floating Inventory caption and has no controls. The corresponding desktop window uses the block's own work-in-progress notice. It does not claim to provide a working graph or interactive monitor.

## Forge

The 1.20.1 design uses a single vertical readout with five side buttons and three setting buttons. SIU places the title in the frame, removes its duplicate from the flat dark panel and retains the original controls. The [initial test](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51257231061) covered the mode change and restoration. The [expanded reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081614906) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081611824) both stopped on the first side button. Forge's `IOButton` decides whether to change a side using its hover state from the prior rendered frame. The new sequence moves the pointer through the renderer before clicking.

The Forge version accepts one input and then assigns outputs. Its Connected transition clears the current sample, which discarded the first injected pulse in [52083046895](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083046895) and [52083043633](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083043633). Switching to a single pulse after connection left only one tick for both views to capture the matching status ([52085024776](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085024776)). The [hosted fixture](../../functional-tests/src/main/java/org/siu/fixture/MeterFixture.java) now connects a real Pipez pipe, waits for Connected at zero, and supplies 125 FE every five server ticks through the input. Each sample checks simulated acceptance before committing, and verifies that every other face rejects power. The expected display is **25 FE/t** and Consuming. The listener unregisters when the check ends and has a timeout. The sustained sequence passed in the [original at `b16190b2a`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52087209385).

The [desktop at `7a67ccaa4`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088156448) passed 89 checks and saved 7 frames. The meter received four pulses over 16 elapsed server ticks. The [paired review](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089458954) found zero differences in the measured regions of the opening, Transfer, interval, ports and powered views. This measures the user interface with a controlled power source. It does not benchmark a running power network.
