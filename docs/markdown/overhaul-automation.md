# Automated gameplay and recovery checks

This follow-up to the [overhaul audit](overhaul-audit.md) covers the work after `d61f171d`. All execution used GitHub-hosted Linux runners. The [workflow instructions](../../qa/README.md) explain how to run a single case. Each integration has a representative configuration. The selection exercises different behaviors and loader families without expanding every subset of installed mods.

## Outcome

All 32 selected suites and profiles had a successful GitHub run across the revisions in this report. These comprise 26 live or packaged profiles plus validation, build, regression, compatibility, benchmarks and one separately selected fixture file. The ledger through `d2318480` has 60 run IDs, 55 successful, three failed and two superseded. Four successes required a second attempt on the same commit. Every failed or superseded profile has a successful later run. No failed attempt counts as a pass.

* [All-version build on the last gameplay change](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50897755026) checked 36 production JARs, both API consumers, release integrity and metadata. It reported 2,937 JUnit executions, zero failures, zero errors and zero skips, plus 12 archive tests.
* [Expanded regression on the CI follow-up](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50899790662) reported 440 JUnit executions with zero skips and 209 standalone fixture tests. The latter covered 32 input and inventory cases, 25 archive and observation cases, 144 specialized fixtures and eight wheel tests. [Compatibility](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50899798584) reported 69 JUnit executions. The suites overlap.
* [Dedicated multiplayer](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50898136675) passed 57 checks. The [client-only](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50897824747) and [server-only](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50897830353) installations passed 22 and 18 checks respectively.
* Some integration coverage ran only on the starting revision. All newly written interaction tests ran successfully after their corresponding code changes. This is a targeted follow-up to the [earlier hosted campaign](overhaul-hosted-results.md). It does not certify every possible mod pack.

## Defects and changes

| Priority | Component | Cause, change and evidence |
| --- | --- | --- |
| High | Core server, all six Minecraft versions | A throwing close hook could stop bulk teardown, strand other item-source locks and obscure the first error. The shared `SessionCleanup` runs independent cleanup actions, retains the first failure and attaches later failures. The owner map is released even on failure. Tests force two removal failures, check exact exception identity and suppression order, and close again to catch duplicate removal. |
| High | Core server, inventory cursor | A detached menu could retain a copy of the canonical player cursor after accepting a clear request. Its removal could settle the same items twice. Cleanup verifies the mirror is empty before invoking removal, including for discarded incoming sessions. If clearing fails, removal is unsafe. The server releases the lock and reports the fault. A broken third-party menu may still need its author to repair its own cleanup. |
| High | Core server, reentrant callbacks | Bulk close took a snapshot while callbacks could create another session. The new session could outlive disconnect or world replacement. During the synchronous teardown the owner rejects new opens, including mounts and companion windows. A late registration is discarded before acquiring a lock. Nested teardown cannot lift the guard. Tests use a removal hook that attempts real registration and verify the existing owner remains locked until the hook finishes. Normal single-window transitions still work. |
| Medium | Spatial GUI test | Short closing surfaces stopped drawing before a software renderer could collect six samples. Five cases recorded only four or five frames. Configure 900 ms for the measured close and interrupted opening, interrupt at 310 ms, then restore 350 ms for the other cases. Keep the sample minimum and continuity checks. Require a real closing pass and an opening sample before interruption. Save per-frame data with the reports. This changes the test configuration only. It measures continuity at the specified speed and cannot certify six frames at 350 ms. |
| Medium | CI and regression fixtures | Windows-only launcher paths, classpath separators and a top-level Windows file-lock import prevented Linux execution. Discover the selected JDK on PATH, use platform separators, load the Windows import only where the lock is needed and install pinned test dependencies. The regression job fails on empty or skipped fixture groups. The parity assertion now recognizes cleanup in the lock-release path and requires the cursor guard. |
| Medium | Build reliability | Maven Central redirects through the Gradle Plugin Portal returned HTTP 429 for transitive dependencies. GitHub runners try the loader repositories for their groups and a Central mirror including parent metadata before the portal. The AE2 server and controller checks succeeded on the next attempt at their respective commits. Project-level Central lookups for Mixin and MixinExtras later hit the same limit. Two source launches succeeded on retry. The Tom’s Storage pickup case moved to a new revision that redirects the loader plugins’ project-level Central requests as well. The change reduces exposure to redirect throttling, with an extra repository lookup for some misses. |
| Medium | Evidence | Dedicated multiplayer used a separate launcher. GitHub can now run it headlessly and keep filtered evidence, including the exact subjects and named checks. The report must show real command results. The focused planner requires the requested terminal and backpack interaction markers on new and reused evidence. Controller handoff has a distinct scope. The two desktop source profiles require the expected scope and completion marker. |

