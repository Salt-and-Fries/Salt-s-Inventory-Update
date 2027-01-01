# Salt Desktop API — 0.1.7

Salt's Inventory Update hosts mod UIs as independent desktop windows. API version **7** supports menu-backed windows and client-only views. Salt remains an optional installation: your normal mod and UI run without it, while Salt discovers your integration providers when installed.

There are no adapters for the earlier public API. Build your integration for the exact Minecraft version, loader and mappings you support. The supported matrix is Fabric on 1.20.1, 1.21.1, 1.21.11, 26.1.2, 26.2 and 26.3; Forge on 1.20.1; NeoForge on the other five versions.

Core and the optional compatibility extension are independent JARs. The extension uses this same API as any other consumer. The [separation guide](jar-separation.md) documents recipe providers, native menu/session hooks, item-backed inventories, lifecycle callbacks and integration help pages. On legacy targets, the public graphics and input wrappers now live in `api.client.gui` and `api.client.input`; consumers must use these supported packages instead of the former implementation packages. Native Minecraft input/rendering types on newer targets remain unchanged.

On **every supported version and loader**, Core 0.1.7's additive [native window template API](native-window-templates-1.20.1.md) can inherit automatic native artwork and controls, compose multiple regions/cutouts, and add ordinary API content. Its opt-in contracts, profiles and inspector preserve ordinary definitions' priority.

## Mouse Tweaks input interoperability

Core supplies optional Mouse Tweaks input support on every supported version and loader. Install the matching upstream Mouse Tweaks JAR with Core; the Compatibility extension is not needed. Core uses Mouse Tweaks' published `IMTModGuiContainer3Ex` interface and its own gesture algorithms/configuration. API 7 consumers need no Mouse Tweaks imports or additional registration.

For a menu-backed window, expose real slots with `DesktopWindowDefinition.slotAt` and `DesktopSlotContext.menuSlotHit`, using the same coordinates as rendering. Core resolves the topmost window and committed slot geometry, including custom layouts, and sends actions through its normal server-authorized inventory path. The player inventory remains an available wheel-transfer partner when its window is closed. Native result slots support output transfers; protected backing items remain protected.

Declare filter, phantom and other non-owning entries through `DesktopMenuBindings.SlotAccess.isVirtualSlot`. Core excludes them from Mouse Tweaks item transfers. Use the existing slot bindings for player-inventory ownership and physical source identity, so aliases are not offered twice. Client-only views and custom controls retain their ordinary input behavior; they do not become item inventories. Menu client click handlers should follow Minecraft's normal local-prediction contract.

No supported public API signature or protocol version changes are required by this bridge. Minecraft 1.20.1 negotiates a new optional click-sequence capability; install the updated Core on both sides to enable its desktop gestures. Core remains usable with Mouse Tweaks absent. Focused runtime and artifact checks are recorded in [Mouse Tweaks validation](../../functional-tests/MOUSE-TWEAKS-VALIDATION.md).

## Migrating to API 7

Rebuild each consumer for the same Minecraft version and loader. Set `apiVersion=7` in optional integration descriptors. Core rejects earlier descriptors before loading their classes. The desktop wire protocol remains at version 5.

- `DesktopClientApi.onClientStarted`, `onClientTick`, `DesktopEnvironment.onServerStarting`, `DesktopHudApi.register` and `DesktopDiagnostics.listen` return a `DesktopSubscription`. Close it to remove that registration. Successful nested registrations commit with their parent. A failed registration rolls them back in reverse order, including workspace host changes. Call `DesktopEnvironment.onRegistrationRollback(action)` to undo associated local state such as a set of registered menu types.
- Startup callbacks run after the corresponding provider discovery. Each callback has its own registration scope. A listener added during dispatch takes effect on the next event. Tick callbacks run after Core on the client thread. Failures are reported once per consecutive streak and the listener can recover.
- Diagnostics observers run on the reporting thread. Nested reports and observer failures enter the bounded history available through `DesktopDiagnostics.snapshot()` without recursively notifying observers.
- Core supplies the complete `DesktopWorkspace` and `DesktopServerSessionContext` contracts. Workspace queries and actions, including controller scrolling and recipe previews, require explicit implementations. Both server session and payload contexts must implement shared cursor reads and writes. Companion mods receive these objects from Core. Any test doubles that implement either interface must supply these methods too.
- Use `RecipeBrowserBridge.install(access)` and `RecipeBrowserBridge.uninstall(access)`. The provider declares its own stable `source()` at installation. A new runtime replaces the old one by source ID. Removing an older runtime leaves its replacement active.
- Implement `DesktopTransferHandler<T,S>` to opt into server-authorized transfers. Ordinary `DesktopServerWindowHandler<T,S>` implementations have no transfer callback. The [transfer guide](recipe_transfer_api.md) describes the contract.
- The controller closes on the button press. The keyboard hold preference belongs to Core and is no longer exposed through `DesktopWorkspace`.

## Public API packages

All packages below begin with `com.salts_inventory_update`. Loader-neutral contracts have no Minecraft dependency. Native types common to all targets live in [native-shared](../../versions/native-shared/src/main/java/com/salts_inventory_update/api). Typed payload and recipe transfer contracts for 1.21.1 and newer live in [modern-shared](../../versions/modern-shared/src/main/java/com/salts_inventory_update/api). The client and server APIs that use Minecraft’s `Identifier` from 1.21.11 onward live in [identifier-shared](../../versions/identifier-shared/src/main/java/com/salts_inventory_update/api). For version-specific declarations, consult the matching target under `fabric/src/main/java`. Forge and NeoForge compile the same API sources.

| Package | Public entry points and purpose |
| --- | --- |
| [`api.integration`](../../versions/common/src/main/java/com/salts_inventory_update/api/integration) | `DesktopIntegration`, `DesktopIntegrationContext`, `DesktopDiagnostics`: optional discovery, phase selection and structured diagnostics. |
| [`api.desktop`](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/desktop) | `DesktopMenuBindings` registers slots, sources and gesture policies. `DesktopPayloadCodecs` provides typed payload encoding and decoding on 1.21.1 and newer. |
| [`api.server.desktop`](../../versions/identifier-shared/src/main/java/com/salts_inventory_update/api/server/desktop) | `DesktopServerApi`, session and payload contexts, handlers and recipe transfers. Safe to reference from the common provider. |
| [`api.client.desktop`](../../versions/identifier-shared/src/main/java/com/salts_inventory_update/api/client/desktop) | `DesktopClientApi`, `DesktopMenuFactories`, window definitions and contexts, native rendering, presentation regions, resizing and matcher contracts. Load through the client provider. |
| [`api.client.desktop.widget`](../../versions/26.3/fabric/src/main/java/com/salts_inventory_update/api/client/desktop/widget) | Text editing, buttons, grids, virtual items and scrollbar helpers. Shared `DesktopScrollState` supplies scrolling/virtualization calculations. |
| [Shared window contracts](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop) | `DesktopWindowHandle` and `DesktopWindowOptions`: instance lifetime and permitted window controls. Keep their use inside the optional integration even though these two contracts have no native GUI dependency. |

The 0.1.4 public surface changes are:

- The combined `SaltsInventoryDesktopApi` was removed. Register common/server behavior with `DesktopServerApi` and client behavior with `DesktopClientApi`.
- `DesktopWindowDefinition<T, S>` now accepts any model type. Contexts expose `model()` in place of `menu()`, with `inventoryAvailable()` separating menu-backed windows from client-only views.
- Former internal helpers are public contracts: `DesktopMenuBindings`, `DesktopMenuFactories`, `DesktopWindowPresentation`, `DesktopWindowRegion` and `DesktopNativeRenderContext`. The old internal types were removed.
- Use `sendPayload` in place of `sendCustomPayload`. Matchers must declare their supported menu types for capture negotiation. Duplicate registration now fails; window replacement is explicit.
- New optional discovery, client views/handles, keyboard ownership, modal routing, pointer capture/cancellation, overlay/external-region rendering, clips/transforms, free resizing and storage ownership hooks are described below. There are no old API aliases.

### External workspace presentation

The API exposes `DesktopWorkspace`, `DesktopWorkspaceHost`
and `DesktopWorkspaceWindow` across all twelve supported targets. An installed host receives normal workspace
openings through `DesktopClientApi.setWorkspaceHost`. The host owns its screen and
presentation; Core retains all window models, menus, authenticated sessions, shared
cursor state and lifecycle callbacks. `currentWorkspace` and client tick callbacks
provide access without importing Core implementation classes. `isNativeScreenActive`
identifies an already visible native workspace, and `openPlayerWorkspace` opens the
ordinary inventory lifetime through the installed host.

On 1.20.1 and 1.21.1, a loader may add a native screen button behind Salt’s
windows. Only forward input to that button after checking its own bounds and
`DesktopWorkspace.backgroundHit(x, y)` at the current GUI coordinates.
`DESKTOP` leaves the event with the existing desktop owner, including windows,
the detached hotbar, camera and modal input. `BLOCKED` reserves the visible
button without activating it during cursor, drag or focus transitions. Consume
the event there to prevent a world drop. `AVAILABLE` lets the button handle
the press. Render it before the desktop windows and enable hover only while
available. Recheck on every event, including scroll. The query retains no state.

As of Core 0.1.5, registering an alternative workspace host also suppresses the
automatic regular-window tutorial, even while that presentation is not currently
active. Core does not mark the tutorial as seen when it skips the popup. Explicit
help commands and configuration actions still open the guide normally. Passing
`null` to `setWorkspaceHost` restores the default automatic onboarding policy;
Core does not inspect any add-on's mod ID or implementation classes.

Use `windows()` to retain lifetime handles, `ensureWindow` for the built-in player
inventory or Character, `protectWindow` to prevent removal while externally presented,
and `initialize` to update the native rendering viewport. A presentation transforms
`renderWindow` and translates mouse coordinates back before `pointer`, `hoveredSlot`
or `clickAt`. `containsPointer` includes native popups and interactive external
regions, so controls extending past a window's base rectangle remain reachable.
An active modal owner also receives outside presses. Use `dismissOutsidePointer`
with each displayed window's native coordinates for a press on empty workspace;
this dismisses native popups without dispatching body input or world interaction.
`visibleSlots` supplies native slot geometry for cursor snapping;
transform those points using the same presentation coordinates. `restoreWindow`
resumes a persistently hidden surface without replacing its
model, state, handle or session, requesting focus, or saving layout preferences.
Owner-hidden companions retain their normal visibility rules. `renderCarried`
draws the shared cursor once. `transferPair` restricts
quick-move to the other member of the displayed pair; destinations without storage
reject the action. External presentations own window placement and management chrome;
native content controls remain available. `cancelInput` ends local gestures and
keyboard ownership before changing presentation.
`forceInventoryHud` is an effective, presentation-scoped override and does not save
the user's normal configuration. `closeClosableWindows` disposes closable windows while preserving
explicitly protected lifetimes. `isValid` detects owner/world/session replacement.

All calls run on the client thread. Returning to gameplay or replacing the presentation
must preserve native ownership; the host must not call vanilla container-screen teardown
when it merely hides its workspace. These new hooks require the rebuilt Core artifact
from the same branch; they are not available in previously published 0.1.4 JARs.

## Start with the examples

The [example sources](../../api-examples/ui/src/main/java/example/desktop) demonstrate:

- `SimpleMachineWindow`: one original machine frame, zero host insets, custom real-slot artwork, computed gesture previews, synchronized progress, session-scoped buttons and a management menu. `MachineTransferHandler` implements server-authorized smelting recipe transfer.
- `TerminalWindow`: a stepped surface with transparent top corners, protruding tabs, a 10,000-row virtual catalog, search, independent scroll state, nested clips, custom slot previews, resizing, tooltips, selection dragging, an attached inspector and a declared modal popup. Virtual entries use a custom server action, rather than invented slots.
- `ClientOnlyWindow`: native `EditBox`/`Button` widgets, instance-owned routing, Tab/Shift-Tab traversal, semantic labels, narration, inactive hover and capture cancellation. `StyledPreferencesWindow` reuses those widgets with custom manager-routed decoration.

The example backends contain no Salt references. Register their menu types through your usual loader setup and call `ExampleMenus.bind(...)` there. Keep your original screens registered. The provider classes supply the optional desktop presentation. The sample catalog selection demonstrates authenticated server actions; connect actual withdrawals to your own storage and permission checks.

Run `./gradlew verifyApiExamples` to compile these integrations against all twelve actual loader/version classpaths. Generated sources under each loader's `build/generated/api-examples` account for native Minecraft name, graphics and input differences. They are excluded from the shipped mod jars. See [the examples README](../../api-examples/README.md) for setup.

## Compile against Salt without requiring it

Use Salt as a **compile-only** mod dependency. Do not bundle its jar, copy its API classes into your mod, or list it as a required runtime dependency. The full matching Salt jar provides the public API; there is no separate runtime API mod.

