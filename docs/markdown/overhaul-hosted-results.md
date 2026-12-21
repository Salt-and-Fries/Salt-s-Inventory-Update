# Hosted Minecraft follow-up to the overhaul

GitHub-hosted Ubuntu runners exercised the [production revision](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/commit/ac1a80d1dcdc9b534aafc42a453dd8565157e4da) on `overhaul`. Client cases used Xvfb and software rendering. The runs used the branch checkout, with no PR merge commit. The [overhaul audit](overhaul-audit.md#live-minecraft-follow-up-after-the-hosted-runner-migration) explains the fixes, risks and manual checks. No local game, server, build, benchmark or test was used for this campaign.

Across the four revisions below, **all 44 distinct workflow selections have a successful run**. The 55 runs include 46 successes, eight failures with subsequent fixes, and one superseded push validation. The 44 selections include 37 client jobs, one dedicated server job and six build, unit, regression or benchmark jobs. Some jobs launch multiple clients. These are the release and follow-up runs used for this report. Earlier exploratory attempts are outside the tables.

## Release and gameplay results

- The [aggregate build](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50878817754) completed Gradle in 20 min 57 s. Of 461 tasks, 460 executed and one was up to date. JUnit reported 2,884 executions, zero skips, zero errors and zero failures. Test methods repeated across targets count separately. The release metadata suite ran 12 tests. Both retained reports, `integrity.json` and `metadata.json`, passed for all 36 production JARs across Core, Compatibility and Controlify. The build verified the combined archive, checksums, licenses, absence of QA code, actual consumer classpaths, native symbols and current API consumers.
- The [push workflow](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50878808463) ran 29 Python checks, confirmed 116 public types were synchronized with the reference, checked source parity, ran 341 Fabric JUnit cases and built 26.3 Fabric and NeoForge Core. Separate regression, Compatibility and recipe jobs recorded 423, 69 and 15 JUnit executions respectively. These overlap the aggregate build.
- All 12 complete Core profiles passed across six Minecraft families and both loaders for each family. They recorded **8,136 passing checks**, excluding observations and captures. Both 1.20.1 runs reported 673 passes each and the other ten reported 679 each. Every profile recorded the guide reaching its final line and both creative tab hit tests. In-game measurements ranged from 163.1 to 171.5 seconds, totalling 33.3 minutes across parallel runners. These exclude the hosted queue, setup and compilation.
- Eleven further client runs recorded 647 passing checks across the native view, AE2, Tom’s Storage, both legacy Sophisticated packs, Trinkets, recipe browsers and a Forge launch with Compatibility but no integration. The dedicated NeoForge server launched the packaged Core alone. The two Sophisticated jobs include ordinary block distribution inside a backpack following the item-type check.
- The 26.3 controller cases include Fabric without Compatibility, NeoForge with both companions and Fabric with JEI and REI. The 1.20.1 Forge keyboard callback and 26.3 NeoForge furnace wheel exposed test fixture failures on this revision. The tables retain those results separately from subsequent controller runs.

## Controller follow-up

The subsequent commits changed the controller QA harness, verification tooling and documentation. The production sources and release inputs stayed at the version tested by the aggregate build. The tables show the actual checkout used for each run. A bundled job that stopped on a failed stage is marked as a failure even if earlier stages passed.

- On legacy clients, the X11 fixture exercises the real callback for both a keyboard transition and independent mouse movement. The checks require virtual cursor focus to survive the first event and ordinary mouse control to take precedence on the second. Three identical motion observers were consolidated.
- The 26.1.2 QA adapter uses the screen field present on that version. The wheel test waits for the closing animation to leave the screen before pointing back at the furnace. A separate test observes the actual blend value to inspect the incoming and outgoing native panes during a crossfade. It still requires both panes in the same frame and the outgoing pane to disappear afterwards.
- For Fabric 1.20.1, 1.21.1 and 1.21.11, gameplay alone did not establish which production bytes were loaded. The client now records the actual path of Loom’s remapping input. The verifier checks native dependencies, reproduces the loader’s remapping and compares each processed archive member. On clean runners Loom used the root project cache instead of the assumed module cache. Each Fabric run verified 16 archives. The comparisons covered 4,174 members for 1.20.1, 3,919 for 1.21.1 and 3,478 for 1.21.11.

The 28 controller scenarios in successful jobs produced 7,865 passing records. Each loader on 26.3 passed all six additional controller scenarios with 637 passing records per loader. The packaged jobs tested real Minecraft clients with Controlify, including controller-only integration and both supporting JARs installed together. The totals count repeated assertions and do not describe unique requirements.

The catalog groups the 26.x public API and wheel checks under `controller-focused`. On 26.3 that group also runs playtest fixes, status tray, crafting and wheel stability. It complements the complete Core and controller baseline cases.

## Measurements and limits

The [hosted microbenchmarks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879408851) compared the existing synthetic 4,096-slot checks at 8,386,560 pair comparisons versus 4,096 set insertions. The medians on this runner were 5,857.2 and 186.1 microseconds. The label probe produced 19,982,000 and 2,048 labels per 1,000 lookups. The zero-provider HUD probe reported 0 bytes per operation. These model comparisons do not measure the change in Minecraft frame rate. The new layout work bounds ordinary creative category copies to 45 per displayed page and avoids repeated wrapping for unchanged guide layouts. Filtered searches still scan candidates.

Remaining diagnostics include two deprecation warnings for JEI 15.20’s tooltip API, JOML’s use of Unsafe and Gradle native-access warnings. No warnings were suppressed. Some runner IPs received Maven HTTP 429 during dependency setup. Retries used identical commits and are marked by attempt in the tables. Initial setup failures are excluded from the pass counts.

These runs do not cover every scenario in the release catalog. Examples outside this campaign include the AE2 CPU and gallery suites, the full dedicated-server matrix and the historical specialized release variants. The separate historical CPU proof still assumes a module-local Loom cache and needs a fresh qualification before reuse. Automated controller input used real clients and synthetic devices. For a manual pass, switch two physical gamepads during a drag, change languages and resource packs with Help open, revoke a second player’s access during a recipe preview and reconnect under latency. Compare storage, inventory and cursor counts after each action. On a Create pack, verify one native close packet for the native stock request and none from the hosted copy. See [residual risks](overhaul-audit.md#residual-risk-and-manual-verification) for more detail.

## Production revision and release checks

[Commit `ac1a80d1`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/commit/ac1a80d1dcdc9b534aafc42a453dd8565157e4da) ran the following jobs in [Remote validation](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/blob/ac1a80d1dcdc9b534aafc42a453dd8565157e4da/.github/workflows/remote.yml). For completed attempts the branch SHA, project step and runner’s evidence receipt were checked.

| GitHub run | Result | Reported evidence |
| --- | --- | --- |
| [benchmarks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879408851) | success | HUD, window ordering, slot and label probes |
| [build](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50878817754) | success | 2,884 JUnit executions, 0 skipped |
| [compatibility](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50878926987) | success | 69 JUnit executions, 0 skipped |
| [gameplay 1.20.1:fabric:browser-jei](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879302297) | success | 51 passed checks, guide scroll, 27.1 s in harness |
| [gameplay 1.20.1:fabric:browser-rei](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879295074) | success | 54 passed checks, guide scroll, 28.0 s in harness |
| [gameplay 1.20.1:fabric:complete-core](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879022542) | success | complete Core, 673 passed checks, guide scroll, search and inventory tabs, 163.6 s in harness |
| [gameplay 1.20.1:fabric:toms](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879058992) | success | 89 passed checks, 51.0 s in harness |
| [gameplay 1.20.1:forge:complete-core](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879028476) | success | complete Core, 673 passed checks, guide scroll, search and inventory tabs, 168.1 s in harness |
| [gameplay 1.20.1:forge:extension-empty](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879065825) | success | 20 passed checks, 19.2 s in harness |
| [gameplay 1.21.1:fabric:browser-rei](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50878933185) | success | 51 passed checks, guide scroll, 31.3 s in harness |
| [gameplay 1.21.1:fabric:complete-core](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879096321) | success | complete Core, 679 passed checks, guide scroll, search and inventory tabs, 163.6 s in harness |
| [gameplay 1.21.1:neoforge:browser-emi](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879310138) | success | 49 passed checks, guide scroll, 27.2 s in harness |
| [gameplay 1.21.1:neoforge:complete-core](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879103000) | success | complete Core, 679 passed checks, guide scroll, search and inventory tabs, 163.1 s in harness |
| [gameplay 1.21.11:fabric:complete-core](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879115016) | success | complete Core, 679 passed checks, guide scroll, search and inventory tabs, 171.4 s in harness |
| [gameplay 1.21.11:neoforge:complete-core](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879124119) | success | complete Core, 679 passed checks, guide scroll, search and inventory tabs, 166.0 s in harness |
| [gameplay 26.1.2:fabric:complete-core](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879214758) | success | complete Core, 679 passed checks, guide scroll, search and inventory tabs, 171.5 s in harness |
| [gameplay 26.1.2:neoforge:complete-core](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879222393) | success | complete Core, 679 passed checks, guide scroll, search and inventory tabs, 163.5 s in harness |
| [gameplay 26.2:fabric:complete-core](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879197970) | success | complete Core, 679 passed checks, guide scroll, search and inventory tabs, 168.1 s in harness |
| [gameplay 26.2:neoforge:complete-core](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879205976) | success | complete Core, 679 passed checks, guide scroll, search and inventory tabs, 163.3 s in harness |
| [gameplay 26.3:fabric:complete-core](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879009350) | success | complete Core, 679 passed checks, guide scroll, search and inventory tabs, 167.4 s in harness |
| [gameplay 26.3:fabric:native-view](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879386257) | success | 95 passed checks, 49.7 s in harness |
| [gameplay 26.3:neoforge:ae2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50878913871) | success | 47 passed checks, 34.2 s in harness |
| [gameplay 26.3:neoforge:complete-core](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879015989) | success | attempt 3, complete Core, 679 passed checks, guide scroll, search and inventory tabs, 167.2 s in harness |
| [packaged 1.20.1:fabric:sophisticated](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50878940849) | success | 72 passed checks, 41.8 s in harness |
| [packaged 1.20.1:fabric:trinkets](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879317180) | success | 47 passed checks, 32.5 s in harness |
| [packaged 1.20.1:forge:controller-baseline](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879052008) | failure | No native warp echo on X11 |
| [packaged 1.20.1:forge:sophisticated](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50878824437) | success | 72 passed checks, 39.3 s in harness |
| [packaged 26.3:fabric:controller-mods](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50878844858) | success | mod-compat 236, mod-compat 243 controller passes |
| [packaged 26.3:fabric:controller-standalone](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50878831624) | success | 2208 controller passes |
| [packaged 26.3:neoforge:controller-baseline](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50878838206) | success | 2209 controller passes |
| [packaged 26.3:neoforge:controller-focused](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879045644) | failure | Furnace wheel reopen timed out |
| [packaged 26.3:neoforge:server-core](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879392453) | success | attempt 2, packaged server passed |
| [regression](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50878920405) | success | 423 JUnit executions, 0 skipped |
| [unit 26.3:fabric:RecipeTransferTest](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50879399501) | success | 15 JUnit executions, 0 skipped |
| [validate](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50878808463) | success | 341 JUnit executions, 0 skipped |

## Native cursor and wheel fixtures

[Commit `fb98eeff`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/commit/fb98eeffb256e0650220b00bb32fe9346b731d82) ran the following jobs in [Remote validation](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/blob/fb98eeffb256e0650220b00bb32fe9346b731d82/.github/workflows/remote.yml). For completed attempts the branch SHA, project step and runner’s evidence receipt were checked.

| GitHub run | Result | Reported evidence |
| --- | --- | --- |
| [packaged 1.20.1:fabric:controller-baseline](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50881925238) | failure | The 1.20.1 client finished. Native remap verification failed. |
| [packaged 1.20.1:forge:controller-baseline](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50881919391) | success | feature-parity 180 controller passes |
| [packaged 1.21.1:fabric:controller-baseline](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50881932152) | failure | The 1.21.1 client finished. Native remap verification failed. |
| [packaged 1.21.1:neoforge:controller-baseline](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50882022136) | success | feature-parity 183 controller passes |
| [packaged 1.21.11:fabric:controller-baseline](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50882013832) | failure | The 1.21.11 client finished. Native remap verification failed. |
| [packaged 1.21.11:neoforge:controller-baseline](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50881938641) | success | feature-parity 183 controller passes |
| [packaged 26.1.2:fabric:controller-focused](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50882028373) | failure | QA used the wrong screen accessor for 26.1.2. Minecraft did not launch. |
| [packaged 26.2:neoforge:controller-focused](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50882033821) | success | public-api 81, wheel-polish 120 controller passes |
| [packaged 26.3:fabric:controller-focused](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50882040366) | failure | attempt 2, the controller test sampled the first crossfade frame too soon. |
| [packaged 26.3:neoforge:controller-focused](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50881912563) | failure | attempt 2, the controller test sampled the first crossfade frame too soon. |
| [validate](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50881891406) | success | 341 JUnit executions, 0 skipped |

## Fabric remap and 26.1.2 screen binding

[Commit `affe1a84`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/commit/affe1a84c7a5c1a9da684b142f94fa9b16574f5e) ran the following jobs in [Remote validation](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/blob/affe1a84c7a5c1a9da684b142f94fa9b16574f5e/.github/workflows/remote.yml). For completed attempts the branch SHA, project step and runner’s evidence receipt were checked.

| GitHub run | Result | Reported evidence |
| --- | --- | --- |
| [packaged 1.20.1:fabric:controller-baseline](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50883769564) | success | feature-parity 180 controller passes |
| [packaged 1.21.1:fabric:controller-baseline](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50883777304) | success | feature-parity 183 controller passes |
| [packaged 1.21.11:fabric:controller-baseline](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50883783152) | success | feature-parity 183 controller passes |
| [packaged 26.1.2:fabric:controller-focused](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50883789084) | success | public-api 81, wheel-polish 120 controller passes |
| [packaged 26.1.2:neoforge:controller-focused](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50883796062) | success | public-api 81, wheel-polish 120 controller passes |
| [validate](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50883756215) | cancelled | Superseded by next push, no pass counted |

## 26.3 crossfade timing

[Commit `7512cde7`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/commit/7512cde72197bb193510dfeb239f1e10336ce0ec) ran the following jobs in [Remote validation](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/blob/7512cde72197bb193510dfeb239f1e10336ce0ec/.github/workflows/remote.yml). For completed attempts the branch SHA, project step and runner’s evidence receipt were checked.

| GitHub run | Result | Reported evidence |
| --- | --- | --- |
| [packaged 26.3:fabric:controller-focused](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50884593857) | success | crafting-qol 107, playtest-fixes 159, public-api 81, status-tray 55, wheel-polish 120, wheel-stability 115 controller passes |
| [packaged 26.3:neoforge:controller-focused](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50884587831) | success | crafting-qol 107, playtest-fixes 159, public-api 81, status-tray 55, wheel-polish 120, wheel-stability 115 controller passes |
| [validate](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/50884577753) | success | 341 JUnit executions, 0 skipped |