This follow-up did not change API 7 or the multiplayer protocol. The production changes are confined to server ownership and cleanup. No release dependency was added.

## What the tests exercise

* **Core and API.** A deterministic workload executes 1,024 transfer operations with aliases, partial stacks and variable destination order. Another 256 seeded cases interleave crafting and cooking previews, competing ingredients, stale inputs and rollback. Additional tests cover bounded large sorts, a throwing extraction callback and retry, failed synchronization during replacement, and retained locks. The modern synchronizer fixture checks that the preceding menu survives, the incoming one is removed once and a retry works. The legacy networking path has separate startup behavior.
* **Live client.** A real 26.3 Fabric client reloads language resources in both directions, adjusts GUI scale, checks the retained guide page and current layout, and performs 32 delayed chest transfers without reseeding. It interrupts a drag, travels to the Nether and back, dies, respawns and transfers again. The load case fills six barrels, moves items by GUI clicks and invokes real sorting. It compares stock and session identity on both sides, checks viewer counts and waits 100 ticks after close.
* **Dedicated server.** Two separate Minecraft clients race for the same stock. The fixture delays outbound traffic, tracks typed item components and checks what the server actually stores or drops. It reconnects the owner, invalidates a source, respawns and changes dimensions. A second phase previews a crafting table twice from a shared barrel, cancels once, then moves just one player out of range. It checks the preview, both inventories, the surviving viewer, remaining stock and dropped items. Separate client-only and server-only installations must preserve vanilla transfers and reopen behavior.
* **Compatibility.** Tom’s Storage tests typing in the search field, holding the query across a language change, searching in the other language, restoring the original and checking backing stock. Separate clicks cover both terminals. Sophisticated Backpacks reuses the items left by a real drag through a settings round trip. It checks the backing-item lock and moves one item after returning, with independent client and server counts. The other cases include Curios, recipe-browser integration, the AE2 atlas and CPU cancellation, Mouse Tweaks, Raised, spatial transitions, native inventory synchronization, settings and dedicated integrations.
* **Controlify.** The test drives two simulated devices with distinct identities through the upstream controller event path. It disconnects the first during a pending selection, switches with controls held and verifies that only fresh input takes effect. Independent tests also cover controller wheel asset generation and observation of completed frames.

## Measurements and interpretation

