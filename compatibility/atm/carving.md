# Chisel tools and Auto Chisel

Two publishers register the same mod ID, `chisel`. The [release list](../../qa/atm/carving.json)
keeps their files and dependencies separate. The registered menu ID selects
the adapter. The held item stays locked until the server session closes.

## Chisel 3

The handheld menu keeps its mode button, rotating preview, input well,
search, 54 choices and scrollbar together. The SIU title bar sits above
the artwork. A separate Inventory replaces the original player rows.
On the machine, the picker opens outside the input and output banks.
The template, tool, book button and all four upgrade slots stay in place.
The publisher still selects recipes, authorizes changes and applies wear.

On 26.3 the [first hosted attempt](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884910156)
reached the picker but selecting a new template did nothing. Chisel 3
26.3.0.3 still compares the raw mouse button to GLFW left (0). Minecraft
sends SDL left (1). The handheld screen makes the same comparison when
starting a preview drag, starting a scrollbar drag and releasing either
one. Compatibility converts those four comparisons on hosted screens.
Native screens, search and other widgets see the original event.
The test checks an unchanged stone and unworn tool after a
secondary click, followed by the chosen template and exactly one use
of the tool after a primary click, including the server's view.

The [rapid search probe](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51889989886)
showed `zzzz` in the field while the grid retained three matches for
`z`. The server could receive only the first keystroke before Core waited
for acknowledgement. Each search packet supplies the complete text and
scroll position, so the handler now identifies that packet as a
`LatestValue`. Core keeps the last pending value on the same window.
Selection and template changes remain separate actions. The probe types
and clears all four characters without inserting delays and checks the
server after each edit. It also switches preview mode, zooms, rotates
the model and drags the scrollbar to the last page.

The original menu constructor reads a hand flag. The publisher passes
it to the server constructor but opens through a provider that sends no
matching bytes to the client. Without the flag the client assumes the
main hand. SIU sends the hand from the server's active chisel container
to the publisher's client factory. The offhand probe transfers the used
tool to the other hand, equips a stick in the selected slot and reopens
the chisel. Only the offhand should be locked. The converted stack
must survive, and closing must release the lock on both sides.

| NeoForge | SIU-free reference | Desktop | Desktop revision | Checks / captures |
|---|---|---|---|---|
| 1.21.1 | [51247256611](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51247256611) | [51891466317](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51891466317) | `c94db4b4e` | 99 / 16 |
| 26.1.2 | [51235588404](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51235588404) | [51891469405](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51891469405) | `c94db4b4e` | 99 / 16 |
| 26.2 | Same layout | [51891463169](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51891463169) | `c94db4b4e` | 99 / 16 |
| 26.3 | [51886335227](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886335227) | [51891460035](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51891460035) | `c94db4b4e` | 99 / 16 |

The probe also right-clicks a second handheld variant,
then tries Shift-click while five matching blocks are locked in another
server session. Neither action changes the 13 in the well or the five
in Inventory. Releasing the lock and repeating Shift-click changes
both stacks to the new variant without changing their counts. The
`carving-bulk` capture shows the chosen block in both places and the
rotating preview.

The 26.3 pair shows matching grid geometry, item counts and block preview. In
`carving-narrow-search` the whole picker, the typed search and its page
buttons fit beside the machine at GUI scale 3 in a 1080 by 780 window.
The selected choice is highlighted and the HUD stays clear. The dirt
sample and the stone template both show the red overlay. This fixture checks
template selection, search and resize. It does not measure machine
throughput or upgrade combinations.

The hosted 26.3 resource reload took 38, 44 and 54 seconds across
three launches. The last exceeded the 45-second limit for ordinary
interactions. Only the Chisel 3 reload now has a 90-second limit.
The 26.3 run above completed that stage in 48 seconds.

## Chisel Reborn

The input is a large square in the expanded layout. The variant grid
stays to its right. In compact mode the normal-size input centers
vertically beside the same grid. Reborn places the converted items on the
cursor. The fixture returns those items to Inventory and checks that the
server has exactly 13 converted blocks and five untouched stone.

The [original 1.21.1 screen](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51235583386)
labels only the large input. The [original 26.3 screen](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886338315)
also labels each occupied variant. The first [26.3 desktop run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884913597)
passed the quantity check but missed those labels. Reborn 2.0.0 through
2.2.0 omit item decorations on slots 1 to 60. Version 2.2.1 delegates
those slots to vanilla. The adapter now restricts the single-item preview
to the older releases. On 26.x, Core can render the original stack without
creating a count-one copy for each occupied variant. The hosted probe
checks the count glyphs in the captured dark stone cell.