For a local build, use the matching artifact from `build/release/0.1.7`, or the matching project's development output. Keep Minecraft mappings consistent. Pre-26 Fabric consumers should let Loom remap the production mod dependency; ForgeGradle consumers should use their usual deobfuscated mod dependency configuration. Modern ModDev consumers must also use the appropriate development mappings. A plain unmapped production jar is not interchangeable with a development jar.

A Fabric project using Loom can use:

```kotlin
dependencies {
    modCompileOnly(files("libs/salts_inventory_update-<minecraft>-Fabric-0.1.7.jar"))
    // Add the same matching jar to a local runtime only when testing Salt-present behavior.
}
```

For a project using named development output, `compileOnly(files(...))` can reference the matching loader, version-common and shared-common class directories. See this repository's `compileApiExamples` tasks for an executable example. The loader's remapping/deobfuscation configuration remains part of your own build; Salt does not publish an invented Maven coordinate.

### Fabric

Leave Salt out of `fabric.mod.json`'s `depends`. An optional `suggests` entry is allowed. Do not put the Salt providers in `main` or `client` entrypoints; those run even when Salt is absent. Salt reads the descriptor below from the owning `ModContainer` after your registries exist.

### Forge 1.20.1

Leave Salt out of mandatory dependencies in `META-INF/mods.toml`. If you declare it for ordering/version information, use `mandatory=false` with `modId="salts_inventory_update"`. Do not annotate the provider with `@Mod` or subscribe it as an ordinary automatic event subscriber. Salt scans the loaded mod files and runs common registration before server startup, or during client initialization.

### NeoForge

Leave Salt out of required dependencies in `META-INF/neoforge.mods.toml`. Optional metadata can use `type="optional"` and `modId="salts_inventory_update"`. Do not register the provider as a normal mod entrypoint/event subscriber. Salt reads each owning mod file's contents, using the supported NeoForge file SPI for that version. Client registration runs on the loader's queued client setup; dedicated servers select only the common provider.

## Minecraft-specific types

The following native types differ between targets. `CharacterEvent`, `KeyEvent` and `MouseButtonEvent` use the package shown in the event column.

| Minecraft | Identifier type | `nativeGraphics()` | Event package | `clickSlot` action type | Payload codecs |
| --- | --- | --- | --- | --- | --- |
| 1.20.1 | `ResourceLocation` | `GuiGraphics` | `com.salts_inventory_update.client.input` | `ClickType` | Raw bytes |
| 1.21.1 | `ResourceLocation` | `GuiGraphics` | `com.salts_inventory_update.client.input` | `ClickType` | Raw bytes or `StreamCodec` |
| 1.21.11 | `Identifier` | `GuiGraphics` | `net.minecraft.client.input` | `ClickType` | Raw bytes or `StreamCodec` |
| 26.1.2 / 26.2 / 26.3 | `Identifier` | `GuiGraphicsExtractor` | `net.minecraft.client.input` | `ContainerInput` | Raw bytes or `StreamCodec` |

On **26.3**, native mouse events and `mouseButtonDown(...)` use SDL mouse button ids, such as `InputConstants.MOUSE_BUTTON_LEFT`. `clickSlot(...)` retains container button conventions: for a pickup, primary is `0` and secondary is `1`. Translate the event button before sending a slot click; do not forward the SDL id directly. Other container actions have their own button meanings. Earlier targets use their native pre-SDL mouse constants.

See the version adaptations in the example compilation tasks for native event construction and widget calls. These source differences require a build for each target.

## Optional provider discovery

Ship a UTF-8 properties file at exactly:

```properties
# META-INF/salts_inventory_update.integration.properties
modId=my_mod
apiVersion=7
common=my.mod.salt.MyCommonIntegration
client=my.mod.salt.MyClientIntegration
# Optional prerequisites, evaluated before resolving either provider class:
# requires=another_mod,optional_ui_library
```

`modId` must match the descriptor's owning loader mod. `common` and `client` can be omitted independently. Each specified class implements `DesktopIntegration`, with an accessible no-argument constructor:

```java
public final class MyCommonIntegration implements DesktopIntegration {
    @Override
    public void register(DesktopIntegrationContext context) {
        DesktopServerApi.registerWindow(MyMenus.MACHINE, new MyMachineServerHandler());
    }
}
```

The client provider registers `DesktopClientApi` definitions. Keep every Salt type reference inside these lazily discovered classes or classes they load. Your normal entrypoint must not instantiate the provider, store a Salt type in a field, inherit from a Salt class, or use a provider class literal. A client annotation alone does not make Salt optional.

The descriptor is the bridge: without Salt, nobody resolves the provider classes. The JVM can load your ordinary mod while their bytecode remains in its jar. On a dedicated server, Salt never resolves the `client` class. Put native GUI classes and client API imports exclusively in the client provider's dependency tree.

Common registration runs once per process, after mod registries exist, at client initialization or the first server-starting event. Client registration follows common registration. World restarts do not repeat registration. Providers run in deterministic mod-id order; use `requires` for prerequisites, not an assumed provider ordering. `DesktopIntegrationContext.phase()` identifies the selected phase and `isModLoaded(...)` can gate additional integrations.

Salt refuses an incompatible `apiVersion`, malformed/oversized descriptor, unknown descriptor key or absent prerequisite before class resolution. The descriptor is limited to 16 KiB and accepts only `modId`, `apiVersion`, `common`, `client` and `requires`. A failed common provider also prevents its client provider from running. Registered API entries are rolled back if the provider fails, including restoring deliberate window replacements. Keep other changes to your mod's hooks explicit: registration rollback covers Salt's registries, not arbitrary side effects in your code.

## Register a menu-backed window

Register a common/server handler and a client definition for the same menu type:

```java
// Common provider
DesktopServerApi.registerWindow(MyMenus.MACHINE, new MyServerHandler());

// Client provider
DesktopClientApi.registerWindow(MyMenus.MACHINE, new MyWindow());
```

`DesktopWindowDefinition<T, S>` supplies UI behavior. `T` is your menu/model; `S` is per-window UI state returned by `createState`. A definition may be reused by many windows. Put mutable selection, native widgets, scroll and drag state in `S`, not in the shared definition or static fields. `DesktopServerWindowHandler<T, S>` supplies independent server state and lifecycle callbacks per session.

Duplicate `registerWindow` calls are errors with diagnostics. Use `replaceWindow` to deliberately override an existing definition/handler. Payload channels, view ids, factory registrations and menu bindings also reject duplicate registrations.

A registered renderer is announced to the server in the bounded handshake/mode capability list. Automatic capture of a modded menu requires common support and client renderer support. If a provider is missing, fails or has incompatible metadata, the menu stays on its normal UI. Vanilla desktop menus keep their existing handling. An explicit user force-enable override remains an intentional generic capture override.

For conditional support, override the server handler's pure `supports(player, menu)` query. Returning false preserves the original UI for that instance. The client can use `registerMatcher(id, priority, menuTypes, matcher, factory)` for families of layouts. Declare the exact menu types and cover every automatically captured instance of those types. Mirror unsupported variants in the server eligibility check.

Direct definitions take precedence over matchers, including when advertising native template support. Matchers run in descending priority order, with ties resolved in registration order. Registering a matcher during lookup affects the next lookup. Use `registerNativeMatcher` when a family requires native geometry.

### Menus with opening data

If your client menu constructor needs additional data, register both sides:

```java
// Common provider: called when Salt captures normal menu opening.
DesktopServerApi.registerOpeningData(MyMenus.TERMINAL,
    (player, menu, buffer) -> buffer.writeVarInt(menu.catalogSeed()));

// Client provider: reconstruct the same logical menu and slot topology.
DesktopMenuFactories.register(MyMenus.TERMINAL,
    (minecraft, player, containerId, bytes) -> MyMenus.decodeTerminal(containerId, player, bytes));
```

The opening-data transport works on Fabric, Forge and NeoForge. Data is session-authenticated, defensively copied and limited to 32 KiB. Release any buffer you create. Reject invalid/trailing data. Mark menus that require these bytes through `DesktopMenuBindings.register(..., true)` as shown below. Registered opening writers must produce the data their factories require; capture falls back when required opening transport/data is unavailable. Preserve original non-Salt menu opening too. Salt's snapshot validation requires the reconstructed slot count to agree with the server; a factory cannot substitute a different inventory.

### Nonstandard slots and storage

`DesktopMenuBindings` is a common registration contract for menus with dynamic slots, transfer-backed slots or custom storage ownership. Its `SlotAccess` identifies logical slot ids and can override `isPlayerInventorySlot(menu, slot, inventory)` for inventory wrappers. Keep the logical size and mapping stable for each traversal. `all(menu)` returns an immutable snapshot omitting absent slots, while `indexOf(menu, slot)` returns the logical ID including any gaps.

For an otherwise conventional menu that requires opening data, register this once from the common provider:

```java
DesktopMenuBindings.register(MyMenus.TERMINAL,
    menu -> menu.slots.size(), true);
```

The registration overloads add `SourceKeyResolver`, `SnapshotPreparer`, then `GesturePolicy`; omit unused hooks or pass `null`. A custom `SlotAccess` implements `size(menu)` and can override `slot(menu, logicalId)`, player-inventory ownership and `isVirtualSlot(menu, slot)`. Its defaults use the native menu slots, `slot.container == inventory` and `false` for virtual slots. Mark phantom/configuration slots as virtual even when their native class does not override Minecraft's fake-slot method. They can remain visible controller targets, but must not supply real recipe resources. `DesktopMenuBindings.all(menu)` enumerates the binding's current logical slots, including slots not stored in the native `menu.slots` list.

Native templates that support recipe browser samples opt in with `supportsGhostIngredients()`. Core requires the live browser to advertise a target under the pointer. The usual destination is an active virtual slot. For an inventory cell that also accepts a native lock or filter, the browser drag can explicitly authorize the exact publisher handler and slot through `RecipeBrowserGhostTargets.Drag.supportsSlotSample(target, slot)`. It defaults to false. Core checks the slot is active and belongs to the current menu and requires an exact 16×16 match in native coordinates. Keep the slot physical for normal inventory operations and recheck the native target on release. For a sample field that has no menu slot, implement `DesktopNativeSlotGeometry.desktopGhostWidget(bounds)` on the original screen. Return true only for the exact rectangle of a visible, enabled field in native image coordinates. The default rejects every rectangle. Core checks the topmost window, the complete interactive projection and overlap with active slots. A physical slot cannot accept a sample through this hook. Keep the query free of side effects. The browser handles the accepted drop in the owning menu’s input scope. Validate any resulting update on the server.

| Binding hook | Responsibility |
| --- | --- |
| `SourceKeyResolver.resolve(player, menu, openingData)` | Return a stable source key for the real container/storage. The supplied opening bytes are copied. Returning `null` leaves source selection to Salt. |
| `SnapshotPreparer.prepare(menu, items)` | Materialize dynamic logical slots before snapshot validation. |
| `GesturePolicy.canQuickCraft`, `quickCraftPlaceCount`, `quickCraftMaxStackSize` | Describe drag eligibility, distribution and storage limits. |
| `allowsPickupAll`, `allowsPickupAllAnchor` | Control which slots supply items and which visible slot can start the gesture. |
| `repeatedQuickMoveLimit`, `useNativeQuickMove`, `allowsTargetedQuickMoveSource` | Bound repeated transfers and select menu-specific quick-move behavior. |
| `physicalOwner`, `physicalIndex` | Identify the backing storage object and index, even when different menus use different slot wrappers. Owner comparison uses object identity. |

Both sides must use the same logical topology. Return the same stable physical owner object/index for slots backed by the same storage to prevent duplicate transfers across windows. Contextual recipe availability, ingredient borrowing and grid exclusions use this menu-aware physical identity too. Owners are compared by reference, not `equals`; different physical inventories must return different owner objects even if their slot wrappers share a dummy native container/index. Aliased views of one physical slot must return the same owner and index so quantities count only once. Return stable identities on the client and server independently; their Java object references do not cross the network. These hooks supplement menu/slot restrictions and server validity checks. A binding is shared by menu type, so inspect the supplied menu when behavior varies by instance.

Virtual catalog entries are presentation data. Render them with `virtualItem` or `DesktopVirtualItem`; handle them with your own hit testing and server actions. Do not create real slots merely to represent counts, recipes or remote entries.

## Open a client-only view

Client-only views use ordinary mod models and do not create a menu:

```java
DesktopClientApi.registerView(PREFERENCES, PreferencesModel.class, new PreferencesWindow());
var handle = DesktopClientApi.openView(PREFERENCES, "main", model, Component.literal("Preferences"));
```

Different nonblank instance keys create independent windows. Reusing a key with the same model object focuses that instance, preserving its state. Reusing it with a different object is an error. A non-null model must match the class registered by `registerView`. `openView` returns an empty optional when no view is registered or the desktop is unavailable; your mod can open its original UI then. Install an ordinary mod-owned callback from the client provider, as `ExampleUiHooks` demonstrates, so normal code contains no Salt references.

The context exposes `model()`, `state()`, geometry and `windowHandle()`. The handle's UUID identifies this particular window lifetime. `focus()` restores an existing hidden instance when another modal does not own focus; `close()` disposes it permanently. Stale handles return false. Handles are invalidated before `closed`, preventing recursive close actions. Opening a replacement with the same key gives a new lifetime/UUID.

