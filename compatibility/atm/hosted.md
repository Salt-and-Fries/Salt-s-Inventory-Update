# Auroral, Botany Pots, Botany Trees, Mama’s Herbs and Harvest and The Undergarden

## Publisher targets

[The hosted routes](../../qa/atm/hosted.py) use the actual ATM10 8.8 and ATM11 1.0.0 locks on 1.21.1 and 26.1.2 NeoForge. [Other releases](../../qa/atm/hosted.json) have separate SHA-512 pins. The profiles retain More Red and Item Collectors where already covered. A Fabric run loads Botany Pots and its libraries without the Forge-family workstations.

| Project | Game and loader | Publisher version | Surface |
| --- | --- | --- | --- |
| Auroral | 1.21.1, 1.21.11, 26.1.2 and 26.3 NeoForge | 1.1.6, 1.0.4, 1.5.12 and 1.5.12 | Cold Brewing Stand and [GuideME book](guideme.md) |
| Botany Pots | 1.20.1 Forge and Fabric | 13.0.43 | Both pots use `botanypots:pot_menu` |
| Botany Pots | 1.21.1 NeoForge and Fabric | 21.1.44 | Separate basic and hopper menus |
| Botany Trees | 1.20.1 Forge and Fabric | 9.0.20 | Oak crop and drops in the Botany Pots hopper |
| Botany Trees | 1.21.1 NeoForge and Fabric | 21.1.7 | Oak block crop and tree loot table in the hopper |
| Mama’s Herbs and Harvest | 1.21.1 NeoForge | 1.21.1-30 | Cheese shelf, jar, spice jar and guide |
| The Undergarden | 1.20.1 Forge | 0.8.14 | Status effects and equipment HUD |
| The Undergarden | 1.21.1 and 26.1.2 NeoForge | 0.9.7 and 0.9.9 | Infuser, recipe book and HUD |

### Two 1.21.11 listing errors

The [target inventory](targets.csv) preserves both listings. Checking the actual primary files and their `META-INF/neoforge.mods.toml` declarations rules out loading them on 1.21.11. The hashes in [inspection.csv](inspection.csv) identify the binaries.

