# Focused gameplay checks

Start with the affected unit tests. Use a live profile for changes that depend on native Minecraft, input, rendering, integration loading or real server state. The planner is a development aid. The release matrix and its evidence requirements are unchanged.

## GitHub Actions

Use [Remote validation](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/workflows/remote.yml) on a pushed working branch. Pull requests and pushes to `master` or `overhaul` run the default checks. Dispatch one extra suite for each affected feature. These commands only contact GitHub.

```powershell
$branch = git branch --show-current
gh workflow run remote.yml --ref $branch -f suite=unit -f profile=26.3:fabric:SlotRollbackTest
gh workflow run remote.yml --ref $branch -f suite=unit -f profile=qa/test_focused.py
gh workflow run remote.yml --ref $branch -f suite=startup -f profile=26.3:fabric
gh workflow run remote.yml --ref $branch -f suite=gameplay -f profile=26.3:fabric:window-controls
gh workflow run remote.yml --ref $branch -f suite=packaged -f profile=26.3:neoforge:server-core
gh run list --workflow remote.yml --commit (git rev-parse HEAD)
gh run watch RUN_ID --exit-status
```

| Suite | Scope |
| --- | --- |
| `validate` | Planner, API reference, source parity, 26.3 Fabric JUnit and both 26.3 Core JAR tasks |
| `compatibility` | 26.3 Fabric Compatibility JUnit and NeoForge verification, including Curios layout and native AE2 symbols. Use `jei-ingredients-1` or `jei-ingredients-26` to compile each loader and run the ingredient tests for the corresponding Minecraft series. |
| `unit` | One Gradle test class or method, or one tracked Python test file. Supply `common:AutomaticContainerLayoutTest`, `controlify:model:WorkspaceSortGestureTest` or a target as shown above. |
| `startup` | Launch the functional startup harness for one Minecraft and loader pair. A successful compiler exit alone cannot pass the job. |
| `gameplay` | One exact source profile in Minecraft using Xvfb and software rendering |
| `packaged` | One exact case using production assemblies, including controller and server cases |
| `regression` | Portable release fixtures, common and controller models, and legacy and modern inventory regressions including seeded transfers, previews, locks and callback failures |
| `benchmarks` | Headless allocation and algorithm probes |
| `build` | All Gradle build and check tasks and release archive verification |

### Standalone fixture profiles

Portable fixture profiles require Python 3.11 or later. The hosted `unit`
entry point uses Python 3.12 and installs the pinned dependencies before
discovering a functional test file. It rejects empty discovery. For the archive
metadata and blocked-setup partition profiles, `qa/unit_subjects.py` first builds
the required shipping JARs on the same checkout. Their staged digests are in
`fixture-assemblies.json` in the job evidence. Other file profiles do not need
that build. External inputs are downloaded by pinned digest into a disposable
runner cache. A missing or mismatched input fails the job.