For client-only views, `inventoryAvailable()` is false, the session id is `Integer.MIN_VALUE`, slot lists are empty and the carried stack is empty. Menu buttons, rename, slot/quick-move actions and payload sends return false; typed payloads are denied before encoding. These views do not select an inventory transfer target.

## Render intricate interfaces

`DesktopRenderContext` supplies text, fills, textures, sprites, item/virtual-item rendering, real slots, tooltips and entity previews. Sizes describe the complete surface, including its declared insets; `contentX/Y/Width/Height` derive from those insets. Salt's default presentation uses its frame. A mod-owned surface can use zero insets and draw the whole interface. Default callbacks use absolute scaled GUI coordinates. Region coordinates are window-relative.

Use explicit ARGB colors (`0xAARRGGBB`) for text and fills: `0xFFFFFFFF` is opaque white and `0xFF404040` is opaque dark gray. A six-digit RGB text color has zero alpha and can become invisible on newer Minecraft renderers.

The surface overhaul is in progress. The implemented surface contracts are described here; resource-reload/accessibility hooks, complete gesture presentation, consumer examples and native acceptance are still tracked in [the implementation record](../../API-SURFACE-0.1.4-PLAN.md).

Override `surface(context)` to return a `DesktopWindowSurface`. `DesktopWindowSurface.SALT` supplies the normal appearance. `modOwned(regions)` supplies zero insets, explicit hit regions and preserved dimensions. Salt then adds no frame, backing fill, title, controls or resize decoration, and disables its native title/grip hit targets. Window title metadata remains available. Normal callback contexts expose the committed snapshot through `surface()`.

`prepareLayout(context)` receives a candidate surface whose insets already apply to its content geometry. Position native widgets there. Salt then samples the final pure `surface(...)`, advanced regions and decoration queries and commits their immutable results together. Queries may run in both layout stages; rendering/hit testing use the completed snapshot rather than rerunning those queries. Keep painting and input based on that prepared geometry.

Regions independently declare visual, interactive and placement participation. `withRole(...)` assigns `CONTENT`, `MOVE`, a directional resize role, `SLOT`, `CONTROL` or `POPUP`. Controls, slots and popups take priority over movement/resizing; background content has lower priority. Among declared regions of equal priority, the later region wins. Actual slots also prevent move/resize interception. An undeclared cutout can expose an underlying window; modality still blocks background interaction independently of shape. Image alpha alone never selects a hit target.

For styled Salt-managed chrome, return a `DesktopWindowDecoration` from `decoration(context)`. Its `metrics()` defines title/control/grip geometry, and its `render(context, controls)` paints all chrome using your assets or draw calls. Each immutable `DesktopControlState` supplies its kind, bounds, hover/press/enable/selection state. Salt routes the controls using those same bounds and adds no default decoration when a renderer is supplied. Use `DesktopChromeMetrics.contentInsets(padding)` and `DesktopInsets.surfaceSize(...)` to keep surface and content sizes consistent.

Use `nativeGraphics()` to delegate appropriate parts of existing renderers and Minecraft/mod widgets. `rawGraphics()` exposes Salt's version bridge and `context.gesture()` supplies immutable computed slot/cursor presentation data. Native types differ by Minecraft version: `GuiGraphics` on 1.20.1/1.21.1/1.21.11 and `GuiGraphicsExtractor` on the 26.x targets. Compile against the matching target instead of assuming one native binary fits all versions.

`withClip(x, y, width, height, draw)` and `withTransform(x, y, scale, draw)` restore the parent scissor/pose in `finally`, including nested scopes. Clip dimensions must be nonnegative; transform positions must be finite and scale finite/positive. Clip coordinates follow the current native render pose. Apply the matching inverse transform in hit testing. `DesktopScrollState` provides bounded pixel scrolling, uniform-row virtualization, visible ranges/overscan and the corresponding row hit test. It does not own your model, variable-height layout or fetching policy. Existing helpers include text editing, buttons, slot/virtual grids and scrollbars; arbitrary trees, tabs and animations may use your own UI framework.

An optional `DesktopWindowPresentation` adds:

- `renderBehindFrame`: attached decorations beneath the Salt frame.
- `desiredWindowSize`: native layout-driven size updates.
- `externalRegions`: visual, interactive and position-constraining areas independently. Transient popups can remain interactive without changing window placement bounds.
- `updateTooltipState`: hover activity notification, including inactive notifications for obscured native controls.
- `cancelPointer`: cancellation without a release/commit when capture is lost.

`renderOverlay` belongs to the main definition and runs above that window's content/frame, below windows later in the stack. External controls and popups must report their hit regions. Return real slots from `slotAt` only when the visible area represents those slots; arbitrary virtual hit targets stay in your own input callbacks. Avoid duplicate native and Salt slot-click handling.

Implement `DesktopWindowPresentation` alongside your `DesktopWindowDefinition`. Its `externalRegions` query must be side-effect free. `DesktopWindowRegion` accepts negative window-relative positions, nonnegative dimensions and independent `visual`, `interactive` and `constrainsWindow` flags. The `visual`, `interactive` and `visualAndInteractive` factories constrain placement; `transientVisualAndInteractive` creates a popup that does not. Use `updateTooltipState(..., active)` to clear native hover state when the window loses tooltip ownership.

Reuse your content/widgets, adapting position, focus, rendering and input ownership. Do not replace the game's active screen from a hosted render callback or blindly delegate a whole container screen that assumes `player.containerMenu`, one global cursor or native player-inventory placement. Per-version native behavior outside these hooks requires an explicit adapter. The examples and existing Tom's/Sophisticated integrations demonstrate supported patterns; they are evidence for those patterns, not proof that every UI framework can be hosted unchanged.

### Hover-revealed extensions on Minecraft 1.21.1

**Hide extended buttons and tabs when off the window** is an experimental client setting, off by default. A window owns the hover until the pointer reaches a different window. The exposed four GUI pixels count as part of the window. Empty desktop space and recipe shelves do not take ownership. This is independent of transfer focus, keyboard focus and window order.

Treat connected views such as the vanilla recipe book as separate from folding buttons and tabs. An open book stays visible and accepts input even when the pointer moves to another window. Its button retains control of opening and closing it.

For a `DesktopBuiltinAttachment` containing one exterior group on one side, return the original local rectangles from `regions`. Core folds that group automatically. Override `canRetract(context)` to return `false` for a fixed group. Replacement pages and mixed layouts need explicit per-part handling.

For a native template, declare tabs and button strips with `DesktopNativeLayout.Builder.exterior`. On a Salt frame the host folds each eligible region using the captured artwork, preserving cutouts and the original placement footprint. This also works for wide controls such as a machine's Details panel. Return `false` from `canRetractNativeRegion(context, region)` for a fixed control or a connected view. The host leaves native popups, mod-owned surfaces and trays with a separate overlapping surround under their own control.

Use the actual exterior bounds where the artwork meets a standard Salt frame. Core draws folded parts underneath the rounded border and continues the frame edge behind flush corner attachments, including fixed controls. Only the outer four pixels of a folded tab receive hover. Leave deliberate gaps in the bounds to preserve spacing. No corner patches or per-mod textures are required.

If a folded rim would run past an end of the window, the host removes pixels from its middle and keeps the original five pixels at each end at native scale. If less than ten pixels remain for a trimmed rim, the host shows a short handle. Controls whose folded rims overlap on the same edge also share a handle. Hovering it restores the original group, including the parts beyond the end of the frame.

Resource packs can replace `assets/salts_inventory_update/textures/gui/window_tab_handle.png`. The default sheet is 18 × 18 pixels with four 9 × 9 tiles. The top row holds the left and right handles. The bottom row holds the top and bottom handles. Draw the grip in the outer four pixels of each tile. The remaining five tuck under the window and show through its transparent corners.

For a custom presentation, declare each part in **window-local** coordinates. Keep its full rectangle for placement and use the same extension for drawing and hit geometry. The last argument controls whether this particular part may fold. For example, a right tab can fold while a left gauge stays visible.

```java
var tab = new DesktopWindowExtension(DesktopWindowExtension.Edge.RIGHT,
    new DesktopWindowBounds(context.windowWidth(), 12, 24, 28), true);
var gauge = new DesktopWindowExtension(DesktopWindowExtension.Edge.LEFT,
    new DesktopWindowBounds(-12, 8, 12, 54), false);
```

In `externalRegions`, keep a folded part's old footprint for window placement only. A fixed or revealed part retains its usual hit role.

```java
for (var part : List.of(tab, gauge)) {
    var b = part.bounds();
    if (part.retracted(context)) {
        var full = DesktopWindowRegion.visual(b.x(), b.y(), b.width(), b.height());
        regions.add(DesktopWindowExtension.placementOnly(full));
        regions.add(part.visibleRegion(context).transientRegion());
    } else {
        regions.add(part.visibleRegion(context));
    }
}
```

In `renderBehindFrame`, call `tab.render(context, () -> drawTabAtOriginalCoordinates(context))`. The callback uses the same absolute coordinates in both states. The helper translates and clips the artwork, leaving a small overlap under the frame so the tab shows through rounded corners. Draw folded parts before the frame, including selected tabs. Only the four exterior pixels count toward the hover area.

For a custom group, pass a map of stable part IDs to `DesktopWindowExtension.layout(context, parts)`. Use the resulting folds for both hit testing and painting. Keep each original folded footprint for placement, call `fold.addRim(regions)` for its exposed area and use `fold.render(context, draw)` to paint it. A shared handle emits only one active region. Keep rendering callbacks free of state changes. A shortened edge can draw twice with separate clips, and a handle skips the callback entirely.

Keep an open panel's selection, layout and scroll position intact. When `part.retracted(context)` is true, exclude its live slots, editors, tooltips and controller targets from their separate callbacks. A modal or essential control can stay extended by setting its per-part flag to `false`.

## Geometry and viewport fallback

All surface/content sizes and regions use scaled GUI pixels, not framebuffer pixels. `windowX/Y` are screen-space origins; regions are relative to that origin. `contentX/Y` add the committed left/top insets. Content dimensions subtract both opposite insets and clamp at zero. `DesktopInsets.ZERO` imposes no padding. Mod-owned surfaces may deliberately declare their own insets. Default/minimum/maximum/snap sizes all describe the whole surface.

`DesktopInsets.surfaceSize(contentWidth, contentHeight)` adds insets with checked arithmetic. `contentWidth(surfaceWidth)` and `contentHeight(surfaceHeight)` subtract them and allow a zero-size interior. `surfaceTransform()` and `contentTransform()` provide translation/scale helpers: `screenX/Y`, exact `localX/Y` inverses and `pixelX/Y` rounded with `Math.round`. Native drawing uses its target's float transform; use integer translation and integral positive scale for crisp pixel art. Region rectangles are half-open on right/bottom. Negative region origins support attachments; negative dimensions and arithmetic overflow are rejected.

The surface's alpha, declared visual regions, pointer regions and placement constraints are independent. Salt does not sample image alpha. Declare a transparent cutout as absent from the visual/hit shape when clicks should reach another desktop window. A transparent visual corner may still have an interactive region when the owner must block input there. Shape never bypasses modal or world-input rules. Declaring a region does not draw or scissor it; your renderer owns its actual pixels.

`CLAMP` fits the surface to the viewport and requires your renderer to adapt to the resulting size; it may reduce below an author minimum when the viewport is smaller. `PRESERVE` retains unscaled dimensions and may overflow; it preserves access to the base window's top edge where possible. `ADAPT` also preserves pixels and calls `surfaceUnavailable(context)` once per unavailable surface/viewport size, including placement-constraining attachments. Select a compact internal layout, new desired size or another policy there. The default callback leaves the dimensions preserved. A newly fitting layout resets that notification. No policy scales textures automatically or silently hands a detached authenticated session to an unrelated native screen.

Use `environmentChanged(context, environment)` to react to GUI scale or viewport changes. Client-only ordinary UI hooks can choose their normal screen when `openView` is unavailable. For menu-backed content, implement a compact view or deliberate overflow in the same authenticated model. A fallback that opens a new native menu must follow your mod's normal server-authorized opening flow. Do not assign `minecraft.screen` or `player.containerMenu` to bypass it.

`TerminalWindow` demonstrates `ADAPT`: a small viewport reduces the virtual catalog's dimensions and hides the inspector attachment while retaining its state. It keeps a readable 160×120 minimum and reserves room for the protruding tabs. Below that minimum it deliberately retains unscaled dimensions. Its inventory/menu topology never changes when selecting the compact layout.

Author minimum sizes take precedence over an inconsistent author maximum; provide `maxSize >= minSize` to avoid that normalization. Salt applies author limits on initial/restored geometry, desired-size updates, handle resize, dragging and snapping. Preservation policies retain dimensions rather than shrinking to make attachments fit. `FIXED` disallows user resize; a provider may still update its desired size for an internal mode change.

## Definition defaults and callback failures