* [Mama’s Herbs and Harvest qf9AUBCC](https://modrinth.com/mod/vTwXWT6w/version/qf9AUBCC) includes 1.21.11 in the website tags. Its sole download `herbsandharvest-1.21.1-11.jar` requires Minecraft `[1.21.1]` and NeoForge `[21.1.219,)`. The pack’s newer 1.21.1-30 still requires `[1.21.1]`. Both the config and mod entry point of the advertised build reference `net.minecraft.resources.ResourceLocation`.
* [The Undergarden kMASQao1](https://modrinth.com/mod/Ejfl5qDL/version/kMASQao1) lists every 1.21 patch. Its sole download `The_Undergarden-1.21.1-0.9.7.jar` requires Minecraft `[1.21]` and NeoForge `[21.1.181,)`. The digest is identical to [the ATM10 file](https://www.curseforge.com/minecraft/mc-mods/the-undergarden/files/9627936). Its `InfuserBlockEntity` and `UndergardenPortalForcer` also link to `ResourceLocation`.

The 1.21.11 game uses `net.minecraft.resources.Identifier`. No matching publisher port was found for either mod. Neither is part of the green 1.21.11 Auroral profile. Reopen those two rows when the publishers supply compatible binaries.

## Work areas and evidence

[WorkstationWindows](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/WorkstationWindows.java) keeps the native art, original slots and live controls in a single SIU frame. The title, inventory and hotbar come from the desktop. Original menus still own transfers and processing.

* **Botany Pots.** [Forge original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51908135569), [Forge desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51908131927) and [Fabric desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51908160235) show both 13.x forms. The seed and soil wells stay centered in the basic pot. The left book button survives the crop, and the hopper’s four by three output grid remains intact. The legacy publisher binds an empty click handler to that button. SIU preserves the button. The [modern Fabric original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51908143535) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51908139448) replace the icon with a harvest tool slot on the hopper. The extra cell moves the first output from index 2 to 3.
* **Auroral.** The [26.3 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51908152541) draws bubbles up to y=14. The [initial desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51908148487) began at y=16, the first slot border. Two more pixels above the top wells preserve the animation. The stand keeps its three bottles, ingredient, snowball, pipes, fuel bar and brewing arrow. Auroral 1.0.4 predates the translated stand tooltip used on the other three releases.
* **Mama’s Herbs and Harvest.** Keep the shelf’s aging indicators between its wells. The jar windows give the header controls room without adding fictitious slots. Right-clicking the guide opens the publisher’s full-screen reader. [The guide steps](../../functional-tests/src/main/java/org/siu/fixture/HerbsGuide.java) use its rendered hit areas for the introduction, bookmark, contents tab, bookmark return and removal. Bookmarks are checked during the open session. Persistence across a server inventory resync is outside that check.
* **The Undergarden.** 0.8.14 has no Infuser screen or menu class. [Virulence and Brittleness](../../functional-tests/src/main/java/org/siu/fixture/HostEffects.java) exercise the heart and armor overlays with a helmet equipped. The newer Infuser has a native recipe book and a four-slot working area. The dimension loading backgrounds on those releases extend the game’s loading screens and remain outside desktop menu routing.

[The machine steps](../../functional-tests/src/main/java/org/siu/fixture/HostFixture.java) supply the same items in both clients. They check real cooking or growth outcomes, quick transfer and balances. Only the hopper pot’s growth clock is advanced. The publisher recognizes the soil and crop, creates the drops and keeps the planted carrot. The [early reference failure](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51909146001) exposed a generic sample of 32 dirt in a bottle slot. Reference placement now starts those machines empty and loads them through clicks.

## Hosted runs

Each link identifies the checked commit in a GitHub-hosted Minecraft run. Counts include the other workstations in that profile. The original column is a separate launch without SIU. The Fabric rows exercise Botany Pots without the Forge-only mods.

| Game and loader | Original | Desktop | Desktop checks | Desktop frames |
| --- | --- | --- | ---: | ---: |
| 1.20.1 Forge | [158d16188](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910592978) | [60e4180ce](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51911512340) | 94 | 16 |
| 1.20.1 Fabric | [4db9b09c5](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51909820763) | [cc2a8f271](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916376351) | 69 | 10 |
| 1.21.1 Fabric | [30befc81b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910407695) | [30befc81b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910404056) | 69 | 10 |
| 1.21.1 NeoForge | [cac40e9e3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914566939) | [0e427dcd0](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51926184845) | 277 | 51 |
| 1.21.11 NeoForge | [30befc81b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910400163) | [30befc81b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910396083) | 139 | 25 |
| 26.1.2 NeoForge | [8724b3fb5](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912214044) | [0e427dcd0](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51926188006) | 212 | 41 |
| 26.3 NeoForge | [4db9b09c5](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51909816423) | [4db9b09c5](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51909812809) | 45 | 8 |

The 1.21.1 Fabric harvest comparison shows the same planted carrot, dirt, hoe silhouette and stack of three carrots in the first output. The 26.3 stand now shows the complete top bubble and the same gray tooltip line in both clients. The older 1.21.11 stand shows its name alone. On 1.21.1 NeoForge the cheese moved from raw input to aged output and the guide displayed a gold bookmark, intact outer tabs and both page arrows. The Infuser’s opposite catalyst well showed the native red cross while the helmet processed. The result retained seven damage and gained the infusion component.

The [1.20.1 Forge pre-adjustment desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51909805593) exposed a separate placement problem. Open the `host-effects-hud` and `host-effects-inventory` frames at GUI scale 2. The Virulence and Brittleness rows beside Character in the lower left obscured the player’s armor and hearts. [The common placement calculation](../../versions/common/src/main/java/com/salts_inventory_update/layout/CharacterEffectsPlacement.java) protects the visible center HUD and tries the opposite side or space above and below Character when a neighboring window is present. It operates in scaled GUI pixels and leaves the player’s window positions alone. In the [new 1.20.1 desktop frame](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51911512340) the bottom edge of the two rows is at y=793 of 900. The armor and heart rows below are legible.

### Infuser recipe book

[HostRecipeBook](../../functional-tests/src/main/java/org/siu/fixture/HostRecipeBook.java) distinguishes two publisher policies. On 26.1.2 an unlocked Mysterious Totem is searchable. Clicking its recipe while missing the ingredients shows three ghost stacks in the original and the desktop. The real server menu stays empty. In 1.21.1 The Undergarden implements `InfusingRecipe.isSpecial()` and excludes this recipe from the list. An earlier [1.21.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51910790801) timed out waiting for a button that the publisher never offers. Use the empty search result and the actual manual conversion as separate checks on that version.

In the 26.1.2 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912214044) the blue catalyst sits above the empty well graphic. The [earlier desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912210820) drew a dark outline on top of it. [InfuserScreenMixin](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/InfuserScreenMixin.java) lets the publisher render the empty Utherium and Rogdorium wells at their initial layer. Recipe previews and disabled-side overlays then follow the original draw order. The desktop retains actual stacks and clicks. On `0e427dcd0`, both Infuser targets passed `infuser-catalyst-layer`. The 26.1.2 `infuser-book-ghost` comparison shows the blue catalyst unobscured in the right well and the empty left well unchanged.

### Botany Trees

The [paired fixture](../../functional-tests/src/main/java/org/siu/fixture/HostFixture.java)
uses a green terracotta hopper pot. Planting the sapling above the soil,
harvesting and taking the output all use Botany Pots' existing menu.
The addon supplies `recipes/minecraft/oak.json` on 1.20.1. On 1.21.1
`recipe/minecraft/oak.json` uses the separate loot table
`botanytrees:tree_drops/minecraft/oak`. Neither release adds a screen.

