# Salt's Inventory Update

The previous release candidate's scoped tests, archive checks and evidence reconciliation are
recorded in [final verification](docs/release/FINAL_VERIFICATION.md).
The [release manifest](output/release-readiness/release-manifest-final.json)
tracks exact source/jar identities and independent review status. No publication
is performed by this qualification task. Use the [installation guide](docs/release/INSTALLATION.md)
and [reviewed upstream pins](docs/release/compatibility-pins.md) for matching files.
Older validation reports below retain their named artifacts and original scope.

Salt's Inventory Update is a multi-version, multi-loader inventory framework. It builds three independent mods for each of fourteen supported targets: **Salt's Inventory Update** (`salts_inventory_update`, core), **Salt's Inventory Compatibility** (`salts_inventory_compat`, optional extension), and **Salt's Inventory Controlify** (`salts_inventory_controlify`, optional controller client).

Salt's Inventory Controlify provides the controller workspace across all fourteen Minecraft and loader targets. Its [installation, controls and build guide](controlify/README.md) describes the radial presentation, separate JARs and pinned upstream dependencies. Install the matching rebuilt core from this branch alongside the native Controlify build, YACL and the controller JAR.

Core provides inventory expansion, vanilla desktop windows, configuration, networking, persistence and the public API. Compatibility contains Tom's Simple Storage, JEI, REI, EMI, Applied Energistics 2, Raised and the supported Sophisticated integrations, including the maintained Fabric ports on 1.20.1 and 1.21.1. The [coverage audit](docs/markdown/compatibility-coverage.md) records upstream availability for every target. AE2 support follows the [reviewed upstream version matrix](compatibility/ae2/README.md#reviewed-upstream-targets). Current development builds use Core 0.1.7, Compatibility 0.1.4 and Controlify companion 0.1.3 on every target. Match the Minecraft version and loader across installed files; Core works on its own, and both companions and supported third-party mods remain optional.

Compatibility also supports [Iron Chests: Restocked on Minecraft 1.20.1 Fabric and Forge](compatibility/iron-chests-restocked.md). All 15 chest and barrel variants open as desktop windows with sorting, transfers and resizable storage grids.

The [third Project Everything batch](compatibility/next-eight-1.20.1.md) adds compact 1.20.1 layouts for ExtendedDrawersAddon, The Graveyard containers, BetterEnd, Runes, Deep Aether, TieredZ, SmitherZ and AdditionZ on their supported loaders. Gravestone sign-style editing stays native.