A definition can override only the capabilities it needs. `createState` returns null by default; `title` returns `originalTitle`; `defaultSize` uses the setup context's dimensions; `minSize` is 64×48; `maxSize`, `snapSize`, `decoration`, `createRecipeBook` and `slotAt` return null. `resizePolicy` is `FIXED`, `options` enables all seven permissions, `surface` is Salt's normal surface, `popups` is empty and `layoutRevision` is an empty string. `modal` and `wantsTextInput` are false. Input, tooltip, traversal and dismissal callbacks return false; other notification/render/persistence callbacks do nothing. Default narration supplies the metadata title.

Setup defaults for a client-only view are a 240×160 surface and 256×192 nominal content hints. Return your own surface dimensions when those hints do not describe your UI. Setup hints are not mandatory padding or an author minimum. Menu-backed setup dimensions depend on the captured menu; choose explicit dimensions when preserving original artwork.

`surface` and custom decoration `metrics` must be non-null; null popup/attachment lists are treated as empty. Prefer the documented defaults rather than relying on defensive normalization of malformed queries. Definitions and their queries run on the client thread. Callback exceptions produce structured diagnostics; an initialization failure rejects that window, input failures are treated as unhandled and rendering failures skip that callback. A failure before a layout commits retains its previous surface/region snapshot; Salt cannot undo native widget changes made in `prepareLayout`. Salt does not roll back mutations you made in your model or server handler. Validate before mutation and handle operation-specific errors in your own UI. Closed lifetimes suppress subsequent rendering/input/model callbacks; `closed` is the final definition notification.

## Computed inventory gesture presentation

`DesktopGestureSnapshot` contains `id`, `phase` (`NONE`, `PENDING`, `DISTRIBUTING`), native pointer `button`, container `quickCraftType`, nullable `ownerInstanceId`, immutable `slots`, computed `carriedPreview`, nullable `carriedCountText`, and `pointerCaptured`. It belongs to the current callback, not a mutable menu transaction. Stack accessors return copies. `slot(sessionId, menuSlotId)` resolves a preview by authenticated session and logical id; null means no affected preview for that slot.

Each `DesktopSlotPreview` contains `sessionId`, `menuSlotId`, a computed `displayStack`, nullable `countText`, `eligible`, `selected` and `hovered`. Distribution counts include current target contents, capacity, Salt's configured slot policies and global selected target count. Targets may belong to several windows/sessions. A non-participating window sees phase `NONE`; it must not paint another owner's targets as its own. Use the actual slot stack when no preview exists. `OriginalSlotArtwork` is the complete custom-rendering example; it never mutates a slot or the shared carried stack.

`gestureChanged(context, DesktopGestureEvent)` reports a stable gesture id and `STARTED`, `UPDATED`, `COMPLETED` or `CANCELLED` with a reason. A terminal callback observes cleared pending presentation. Completion means the pointer gesture ended; server authorization/reconciliation still determines the inventory result. Cancellation covers discarded pending clicks, invalid targets, owner disposal/hiding and surface-mode changes. Salt handles releases consumed by its inventory routing. Clear your own transient native previews from terminal callbacks or read the new snapshot; global mouse polling is unnecessary. Custom native widget capture is independently exposed by `pointerCaptured()` and the presentation's `cancelPointer` hook.

Keep the original menu slot topology and backing storage when omitting player inventory/hotbar visuals. Bind ownership through `DesktopMenuBindings`; hidden player-owned slots remain in the menu and are presented through Salt's shared inventory. A logical id need not equal a physical container index. Dynamic wrappers supply a current resolver and slot snapshot. Hidden real slots cannot be returned as clickable targets. Virtual entries have no real logical slot; use authenticated mod payloads with server-owned quantity and permission checks instead.

## Native widgets, popups and accessibility

`DesktopWidgetHost` is an optional per-instance router for existing `AbstractWidget`s. `add(id, widget, semanticLabel[, cancellation])` rejects duplicate/blank ids, reused widget instances and null arguments. Position widgets in `prepareLayout`; paint with `host.render(context)` and delegate mouse/key/character methods. `focusNext(forward)` cycles visible active widgets; wire it from the definition's `focusNext` callback, used for unconsumed Tab/Shift-Tab. Hidden or disabled widgets lose focus and captured input before routing/rendering/narration; cancellation is delivered once. `clearFocus`, nullable `focusedId`, `hoverActive`, `cancelPointer` and `narrate(output)` manage their corresponding local state. The cancellation hook must clear custom drag state without executing a release action. Cancel capture before replacing an internal widget set. Native widgets still own caret, selection, button actions and focus artwork.

Override `narrate(context, NarrationElementOutput)` to describe the hosted view and its focused controls. The default narrates `title(context)` even without visible host chrome. Salt delegates narration to the modal/keyboard owner. `host.narrate` preserves the native widget's title, role and value, then adds your semantic label as a hint. Supply meaningful titles/labels and visible focus cues for custom controls. `ClientOnlyWindow` demonstrates both keyboard routing and narration; mod-owned surfaces retain the same accessibility hooks.

`popups(context)` returns immutable descriptors in bottom-to-top order within this owner. `DesktopPopup(id, regions, modal, dismissOnOutside, dismissOnEscape, dismissOnFocusLoss)` rejects blank ids; duplicate ids in one layout are errors. Regions become transient `POPUP` roles and do not constrain window placement. The integration still paints and routes the popup's widgets in its owner group. `context.popups()` exposes the committed list. Popup modality is desktop-wide while its owner is active; hidden owners cannot block input.

`dismissPopup(context, id, reason)` receives `OUTSIDE_PRESS`, `ESCAPE` or `FOCUS_LOST`. Return true after removing it from the model and next paint; Salt cancels pointer capture and commits the new hit layout. A modal popup consumes an outside press even if dismissal is declined. A nonmodal dismissal lets normal routing continue. Escape checks the last declared popup first, before owner key input. Dismiss flags select requests, not forced mutation of your model. Close nested subview tasks/subscriptions yourself when dismissing them. Persistent panels use placement-constraining surface/external regions; popup descriptors are transient but remain owned by that window.

Before replacing an internal view, tab layout or set of real slot targets, call `windowHandle().cancelInput()` on the client thread. It cancels that owner's pointer capture, window drag/resize and any slot gesture involving it; other participating owners receive the same terminal cancellation. An unrelated owner's slot gesture remains intact. If called during a handled press, Salt does not capture the replacement view for that old press. It returns false for a closed lifetime and does not undo actions already sent to the server. Cancel or close the old subview's own asynchronous subscriptions separately.

## Input, focus and window constraints

Mouse presses go to the topmost hovered window or modal owner. A handled API press captures subsequent drag/release events for that owner, even outside its rectangle. Mouse motion reaches the capture owner or hovered window. Capture is cancelled on hide, removal and modality changes; `cancelPointer` must clear pending gestures without committing them.

Keyboard and character input go to one active API keyboard owner. `keyboardFocusChanged` reports ownership transitions. `keyboardFocused()` differs from `focused()`: the latter is the selected inventory transfer target. Opening/clicking a client-only view does not redirect Shift-click transfers. A focused editor returning `wantsTextInput=true` suppresses desktop shortcuts and movement. Forward key press/release and character events to the appropriate native widget; it still owns its internal caret/selection. Release events clear movement key state.

`DesktopMouseFocus.register((code, mouseButton, hovered) -> ...)` lets an item tooltip reserve a camera or movement binding. On the client thread, compare the physical key or mouse button with the current shortcut and check that the hovered item offers the action. Return true only for a match. Core queries on press and while held, passing a read-only snapshot of the hovered stack, including items in the recipe browser. A claim lasts for one sample. Keep the callback inexpensive and side-effect free. Handle the action and release in the shortcut’s own input code. Close the returned subscription when the integration ends.

`DesktopHotbarChord.register(owner)` lets a world shortcut share a modifier with the standalone hotbar. Implement `modifierFor(trigger)` to return the live modifier mapping for your bound keyboard trigger, or null for unrelated or unbound shortcuts. Core checks the physical modifier, restores its held state and dismisses only a passive hotbar with an empty cursor. Minecraft receives the original key event. Return true from `active()` only while your overlay owns world input, including toggle mode. Both callbacks run on the client thread. Never send a second key event, mutate mappings or open screens in either callback. Close the subscription when the integration ends.

`modal(context)` is a pure query. An active modal stays on top and blocks pointer, keyboard, hotbar/world and inventory interaction behind it. It also takes keyboard ownership. Hidden windows cannot hold modality. Consume Escape in your callback to dismiss an internal modal panel; otherwise Escape closes a closable modal owner.

Use `DesktopWindowOptions` to allow moving, pinning, user closing, locking and management menus independently. Unsupported controls are hidden. Constraints apply when restoring saved state and during desktop updates. An owner's permanent handle close and world/session teardown can dispose a view even if user closing is disabled.

`DesktopResizePolicy.FIXED` disables interactive resize, `FREE` permits arbitrary resizing and `STORAGE_GRID` uses grid-oriented resizing. Sizes describe the surface including its declared insets. Supply `defaultSize`, `minSize`, optional `maxSize` and `snapSize` for your layout. Defaults are a 64×48 minimum, no integration-specific maximum and all seven window options enabled. Your layout must honor these dimensions and update child geometry after moving/resizing; side-region placement may constrain what fits on a small desktop.

Core keeps ordinary frames within all four desktop edges, including the complete bottom/right bounds. Resolution and GUI-scale changes recover retained window bounds as well. If this changes an API window's size or position, its `resized`/`moved` callback receives the current viewport environment; update cached child geometry there. Native surfaces using `PRESERVE` or `ADAPT` retain their existing viewport-policy contract and should select a compact layout when the original surface cannot fit.

Handles expose `state()`, `available(action)`, `request(action)`, `moveTo(x, y)` and `resizeTo(width, height)`. `DesktopWindowAction` supports focus, user close, pin/unpin, lock/unlock and `MANAGEMENT_MENU`. Focus restores a persistently hidden window. Right-click an explicit `MOVE` region to open the management menu, or call `request(MANAGEMENT_MENU)`. Salt anchors it to an ellipsis control when present, otherwise to the surface's upper-right edge, and keeps it in the viewport. Escape dismisses the menu before reaching the owner's key callback. Parameterized movement/resizing use their own methods; `request(MOVE)` and `request(RESIZE)` return false. `windowStateChanged(context, snapshot)` observes changed state. User requests honor permissions, modality and lifetime; permanent owner `close()` remains separate from user-close permission.

## Lifecycle, persistence and threads

Client render/input/tick/lifecycle callbacks and view handle operations run on the client main thread. Common provider registration runs on the selected client/server initialization thread. Server session/payload callbacks run on the server thread. Marshal asynchronous model results to the appropriate main thread before touching a menu, window or widget. Do not retain a callback context or native graphics object beyond that callback.

`windowHandle().schedule(action)` may be called from a background thread; it queues an update and suppresses it if the window has closed before execution. `context.tasks()` supplies a lifetime-owned `DesktopWindowTasks` scope. `watch(stage, success, failure)` observes shared work without cancelling the shared stage; closing the returned subscription suppresses its results. `submit(executor, work, success, failure)` owns its work and supplies a cooperative cancellation predicate. Completion callbacks run through the owner on the client thread. Disposal closes the scope and suppresses queued/late results. Do not capture a live callback context in a worker; capture your mod-owned model or immutable request data instead.

Use `DesktopNativeTemplate.userCloseAction(menu)` only when the publisher saves a final edit on explicit dismissal. Return `null` for an ordinary close. Otherwise return an action that sends one registered native menu operation, such as returning a crafting matrix to storage. Preparing the action must have no side effects. Core waits for pending inventory acknowledgements, checks the visible menu and session again and runs the action at most once in native input scope before sending the close packet. A persistent hide, menu replacement or remote teardown cancels a waiting action. Do not close a screen or replace a menu from the action. Keep resource cleanup in `closed`.

On Minecraft 1.21.1, a launcher with exactly one menu per player can register `DesktopServerApi.registerPlayerMenu(id, providerPredicate)` during common initialization. Choose a unique resource location for the launcher. Match the specific server-side `MenuProvider` that opens the personal inventory or command. Keep predicates disjoint and free of side effects. Repeated requests focus the original window before another menu is constructed. This preserves the contents of transient menus such as the FTB Essentials trash can. Avoid matching generic chest types or titles shared by unrelated containers.

When a launcher can open several inventories, identify **which inventory** each request represents. These 1.21.1 routes apply after the publisher has authorized the interaction.

* Implement `DesktopMenuProviderIdentity.desktopMenuIdentity()` for a key known before construction. Include the provider kind and logical owner, such as the Curios group and index of a worn Refined Storage grid. Use this route whenever menu construction charges the player or registers a watcher.
* Use `DesktopServerApi.registerMenuIdentity(menuId, resolver)` for an otherwise anonymous, side-effect-free menu whose logical owner becomes available only after construction. For example, Pocket Storage's inspection command identifies a storage unit by its UUID. Return null for independent instances. Core discards the redundant menu and focuses the original.
* Plain unkeyed vanilla chest menus sharing the exact same live container and layout already reuse their window. Matching titles or matching contents alone do not establish ownership. Direct block and entity interactions keep their toggle behavior.

