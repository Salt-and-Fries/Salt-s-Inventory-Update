# Additional JEI plugin checks

## Almost Unified

The hosted observer supplies two equivalent shapeless recipes under distinct test namespaces for the same horse armor. Only the `unified` and `unifiedpack` scenarios load them. Lookup uses the real inventory item, JEI's recipe key, the published crafting category and the published decorator's client recipe link. The link must report a duplicate from one of the two fixture namespaces. The desktop must have a single row. On return the server must still own the original subject and the cursor must be clear.

In the first desktop captures ([52310408793](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52310408793), [52310437234](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52310437234), [52310422059](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52310422059), [52310451572](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52310451572), [52310465537](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52310465537)) the ten-pixel badge responded but its tooltip ran past the right edge. JEI translates the pose to the recipe. Almost Unified passed the local pointer through to Minecraft's screen positioner. Compatibility now restores screen coordinates for the native tooltip, retaining depth, style and the caller's pose. It also removes the fixed 200-pixel deduction from the wrap width on the desktop. The corrected badge stays at the recipe corner. The hint now fits on its left, including the title, both status lines and the warning. Moving away removes it on all five pairs.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52311281115](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52311281115) | [52311996417](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52311996417) | [52313245841](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52313245841) |
| 1.21.1 | NeoForge | [52311263739](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52311263739) | [52311989986](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52311989986) | [52313010069](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52313010069) |
| 1.20.1 | Fabric | [52311288061](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52311288061) | [52312009182](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52312009182) | [52313251908](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52313251908) |
| 1.21.1 | Fabric | [52311275114](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52311275114) | [52312003141](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52312003141) | [52313017324](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52313017324) |


The first original observers returned before the inventory reload capture. All five failed the coverage check. The reruns above and below include that step. Original at `7d25e4241`, desktop at `08d1a1dc6`, 26 checks and five captures per desktop. The two 1.20.1 runs cover 0.11.0 and the standalone 1.21.1 runs cover 1.5.0. The exact ATM10 NeoForge 1.4.2 run used [52311269557](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52311269557), [52312015402](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52312015402) and paired review [52313023214](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52313023214). These checks exercise the plugin and its sync with JEI independently of the larger pack scripts.

## Just Enough Mekanism Multiblocks

Both releases use the existing JEI recipe surface. The calculator handles mouse flags on its next draw. The harness sends window input to the actual controls and waits for their effects. It opens Dynamic Tank, Induction Matrix, Thermoelectric Boiler, Thermal Evaporation, SPS, lasers, turbine, fission and fusion via real uses lookups with Mekanism and Generators installed. The individual diagrams and lists retain their original scale and controls within the desktop recipe window. The player inventory stays separate.

For Dynamic Tank, swap Costs and Results, add a unit of width, open the upstream preview, hover the same block, drag the model, hide a layer and reset. Both comparisons show the block tooltip, cropped 2/3 model and restored 3/3 view. The test checks rotation and render height, returns to the same parent with width preserved, reverses the width change and checks the server and cursor. The other eight categories have opening and layout coverage. Only Dynamic Tank has the full edit sequence.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52316574007](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52316574007) | [52316567503](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52316567503) | [52318009332](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52318009332) |
| 1.21.1 | NeoForge | [52316560641](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52316560641) | [52316553583](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52316553583) | [52318015807](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52318015807) |


Original and desktop at `a9e837ad8`, 107 checks and 20 captures per desktop. ATM10 uses 7.23. The standalone 4.27 plugin requires Forge 47.4.6 or later ([52312571765](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52312571765)). Its profile uses 47.4.29.

## JEI Stuff and shared ingredient choices

Both pack releases have five category classes. Look up uses of paper for Firework Crafting and recipes for obsidian, rotten flesh, emeralds and diamond ore for Fluid Interactions, Chest Loot, Villager Trades and the ore distribution chart. The first attempt with a plain rocket failed in both original clients ([52310903536](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52310903536) and [52310914670](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52310914670)). The recipe output has explosion data. Starting from paper reproduces the native route without manufacturing output components. The paired captures cover all five layouts, their hover information and the pinned output. Entries can cycle or appear in different order.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.21.1 | NeoForge | [52316371306](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52316371306) | [52319861000](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52319861000) | [52320784498](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52320784498) |
| 26.1.2 | NeoForge | [52316358986](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52316358986) | [52319855010](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52319855010) | [52320789947](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52320789947) |


Original at `9ece68149`, desktop at `6816cd613`. Each desktop recorded 70 checks and 15 captures. These profiles use the exact pack JEI and plugin files. The 26.1.2 check without JEI Stuff also passed ([52319867078](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52319867078), 162 checks and 23 captures).