The [historical reader profiles](../functional-tests/release-specialized/README.md#reader-tests-and-archived-runs)
exercise the recorded decisions on reviewed inputs. They cannot qualify a
release or replace byte verification of a restored campaign.

For a state or lifecycle change, choose a profile below in the same workflow. Each row runs independently on a GitHub-hosted Linux runner. The multiplayer profiles are workflow inputs handled directly by the packaged script. The other profiles are also entries in the planner.

| Suite | Profile | Evidence required |
| --- | --- | --- |
| gameplay | `26.3:fabric:desktop-lifecycle` | Repeated chest transfers under 150 ms outbound delay, language reloads, scale changes, interrupted drag, dimension round trip, death and respawn |
| gameplay | `26.3:fabric:desktop-load` | Six filled barrels, repeated GUI exchanges and sorts for at least 210 seconds, stock checks and idle cleanup |
| packaged | `capture-1.21.1-neoforge-window-controls` | Check shared textures, run the focused case and retain the original screenshots and report. Substitute `native-view`, `sophisticated` or `controller-baseline` for `window-controls` to inspect the native handoff, storage reflow or gamepad navigation. |
| packaged | `capture-1.21.1-fabric-sophisticated` | Retain the Fabric backpack and barrel captures for comparing native search and settings tooltips, compact layouts and scrollbar behavior with NeoForge. |
| packaged | `capture-1.21.1-neoforge-mouse-actions` | Check cursor drops, rapid slot clicks, drags between windows and world interaction boundaries in an integrated world. For Fabric use `suite=gameplay` and `profile=1.21.1:fabric:mouse-actions`. |
| packaged | `dedicated-mouse-1.21.1-neoforge-100` | Run the mouse actions on a separate loopback server with 100 ms of delay each way. Use `0` for a baseline or replace `neoforge` with `fabric`. The evidence includes the server observations, client results, matching Core archive hashes and measured transport delays. |
| packaged | `dedicated-mouse-1.21.1-neoforge-100-tweaks` | Run the dedicated Mouse Tweaks checks, including real wheel input, Shift drags, public API slots and crafting. The same delays and loaders are available. |
| packaged | `shared-mouse-1.21.1-neoforge-loss` | Two clients compete for a stack and the last eight spaces in another stack, drag, split, stow and reopen a shared chest and barrel. Choose `clean`, `delay` (100 ms each way), or `loss` (same delay plus 5% packet loss on the server TCP connection during gameplay). Substitute `fabric` for NeoForge. Check both player reports, `shared.json`, `latency.json` and, for loss, `queues.txt`. |
| packaged | `shelves-26.3-fabric-rei` | Use `shelves-MINECRAFT-LOADER-BROWSER` with a [supported combination](../docs/markdown/recipe-browser-shelves.md). Runs the corresponding packaged browser scenario and retains its screenshots, report and passing Core and Compatibility builds. Omitting the version selects 1.21.1. |
| packaged | `shelf-controllers` | Assemble the optional controller companion on all shelf targets. For gameplay use `26.3:fabric:controller-mods` or `26.3:neoforge:controller-mods`. |
| packaged | `atlas-1.21.1-neoforge` | Run the packaged AE2 atlas and retain its screenshots, controls, geometry and presentation manifest for visual inspection. Use `atlas-MINECRAFT-LOADER` for other AE2 targets. Follow a successful run with `review-atlas-RUN_ID` to check control bounds and create labeled sheets from that run. |
| packaged | `1.21.1:neoforge:mouse-tweaks` | Released input handling, cursor and item conservation, custom desktop slots and crafting output |
| packaged | `1.21.1:neoforge:mouse-tweaks-absent` | Packaged Core alone, no optional screen adapter, native pickup, return and Shift transfer to the hotbar |
| packaged | `26.3:fabric:controller-handoff` | Two simulated Controlify devices, disconnect during a pending action and fresh input after switching |
| packaged | `multiplayer` | Two real clients and a dedicated 26.3 Fabric server, competing clicks, delayed input, reconnect, death, travel and shared recipe access |
| packaged | `multiplayer-fly` | Two clients sharing a Create Fly toolbox on a dedicated 26.3 Fabric server. Verifies competing withdrawals and targeted settings on two schematicannons |
| packaged | `multiplayer-lootr` | Two clients loot one trapped chest on a dedicated 26.3 Fabric server. Checks per-player items, opener signals and both inventories after reopening |
| packaged | `multiplayer-client-only` | Modded client and server without SIU retain native menu behavior |
| packaged | `multiplayer-server-only` | Modded server and client without SIU retain native menu behavior |

The two desktop cases require source mode. For ATM10 use `1.21.1:neoforge:desktop-lifecycle` and `1.21.1:neoforge:desktop-load`. Their end markers and scope are checked in addition to the process exit code. For the load profile, read the `desktop-load-cost` and `desktop-load-idle` entries in the gameplay report. Times and heap samples are diagnostics. A different runner can produce different values.

Supply the profile for unit, startup, gameplay and packaged jobs. Native window switching and the player inventory heartbeat have separate cases named `native-view` and `native-player`. A fresh packaged job stages selected assemblies into an empty distribution and compares them with the loaded artifacts where supported. Select cases from the catalog. Unsupported combinations fail. There is no automatic full campaign. Each shared-ci runner has a 40-minute job limit and a 33-minute project step. Gameplay jobs time out at 30 minutes so a stalled launch can still produce diagnostics. Use the job summary to verify the exact checkout. Download the evidence artifact within five days for redacted diagnostics and reports. A PR may test a merge revision.

For the Classic Pipes editors choose `classicpipes-<version>` for Forge or NeoForge, or append `-fabric` for Fabric. Add `reference-` for the original screens. Supported versions are 1.20.1, 1.21.1, 1.21.11, 26.1.2 and 26.2. Only the hosted Classic Pipes Forge 1.20.1 fixture raises the Core and Compatibility loader to 47.4.29 to meet the mod’s minimum of 47.4.10. Controlify and ordinary builds keep 47.4.0.

### Retractable tabs on 1.21.1 NeoForge

Run `suite=packaged` and `profile=tabs-oritech-1.21.1` for the wide Details panel and the corner Help button. Substitute `actual`, `industrial`, `mekanism`, `neural`, `pnc`, `powah`, `refined` or `rftools` for the other pairs. Each profile opens two real block menus from the fixed sample in [TAB_SAMPLES](atm/client.py). The separate `capture-1.21.1-neoforge-sophisticated` profile exercises the Barrel and Limited Barrel I through the hosted screen path.

Compare the `-tabs-folded` and `-tabs-restored` screenshots (`-folded` and `-revealed` for Sophisticated). Look for gaps at the frame, stray slot overlays and controls that fail to return. Check the report for hover ownership, hidden input and unchanged window geometry. The tab profiles share the regular fixture setup and artifact checks. Use the original family profiles for machine behavior.

## Runner commands and selection

The commands below describe how the hosted runner operates. Keep test execution on GitHub, including live clients, servers and benchmarks.


The planner uses Python 3.10 or later. Hosted launchers use PowerShell 7, JDK 25 and the project's Gradle wrapper on Ubuntu. Client jobs install Mesa before starting Xvfb and save the active software renderer in the evidence. Dedicated server jobs run without a display. The first three commands only inspect files.

```powershell
python qa/focused.py
python qa/focused.py --list --target 26.3:neoforge
python qa/timing.py
```

The default comparison includes staged, unstaged, added, deleted and untracked paths against HEAD. Renames cover both names. Use `--base master` or a commit for a whole branch, or repeat `--path` for a specific change. Paths are relative to the repository root. A plan prints the triggering path, selected cases and expected serial game time. Local history takes precedence over estimates. Narrow profiles without timing data use a labeled broader estimate. Builds and fixture downloads add time.

* A shared feature normally gets one recent supported target. Version-specific files use that version. A Fabric Java source can also be compiled for a native loader. Repeat `--target` to check both. The project pins decide which integrations are available.
* Exact `--case` arguments override file selection. Repeat them in the order to run. `--list` shows valid names. The selector merges repeated recommendations and avoids launching a smaller Core regression when the same target already needs complete Core.
* Paths are hints. A generic desktop file contains many unrelated handlers. Inspect the changed methods before choosing cases. Unknown integrations, impossible targets and ambiguous tooling changes are reported for review. The runner will not launch a partially classified plan. Select the applicable cases explicitly and use the integration's own native driver where necessary.
* Documentation and unit test edits do not start games. For example, a controller model change can first use `./gradlew :controlify:model:test --tests '*WorkspaceSortGestureTest'`. API examples use `./gradlew verifyApiExamples`.

## Run the smallest relevant check

Use source mode for Core and ordinary integration changes. It invokes the development client on current sources and requests pinned optional fixtures. It skips distribution assembly and never claims packaged coverage.

```powershell
python qa/focused.py --path versions/native-shared/src/main/java/com/salts_inventory_update/internal/desktop/DesktopSortSlots.java --source --run
python qa/focused.py --case 26.3:fabric:window-controls --source --run
python qa/focused.py --case 1.20.1:fabric:toms --source --run
```

Use packaged mode for actual shipping archives, controller profiles, server isolation and specialist launchers. These examples run independent checks.

```powershell
python qa/focused.py --case 26.1.2:neoforge:sophisticated --run --max-minutes 5
python qa/focused.py --case 26.3:neoforge:ae2-drive --run
python qa/focused.py --case 1.20.1:forge:server-sophisticated --run
python qa/focused.py --case 26.3:neoforge:controller-mods --run
```

`--max-minutes` rejects plans above the estimated gameplay budget, including any case with no estimate. It does not interrupt a live game or hide skipped cases. The budget uses the total before potential reuse. Actual time can exceed the estimate.

The runner batches just the selected Gradle assemblies into one invocation and compares their exact bytes with `dist`. Missing, ambiguous or stale packages fail before a game opens. To intentionally rebuild the entire distribution, add `--refresh-dist` to the packaged command. **Gradle clears generated dist contents first, even if rebuilding fails.** Source checks avoid this cost. Direct launchers run serially under the existing runtime lock because clients share game resources and some servers use a fixed port.

The planner distinguishes Core, complete Core, sorting, key bindings, window controls, walls, Raised HUD movement and visibility, Mouse Tweaks, spatial transitions, scale and controls, settings, accessory integrations, browsers, Tom's pickup, Sophisticated, AE2 Drive, crafting CPU lifecycle, the full AE2 atlas and dedicated boots. `controller-standalone` omits Compatibility. `controller-baseline` includes it. `controller-mods` checks JEI and REI on the chosen 26.3 target. `controller-focused` is the existing target-specific group, which can run several profiles. Keep the native window uncovered for legacy mouse callback probes.

## Recheck existing results

```powershell
python qa/focused.py --case 1.20.1:fabric:toms --reuse-full ovh7 --reuse-only --run
```

Replace `ovh7` with a locally available full-validation campaign ID. Reuse is opt-in and limited to ordinary gameplay reports with verifiable inner evidence. The case, launcher arguments, target, production digests and current QA input fingerprints must match. The original verifier checks the archived sources, log, report, runtime copies, loader transformations, QA binaries and dependencies. Keep Python assertions enabled. If the proof is incomplete, `--reuse-only` stops without launching. Omitting it permits a fresh launch. Previous passes are marked `REVERIFIED` separately.

Every run writes a unique directory under `build/focused-qa`. Its `results.json` records source or packaged mode, commands, elapsed time and status. During execution create `stop.request` in that run's directory to halt at the next boundary. A failing case stops the run. Inspect its numbered log and the native fixture output. To continue, request only the cases that remain. A focused result cannot complete a release ledger.

For multiplayer latency, specific third-party windows, or publisher qualification, consult the drivers in `functional-tests/release-multiplayer`, `functional-tests/project-everything-regression` and `functional-tests/release-specialized`. Explicit full release testing still uses `tools/Run-FullReleaseValidation.ps1`. The [overhaul audit](../docs/markdown/overhaul-audit.md) describes measured costs and coverage.

Run the planner's own tests with `python -B -m unittest discover -s qa`. They do not launch Minecraft.

## 26.4 packaged clients

Run the two focused GitHub Actions profiles on a working branch.

```sh
gh workflow run remote.yml --ref BRANCH -f suite=packaged -f profile=mc26.4-fabric
gh workflow run remote.yml --ref BRANCH -f suite=packaged -f profile=mc26.4-neoforge
```

Each job runs the 26.4 Core, Compatibility and Controlify `assemble` tasks for one loader and stages the production JARs. The isolated client projects in `qa/patch-smoke` use those same files on 26.4 and 26.4.1. Check the SHA-256 list, the observed game versions, title-screen startup, inventory class loading and the separate desktop and native constructors for chests and crafting tables in the capture logs. These checks cover startup and linkage. They do not simulate a physical controller or exercise every optional third-party mod.
