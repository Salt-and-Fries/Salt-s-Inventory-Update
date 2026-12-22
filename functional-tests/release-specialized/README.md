# Focused release qualification

## Reader tests and archived runs

The hosted unit job uses reviewed records in `fixtures/`. The full-phase
manifest retains its original checksum. The five phase entries preserve the
launcher declarations and input deltas. Checks compare each case against the
plan, bind its derived launcher to the reviewed manifest and verify the input
digest and archive path. Powah sidecars retain their sealing references, subjects and
candidate source trees. Accessories records retain the three exact feature
records, historical catalogue, staged and loaded publisher identifiers, loader
lines, native control and the remaining target/case keys. Machine-specific
paths are reduced to basenames. The tests resolve pinned publisher JARs
from Modrinth and check their bytes and declared classes. The shared input
cache under `build/qa-test-inputs` also holds pinned Netty JARs from Maven
Central for the latency fixture. Cached bytes are verified on each read.

These portable checks do not certify omitted files or replay gameplay.
The release helper requires the historical inputs for its archive readers.
Individual profiles can request the same verification with `--archive`.
Restore the original campaign paths, files, and distribution on the hosted
runner first. The full-phase reader also requires the exact recorded QA
source tree, including line endings, the two reviewed source changes, and
the fourteen later tools listed in the history manifest. Restoring just the
`build/` and `output/` directories in a newer checkout fails that check.
Missing files or mismatched digests abort verification.

```sh
python functional-tests/release-specialized/test_full_phase_history.py --archive
python functional-tests/release-specialized/test_focused_archive_selection.py --archive
python functional-tests/release-specialized/test_accessories_current_pin_evidence.py --archive
python functional-tests/release-specialized/test_ae2_legacy_publisher_variant.py --archive
python functional-tests/release-specialized/test_minecells_contract.py --archive
python functional-tests/release-archive/test_atlas_observer_versions.py --archive
python functional-tests/release-archive/test_techreborn_fixture_selection.py --archive
python functional-tests/blocked-setup-recovery/test_partitions.py --archive-root "$ARCHIVE_ROOT"
```

## CPU coverage

CPU coverage is reconciled separately with
`python tools/reconcile-ae2-cpu-release-evidence.py --generation build14`.
Its `--plan-only` mode lists seven aliases and eight required executions.
Six primary target runs and the separate legacy Fabric 15.4.11 replay retain
both genuine submitted-job/control/cancellation cycles; modern Suspend/Resume
and vintage absence retain their original contracts. The 1.21.1 NeoForge
Crafting Status workflow separately needs ten assertions and ten retained
states, nine actual CPU IDs, ordinary terminal/status entry, real wheel and
pointer selection, moved input, reopening and typed inventory/cursor ledgers.
An idle selector does not qualify active jobs. The lifecycle class identity
comes from the archived native-typed QA source and executed binary, while
the selector additionally retains actual runtime class names and sessions.
Both old Fabric publisher pins need independent results. Twelve offline
corruption checks validate these report rules; they do not close any native
coverage row before all actual runs pass.

The historical 1.20.1 Fabric AE2 records include both 15.4.11 and 15.4.12.
Six aliases require separate evidence for the older pin: Spatial Anchor,
Energy Level Emitter, Pattern Access Terminal, Network Status, Quantum Bridge
and Crafting CPU. `run_ae2_legacy_variant.py --family settings|pattern|network|quantum`
selects the existing, audited 15.4.11 cohort through an explicit manifest;
it retains the corresponding original feature driver, observer and assertions.
The separate `run_ae2_cpu_controls_legacy_variant.py` retains both genuine job
and cancellation cycles and the scheduling controls, selecting the unmodified
15.4.11 binary in a private fixture after ordinary dependency preparation.
The receipt preserves the original and derived manifests. Neither helper
patches the publisher jar or equates its behavior with a different release.

The five additional executions are separate from the original 174-job plan.
Prepared command lines and eight offline pin-selection guards do not establish
native acceptance. Report aggregation preserves each original execution,
acceptance reference and assertion count, and rejects duplicated or mismatched
evidence. Both exact publisher hashes must be covered before a row closes.

These excluded QA drivers fill named interaction gaps in the release backlog.
They complement the publisher discovery and complete functional campaigns. A
prepared scenario, successful Java compilation or offline oracle test is **not
a Minecraft gameplay pass**.

## Narrow final Core and Tom geometry checks

The ordinary complete Tom profile has a separately measured layout derivation
for the approved native-style emitter controls. It preserves every original
case, argument, server predicate and single-click action, changes only ten
reviewed geometry expressions, and adds four checks for the additional native
button labels. Reversing those changes must restore the canonical Java bytes.
The complete-suite adapter uses that wrapper only for integration-only Tom
profiles; the other native QA inputs remain unchanged. The
[derivation receipt](../../output/release-readiness/toms-native-layout-derivation-137-01/acceptance.json)
preserves the failed original geometry check and the successful narrow replay.
It does not assign the rest of the complete-suite acceptance.

`run_core_enchanting_book.py` adds focused checks for the actual 1.21.11 native
book resource and rendered model before and after the existing resource reload
on Fabric and NeoForge. The derived observer retains every original ordinary
Core step; the added resource-byte and framebuffer checks cannot replace those
menu interactions. Both real executions are required after the normal final
Core build, alongside all twelve original detailed-render smokes. Seven offline
guards and eight independently compiled delta-inspector tests validate those
prepared checks and their strict scope; the native book workflows are still
pending. See the [combined preparation](../../output/release-readiness/core-final-corrections-preparation-140-01/manifest.json)
and [retention policy](../../docs/release/PUBLISHER_EVIDENCE_RETENTION.md).

## Retained ship cargo/page workflow

`run_smallships_paging.py` replays the existing six assertions from
`all-target-rollout/focused-smallships-paging.py` on the four exact Small Ships
targets. It checks real Galleon cargo deposit, next/previous page replacement,
the shared held cursor during paging and exact recovery. The original driver
and its assertions remain unchanged. The 1.21.1 derivation changes only two
public summon/teleport ground-height prerequisites from 65 to -60, matching
that native world's flat ground. Observer requests/responses and existing
server snapshot files are archived without adding input retries; stale files
are explicitly distinguished from fresh `snapshot-server` observations.
The executed derived checker and the untouched original assertion journal
are retained separately in the scoped evidence archive.