The fixture clicks dirt and an oak sapling into the two input slots and
advances only the growth clock. The pot has to generate actual logs in
the first output cell. Both clients Shift-click the logs and compare
the amount in player storage with the original stack, including the
server result. Dirt and sapling remain planted. Each additional drop
must remain in its original cell with identical components and count.

| Target | Botany Trees file | Original | Desktop | Checks / frames |
| --- | ---: | --- | --- | ---: |
| 1.20.1 Fabric | 7612411 | [52049036439](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049036439) | [52049033186](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049033186) | 101 / 14 |
| 1.20.1 Forge | 7612410 | [52049023053](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049023053) | [52049019927](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049019927) | 136 / 22 |
| 1.21.1 Fabric | 8188484 | [52049042989](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049042989) | [52049039642](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049039642) | 101 / 14 |
| 1.21.1 NeoForge | 8188485 | [52049029972](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049029972) | [52049026507](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049026507) | 317 / 57 |

All eight launches ran on `e2acc9c3d`. The 1.20.1 comparisons retain
the green recipe button beside the planted sapling. The Forge desktop
also shows a stick and a bonus sapling beside the logs. Both 1.21.1
ports retain the gray tool guide and the three rows of four outputs.
The inventory is separate on the desktop. The comparison exercises
one tree recipe and a single harvest, without shears, upgrades or
an external collection network.

### ATM10 addon

[Botany Pots – Mystical Agriculture Compat 21.1.12](https://www.curseforge.com/minecraft/mc-mods/botany-pots-mystical-agriculture-compat/files/8177218) adds a crop codec, soil tiers, tags and recipes. It provides no separate menu or screen. The ATM10 `host-inferium` case opens a basic terracotta pot through normal use, places Inferium Farmland and Inferium Seeds, checks that the server’s `MysticalCrop` and the client’s decoded `BasicCrop` resolve the same `botanypots:mysticalagriculture/crop/inferium_seeds` recipe with matching, positive growth ticks, hovers the planted seed, then Shift-clicks the seed out and checks the farmland remains.

The ATM10 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914558589) displayed a Tier 1 crop, a 52-second growth time and a Mystical Agriculture tooltip line. The [desktop pilot](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914563137) matched the recipe and tooltip but picked up the seed instead of quick-moving it. In the full pack the synthetic Shift modifier did not reach the input handler. The revised fixture uses the hosted runner’s physical Shift key for the click. The [1.21.1 standalone desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917970518) and [1.20.1 Fabric desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916376351) cover physical quick transfer in ordinary pots. The [ATM10 desktop rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917953803) passed 408 checks with 64 captures. Compare `host-inferium-preview` in the two pack runs. Both show the same Tier 1, Mystical Agriculture and 00:52 lines. The desktop also verifies the live API definition, server recipe, seed retrieval, retained farmland and session closure.

## ATM10 Infuser recipes in JEI

The stock ATM10 client [52384889277](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52384889277) and the first delivery check [52384877632](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52384877632) logged the same JEI exception. Undergarden 0.9.7 file 9627936 registers both item infusions and conversions under one category. The category draws both through `InfusingRecipe`, but passed only `InfuserConversionRecipe.class` to `RecipeType.create`. JEI 19.76.1.484 rejected the entire list at the first `ItemInfusingRecipe`. Neither opening the machine nor searching the vanilla recipe book exercises this registration.

On 1.21.1 NeoForge the [client mixin](../versions/1.21.1/neoforge/src/main/java/com/salts_inventory_update/compat/undergarden/mixin/InfusingCategoryMixin.java) supplies the existing common interface to the category when both JEI and that Undergarden release are installed. JEI still validates the recipes. The publisher owns the drawing, fuel tags, output components and server recipe logic.

At `4e7adf8ce`, [52393511803](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52393511803) and the profiled [52393529172](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52393529172) each passed 818 checks with 134 captures. The Uses view for a gronglet shows conversions with the two alternative fuel positions, arrows, time and experience. The iron chestplate Uses view shows the item infusion with the cycling armor input, right fuel and infused result. The controls and scroll area stay clear of the separate inventory. Check `pack-infuser-conversion` and `pack-infuser-armor` in the desktop archive. In [52396484622](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52396484622) these are additional SIU frames because stock JEI rejected the category. The publisher's rendering code is unchanged.

The independent Undergarden profile without JEI passed 317 checks and 57 captures in [52393516908](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52393516908). The JEI profile without Undergarden passed 162 and 23 in [52393523938](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52393523938).

The [pack build](installation.md) at `b1b88791b` passed 819 checks with 134 captures in [52400573935](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52400573935). Both Infuser Uses views and their exits completed. The startup and reload log check reported no rejection of the Undergarden JEI plugin.
