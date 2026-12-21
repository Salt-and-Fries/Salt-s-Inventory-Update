# Built-in subviews and management policies

The release-readiness boundary cleanup needs three small, additive contracts.
Existing consumers retain their methods, defaults, packet formats and ownership.

1. `DesktopBuiltinAttachment` may replace a built-in window's content, expose
   relocated native player-slot bounds and guide-button bounds, and return a
   slot hit belonging to an already authenticated embedded menu session. Core
   continues to own hit validation, gestures, the frame, recipe guide and effects.
2. `DesktopEmbeddedSession` / `DesktopEmbeddedSessionHandler` bind a registered
   menu to an existing built-in view without creating a second window. The
   handle exposes only the native menu, session ID, liveness, authenticated
   payload sending and a normal close request. Core retains synchronization,
   source ownership, transition validation and exactly-once disposal callbacks.
3. Definitions may filter individual management controls. A registered geometry
   reset policy may preserve a joined pair during lock operations, including a
   built-in Inventory parent. Neither hook grants additional server permissions.

Registrations participate in integration rollback. Content replacement is opt-in;
the default attachment and definition behavior is unchanged. Returned cross-menu
hits must resolve to a live, registered embedded session and a real native slot.
No compatibility adapter receives a private Core window or session implementation.

The initial consumers are Aether's existing Character subview, Immersive Aircraft's
parent-owned cargo wings, and Quark's Inventory/backpack pair. Traveler's Backpack
uses Core's existing registered source-lock lifecycle without a private lease call.

Implementation acceptance requires source and bytecode boundaries, API consumer
compilation, focused contract/lifecycle tests and live regressions for those
existing presentations before the release checklist can mark this work complete.

## Character pages with LibZ and NutritionZ

The integrations apply to Fabric 1.20.1 and 1.21.1, and to Fabric and NeoForge
26.3. The attachment contract on these versions supplies pointer release/drag/scroll, keyboard
and character input, editable focus, pointer cancellation, and optional frame size.
An attachment returning `isolatesContent()` owns the Character body: Core suspends
the other contributions, suppresses the ordinary guide/effects and slot targets,
and closes connected windows. Normal attachments resume on returning to Inventory.
Connected panels reserve the owner's external top regions, including its tab strip.

`DesktopScreenInterceptors` lets an optional adapter consume a native screen handoff
before Minecraft changes screen lifetimes. LibZ keeps the actual registered tab
actions and native screens, including Party's asynchronous server reply. Canceled
and closed owners retire late replies. Rendering and input share the same page
translation and viewport scale. The optional LibZ render hooks also adapt its
full-viewport portrait coordinates and legacy absolute scroll-widget clips.
On LevelZ 2, opening the attributes tray adds 84 GUI units before scaling.
The page origin stays fixed relative to Character. In 26.3, entity previews
take absolute coordinates, so the portrait uses the transformed viewport bounds.
The native pages never obtain a second player inventory or bypass slot transport.

Hosted LevelZ, JobsAddon, PartyAddon and NutritionZ pages flatten only their outer
background bevel. Slot, button and scrollbar artwork remains native and complete.
NutritionZ's original food icon opens its native page in Character, requests the
normal server synchronization, and retains the native return arrow. It also works
without LibZ. BackSlot places its equipment wells immediately after offhand and
relocates the recipe book. Its draw and input positions use the same bounds.

For full native presentation, `DesktopScreenInterceptors.registerNativeNavigation`
declares related pages against the original maximized screen. LibZ's inventory tab
pages and NutritionZ inherit Inventory's saved desktop return lifetime, including
new native Inventory instances created by the bag/back action. E, Escape and native
close actions restore that desktop once. Native container pages must retain the
original menu; unrelated containers cannot inherit its authenticated input context.