The [four publisher plans](../../output/release-readiness/smallships-paging-preparation-150-01/plan.json)
and source/derivation checks are preparation only. The separate
`final-smallships-paging-01` queue waits until the existing final installation
campaign actually passes, then runs against the final jars and seals each
actual result. It does not modify the original 174-job plan or qualify an
unexecuted run. Its one-Galleon scope remains separate from the original
Brigg/Galley three-cell tagged-transfer cases, sailing and combat.

Current accepted results are listed in
[the release dashboard](../../output/release-readiness/report.md). The
[coverage backlog](../../output/release-readiness/coverage-backlog.csv) retains
opening-only cases until their actual feature acceptance is reconciled.

## Execution and evidence

Use the target's original publisher jars and the current normal production Core
and Compatibility jars. Native schema, dependencies and availability vary by
target; the runners select an exact preserved fixture rather than guessing that
an integration exists everywhere.

```powershell
python functional-tests/release-specialized/run_smitherz.py --run unique-run-id --target 1.20.1/fabric --plan-only
python functional-tests/release-specialized/run_smitherz.py --run unique-run-id --target 1.20.1/fabric
```

Do not execute the second command while another Minecraft or Gradle campaign is
running. All such campaigns serialize on
`build/project-everything-regression/runtime.lock`. Run IDs are immutable;
choose a new ID for a follow-up and preserve earlier failures.

The native tail's current plan and serial coordinator are
`build/release-readiness/focused-native-plan-02.json` and
`build/release-readiness/after-focused-native-02.py`. An unsealed plan deliberately
waits for the remaining reviewed jobs. Film, Create, altar and Chipped have their
own preceding queues. Do not start a second coordinator against the same plan.

An accepted focused result needs its exact production subjects, dependency
manifest, runtime copies, original QA sources, generated observer inputs,
completed assertion journal, authoritative states and clean process exit.
Preserve all of those before later edits. A source archive or a bytecode
equivalence comparison has its own scope and cannot silently turn an old
gameplay result into a fresh run.

After a focused runner with an explicit completed assertion journal and staged
QA artifact passes, preserve its provenance before editing those QA inputs:

```powershell
python tools/seal-focused-release-evidence.py --run completed-run-id
```

This verifies the clean process exit, current subjects, actual runtime copies,
original QA hashes and generated Java, then archives the excluded QA binary and
sources with the state-journal references. The result deliberately assigns **no
coverage disposition**. An entry-only discovery result remains entry-only;
native-case and feature review is still required. Unsupported evidence layouts
fail closed and need their own reviewed adapter. Historical metadata and failed
attempts remain separate. The four standalone Tom provenance replays retain
their dedicated `reconcile-standalone-release-evidence.py` workflow.

Those four replays also have a narrow archival-layout adapter for the frozen
26.1.2 Fabric launcher. It requires both original process exits to be zero,
the exact workflow assertion count, a matching replay receipt, original driver
fingerprint, identical staged artifact rows and the run's own profile. The
adapter preserves the original report and checks unchanged. Its archive binds
the wrapper inputs, generated observer, runtime copies and complete state
files; the separate reconciliation still decides the native-case scope.

Prominent's completed native replay keeps four original journals for upgrade,
armor, visuals and shop. The sealer verifies their exact group order, original
hashes and counts, strictly passing assertions, same-profile paths and saved
state files. It includes those original journals and observations in the proof
without rewriting them into a new result file. This archive support grants no
feature coverage on its own.

The private rich NeoForge observer now gives its generated metadata, entrypoint
sources and compiled QA jar a separate directory for each run. Its actual jar
is recorded in staging and checked against the runtime copy. This changes only
the generated private init script; the shared native launcher and all public
jars remain separate. These paths still need their first live execution.
MI preserves its seven original action assertions and hash-verified native
state files. The sealer binds those declared states and the original action
journal even when they are outside the summary's directory.

The dashboard and backlog share the verified local
`output/release-readiness/candidate-current.json` pointer. After intended source
or QA changes, record and activate a fresh immutable source snapshot before
refreshing those reports:

```powershell
python tools/record-release-candidate.py --id unique-candidate-id --source-archive
python tools/activate-release-candidate.py --id unique-candidate-id
python tools/build-release-coverage-backlog.py
python tools/collect-release-qualification.py
```

Activation verifies the source tree, every archive member and all 36 production
artifact hashes. It records qualification as pending. It does not rebuild jars,
transfer old test acceptance, commit or publish anything. Later source edits
make report refresh fail until a matching snapshot is recorded and activated.
Replaced pointers and all original source snapshots remain preserved.

An explicit native-selector reconciliation can qualify a preserved selector
without turning it into owned storage. The Polymer acceptance binds its exact
publisher, sealed current-artifact observer and nine recorded assertions for
navigation, inventory/cursor conservation, reopening and ordinary barrel
transfers. Historical command attempts in cohorts without Polymer remain
recorded as inapplicable fixture observations; they do not establish a missing
interface in Polymer. Creative item granting is outside that acceptance.

The `prepare_*` adapters generate private observation code. Their ordinary
mouse/key input passes through the hosted window or native screen. Operator
commands create disposable world, player and item prerequisites. Observations
must not manufacture a successful menu result, call a mutation handler to make
a click appear successful, force a provider, alter a recipe's random result or
repair lost state before checking it. Any explicit input fixture, such as the
Chipped synthetic Shift-key agent, must remain documented and excluded from
public jars. Synthetic input is not hardware-controller certification.

## Workflows and limits

