# JEI, saved browser defaults and More Overlays

## Scope

The [overlays profiles](../../qa/atm/overlays.py) exercise a real JEI runtime
with More Overlays on each SIU target. On NeoForge 1.21.1 and 26.1.2, JEI,
mezz_config and More Overlays come from the corresponding ATM lock. On other
targets [the coverage lock](../coverage-targets.json) supplies JEI and
[the overlay pins](../../qa/atm/overlays.json) supply its companions. A
matching game version on Fabric can use a different JEI release.

| Minecraft | Fabric JEI | Forge or NeoForge JEI |
| --- | --- | --- |
| 1.20.1 | 15.74.0.227 | 15.74.0.227 (Forge) |
| 1.21.1 | 19.69.0.457 | 19.76.1.484 (ATM10 file 9882346) |
| 1.21.11 | 27.53.0.109 | 27.53.0.109 |
| 26.1.2 | 29.47.0.111 | 29.54.0.123 (ATM11 file 9751901) |
| 26.2 | 30.47.0.239 | 30.47.0.239 |
| 26.3 | 31.16.0.87 | 31.16.0.87 |

## Rendering cost and search behavior

The twelve pinned `IngredientFilter.getFilteredIngredients` implementations
each finish by materializing their search results with `Stream.toList()`.
SIU then allocated a second list and one browser entry per match for every
call, including scrollbar and controller queries that only read the size.
The [ingredient list](../shared/src/main/java/com/salts_inventory_update/compat/jei/JeiIngredients.java)
now wraps the current JEI snapshot and produces a record on indexed access.
Each record contains the same ingredient and type references as the publisher's
list. Drag release checks record equality. Hits use the same indices as the
visible cells. Sequential lists are copied once to preserve indexed access.

The list has no cross-frame cache. A changed query, hidden item, plugin
update or resource reload can immediately supply different results. The
separate Favorites and Recent paths retain their own order and behavior.
Tab construction also uses one ingredient lookup to identify both emptiness
and the first icon.

A 10-by-8 grid showing 80 cells of 10,000 matches previously built 10,000
entry records per grid render by construction. The
[counting fixture](../shared/src/test/java/com/salts_inventory_update/compat/jei/JeiIngredientsTest.java)
checks zero element reads for size and exactly 80 for the last full page.
The [26.3 Fabric unit run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51920837517) passed.
These counts concern SIU's projection. JEI still materializes its own list.
No change to frame rate or total heap usage is inferred.

## Interaction evidence

The [older search regression](verification.md) caught cases where dimming
was painted below a 3D model. Original captures on
[1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51175749185) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51175755144)
show the matching crafting table at normal brightness and the dirt stack
shaded when the query is active. The desktop uses the same search and
highlight semantics inside a movable browser, with tabs and a search box
above the results. The player grid has its own window.

The extended probe first opens the browser with no saved tab and requires
visible items. It uses the actual Favorites tab and header bookmark button,
returns to items and closes the browser. Reopening must select Favorites.
Clearing the bookmark while Favorites remains selected and reopening must
restore items. The test types `crafting table`, verifies a matching result
on the first visible page and compares the brightness of matching and
nonmatching stacks before and after activation. It changes the query,
moves a stack, closes the browser and repeats highlighting in a chest.

The extended probes at `6952b6e53` captured a separate contrast problem.
In [51920840389](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51920840389) and [51920843364](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51920843364), the empty Favorites tab
put pale “No results” lettering directly over the bright grid edges.
The [original 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921131429) and [original 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921135108)
show the publisher's query feedback, without SIU's tabs.
The browser now centers the empty label in title ink on its usual window
instead of drawing 80 unused slot backgrounds behind the text. The disabled
scrollbar, drag destinations and nonempty results remain unchanged.
The [Dark Mode Everywhere check](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921991861)
at `f9bfcb8b4` observed 107 readable glyph pixels at or above 4.5 to 1
contrast in both Light Mode and Perfect Dark, with no extra lines in the
sampled rectangle. The profile also exercised shader cycling, exclusions,
reset, dragging, persistence, occlusion and restoration.

