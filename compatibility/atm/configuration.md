# Configuration libraries and their consumers

See [Building settings and Forge Config API Port](building.md) for the actual mod-list entry points, Cloth Config, YACL, file commands and development-only settings.

## Omega Config

All five [Hamlets](hamlets.md) pairs load the library bundled with Mo' Structures. Both launch logs in each pair list Omega Config. `MoStructures` calls `OmegaConfig.register(MoStructuresConfig.class)`. The API handles configuration data and synchronization. The legacy `ClientMixin` hooks client startup and disconnection. The later `OmegaConfigClient` registers packet and lifecycle handlers. These releases expose no editor or SIU window. The two Fabric versions using Architectury also log registration of `omegaconfig:sync`. The real consumer launches and its generated content remains usable. These results do not establish changes to a dedicated server's settings.

| Client | Revision | Original | SIU | SIU checks / frames |
|---|---|---|---|---|
| 1.20.1 Fabric | `98b3cb1c8` | [52044866367](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044866367) | [52044862789](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044862789) | 55 / 13 |
| 1.21.1 Fabric | `9114e5bf0` | [52045949606](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045949606) | [52045946492](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045946492) | 54 / 12 |
| 1.21.1 NeoForge | `7755a14d8` | [52046317124](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046317124) | [52046313877](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046313877) | 54 / 12 |
| 26.3 Fabric | `58767490d` | [52047892305](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047892305) | [52047888876](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047888876) | 49 / 10 |
| 26.3 NeoForge | `11ab2b39e` | [52047078582](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047078582) | [52047075631](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047075631) | 49 / 10 |

