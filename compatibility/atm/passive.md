# Projects without their own interface

[Hosted inspection 51916655643](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916655643)
at `494b778e6` read 317 archives across 52 initially uncertain projects. It
checked their SHA-512 digests against [the release inventory](inspection.csv)
and recursively read bundled libraries. The [inspector](../../qa/atm/inspect_ui.py)
records the owning class for each reference, including intermediary names,
and looks for resources, translations, commands, book contents, structure
blocks and advancement displays. Repeat with `suite=packaged` and
`profile=inspect-passive` on GitHub Actions. Compare by URL and digest,
including any different files installed in the two packs.

The first 25 decisions cover 190 targets in 182 releases. Find each decision
in [progress.csv](progress.csv) under `no-surface`. Join on project, Minecraft
and loader to [targets.csv](targets.csv), then use the upstream URL to find
the archive. No project in this group owns a registered menu in the original
[ATM10](atm10-menus.csv) or [ATM11](atm11-menus.csv) snapshots. Each decision
also considers what the classes and resources actually do. A missing menu
registration alone says nothing about overlays or buttons.

## Interpreting apparent hits

- Athena and CTM read the block texture atlas through an inventory class.
  For example, the bytecode of CTM 9532513 reads `InventoryMenu.BLOCK_ATLAS`
  from `AbstractUnbakedConnectedTextureBlockStateModel`. Atlas API's
  `TextureSlots` belong to model baking.
- AttributeFix uses a client-started callback to configure attribute bounds.
  Fabric files 7612292 and 8383509 pass the Minecraft instance into this callback.
- The NeoForge translations in I'm Fast 7359908, 7936868, 8359908, 8747159
  and 9122068 contain the example mod tab, example block and example item.
  The archive has the movement mixin and bootstrap code with no registrations
  corresponding to those keys.
- A language runtime can contain thousands of references to slots and
  containers. Kotlin declarations, coroutine flow slots, Rhino object
  properties and Scala loader metadata do not implement an inventory.
  Review any actual script that creates an interface under its pack or host.
- The Potentials fluid holder can use a Minecraft inventory as storage.
  The bundled energy API supplies transactions. A machine that exposes
  these capabilities still needs separate review in its own project.

## Additional release review

Four more projects account for 22 targets in 18 files from the same inspection.
The class names below distinguish the matches in the archive reports.

| Project | Files | Targets | Finding |
| --- | ---: | ---: | --- |
| FerriteCore | 8 | 12 | `PalettedContainerMixin` references level chunk data. `ConfigFileHandler` references Fabric's `ModContainer`. Neither stores player items. The client reference in the deduplication code has no matching GUI type. |
| Colorwheel Patcher | 4 | 4 | `ClrwlPatcherFabric` uses the client singleton. The patcher has configuration records, file and ZIP utilities and loader entry points. It has no corresponding screen, command, menu or button. Colorwheel's own chat commands remain separate. |
| Player Animator | 4 | 4 | The matched `Container` belongs to the layered animation API. The other matches are first-person, world and biped renderers. The separate Player Animation Library project has commands and remains open. |
| Sussy Sniffers | 2 | 2 | The slot is an entity equipment position. `SnifferSaddleLayer` submits the saddle to the animal renderer. The mod initializer uses a loader container. Neither archive supplies a saddle inventory window. |

## Cases kept open

ChoiceTheorem's Overhauled Village includes configuration providers and
bundles Cloth Config on some releases. Mo' Structures includes Omega Config.
Uranus bundles Architectury with input and screen events. The active library
and the reachable caller must be distinguished in each installation.
Structure templates, books, commands and visible advancements described in
[the route review](route-evidence.md) also remain separate gameplay work.

These are release-specific ownership decisions. They do not validate an
unrelated host's interactions, rule out dynamically loaded behavior, or
establish frame times or gameplay compatibility. Reopen a decision when a
release or bundled provider changes, or new runtime evidence identifies an
interaction.

## Clean Swing Through Grass

