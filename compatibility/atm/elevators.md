# Elevators and Dyenamics

The [fixture](../../functional-tests/src/main/java/org/siu/fixture/Elevators.java)
and [release pins](../../qa/atm/elevators.py) exercise OpenBlocks
Elevator. The Forge 1.20.1 and NeoForge 1.21.1 and 26.1.2 fixtures also
load Dyenamics and Dyenamics and Friends to exercise the colored block,
dye and shulker routes. The addon uses the base elevator screen and
packet handlers.

## Which view owns the interaction

* The creative inventory supplies the category. It has sixteen ordinary
  elevator colors, plus the additional Dyenamics colors when present.
  The desktop uses SIU's category strip and grid. The controls preserve
  each registered item's order and its original rendering.
* The 200 × 100 **Elevator Options** menu contains no slots. Core leaves
  it with its original screen, which edits the block through the
  publisher's position-based packets. The screen has no player
  inventory to split off. Enabling **Directional** reveals **Hide
  Arrow** and four compass choices, with the current direction green.
  Toggling the arrow, selecting east and removing stone camouflage
  survive Escape and reopening. Disabling directional travel hides the
  compass again. The test checks the actual block state and block entity,
  including the enabled state of **Remove Camouflage**.
* The amber shulker uses the ordinary 27-slot Minecraft menu. SIU keeps
  its three rows and puts player slots in a separate window. Pick up
  seven amber dyes and put them in the last cell. Reopen the box to
  check the same stack and verify the server's container, emptied
  player slot and cursor.
* After closing the options, jump from the lower elevator and crouch
  on the upper one. The controlled pair is five blocks apart. Both the
  client and server must report the intended platform and a grounded
  player before continuing. The colored profiles travel on amber.

## Hosted evidence

| Target | Original | Desktop | Desktop checks / frames |
|---|---|---|---|
| 1.20.1 Forge | [52056127011](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056127011) | [52056123740](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056123740) | 66 / 22 |
| 1.21.1 NeoForge | [52053667725](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053667725) | [52053664352](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053664352) | 66 / 22 |
| 1.21.1 Fabric | [52057860265](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057860265) | [52056130296](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056130296) | 40 / 12 |
| 1.21.11 NeoForge | [52057197701](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057197701) | [52057194379](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057194379) | 40 / 12 |
| 1.21.11 Fabric | [52057204660](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057204660) | [52057201146](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057201146) | 40 / 12 |
| 26.1.2 NeoForge | [52054585044](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054585044) | [52054582130](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054582130) | 66 / 22 |
| 26.1.2 Fabric | [52057212040](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057212040) | [52057208310](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057208310) | 40 / 12 |
| 26.2 NeoForge | [52057184370](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057184370) | [52057181090](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057181090) | 40 / 12 |
| 26.2 Fabric | [52057218798](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057218798) | [52057215572](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057215572) | 40 / 12 |
| 26.3 NeoForge | [52057191222](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057191222) | [52057187530](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057187530) | 40 / 12 |
| 26.3 Fabric | [52056108404](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056108404) | [52056105386](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056105386) | 40 / 12 |

The [Forge comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056926533)
uses the `e602b3fae` captures. Those and the NeoForge captures at
`ae836e043` and `af9c47aee` show matching controls before and after
the directional change, including the green east marker, disabled reset button after removing
camouflage and persistent hidden arrow. All three amber shulker comparisons
show the dye in the lower right after reopening.

On 26.1.2, [52053673770](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053673770) and [52053670743](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053670743)
originally timed out after closing the editor. The newer NeoForge
publisher listens for key events and reads the last movement sample.
Setting the jump binding alone sent no such event. The updated observer
presses the key through Minecraft's keyboard handler and releases it
after the game samples the change. The test leaves the actual teleport
packet and arrival checks to the mod and server.

The first 26.3 Fabric original [52053679979](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053679979) and its repeat
[52054591475](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054591475) showed **Building Blocks** in the creative inventory
even though the elevator tab had registered. The desktop in
[52054588284](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054588284) showed all sixteen elevators. Checking the tab's
contents alone had missed the incorrect page. The reference now uses
Fabric's page controls. Both views check the displayed items against
the category contents. The [26.3 Fabric comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056654310) at `e602b3fae` shows
all sixteen colors in the same two rows. The options retain the same
footprint as the compass appears and disappears.

The six further pairs at `998655759` cover both 1.21.11 loaders,
Fabric 26.1.2, both 26.2 loaders and NeoForge 26.3. Each displayed
the same sixteen colors in two rows. The reopened compass kept the
selected facing and hidden arrow, and the reset control stayed
disabled. The desktop controls remain in their original positions.

On Fabric 1.21.1 the [first observer](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056174711)
called an obsolete page method. The [second](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057175019)
selected the category but expected the wrong package for the editor.
File 5552108 uses `com.vsngarcia.fabric.client.gui.ElevatorScreen`.
The corrected original at `2cd17c5d9` and desktop at `e602b3fae` both
load 1.21-1.11.1. The sixteen elevators, compact directional panel
and saved compass choice agree in both captures.

The tests use default elevator settings. Other server costs, obstruction
rules, multi-floor routes, cross-color travel and concurrent editors
are outside these checks.