To recreate a **closed** linked block window in 1.21.1, use the normal block menu provider where possible. Otherwise register `DesktopServerApi.registerLinkedMenus(menuNamespace, opener)` once for the publisher. Core remembers the server menu ID and weak block identities. It verifies the loaded blocks, paired halves, reach, line of sight and access before invoking the opener. Recheck the publisher's permissions, then run its menu-only operation with current opening data. Return true for a recognized route, including a denied request. Returning false allows normal provider lookup. Never replay arbitrary block interactions, revive old menus or reuse captured buffers. If the correct opening depends on a specific cable face or held item, require that context before opening.

Verify both directions. Repeatedly open the same target, then two distinct targets with identical names. Link a machine to Inventory, close them, reopen from Inventory and use the new machine window. Confirm that removing or replacing the backing inventory revokes the previous session.

On Minecraft 1.21.1 and later, a placed block may open its menu directly through its block entity while `BlockState.getMenuProvider` returns null. Implement `DesktopRetainedBlockMenu.canResumeDesktopMenu(player, source)` on the server menu to support restoring that same hidden instance. Core checks the live session, menu validity, interaction, reach and original block entity identity first. Confirm the owner and repeat the publisher's current opening permission checks without modifying state. Return false for unrelated or portable item sources. This hook cannot create a menu, reopen a link or bypass the physical lid check on an Ender Chest.

Start lifetime-scoped asynchronous observations in `opened` or later. Initial environment/preparation callbacks run before the window is open; updates scheduled for a not-yet-open lifetime may be suppressed. A subview replacement should close its own subscriptions while retaining the parent window's task scope.

`createState` runs for each instance; the initial `environmentChanged` notification precedes surface preparation; `opened` follows creation/restoration. `moved`, `resized`, transfer-focus and keyboard-focus callbacks track desktop changes. Tick/animation callbacks continue for visible windows. Persistent hiding retains the instance and state while disabling interaction. `closed` runs once on permanent disposal, including owner/world changes. The final closed-state notification precedes `closed`; preparation/render/input observers stop after disposal, including reentrant close from a callback. Release native resources and pending jobs there.

`loadLocalState`/`saveLocalState` use a per-window `CompoundTag` for UI preferences. Geometry/pins use Salt's existing window-state partitioning. Client view identity includes view id and instance key. Menu-backed source keys identify real sources; avoid assigning identical source keys to distinct containers. Persist filters, selected tabs and layout preferences, not authoritative stacks or server authorization tokens. Reopening the same retained instance preserves its state; reconstructing one creates new state then loads local preferences.

`layoutRevision(context)` defaults to the empty string and is limited to 256 characters. Change it when saved geometry/local preferences no longer fit your UI schema. Salt stores its revision separately from your preferences; mismatches discard the old local tag and reset to the instance's initial size before loading fresh preferences. Keep this revision per integration/layout, not tied to arbitrary runtime data.

`DesktopWindowEnvironment(viewportWidth, viewportHeight, guiScale, resourceRevision)` is delivered initially and when it changes. Resource reload increments `resourceRevision` and re-prepares retained windows on the client thread. Re-resolve your cached assets/styles when it changes; native texture ids use the reloaded resources. Salt cannot reconstruct arbitrary mod-specific cached renderer objects. Layout queries must be side-effect free except `prepareLayout`, and one completed layout supplies the surface, regions, popup descriptors and decoration metrics used by both paint and hit tests.

Within a window group the order is underlays, surface/chrome, content/slots/widgets and its overlay/attachments. Later window groups cover earlier groups. Native render strata separate groups. Desktop management popups, shared cursor and tooltips are final desktop stages; a per-window overlay does not paint over later owners. Render callbacks may not replace the active screen or retain native graphics beyond the callback.

## Server actions and authority

Use context helpers rather than sending another window's vanilla container packet. Menu buttons, slot clicks and custom payloads include Salt's connection/session authorization, state and ordered mutation handling. Each same-type menu has its own session and state. Salt checks capabilities, menu validity, visibility, state freshness, player state and rate/size bounds before dispatching authorized custom actions.

Register a channel with `DesktopServerApi.registerPayload` and send using `DesktopInputContext.sendPayload`. Raw bytes work on every target. On 1.21.1 and newer, `DesktopPayloadCodecs.encode` and `decode` enforce the 32 KiB custom message limit. A decoder must consume all bytes and return a value independent of the temporary buffer. Both helpers release their buffers even on failure. Server payload contexts expose the authenticated player, menu, per-session state and source key, plus `sendToClient` and `broadcastChanges`.

For a detached native codec with its own packet limits, `DesktopPayloadCodecs.wrap(bytes, registries)` gives the supplied Netty buffer a loader-specific registry view. It shares the original reference count. Release one reference in a finally block and apply the limits of the enclosing protocol. Native packets that explicitly require negotiated NeoForge connection data still use the corresponding upstream codec context.

For a menu backed by a movable inventory item, register a resolver with `DesktopItemSources.register`. Return null only when there is no item source. Return the actual inventory index, stable identity and fingerprint for an item-backed menu. A resolver exception aborts opening. If the identity matcher throws, the slot remains protected for that check and the first error is reported for the lease. Concurrent views of the same source share the lock until the last view closes. The lock follows the inventory instance, even when another player object has the same numeric entity ID.

Client replies arrive in the definition's `customPayload(context, channel, data)` callback for that session. Server window handlers have `createState`, `opened`, `tick`, `closed` and `visibilityChanged` callbacks. Recipe-browser transfers stay disabled for custom menus until `validateTransfer` returns an allowed `DesktopTransferDecision` based on the server-resolved recipe and real destination slots. The [recipe-transfer reference](recipe_transfer_api.md) gives signatures, request/session fields, construction rules, limits and a consumer pattern.

Initialize every field used by your menu's full synchronization before that first write. Server `createState` runs before the synchronizer is installed; `opened` follows installation and its initial full synchronization. Menu construction or `createState` can initialize those values. A first `tick` or `opened` callback is too late for values serialized during opening. This matters for native mod synchronization as well as Salt's slot/data snapshot.

Your handler must validate operation-specific permissions, indexes, quantities and storage state. Treat virtual-entry ids/counts as requests, never as authoritative stacks. Preserve backing inventory rules, `mayPlace`/`mayPickup`, source locks and cursor reconciliation. Use `reject(reason)` for a diagnostic on a mod-specific refusal, then return from your handler. Its reason is limited to 512 characters. It records a warning; it does not abort execution, undo mutations or send an error reply by itself. Send your own response if your UI needs one. If a native handler needs a temporary active-menu assumption, adapt it explicitly; a context does not make the player's global menu point at this detached session.

Use `DesktopServerPayloadContext.withNativeCursor(receiver)` for a synchronous packet receiver that reads and replaces `menu.getCarried()` and keeps the same menu open. It gives that menu a copy of the shared cursor, protects the receiver's intermediate result from a native `menu.broadcastChanges()`, then commits and requests synchronization on normal return. This leaves the menu's existing remote-update suppression settings unchanged. For example, a tank can swap a water bucket for an empty bucket in the same callback. If the receiver throws, the original cursor survives. Other changes such as fluid mutations belong to the publisher. Validate them before committing. Keep navigation, nested cursor actions and explicit shared cursor writes outside this callback.

Server cursor access through `carriedStack()` and `setCarriedStack(...)` requires a live, valid session on the server thread. A native opener called inside `DesktopSessions.withSessionTransition(...)` can replace that session before the enclosing callback returns. The retired context no longer authorizes a cursor commit, including from a `finally` block. Core keeps the canonical cursor on the player inventory menu and clears the retired menu's copy during removal. A navigation bridge should commit a native mirror only while its original menu remains live; it must not copy a retired menu's cleared cursor back over the canonical stack.

On 1.21.1 a successful replacement inside `withSessionTransition` exposes the new menu through `player.containerMenu` while the opener finishes initializing it. Overdrive uses this to populate the ME channel after opening its amount editor. The network callback still belongs to the original request. It gains no authority over the replacement. Core restores the previous vanilla binding when the callback exits, including on exceptions.

### Transport and capture bounds

| Field | Limit |
| --- | --- |
| Opening data or custom payload body | 32 KiB |
| Client-advertised supported menu ids | 1,024 |
| Explicit force-enabled menu ids | 256 |
| Wire identifier text | 256 characters |
| Source text | 512 characters |
| Desktop container sessions | 16 |
| Items in an opening snapshot | 8,192 |
| Menu data values | 4,096 |
| Protocol envelope | 1 MiB |

The session/slot limits govern real menus, not the length of your virtual catalog. Keep large catalogs in your mod's model and use bounded paging/synchronization through your own actions. Salt's capability lists are separate from force overrides; do not use force capture as a substitute for registering a renderer.

## Shared inventory companions and original-surface controls

Use a real server menu for an inventory companion. A client-only view cannot supply server authorization, a backing inventory, slot permissions or a shared inventory cursor. The [complete consumer sources](../../api-examples/ui/src/main/java/example/companion) implement a main machine window and a nine-slot tool inventory. Their ordinary menus and source model contain no Salt references. The [standalone demonstration](../../api-examples/companion-demo) supplies normal loader registration and fallback screens.

### Source identity

`DesktopInventoryIdentity.reference(Object inventory)` requires a non-null, stable backing inventory or source object. Equality uses `==`, including when two objects have identical `equals()` values. Reconstructing the identity around that same object deduplicates it. Creating a new wrapper object on every acquisition does not. For capability/resource-handler wrappers, use the stable underlying inventory owner, not the transient wrapper.

`DesktopInventoryIdentity.persistent(String namespace, UUID sourceId)` requires a nonblank namespace of at most 128 characters and a non-null server-assigned UUID identifying the actual source. Equality compares namespace and UUID values. Use this when a mod reconstructs wrappers around a persistent inventory. Persist the UUID on the source; a copied/new tool must receive a new UUID. Neither the item type, menu type, display title, inventory position nor player identity alone identifies a tool. `equals(Object)` and `hashCode()` follow these identity rules. Keys are scoped to one player's current desktop connection, so authorization is never inherited from another player or connection.

Two main windows using the same actual Network Tool acquire one companion. Two different tools acquire two companions. A persistent identity does not grant permission or prove that a replacement object is the original inventory: the source authorization guard must independently verify that.

### Construct and acquire a real inventory session

`DesktopCompanionSpec(DesktopInventoryIdentity identity, MenuProvider provider, Predicate<ServerPlayer> authorization)` rejects null arguments. Its record accessors return those three values. The provider must construct a registered `AbstractContainerMenu` whose slots directly access the real inventory and retain its native restrictions and bookkeeping. It must not create a copied server `SimpleContainer`, proxy another window's slots or depend on another parent menu remaining open. A synchronized client menu replica is normal and required; it is not authoritative storage.

Register the companion's server handler using `DesktopServerApi.registerWindow`, its renderer using `DesktopClientApi.registerWindow`, and its client factory using `DesktopMenuFactories.register` when opening data is needed. Register `DesktopServerApi.registerOpeningData` to serialize the actual source information your client factory needs. Both sides must advertise support for the companion menu. Salt does not use force capture as permission, manufacture a menu type or register a vanilla fallback screen for you.

Acquire from the parent's `DesktopServerWindowHandler.opened` or `tick` callback:

```java
// In a registered DesktopServerWindowHandler<CompanionMainMenu, ...> callback:
ToolInventorySource source = parent.menu().tool;
var lease = parent.acquireCompanion(new DesktopCompanionSpec(
    DesktopInventoryIdentity.reference(source.inventory),
    new SimpleMenuProvider((id, inventory, player) ->
        new ToolInventoryMenu(id, inventory, source),
        Component.literal("Network Tool upgrades")),
    player -> source.authorized(player)));
```

The distributed [common provider](../../api-examples/ui/src/main/java/example/companion/CompanionCommonIntegration.java) includes imports, registration, opening serialization and a complete callback implementation. The [client provider](../../api-examples/ui/src/main/java/example/companion/CompanionClientIntegration.java) includes strict decoding and both window definitions. All associated source files are compiled by `verifyApiExamples` on every supported target.

`DesktopServerSessionContext.acquireCompanion(DesktopCompanionSpec)` returns `Optional<DesktopCompanionLease>`. It is available only for a live independent parent after its first snapshot has been sent. It returns empty before `opened`, for unsupported menus, inactive desktops, invalid parents/sources or the sixteen-session cap. Acquisition cannot evict a parent to make room. A companion cannot itself acquire another companion; cyclic/nested companion ownership is intentionally unsupported. Invalid opening data or a throwing provider is an integration error and can throw; the partially opened companion is cleaned up. Keep your normal tool UI available when Salt is absent or acquisition is unavailable.

Acquisition is idempotent for a parent lifetime plus inventory identity: an existing association returns the same live ownership object. A new parent reuses the existing companion session without reconstructing its menu, invoking its provider again, resetting its state or changing its position. An association released while another parent retains the companion can be acquired again, creating a new lease to the same companion. After final disposal, acquisition creates a new menu/window lifetime.

