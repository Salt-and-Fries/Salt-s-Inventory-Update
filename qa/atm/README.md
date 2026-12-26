# ATM client pack staging

This fixture reconstructs the two CurseForge **client** exports on a [GitHub-hosted Linux runner](https://docs.github.com/en/actions/reference/workflows-and-actions/variables). It stops before installing Minecraft, NeoForge, SIU or a test harness.

| Export | Minecraft | NeoForge | Manifest files | Overrides¹ | Staged mod JARs | Shader / resource ZIPs |
| --- | --- | --- | ---: | ---: | ---: | ---: |
| [ATM10 8.8](https://www.curseforge.com/minecraft/modpacks/all-the-mods-10/files/10433859) | 1.21.1 | 21.1.268 | 498 | 4,002 | 494 | 4 / 1 |
| [ATM11 1.0.0](https://www.curseforge.com/minecraft/modpacks/all-the-mods-11/files/10472650) | 26.1.2 | 26.1.2.130 | 324 | 3,292 | 317 | 6 / 1 |

¹ Counts exclude directories. ATM10 supplies one additional JAR in its overrides. The counts include both copies of CC: Tweaked.

For [same-runner measurements](../../compatibility/atm/pack-performance.md)
use the `packaged` suite with `timing-atm10` or `timing-atm11`. Each job uses a
fresh install for each participant. The original measures world and inventory
only. The desktop still runs the entire pack profile.

## Hosted job contract

Use Python 3.11+ in the checked-out repository. Each run requires two new, disjoint absolute paths below `RUNNER_TEMP`. Pass `atm10` or `atm11` as the pack selector. For example, the ATM10 step runs

```bash
python -B -m qa.atm.pack atm10 \
  --game-dir "$RUNNER_TEMP/atm10/game" \
  --report "$RUNNER_TEMP/atm10/staging.json"
```

The job needs about 1.93 GB for ATM10 or 1.38 GB for ATM11 during staging, plus space for Minecraft, build artifacts and runtime data. These estimates include the compressed export, extracted overrides and downloads. Run one pack per job. The downloader streams at most four files concurrently, allows four attempts for a transient failure and stops on forbidden content or integrity errors. Each request has a 90-second socket timeout. Apply a workflow timeout too.

The game directory appears only after verification. Keep it on the same runner for the launch step. Preserve scripts, settings, bundled packs and overrides for both the baseline and SIU runs. Use independent game directories so generated state cannot leak between runs. Add only the target SIU JARs and any explicitly documented harness to the SIU run. A baseline must have the same harness and pack settings.

Upload only `staging.json` from this step, including on failure. Never cache or publish the pack tree, downloads, third-party JARs, original exports, launcher credentials, private configs or saves. No CurseForge API key or user game directory is needed. If upstream access fails, record the file ID and stop. Do not substitute a newer release or omit a file.

A successful report contains `status=staged`, event SHA, versions, export identity, module candidates, expected modules, file counts and verified download bytes. Compare the SHA with the actual checkout. `observedModules` remains null because staging cannot confirm loader selection or SIU activation. Keep launch and gameplay results separate. Use [the focused hosted unit profile](../README.md) `qa/test_atm_pack.py` for offline fixture coverage in Actions.

## Pin provenance and renewal

[pack10.json](pack10.json) and [pack11.json](pack11.json) pin the original export and every required manifest file by CurseForge file ID, path, byte count and SHA-512. The initial review used the exports above, the audited CurseForge project and file metadata, and the authors’ embedded `overrides/config/crash_assistant/modlist.json` inventories. No binary payloads belong in the lockfiles.

1. For a new release, review the original export and pin its exact digest, size, filename, file ID, release, Minecraft, primary loader, recommended memory and override count.
2. Resolve every manifest project/file pair against the corresponding CurseForge file entry. Preserve upstream filenames and the project type. Route mods to `mods/`, shaders to `shaderpacks/` and resource packs to `resourcepacks/`. Inspect overrides separately for bundled JARs and scripts.
3. Record digest and size from each upstream file. Of the initial 817 distinct manifest files, 526 had SHA-512 metadata through Modrinth’s [version file lookup](https://docs.modrinth.com/api/operations/versionsfromhashes/) keyed by the audited JAR SHA-1. The other 291 digests came from the original ForgeCDN downloads. SHA-1 also links every staged JAR to the exact pack's embedded inventory. SHA-512 verifies all downloads at staging time, including those with Modrinth metadata.
4. Review the differences, update the release expectations in the unit tests and run both unit and live acquisition checks on GitHub. The stager requires exact equality of required project/file pairs and exact packaged JAR names and hashes. It rejects traversal, duplicate entries, file collisions, links and oversized exports. The entire overrides tree is preserved, including ATM10 KubeJS and ATM11 KubeGroovy.

## Runtime checks still required

- Confirm that the actual `ae2` version matches [19.2.20 on ATM10](https://www.curseforge.com/minecraft/mc-mods/applied-energistics-2/files/9676922) or [26.1.16-beta on ATM11](https://www.curseforge.com/minecraft/mc-mods/applied-energistics-2/files/10466986). Check SIU's AE2 bootstrap and open real terminals.
- ATM10 specifies [CC: Tweaked 1.113.1](https://www.curseforge.com/minecraft/mc-mods/cc-tweaked/files/5714512) and bundles `overrides/mods/cc-tweaked-1.21.1-forge-1.120.2.jar`. Both appear in the exported inventory and declare `computercraft` first in `META-INF/neoforge.mods.toml`. Preserve both. [NeoForge 21.1.268](https://maven.neoforged.net/releases/net/neoforged/neoforge/21.1.268/neoforge-21.1.268.pom) uses [FML 4.0.45](https://maven.neoforged.net/releases/net/neoforged/fancymodloader/loader/4.0.45/loader-4.0.45-sources.jar). Its `ModFileInfo.moduleName()` and `UniqueModListBuilder.selectNewestModInfo` predict **1.120.2** for these two files. Verify the selected version from the running mod list, then exercise the computer UI. ATM11 contains neither file.
- Confirm pack configuration, scripts, resources, UI interaction, visual acceptance, startup cost and resource usage during hosted gameplay. File counts alone cannot establish these outcomes.

## Optional Waystones inventory launcher

Both exports set `inventoryButton = ""` in `overrides/config/waystones-common.toml`. Keep that setting unchanged in the full packs. The hosted `packaged` profiles `waystones-<minecraft>` use Forge on 1.20.1 and NeoForge on the remaining targets. Append `-fabric` for Fabric and prepend `reference-` for the original UI without SIU. The two NeoForge pack versions use the pack's Waystones, Balm and required Shogi files. Other isolated targets use the pinned publisher files below with the matching dependencies. The disposable config selects `ANY` on 1.20.1 and 1.21.1 and `any` on later releases. Case matters on the older versions, where lowercase `any` is a named destination. The disposable 26.3 NeoForge profile writes `config/waystones-local.toml` because FML 12 registers Balm's common settings as `LOCAL`. Fabric 26.3 and the other versions use `config/waystones-common.toml`.

| Minecraft | Fabric release | Forge or NeoForge release |
| --- | --- | --- |
| 1.20.1 | [14.1.21](https://www.curseforge.com/minecraft/mc-mods/waystones/files/8837049) | [14.1.21 Forge](https://www.curseforge.com/minecraft/mc-mods/waystones/files/8849482) |
| 1.21.1 | [21.1.48](https://www.curseforge.com/minecraft/mc-mods/waystones/files/10031523) | [21.1.48](https://www.curseforge.com/minecraft/mc-mods/waystones/files/10031522) |
| 1.21.11 | [21.11.9](https://www.curseforge.com/minecraft/mc-mods/waystones/files/7750278) | [21.11.9](https://www.curseforge.com/minecraft/mc-mods/waystones/files/7750280) |
| 26.1.2 | [26.1.2.19](https://www.curseforge.com/minecraft/mc-mods/waystones/files/10031722) | [26.1.2.19](https://www.curseforge.com/minecraft/mc-mods/waystones/files/10031720) |
| 26.2 | [26.2.0.16](https://www.curseforge.com/minecraft/mc-mods/waystones/files/10031914) | [26.2.0.16](https://www.curseforge.com/minecraft/mc-mods/waystones/files/10031909) |
| 26.3 | [26.3.0.4](https://www.curseforge.com/minecraft/mc-mods/waystones/files/10031505) | [26.3.0.4](https://www.curseforge.com/minecraft/mc-mods/waystones/files/10031503) |

These are the inspected upstream releases. `InventoryButtonGuiHandler` registers callbacks only on a real inventory or the creative player tab. SIU uses that same widget and those callbacks on Character. The inventory portrait defaults are (58, 60) in survival and (88, 33) in creative. The attachment translates both into the same 16 × 16 space and limits offsets to the uncluttered portrait area. The unit profile `compatibility:1.20.1:fabric:com.salts_inventory_update.compat.nativewindows.WaystoneButtonTest` covers the default offsets, custom offsets, Aether's alternate layout and the native menu list.

The fixture places Courtyard with the publisher's API, activates it on the server and sends Waystones' normal list update. Compare `waystones-native.png` from the original run with `waystones-character.png` for artwork, tooltip and position. Compare `waystones-selection.png` on both sides for the populated selector. Check `waystones-creative.png` for the custom creative offset. The SIU path exercises secondary and primary clicks, disabling and restoring the control, cancelling the named destination and accepting the nearest destination in survival. Only this isolated fixture sets a travel fee and a ten-second cooldown. Check both positions, the experience charge, the cooldown tooltip and a successful reopen after expiry.

The next interaction uses Shift and the destination block to reach the editor. Compare `waystones-editor.png` on both sides. On 1.20.1 the player places and uses a Warp Plate. Compare `waystones-plate.png` and `waystones-attuned.png` to check the initial recipe and its resulting shard. Later versions use Manage Modifiers to open the five sockets. Compare `waystones-modifiers.png` with the original. Check `waystones-insert.png` in either case for an item placed from the separate inventory. A server read verifies the diamond in the socket and exactly one diamond after the return transfer. The SIU path reopens the editor, types Atrium, confirms with Enter and checks the updated name on the client and server.

For a native editor to desktop handoff, both sides must receive the original three cursor ingots exactly once, with the held stack cleared and the player inventory bound. On 1.20.1 the editor has no Manage Modifiers control. The server opens a barrel, then repeats the test through Balm's real Warp Plate provider. Check the `waystones-barrel-*` and `waystones-balm-*` stages on that release. Forge also exercises a nonempty desktop cursor and an occupied crafting slot during a regular Warp Plate open in `waystones-shared-*`. Later versions perform the native cursor check through the normal Manage Modifiers button.

## Creative reference limitation in ATM11 1.0.0

The [unmodified reference run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51165849557)
at `a87e0003a08a749075001dc74f69321e01a2325d` captured survival Inventory. Opening Creative failed
in the vanilla screen constructor. [Theurgy 1.119.0](https://www.curseforge.com/minecraft/mc-mods/theurgy/files/9648857)
submits both the Mercurial List Filter and Attribute Filter a second time in its creative tab builder.
NeoForge rejects the repeated List Filter first. JEI also reports the failing tab while collecting ingredients.
No full-pack native Creative frame exists for this exact pin. Keep that upstream result visible.

The 26.1.2 and 26.2 NeoForge Compatibility JARs deduplicate those two exact emissions in Theurgy's generator
per tab build in development. The production loader already accepts the repeats. See the
[isolated runs](../../compatibility/atm/theurgy.md#creative-tabs). The hosted SIU profile requires one of each filter and the following Hermetica item,
then exercises the bottom tabs, search focus and input. Do not change the reference pack to make the
baseline pass. When Theurgy is updated, recheck the generator and retire the mixin when appropriate.

