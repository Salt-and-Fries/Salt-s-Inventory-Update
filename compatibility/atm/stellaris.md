# Stellaris

## Ownership

Use the exact 1.4.25 release for Minecraft 1.21.1 and 2.0.11 for 26.1.2. The mod moves packages, renames menu types, and changes both station pages and packet formats between these branches. `StellarMenus` and `StellarWindow` install only with Stellaris present. The native machine panel remains at its original scale, including live gauges, cables, result frames, buttons and the blend control. The desktop title and inventory replace the original header and 36 player cells.

- On 1.21.1 the antenna's two buttons begin 37 pixels above the image. The view moves them below its address field and preserves their native hit coordinates. The 26.1.2 antenna instead has a right-side whitelist.
- The modern Laboratory has Research and Vaccine tabs with different vertical offsets. The Engineering Station shares Rocket Station, Engine Upgrader and Space Station Planner. The planner also needs a left recipe rail. Its long labels scroll within the same buttons as in the original.
- The 26.1.2 packet callbacks run on the server within the exact owning session. They unwrap Architectury's byte array, check the cursor, proximity and live block owner, and restrict tab destinations to that station. A tab retires the old session and names it as the predecessor of the replacement. Only the hosted tab path avoids a premature vanilla close. The mod still performs the operation. Research replies and the live energy updates return to their intended menus.
- The rover and rocket constructors need entity data, while both landers reconstruct client cargo with an empty buffer. The older release's storage can outlive the vehicle. A server lease checks the same nearby live entity and its actual inventory. The modern mod supplies its own vehicle validity check.
- Use the original tablet OS for the app stack, including the reader's SD card slot. It sends its own navigation packets on escape and mouse back. Detaching this one child screen breaks the route back to Home. Light, Gravity, travel, and wait dashboards also retain native ownership.

## GitHub evidence

Each link identifies a hosted run by its tested revision. Trigger `stellaris-<minecraft>` or `stellarcraft-<minecraft>`, append `-fabric` for Fabric and prepend `reference-` for an unmodified client. The station and cargo suites are independent.

| Minecraft | Loader | Station original | SIU | Cargo original | SIU |
| --- | --- | --- | --- | --- | --- |
| 1.21.1 | NeoForge | [6b334111](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51362439686) | [aedbd459](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51364993371) | [fd9929cb](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51369032072) | [08f0836b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51371411329) |
| 1.21.1 | Fabric | [40357747](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51363608532) | [f6ad044e](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51367702291) | [d35b0325](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51373391027) | [d35b0325](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51373398408) |
| 26.1.2 | NeoForge | [74d7b572](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370784409) | [a091f809](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51375426325) | [fd9929cb](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51369039983) | [08f0836b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51371403153) |
| 26.1.2 | Fabric | [3f5b37c2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51372547741) | [a091f809](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51375433631) | [d35b0325](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51373378539) | [750b593e](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51374225920) |

The station probes use actual blocks and the held tablet. They check each visible machine cell for exactly one interactive placement, reject leaked player cells, feed a coal generator, allow one fuel unit to burn, then Shift-click the other three back and check the server. The 26.1.2 tests also use the external tab buttons, verify the original localized page name at each transition, click a planner recipe, open Wiki and SD Reader from Home, insert a card, return to Home and verify that the card returns exactly once. Cargo probes crouch-use each spawned vehicle, Shift-click eleven diamonds to the player, check the exact server balance, remove the vehicle and verify the session closes. Reviewed the native and hosted rocket, lander, laboratory, planner and tablet artwork, including the selected recipe and reader.

## Filled stations and expanded vehicle cargo

On NeoForge 1.21.1 the original [52066424239](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066424239) and desktop [52066420408](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066420408)
passed at `f13d0d561` with 148 desktop checks and 19 frames.
The Upgrade Station accepts the chestplate that implements `SpaceSuit`.
Both clients pick up and insert the suit and fuel module, then collect
the single upgraded suit. The server checks the installed module and
empty input slots. The matching `st-suit-output` frames show the same
two inputs, operation marks and framed result with the player panel
detached on SIU.

On 26.1.2 the rover and rocket switch from one cargo row to three when
fitted with the Cargo module. The integration keeps the original texture
selected by each vehicle and all 27 cells below the gauge. The extra
fixtures equip the actual module and put eleven diamonds in the last
cell of the last row. The native and desktop players each Shift-click
that stack and verify the exact server balance. The desktop then checks
that removing the vehicle retires the window. NeoForge original
[52066431417](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066431417) and SIU [52066427781](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066427781) passed at `f13d0d561` with 62
desktop checks and seven frames. The bottom-right count and gauge
connections are visible in both expanded layouts. Fabric original
[52067730968](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067730968) and SIU [52067728040](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52067728040) passed the same vehicle routes
at `4adcde36f` with 62 desktop checks and seven frames. In both pairs
the two fuel connections remain above the cargo, every column fits
inside the vehicle panel and the last stack clears the lower edge.

Further gameplay coverage should include producing a space station from a complete recipe, a funded research roll and a crewed flight with a real dimension transition. These tests exercise the screens and transfers in isolated release fixtures. They do not establish completed travel, every machine production cycle, or full-pack multiplayer behavior.