| Runner | Focused feature contract | Important limit |
| --- | --- | --- |
| `run_film.py` | Real film text focus, rename/apply/cancel, length limit, full item data and source lifetime | Other Exposure features remain separate |
| `run_create.py` | Retained native Create configuration, stock, schedule, schematic and processing groups | Each assertion belongs to its named group; additional addons remain outside the agreed scope |
| `run_altar.py` | Native altar power/status synchronization, movement and reopening | Does not establish world power generation |
| `run_chipped.py` | Seven stations, source picker, search, views, exact crafting and Shift crafting | Shift uses a bounded declared keyboard fixture |
| `run_minecells.py` | Native crafter categories/search/scroll, modal ownership, real recipe and refused prerequisites | Does not certify all recipes or progression |
| `run_prominent.py` | Native forge, armor selection and real shop operations | Only the recorded armor, offers and progression prerequisites |
| `run_pouch.py` | Both native XP pouch variants, every amount control, capacity/refusal, full data and reopening | Native XP arithmetic remains unchanged |
| `run_toms_terminal.py`, `run_toms_configurator.py`, `run_toms_link.py`, `run_toms_vending.py` | Four named 26.1.2 Fabric provenance replays | Each has its own native entry and result journal |
| `run_toms_all.py` | Native connected storage, configuration, link and vending workflows across applicable targets | Legacy Tom's Storage has no configurator; no arbitrary network topology or multiplayer visibility claim |
| `run_mi.py` | MI tank, pipe, shape, locking, auto-eject, movement and geometry refinements | Charged state is a synchronization fixture; no blanket formed-multiblock or production-chain claim |
| `run_mi_energy.py` | All ten native energy hatch variants on each exact MI target: empty/charged component synchronization, zero item cells, typed foreign inventory/cursors, full component bounds and reopening | Charge is a declared pre-entry world prerequisite; no generated-power, fluid-hatch or formed-multiblock production claim |
| `run_mi_storage.py` | Twelve native fluid-cell panels and five output-item hatch panels per exact MI target: first/last native cells, real bucket and typed output transfers, policy refusal, complete resource/physical-item/cursor ledgers and reopening | Pre-entry stored resources are explicit world prerequisites; no pump, formed-tank or machine-recipe production claim |
| `run_mi_infrastructure.py` | Actual bronze/steel pumping from eight adjacent water sources and one cycle of steam; native progress, generated water pickup/refusal and persistence; native LargeTank blueprint, real formation/capacity and populated gauge | Tank water is a declared pre-entry storage prerequisite after genuine formation; no tank fluid-transfer, long production-chain or other multiblock recipe claim |
| `run_mi_multiblock.py` | Actual Coke Oven, Steam Blast Furnace and Steam Quarry structures from native blueprints/allowed hatches; original shape-preview controls, real active progress, structural invalidation and reopening; Coke/steel native completion | Steam and input items are declared pre-entry prerequisites; quarry checks active status, not probabilistic output completion; no all-recipe or full-cohort claim |
| `run_ae2_settings.py` | Native Storage Bus priority child, Spatial Anchor actual statistics/server-backed overlay, and Energy Level Emitter threshold/redstone mode; exact native values, pointer/key/text inputs, movement, typed owned-item/cursor preservation and ordinary reopening | Native anchor overlay updates its original server config; toggle/restore and reopening are checked; no crafting, chunk-loading endurance or arbitrary redstone-circuit claim |
| `run_ae2_quantum.py` | Real ring/chamber structure and actual top-face ray; native frequency-bearing item, restricted slot insertion/refusal/recovery, moved input, ordinary reopening, full typed ledgers and empty-source invalidation | One native endpoint; no two-endpoint quantum transport claim |
| `run_ae2_network.py` | Populated native controller status against the backing grid, real two/three/two drive topology, local power-unit input, movement/reopening and available modern native export ZIP | Dynamic energy averages are checked for valid ranges rather than compared at different ticks; no exhaustive topology, large-list scroll or remote-export claim |
| `run_ae2_pattern.py` | Native encoded player ingredient inserted through the real provider UI, populated original pattern-access records, native remote-slot pickup/placement/refusal, decoded-output search, moved input, shown-provider filter and reopening | Encoder is a declared pre-entry player fixture only; no assigned provider/client records, processing-output or exhaustive topology/large-list scroll claim |
| `run_ae2_stock.py` | Original interface ghost selection and stock-amount child, full typed key, real numeric Set callbacks, movement and parent/child reopening/persistence/clear | Inaccessible dialog copies are separately decoded/accounted; no physical template consumption, positive network stocking or crafting claim |
| `run_ae2_processing.py` | Native processing ghost amounts and local amount child, real Set/back/cancel/zero-clear, movement and reopening, real blank-to-encoded pattern through original Encode | Exact full keys and native input multiplier/output amount; complete owned-item conservation; no downstream machine processing or fluid encoding claim |
| `run_ae2_cpu_controls.py` | Supplemental scheduling-selector cycle on both genuine CPU jobs; applicable modern Suspend/Resume followed by the original two desktop cancellations | Separate derived QA copy preserves every original lifecycle assertion; native client/server observations, immutable QA source/binary/runtime records. Pending live qualification; presentation fixtures are separate |
| `run_ae2_crafting.py` | Original recipe network populated through real provider/drive/repository input; actual amount and plan, moved controls, confirmation Cancel, Start produces output; second real terminal withdraws materials to cause native error, restore/Replan/withdraw/error and Retry | Native full-key resources and cell shell checked; no assigned client plan/status, exhaustive recipes or CPU topology claim |
| `run_requester.py` | Native Requester block and terminal ghost/full-key/numeric/state/Submit controls, actual manager identity/search/moved input/persistence, genuine Missing and recipe production | Real world network and resources, exact buffers/pending, no assigned model/status/plan; excludes wireless terminal and arbitrary automation/topologies |
| `run_mega_workbench.py` | MEGA4.11 handheld workbench: native item entry, physical cell/fuzzy upgrade, full typed ghost partition, copy/clear/partition/fuzzy controls, source protection, movement/reopening/recovery | Exact1.21.1NeoForge publisher; nested owner/cell components remain bound to native persistent codecs and decoded contents. Excludes bulk-cell compression and other cell/upgrade variants |
| `run_ae2_preferences.py` | Original terminal settings local child: actual native config booleans and checkboxes/radios, moved input, Back/parent menu identity, ordinary reopening and full owned-item preservation | Tests native browser availability explicitly. Local preferences are distinct from server config, actual browser search behavior, notifications or crafting-grid side effects |
| `run_blue_arcs.py` | Blue Skies1.3.31 actual Character launcher and original Arcs screen/menu, all four real capability cells, full typed items and duplicate refusal, moved input and recovery | Exact1.20.1Forge publisher. No forced equipment surface/capability writes, dungeon progression or arc gameplay-effects claim |
| `run_requester_wireless.py` | Dependency-complete Survival wireless Requester: actual native row controls/world manager, search/Missing, movement/reopening/source lock and resource recovery | Passive power remains active. Exact nonenergy source metadata and native ten-drain-tick debit batches at fixed player/access point; no quantum recharge, creative exemption or every WTLib upgrade/transport claim |
| `run_mowzie.py` | Actual native mob offers, payment, result/blessing or test start, refusal and source lifetime | Does not complete the Sculptor challenge |
| `run_nifty.py` | Original cart entry, hoe/seed cells, full data, recovery and source lifetime | Does not simulate farming or driving |
| `run_ssn_filters.py` | SSN link/collection ghost filters, exact counts and metadata, physical-item preservation, priority/allowlist controls, movement and reopening | Network routing, process cables and actual automation remain separate contracts |
| `run_ssn_process.py` | SSN process-cable ghost recipe, exact count/redstone/activation/facing settings, moved input and persistence | Does not claim a formed processing network, reset during production, or importing filters from adjacent machines |
| `run_gallery.py` | Native held-painting selector, search/no-match/clear, scrolling, moved selection, source protection and close-time variant data | Does not certify every painting placement or localization |
| `run_red_merchant.py` | Native randomized Red Merchant offers in the builtin four-row trading window, scroll/selection, refusal, exact payment/output/use count, movement and reopening | No fabricated offers, every-trade, restocking or progression claim; death loot is disabled only for the final entity-removal ledger |
| `run_extra_publishers.py` | Complete discovery with additional exact Powah/AE2WTLib publisher binaries | Separate from the original publisher campaign; a loaded base AE2 menu alone does not qualify an external addon |
| `run_wands.py` | Native tool selector state, real clicks, movement, persistence and unchanged physical items | Selection is intentionally not an item transfer |
| `run_guard.py` | Native equipment, follow/patrol controls, refusal, persistence and invalidation | No combat AI or patrol travel simulation |
| `run_sensor.py` | Exact native rocket-sensor inversion/mode changes, movement and persistence | Zero item slots; no rocket-flight or automation claim |
| `run_techreborn_status.py` | Four native zero-item panels, every radius/launch selector arrow, clamping, movement, persistence, real solar generation/obstruction and elevator energy synchronization | No teleportation, launching players or detector automation claim |
| `run_accessories_equipment.py`, `run_accessories_equipment_older.py` | Actual normal/cosmetic capability inventories, typed item recovery, native visibility clicks, parent movement, available Curios/Aether exclusive swaps, rejection and repeated cleanup on six exact publisher pins | Player fixtures use Accessories' supported slot-validation item data; no addon attribute effects, Compat Layer or arbitrary topology claim |
| `run_native_only.py` | Six retained native-only mods, sixteen exact native screen types, original openers/input/navigation/settings, zero SIU ownership, typed foreign inventory, Escape/reopening and SIU inventory return | Exact three target fixtures only; no dungeon generation, all teleport conditions, conditional Vanilla Tweaks datapack or untested publisher-release claim |
| `run_analyzer.py` | Real decree input, independently checked pool analysis, modes/resolution, refusal, recovery and native close-return | Operator-command utility entry; never calls `refreshWidgets` to hide a hosting failure |
| `run_ministrosity.py` | Ordinary awakening, all fifteen cargo hits, blacklist, sorting, moved input, exact recovery and range validity | The older pixel comparison remains separate from this functional replay |
| `run_moa.py` | Native chest attachment, saddle/armor, all cargo cells, refusal, full recovery, reopening and range validity | Uses the Aether-without-Charm partition on 1.21.1 Fabric; no flight/combat claim |
| `run_reforge.py`, `run_tierify.py` | Original anvil tab, actual native prerequisites/cost, random quality, moved action, recovery and tab return | No forced quality; only documented quality fields may change |
| `run_smitherz.py` | Original linking/grinding tabs, exact paid attempts, projected-versus-physical gem ownership, preview cancellation and actual output pickup | Native randomness is unchanged; any older native recovered-gem failure needs a separately reproduced upstream disposition |

