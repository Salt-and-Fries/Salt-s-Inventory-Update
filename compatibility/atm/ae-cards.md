# Wireless terminal cards and JEI

## Editing positions

Open the linked basic wireless terminal, then use the buttons supplied by
the installed cards. The configuration identifies inventory positions, so
its numbered grid remains in the card window. Moving a stack is a separate
operation in the real inventory. The comparisons in the
[original capture notes](../../functional-tests/atm-reference/README.md#wireless-card-editors)
show how the rails, armor silhouettes, two bulk buttons and picker fit.

Forge 1.20.1 ships Insert and Export Card 1.3.0. The 18 numbered filters
are fixed. The original [52064797455](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064797455) at `c2f62eaa8` reached Back after
checking the last filter and the wrap to zero on the server. A later,
unrelated Omni Cell failed to open. The SIU run [52063560237](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063560237) at
`9806d8b2e` completed 982 checks and 153 captures. Compare
`ae2-card-export-limit` and `ae2-card-export-wrap`. The second position
cycles independently while the other eight keep filter one.

## A capacity change must preserve choices

On NeoForge 1.21.1 (card 1.9.1) and 26.1.2 (2.3.1) players can add
three capacity cards for 27, 36 and 45 filters. The unmodified
1.21.1 client [52061628664](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061628664) and 26.1.2 client [52060370627](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060370627) display eight
selected positions after installing the first card. Both servers reported
27 active filters and two spare cards but **no selected positions**.
These are failed references, useful for the artwork and the discrepancy.

The publisher edited a component copy while its socket callback wrote
back an earlier card. The optional host mixin gives filter and position
edits the installed stack used by that callback. Validation and the
actual write still belong to the addon. During a resize SIU cancels
the active press and drops only filter indices above the new limit.
The editor follows its wireless parent for item locking, keeping the
terminal out of transfer destinations throughout the interaction.

The 1.21.1 trace in [52063136927](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063136927) also caught a missed third shift-click.
An update to the locked terminal advanced the player menu from revision
396 to 397 between dispatch and receipt. The server can now compare
against a recent published player snapshot for a single cross-menu
shift-click. Slot identities, editable stacks, source count and type
must match. Both cursors must be empty and a separate locked item's
metadata must have changed. The other menu still needs its own valid
revision. Missing or expired history triggers the normal rejection path.

The six hosted snapshot suites passed at `5b26e0ba7` on 1.20.1
([52065296136](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065296136)), 1.21.1 ([52065293224](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065293224)), 1.21.11 ([52065290521](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065290521)),
26.1.2 ([52065287789](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065287789)), 26.2 ([52065284847](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065284847)) and 26.3 ([52065281381](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065281381)).
The original 26.x test setup used an item whose default components
were unbound before world creation. The fixture now uses its initialized
oak log stack with the same count-change and stale-state assertions.

| Pack runtime | SIU at `c2f62eaa8` | Checks | Captures |
| --- | --- | ---: | ---: |
| 1.21.1 | [52064767206](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064767206) | 1,284 | 191 |
| 26.1.2 | [52064770221](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064770221) | 1,022 | 153 |

Counts cover the entire `aeaddons` profile. It uses the installed
accessory panel, assigns and clears a choice, installs three cards,
assigns filter 45 to hotbar position three, removes one upgrade,
returns to the parent and reopens the editor. Only position three
should clear. Compare `ae2-card-export-one`, `last`, `shrink` and
`reopen`. The added rows separate the selection map from the inventory
and preserve the left accessory and right socket controls.

## JEI transfers on 1.21.1

The browser now draws the transfer handler's tooltip and preview at the
recipe button. The missing, partial and pattern hover captures in
[52064767206](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064767206) show the practical difference. With no diamonds the handler
marks every input and leaves the grid empty. For a compass it marks
the missing redstone and transfers four ingots. Clearing the grid
returns those ingots. A fully supplied iron block fills all nine wells.
Pattern encoding uses its own tooltip and leaves the preview untinted.
The checks compare actual handler output, browser hit ownership, tab
clearance, server balances and the cursor. The [FTB recipe pages](ftb-sidebar.md)
exercise the view-only categories separately.

These are isolated addon runs. They do not measure performance under
pack load or simultaneous multiplayer latency.

## Reopening the original after resizing

In [52065835297](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065835297) and [52065838127](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065838127) at `c010ed57f` the original
clients now record every selection discrepancy before failing together
after reopen. Each of the three increases left the original server
with an empty selection. The later direct edit restored it until
removing a card erased it again. Both reopened originals show nine
red crosses. The corresponding SIU frames preserve the eight valid
green choices, clear the former 45 and leave one spare upgrade.
The Forge desktop also passed at `c2f62eaa8` in [52064794819](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064794819).

## Crossing the Curios page boundary

At `2aba52e02`, the 1.21.1 desktop [52066702166](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066702166) recorded
1,313 checks and 198 frames. The 26.1.2 desktop [52066708124](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066708124) recorded
1,051 checks and 160 frames. In both, a temporary server modifier grows
the Pattern Encoder group from one to 49 positions. Compare
`ae2-card-export-pages` (six columns by eight rows) with
`ae2-card-export-page-select` (one green selection on the second page).
The two 11-unit arrow targets extend two units past the single column.
Only their actual overhang belongs to the window. The test clicks the
outer edge of Back, returns to page two and removes the modifier there.
The restored panel shows its original slot. Both selecting and clearing
position 49 are checked against the server.

The original runs [52066705167](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066705167) and [52066711002](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066711002) reached the same pages,
then failed on the separate capacity persistence problem described above.
The additional positions exercise the real panel and its server inventory
under an expanded slot configuration. This is a stress case, not the
default number of equipment slots.

## Large Crafting Tree

The `aetree` fixture encodes 18 processing patterns across two providers.
It uses a synthetic recipe graph with nine branches, eight intermediate
products and nine raw ingots. This isolates the planner from the recipe
sets installed by either pack. The original one-pattern request remains
in `aeaddons`. In both fixtures, the order stays on the same live
confirmation, Settings contains three controls, Back returns to the
confirmation and all 17 ingots remain in storage.

| Release | Original | SIU |
| --- | --- | --- |
| Forge 1.20.1 | [52070422798](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52070422798) | [52069711432](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52069711432) |
| NeoForge 1.21.1 | [52070419729](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52070419729) | [52069704900](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52069704900) |

At `0489b0794`, both SIU runs passed 34 checks with 12 captures.
The first two original runs [52069715049](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52069715049) and [52069708343](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52069708343) recorded the
requested scale 3, which the report reader still treated as a scale-2
frame. Only `aetree`'s `ae2-tree-scale-3` now requires scale 3. Both
originals passed at `1d5fe4507`. After wheel zoom and scaling to 3,
the same four levels of item nodes, counts and connectors fit in each
client. The rightmost chestplate and its ingot remain clear of the window
controls. Returning to scale 2 leaves the controls interactive. These
checks cover planning and navigation. There is no CPU or production
machine in the fixture.
