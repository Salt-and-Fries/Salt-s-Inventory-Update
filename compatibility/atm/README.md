# ATM compatibility worklist

Start with the [window design guide](../../docs/markdown/compatibility-window-design-guide.md)
and [window design philosophy](../../docs/markdown/siu-window-design-philosophy.md).
Use the matching production Core and Compatibility JARs. A mod remains responsible
for its inventory and actions, even when its screen moves to the SIU desktop.

See the [coverage report](coverage.md) for outcomes, pack runs and limitations. The [installation guide](installation.md) includes tested downloads, matching JAR names, multiplayer setup and first use.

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

See [runtime menus and publisher files](route-evidence.md) for the pack
registries, static release inventory, inspection failures and evidence limits.

## Recording work

The [verification log](verification.md) records the exact revisions, inputs,
results and unresolved observations for each milestone. Keep the two packs
separate from targeted fixtures with optional settings enabled. See the
[pack checks](pack-checks.md) for combined interactions, paired measurements
and original-client limitations.

Include the [additional ports](ports.csv) alongside the frozen targets. These
entries expand the worklist without changing the original audit counts. Join
[progress](progress.csv) to both tables by project, Minecraft and loader.
An absent row is open. Record a source path and a concrete explanation per row.
Use `implemented` when a route exists but still needs acceptance. Use `verified`
only with recorded gameplay evidence for the target and a review of the relevant
visual states. Reserve `no-surface` for [individually reviewed passive releases](passive.md)
with a matching archive, an identified owner for any apparent UI references and
no reachable UI of their own. Count these separately from gameplay passes.
Use `unavailable` only with upstream evidence. A build or source
reference cannot establish gameplay success.

When recording new verified or passive results, include the [run metadata](evidence.csv)
from GitHub Actions. Record the ID, attempt, complete head SHA, creation time,
suite, profile and conclusion. For a paired review include the original and
desktop source runs too. The [ledger checks](../../qa/test_atm_ledger.py)
resolve the stored run IDs offline on GitHub Actions. They verify the index
structure. Check the live workflow, job, tested revision and captures before
adding the record. A blocked dependency stays open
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
- [FTB sidebar](ftb-sidebar.md) belongs to the player inventory. FTB claims
  its global group before detached machines measure their widgets. The
  Modern Industrialization profiles exercise this with real sidebar providers.

## Dependency holds and additional releases

[Create Fly](https://modrinth.com/mod/create-fly/versions) has four Fabric
releases missing from the baseline lookup. All four declare the mod ID
`create` and contain menu and screen classes. Their hashes and upstream
versions are in [ports](ports.csv). [Create Fly verification](create-fly.md) covers
opening data, artwork, input and remaining interactions. The two later betas
provide no evidence for NeoForge.

The following combinations resolve four Fabric holds at the dependency level.
The requirements below come from the distributed `fabric.mod.json` files.
Enchantment Industry pins an exact Dragons Plus build. Using the newest
Dragons Plus in the same instance would prevent loading.

| Fabric | Create Fly | Dragons Plus by itself | Enchantment Industry | Dragons Plus required with it |
| --- | --- | --- | --- | --- |
| 1.21.11 | 6.0.9-5 | [1.11.8](https://www.curseforge.com/minecraft/mc-mods/create-dragons-plus/files/8799614) | [2.5.2-c](https://www.curseforge.com/minecraft/mc-mods/create-enchantment-industry/files/8704840) | [1.11.4-p2](https://www.curseforge.com/minecraft/mc-mods/create-dragons-plus/files/8580405) |
| 26.1.2 | 6.0.9-4 | [1.11.8](https://www.curseforge.com/minecraft/mc-mods/create-dragons-plus/files/8799605) | [2.5.2-c](https://www.curseforge.com/minecraft/mc-mods/create-enchantment-industry/files/8704836) | [1.11.4-p1](https://www.curseforge.com/minecraft/mc-mods/create-dragons-plus/files/8673541) |

The [26.2 Construction Sticks bridge](https://modrinth.com/mod/refined-construction-sticks/version/Dd8NQQWv)
has a permissive Minecraft range. Its storage handler, events and preview code
reference Refined Storage classes. As of 22 December 2026 the
[maintainer's versions](https://refinedmods.com/refined-storage/need-help.html),
[Modrinth](https://modrinth.com/mod/refined-storage/versions) and
[CurseForge](https://www.curseforge.com/minecraft/mc-mods/refined-storage/files/all)
do not list a Refined Storage 26.2 release. Recheck when a parent appears.
Standalone Construction Sticks stays in scope.