## Offline checks

```powershell
python tools/check-release-helper-validators.py --id unique-validator-id
```

The negative controls exercise archive validation and the full-data/cost oracles:
changed item identity, quantities, numeric tag types, wear, custom components,
duplicated or stale analysis data, and hidden discovery gaps must be rejected.
The resulting JSON and text log are separate from JUnit and live game evidence.

Standalone `javac` preflights can run while a game campaign is active, provided
they use private output directories and do not mutate its frozen inputs. A
helper compiled inside a retained complete observer proves that source
contract only. The exact future observer, remapping, native launch and gameplay
still need their own execution and recorded results.

Do not edit the top-level files in `functional-tests/project-everything-regression`
while the publisher campaign is active: each job fingerprints those inputs.
Changes needed by a focused scenario belong in a separate adapter here until
the active campaign has finished.

`resume_release_publishers.py` continues the original exact publisher plan and
retains every preceding attempt. Its NeoForge backend adds genuine menu ID,
template class and host scroll observations through
`native_observation_schema.py`; the original discovered-case driver and all its
assertions execute unchanged. This corrects the missing observer fields exposed
by the 1.21.1 Bee Briefcase care test. The two-case native-entry diagnostic passed
68 checks; its Waystones rerun passed without changing the original fixture or
input sequence. That rerun alone does not establish the cause of the earlier
Waystones entry failure. Private generated Java/init, runtime jars and source
hashes are retained with each new full-cohort attempt.

The first two-case diagnostic predates the named launcher's complete QA-jar
ledger. It remains diagnostic evidence, with its actual observer binary retained
separately, and is not a sealed final acceptance. Subsequent named runs use
per-run metadata and QA-jar destinations, verify the copied archive's exact
hash, and include that actual excluded QA binary in the staging ledger. No
publisher case is accepted merely because this provenance adapter compiled.