Each of these overlay jobs passed 59 checks and captured ten frames. The
jobs on `2e33532e9` predate the empty-label change. All include the
saved-default sequence, result lookup, inventory and container actions.

| Game and loader | Run | Revision |
| --- | --- | --- |
| 1.20.1 Forge | [51921366506](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921366506) | `2e33532e9` |
| 1.20.1 Fabric | [51921370007](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921370007) | `2e33532e9` |
| 1.21.1 NeoForge | [51921811980](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921811980) | `0787ea6df` |
| 26.1.2 NeoForge | [51921815840](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921815840) | `0787ea6df` |
| 26.3 Fabric | [51921373229](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921373229) | `2e33532e9` |

## Recipe focus and theme controls

The `browser-jei` jobs on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921357202) and
[26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921360268) at `2e33532e9` recorded 60 entries each.
The test finds a crafting table using the browser's current columns and
visible page, then clicks its actual cell and checks the resulting recipe
focus. This distinguishes a working search from a click that opens a
neighboring result.

The empty label remained legible in both themes, but the pinned default,
Favorites and Recent glyphs were nearly invisible in Perfect Dark. On
[51923054820](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51923054820) their measured contrast ratios
were 1.46, 1.35 and 1.22 respectively. Dark Mode Everywhere inspects
the immediate drawing method. Routing just these controls through the
excluded blit method keeps the panel shader active while preserving icon
artwork. [51923792410](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51923792410) at `0217edf00`
measured 18.58, 12.29 and 7.01 in Perfect Dark. Light Mode measured
11.73, 12.29 and 7.01. All exceed the 3.0 requirement.
The [26.1.2 run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51924732780) at `1023f65a1` reproduced
those six readings. The [Forge 1.20.1 check](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925232440)
at `09142083d` also reproduced all six, using JEI 15.20.0.127.
All three retained all 107 high-contrast caption pixels. Forge now
appends the JEI artifact to Dark Mode Everywhere's existing remapper
inputs. [The first attempt](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51924729672) stopped before
launch because its fixture expected a raw file list. Shader changes,
hover, exclusions, window movement and persistence also passed with JEI
absent on [1.20.1 Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51923795449) and
[26.1.2 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51923798589) on that revision.

The two Fabric pairs at `d4a85227b` exercise Dark Mode Everywhere
without JEI. The [1.21.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927359579) and
[26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927367282) place the mode switch at the lower
left of the display. In [1.21.1 SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927355333) and
[26.1.2 SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927363315) the button follows the player grid,
clear of the bottom row. The Perfect Dark tooltip, diamond model and count
remain readable. Both desktop jobs passed 54 checks with ten frames,
including occlusion, refresh, drag, selection, shader reset and 6.16 to 1
contrast on the close glyph in all four modes. These runs do not exercise
the optional JEI controls checked above.

## Search field contrast and keyboard handling

In [26.3 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925785884), the search hint used pale blue
against a mid-gray inset. Typed letters were white on the same inset.
The browser now uses dark hint ink, title ink for the query, a translucent
blue selection and a separate caret. The theme can transform the text
while preserving the original field beneath the selection.

The first runs on [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930403239),
[NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930393550) and
[NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930396646) failed when the fixture used
Escape to erase text. Escape dismisses the workspace. The fixture now
clears the query with Ctrl+A and Backspace. A separate Escape check
requires a focused persistent browser to hide, then return with the
same query and window when inventory reopens.
The [26.3 Fabric pilot](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930399987) also found that reading the
screenshot initialized the absent theme mod. The contrast calculation
is now independent of that optional dependency.

The following minimum contrast ratios compare each non-background glyph
pixel to its local field color. A passing capture needs at least 40 strokes
and a minimum ratio of 4.5 to 1. The hint covered 78 samples, `diamond`
covered 89 and `crafting table` covered 150. Selection must change the
field color under the text while leaving adjacent space unchanged.

