# Aged 1.20.1 fix status

Updated 2026-11-13 on `aged-1.20.1-fixes`. Scope: Aged 3.1.2, Minecraft 1.20.1 Fabric,
with SIU Core and Compatibility. Earlier PDF registers predate these latest fixes.

The [cross-version port matrix](aged-port-matrix.md) records the December 20
builds, applicable integrations and focused verification separately.

## Remaining

- **A07: recipe-book craftable filtering, deferred.** The moved book invokes Aged's
  configured native EMI action. Its effect still needs to update SIU's visible
  craftable/all filter. Placement and invocation do not resolve that separate bridge.

## Completed

- A01: LibZ Inventory, Skills, Jobs and Party pages inside Character, plus NutritionZ.
- A02: mining debris feedback.
- A04: native 1.20.1 effect-panel backgrounds.
- A05: maximized inventory-tab return and the two-E reopening failure.
- A06: inventory shortcut suppression while editing native EMI, JEI and REI search.
- A08: BackSlot Character cells and detached HUD interactions; native offhand layout.
- A09: item use continuing after release.
- A10: the reproduced stale-inventory failure caused by detached recipe-book
  initialization changing the client's active menu. See the evidence below.

A03 / H failing to open EMI was withdrawn by the user, not treated as a bug to fix.

## A05 reproduction and verification

Before the fix, opening native Skills from maximized Inventory replaced the visible
screen while the saved native view retained only the original Inventory identity.
Closing Skills left that saved view stale. The first E removed the retained Inventory
entry, and the second E reopened it. This exact sequence was reproduced in game.

Core now follows explicitly registered native page families while retaining the
original menu and input context. Compatibility registers the LibZ inventory pages
and NutritionZ. A different container menu cannot inherit the original context.
Close, E, Escape and the top Return button restore the saved desktop once, including
its window identities and positions. Native navigation outside a maximized SIU view
retains its ordinary behavior.

Validation: 106 focused gameplay assertions across Aged, ordinary native/embedded
controls, and an optional-mod-absent setup; nine focused unit tests. Checks include
repeated Skills/Jobs/Party return routes, a new native Inventory from the bag tab,
nested skill details, carried stacks and crafting inputs checked on the integrated
server, Party/EMI search focus, Nutrition back, and hold-E close-all.

Core and Compatibility Fabric jars were rebuilt; their Forge sources compile.
Gameplay verification was on Fabric 1.20.1 with an integrated server. This was not a
complete functional suite or Forge gameplay validation. Evidence and artifact
hashes are recorded under `output/aged-native-return/summary.json`.

## A10 live capture and fix

The first live captures showed a stale client CraftingMenu while the integrated
server used InventoryMenu. The 0.2.0 diagnostics helper then captured the exact
transition: the crafting window's recipe-book click changed containerMenu from
InventoryMenu 0 to detached CraftingMenu 11. Minecraft 1.20.1's vanilla book
initializer assigns that field. The host had not restored it after initializing
or repositioning a detached book. Maximizing afterward saved that leaked menu as
the previous owner; hold-close returned to it after closing the actual session.
Subsequent vanilla inventory packets reached the client but skipped ordinary
storage slots because the active menu ID was wrong. Hotbar/revision updates could
still arrive, explaining why the screen looked partly functional.

RecipeBookMenuScope now restores the exact prior menu in a finally block around
the host's book initialization. It preserves legitimate native/legacy ownership,
including nested calls and optional initialization failures. It does not force
inventory refreshes, change item animation, or disable EMI.

The old production jar reproduced the leaked owner and ignored server update in
a disposable Aged world. The fixed jar passed 15 focused gameplay assertions for
crafting initialization/repositioning, furnace/smoker/blast-furnace book ownership,
server slot agreement, native EMI navigation, and maximized hold-close cleanup.
Three unit tests passed; the shared 1.20.1 Forge source also compiled. This is
Fabric 1.20.1 gameplay evidence, not a complete suite or validation of newer targets.

Live evidence is preserved under `output/aged-live-diagnostics/2026-11-13/`.
Before/after results, causal events, build log and the fixed Fabric Core jar are
under `output/aged-recipe-book-fix/`. The running user instance was not modified.
