# ExtendedAE and MEGA Cells

## Powered storage and page handling

The [shared test fixture](../../functional-tests/src/main/java/org/siu/fixture/AePanelFixture.java) powers each station with an AE2 creative energy cell. Players move two differently sized storage cells into opposite banks of the Extended Drive and recover them. They insert and remove an encoded processing pattern in the last well of each provider. In the interfaces they copy 18 different samples from player inventory and return every real stack. The Extended Interface then switches pages and accepts a nineteenth sample in slot 36. That slot occupies the same screen position as slot 18. Both pages must retain their own sample, the displayed slots must belong to the active page, the server must agree, and the cursor must end empty. The desktop additionally checks that all four configuration rows contain nine distinct slots each after each page switch.

### Progressive slowdown

AE2 exposes the mutable list backing each slot group. ExtendedAE's `ContainerExInterface.showPage` appended the storage group to each configuration row while deciding which slots to activate. The screen calls this method every redraw. On SIU, repeatedly picking and returning items in the detached inventory became progressively slower. The fifteenth return in the 1.21.1 profile took about 42 seconds.

[InterfacePageMixin](../ae2/addons/src/main/java/com/salts_inventory_update/compat/ae2/extended/mixin/InterfacePageMixin.java) gives the page loop its own temporary list. The publisher still activates the actual slots. The next runs recovered normal input times, but the new row assertions failed in all four clients. The screen constructor also used the first live row to collect every amount control. [InterfaceAmountMixin](../ae2/addons/src/main/java/com/salts_inventory_update/compat/ae2/extended/mixin/InterfaceAmountMixin.java) gives the constructor a separate collection. Neither hook changes AE2's global menu contract, creates new slots or handles a server transaction. The short-lived copies trade a small allocation per row for bounded work. They target only the two known package names on releases with ExtendedAE.

| Target | Before, seconds | After page fix alone, seconds |
| --- | ---: | ---: |
| Forge 1.20.1 | 281 ([51939423711](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51939423711)) | 15 ([51942940297](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51942940297)) |
| Fabric 1.20.1 | 430 ([51939417341](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51939417341)) | 15 ([51942933860](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51942933860)) |
| NeoForge 1.21.1 | 514 ([51939404538](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51939404538)) | 15 ([51942930689](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51942930689)) |
| NeoForge 26.1.2 | 341 ([51939410809](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51939410809)) | 16 ([51942936962](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51942936962)) |

These are wall-clock differences between the first and sixteenth `ae2-ex_interface-sample-*-pick` start times in the packaged client logs, including the intervening 15 returns. The runs use the same interactions and stage delays at `907b9e9fb` and `9ab5e2230`. The two earlier timeouts occurred after this interval. The second column of measurements includes the still-failing row checks later in those runs. The timestamps have one-second resolution and hosted runner speeds vary. This comparison measures the delayed interaction sequence. It cannot establish frame rate in a full pack.

## Regression runs

The packaged runs on `9a75cb944` required the row checks, all inventory and server checks and the final resource reload. Each station used the actual publisher menu. The counts include other AE2 add-ons in the same fixture. The second column gives the elapsed time for the same 15 cycles.

| Target | Seconds | Original | SIU | SIU checks / frames |
| --- | ---: | --- | --- | ---: |
| Forge 1.20.1 | 15 | [51937468714](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51937468714), partial | [51944090006](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944090006) | 886 / 136 |
| Fabric 1.20.1 | 15 | [51939420461](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51939420461) | [51944083519](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944083519) | 513 / 64 |
| NeoForge 1.21.1 | 15 | [51939407707](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51939407707) | [51944079981](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944079981) | 1,045 / 161 |
| NeoForge 26.1.2 | 16 | [51939414194](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51939414194) | [51944086838](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944086838) | 864 / 134 |

The [original-client notes](../../functional-tests/atm-reference/README.md) describe the Forge Omni Cell failure. It occurs on the final handheld opening. It prevents claiming a complete original run on that loader.

## Layout comparison

The paired reviews on Fabric 1.20.1 ([51944932463](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944932463)), NeoForge 1.21.1 ([51945234432](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945234432)) and NeoForge 26.1.2 ([51945074398](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945074398)) show the filled configuration page with two rows of nine samples. The two rows below those samples are still storage. The original amount controls are spanners on Fabric and gears on the pack versions. Moving between pages reverses the left arrow. Only the last slot of the second page contains lapis, while the corresponding first-page slot still contains clay. The player samples are separate from the machine. The management buttons sit below the title and clear of the tab and page labels. Tooltips vary with the pointer position because the player grid has moved.

## MEGA Cells

Use the dock attached to a live cable. In the original and hosted menus the populated 1M cell sits in the central well, below the title and clear of the wrench or network tab. Removing it reveals the original empty-slot sprite. The same cell returns to the first player inventory slot. The server checks the mounted storage and its 17 iron ingots. The MEGA Interface accepts two rows of samples, and the Pattern Provider accepts the encoded pattern in the last well of the second row. The return slots and the Stored Items caption stay visible.

