# Video menus and shader packs

All of these screens own the full display. They have no container menu, cursor stack or player cells. SIU leaves their settings, tabs, scrolling, shader loading and validation with the publisher. The [hosted controls](../../functional-tests/src/main/java/org/siu/fixture/VideoControls.java) open Options from Pause, click Video Settings, focus Sodium's search and type `show fps`. The two **Show FPS** rows belong to Sodium Extra. They remain in the results column clear of the category sidebar and bottom controls. Closing restores the same parent screens. The Iris shortcut then opens the native shader list. There must be both Euphoria output and an original BSL pack. Typing `bsl` must leave just the BSL file. These checks also return to the world and open the SIU inventory before and after a resource reload. No SIU session or carried stack may be left over the settings.

## Pack graphics files

The [isolated profiles](../../qa/atm/videopack.py) take the five actual graphics mods and four or six shader archives directly from each pack lock, on the pack's NeoForge version. Both SIU profiles passed 29 checks and stages with eight captures. ATM10 uses Sodium 0.8.13 with Iris 1.8.14-beta.1. ATM11 uses Sodium 0.9.2 with Iris 1.11.4. Both include Extra 0.9.5, Iris Search 1.9.0 and Euphoria 1.11.7-r5.10.1. The pack list retains native shortening of long filenames. The original and desktop clients both show the search result above the drag target with the pack controls below.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.21.1 | NeoForge | [52251531590](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52251531590) | [52251527435](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52251527435) | [52252167031](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52252167031) |
| 26.1.2 | NeoForge | [52251540556](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52251540556) | [52251535767](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52251535767) | [52252171383](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52252171383) |


## Standalone releases

These use the audited renderer and extension releases and the ATM11 archive selection, including both Complementary editions. The 1.21.11 NeoForge check uses the production loader, where the renderer receives the actual graphics device. The development client failed during initialization in [52252404479](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52252404479). Fabric uses Loader 0.20.1 for the newer Extra releases. Each modern SIU launch in this table passed 29 checks and stages with eight captures.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.21.1 | NeoForge | [52253740561](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253740561) | [52253735321](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253735321) | [52254688652](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52254688652) |
| 1.21.11 | NeoForge | [52253376385](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253376385) | [52253371529](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253371529) | [52254480253](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52254480253) |
| 26.1.2 | NeoForge | [52253751389](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253751389) | [52253746480](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253746480) | [52254485099](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52254485099) |
| 26.2 | NeoForge | [52253761527](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253761527) | [52253756538](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253756538) | [52254489907](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52254489907) |
| 26.3 | NeoForge | [52252400206](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52252400206) | [52252396036](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52252396036) | [52253410209](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253410209) |
| 1.21.1 | Fabric | [52256786460](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52256786460) | [52257525322](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52257525322) | [52258286058](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52258286058) |
| 1.21.11 | Fabric | [52253405326](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253405326) | [52253400781](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253400781) | [52254494659](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52254494659) |
| 26.1.2 | Fabric | [52253768283](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253768283) | [52253764845](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253764845) | [52254693638](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52254693638) |
| 26.2 | Fabric | [52253780190](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253780190) | [52253773515](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253773515) | [52254698890](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52254698890) |
| 26.3 | Fabric | [52253395823](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253395823) | [52253390811](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253390811) | [52254172539](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52254172539) |


Fabric 1.21.1 uses a hosted Loom conversion. The renderer failed in the [ordinary development run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253386059) and [Loom-only run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52254470196). Two Iris selectors name a class and method without a descriptor, which the development remapper dereferences. [Fabric staging](../../qa/atm/fabric.py) verifies the upstream digest and completes exactly those two constants with the method descriptors already present in Iris's reference map. Both hooks stay enabled. The check verifies the mapped rain and armor methods in the loaded runtime. This evidence covers the named development client. An untouched production Fabric launch remains a separate check. No transformed Iris file is distributed or required for installation.

## Renderer without Iris

On 26.1.2 and 26.2, Sodium 0.9.4 excludes Iris through 1.11.4. Both loaders reject that combination, as shown by [52252842913](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52252842913) and [52252391564](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52252391564). The shader checks above use [compatible releases](../../qa/atm/iris-renderers.json) of Sodium 0.9.2 and Extra 0.9.5. The following runs exercise the audited Sodium 0.9.4 and Extra 0.9.6 without Iris. Each desktop passed 24 checks and stages with six frames. The NeoForge 26.1.2 pair uses ATM11's loader after [52253785615](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253785615) stopped in MixinExtras on the earlier loader.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 26.1.2 | NeoForge | [52254683978](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52254683978) | [52254678524](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52254678524) | [52255636319](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52255636319) |
| 26.2 | NeoForge | [52253801575](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253801575) | [52253796476](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253796476) | [52254703124](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52254703124) |
| 26.1.2 | Fabric | [52253811246](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253811246) | [52253806320](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253806320) | [52254708088](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52254708088) |
| 26.2 | Fabric | [52253821336](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253821336) | [52253816485](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52253816485) | [52255089587](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52255089587) |


These are UI checks. They do not measure shader frame rates or certify hardware-specific graphics output. The [pack timing measurements](pack-performance.md) have separate conditions.

## Generated pack options

On both pack versions the title-screen check selects the generated Complementary Reimagined + Euphoria entry, enters Shader Pack Settings, clicks Search and types `bloom`. The first results include Bloom, strength and smoothing. Both clients retain the Euphoria controls, scrolling pack title, native two-column settings and search layout. The test turns shaders off via Iris before joining the world, then checks inventory and resource reload. Each SIU run has 23 passes and five frames. These are isolated checks with the actual pack graphics files.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.21.1 | NeoForge | [52258768583](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52258768583) | [52258763645](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52258763645) | [52259690867](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52259690867) |
| 26.1.2 | NeoForge | [52258778498](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52258778498) | [52258773233](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52258773233) | [52259696617](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52259696617) |


## Forge 1.20.1

Oculus 1.8.0 uses Embeddium 0.3.31. The [first attempt](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52257203624) expected the newer Sodium options class. The legacy client uses Done to return to Pause. In [52259067178](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52259067178) the hosted launcher put shader packs next to the remap inputs. Staging them under the running client's `shaderpacks` folder gave 27 passes and seven frames. The Iris Search field sits above the enable switch, the BSL filter leaves one row, and the bottom settings and confirmation controls stay accessible. This verifies the two extensions with the Forge renderer.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52259920085](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52259920085) | [52259915126](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52259915126) | [52261173377](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52261173377) |


## Fabric 1.20.1

The original [52259076660](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52259076660) and uncorrected SIU [52259071909](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52259071909) both put **Shaders Enabled** over **Search Shader Packs**. A click changed the shader state. Iris Search 1.9.0 requests a reserved header but its position setters are missing on this Minecraft version. For this release with Iris 1.7.6 the [list correction](../versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/fabric/IrisPackListMixin.java) moves the list's actual top bound by the extension's own requested height when its search bar is visible. This moves rendering and click handling together without moving the settings row at the bottom.

In [52261260794](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52261260794) the field, toggle and first pack are three separate rows. The check clicks the field, types `bsl`, requires only BSL and verifies that the enable state has not changed. Sodium 0.5.13 and Extra 0.5.9 also exercise their legacy video controls. There are 29 passes and eight frames. The original failed at filtering and has no successful paired review. The separate client without Iris Search passed 17 checks and stages in [52261265880](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52261265880).
