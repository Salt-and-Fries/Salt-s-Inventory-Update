# Pack scripts, inventory menus and Ponder

## Selectors and real storage

KubeJS and KubeGroovy expose two different interactions to a script. A selector may put an action in **any** visible player slot. The grid that looks like the player's inventory is part of the selector. A real storage menu instead owns a container, its dimensions and its transfer rules. Treating either like the other can dispatch actions to storage or present the same inventory twice.

* Keep the three-argument `openChestGUI` on the ordinary player menu. `NativeOnlyMenus` excludes the exact anonymous `ServerPlayerKJS$2` and `ServerPlayerKGY$2` providers before capture. In the reviewed releases these providers capture `ChestMenuData`. Check that field and the constructed type when updating either mod. The per-menu check also rejects their custom selectors without opting unrelated vanilla chests out of SIU.
* Core's `DesktopMenuBindings.excludeProvider` accepts a binary class name. Registration participates in integration rollback. A check after creation was too late. On [52366154804](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52366154804) the clicks worked and the visible inventory returned, but discarding the probe had already called the publisher's `removed` callback. The original [52366160469](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52366160469) passed. The regression now requires zero closes at first display and exactly one close after both clicks.
* `openInventoryGUI` creates a real `kubejs:menu` or `kubegroovy:menu`. Preserve its native grid, title and opening bytes. The desktop supplies the frame and player inventory, and the publisher performs the shift transfer. The real 27-slot example occupies three rows. Its storage slot 26 still shows the Diamond tooltip and moves seven diamonds into the player inventory. A new opening puts one diamond in slot zero and leaves the last slot empty.
* Test both calls with an integrated server. The original slot 9 holds three apples. The selector displays an emerald in the top row and gold in the first apparent player cell. Click both and check callback order, no carried stack, retained apples and no gold in the server inventory. A simple screenshot of the selector cannot demonstrate these properties.

The named-button comparisons use `f49f24aa3`. For NeoForge 26.1.2 the KubeJS pair uses explicit slot actions at `c1f24e5ed` as described below. Each desktop run recorded 23 passes and nine captures. Reviewed frames include the selector, last-slot hover, transfer and reopened grid. The original inventory rows remain only on the selector. The storage window's own border and last row are intact.

### KubeJS

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52367773874](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52367773874) | [52367768472](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52367768472) | [52369104461](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52369104461) |
| 1.21.1 | NeoForge | [52367749386](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52367749386) | [52367743390](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52367743390) | [52368956832](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52368956832) |
| 26.1.2 | NeoForge | [52368951085](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52368951085) | [52368944416](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52368944416) | [52369672997](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52369672997) |
| 1.20.1 | Fabric | [52367762565](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52367762565) | [52367755580](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52367755580) | [52368961209](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52368961209) |


### KubeGroovy

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 26.1.2 | NeoForge | [52367785912](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52367785912) | [52367779488](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52367779488) | [52368968695](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52368968695) |


### Named buttons on NeoForge 26.1.2

The audited KubeJS 8.0.9 beta requires NeoForge 26.1.2.110 or later. The production comparisons use 26.1.2.130. Original [52368930621](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52368930621) and SIU [52368924823](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52368924823) both failed in `ChestMenuData.button` when naming an icon. The JVM could not resolve the inherited holder-returning `kjs$self` methods. The independent `scriptcells` profile calls the publisher's slot setters directly and remains a useful original control.

At `dbf252ff9` Compatibility supplies only that missing concrete method on ItemStack when the installed KubeJS version is exactly `26.1.2-8.0.9`. The concrete implementation returns the stack itself, matching the publisher's own covariant method. The [named path](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52369978792) checks both client-visible names, both callbacks and the full transfer journey. Explicit slots [52369985546](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52369985546) and KubeGroovy [52369991723](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52369991723) also passed. Titanium [52369998020](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52369998020) exercised the shared version gate without KubeJS. The original named path still has no successful capture on this version.

## PonderJS

The older checks install a small client script registering a scene on a diamond via `Ponder.registry`. Both 1.20.1 loaders recorded 27 checks and four captures. On Fabric file 5306374 requires the older embedded Ponder API. Create 0.5.1-f polls the forward binding itself. `LegacyPonderFocus` reserves it only on an enabled tooltip for a registered subject while the key is held. Forge file 7188949 uses Create 6 and its standalone Ponder binding. The two original and desktop comparisons show the same sample title, instruction and checkerboard base. Verify a stationary player while holding the binding, playback beyond 24 ticks, Backspace to the inventory, the retained item on both sides and movement after leaving the slot.

The 1.21.1 comparison uses ATM10's own PonderJS 2.4.0 script for the Mekanism fission reactor casing. Both clients show the Ponder prompt and the same reactor scene. Block animation advances between captures. The original player inventory and SIU desktop each return after leaving the guide. The full pack supplies this scene without the sample diamond script.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52368582787](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52368582787) | [52368576503](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52368576503) | [52370739192](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52370739192) |
| 1.21.1 | NeoForge | [52366624659](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52366624659) | [52366618398](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52366618398) | [52369391866](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52369391866) |
| 1.20.1 | Fabric | [52368570412](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52368570412) | [52368564422](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52368564422) | [52369667724](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52369667724) |


## Pack overrides

The `05a05385e` production comparisons passed on both original clients and both SIU clients. ATM10 recorded 814 desktop checks and 132 captures. ATM11 recorded 612 and 99. The pack-authored Allthemodium ore tooltips in `pack-ore` include the Netherite tool requirement and Deep Dark biome instruction on both sides. ATM10 runs KubeJS 2101.7.2-build.381 with KubeJS Tweaks 1.0.7. ATM11 uses KubeGroovy 1.0.4. The separate inventory examples above exercise optional script APIs outside the unchanged packs.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.21.1 | NeoForge | [52366624659](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52366624659) | [52366618398](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52366618398) | [52369391866](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52369391866) |
| 26.1.2 | NeoForge | [52366636915](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52366636915) | [52366630703](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52366630703) | [52369435472](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52369435472) |