* In [the first sustained run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50895939252) the client completed 216 sorts in 212.783 seconds. At the post-sort sample points the median frame duration was 2.11 ms and the 95th percentile was 4.31 ms. The corresponding samples of the server’s rolling average tick duration were 1.16 ms and 2.84 ms. The peak sampled used heap was 732 MB and the idle reading was 487 MB. These samples cannot establish an all-frame percentile, leak freedom or hardware performance.
* In [the first repeated-use run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50894581598) the 32 cycles took 51.199 seconds, 1,024 client ticks and 1,024 server ticks. The delay applied to 1,175 outbound writes including routine traffic. The write count includes more than inventory operations. The configured delay was 150 ms in one direction.
* On [the subsequent load run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50897958275) after the reentrant-close fix, 222 sorts completed in 212.409 seconds. The frame samples were 2.24 ms at the median and 3.44 ms at the 95th percentile. The sampled server rolling averages were 1.06 ms and 1.90 ms. Used heap changed from 514 MB to 674 MB after the idle check, with an 863 MB sampled peak. Garbage collection was left to the JVM. [The matching lifecycle run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50897779542) completed 32 cycles in 53.637 seconds.
* The [headless benchmark](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50895951412) measured 8,386,560 pair comparisons versus 4,096 set insertions for 4,096 distinct synthetic slots. Median times were 6,653 and 191 microseconds. This compares algorithms already present at the start of this work. No gameplay speedup is attributed to the new tests.
* At the first successful hosted runs, launcher time was 387 seconds for lifecycle, 566 seconds for load and 86 seconds for handoff. The source timings include Gradle preparation inside the launcher. The packaged timing excludes assembly. Queueing, environment setup, cache misses and retries can change total job time. The planner uses these observations as estimates only.

## Coverage limits

1. Hardware disconnects, driver quirks, rumble, physical stick drift and subjective feel require real controllers. With two physical pads, hold a selection, disconnect the active device and release on the other. Check that no choice commits until a fresh press. Repeat while editing a search field and during a recipe preview.
2. Vanilla access loss is reproducible by distance. For a specific claims plugin, revoke one user’s permission without moving either player during a preview, then try to transfer. Check that the other viewer remains usable and that every item is accounted for. A deterministic delay does not simulate loss, reordering or an internet outage.
3. Software-rendered frames and translation checks exercise real rendering and interaction paths. Inspect clipping, contrast and animation feel with the intended resource pack, GUI scale, resolution and GPU. Try a short close followed by an immediate reopen. For longer performance studies repeat identical saves and settings, profiling every frame and collecting allocation traces over time.
4. Throwing menu and synchronization callbacks use deterministic in-process fixtures. A live, arbitrary third-party menu can have additional side effects. To check one, force its opening or removal hook to fail on a private test world, verify the original menu and backing slot and then open it again. The desktop can release its own state, but cannot repair data already corrupted inside another mod.

## Run ledger

This ledger separates starting-revision coverage from runs after changes. Each result is linked to the workflow that produced it. A passed record can represent a stage or an assertion. JUnit counts can repeat the same test against different versions. Neither column is a unique-feature count. The controller counts come from its verifier. Times in the evidence column measure the in-game harness where available and exclude compilation and queueing.

Each completed job was checked against the repository, branch, full commit, project step and uploaded result receipt. The runner filters logs and retains evidence for a limited time. Superseded jobs do not count as passes. The push workflow validates the planner, API reference, parity rules, Fabric JUnit and both 26.3 core archives. The separate build workflow runs all Gradle build and check tasks, archive integrity, consumer and release metadata checks.

### Representative compatibility and native behavior on the starting branch

[Commit `d61f171d`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/commit/d61f171d47b1814526ecd3ff8ece0a43a0e7d914)