| Run | Theme | Hint | Typed | Selected |
| --- | --- | ---: | ---: | ---: |
| [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931762390) | Light Mode | 4.78 | 5.54 | 6.37 |
| [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931762390) | Perfect Dark | 17.14 | 17.14 | 6.33 |
| [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931766036) | Light Mode | 4.78 | 5.54 | 6.37 |
| [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931766036) | Perfect Dark | 17.14 | 17.14 | 6.33 |
| [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931769549) | Light Mode | 4.78 | 5.54 | 6.37 |
| [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931769549) | Perfect Dark | 17.58 | 17.58 | 10.07 |
| [Fabric 26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931126795) | No theme mod | 4.78 | 5.54 | 6.37 |

The three themed JEI jobs at `f3c70aa78` passed 85, 87 and 87 checks
respectively, including query clearing and the return from Escape.
Each retained 16 captures. The theme ran without JEI at that revision
on [Fabric 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931773146) and [Fabric 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931776358),
with 54 passes and ten captures each. Fabric 26.3 ran JEI with More
Overlays at `3c70c4dc6`, with 64 passes and eleven captures. That case
exercises selection and deselection using SDL and does not check Escape.

## Overlay comparisons

Each comparison aligns the translated 9-by-3 player grid, including the
dirt count and the matching table, as a single rigid image of 34,992
pixels. With highlighting off, the compared grids match exactly. When
active, the [initial 1.21.1 pair](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51922843190) and
[26.1.2 pair](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51922846271) differed at 26,607 and 26,505 pixels.
SIU rounded opacity to the nearest byte. All twelve inspected releases
truncate, making half opacity 127. The corrected jobs at `d1b045bd2`
on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51923461092) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51923464266)
passed all 59 checks each. The [26.1.2 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51924379702)
now matches all 34,992 pixels. The [1.21.1 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51924174465)
retained 56 different pixels, confined to the dirt count. The original
keeps the count white. Legacy vanilla slots start 100 depth units above
the panel. SIU slot models start at the panel, so the overlay must use
the equivalent relative depth to retain that count.

At `1023f65a1` the legacy overlay was placed at the publisher's depth
relative to the slot, preserving the count. Both 1.20.1 ports and 1.21.1
now match all 34,992 pixels with highlighting both on and off. The
highlight rectangle around the browser's query, the desktop chrome and
the full-screen world are outside this comparison.

| Target | Original | SIU | Aligned comparison |
| --- | --- | --- | --- |
| 1.20.1 Forge | [51924717118](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51924717118) | [51924713778](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51924713778) | [51925318544](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925318544) |
| 1.20.1 Fabric | [51924723495](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51924723495) | [51924720350](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51924720350) | [51925324349](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925324349) |
| 1.21.1 NeoForge | [51921131429](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921131429) | [51924726529](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51924726529) | [51925236500](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925236500) |
| 26.1.2 NeoForge | [51921135108](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921135108) | [51923464266](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51923464266) | [51924379702](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51924379702) |

The eight other targets ran at `aaf3a8d6c`, each with 59 passes and ten
captures. These test the browser, default tab persistence, inventory and
chest highlights and item movement. The paired pixel measurements above
for those four targets use their respective packaged builds.

| Target | Packaged interaction run |
| --- | --- |
| 1.21.1 Fabric | [51925760751](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925760751) |
| 1.21.11 NeoForge | [51925764448](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925764448) |
| 1.21.11 Fabric | [51925767867](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925767867) |
| 26.1.2 Fabric | [51925771604](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925771604) |
| 26.2 NeoForge | [51925775087](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925775087) |
| 26.2 Fabric | [51925778947](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925778947) |
| 26.3 NeoForge | [51925782541](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925782541) |
| 26.3 Fabric | [51925785884](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925785884) |

The following additional comparisons also matched all 34,992 sampled
pixels on both frames, including both 1,024-pixel item regions.