* **Ingredient choices.** JEI advertised Shift to pin a cycling ingredient, but its input controller required the standalone Recipes screen. The new optional browser contract lets the provider supply a grid. Core owns the pointer gesture and lifetime. Compatibility uses JEI's cycling key, displayed ingredients, native grid, scrollbar, rich descriptions and background. This requires access to JEI implementation classes. On older releases without the feature, normal recipe overlays remain available. The desktop releases the grid on key release, movement of the source recipe, navigation, removal or a modal. A press that ends elsewhere cancels. A release on the same ingredient opens recipes or uses according to the button.
* **Overlapping descriptions.** The first hover captures ([52316365114](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52316365114) and [52316352379](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52316352379)) showed the description behind or across the grid. It now occupies its own layer, first to the side, then above or below when space is tight. Compare [52317971141](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52317971141) and [52317977714](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52317977714). Shared crafting choices also ran on Forge 1.20.1 ([52317983616](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52317983616)), Fabric 1.21.11 ([52317991310](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52317991310)), NeoForge 26.2 ([52317997587](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52317997587)) and Fabric 26.3 ([52318003574](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52318003574)). The live checks pin, hover, cancel off-grid, select and check focus and an empty cursor. Unit checks cover both mouse buttons, modifier release mid-click, missing and moved recipes, scrollbar capture ([52316391404](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52316391404)) and position limits ([52317964849](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52317964849)).
* **Missing lava cube.** In [52317977714](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52317977714) the ATM11 recipe accepted hover over a blank input. The publisher supplied local bounds to the GUI sorting pass and a separate translated pose to the drawing pass. Compatibility now transforms the bounds before intersecting the screen clip, only for the desktop on 26.1.2. The final paired frames show the two native fluid cubes, arrow and obsidian. A pixel check requires visible lava and water at the recipe on both pack versions.

The hosted validation at [52318464932](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52318464932) also exercises the updated desktop fixture, full-stack transfers, source lock lifetime and shared source registration checks. The earlier source checks at [52315542117](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52315542117) assumed local-only mixins and outdated method bodies. The run at [52317315839](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52317315839) exposed an uninitialized headless pin and three tests reflecting a removed transfer signature. The focused reruns [52318451172](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52318451172) and [52318458496](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52318458496) retain their original behavioral assertions.

## World recipes and spawner modifiers

The JEI plugin owns the artwork and ingredient layout. The clients use real inventory R or U lookups, select each registered category, hover inside its local layout, then check the original server stack and desktop clearance. Both In-World Recipes releases require BBL Core's ChanceResult during initialization, despite omitting it from NeoForge metadata. The original clients failed without it in [52325246998](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52325246998) and [52325261125](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52325261125). The isolated profiles now provide 1.3.22 or the ATM11 file 8940984. The pack itself already has this dependency.

The 1.21.1 publisher registers eight categories but leaves example data outside the active recipe folder. The `worldtabs` fixtures alone add small samples for timed conversion, click interaction, item and fluid immersion results, lightning, block transformation, item transformation on a block and item transformation on an entity. They never enter the shipped JARs. On 26.1.2 the original mud recipe shows its triggers, water bottle condition, mud and bottle results through the rich information tooltip. The hover and recipe display checks do not assert the outcome of every world action.

The same clients look up Campfire uses in Apothic Spawners. Both the normal and reversed Burning layouts and the campfire tooltip remain visible. The 1.21.1 build uses the signed stat presentation and 26.1.2 uses On and Off. On `8c64a62b9` the SIU profiles passed 105 checks with 20 frames and 35 checks with six frames respectively.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.21.1 | NeoForge | [52326104497](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52326104497) | [52326098286](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52326098286) | [52327045372](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52327045372) |
| 26.1.2 | NeoForge | [52326116532](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52326116532) | [52326110323](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52326110323) | [52328824196](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52328824196) |

### Apothic Spawners in the world and inventory

For the pack builds 8469405 and 8529719, `spawnstats` on `07476bfcb` starts with a plain placed spawner. The player aims at its real hit result, uses a campfire and spends it. Holding Control expands the Jade display. In both comparisons the live stats include Burning. The server obtains the modified block's clone stack and places a copy in inventory. The client checks the entire stack, hovers the item, holds Shift to replace the hint with stats including Burning and releases it to restore the original hint. After closing, the server checks the cursor and the unchanged stack before cleanup.

Each desktop passed 23 checks with seven frames. The stat lines and values remain legible in the same order as the original. Keep the native providers for Jade, item details and JEI. The clone step exercises the data provider directly. This does not cover mining drops or the Creative pick key.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.21.1 | NeoForge | [52329721626](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52329721626) | [52329714666](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52329714666) | [52330882145](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52330882145) |
| 26.1.2 | NeoForge | [52329734186](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52329734186) | [52329728111](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52329728111) | [52330887934](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52330887934) |


### Tree Tap, CobbleGen Galore and Hardened Armadillos

The `harvesttabs` clients at `0074cd361` use the plugins' shipped data. They open uses or recipes from the inventory, select the native category, check the first recipe, hover the local slot and close with the original server stack and empty cursor. The 1.20.1 and 26.1.2 desktops each passed 25 checks with four frames. The combined 1.21.1 profile passed 45 with eight.