| GitHub Actions job | Result | Evidence |
| --- | --- | --- |
| [gameplay 26.3:fabric:native-player](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50893538664) | success | 16 passed records, 22.8 s in harness |
| [packaged 1.20.1:fabric:mouse-tweaks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50893358670) | success | 91 passed records |
| [packaged 1.20.1:fabric:server-toms](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50893532707) | success | dedicated server |
| [packaged 1.20.1:fabric:toms-pickup-both-terminals](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50893450115) | success | 42 passed records, 23.7 s in harness |
| [packaged 1.21.1:fabric:ancient-rei](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50893545174) | success | 36 passed records |
| [packaged 1.21.1:neoforge:curios](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50893435102) | success | 67 passed records, 23.7 s in harness |
| [packaged 1.21.1:neoforge:server-sophisticated](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50893518810) | success | dedicated server |
| [packaged 26.2:fabric:raised-with-mouse-tweaks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50893442961) | success | 204 passed records, 32.1 s in harness |
| [packaged 26.3:fabric:complete-spatial](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50893352186) | failure | Five frame-count failures during short close animations |
| [packaged 26.3:fabric:config-entrypoint](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50893427722) | success | 9 passed records |
| [packaged 26.3:neoforge:ae2-atlas](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50893339616) | success | 40 AE2 containers, 6 passed records, 633.6 s in harness |
| [packaged 26.3:neoforge:ae2-cpu-lifecycle](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50893345845) | success | CPU submission, cancellation and server confirmation, 5 passed records, 48.6 s in harness |
| [packaged 26.3:neoforge:server-ae2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50893525908) | success | attempt 2, dedicated server |

### Session cleanup and two live clients

[Commit `05b74103`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/commit/05b7410358c858c8db256053bf086bd5e954ca9b)

| GitHub Actions job | Result | Evidence |
| --- | --- | --- |
| [gameplay 1.20.1:forge:complete-core](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50894109193) | success | 673 passed records, 165.8 s in harness |
| [gameplay 1.21.1:neoforge:complete-core](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50894124903) | success | 679 passed records, 166.6 s in harness |
| [gameplay 26.3:fabric:complete-core](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50894117145) | success | 679 passed records, 167.9 s in harness |
| [packaged multiplayer](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50894103126) | success | 51 checks, first two-client fixture |
| [validate](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50894080891) | failure | Source parity still required the old direct call |

### First lifecycle, controller, and one-sided installations

[Commit `060a3491`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/commit/060a3491687a9110c2cbb7e64b89b457cfe0a7a7)

| GitHub Actions job | Result | Evidence |
| --- | --- | --- |
| [gameplay 1.20.1:fabric:complete-core](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50894636333) | success | 673 passed records, 164.7 s in harness |
| [gameplay 26.3:fabric:desktop-lifecycle](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50894581598) | success | 32 delayed transfers, reloads, travel and respawn, 551 passed records, 90.6 s in harness |
| [gameplay 26.3:neoforge:complete-core](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50894630327) | success | 679 passed records, 172.1 s in harness |
| [packaged 26.3:fabric:controller-handoff](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50894586994) | success | attempt 2, 36 passes, 35 unique names |
| [packaged multiplayer-client-only](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50894593638) | success | 22 client-only checks |
| [packaged multiplayer-server-only](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50894600996) | success | 18 server-only checks |
| [regression](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50894575865) | success | 436 JUnit executions, 0 skipped |
| [validate](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50894559164) | success | 348 JUnit executions, 0 skipped |

### Load, Spatial and dependency resolution

[Commit `7149dd8d`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/commit/7149dd8d633d2a6319617d03dc1d9254570f1a8f)

| GitHub Actions job | Result | Evidence |
| --- | --- | --- |
| [benchmarks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50895951412) | success | Synthetic scaling, lookup and allocation probes |
| [build](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50895932471) | superseded | Replaced by the next push |
| [compatibility](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50895956880) | success | 69 JUnit executions, 0 skipped |
| [gameplay 26.3:fabric:desktop-load](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50895939252) | success | 216 sorts in 212.8 s, 1097 passed records, 238.5 s in harness |
| [packaged 26.3:fabric:complete-spatial](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50895944931) | success | 7–14 frames per close and interrupted opening, 293 passed records, 148.8 s in harness |
| [validate](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50895922207) | superseded | Replaced by the next push |

### Two viewers with a recipe in progress and portable fixtures

[Commit `18f9b1f1`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/commit/18f9b1f1523b40130105c807f40aad2e06d672e4)

