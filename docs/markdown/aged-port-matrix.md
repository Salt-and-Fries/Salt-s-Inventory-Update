# SIU Aged fixes across supported versions

Local build from `aged-1.20.1-fixes`, 2026-12-20. The version numbers remain
Core 0.1.6 and Compatibility 0.1.3. Pick the two jars in the folder matching your
game version and loader. Replace any previous copies of those two mods. The
separate diagnostics helper and the gameplay test tools are excluded.

## Where the changes apply

| Minecraft | Loaders built | Native recipe search | LibZ pages, NutritionZ and BackSlot |
| --- | --- | --- | --- |
| 1.20.1 | Fabric and Forge | EMI, JEI, REI | Fabric |
| 1.21.1 | Fabric and NeoForge | EMI, JEI, REI | Fabric |
| 1.21.11 | Fabric and NeoForge | JEI, REI | No matching optional releases |
| 26.1.2 | Fabric and NeoForge | JEI, REI | No matching optional releases |
| 26.2 | Fabric and NeoForge | JEI, REI | No matching optional releases |
| 26.3 | Fabric and NeoForge | JEI, REI | Both loaders |

- **All targets** release SIU-initiated item use when the player lets go, even
  over a control. A focused recipe search in a maximized container keeps the
  inventory key for text entry. Core also resolves extra HUD equipment cells
  against the live player inventory.
- **1.20.1 and 1.21.1** use the matching mining particles and effect-panel
  artwork. Detached recipe books restore the exact previous menu after
  initialization, including failure and nested calls. Later versions already
  use their native breaking effects and panel sprites. Their vanilla book
  initializers leave the active menu in place.
- **With the matching optional mods** Character hosts Skills, Jobs, Party and
  Nutrition. Connected equipment windows close when leaving the inventory page.
  The bow and sword slots sit beside offhand, with the recipe book moved aside.
  The same equipment is accessible on the detached HUD. Maximized inventory
  pages share the desktop return action.

## Focused verification

All 12 Core and 12 Compatibility builds passed assembly. Source feature parity
and source module boundaries passed. The 42 unit tests cover native search focus
(18), page navigation (9), HUD layout (8), recipe-book ownership (6) and the
legacy effect background (1). The version-specific tests use the Fabric test
tasks, with HUD layout covered by the common test task.

Disposable integrated clients exercised the following combinations.

| Minecraft and loader | Gameplay checks |
| --- | --- |
| 1.21.1 Fabric | Character tabs, expanding LevelZ attributes, Nutrition, server-confirmed equipment transfers and one-press return from maximized Skills, Jobs and Party |
| 26.3 Fabric | Same checks, including the portrait placement and player-menu routing corrections at GUI scale 2 |
| 26.3 NeoForge | Character tabs, expanding LevelZ attributes, Nutrition and server-confirmed equipment transfers on NeoForge 26.3.0.119 |

The equipment checks used a bow and an iron sword. LevelZ's default progression
requires Archery 5 and Melee 8 for those items. The tests granted the skills in
the disposable worlds and checked the server's slot and cursor state.
The Fabric return checks invoked the maximize action, the native tabs and the
inventory key handler, then checked both original window identities.

Gameplay coverage was limited to these paths. The remaining loader combinations
were built without a new gameplay run. The earlier 1.20.1 Fabric investigation
is recorded in `docs/markdown/aged-1.20.1-fix-status.md` in the repository.
Synchronizing the moved book's craftable-only filter with EMI (A07) remains
deferred. No release was published.
