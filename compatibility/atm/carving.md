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
sends SDL left (1). Compatibility converts just that comparison in the
hosted picker. Native screens, search and other widgets see the original
event. The test checks an unchanged stone and unworn tool after a
secondary click, followed by the chosen template and exactly one use
of the tool after a primary click, including the server's view.

| NeoForge | SIU-free reference | Desktop | Desktop revision | Checks / captures |
|---|---|---|---|---|
| 1.21.1 | [51247256611](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51247256611) | [51250703705](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250703705) | `99a739d3f` | 53 / 10 |
| 26.1.2 | [51235588404](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51235588404) | [51888350938](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888350938) | `370b59e09` | 66 / 11 |
| 26.2 | Same layout | [51888354358](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888354358) | `370b59e09` | 66 / 11 |
| 26.3 | [51886335227](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886335227) | [51888347368](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888347368) | `370b59e09` | 66 / 11 |

The 1.21.1 run predates the secondary-click and bulk assertions.
In the 26.x runs the probe also right-clicks a second handheld variant,
then tries Shift-click while five matching blocks are locked in another
server session. Neither action changes the 13 in the well or the five
in Inventory. Releasing the lock and repeating Shift-click changes
both stacks to the new variant without changing their counts. The
`carving-bulk` capture shows the chosen block in both places and the
rotating preview.

The 26.3 pair
shows matching grid geometry, item counts and block preview. In
`carving-narrow-search` the whole picker, the typed search and its page
buttons fit beside the machine at GUI scale 3 in a 1080 by 780 window.
The selected choice is highlighted and the HUD stays clear. The dirt
sample and the stone template both show the red overlay. This fixture checks
template selection, search and resize. It does not measure machine
throughput or upgrade combinations.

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

| Minecraft / loader | Desktop | Revision | White glyph pixels | Checks / captures |
|---|---|---|---|---|
| 1.21.1 NeoForge | [51887613249](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887613249) | `56e64c2bb` | 0 | 32 / 5 |
| 26.3 NeoForge | [51887609289](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887609289) | `56e64c2bb` | 26 | 32 / 5 |

The two desktop captures match their original layouts. The input
shows 13 in both. Only 26.3 repeats the quantity over the variants.
The pixel counts are specific to the default font, scale and sample
cell in these runs.

These runs use isolated clients and integrated servers. Each result
applies to the listed mod family, target and revision only.