The first acquisition supplies that lifetime's menu, title and opening data. All owners using the identity must describe the same backing inventory and compatible slot rules. Repeated acquisition of an existing parent association retains its original specification/guard; it is not a way to replace them. Release and reacquire an association when its captured authorization requirements change. Each owner's guard is checked independently, and at least one valid owner must remain; the companion menu's own `stillValid` must also remain true.

The source guard runs on acquisition, server ticks and inventory authorization. Capture the exact source incarnation, backing inventory and required permissions; verify that the tool still exists at the authorized location or through your own stable locator. Checking only a title, item type or UUID of a replaceable object is insufficient. A false or throwing guard releases that parent's authorization. Permission loss, removal or replacement that invalidates all guards disposes the companion. A world change closes the old world's desktop sessions and expires their ownership references, including portable menus whose own validity check would otherwise remain true. A source moved or replaced by another operation can invalidate a gesture before its next authorized mutation. Your custom server payload handlers still validate their own quantities, operation permissions and backend transactions.

### Ownership and teardown

Every operation on `DesktopCompanionLease`, including its getters, uses the server main thread. `sessionId()` returns the companion's genuine authenticated desktop session ID. IDs are connection-local routing addresses, not persistent identity and not authorization tokens. `isOpen()` reports whether this parent association and companion lifetime are still registered; an external invalidation is reflected when the guard is checked, no later than the next server tick. `close()` releases only this parent's association. Repeated release is harmless. Do not call it from a client callback or a worker thread.

Closing the parent automatically releases its lease before integration teardown callbacks; consumers do not need a mandatory `closed` cleanup hook for this. When a second owner remains, the companion's own menu/token stays valid and receives a small ownership metadata update. Closing the last owner closes the companion once, invalidates all leases and its client handle, cancels interaction and delivers its normal `closed` callback. Disconnect/desktop session teardown clears the ownership registry. World changes and invalid menu/source authorization also dispose it. Release leases early if a parent changes its associated tool; acquisition alone does not release a lease for another inventory identity.

Dimension travel invalidates old-world client handles and cancels queued inventory intents, including while the desktop is hidden. It preserves the existing connection negotiation and mutation sequence; the new world may open fresh sessions through the same connection. Disconnect ends that connection as well. A late old-window action cannot restore a disposed lifetime.

`DesktopWindowContext.companion()` identifies an authenticated companion. `companionOwnerSessionIds()` returns an immutable current list of parent session IDs, or an empty list on independent windows/views. `visible()` and `DesktopWindowState.visible()` report eligible contents: disposed and hidden windows return false. Retain handles or immutable snapshots; do not retain callback contexts, server session contexts, live slot previews or authorization tokens.

### Inventory routing and cursor conservation

Use the companion's own `DesktopSlotContext.menuSlotHit`/`containerSlotHit` and `DesktopInputContext` slot/transfer methods. Its `containerSlots`, `menuSlot`, `menuSlotId`, `sessionId`, computed gesture preview and `carriedStack` refer to its own menu. Pickup/place, Shift-click, quick-craft dragging, cancellation, pickup-all and permitted custom actions use the existing authenticated session routing. Its lifetime is independent of whichever parent opened first.

Slot `mayPlace`, `mayPickup`, activity, maximum stack size and the integration's `DesktopMenuBindings.GesturePolicy` remain authoritative. Native quick-move bookkeeping can be retained through that policy. For custom resource-handler slots, register `physicalOwner(menu, slot)` and `physicalIndex(menu, slot)` for the actual backing storage. Equivalent representations must return the same owner object by reference and index. This lets Salt deduplicate physical slots across transfer/drag scans; a dummy vanilla container or unique wrapper per representation cannot safely identify physical storage. The [inventory routing chapter](desktop_window_api.md#nonstandard-slots-and-storage) describes the other binding methods.

Recipe-transfer source discovery also checks companion authorization before using its inventory, even when the native menu's `stillValid` still returns true and the next lifecycle tick has not run. A revoked owner's guard cannot contribute items through another window's recipe transfer; another valid owner can keep that same companion usable.

There is one canonical server cursor on the player inventory menu. Companion acquisition and metadata updates do not settle it, replace it or create a second cursor. When a desktop menu is removed, Salt clears only that menu's copied cursor before invoking native `removed`, preserving the canonical cursor and avoiding double settlement. Parent closure cancels a pending desktop inventory gesture; already authorized mutations remain committed and the remaining cursor can be placed normally. Final companion disposal cancels its input and retains the canonical cursor. Minecraft's ordinary disconnect/world/player teardown retains its own normal cursor settlement behavior.

### Drag-only presentation, visibility and focus

Supply `DesktopWindowSurface.modOwned(...)` and draw your own frame/title. `DesktopWindowOptions.DRAG_ONLY` is `(true, false, false, false, false)` for movable, pinnable, closable, lockable and management-menu permissions. The companion manager enforces this policy even if a renderer returns broader options. Resize is also denied. There are no native title controls, management menus or independent close/pin/lock actions that bypass this policy. `available`/`request` and `moveTo` use the same policy, modal and lifetime checks. `DesktopWindowHandle.close()` returns false for a companion: release a server lease, close its parents or let teardown dispose it. Ordinary independent window handles retain permanent owner-driven close.

On initial opening, the companion tries the right, left, below and above sides of the first eligible owner, in that order, with a four-GUI-pixel gap. It selects a side that fits the viewport before falling back to the declared viewport policy. It enters the normal stack just below that owner and does not open an extra player inventory, select an inventory-transfer target or take keyboard focus. Subsequent associations do not reposition or promote it. A user click may focus/promote it normally. Its overlay and artwork belong to that window group and respect foreground windows and modal blocking.

An owner is eligible when its lifetime is open and its contents are not persistently hidden. At least one eligible owner keeps the companion visible. If all owners become hidden, the companion hides, loses focus/capture and cancels its gestures while retaining its menu and position. Restoring an eligible owner restores the companion without selecting it. A companion cannot independently restore itself while all parents are hidden. Desktop-modal windows/popups block companion input just as they block other windows.

If a parent closes during an inventory gesture, Salt cancels the pending gesture and preserves the shared cursor. A companion's window drag may continue when another visible owner remains; losing the last eligible owner cancels that drag too. Server final release/invalidation cancels all companion input and invalidates its handle. Auto-opening or ownership updates do not call `focus`; consumers should also avoid doing so from their `opened` callback.

### Manager controls inside original artwork

`DesktopSurfaceControl(DesktopWindowControl control, DesktopWindowBounds bounds)` accepts `CLOSE`, `PIN` and `ELLIPSIS`. Its accessors return the kind and immutable surface-relative rectangle. `DesktopWindowBounds(x, y, width, height)` requires positive dimensions and checked coordinates. The manager rejects duplicate kinds and overlapping rectangles during layout preparation, retaining the prior committed geometry on a failed preparation. Declare controls through `DesktopWindowDefinition.managementControls(context)`; the default is an empty list. They are opt-in and used only on mod-owned surfaces.

`renderManagementControls(DesktopRenderContext<T,S>, List<DesktopControlState>)` paints the controls after that window's original content and before the next window. The default does nothing; declaring controls requires drawing them. Salt adds no backing fill, title, frame, shadow, padding or control textures. The [main-window example](../../api-examples/ui/src/main/java/example/companion/CompanionMainWindow.java) defines 11×11 controls, original texture dimensions, gaps, title-space measurement, rendering states and native slot hits.

`DesktopControlState(control, bounds, hovered, pressed, enabled, selected, keyboardFocused)` is an immutable paint snapshot with absolute GUI pixel bounds. The six-argument constructor defaults `keyboardFocused` to false. `hovered` respects topmost routing; `pressed` lasts until release/cancellation; `enabled` reflects permissions and modality; `selected` reflects the control's current state; `keyboardFocused` exposes manager keyboard traversal. Detached snapshots cannot change permissions, and stale handles cannot revive a window.

Close routes `USER_CLOSE`, Pin routes `PIN`/`UNPIN`, and More routes `MANAGEMENT_MENU`. Action permissions are checked again on release/activation. Title controls outrank MOVE regions. The manager supplies translated hover tooltips, including the Unpin label, anchors More to its declared rectangle and supplies narration for keyboard-focused controls. Alt+F10 enters enabled management controls directly, before native widgets consume keys, so controls remain accessible even when a native widget host wraps its own traversal. Escape leaves control focus. Unconsumed Tab/Shift-Tab also traverses enabled controls in declaration order after the integration's native widget traversal. Enter/Space activates the focused control; traversal leaves the control set at its ends, allowing your `focusNext` hook to continue. Modal blocking and disposal cancel access.

`DesktopWindowOptions(movable, pinnable, closable, lockable, managementMenu)` independently restricts those behaviors, including keyboard/actions/context menus. `DEFAULT` enables all five. The three-argument constructor `(movable, pinnable, closable)` defaults lock permission to movement permission and enables management menus. Forbidden native commands are removed from the menu. Every visible mod-owned window paints its full content.

Reserve the actual control rectangles before laying out your original title, search box or tabs. Compute the first control's x-coordinate, subtract the title's starting x and desired gap, and use `fontWidth`/`trimToWidth`; the complete example demonstrates this. Alternatively reposition controls or an original widget at layout preparation. Retain your original GUI-pixel tab width/height, visible borders, padding and hit rectangles. Draw the existing texture at its original source/destination dimensions, declare its real visual/hit regions and choose PRESERVE or ADAPT for small viewports. GUI scale multiplies GUI pixels at the framebuffer; Salt does not force a tab's scaling or replace its texture.

### Matching the controls on Salts vanilla windows

These are the standard Salts controls used on vanilla Minecraft container windows. **All permitted controls should either be stretched out into the complete expanded row, or compressed to the ellipsis (`…`, More) and `X` (Close).** Expanded means separate buttons at their original size; do not stretch the button artwork. This is a two-state decision. There are no intermediate three/four/five-button compression stages, shrinking icons, reduced gaps or controls removed one at a time. Window permissions still apply: omit a forbidden More or Close, and show no management controls on a drag-only companion.

The standard expanded order, from left to right, is Sort (when eligible), Focus, Pin, Lock, Link, Close. Sort appears for eligible inventory/storage sources with negotiated sorting support. All twelve Core targets place `SORT_INVENTORY` immediately after `SORT_WINDOWS`; it sorts within the selected storage and is absent from processing windows. See [in-place sorting](smart-inventory-sorting.md). Filter unsupported controls before measuring the row. Pin/Unpin and Lock/Unlock retain their positions when state changes. The expanded native row does not include More; the compact row is More followed by Close. During compression, both eligible sorting controls, Focus, Pin, Lock and Link move into More together, in the same order and subject to permissions. Close remains in the title row and is not duplicated inside More. Temporarily disabled actions retain their committed geometry and use the public enabled state.

For `DesktopChromeMetrics.SALT`, use 11×11-GUI-pixel buttons, a 3-pixel gap, a 2-pixel **extra** right inset and a 4-pixel top inset. The title starts at x=6, its text y=5, and its separation from the control row is 6 pixels. The default title bar is 16 pixels high. Measure the current full, untruncated title with the current font, including the component's styling, before deciding whether to compress. Recompute on width, title, font/resource, options or eligible-control changes; do not use a fixed title character count or framebuffer pixels.

Let `W` be the window width, `T` the measured full title width, and `n` the number of permitted expanded buttons. The reserved control width is `C(n) = n * (11 + 3) + 2`, which is the public `DesktopChromeMetrics.SALT.controlsWidth(n)`. Keep the expanded row when `W >= 6 + T + 6 + C(n)`; compress the whole row when `W < 6 + T + 6 + C(n)`. Exact equality stays expanded. There is no separate fixed minimum title-space threshold before compression: preserving the **whole title** with the whole expanded row determines the threshold. For five buttons the required width is `T + 84`; with Sort making six it is `T + 98`. For example, a measured 60-pixel title and six buttons stay expanded at width 158, and switch to More/Close at width 157.

After choosing the row, let `k` be its actual button count and `i` its zero-based left-to-right index. The window-relative bounds are `x = W - (k - i) * 14 - 2`, `y = 4`, `width = 11`, `height = 11`. Draw and hit-test these same bounds. The extra right inset includes a separate trailing 3-pixel control gap: the rightmost Close starts at `W - 16` and ends at `W - 5`, leaving **5 pixels total** to the window edge, not 2. Compact More starts at `W - 30`. At width 176, the six-button expanded x positions are 90, 104, 118, 132, 146, 160; the compact positions are 146 and 160. These formulas preserve Close's location when switching modes.

The remaining title width is `max(0, W - 6 - 6 - C(k))`. With both compact buttons, `C(2)=30`, so the title gets `max(0, W - 42)`. Salts then keeps the full title if it fits, otherwise shortens it with the literal `...` suffix. Its minimum title text is the first character plus `...`, or just `...` for an empty title. Standard vanilla-window sizing reserves at least `42 + fontWidth(minimumTitleText)` for that compact title/row, together with the window's content minimum. A mod-owned surface must supply a suitable `minSize` or adapted layout itself. Do not let the minimum suffix overlap controls when a custom title band is narrower than that minimum; clip it to the measured title area or adapt the layout.