| Target | Original | SIU | Aligned comparison |
| --- | --- | --- | --- |
| 1.21.1 Fabric | [51927591626](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927591626) | [51925760751](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925760751) | [51928338603](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928338603) |
| 1.21.11 NeoForge | [51927595154](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927595154) | [51925764448](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925764448) | [51928335192](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928335192) |
| 26.2 NeoForge | [51927605844](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927605844) | [51925775087](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925775087) | [51928485399](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928485399) |

More Overlays 1.24.4 on Fabric filters alternating calls to
`EditBox.onClick`. This prevents a two-press toggle in the original
[1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927598576), [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927602320),
[26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927609128) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927616210)
references. The [26.3 NeoForge fixture](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51927612600)
had a separate issue. It sent GLFW button zero after Minecraft changed
to SDL. The shared [JEI input helper](../../functional-tests/atm-reference/java/org/siu/reference/NativeJei.java)
now uses Minecraft's left-button constant.

On the affected Fabric originals the reference requires the unchanged
mode and the publisher's pending initial click timestamp after two
presses. It then logs each additional press until the two accepted
presses have toggled highlighting. No action writes the publisher's
mode. SIU still has to toggle after two presses, as does NeoForge.
The in-game logs at `059240aa0` show the third press enables the
Fabric overlay and the fourth press of the next sequence disables it.
The [NeoForge 26.3 reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929102796) uses two clicks in both directions.

The comparison below measures the reached state, independently of the
click count. In each pair the yellow border surrounds only the active
search field. The separated inventory darkens the dirt and empty slots,
leaves the crafting table bright and restores the grid after switching
off. Both states match all 34,992 aligned pixels for these pairs.

| Target | Original | SIU | Aligned comparison |
| --- | --- | --- | --- |
| 1.21.11 Fabric | [51929092093](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929092093) | [51925767867](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925767867) | [51929866647](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929866647) |
| 26.1.2 Fabric | [51929095731](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929095731) | [51925771604](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925771604) | [51929624162](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929624162) |
| 26.2 Fabric | [51929099152](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929099152) | [51925778947](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925778947) | [51929620664](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929620664) |
| 26.3 NeoForge | [51929102796](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929102796) | [51925782541](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925782541) | [51929617255](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929617255) |
| 26.3 Fabric | [51929106161](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929106161) | [51925785884](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925785884) | [51929613862](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929613862) |

## Controller focus

[The first 26.3 compatibility job](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921819419) stopped
at the Sophisticated Storage chest. Both the controller and its harness
treated every new window as `OTHER`. Core already classifies storage and
crafting separately. [RadialWorkspace](../../controlify/common/src/main/java/com/salts_inventory_update/controlify/model/RadialWorkspace.java) now
selects the most recently added window outside the permanent inventory
and crafting pair. If no new window appeared, it can honor a requested
existing one or return to inventory. The probes require the intended role
and actual selection, including when a permanent window is also present.

The [model test](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51923297105) passed. At `262d1e9f7`, the
[26.3 NeoForge baseline](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51923303813) logged 2,421 records,
including chest and crafting selection. The [compatibility runs](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51923300644)
recorded 502 with JEI and 509 with REI. Both selected the Sophisticated
chest, barrel and limited barrel. Both subsequently hit virtual recipe
cells through the controller and retained inventory contents.
The [1.21.1 NeoForge feature parity run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51923457937)
at `d1b045bd2` logged 217 records. These totals include observations.

## Scope limits

Additional scenarios distinguish recipe transfer from simple browsing.
The [Energized Power](energized.md) profiles cover multi-pattern transfers,
[Theurgy](theurgy.md) exercises drag targets, and the [pack profiles](pack-checks.md)
include text input with equipment shortcuts. These are separate exercises
with their own revisions and coverage limits.


## Inactive inventory slots