[Chipped's seven workbenches](compatibility/chipped-1.20.1.md) also have dedicated 1.20.1 Fabric/Forge windows, with an inventory material picker, native block previews, variant search and scrolling, and in-place crafting through the public API.

[Simply Swords' Runic Forge](compatibility/simply-swords-1.20.1.md) uses a compact charcoal two-bar window on 1.20.1 Fabric/Forge, retaining its torn stone artwork, native weapon editing, gem/tablet sockets, preview tooltip and glowing channels.

These ten integrations also have [matching later-version ports](compatibility/third-batch-all-targets.md): all ten extend to their available 1.21.1 loaders, while Graveyard, BetterEnd and Runes extend further wherever exact upstream releases exist. The matrix records the precise supported combinations.

Fabric's Mod Menu **Config** button is provided by Core itself and works without the Compatibility extension. Forge and NeoForge expose Core settings through their native mod-list Config buttons. Mod Menu remains optional.

The [runtime and lifecycle audit](docs/markdown/runtime-and-lifecycle-audit.md) covers the latest Core and companion changes, focused local results and gameplay checks still needed. The earlier [API 7 development audit](docs/markdown/overhaul-audit.md) records the preceding revision and its separate test evidence.

The [full validation report](functional-tests/FULL-VALIDATION-20261023.md) records the fixes, executed gameplay and server coverage, artifact checks, evidence paths and remaining limits for Core 0.1.5, Compatibility 0.1.2 and Controlify 0.1.1.

Compatibility also supports native Trinkets accessories in Character on **1.20.1 Fabric (Trinkets 3.7.2)** and **1.21.1 Fabric (3.10.0)**, including expandable panels and the shared real offhand. See the [1.20.1 guide](docs/markdown/trinkets-1.20.1-fabric.md) and [1.21.1 guide](docs/markdown/trinkets-1.21.1-fabric.md).

Compatibility supports **Curios on 1.20.1 Forge and every supported NeoForge target**. Its accessory panel joins above Character at the same width, keeps both windows on screen together, and scrolls only when all slots cannot fit. Native cosmetic slots, visibility controls, inventory bindings, artwork and item rules follow each installed Curios release. See the [Curios release matrix, installation and API guide](docs/markdown/curios.md).

Mouse Tweaks input support is included in **Core** on every supported target. Install the matching upstream Mouse Tweaks JAR alongside Core; the Compatibility extension is not required. Drag collection, right-drag placement and wheel transfers use Mouse Tweaks' own settings and also work with real inventory slots exposed by public-API windows. See the [API integration notes](docs/markdown/desktop_window_api.md#mouse-tweaks-input-interoperability).

Every Core target keeps ordinary windows fully inside all four desktop edges during dragging, resizing and resolution/GUI-scale changes.

On every Core target, hold the quick-move modifier over a container's X and click Maximize to open the original UI. Click Return or tap Inventory to restore your windows. Holding Inventory closes all windows. **Show Top Dropdown** can hide the desktop tab while retaining hold-to-close and native Return access. [Native container view and top dropdown](docs/markdown/26.3-native-container-view.md)

On **all fourteen supported targets**, Core 0.1.7 can [automatically host conventional native mod containers](docs/markdown/automatic-native-containers-1.20.1.md), preserving their upper-panel artwork, animations, controls and slot layout inside desktop windows. Unconfigured automatic windows place the original artwork between an SIU title/control bar and a blank bottom bar, retaining the native side edges. Public API definitions retain priority and keep their existing presentation. This automatic fallback does not require the Compatibility extension; unusual interfaces can continue using a dedicated API integration.

Integrations on every target can build on this native base with [native window templates](docs/markdown/native-window-templates-1.20.1.md): keep/move/cut multiple source regions, anchor to slots/widgets, add API controls, and export static profiles with an in-game inspector. Existing API windows keep their behavior unless explicitly opted in.

Compatibility 0.1.4 uses these templates to polish Oxidized, Brick & Mortar, Expanded Delight, Crabber's Delight, Nether Chested and Inmis wherever matching upstream releases exist. Animal Feeding Trough is supported across all fourteen targets; Iron Chests: Restocked remains on 1.20.1 Fabric/Forge. See the [all-target port and validation record](docs/markdown/native-containers-all-targets.md) and [original compact design reference](docs/markdown/native-container-polish-1.20.1.md). The original automatic route remains available with Core alone.

The [second Project Everything batch on 1.20.1](docs/markdown/project-everything-ten-1.20.1.md) adds compact native templates for Bartering Station, Alloy Forgery, Fabric Seasons: Extras, Farmer's Delight / Refabricated, Miner's Delight, Better Archeology, Illager Invasion, Galosphere and Sawmill on their available loaders. Legacy Alloyed has no separate container screen; its items remain ordinary inventory contents. See that record for exact upstream pins, server installation needs and the upstream Forge Create/Galosphere recipe conflict.

The [later-version integration matrix](docs/markdown/project-everything-ten-all-targets.md) covers the second batch on all matching post-1.20.1 releases, including standalone Alloyed, parchment frames and in-frame pot recipe buttons.

All fourteen **Core Minecraft/loader builds** include [smart sorting within a window](docs/markdown/smart-inventory-sorting.md). Its button sits beside the existing transfer-sort control and groups resources, equipment, supplies and related materials, with bulk terrain last.

Every supported **Core Minecraft/loader target** also includes an experimental optional integration for **Spatial GUI 1.8**. It presents the same bounded desktop as one 3D surface and animates into the normal first-person desktop during Window Movement Control. It coordinates projected input, world targeting, movement control and the hotbar. No Compatibility extension or server-side Spatial GUI installation is required. See the [Spatial GUI guide](docs/markdown/spatial-gui.md).

## Layout

Edit shared production textures once in [`artwork/shared-resources/`](artwork/README.md), grouped by Core, Compatibility and Controlify. Every Minecraft/loader build uses its mod's shared folder; rebuilding packages the edit automatically across the matching JARs.

```text
versions/
  common/              Loader-neutral Java with no native Minecraft types
  native-shared/       Shared source compiled against each target’s Minecraft classes
  modern-shared/       Shared 1.21.1 and newer sources and mapped regression fixtures
  identifier-shared/   Shared sources for targets using Identifier from 1.21.11 onward
  1.20.1/
    common/            Code/resources shared by Fabric and Forge on 1.20.1
    fabric/            Fabric entrypoint and fabric.mod.json
    forge/             Forge entrypoint and mods.toml
  1.21.1/
    common/            Code/resources shared by Fabric and NeoForge on 1.21.1
    fabric/
    neoforge/
  1.21.11/
    common/
    fabric/
    neoforge/
  26.1.2/
    common/
    fabric/
    neoforge/
  26.2/
    common/
    fabric/
    neoforge/
  26.3/
    common/
    fabric/
    neoforge/
  26.4/    # shared by 26.4 and 26.4.1
    common/
    fabric/
    neoforge/
compatibility/
  ae2/                 Shared desktop additions and version-specific native AE2 adapters
  fabric-modmenu/       Shared Fabric Mod Menu consumer
  sophisticated-fabric/ Native Fabric port adapters, separate from Forge/NeoForge
  versions/<version>/
    common/            Compatibility module's loader-neutral source/resource root
    fabric/            Shared integration implementations and Fabric metadata/entrypoints
    forge|neoforge/    Loader-specific plugins, conditional mixins and metadata
  tests/               Optional integration initialization regressions
core-integrations/
  modmenu/             Optional Fabric config entrypoint; no Compatibility extension required
  spatial-gui/         Optional Spatial GUI client hooks and generated version/loader adapters
controlify/
  common/              Controller state, layout, animation, input routing and configuration
  versions/<version>/  Controller presentation, Controlify processor and loader entrypoints
  model/               Loader-neutral controller tests
  functional-tests/   Excluded native workspace regression fixtures
dist/
  core/                Twelve production core JARs and checksums
  compatibility/       Twelve production extension JARs and checksums
  controlify/          Twelve production controller JARs and checksums
```

The version and loader matrix is declared in [settings.gradle.kts](settings.gradle.kts). All three mods use Prism's existing loader toolchains and production remapping. Dependency versions and mod metadata live in [build.gradle.kts](build.gradle.kts); API-only compilation, automated tests and distribution tasks live in [gradle/compatibility.gradle](gradle/compatibility.gradle) and [gradle/controlify.gradle](gradle/controlify.gradle). Existing core project paths remain stable.

## Common Code Pattern

- Put loader-free Java in `versions/common`.
- Put Minecraft-version-specific shared code in `versions/<mc-version>/common`.
- Put Fabric, Forge, or NeoForge hooks in `versions/<mc-version>/<loader>`.
- Put integrations in `compatibility/versions/<mc-version>/fabric/.../compat/<mod>` and loader-specific integrations in the extension's Forge/NeoForge source root.

The extension compiles against a generated JAR containing only `com.salts_inventory_update.api.*`. It has no access to implementation classes, and does not package that API JAR or core into its own artifact. Source and production bytecode checks enforce this boundary. Core has no integration dependency.

This keeps version API differences contained while still letting you share most of your mod logic.

## Useful Commands

Run tests on GitHub Actions. Push the working branch, then dispatch [Remote validation](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/workflows/remote.yml) with the relevant suite and exact gameplay profile. See [focused testing](qa/README.md) for commands, cases and evidence. The Gradle examples below describe the underlying runner tasks.

Build with JDK 25 installed. Gradle daemon criteria select Java 25 for Prism 0.6.4 and Loom 1.18.2; individual Minecraft compilation and game runtimes retain their version-specific toolchains. Gradle 9.7 is supplied by the wrapper. This toolchain can remap current upstream Fabric dependencies, including JEI releases built with static mixin remapping.

```powershell
.\gradlew.bat projects
.\gradlew.bat tasks
.\gradlew.bat build
```

The ordinary root `build` compiles and tests all three mods on all fourteen targets, producing **42 production JARs**. It also compiles the API examples, checks source parity, remaps production artifacts and verifies JAR contents. The 26.3 artifact task uses ModDevGradle's supported binary patch pipeline automatically; `CI=true` is no longer needed.

Production JARs appear in `dist/core`, `dist/compatibility` and `dist/controlify`, with filenames such as `salts_inventory_update-1.21.1-Fabric-0.1.7.jar`, `salts_inventory_compat-1.21.1-Fabric-0.1.4.jar` and `salts_inventory_controlify-1.21.1-Fabric-0.1.3.jar`. Each directory has `SHA256SUMS.txt`. The root release build clears `dist` before building and synchronizes exact production task outputs, preventing old, development or sources JARs from entering a release. `build/release/0.1.7` is the current Core-only release bundle.

The [combined latest archive](dist/salts-inventory-all-latest.zip) groups all 42 production JARs by Minecraft version and loader. Select the folder matching your installation; the extension and controller companion are optional. The archive contains JARs rather than gameplay screenshots, and upstream mod dependencies are installed separately as described in their guides.

### Minecraft 26.4 and 26.4.1

Use the **26.4** files on both patches. Choose Fabric or NeoForge and keep that loader for every installed JAR. Install Core once. Add Compatibility for supported mod integrations or SIU Controlify for controller windows. The controller companion requires [Controlify 4.1](https://modrinth.com/mod/controlify/version/1u3hz6Zk) and the [loader-specific YACL dependency](controlify/README.md). Fabric also needs Fabric API. When switching patches keep the SIU JARs and install the loader for the selected Minecraft patch. Third-party mods can have narrower patch requirements.

For the exact production tasks and hosted patch checks, see [26.4 packaged clients](qa/README.md#264-packaged-clients).

Build one Core Minecraft version on all its supported loaders with `./gradlew :26.3:build` (Windows: `.\gradlew.bat :26.3:build`). The version-level `assemble` task packages those Core targets without running their checks. These tasks do not build other Minecraft versions or the optional Compatibility and Controlify modules. Gradle can still print `Configure project :1.20.1:...` during initialization; actual compilation is shown as `Task :<version>:<loader>:compileJava`. Refresh the Gradle project in the IDE after changing task definitions.

Build individual targets with `./gradlew :1.21.1:fabric:build`, `./gradlew :compatibility:1.21.1:fabric:build` or `./gradlew :controlify:1.21.1:fabric:build`. Individual artifacts remain in the target's `build/libs`; use the root build to refresh `dist`. Use `:1.21.1:fabric:runClient` for core alone, `:compatibility:1.21.1:fabric:runClient` for the extension plus core, and `:controlify:1.21.1:fabric:runClient` for the controller companion plus core. Extension development runtimes retain the optional `-PincludeJeiRuntime=true`, `-PincludeReiRuntime=true`, `-PincludeEmiRuntime=true` and `-PincludeSophisticatedRuntime=true` flags on supported targets.

For publishing, configure the existing Prism `publishing` block for core and a separate `publishing` block inside `mod("compatibility")` for the extension, using separate project IDs. Set the relevant publishing tokens in your environment and declare the matching core as a required extension release dependency. Upload the production JARs from the matching `dist` directory.

Standalone release notes: [Core 0.1.6](changelogs/changelog-0.1.6.md), [Compatibility 0.1.3](changelogs/changelog-compatibility-0.1.3.md), and [Controlify 0.1.2](changelogs/changelog-controlify-0.1.2.md).

## Public API for 0.1.7

The [API guide](docs/markdown/desktop_window_api.md) covers optional providers, menu and client-only windows, native UI reuse, shared real-inventory companions, original-surface management controls and session-aware actions. [Compilable examples](api-examples/README.md) include a standalone nine-slot companion consumer and a built-in subview consumer. The public integration API is version 7 and desktop wire protocol is version 6. Install matching rebuilt JARs. See [Migrating to API 7](docs/markdown/desktop_window_api.md#migrating-to-api-7).

`./gradlew verifyApiExamples` compiles the examples against all fourteen loader/version targets. `build` also verifies these examples and checks that every release jar contains the redesigned API.

See [the separation and extension guide](docs/markdown/jar-separation.md) for the architecture audit, new API hooks and rules for adding integrations without changing core.

Window Movement Control defaults to **Left Alt**. Rebind it in Minecraft's **Controls → Key Binds → Salt's Inventory Update**, alongside the character binding. **Window Movement Key** in Salt's Inventory settings opens that standard Key Binds screen. Minecraft's Controls screen contains only the **Hold / Toggle** selector; the mod settings share the same saved preference. Hold remains the default. Toggle switches camera/world control while windows are open and resets when you leave the workspace, open another menu, enter text, or lose game focus. It does not change the existing movement-key behavior. Holding the vanilla **Open/Close Inventory** binding closes the workspace after the configured duration, including when that binding is remapped to another key or mouse button. Help displays the selected binding; Persistent Windows retains its existing hide/restore behavior.

In 1.21.1, use the [recipe browser edge tabs](docs/markdown/recipe-browser-shelves.md) to open the shelves. They remember their layout when you close the desktop and leave H free.

With **Return Hotbar to Inventory** enabled, the native hotbar and its status indicators hide while windows are open. Activating Window Movement Control temporarily restores them and allows wheel and hotbar-key selection. Returning to cursor control locks the newly selected hotbar slot again. Window scrolling and inventory slot operations remain available.

HUD mods can use the [public HUD layout API](docs/markdown/hud_interoperability.md) for independent slot placement, scaling, visibility and aligned pointer geometry. Raised 6.0.2 support is supplied by the optional Compatibility extension on all fourteen supported targets.
