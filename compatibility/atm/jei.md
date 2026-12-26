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

Additional scenarios distinguish recipe transfer from simple browsing.
The [Energized Power](energized.md) profiles cover multi-pattern transfers,
[Theurgy](theurgy.md) exercises drag targets, and the [pack profiles](pack-checks.md)
include text input with equipment shortcuts. These are separate exercises
with their own revisions and coverage limits.

