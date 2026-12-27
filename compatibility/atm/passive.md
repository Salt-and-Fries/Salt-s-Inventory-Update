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

### Open Loader

The [hosted archive inventory](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916655643)
found no UI references in 1.20.1 Forge 7613218 or Fabric 7613220.
In 1.21.1 Fabric 6546291 and NeoForge 6546293 (ATM10), the only candidate
is `net/darkhax/openloader/common/impl/unused/PackContainer.class`.
It describes a resource pack. The loader registers data and resource pack
repositories and owns no player inventory, menu or input surface.
Resources loaded through it still apply during pack testing.