Each of the five [inspected files](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916655643)
contains one class, `com.ldtteam.cleanswing.CleanSwing`. They are Forge
1.20.1 (5962530) and NeoForge 1.21.1 (8746293), 1.21.11 (7421146),
26.1.2 (7934502) and 26.2 (8746289). Its `onBlock` handler receives
`PlayerInteractEvent.LeftClickBlock`. It checks the collision shape,
held weapon and nearby entities. For an eligible target it calls
`MultiPlayerGameMode.attack`, cancels the block action and swings the
main hand. Version 1.10 also checks the ignored block tag and excludes
villagers and the player's tame animals. No release registers a key
binding, intercepts a screen click, adds a HUD layer or opens a menu.
This is a source classification. World combat was not tested.

## Open Loader

The [hosted archive inventory](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916655643)
found no UI references in 1.20.1 Forge 7613218 or Fabric 7613220.
In 1.21.1 Fabric 6546291 and NeoForge 6546293 (ATM10), the only candidate
is `net/darkhax/openloader/common/impl/unused/PackContainer.class`.
It describes a resource pack. The loader registers data and resource pack
repositories and owns no player inventory, menu or input surface.
Resources loaded through it still apply during pack testing.

## Player Animation Library and Uranus

The release inventory in [51916655643](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916655643) includes the exact installs as
well as the target listings. Inspection of the bytecode behind the
apparent candidates resolves two further projects.

* **Player Animation Library** uses animation containers, equipment slots
  and player models. The `PlayerAnimCommands` entries for animation and
  binary tests are gated by the loader's development flag or a version
  containing `dev`. This applies to the Fabric and NeoForge entry points
  in 10493509 and 10493512 (1.1.7), 9866282 and 9866285 (1.1.13),
  9866302 and 9866292 (1.2.10), and 10325390 (1.3.1, also installed in
  ATM11). The shipped versions have no such suffix. The 26.x files
  contain both loaders. Resource reload and pose processing do run
  in production. The library registers no inventory, tab or key binding.
* **Uranus** 10400117 and 10400125 expose helpers for banner data,
  components and command arguments. The helpers have no registered
  screen or command of their own. `EntityPropertyDelegate` is a data
  carrier, also present in 8587523 and ATM10's 8587525. All four embed
  Architectury. The calls made by Uranus use server ticks, networking
  and in some builds platform detection. The embedded input and screen
  event classes are never used by those callers. Releases 10400162
  and 10400326 (the latter in ATM11) omit the embedded library.
  The mods that actually call UI libraries retain their own entries.

## Libraries originally marked for inspection

The [recursive inspection](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936221307)
and [release records](route-files.csv) cover all 36 loader and version
targets here plus a different MezzConfig build in ATM10. Compare each
outer SHA-512 with [the archive list](inspection.csv). The hosted
`inspect-routes-inspect` profile also opens the nested JARs.

* **Melody** has a platform helper that returns the bound key for a
  supplied mapping. The only references to `getKeyMappingKey` in the
  twelve files are its declarations. The 26.x accessor mixins read the
  same field. The apparent container is a loader's `ModContainer`.
  Minecraft client references in the older Fabric audio code retrieve
  sound settings. The bundled MixinExtras string utility has a method
  named `overlay`. None of these register a binding or draw a window.
* **MezzConfig** 0.7.6 supplies schemas and synchronization. The NeoForge
  distributions contain the implementation in a nested JAR, including
  ATM11's 10459384. ATM10 installs 10413293 with 0.7.5. In all thirteen
  files the translation keys for names, descriptions, value ranges and
  restart hints belong to `ConfigSerializer`, which writes localized
  file comments. Client references resolve world paths and handle login,
  sync and disconnect. The consuming mod owns any settings editor.
* **SuperMartijn642's Config Lib** registers connection, configuration
  and network callbacks. The Fabric references to `class_310` in 4785838,
  5546988 and 7376955 appear in `ConfigLibClient` connection or packet
  handlers. This remains a configuration backend on all twelve targets.
  Inventory screens provided by downstream projects still need their own
  checks.

These decisions concern the absence of a player interface. They make no
claim about playback quality, configuration parsing or network reliability.