`resume_release_publishers_traced.py` preserves that runner and the same
65-job plan, adding read-only aim/hit traces to the 1.21.1 native observer.
The original Spawn hamster failure happened before its inventory opened: the
native world ray did not hit an entity. An isolated unchanged-input replay
passed 45 checks. This does not establish the cause of the original miss or
replace the required full-cohort replay. The tracer records the player pose,
eye/look direction, actual hit target and nearby entity bounds; it never
recalculates the game's ray, retries a click or changes an assertion.

AE2 coverage also distinguishes constructed presentation states from native
workflows. The preserved `ae2-specialized-qualification-audit-01.json` lists
77 pending target/case records. Some original atlas variants deliberately
assign a plan or construct an error view to test rendering; they do not prove
that real crafting or settings input reached the server. The separate native
CPU lifecycle and powered repository workflows retain their measured scopes.
`ae2_child_observer.py` supplies read-only widget and client/server menu-value
observations. `run_ae2_settings.py` implements the three scoped settings
workflows listed above. Preparing or compiling these workflows does not assign
functional coverage or complete any of those 77 records; live results and
exact case/publisher reconciliation remain required.

MEGA Cells' 1.21.1 NeoForge portable workbench also has a conditional bulk-cell
compression control. `run_mega_bulk.py` uses the original handheld workbench,
an empty marked bulk cell, a real marked compression card and an ordinary
iron-nugget ghost. Its 16 checks cover the original item-icon control, both
mouse directions and wraps, movement, source protection, reopening and exact
resource recovery. The raw native negative cutoff sentinel is distinguished
from its rendered block variant. The observer reads saved components and
recipe definitions; it never constructs a `BulkCellInventory`, whose native
constructor can mutate saved cell data. This does not qualify bulk storage
throughput or compressed recipe production.

Primary publisher inspection found that `CompressionCutoffButton.getIcon()`
deliberately returns null and renders its own item. The pending workbench
observer now reads that exact class's item icon and still rejects unexpected
null icons on other classes. The earlier prepared source archive and compile
receipt remain preserved; the corrected observer has a separate compile and
contract receipt. Neither compile is live acceptance.

`run_lifecycle.py` retains each target's original mixed publisher cohort for
160 named checks:36 crafting open/insert/recover/close cycles, moved input,
bounded native histories, real death and native Respawn input, dimension travel
with a shared cursor, source destruction and ordinary reuse. Visual Workbench
intentionally preserves its grid, so that grid is recovered normally before
using the native Loom's transient input for death and travel. Native death may
drop transient inputs; the test counts the complete resource stacks in loaded
worlds and verifies ordinary pickup after respawn. It never repairs inventory
contents or calls session-cleanup handlers.

The lifecycle observer reads the actual player object, authorization and
ownership maps. It distinguishes legacy canonical cursor mirrors from newer
families' deliberately empty detached mirrors. A hidden pre-respawn client
cache is distinguished from editable server ownership while the real
DeathScreen owns input; final respawn and world changes require the actual
client editing sessions to close. Preparing these tests or compiling the
observer establishes no live lifecycle acceptance.

`run_waystone_modifiers.py` replays the original five-socket modifier case on
the exact newer targets whose captured setup requests the removed
`waystones:waystone` registry entry. Its disclosed fixture correction requires
that entry to be absent and `waystones:andesite_waystone` to be registered.
All original native button, slot-policy, tagged-transfer and source-lifetime
assertions remain in use. This is a focused entry recovery, with no claim about
every modifier's teleport effect or cost. The original failed fixture records
remain intact, and preparing the replay is not a gameplay pass.

`run_powah_legacy.py` addresses the separate Powah5 control gap on 1.20.1
Fabric and Forge. It preserves the exact original transfer/redstone cycles,
native face applicability and actual ray-selected cable connection, then
exercises moved exterior controls and ordinary reopening. Native item use
binds a real card; invalid cards and foreign items are refused, and the bound
card's complete typed data is checked through insertion, world persistence
and recovery. Solar generation comes from daylight and native ticks, with
real roof obstruction and removal. No energy value or control result is
assigned by the observer. Its 74 checks count each native tile's inventory
even when no menu is open and distinguish that owner from menu-slot views.
This is preparation until both exact publisher/loader executions pass; modern
Powah's retained baseline is a separate evidence scope.

`run_powah_modern.py` fills the independently identified modern control gap on
1.21.1 NeoForge/Powah 6.2.10 and 26.1.2 NeoForge/Powah 7.0.4-alpha. It loads a
private copy of the frozen legacy driver, preserves all 74 original assertion
methods, and adapts item components, native menu/field names and the modern
all-face applicability contract from the exact publisher bytecode. The older
driver and the original 174-job plan stay unchanged. A separate 1.21.1
discharger workflow exercises all seven real cells, foreign-item refusal,
native redstone pause, close/reopen recovery and a real energy transfer whose
gain must balance the battery's loss while preserving every other typed item
component. The charged battery is a declared fixture prerequisite; no energy,
setting, slot result or card binding is assigned by the observer. Eight offline
negative/data checks and two fixture-selection plans are preparation only.
The two additional serial game runs must pass on their actual final subjects
before any of these nine coverage records can close.

`run_toms_observed.py` retains the original `toms_release_workflows.py`
actions and assertions unchanged. It archives each reply and each native or
server state already requested by that workflow immediately, before the shared
transport files can be overwritten. It adds no game calls or ticks and does
not retry input. The original driver, assertion journals and each observation
index remain hash bound to the exact run. Legacy Tom releases have three
workflows; newer releases also include the inventory configurator. Preparing
these archives and passing their offline transport tests is not live feature
acceptance. The four previously queued standalone replays remain separate.

The report-only `tools/reconcile-toms-release-evidence.py` can qualify explicit
Tom UI aliases only after those observed runs pass and are sealed. It checks
the original assertion names and multiplicities, every archived observation,
actual valid menu classes and exact staged publisher hashes. Vending-owner
labels retain their meaning. Only the specifically reviewed historical
registry-item misclassification may change to the configurator; customer
Screen entries additionally require that actual native Screen in the replies.
Shared aliases do not multiply the executed assertion count.

