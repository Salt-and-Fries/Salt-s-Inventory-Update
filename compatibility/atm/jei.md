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
apply to their four listed targets only.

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