| GitHub Actions job | Result | Evidence |
| --- | --- | --- |
| [packaged multiplayer](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50896136305) | success | 57 checks including recipe access loss |
| [regression](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50896130875) | success | 209 standalone fixtures, 436 JUnit executions, 0 skipped |
| [validate](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50896122679) | success | 348 JUnit executions, 0 skipped |

### Reentrant teardown, terminal search and backpack settings

[Commit `6d382ded`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/commit/6d382ded646a5ec0dac4ff6aee2b80ef1f4e4169)

| GitHub Actions job | Result | Evidence |
| --- | --- | --- |
| [build](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50897755026) | success | 36 JARs, both consumers, 12 archive tests, metadata and integrity, 2937 JUnit executions, 0 skipped |
| [gameplay 1.20.1:forge:complete-core](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50897813172) | success | 673 passed records, 161.3 s in harness |
| [gameplay 1.21.1:neoforge:complete-core](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50897966844) | success | attempt 2, Retried after Maven HTTP 429, 679 passed records, 162.0 s in harness |
| [gameplay 26.3:fabric:desktop-lifecycle](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50897779542) | success | attempt 2, 32 transfers and 1,227 delayed writes, 551 passed records, 92.3 s in harness |
| [gameplay 26.3:fabric:desktop-load](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50897958275) | success | 222 sorts in 212.4 s, 1127 passed records, 234.8 s in harness |
| [gameplay 26.3:fabric:native-player](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50898365814) | success | 16 passed records, 23.0 s in harness |
| [gameplay 26.3:neoforge:complete-core](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50897818762) | success | 679 passed records, 179.2 s in harness |
| [packaged 1.20.1:fabric:toms](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50897761506) | success | Search, two language reloads and stock, 113 passed records, 53.2 s in harness |
| [packaged 1.20.1:fabric:toms-pickup-both-terminals](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50898358682) | failure | Maven Central HTTP 429 before launch. Repeated on d2318480. |
| [packaged 1.21.1:neoforge:curios](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50898351553) | success | 67 passed records, 21.9 s in harness |
| [packaged 1.21.1:neoforge:sophisticated](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50897768673) | success | Backpack stock and held-item lock checked after settings, 81 passed records, 38.9 s in harness |
| [packaged 26.3:fabric:complete-spatial](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50898150367) | success | Repeat after teardown changes, 7–15 samples with no discontinuities, 293 passed records, 147.5 s in harness |
| [packaged 26.3:fabric:controller-handoff](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50897806927) | success | 36 passes, 35 unique names |
| [packaged 26.3:neoforge:ae2-cpu-lifecycle](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50898344683) | success | 5 passed records, 48.0 s in harness |
| [packaged multiplayer](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50898136675) | success | 57 checks with real clients and a dedicated server |
| [packaged multiplayer-client-only](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50897824747) | success | 22 client-only checks |
| [packaged multiplayer-server-only](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50897830353) | success | 18 server-only checks |
| [regression](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50898143562) | success | 209 standalone fixtures, 440 JUnit executions, 0 skipped |
| [unit functional-tests/release-specialized/test_ae2_cpu_status_data.py](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50897774418) | success | 6 AE2 CPU fixture tests |
| [validate](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50897742108) | success | 350 JUnit executions, 0 skipped |

### Repository resolution for Gradle subprojects and launcher timing

[Commit `d2318480`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/commit/d231848007cb1908ef6da1137489233755e33f35)

| GitHub Actions job | Result | Evidence |
| --- | --- | --- |
| [benchmarks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50899809512) | success | Algorithm, lookup and allocation probes |
| [compatibility](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50899798584) | success | 69 JUnit executions, 0 skipped |
| [packaged 1.20.1:fabric:toms-pickup-both-terminals](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50899783490) | success | 42 passed records, 25.1 s in harness |
| [regression](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50899790662) | success | 209 standalone fixtures, 440 JUnit executions, 0 skipped |
| [validate](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50899773715) | success | 350 JUnit executions, 0 skipped |