For an integration-owned title with native widgets occupying space, apply the same calculation to the **usable title band**. Let `L` be the actual title-text start and `R` its available right boundary after reserving native widget/tab/slot hit areas. Expanded fits when `R - L >= T + 6 + C(n)`; control x becomes `R - (k - i) * 14 - 2`. Use the original title area's y origin plus 4 for the buttons and reserve the title/control separation before painting text. Never overlap a native slot or widget to manufacture space. Preserve the original frame, bottom-border joins, tab dimensions and artwork; those remain consumer layout/artwork responsibilities. Reposition the row or choose a compact/adapted layout when the usable band is too small.

Automatic selection and complete native control ordering are supplied for Salt-managed chrome, including custom `DesktopWindowDecoration` renderers, through committed `DesktopControlState` rectangles. The row is the complete available button list, or More and Close when that list cannot fit. More replaces the other management buttons during compression; it is not an additional button in the expanded row.

A mod-owned surface supplies its own row selection and `DesktopSurfaceControl` bounds; there is no public automatic layout helper. The API accepts Pin, More and Close as manager-routed surface controls. Do not register Focus, Lock, Link or Sort as `DesktopSurfaceControl` values. The distributed `CompanionMainWindow` demonstrates this fixed, consumer-positioned subset. Consumers needing the complete standard row can use Salt-managed decoration and its public control states.

### Versioning, threading and verification

The public integration descriptor uses `apiVersion=7`. Wire protocol 7 carries the server-selected storage policy independently of visibility. Both peers need the same protocol version. Protocol 6 introduced individual close intent for authenticated session cleanup. During `DesktopServerWindowHandler.closed`, `context.individualClose()` reports a direct close request for that window. Close-all, linked cleanup, invalidation, disconnect and replacement leave it false. This flag expresses client intent only. Revalidate owner, live source, range and permission before reopening a parent, and defer that open until cleanup has finished. Recompile consumers against the matching game/loader API 7 artifact and update the descriptor explicitly. No mixed-protocol compatibility layer is supplied. Salt remains compile-only and optional; common providers must not resolve client classes on a dedicated server, and ordinary loader entrypoints must not reference either Salt provider. The standalone jar has no required Salt dependency and includes no Salt classes.

Client layout, rendering, input, handles and widget mutation use the client main thread. Server acquisition, release, guards, menu creation and server callbacks use the server main thread. `DesktopWindowHandle.schedule` remains the thread-safe way to enqueue a lifetime-checked client update. Do asynchronous backend work using immutable inputs and marshal validated results onto the appropriate main thread before inventory mutation.

Resource reload re-prepares retained surfaces and controls and delivers the new resource revision; re-resolve consumer caches there. The demonstration retains original 176-GUI-pixel texture/slot dimensions through GUI scales 2/3/4. Constrained viewports may require the consumer to select a compact layout through ADAPT; preserving native pixels does not guarantee that several full windows fit beside one another. Native/runtime acceptance evidence is maintained in [the companion implementation audit](../../API-COMPANIONS-0.1.4-PLAN.md). Compilation and headless routing tests are separate from actual inventory/network/lifecycle and rendered-image proof.

## Controller navigation and editors

An external workspace can call `setCharacterEffectsPresentation(true)` when it
renders Character's status effects in its own layout. Core then omits its attached
effect list only while externally presented. Set the flag to `false` when returning
presentation ownership; ordinary native desktop rendering retains its effect list.
This flag changes rendering only and does not change Character's measured bounds.

The Controlify companion uses the public workspace API for every window across all twelve supported version/loader targets. Compile the integration against the matching Core API; native input, rendering and recipe types still vary by game version. These hooks do not require a dependency on Controlify or its implementation classes. A definition can expose its current tabs, buttons and virtual entries through its committed `surface` regions: use `DesktopHitRole.CONTROL` for a control and `DesktopHitRole.SLOT` for an entry. Coordinates are relative to the window. Publish only visible, enabled targets and update them when layout, scrolling or tab state changes. Salt transforms these same rectangles for controller snapping; the companion needs no mod ID or screen-class check. Native menu slots remain discoverable through `slotAt`.

A virtual or ghost entry must keep its own `mouseClicked` handler. Declaring a `SLOT` region makes it navigable; it does not create a real menu slot, allow item transfers or grant inventory authority. Regions with content, movement, resize or visual-only roles are not controller action targets.

For a scrolling list, implement `controllerScrollRegions(context)` and return `DesktopScrollRegion` values describing its native GUI viewport, row height and current up/down availability. These are absolute native GUI coordinates. This is a pure query. D-pad movement at a list edge and right-stick scrolling call the existing `mouseScrolled` handler; that handler remains responsible for changing the native scroll position. `nativeScrollStep` defaults to 1; set it to the native wheel delta that advances one logical row when the widget uses a different scale. At a list boundary the D-pad may leave the list normally.

An editor reports `wantsTextInput(context)` only while it owns keyboard focus and is editable. Route `keyPressed`, `keyReleased` and `charTyped` to that editor, preserving Unicode code points. Publish visible, editable fields through `textInputBounds(context)` using absolute native GUI coordinates. A controller click inside a field opens Controlify's native keyboard automatically, including when the field was already focused. Retained or automatic search focus does not open the keyboard when clicking a different control or item. For definitions without field geometry, the companion can detect a click that newly acquires text focus; publishing bounds also supports clicking an already-focused field. The keyboard captures controller actions, pointer input and scrolling until it closes and the opening/closing inputs return to neutral. The companion uses Controlify's native keyboard overlay on 3.x and hosts its native keyboard widget in a modal screen on 1.20.1/2.x; window definitions use the same focus and editor-bounds contract on every target. A modal dialog without an active text editor does not request the keyboard. Other integrations can query `DesktopWorkspace.textInputActive(windowId)` and `textInputBounds(windowId)` without dispatching input.

Recipe-browser providers expose their current virtual ingredient rectangles through `RecipeBrowserAccess.recipeIngredientBounds(recipe, x, y)`. Return the actual clickable bounds in native GUI coordinates; decorative backgrounds are not navigation targets. Core adds these to the browser's controls and leaves recipe clicks with the provider. This method does not create inventory slots or authorize transfers.

## Diagnostics and verification

`DesktopDiagnostics.snapshot()` returns an immutable list of recent structured events with level (`INFO`, `WARNING`, `ERROR`), owner, operation, message and optional cause. `listen(...)` subscribes and returns an `AutoCloseable` subscription; close it when your debug view closes. Listeners run on the reporting thread, so marshal updates before touching client UI. Salt also logs these events. History is bounded to 256 entries. Check discovery/API mismatch, registration conflicts, eligibility/opening-data failures, callback exceptions and action refusals when a window does not work.

Automated proof in this repository covers an external-style mod compiled against the API and run with Salt removed from its runtime classpath, Salt-present phased discovery, dedicated-server client-class resolution traps, registration rollback, client-only action denial, unique/stale handles, focus/modality, external regions, custom inventory ownership, capture negotiation and packet bounds. Existing sort, transfer, gesture and protocol tests remain part of verification.

Historical API5 companion acceptance gates are tracked in [the companion verification record](../../API-COMPANIONS-0.1.4-PLAN.md). The [surface API verification record](../../API-SURFACE-0.1.4-PLAN.md) covers the earlier completed API4 work. Earlier API test totals and old screenshots are historical evidence. Compilation, assertions, clean process exit and visual fidelity are assessed separately. The [public signature reference](api_reference.md) lists the current consumer declarations; this guide specifies behavior and ownership.

```powershell
$env:CI = 'true'  # supported NeoForge binary patch pipeline
./gradlew verifyApiExamples :common:test
./gradlew -I functional-tests/sort-tests.gradle :1.20.1:fabric:test :1.21.1:fabric:test :1.21.11:fabric:test :26.1.2:fabric:test :26.2:fabric:test :26.3:fabric:test
./gradlew -PincludeFunctionalTests=true functionalTestCompile
./gradlew build
```

Run your own mod with Salt absent and present, and on a dedicated server, before shipping. Test multiple instances, cursor/slot restrictions, persistence, resize, clips, modal input, native widgets and your mod's real permission/storage behavior. Headless tests establish routing and contract behavior; visual/native-framework behavior still needs an in-game pass for that integration.

## HUD interoperability

Core API 7 also provides public detached-HUD layout providers for whole-layout movement, independent slot placement/scaling, visibility and interaction. Rendering and pointer targets use the same resolved geometry. See [HUD interoperability](hud_interoperability.md) for the contract, registration lifecycle, example and optional Raised adapter.


### World hints for the pointed block

On the client thread, `DesktopWindowHandle.showsPointedBlockRegion(regionId)`
lets a HUD provider avoid repeating a notice already shown on a native
window. Give the notice a distinctive ID with `DesktopNativeLayout.Builder.exterior`
and ask about that exact ID when the HUD would normally draw it.
For example, Refurbished Furniture uses `refurbished_furniture:no_power`
for the unpowered appliance banner. Keep tool actions and unrelated labels
under their original rules.

A positive result requires the active native desktop, its frontmost visible
window and an exact match to the single-block session under the crosshair
in the current dimension. The whole attachment must be on screen, outside
the owner frame, without cutouts or overlapping visual regions.
An owner popup, hidden or disposed owner, alternate presentation, stale target
or uncertain placement returns false. The default implementation returns
false. Query when drawing the HUD and keep the original hint on false.
The query does not change input, focus or session ownership.

### Built-in Character attachments (1.21.1)

The 1.20.1 and 1.21.1 Fabric pairs use these APIs for Trinkets 3.7.2 and 3.10.0 respectively.
Core adds `DesktopClientApi.registerBuiltinAttachment(id, Kind.CHARACTER, factory)`.
Each factory creates one `DesktopBuiltinAttachment` per Character lifetime. Contributions compose
with the built-in player preview, armor, offhand, crafting grid and recipe guide; they do not replace
the workspace host or create a second player inventory. Other supported kinds are described below.

Callbacks receive the existing `DesktopWindowContext<AbstractContainerMenu, Void>` interfaces:
`model()` is the real player menu, `sessionId()` is the authenticated player session, and
`contentX/Y()` is the origin of the vanilla upper inventory layout. `state()` is null; store attachment
state on the attachment instance. `builtinSlotBounds(5..8)` supplies visible armor anchors and
`builtinSlotBounds(45)` supplies the offhand anchor when Core displays it. Override
`requestsBuiltinSlot(45)` to keep Character's real offhand visible and interactive regardless
of the hotbar layout. This is an additive visibility request; other views of that same native
menu slot remain available and share the same stack. Character currently supports slot 45.

Use `render`, `slotAt` and `occludes` together. Return only real menu slot IDs; Core owns pickup,
swap, drop, drag distribution, quick transfer, shared cursor and tooltips. An attachment hit wins over
its owner's base slots. `occludes` owns blank popup pixels without making the whole desktop modal.
`regions` supplies window-relative visual/input areas for z order and controller/Mouse Tweaks slot
discovery. Hit queries must be pure: controller discovery samples many coordinates.
`placementBounds` reserves window-relative room for expandable artwork without painting or
blocking invisible regions. Core applies those bounds during placement, dragging and layout changes.
`opened`, `tick`, `suspended` and `closed` manage native hover state; suspension may resume on the
same instance. Core starts a fresh foreground stratum for each attachment, after the owner's
preview and controls. Later windows and the open recipe guide still cover it. Restore native
graphics state, and use `rawGraphics().nextStratum()` between native background and item
passes when their depth conventions differ.

`DesktopPlayerMenuApi.registerEquipment(id, Equipment)` is a common-side registration for
real player-menu equipment. Implement `owns`, a stable `(group/type/instance)` `slotKey`, and
`quickMoveTargets`. Apply native quick-move predicates in addition to `Slot.mayPlace`; Core
continues to check the native removal/insertion rules and authenticated session/state IDs.
Owner UI visibility is not server permission. Existing MenuType bindings remain unchanged.

Bracket native slot reconstruction with `beforeSlotRebuild(menu)` and
`afterSlotRebuild(menu, player)`. Core removes only its own expanded slots and tracking entries,
then appends them after the native rebuild. Logical identity and backing-storage changes invalidate
old gestures and queued player-menu mutations; ordinary content updates preserve hover selection.
Dynamic equipment snapshots use namespaced identities instead of assuming every index after 45
is expanded storage. The provider remains responsible for native slot materialization and inventory
synchronization. See the [1.20.1](trinkets-1.20.1-fabric.md) and
[1.21.1 Trinkets adapters](trinkets-1.21.1-fabric.md) for complete consumer examples.


### Built-in controls and joined menu windows

Core 0.1.5 on every supported mapping provides Character control contributions through
`DesktopClientApi.registerBuiltinAttachment(id, kind, factory)`. This revision supplies control
rendering, `mouseClicked`, `appendTooltip`, window-local `regions` and lifetime callbacks
(`opened`, `tick`, `suspended`, `closed`). Character contexts expose the player menu and the
vanilla upper-inventory content origin. An attachment stores local state on its own instance.
It does not grant access to slots from a different menu or install another item-click transport.
The older Trinkets attachment contracts described above retain their existing signatures;
the additional click and tooltip callbacks have default implementations.