* Fabric 1.20.1 has a packaging discrepancy. [Standalone 5439108](https://www.curseforge.com/minecraft/mc-mods/omega-config/files/5439108) is 1,249 bytes and contains a manifest and license without classes or Fabric metadata. [Mo' Structures 5438702](https://www.curseforge.com/minecraft/mc-mods/mo-structures/files/5438702) supplies the usable 17,388-byte `META-INF/jars/omega-config-1.4.1-1.20.1.jar` with the `omega-config` mod ID. The evidence covers this bundled version. The standalone file cannot run as a mod.
* On 1.21.1, Mo' Structures 6857967 and 6857966 supply version 1.5.1. On 26.3, 10446226 and 10446246 supply 1.5.4. The embedded Fabric archives match the complete SHA-512 of the corresponding [audited files](route-files.csv) 6857922 and 10428376. The NeoForge embedded archives contain every entry of 6857924 and 10428388 respectively, with identical entry contents. Both also have Architectury's `META-INF/architectury-loom-nesting-metadata.json`, so their whole-archive hashes differ.

## Configured and Framework

Configured supplies the browser. Refurbished Furniture registers both Client and Server options using Framework. These tests start from a pause screen and invoke the loader's registered settings factory for `refurbished_furniture`. The displayed client file must use Configured's `FrameworkModConfig`. The browser remains a native screen. SIU must keep the player inventory menu, an empty cursor and zero container sessions.

The initial pack-version pairs both show a client and server file, a search box, Modify and Back. The client editor includes ceiling fan speed, doorbell notification, electricity view distance and a cutting board option. Typing `doorbell` filters to the actual property. Hovering shows the property name, explanatory text and valid values. The test toggles the option, checks the live Framework value remains unchanged until Save, reopens to confirm the update, restores the initial value and exits. Both runs show the saved switch in the reopened editor. The hover also remains visible in these early change frames because the scripted click did not reposition the pointer.

| Client | Revision | Original | SIU | SIU checks / frames |
|---|---|---|---|---|
| 1.21.1 NeoForge | `e41ad21dc` | [52109009546](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109009546) | [52109005785](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109005785) | 30 / 8 |
| 26.1.2 NeoForge | `e41ad21dc` | [52109016876](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109016876) | [52109013350](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109013350) | 30 / 8 |
| 1.21.1 NeoForge, discard and server | `00b425646` | [52110448045](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52110448045) | [52110444639](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52110444639) | 41 / 11 |
| 26.1.2 NeoForge, discard and server | `00b425646` | [52110455085](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52110455085) | [52110451535](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52110451535) | 41 / 11 |
| 1.20.1 Forge | `490a89db0` | [52111411500](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52111411500) | [52111407553](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52111407553) | 41 / 11 |
| 1.20.1 Fabric | `490a89db0` | [52111418783](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52111418783) | [52111415106](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52111415106) | 41 / 11 |
| 1.21.1 Fabric | `490a89db0` | [52111426267](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52111426267) | [52111422718](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52111422718) | 41 / 11 |
| 1.21.11 NeoForge | `490a89db0` | [52111434136](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52111434136) | [52111430334](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52111430334) | 41 / 11 |
| 26.1.2 Fabric | `490a89db0` | [52111441502](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52111441502) | [52111437745](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52111437745) | 41 / 11 |
| 1.21.11 Fabric | `32fcdb26c` | [52111592137](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52111592137) | [52111588533](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52111588533) | 41 / 11 |
| 26.2 Fabric | `32fcdb26c` | [52111598820](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52111598820) | [52111595353](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52111595353) | 41 / 11 |

The additional runs move the pointer off the help text before changing the switch. Both clients show the unsaved-change prompt and its separate Yes and No controls. After confirming discard, the value in Framework and the reopened editor must match the original. Opening the server file displays the grouped editor. The test exits without writing any server value, then returns to the same pause screen. The file selector, prompt and editor match the reference on both pack versions.

Each successful pair on the other clients shows the same property help and discard confirmation within its own version. Both 1.20.1 editors dim the world. From 1.21, the blurred game is visible through the settings. The bottom controls, values and grouping remain visible at the captured scale.

### Configured 2.7.5 on NeoForge 26.2

The original [52111448033](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52111448033) and uncorrected SIU [52111444860](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52111444860) both failed before the title screen. The [publisher file](https://www.curseforge.com/minecraft/mc-mods/configured/files/8403595) references the removed `net.neoforged.neoforge.client.gui.ModListScreen` in the key handler. This blocks subscriber registration even when the default shortcut is unbound. The 26.2 releases supported by SIU, 26.2.0.90, .93, .94 and .95, all expose `client.gui.modlist.ModListScreen.create(Screen)` instead. The correction targets this exact mod version on this loader. It substitutes the factory only for the old allocation with the same parent passed to `Gui.setScreen`. All other checks, key handling and editor code remain the publisher's.

The corrected [SIU run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52112845164) on `caf82ee06` completed 44 checks and 12 frames. After the same Furniture client and server checks, the harness assigns F23 to the unbound shortcut for one press and release through the game keyboard handler. The resulting loader browser shows Configured, Framework, Furniture, both SIU components, the search box and Back. The original binding is restored. Escape returns to the game with the original property value. The [absence run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52112849578) passed 86 checks and 30 frames with the same loader and no Configured. A matching original 26.2 NeoForge image cannot be obtained on the supported loader range. The [Fabric pair above](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52111598820) provides a reference for the Furniture editor only.

## Framework 26.3

The audit has no matching Configured or Refurbished Furniture build for this release. The [enchantment inventory pairs](enchants.md) exercise the shared screen hooks in Framework 0.13.27 directly. Both receipts in each pair match the release hash for NeoForge file 9054859 or Fabric file 9054852.

| Client | Revision | Original | SIU | SIU checks / frames |
|---|---|---|---|---|
| 26.3 NeoForge | `c8d64c935` | [52109479396](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109479396) | [52109475741](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109475741) | 44 / 11 |
| 26.3 Fabric | `c8d64c935` | [52109487151](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109487151) | [52109483271](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109483271) | 35 / 8 |

The test observes the public `FrameworkScreenEvents` callbacks. It requires one `OPENED` for the actual inventory screen, multiple `AFTER_EXTRACT` reports for that same object while hovering different stacks, and the matching `CLOSED` as the player leaves. NeoForge uses `ClientNeoForgeEvents`. Fabric uses `GuiMixin` and `FabricClientEvents`. These callbacks fire naturally on both clients. An inventory already on screen stays open during tooltip changes. This covers screen lifecycle and input around an actual inventory. Framework's optional overlay controller, specialized widgets and context menus require a mod that implements its `Overlayable` interface. Ordinary inventories do not activate them.

## Cupboard, Resourceful Config, Resourceful Lib and ExoConfig

The `settinglibs` profile uses the [audited releases](route-files.csv). These client screens own their entire viewport. They open from the same pause screen on both clients. Each SIU capture also checks that no desktop container was created, the player's inventory menu remains active and the cursor is empty.

* **Cupboard** owns a shortcut to the actual configuration file. Its Forge and NeoForge factories launch an external editor when called. The check verifies the registration without invoking the factory. On Fabric the hook runs when the dummy screen becomes current, so the test verifies its identity and backing config without showing it. The probe reloads the existing Cupboard file and observes the new filename in the client's chat. The 1.21.1 Fabric archive contains no client settings registration or reload notification. Its probe checks that data-only path.
* **Resourceful Lib** resolves the first opening through `ScreenStateManager.getScreen` using the publisher's public API and a real settings screen as fallback. This exercises first-open behavior with no saved state. It does not claim coverage for a third-party client's custom state serialization.
* **Resourceful Config** on the newer releases opens the Mod Configs browser from the registered mod-list entry. NeoForge shows the unpopulated list and its heading when no consumer registers a configuration. Fabric 1.21.1 and 1.21.11 show the publisher's demo entry in the development runtime. The heading and corresponding list match on both clients. On 1.20.1, TemPad supplies the actual registered `TempadClientConfig` to the older library editor.
* **ExoConfig** appears from 1.21.1. The Fabric 1.21.1 release registers the underlying config without providing a Mod Menu action. The other tested versions open the editor, and the probe confirms the live configuration object. On 26.x the publisher supplies the same sample twice to `registerConfigScreens`. The two ExoConfig Test rows and the test translation keys are present on both sides. The test clicks the sample and returns to the picker, then closes it. The editor shows the same name, slider, identifier and nested fields. The probe changes no ExoConfig values.

| Client | Revision | Original | SIU | SIU checks / frames |
|---|---|---|---|---|
| 1.21.1 NeoForge | `43915d6ef` | [52112016380](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52112016380) | [52112012916](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52112012916) | 21 / 4 |
| 1.21.1 Fabric | `43915d6ef` | [52112044601](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52112044601) | [52112041062](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52112041062) | 19 / 3 |
| 1.21.11 NeoForge | `7789d87cd` | [52113135241](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52113135241) | [52113131379](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52113131379) | 21 / 4 |
| 1.21.11 Fabric | `7789d87cd` | [52113142747](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52113142747) | [52113138981](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52113138981) | 21 / 4 |
| 26.1.2 NeoForge | `43915d6ef` | [52112023314](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52112023314) | [52112019836](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52112019836) | 23 / 5 |
| 26.2 NeoForge | `7789d87cd` | [52113151021](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52113151021) | [52113146359](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52113146359) | 23 / 5 |
| 26.3 NeoForge | `7789d87cd` | [52113158733](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52113158733) | [52113155154](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52113155154) | 23 / 5 |

### Cupboard initialization

The initial Forge 1.20.1 [52112030755](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52112030755) and [52112027041](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52112027041) and Fabric 26.1.2 [52112037405](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52112037405) and [52112034074](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52112034074) stopped before opening the editor because no file action was registered. In these versions, `CupboardConfig.initloadAll()` returns when its own initialization flag is false. The only instruction that sets the flag true sits at the end of the unreachable method. The earlier Forge [4.2](https://www.curseforge.com/minecraft/mc-mods/cupboard/files/8889041) and Fabric [4.2](https://www.curseforge.com/minecraft/mc-mods/cupboard/files/8888918) and [4.1](https://www.curseforge.com/minecraft/mc-mods/cupboard/files/8752934) ran the same registration loop without this early return.

The Compatibility mixin only applies to the affected client releases and the verified branch shape. It admits the initial render-thread call. The publisher sets the flag after registering the handlers. Later screen events and the integrated server callback return before registration. Dedicated servers do not load the mixin. No controller opens an external editor automatically. The original observations and the requirement that SIU supply both a registration and fresh chat feedback are separate checks.

The first client correction missed the guard in [52113443157](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52113443157), [52113460147](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52113460147) and [52113451819](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52113451819). The publisher puts a source line label on the early return at bytecode offset 6. The matcher now skips non-executable metadata and also checks that the conditional jump goes to the instruction directly after the return. The runs below compare an original with the dormant guard against SIU with active registration. File actions were never invoked. The paired 1.20.1 Tempad options and 26.1.2 browser, picker and editor retained the same rows, buttons and return paths.

| Client | Original revision and run | SIU revision and run | SIU checks / frames |
|---|---|---|---|
| 1.20.1 Fabric | `2d7b8decf` [52113464518](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52113464518) | `1c7b67be5` [52114704313](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52114704313) | 18 / 3 |
| 26.1.2 Fabric | `2d7b8decf` [52113455939](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52113455939) | `1c7b67be5` [52114700488](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52114700488) | 23 / 5 |
| 26.2 Fabric | `1a0a2c5b0` [52115303943](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52115303943) | `1a0a2c5b0` [52115300127](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52115300127) | 23 / 5 |
| 26.3 Fabric | `1a0a2c5b0` [52115311319](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52115311319) | `1a0a2c5b0` [52115307657](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52115307657) | 23 / 5 |

### Clickable Advancements

The later `settinglibs` profiles include a real Cupboard consumer, Clickable Advancements, on its ten targets. The comparison metadata now requires the extra release. The server awards `minecraft:story/mine_diamond` in the disposable world. The client opens chat and locates the actual `RUN_COMMAND` action on the rendered announcement. A real left click must open the vanilla advancements screen with the correct diamond widget in its selected tab. The test observes a flash and waits for the publisher to finish its 160-tick cycle and restore the originally earned progress object. Escape returns to the world. A direct invocation of the handler would miss chat hit-testing, command interception and listener cleanup.

The announcement appears above the edit field without moving the hotbar. The tree remains a native, full-screen view on both clients and uses Minecraft's own layout on each release. On 1.21.1 the diamond is on the upper branch and on 26.1.2 it is in line with the iron ingot. The SIU captures preserve those placements, the gold earned frame, adjacent book and equipment icons and Done button. This checks the publisher's default tree. Third-party replacements for the advancements screen are outside this profile.

| Client | Revision | Original | SIU | SIU checks / frames |
|---|---|---|---|---|
| 1.21.1 NeoForge | `50e551b29` | [52115558250](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52115558250) | [52115554255](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52115554255) | 28 / 6 |
| 26.1.2 NeoForge | `50e551b29` | [52115565540](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52115565540) | [52115561760](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52115561760) | 30 / 7 |
