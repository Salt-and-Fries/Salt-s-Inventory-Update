# ATM compatibility worklist

Start with the [window design guide](../../docs/markdown/compatibility-window-design-guide.md)
and [window design philosophy](../../docs/markdown/siu-window-design-philosophy.md).
Use the matching production Core and Compatibility JARs. A mod remains responsible
for its inventory and actions, even when its screen moves to the SIU desktop.

## Baseline

| Pack | Release | Minecraft | NeoForge |
| --- | --- | --- | --- |
| ATM10 | [8.8](https://www.curseforge.com/minecraft/modpacks/all-the-mods-10/files/10433859) | 1.21.1 | 21.1.268 |
| ATM11 | [1.0.0](https://www.curseforge.com/minecraft/modpacks/all-the-mods-11/files/10472650) | 26.1.2 | 26.1.2.130 |

The 22 December 2026 inventory is frozen at source revision `a874d400`.
[Projects](projects.csv) covers 563 manifest projects and 27 additional embedded
modules. [Targets](targets.csv) records 3,320 mod and 72 embedded combinations.
The upstream link identifies an example build. Use the pack manifest and overrides
for the actual installed version. A separate port may use a different UI. A bundled
module is identified by its carrier when no independent release was found.

| Initial assessment | Work to do |
| --- | --- |
| Port | Supply the missing version and loader implementation. |
| Surface | Review a specific control or layout outside the named implementation. |
| Input | Check player and creative inventories, keybinds, buttons, gestures and sidebar ownership. |
| Design | Trace opening data, slot ownership, states and controls. Reuse native interfaces where possible. |
| Addon | Start with the parent host. Verify the extension's additional actions and panels. |
| Hold | Establish a matching parent or alternate port before attempting an installation. |
| Host | Check Core's structural fallback with the real menu. |
| Native | Preserve original readers, pickers, overlays or settings and check focus and return. |
| Shared | Check through an affected consumer, including tooltips, creative content and JEI recipes. |
| Present | Verify the existing route against the installed binaries. |
| Inspect or None | Resolve uncertain ownership or confirm there is no reachable UI. |

The first five groups are the original 188 projects and 836 queued pairs.
Twelve dependency holds remain separate. Keep the audit classification when
correcting an assumption so the original scope stays traceable.

## Recording work

The [verification log](verification.md) records the exact revisions, inputs,
results and unresolved observations for each milestone. Keep the two packs
separate from targeted fixtures with optional settings enabled.

Join [progress](progress.csv) to targets by project, Minecraft and loader.
An absent row is open. Record a source path and a concrete explanation per row.
Use `implemented` when a route exists but still needs acceptance. Use `verified`
only with recorded gameplay evidence for the target and a review of the relevant
visual states. Use `unavailable` only with upstream evidence. A build or source
reference cannot establish gameplay success. A blocked dependency stays open
until it is resolved or its absence is established.

For each distinct layout record native and hosted captures, opening route,
active controls and states, real versus virtual slots, interaction and lifecycle
results, exact upstream files and tested SIU commit. Check working slots, full
gauges, reachable tabs, scrolling, tooltips, overlapping windows, scale, resizing,
close and reopen, and server authority where relevant. Capture performance with
the same world, resolution and settings with and without SIU. Follow the
[hosted testing policy](../../qa/README.md) for all execution.

## Initial findings

- Mouse Tweaks is integrated by Core through its optional mixin plugin.
  Keep its original input rows to verify that the pack versions activate the
  bridge and that sorting, dragging and wheel events are applied once.
- Powah 8 and 9 appeared after the previous release audit. Verify all eleven
  layouts and the alternate Ender Gate opening on their NeoForge targets.
- Check AE2 patch activation before diagnosing addons. Expanded AE and
  ExtendedAE are separate projects. Preserve the distinction between Aether
  and Aether II, and between Zenith and Apotheosis.
- The existing Modern Industrialization filter excludes FTB widgets on machines.
  The FTB sidebar needs a single owner on Inventory. On 1.20.1 use the legacy
  grouped definitions. Newer releases supply separate button definitions.