`Kind.PLAYER_INVENTORY` covers both survival Inventory and Creative. Attachments may
return `true` from `manualCreativeSearchFocus()` to leave the search box unfocused
when the player clicks its tab. Clicking the field or using the search shortcut still
focuses it. `clearCreativeSearchOnRightClick()` enables clearing and focusing the
field with a secondary click. Both options default to `false` and compose independently.
Use `DesktopWindowContext.footerY()` for the first absolute Y coordinate after the owner's
bottom tabs. Subtract `windowY()` when building local attachment regions. Add the measured
button gap after that coordinate, so the control cannot cover a tab in the Creative window.

For an item-type selector on a creative category, return an immutable set from
`creativeCategoryFilter(tab)`. Reuse that instance until the selection changes.
Return `null` for other tabs. An empty set hides all entries. When one or more
selectors apply, the grid retains the first native stack of each item type accepted
by every selector, in native order. This affects drawing, scrolling and hit testing
in that window only. Search results and the global tab stay intact. After changing
the selection, use `scrollCreativeGrid(tab, 0)` to show the first result.

For a category with custom ordering, register one `DesktopCreativeCategory` by
its tab key on the client thread. The returned subscription releases that key.
The editor uses the loader's category index when present. Otherwise it keeps
only global name or tag matches belonging to this tab. The query stays local.
Keep `controlsWidth()` constant and include the gap before the editor. Draw
and handle the controls through a built-in attachment. Use the absolute bounds
from `creativeCategoryControls(owner)` for drawing, hit testing and tooltips.
A null result means that the controls have no active surface.

Return a cheap value from `orderState()` and change it when the ordering
changes. `reorder(items)` receives a private list of borrowed stacks. Only
permute its entries. Never edit or retain the stacks. The grid reuses that order
until the contents, query, registry data or order changes. Other item-type
selectors see the resulting order. Call `scrollCreativeGrid(tab, 0)` after
an order change if the first row should be visible.

Implement `inventoryKeyPressed` and `inventoryMousePressed` to consume a bound shortcut
on a player slot. The slot ID refers to the player's inventory menu. A key event with
no hovered player slot uses `-1`. Return `false` to preserve the ordinary gesture.
Check the shared cursor through `carriedStack()` before starting a transaction.
For a custom action on this menu, register a namespaced channel with
`DesktopServerApi.registerPlayerPayload(channel, handler)` and call `sendPayload` from
the input context. Core authenticates the player menu and publishes the resulting slot and
cursor state. The server handler must validate its payload, slot permissions and
`DesktopItemSources` locks before mutating anything.

`Kind.STORAGE` contributes to real, session-backed storage windows recognized by Core's
in-place sort. A contribution belongs to one open menu. Match the actual menu in `model()`
before drawing, consuming keys or sending actions. Ordinary machine inputs, outputs and
virtual inventories do not become sortable merely by registering an attachment. Storage
menus must be opened through gameplay. A host cannot create them with `ensureWindow`.
For a particular menu family use `registerBuiltinAttachment(id, kind, accepts, factory)`.
The optional predicate receives the window's native menu once at open. Core leaves
the factory untouched when the predicate rejects the menu. Keep transient visibility
and configuration checks in the contribution's own callbacks.

On storage attachments the shortcut slot ID belongs to that menu. Mouse shortcuts require
a hovered slot. A key can reach the focused storage window without a hovered slot and
receives `-1` in that case. Use `sendPayload(channel, data)` on the storage context to
address that session, even with multiple containers open.

Use `DesktopMenuBindings.registerStorage(menuType, predicate)` on both sides to declare
the storage cells of a dedicated menu. To reserve an entire disposal or sale menu
for deliberate actions, use `DesktopMenuBindings.registerManualStorage(menuType)`
on both sides. This also prevents automatic recipe withdrawals and returns. A
sorting predicate alone leaves recipe behavior unchanged. If the block opens a vanilla `ChestMenu` backed
directly by its own block entity, call `DesktopMenuBindings.excludeChestStorage(block)`
on the server. For a temporary chest such as a disposal command, use
`DesktopMenuBindings.excludeChestStorage(menuType, providerPredicate)` on the server.
The server matches the real provider once at creation and keeps only the role on
that menu. Use a provider-specific predicate so ordinary chests with the same shape
and title retain their controls.

For shared chest types the opening packet carries visibility and the manual-only role independently. The
client uses this role even without the source block loaded. The server excludes
matching menus from sorting, automatic deposit and recipe pools, including requests from stale
clients. Picks, clicks and transfers to an explicitly chosen destination still
follow the original menu's rules.

Register `DesktopServerApi.registerStorageAction(channel, resolver)` on both logical sides
using a channel distinct from per-menu payload handlers. The server passes the authorized
player, detached menu and untrusted bytes. Reject malformed data or disabled operations by
returning `null`. Return a `DesktopStorageAction.Sort` with a server comparator, or a
`DesktopStorageAction.Transfer` with a player inventory index predicate, direction
and matching-only flag. For either operation a null range selects eligible storage slots.
An explicit list uses menu IDs in traversal order. An empty list selects nothing.
Core filters ineligible slots and applies the existing sort and quick-move transactions.
Leave inventories and `player.containerMenu` unchanged in the resolver.

Use `DesktopStorageAction.DropFromSlot` for a drop gesture over a real slot with
an empty cursor. Supply its menu ID, a storage range and a player index predicate.
Core accepts only the side owning that session. Player sessions need
`acceptsPlayerInventory()` and can select ordinary inventory and hotbar indices.
Storage sessions can select eligible storage slots. The selected set must include
the hovered slot. Core checks the anchor first and rechecks every matching stack
and its permissions before a native throw. For a drop **from the cursor**, use
`DropMatching` with `acceptsCarried()` and explicitly select both ranges.

For an action on part of a machine, register an `OTHER` attachment with an exact
menu predicate. Override `DesktopStorageAction.machineSlots(menu)` to return a
server-side predicate over just the permitted menu slot IDs. Return `null` for
unrecognized menus or layouts. Core intersects the request with those slots and
the normal slot checks. The allowance is limited to this action's channel.
It leaves generic inventory sorting and transfers unchanged.

When an item opens a menu synchronously, `DesktopMenuBindings.openFromItem(player,
stack, locked, open)` associates the physical stack with the new menu. It returns
`locked` without running the opener if the source is already in use. Apply a returned
replacement stack to that same slot. `DesktopMenuBindings.itemSourceSlot(menu)`
reports the physical source through menu removal and returns `-1` for unbound menus
and equipment outside the player inventory.

For a shared menu type such as the vanilla crafting table, the opener may be the only
place that knows which equipment slot supplied the item. Reserve that slot and call
`DesktopExternalItemSources.open(owner, key, current, lease, opener)` on the server.
Use a stable key unique to the player and slot, a getter for the actual stack, and a
lease that validates the equipment provider and slot. The desktop owns the lease
through menu removal. If no desktop opens it releases the reservation as the call
returns. Apply a returned stack to the same equipment slot immediately.

When a native close handler searches inventory for an item to save into, wrap its
predicate in `DesktopMenuBindings.itemSourceFilter(menu, filter)`. Only the exact
live item passes. A forced replacement matches nothing, even if it has identical
components. The mod can then return the loose ingredients through its normal cleanup.
An unbound menu keeps its original search behavior.

A separate `DesktopWindowDefinition` can return a `DesktopWindowAttachment` from
`attachment(context)`. Supply the owner's window-handle UUID, preferred child body height,
top protrusion (for example a cosmetic tab) and gap. Core places the child above the owner,
matches its width, fits both to the desktop and reduces the child's height when necessary.
The child must adapt its visible content to the committed `windowHeight()`; its definition can
use normal `mouseScrolled`, pointer capture and `controllerScrollRegions` callbacks.
The child keeps its own menu, authenticated session, slot IDs and public render/input context.

The owner and child are raised together. Closing/disposing or hiding the owner releases the
child through the normal window/session lifecycle. One direct child is supported per owner;
missing owners, multiple children, nested attachments and cycles are rejected. Decorations and
external tabs still belong in `surface(context).regions()`. Keep layout queries pure and avoid
independently moving/resizing a joined child. The owner controls movement and the combined bounds.

`DesktopClientApi.isDesktopAvailable()` lets a native mod retain its normal UI when desktop
sessions are disabled or unavailable. `DesktopMenuBindings.maxMenuSlots()` publishes the menu
slot bound, including hidden/cosmetic slots. The [Curios adapters](curios.md) cover six
native-loader releases using only these APIs and the existing menu/session registration contracts.

## Native templates in Core 0.1.7

### Shared publisher state

Some publishers store screen state in static fields. If opening two menus
would make one overwrite the other's query, sort order or list, implement
`DesktopNativeTemplate.enterNativeScope(menu)`. Create a distinct state holder
for each live menu. Core can call this hook before the native screen constructor
and before desktop state exists. It also wraps initialization, resize, ticking,
native drawing, input and removal on the client thread.

Save the current values and install this window's state. Return a
`DesktopNativeTemplate.NativeScope` whose `close()` saves changes back to the
window and restores the previous values, even if the callback throws. Restore
any partial changes yourself if entry fails. A nested call can enter another
window and then return to the first. Return `null` if no binding is needed,
which is the default. Never keep a scope open across a packet or asynchronous
callback.

[Crystalline Flower](../../compatibility/shared/src/main/java/com/salts_inventory_update/compat/bumblezone/FlowerCatalog.java)
binds existing catalog references during native calls. A packet for the hosted
menu enters its own short scope. An ordinary native screen still receives the
publisher's original packet handler. Only changes to data, filtering or ordering
require a new sorted list.

### Action hints while carrying

The desktop normally hides tooltips while the cursor holds a stack. If a
publisher draws a separate list of mouse-button actions for inserting that
stack, a template can override `isCarriedActionHint(component)`. Return true
only for those action components. The default is false. This predicate runs
during rendering and should be a pure type check.

Core uses the publisher's captured tooltip only when every line qualifies
and the topmost hovered window owns it. An item name or other ordinary tooltip
line rejects the whole list. Pointer capture, distribution drags, window moves,
resizing and modal overlays suppress hints. Empty-cursor tooltips continue
through `appendTooltip`. The [Refined Storage template](../../compatibility/refined-storage/src/main/java/com/salts_inventory_update/compat/refined/RefinedClient.java)
opts in only its publisher's mouse glyphs.

### Embedded built-in subviews and management policies

The additive [built-in subview contracts](builtin-subviews.md) are available on
all twelve targets. Existing attachment/definition methods and their defaults
remain compatible. `BuiltinSubviewExample` in the compiled UI examples shows
registration, owner validation, real session-slot hits and normal server close.

`registerEmbeddedSession(type, handler)` advertises a native menu whose content
is presented by an existing built-in attachment. Register its normal native menu
factory and common-side session opener as usual. `opened(handle)` must reject a
late or unsolicited response when its requested owner is gone. Returning false
requests normal authenticated closure. Core calls `closed(id)` once on disposal;
remove the integration's own references there. `handle.close()` requests server
closure and does not dispose local state early. `sendPayload` uses the existing
authenticated session channel and returns false after closure. These hooks grant
no new server permissions and must run on the client thread.

An attachment can opt into `replacesContent` and `renderContent`; Core retains
its frame, guide and effects. Use `builtinSlotBounds` and `slotAt` together for
relocated player cells; `recipeBookButtonBounds` relocates the guide. Return a
`DesktopSessionSlotHit` from `embeddedSlotAt` only for a live session registered
with this contract, with the native cell's actual slot ID. Core resolves and
validates the session and physical slot before its normal gesture transport.
Blank replacement pixels should use `occludes` so hidden base cells cannot
receive input. Hit/layout callbacks must remain pure, including when sampled
for controller navigation. The original attachment contracts above remain the
default when no replacement is active.

`DesktopWindowDefinition.managementControlAllowed(context, control)` can remove
individual title controls without changing server capabilities. Its default is
true. `registerGeometryResetPolicy(id, predicate)` can preserve joined geometry
for a paired window's UUID; permit unrelated UUIDs. A thrown policy reports a
diagnostic and preserves geometry. Both registrations participate in integration
rollback. They do not replace action predicates or allow independent movement
of a parent-owned child.

The [native-template guide](native-window-templates-1.20.1.md) covers automatic window composition, retained native fragments, exterior panels, standard slot backgrounds, local profiles and the in-game inspector. These additive contracts are available across every supported version and loader; existing API window definitions retain priority.

`DesktopSynchronization.isDesktopSynchronizer(ContainerSynchronizer)` identifies a synchronizer owned by an authenticated desktop session. A native-menu adapter can pass that synchronizer to its upstream full-count setter when the upstream menu intentionally ignores the vanilla setter. The predicate exposes no implementation type and grants no inventory authority. Outside desktop ownership, retain the mod's original synchronization behavior.