`tools/reconcile-waystone-release-evidence.py` separately reviews only the
newer renamed-block fixture gaps. It requires a sealed current-artifact replay,
the original parent/child button transition, the five-slot native contract,
full tagged transfers at first/middle/last sockets, and exact original-check
multiplicities and publisher hashes. It does not qualify teleport effects or
the destination selector. The failed old registry lookup remains in the
backlog's original observations after a completed replay is reconciled.
The replay archives each server state already requested by the original
driver. Its verifier requires the actual five physical native cells, complete
stack signatures in all three sampled sockets and the canonical carried stack
after source close. The transport wrapper adds no calls or requested ticks;
the original result objects, failures and assertions remain in use.

## Native status and sensor evidence reconciliation

`run_core_render_diagnostic.py` provides a focused ordinary Core smoke for each
of the twelve targets after the compiled logging correction. It derives a
private copy of the original release wrapper, preserving all assertions and
launch flags, and adds only an init script that enables detailed logging in a
fresh disposable runtime config. Every actual render-log row must contain the
corrected fields and two numeric mouse coordinates. Exact staged/loaded jars,
the corrected loaded class literal, original QA sources/executed binaries,
config receipts and native smoke results remain bound. Rendering rows are
observations rather than extra gameplay assertions. Eight offline guard tests
and source/wrapper preparation do not establish actual native execution or
permit an automatic old/new gameplay evidence transfer.

The original complete-suite CPU lifecycle test verifies two genuine native jobs
and cancellation through desktop clicks. It does not exercise the scheduling
selector or modern Suspend/Resume buttons. `run_ae2_cpu_controls.py` adds six
supplemental target runs for that gap. A separate generated copy inserts
new control checks before each original Cancel and restores its declared world
prerequisite afterward; the original shared Java,
two-job lifecycle, assertions and complete-suite QA inputs remain unchanged.
Each job cycles the original selector through all three native modes and back,
verifying actual server configuration and client synchronization. Modern pins
also observe the original fixture's suspended job, remove the empty assembler
as a declared holding prerequisite, and click native Resume before testing
scheduling and Suspend/Resume. The assembler is restored after the original
Cancel, before the second job. Server jobs and corresponding received client
status must agree. Legacy pins retain their genuine absence of Suspend. No action
is retried while state observations wait, and no client status field is set by
the extension. Actual source, executed QA binary, runtime subject and native
observation archives must pass validation. Ten offline source/observation
checks do not establish Java compilation, native execution or CPU acceptance.
These six runs supplement the original174-job queue; they do not replace any
original publisher, lifecycle or complete-suite scenario.

`run_ae2_cpu_status.py` separately qualifies the recorded 1.21.1 NeoForge
Crafting Status child through the original terminal's button. Its declared
world fixture contains nine separate CPUs on a powered controller/dense-cable
network, exceeding the native visible rows. It requires ordinary wheel input,
last/first pointer selection with authoritative server agreement, moved input,
ordinary reopening and full typed player/cursor conservation. This idle
selector workflow does not infer active-job controls from presentation data.
Six offline corruption/source checks and plan/source preparation remain
separate from Java compilation and actual native execution.

`python tools/reconcile-ae2-crafting-release-evidence.py --generation build14`
reviews six actual sealed native crafting executions for eighteen amount,
confirmation and error-screen records. Each execution retains its original29
assertions,39 numbered frames, final closed state and native pre-entry recipe
ingredient receipt. Real provider/drive insertion, sixteen-log deposit, native
amount/plan/CPU selection and Cancel precede actual Start and twelve-plank
production. Two real withdrawals cause genuine missing-ingredient errors on
the existing `CraftConfirmMenu`; native Replan preserves items and Retry
produces eight more planks. Full typed ledgers, moved controls, exact output/log
recovery and the storage-cell shell remain bound throughout. The three screen
aliases do not add gameplay runs or assertion counts. Ten offline corruption
checks and `--plan-only` do not qualify native gameplay. All six live workflows
must complete and be sealed before this command writes acceptance.

`python tools/reconcile-ae2-pattern-release-evidence.py --generation build14`
reviews six actual sealed pattern-access workflows. Nineteen original checks,
eighteen saved states and the native pre-entry encoded-ingredient receipt
must preserve restricted provider insertion, real synchronized remote records,
decoded-output/impossible search, refusal, recovery/return, moved input,
native shown-provider filtering and ordinary reopening. Full typed inventory,
physical slots and cursor remain exact. The pre-entry fixture seeds only the
player ingredient; it never fills the provider or client records. This does
not qualify downstream processing output, exhaustive topology or large-list
scrolling. Ten offline corruption tests and `--plan-only` assign no acceptance.

`python tools/reconcile-ae2-processing-release-evidence.py --generation build14`
reviews six actual sealed processing-amount workflows. Twenty original checks
and twenty states must preserve the local child's actual parent menu/session,
typed ghost keys, input37/output5, native Set/back/cancel, moved numeric input,
ordinary reopening, zero clear and ghost clear. A real blank must be consumed
by the original Encode button, the native result decoded to the complete
keys/amounts, and the encoded physical item recovered. Full typed inventory,
physical slots and cursor stay accounted throughout. This qualifies encoding
and its local amount child, not downstream processing or fluid encoding.
Ten offline corruption tests and `--plan-only` do not assign native acceptance.

`python tools/reconcile-ae2-stock-release-evidence.py --generation build14`
reviews six actual sealed stock-amount workflows. Eleven original assertions
and eleven states must retain native Interface ghost selection, its separate
`SetStockAmountMenu` child, initial3 then native Set37/41, moved numeric input,
parent/child reopening, synchronized complete key/config and ghost clear.
Actual player/cursor items stay exact; the child's native inaccessible display
copy is independently decoded and accounted, with no hidden physical stacks.
Real Interface storage remains empty, so this qualifies ghost configuration
and its child rather than positive network stocking or crafting. Ten offline
corruption tests and `--plan-only` do not assign native acceptance.