* Tree Tap's enabled crying obsidian extraction leads to a water bucket. Its example oak log recipe is gated on a nonexistent mod. The input hover shows Crying Obsidian with an unobstructed result.
* CobbleGen Galore shows water, the cycling generator, opposing arrows and lava. Hovering the center returns Cobblestone on both pack versions. The generator variant can differ between frames.
* Hardened Armadillos registers information for the scute through JEI. The native information panel and SIU both display the complete exception to brushing and periodic drops. Hovering the slot shows the scute tooltip. The test checks the published instructions, without simulating animal drops.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52332775025](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52332775025) | [52332768277](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52332768277) | [52334087820](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52334087820) |
| 1.21.1 | NeoForge | [52332789468](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52332789468) | [52332782059](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52332782059) | [52333763713](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52333763713) |
| 26.1.2 | NeoForge | [52332801861](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52332801861) | [52332795575](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52332795575) | [52333769894](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52333769894) |


### Generator details and tap placement

In `harvestgear` on `0fb1409ee`, Creative search and transfer use the existing Functional Blocks and Tools & Utilities categories. Hovering the Stone and Diamond Block Generators in Creative and in survival shows speed values of 1 and 32. The server checks the full retained stacks. Tree Tap's held item has no such line with the pack dependencies. The player places the tap by aiming at crying obsidian and using the highlighted face. Retargeting its narrow outline displays the Jade speed modifier (1.0). The server checks the spent tap, placed block entity, inventory menu and cursor before cleanup.

These are separate from the recipe comparisons above. The three desktops passed 34, 58 and 42 checks with seven, fifteen and ten frames in table order. This covers the mod UI. It does not time the entire bucket filling cycle or test TerraFirmaCraft recipes.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52335544353](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52335544353) | [52335538006](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52335538006) | [52336814853](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52336814853) |
| 1.21.1 | NeoForge | [52335556949](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52335556949) | [52335550386](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52335550386) | [52336444066](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52336444066) |
| 26.1.2 | NeoForge | [52335569712](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52335569712) | [52335563222](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52335563222) | [52336334307](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52336334307) |


### ExperienceLib and the JEI owner line

The original JEI overlay shows the Experience ingredient with a blue italic ExperienceLib line. The [earlier 1.21.1 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52336565941) and [52337108886](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52337108886) on 26.1.2 show the name missing in SIU. The renderer supplies the first line. JEI's mod ID helper supplies the second line according to the player's display settings. Compatibility now requests that formatted component for the typed ingredient on all six Minecraft releases and leaves an existing final owner line alone. The shared tests cover immutable renderer output, hidden names, styling and duplication.

`xpcatalog` at `e89434a59` selects the actual XP type in SIU. Searching for the mod while excluding the fluid and bucket isolates the same one-point ingredient in the native overlay. The two original and two desktop captures confirm the same icon and both lines. The desktop additionally requires exactly one owner, a miss, recovery, a cleared search, close and server inventory checks. Clearing keeps the chosen XP tab in SIU, while the original unfiltered list returns to all ingredients. Each desktop passed 25 checks with five captures. The two tested versions are ExperienceLib 1.2.1 in ATM10 and 2.1.1-build-29 in ATM11.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.21.1 | NeoForge | [52337902709](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52337902709) | [52337896785](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52337896785) | [52338847613](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52338847613) |
| 26.1.2 | NeoForge | [52337914383](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52337914383) | [52337909062](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52337909062) | [52338854602](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52338854602) |


## JEI catalyst navigation

Pressing U over a Fluid Sourcelink exposed a gap in the desktop's JEI query. The original looked up both ingredients and the blocks used to run recipes. The desktop requested only inputs and offered block tags in [52338652696](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52338652696) and [52338664620](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52338664620). The client now builds one focus group using JEI's own role selection for category discovery, recipe lookup and layout. Uses includes INPUT and CATALYST through 1.21.1, then INPUT and CRAFTING_STATION. Recipes still uses OUTPUT alone. This preserves JEI's matching rules and ordering.

The desktop runs at `19436fee3` exercised StarbuncleMania on the two older versions and vanilla campfire cooking on 26.1.2. The two original Sourcelink runs used `28cd4b322`.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52338658642](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52338658642) | [52340278997](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52340278997) | [52341784798](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52341784798) |
| 1.21.1 | NeoForge | [52338669266](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52338669266) | [52340286707](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52340286707) | [52341468542](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52341468542) |
| 26.1.2 | NeoForge | [52340326757](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52340326757) | [52340320266](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52340320266) | [52341462555](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52341462555) |

The fluid views show all three conversions and their tooltips. The campfire case includes the potato, workstation hover and cobblestone generation across 35 checks and six frames. The paired captures verify navigation in Minecraft. Separate ingredient tests [52340334515](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52340334515) and [52340341187](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52340341187) covered immutable projections, limits and owner lines across six targets apiece, each with 24 executed cases and zero skips or failures. The latter includes the minimum NeoForge 26.1.2 loader. See [Ars recipes](ars.md#recipe-viewer) for additional categories and [the arrow repair](ars.md#fluid-sourcelink-arrows) for a rendering defect independent of focus selection.