| Target at `99d6dd7dd` | Original | Desktop | Comparison | Desktop checks / frames |
| --- | --- | --- | --- | ---: |
| Fabric 1.20.1 | [51945615497](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945615497) | [51945612071](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945612071) | [51946876201](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946876201) | 524 / 66 |
| Forge 1.20.1 | See the original failure above | [51945618907](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945618907) | Partial reference only | 897 / 138 |
| NeoForge 1.21.1 | [51945608774](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945608774) | [51945605663](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945605663) | [51947035999](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51947035999) | 1,056 / 163 |

The [AppliedE](https://www.curseforge.com/minecraft/mc-mods/appliede) dependency enables a second interface on Forge and NeoForge. It is absent from the Fabric release and both packs. The isolated [EMC profile](../../qa/atm/aeemc.py) adds it with ProjectE only on the two published targets.

## AppliedE windows

With ProjectE and AppliedE loaded, MEGA Cells exposes a transmutation interface and ExtendedAE exposes its own interface plus import and export parts. All four originally lost the end of the heading at the controls ([51948322604](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51948322604) and [51948918029](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51948918029)). Adding desktop language keys alone corrected none of the four fixed screen documents ([51949894142](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949894142) and [51949898091](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949898091)). An opening-menu override worked on NeoForge but the Forge renderer still used its fixed screen document in [51952306534](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51952306534). Each of the four desktop documents on each release now selects the translated compact title itself. The Java override is gone. The full original names remain in the unmodified client's resources.

On NeoForge 1.21.1, the original [51948326324](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51948326324) and the `600efe57a` desktop [51950832628](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950832628) produced the paired review [51952055652](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51952055652). All 186 desktop checks and stages passed, including the menu-specific name, exact drawn width and control clearance of each of the four headers. In the loaded interface the two configuration rows retain their gears and attached controls. Lapis appears in the last cell of the second page with the arrow reversed. The MEGA display keeps its right-aligned **Stored Items** annotation. The import and export headers identify both the variant and the direction above the item grid. These checks exercise UI configuration and item handling, without measuring conversion throughput.

The layout at `40875a2f6` passed 186 desktop checks and produced nine captures on each loader. In the Forge reference the interface name extends through the right-hand tab and both bus names reach into the upgrade rail. The compact titles fit between the frame edge and controls. The loaded page, reverse arrow and gear locations agree with the original.

| Minecraft | Original | SIU | Side by side |
| --- | --- | --- | --- |
| Forge 1.20.1 | [51948921120](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51948921120) | [51953214664](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51953214664) | [51953956737](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51953956737) |
| NeoForge 1.21.1 | [51948326324](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51948326324) | [51953218132](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51953218132) | [51953920019](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51953920019) |

## Powered I/O ports

The two port types use their real input and output slots. A separate
drive starts with 17 iron ingots. Move a cell holding 17 more into the
input. The server must report an empty input, an empty cell at the
output, a clear cursor and 34 ingots in network storage. Return the
cell to the player and check all four conditions again. This catches a
stale output icon, an unpowered port and a cell copied to the wrong
inventory. Both port types use the same conservation test.

| Target | Original | SIU | Comparison | SIU checks / frames |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge | [52034860091](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034860091) (partial) | [52031052122](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031052122) | Direct review of the captured port frames | 919 / 142 |
| 1.20.1 Fabric | [52031522394](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031522394) | [52031519257](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031519257) | [52033959119](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033959119) | 535 / 68 |
| 1.21.1 NeoForge | [52031048893](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031048893) | [52031045521](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031045521) | [52032930398](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52032930398) | 1,078 / 167 |
| 26.1.2 NeoForge | [52031062323](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031062323) | [52031058788](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031058788) | [52032933490](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52032933490) | 875 / 136 |

ExtendedAE supplies the extended port on all four targets. ExpandedAE's
port is present on 1.20.1 Forge and 1.21.1 NeoForge. In the Forge
`ae2-exp_io_port-loaded` pair the two banks flank the direction arrow
and drive icon. Both buttons stay to the left and all five upgrade
sockets stay in their own frame on the right. The output cell is in the
top left of the right bank. The detached player window clears the
longer upgrade rail.

The Forge original captured both port sequences before failing to open
the subsequent Omni Cell. The pre-use checks at `f074fd5d7` confirm
the 1k cell in the main hand and no alternate use on either side.
[The upstream client inventory limitation](../../functional-tests/atm-reference/README.md#portable-omni-cells)
still prevents a complete original comparison on that loader.

## Forge naming and scale

The Forge [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037158396)
at `94b9437d7` passed 923 checks with 144 frames. The original's
`ae2-expanded-edit` frame in [52034860091](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034860091) shows the Set Name field,
Set button and return icon before the unrelated Omni Cell failure.
With SIU, changing GUI scale to 3 and back to 2 retained the unsubmitted
`Crusher feed` draft. Both captures show the full text, button and icon
clear of the desktop controls. Submission then changed the name on the
server. The test also repeats the provider page, stack multiplier and
powered port paths.