`python tools/reconcile-ae2-network-release-evidence.py --generation build14`
reviews six actual sealed network-status workflows. The seven immediate
frames must preserve populated packet/backend topology, real two/three/two
drive updates, native local units, moved controls, reopening and full typed
owned-item/cursor data. Modern runs additionally require the final closed
ledger and the exact native populated export ZIP, including its grid serial,
hash, members and CRC. Legacy runs have ten original assertions and no export;
modern runs have eleven assertions. A read-only status disposition does not
claim complete grid gameplay, large-list scrolling or remote export. The ten
offline corruption checks and `--plan-only` mode assign no native acceptance.

The quantum chamber workflow has a separate strict evidence verifier:
`python tools/reconcile-ae2-quantum-release-evidence.py --generation build14`.
Its `--plan-only` mode assigns no coverage. Each of six sealed native runs
must retain twelve original checks, ten immediate chamber/menu/ledger frames
and the final source-invalidated ledger. Exact Java-long frequency, formed
source identity, original restricted slot, fully typed item prerequisites,
incompatible refusal, recovery, moved input, ordinary reopening and complete
owned-item/cursor conservation are required. Ten offline corruption checks
exercise this contract only. One genuine chamber does not qualify
two-endpoint quantum-network transport or arbitrary remote dimensions.

AE2's separate original settings workflows can qualify thirteen historical
target/UI records only after all six actual runs pass and are sealed. Run
`python tools/reconcile-ae2-settings-release-evidence.py --generation build14`;
`--plan-only` lists prerequisites without assigning acceptance. Each run needs
twenty original assertions and eighteen immediate native/ledger frames.
Priority and emitter checks require actual visible numeric/mode controls,
exact Java numeric types, native server/host values, moved input and ordinary
reopening. Spatial Anchor retains real populated statistics and its actual
server-backed overlay toggle/restore, with the restored setting after reopening.
Its client and server values must agree; this is focused native setting
acceptance, not chunk-loading endurance. Complete typed physical inventory and cursor ledgers and exact
original entry/menu/screen and publisher identities are mandatory. Offline
corruption checks validate this evidence contract only. The actual
six-target class declarations separately confirm long power consumption and
int chunk/world statistics; static symbols are not native execution.

The queued `run_mi_storage.py` workflows retain every original bucket/item
transfer assertion and now add native control checks on all seventeen panels.
`mi_storage_controls.py` subclasses the unchanged original storage scenario;
after each original transfer workflow it exercises lock-editor enable/disable,
the first empty cell's actual lock policy, auto-eject option changes, ordinary
reopening and restoration of native flags and the full physical inventory.
The original twelve fluid/five item case count stays seventeen; controls are
not extra UI variants. Native observations are stored under
`mi-storage-release/native-controls`.

The read-only storage observer additionally records native locking mode and
auto-extraction capabilities/state. Pinned legacy MI uses blank widget labels,
whereas modern MI exposes text; the controls therefore use exact native button
classes, their original geometry/order and observed native state. No text or
business state is written by the observer. Native `guiParams.lockButton` and
the actual AutoExtract component declare which controls exist. Their presence
must match the real native widgets; absent controls cannot be clicked or
invented. This matters for legacy Nuclear Fluid Hatch's single native button.

Each panel has three common persistence/restoration checks and observations.
A native lock editor adds four checks and five observations; native auto-eject
adds two checks and two observations. Thus a panel with both has nine checks
and ten observations, lock-only has seven/eight, and eject-only has five/five.
The runner derives and verifies each panel's exact counts, capabilities and
resource kind, as well as the overall totals and exact driver's hash. It
retains all original transfer checks and all seventeen completed groups.
Original auto-eject state is restored even if it began enabled. These runs
remain queued; seven offline negative checks do not establish live acceptance.
Adjacent-container automation and machine recipe production remain separate.

After both actual storage runs pass and are sealed, the report-only command
`python tools/reconcile-mi-storage-release-evidence.py --generation build14`
can qualify their 34 target/UI records. `--plan-only` grants no coverage.
The verifier rechecks all original transfer and native-control observations,
exact assertion order, first/last probes, native block/menu/screen identity,
complete cell rims, typed resource keys/amounts, physical items, cursors,
refusal, restoration and reopening. Control capabilities and counts must
match each panel's original release; the historical generic menu class alone
cannot qualify a variant. Exact staged publisher bytes and sealed current
shipping subjects are mandatory. Eleven offline mutation tests exercise this
evidence contract; they do not execute a native menu. Missing real results
leave all storage records unresolved. Stored prerequisites do not establish
machine production or adjacent-container ejection automation.

The separate infrastructure command is
`python tools/reconcile-mi-infrastructure-release-evidence.py --generation build14`.
It needs both actual sealed infrastructure runs, eighteen original assertions
and twenty-four original state/probe files per target. Pump records require
real active progress, steam consumption, exact native water output, bucket
withdrawal, output-only refusal and reopening. LargeTank has a separate
`read-only-status-pass` disposition: original blueprint, genuine native
formation/capacity, complete gauge geometry and declared stored-water status.
Its water prerequisite does not prove tank-fluid transfer or production.
Native menu/screen/block-entity classes, exact publisher bytes and full typed
physical items/cursors are checked. Eight offline mutation tests exercise
this contract only; actual native execution remains pending. The final close
has its original assertion, not an invented extra retained state snapshot.

After the two actual controller runs pass and are sealed, use
`python tools/reconcile-mi-multiblock-release-evidence.py --generation build14`
for six target/UI records. Each native run needs all twenty-four original
assertions and forty state/probe files. Review includes original blueprints
and allowed, distinct hatch placements; native shape-tray input; complete
status geometry; unformed, formed, active, invalidated and reopened states;
and full typed physical/cursor and backing-hatch ledgers. Coke oven and blast
furnace complete their original single-input guaranteed-output recipes.
Creosote remains an optional bounded native outcome. The quarry's workflow
only witnesses a genuine active recipe, then structural invalidation and
reopening; it does not prove completed quarry output. Ten offline corruption
tests validate this evidence contract. They do not qualify the queued native
workflows or create a retained final-close snapshot.

