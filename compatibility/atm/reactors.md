# Extreme Reactors and ZeroCore

The `reactors` profiles build actual multiblocks, wait for assembly and use each port or controller on its structure. They cover 19 block openings across 18 menu types. The Reprocessor output port and waste injector share a menu and have opposite transfer directions.

| Target | ZeroCore / Extreme Reactors | Original | SIU | Paired review |
| --- | --- | --- | --- | --- |
| Forge 1.20.1, 47.4.0 | 2.1.48 / 2.0.97 | [22c256bf](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51358762608) | [264f6d2d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51365359615) | [afa51260](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51366961205) |
| NeoForge 1.21.1, 21.1.268 | ATM10 2.4.21 / 2.4.28 | [22c256bf](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51358753944) | [264f6d2d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51365350679) | [afa51260](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51366967533) |

## Window ownership

* `NativeOnlyMenus` leaves 12 dashboards with ZeroCore. They have no inventory. These are the five machine controllers, reactor and turbine redstone and fluid ports, reactor fluid access and control rod, and the Energizer power port. The probe starts and stops the reactor and checks server state, and verifies that closing the other panels releases the original menu.
* `compatibility/reactors` hosts the reactor solid access port, three FE charging ports, Fluidizer solid injector and Reprocessor access menu. ZeroCore wraps even the player slots in a combined handler. Identifying the owner by slot container would expose a second inventory or lose machine slots. `ExtremeMenus` maps the real slot groups and retains native quick transfer. `ExtremeWindows` keeps the directional arrows, ejection controls, status light and guide buttons with their original hit areas. Its geometry excludes temporary slot coordinates in the title strip while ZeroCore lays out the controls.
* The server checks the open session and the assembled machine before dispatching an offered control. The wire action contains a whitelisted control index and discard flag. The original part supplies the command and position. The two loader generations have different command dispatcher signatures. In particular the Forge dispatcher expects the originating side. The NeoForge readiness and container data hooks address the live hosted port even when vanilla has returned to the player's inventory.

## Evidence and scope

Each SIU run recorded 233 passes and 24 captures. Toggle the solid access port to output and back, check direction on both sides, try invalid inventory items, then deposit Cyanite in the waste injector and shift it back. Confirm that no invalid placement or close consumes the cursor. Paired capture checks included the NeoForge Fluidizer, reactor access and charging screens and the Forge Reprocessor and turbine charging screens. Native slotless panels retained full size. Inventory windows show only their port controls and wells.

## Powered reactor, charge and recovery

The table above is the baseline without Powah. The extended probes add Powah 5.0.11 on Forge or 6.2.10 on NeoForge as a source of genuine energy items. Insert an empty starter battery in slot 36 of the reactor FE charging port, load one Yellorium ingot through the assembled reactor's access port and run a normal refueling cycle. Start the reactor, wait for charge, stop the reactor and eject the battery. Shift-click the output. The server and player must account for exactly one charged battery with its energy intact.

The solid access port has two adjacent dump controls. Supply and load one ingot while idle. Waste must preserve both the reactor fuel quantity and the empty output. Fuel must return the ingot to slot 37. Shift-click it and check the empty port, zero remaining fuel and a single ingot back in player inventory. In the paired frames the input and output retain their red and green arrows, the ingot appears in the right-hand well and both dump buttons remain fully exposed above the detached player inventory.

Forge passed the initial charge original [52115092143](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52115092143) and SIU [52115088624](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52115088624) with review [52117092302](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52117092302). The subsequent `00202e439` original [52116226241](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116226241) and SIU [52116221592](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116221592) added the Fuel and Waste sequence. SIU passed 302 checks with 29 frames. Review [52117406778](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52117406778) includes the returned ingot.

On NeoForge the battery gained energy, yet the desktop lamp remained red during production. Review [52117088642](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52117088642) caught this visually. The publisher's own ACTIVE subscription then confirmed the issue in [52116798675](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116798675) while native [52116802462](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116802462) passed. The server had received the opening acknowledgement. ZeroCore 2.4.21 resolves its recipient twice. In the earlier wire decode it clears the update when the player's vanilla container is absent. Looking up the hosted menu at packet delivery is already too late.

The NeoForge compatibility hook publishes the complete decoder by menu ID before acknowledging the visible port. It peeks at the update's ID without consuming bytes. A matching vanilla menu keeps its own decoder. An unrelated vanilla menu cannot redirect a hosted message. The network thread decodes the publisher's existing payload, attaching the decoder's identity to the update. Delivery on the client thread requires the same registered handler and live menu. Closing the window unregisters that exact handler. An update finishing after close retains the stale identity and cannot apply to a replacement. Desktop resets use the same close callback.

The corrected NeoForge client [52119737941](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52119737941) at `dd96be622` passed 309 checks and 29 captures. The original [52116802462](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116802462) and desktop charging frames both show the yellow active lamp, a battery centered in the charging artwork and the intact eject control. Both lamp transitions, differing vanilla IDs, rejection of an alternate handler with the same ID and release after close passed. Forge control [52118985022](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118985022) at `a5d56befc` passed 305 checks and 29 captures. Its earlier ZeroCore protocol keeps its existing delivery mechanism. Disconnect and dimension cleanup were traced to the shared owner-reset path in source. No disconnect during an in-flight packet was simulated.

The matched NeoForge review [52120909091](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52120909091) (original [52118793366](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118793366), desktop [52119737941](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52119737941)) and Forge review [52120912962](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52120912962) (original [52118801881](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118801881), desktop [52118985022](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118985022)) at `123a881a9` found zero changed pixels in both lamp and eject regions. Both charging frames show `#e2d204` at the lamp sample. Both ejected frames return to `#c90e24`.

These focused fixtures leave extended fuel cycles, deliberately voiding materials and competing networked players untested. `qa/atm/reactors.py` lists the exact IDs and screen names for manual rechecks.

## Charge over time and manual waste removal

At `25d4b0fed` the server records the installed battery twice during production. At least 20 normal server ticks must pass, the generator must stay active and charge must increase. After shutdown the test ejects the battery and verifies the returned charge. The paired lamp and eject regions again match exactly.

The waste check uses an idle reactor. The fixture converts a measured reload through the fuel container's `onIrradiation` and sets manual ejection. This isolates the port from a long burn. An initial run [52122293566](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52122293566) left the port on Input, which cannot receive ejected waste. The test now selects Output with the port control, verifies the waste remains in the reactor and the slot is empty, then clicks the waste button and retrieves the result by shift-click. Both controls stay available to the player.

| Release | Original | SIU | Paired review | SIU checks / frames |
|---|---|---|---|---|
| 1.20.1 Forge | [52197795042](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197795042) | [52197790791](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197790791) | [52199005315](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52199005315) | 319 / 30 |
| 1.21.1 NeoForge | [52197786466](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197786466) | [52197782183](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52197782183) | [52199001078](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52199001078) | 323 / 30 |

## Shared ZeroCore controls

The assembled reactor runs also exercise ZeroCore's multiblock menu base,
window controls and input routing through Extreme Reactors. On Forge the
loader receipt selects 7344725. On 1.21.1 the ATM10 file 7344742 and the
audited Modrinth release `M5tJMJmD` have the same SHA-512 in
[the file inventory](route-files.csv). The direction change, waste ejection
and shift-click checks above use the controls while the server owns the
material. No second ZeroCore window is registered for an abstract screen.
