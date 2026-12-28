# Redstone Pen and Little Big Redstone

The `circuitry` clients compare real controls in the publisher screens and SIU at 1280 × 900, GUI scale two. `qa/atm/circuitry.py` pins separate releases by loader. The NeoForge clients use the pack files and dependencies for each mod. The other profiles exercise separately published Redstone Pen builds.

| Target | Redstone Pen | Little Big Redstone | Original | SIU | Checks / frames in SIU |
|---|---|---|---|---|---|
| 1.20.1 Forge | 1.3.33 | — | [51328864489](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51328864489) | [51335821392](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51335821392) | 31 / 6 |
| 1.20.1 Fabric | 1.5.31 | — | [51329358377](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51329358377) | [51335815126](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51335815126) | 31 / 6 |
| 1.21.1 Fabric | 1.11.43 | — | [51329365154](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51329365154) | [51335827722](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51335827722) | 31 / 6 |
| 1.21.1 NeoForge | 1.11.42 | 1.9.15 | [51332810323](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51332810323) | [51335807360](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51335807360) | 90 / 14 |
| 26.1.2 NeoForge | — | 1.9.13 | [51332817657](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51332817657) | [51332802229](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51332802229) | 71 / 10 |

The SIU checks used `87a4d5a7` except 26.1.2, which used `12b22ecd`. Reviewed the [ATM10 pairs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336799241) and [ATM11 pairs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336804972) assembled at `7075ef7f`. The pairs carry both source hashes and exact loaded versions in `sources.json`. Inspect the full frames for small labels. The thumbnails lose thin horizontal strokes at GUI scale two.

## Redstone Pen

The control box uses a multiline editor above the player's hotbar. SIU keeps the full editing region, tab strip, run control and live port readouts together. Only the duplicate hotbar is removed. The input probe types `r=7` into the native editor, starts the program and pauses it. The server must see the exact program and enabled state after each change. Compare `pen-code`, `pen-run` and `pen-pause` for focus, the right port changing to 07 and the return to zero.

The lower edge of the editor initially lost focus in the hosted frame. Another failure, [51334662828](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51334662828), showed that valid edits could be refused when the menu was looked up before Redstone Pen finished registering it. Registration now runs after registry setup on each logical side. Session-bound ordered edits validate the source player, menu, distance, active block and program size. The hosted view receives changed values from that box. An ordinary native box keeps its standard polling path.

## Little Big Redstone

* The microchip frame keeps the circuit board at its native size. The thermometer moves from below the board to its right so the player inventory can open separately. The optional logic array stays attached to the board. The probes place a NOT gate on the board and check the server. Publisher updates are scoped to viewers of that same chip and position.
* The separate Logic Array retains the original seven-column grid. The loaded frame shows the gate in the first cell. The Sequencer frame preserves the preview beside its controls and both action buttons. The probes check the held source on both sides, save Strong mode, reopen the editor and verify that the new value persisted.
* The Note Board opens as the publisher's full-screen overlay. Its notes and anchored inventory share one screen-wide coordinate system. Both paired captures show the same bottom inventory. The probe opens the actual note menu, confirms native ownership on the client and server and closes it.

## Editing and persistence

The [control-box probe](../../functional-tests/src/main/java/org/siu/fixture/CircuitFixture.java)
checks the actual clipboard after Copy All, clears the short program with
Backspace and pastes a 23-line replacement through the same button.
At GUI scale three it clicks the final line and changes `r=7` to `r=8`.
The next two frames restore scale two and reopen the same placed control
box. Every action checks the full text and run state on the block entity.
The final line, command strip, six coloured readouts and both buttons
remain visible at the larger scale. The two comparison frames can catch
the blinking cursor at different times.

The panel occupies only part of its block. The first replay missed it
after closing because the driver aimed at the empty midpoint. The native
and SIU drivers now trace from the player's eye into the publisher's
actual outline and require the intended block. The reference validator
requires scale three on `pen-large` and `pen-last` and two elsewhere.

The [Note Board probe](../../functional-tests/src/main/java/org/siu/fixture/LogicFixture.java)
places one yellow note from the bottom inventory, increases its size from
90 to 135 with the wheel and moves it from the left side to the right.
After closing and reopening, it picks up the note and returns it to the
same cell. Every step checks the cursor, original cell, number of notes
and the server's saved position and size whenever a note is on the board.

On 26.1.2 the [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044880952)
and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044877363)
at `98b3cb1c8` show the same 270-pixel yellow note beginning at (826,176)
in `logic-note-reopen`. The inventory stays anchored at the bottom. The
desktop run passed 97 checks and saved 18 frames. On 1.21.1 the
[SIU run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044870044)
at the same revision passed 138 checks and saved 29 frames, including
the note at the same location.

The expanded checks matched every publisher frame. The extra SIU
frame in each run is the world after teardown. The two 1.20.1 clients
and Fabric 1.21.1 ran at `cad247deb`, both NeoForge clients at
`98b3cb1c8`. The original clients ran at `9114e5bf0` except 26.1.2
at `98b3cb1c8`. Comparisons recorded the exact revisions and loaded
versions in `sources.json`.

| Target | Original | SIU | Checks / frames | Paired frames |
|---|---|---|---|---|
| 1.20.1 Forge | [52045921334](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045921334) | [52044661351](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044661351) | 53 / 13 | [52046589213](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046589213) (12) |
| 1.20.1 Fabric | [52045924448](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045924448) | [52044669862](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044669862) | 53 / 13 | [52046592664](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046592664) (12) |
| 1.21.1 Fabric | [52045930349](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045930349) | [52044677855](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044677855) | 53 / 13 | [52046599170](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046599170) (12) |
| 1.21.1 NeoForge | [52045927272](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045927272) | [52044870044](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044870044) | 138 / 29 | [52046596051](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046596051) (28) |
| 26.1.2 NeoForge | [52044880952](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044880952) | [52044877363](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044877363) | 97 / 18 | [52045933708](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045933708) (17) |

These are isolated integrated-server checks. Forge uses development mappings. The profiles do not cover competing editors, every wire or gate, sticky note text formatting, every alternate GUI scale, or the full packs.

## Tesseract inventory ownership

Little Big Redstone 1.9.15 and 1.9.13 directly reuse Tesseract's `PlayerInventoryContainerMenu` in the Microchip, Logic Array and Note Board. The two clients in [52044870044](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044870044) and [52044877363](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044877363) used the audited files 10052771 and 9920484. The face, grid and notes checks above include taking and restoring the sample stack, resizing and opening the saved board again. No second menu is needed for those shared inventory slots. The 26.1.2 archive no longer contains the separate Modern Industrialization configuration panel present in the 1.21.1 library.