The compact test sets `compact_chisel_gui` through Cryonic Config before
constructing the second menu and restores the default after closing.
Compare the [1.20.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51889787987)
and [26.3 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51889784176).
The upstream compact well sits at (8, 145), beside the player rows.
SIU centers the well to the left of the 10 by 6 grid so detaching
Inventory leaves the input with the tool. Both compact captures retain
the grid, variant order and the corresponding label behavior.

The [26.3 visual comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51890486036)
pairs the empty, loaded and selected states for both layouts. In the
selected state 13 converted blocks appear on the cursor. Final inventory
totals differ by fixture. The reference closes with the result on the
cursor, so Minecraft combines both conversions in the hotbar. SIU's probe
stores the result, seeds the same input for each layout and tracks the
five spare stone separately.

| Minecraft / loader | Desktop | Revision | White pixels, expanded / compact | Checks / captures |
|---|---|---|---|---|
| 1.20.1 Fabric | [51889795153](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51889795153) | `93bce2e88` | 0 / 0 | 53 / 8 |
| 1.20.1 Forge | [51889791723](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51889791723) | `93bce2e88` | 0 / 0 | 53 / 8 |
| 1.21.1 Fabric | [51889802214](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51889802214) | `93bce2e88` | 0 / 0 | 53 / 8 |
| 1.21.1 NeoForge | [51889798728](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51889798728) | `93bce2e88` | 0 / 0 | 53 / 8 |
| 1.21.11 Fabric | [51889809069](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51889809069) | `93bce2e88` | 0 / 0 | 53 / 8 |
| 1.21.11 NeoForge | [51889805302](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51889805302) | `93bce2e88` | 0 / 0 | 53 / 8 |
| 26.1.2 Fabric | [51889816557](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51889816557) | `93bce2e88` | 26 / 26 | 53 / 8 |
| 26.1.2 NeoForge | [51889812950](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51889812950) | `93bce2e88` | 26 / 26 | 53 / 8 |
| 26.2 Fabric | [51891318082](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51891318082) | `75bfa3349` | 26 / 26 | 59 / 9 |
| 26.2 NeoForge | [51890295586](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51890295586) | `8d925582e` | 26 / 26 | 59 / 9 |
| 26.3 Fabric | [51890298911](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51890298911) | `8d925582e` | 26 / 26 | 59 / 9 |
| 26.3 NeoForge | [51889780896](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51889780896) | `93bce2e88` | 26 / 26 | 53 / 8 |

The input shows 13 in both layouts. Only the 26.x releases repeat the
quantity over the variants. The pixel counts are specific to the default
font, scale and sample cell in these runs.

Runs with nine captures interrupt the compact mode with the full stack
in the well. They reopen the same tool, check the restored stack and
source lock on both sides and finish the conversion.

### Cryonic Config

All 12 rows above exercised the library through a real consumer.
[RebornFixture](../../functional-tests/src/main/java/org/siu/fixture/RebornFixture.java)
reads `CryonicConfig.getConfig("chisel")`, checks the previous value of
`compact_chisel_gui` and calls the store's `setBoolean` before reopening
the tool. It repeats the read and write when restoring expanded mode.
Each desktop receipt passes `carving-compact-layout` and
`carving-compact-server`. The file digests in `subjects.json` or
`reborn-fixtures.json` match the audited builds.

| Minecraft | Fabric file | Forge or NeoForge file |
|---|---:|---:|
| 1.20.1 | 6247796 | 6247797 |
| 1.21.1 and 1.21.11 | 7344728 | 7344729 |
| 26.1.2 | 8177034 (`5y7Y8lKb`) | 8177038 (`aSI6h8xL`) |
| 26.2 | 8288807 | 8288808 |
| 26.3 | 8925868 | 8925869 |

The 1.21.1 runs loaded the same library files labelled for 1.21.11.
The library has no settings window of its own. Its
`ClientPlayNetworkHandlerMixin.interceptSyncMessage` consumes
`ccsync:` system packets and passes them to
`UtilityCryonicConfig.handleSyncMessage` before they reach visible
chat. These runs do not exercise a remote server's config sync.

These runs use isolated clients and integrated servers. Each result
applies to the listed mod family, target and revision only.