With oωo's real slot extension disabling menu slot 9, the [26.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52271765048) kept the slot well blank and ignored the click. The [old desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52271758737) still drew and picked up three dirt. Core now checks Minecraft's own `Slot.isActive()` when drawing contents, resolving a window hit or targeting the detached hotbar. It leaves the ordered slot list and backgrounds alone. There is no dependency on oωo in Core.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.21.1 | NeoForge | [52274762814](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52274762814) | [52274757357](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52274757357) | [52275723736](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52275723736) |
| 1.20.1 | Fabric | [52273195679](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52273195679) | [52273190493](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52273190493) | [52275728821](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52275728821) |
| 1.21.1 | Fabric | [52273207350](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52273207350) | [52273201506](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52273201506) | [52275734090](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52275734090) |
| 1.21.11 | Fabric | [52273217706](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52273217706) | [52273212565](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52273212565) | [52275739391](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52275739391) |
| 26.1.2 | Fabric | [52273228644](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52273228644) | [52273223270](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52273223270) | [52275744441](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52275744441) |
| 26.2 | Fabric | [52273239923](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52273239923) | [52273234228](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52273234228) | [52275749746](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52275749746) |

The Fabric originals and desktops use `0b517a2e9`. The NeoForge pair at `e73554f5c` adds the ATM10 library (9215303). Each SIU run passed 70 checks and saved 12 frames. The paired reviews at `899315571` check all 34,992 grid pixels. At screen center the original hover is in the first row and the detached hover is in the second. The raw comparison (e.g. [52275037914](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52275037914)) reported 2,048 changed pixels. The bounds in [52275274558](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52275274558) identified two complete 32 × 32 interiors. Both interiors match exactly by hover state and all other pixels, including the inactive first slot and adjacent crafting table, match in place after translation. The check rejects a missing highlight on either side. Restoring activity brings back the original stack, search contrast and pickup.

Controls without the library passed 66 checks each on Forge [52273262183](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52273262183), ATM10 NeoForge [52273250938](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52273250938), ATM11 NeoForge [52273256539](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52273256539) and 26.3 Fabric [52273245166](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52273245166). These are focused overlays profiles. For actual library consumers see [Cosmetic Armor](cosmetic-armor.md) and [Deeper and Darker settings](configuration.md).

## Bookmark and sort controls across JEI releases

The installed Forge assembler test exposed an API split within 1.20.1. On JEI 15.20.0.127 the bookmark overlay has a list but lacks the newer getter. SIU previously dropped the browser connection, leaving recipe favorites and sorting unavailable. `JeiBrowserState` now binds the mounted overlay's list, two-argument recipe factory and enabled sort stages for that release. Newer releases retain their transfer service and stage API. The old release has no ingredient cycling shortcut. `JeiIngredientOptions` only binds the pin UI when the shortcut exists.

These packaged `jeitabs` runs at `286651b93` check an actual crafting-table lookup, Recent, the save and remove controls, both native sort settings and restoration of their original values. The enabled releases also check ingredient option selection and cancellation. Compare `desktop-saved-recipe` on Forge, both ATM versions and 26.3 Fabric. The green ribbon has a single Remove from favorites tooltip. The crafting grid, browser controls and detached inventory remain separate.

| Minecraft | Forge or NeoForge | Fabric |
| --- | --- | --- |
| 1.20.1 | [52379099275](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52379099275) | [52379105322](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52379105322) |
| 1.21.1 | [52379111436](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52379111436) | [52379118048](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52379118048) |
| 1.21.11 | [52379123939](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52379123939) | [52379129854](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52379129854) |
| 26.1.2 | [52379135492](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52379135492) | [52379141038](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52379141038) |
| 26.2 | [52379151274](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52379151274) | [52379157648](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52379157648) |
| 26.3 | [52379163642](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52379163642) | [52379171173](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52379171173) |

For the older API the original fixture [52379093477](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52379093477) skipped history by entering the recipe display directly. At `90ef37066`, [52380990236](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52380990236) used the same navigation method as a player lookup on installed Forge 47.4.0 with JEI 15.20.0.127. It passed 55 checks with nine captures. The bookmark sits beside the iron-block recipe and the button for the real assembler transfer still targets that machine. The [ATM10 release](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52381016889) retained the assembler behavior. These are in-session checks. They do not establish persistence after restarting the client.