MI's ten energy-hatch variants have a separate read-only contract. After both
queued `mi_energy` workflows actually pass and their original archives are
sealed, run
`python tools/reconcile-mi-energy-release-evidence.py --generation build14`.
Its `--plan-only` option lists twenty target/UI records and assigns nothing.
Each real target run needs all 32 original assertions and 30 immediate states:
empty, charged and reopened for every exact native block ID. Review includes
the correct vintage/modern menu, screen and energy component classes, complete
component geometry, exact server Long energy/client numeric values, typed
foreign items and empty cursors. Accepted records use `read-only-status-pass`.
The declared 1000 EU prerequisite is not power generation or transmission,
and does not qualify MI storage, infrastructure, multiblocks or recipes. Eight
offline negative checks validate these evidence rules, not live gameplay.

Tech Reborn's separate report-only reconciliation command is
`python tools/reconcile-techreborn-status-release-evidence.py --generation build14`.
Use `--plan-only` to inspect the twenty historical records without assigning
coverage. Actual completion requires the five sealed target workflows plus
the separate reviewed 1.20.1 release replay, all using the same four-panel
controls and unchanged native assertions, with
their 38 original assertions and 28 immediate native observations per target.
The generic Reborn menu class does not identify a machine: the native screen
and block-entity type must also match. Selector clamping and persistence, real
solar generation/obstruction, elevator energy synchronization, full typed item
preservation and source cleanup retain their explicit scope. Only the final
source-removal snapshot survives; earlier cleanup keeps its original passing
assertion rather than an invented retained snapshot. Every current publisher
pin must be covered. In particular the reviewed 1.20.1 fixtures contain both
5.8.14 and 5.8.15: a workflow on one does not qualify the other. Missing runs or
pins fail reconciliation and leave the records unresolved. The extra 5.8.15
run selects the existing `regression-techreborn-current-1201-fabric` cohort,
preserves its original index and archives the wrapper entrypoint too. It is
queued after the updated-JVM remote workflow, leaving the original 174-job
native plan and that remote prerequisite intact. Combining the two 1.20.1
publisher results verifies both complete executions and their individual
acceptance references; they remain the same four UI types. Sixteen offline
evidence checks and three fixture-selection checks validate these report/input
contracts, not the game's behavior.

After all four queued sensor workflows have actually passed and their original
QA/runtime/state archives are sealed, run
`python tools/reconcile-sensor-release-evidence.py --generation build14`.
`--plan-only` only lists the seven reviewed historical aliases and their four
required runs. It cannot grant acceptance. The reporter rejects missing or
changed native assertions, wrong original classes/targets, ineffective input,
client/server disagreement, changed typed physical items, occupied cursors,
missing movement/reopen/source witnesses and different publisher bytes. This
qualifies the original settings UI only; rocket flight and redstone automation
remain separate gameplay scope. Prepared validators and their offline mutation
controls are not native gameplay passes.

Guard Villagers has a separate case-level report command:
`python tools/reconcile-guard-release-evidence.py --generation build14`.
Its `--plan-only` option lists the nine queued target/UI records without
assigning acceptance. Each actual run must pass and be sealed with its exact
shipping subjects, QA sources and native publisher. The reader rechecks all
thirteen original assertions against twelve immediate observations: six
equipment cells and complete typed stacks, player consumption, follow/patrol
changes on both client and server, restoration, moved input, native reopening,
item recovery, foreign helmet-slot refusal and the final source-removal state.
Nine offline corruption tests check the reader, not the native UI. Hero of
the Village is a declared permission prerequisite; combat AI, patrol travel
and all reputation configurations are outside this menu-acceptance scope.
Missing runs or publisher pins leave the records unresolved.

NiftyCarts has a separate report command:
`python tools/reconcile-nifty-release-evidence.py --generation build14`.
Its `--plan-only` option lists six Plow/Seed Drill target/UI records without
assigning coverage. Three original native runs are required; each includes
both cart variants, fifteen original assertions and ten retained states.
Reconciliation verifies every designated hoe/seed cell, original interactive
slot rims, complete typed player/equipment stacks, consumption, native
reopening, recovery, seed-filter refusal and exact staged publisher bytes.
Entry, movement and entity invalidation keep their original executed
assertions; the reader does not invent missing pre-move or post-invalidation
snapshots. Two UI records sharing one execution do not double its checks.
Eight offline corruption checks validate this reporting contract only.
Native runs remain pending, and cart driving/agricultural automation are
outside these inventory UI tests.

The Decree Analyzer's report command is
`python tools/reconcile-analyzer-release-evidence.py --generation build14`.
Both queued 1.21.1 native workflows must actually pass and be sealed first.
`--plan-only` grants no acceptance. Ten original assertions and ten immediate
states bind the exact publisher's operator-command entry, real typed decree
input, pool widgets checked against independently read decree definitions,
reward/objective modes, moved input, native integer resolution, recovery,
foreign input refusal and close-return. Native close-return is a full typed
inventory multiset and permits any empty player cell. Eight offline corruption
checks validate reporting only. Bounty generation, all decree distributions
and public-player permission for the operator command remain outside scope.

The two Ministrosity and three Protect Your Moa inventory records use
`python tools/reconcile-pet-cargo-release-evidence.py --generation build14`.
`--plan-only` lists the five original queued runs and grants no acceptance.
Each run must pass and be sealed first, preserving its exact publisher,
shipping subjects, native classes and original ten or eleven assertions.
Eleven retained states per run recheck all fifteen cargo cells, full typed
item data and player/cursor conservation, refused inputs, moved last-cell
interaction, same-owner reopening, exact recovery and range invalidation.
Ministrosity also retains sorting and the declared seven-stone transfer
fixture. Moa retains real chest attachment and native saddle/armor effects.
The original entry assertions remain distinct from the saved initial frame;
no missing pre-attachment snapshot is invented. Ten new offline corruption
controls and three existing companion data-oracle tests validate reporting
only. Pet combat, Moa flight and every armor/blacklist variant are outside
these inventory tests. Final-generation reconciliation additionally requires
the actual strict Core logger certificate before retaining original subjects.
