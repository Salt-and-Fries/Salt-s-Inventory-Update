# Patchouli

## Optional survival inventory button

The original guide replaces vanilla's recipe-book button when `inventoryButtonBook` identifies a loaded book. SIU puts that same 20 × 20 widget above the inventory so that the crafting window keeps its own recipe controls. [PatchouliButton](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/PatchouliButton.java) reads the active configuration, reserves space clear of the title row and trash tab, and drops its widget when the inventory is hidden, the player is in creative or spectator mode, or the configured book is unavailable. The book icon and animated unread badge remain Patchouli's. The desktop adds an item tooltip and rejects an opening click when the player is carrying a stack.

The [isolated profiles](../../qa/atm/patchouli.py) provide an external **Workshop Notes** guide and select Shift lookup. The original runs open it from vanilla inventory. The SIU runs try a carried crafting table first, return the table to its slot, then use the button with an empty cursor. Next they hover the table and hold Shift for the **Workbenches** entry. Both closing paths preserve the inventory window. The last server check verifies the table, guide and cursor.

| Target | Original | Desktop |
|---|---|---|
| 1.20.1 Forge | [760bf6e85](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945267773) | [ac26c102f](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901353112) |
| 1.20.1 Fabric | [ac26c102f](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901368352) | [ac26c102f](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901357034) |
| 1.21.1 NeoForge | [605a1da41](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946125367) | [605a1da41](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946121843) |
| 1.21.1 Fabric | [760bf6e85](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945271264) | [ac26c102f](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901360577) |
| 26.1.2 NeoForge | [605a1da41](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946132711) | [605a1da41](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946129121) |
| 26.1.2 Fabric | [760bf6e85](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945274829) | [ac26c102f](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901364434) |

The [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946869305) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946872846) NeoForge comparisons cover the book, badge and hover states. Both preserve the category icons, parchment and progress bar. The 1.21.1 icon has a square button frame, while 26.1.2 leaves the guide unframed in both clients. The older Forge and Fabric hover frames show the highlighted icon with its unread mark just below vanilla crafting. SIU preserves that presentation above the inventory and shows **Workshop Notes** and **1st Edition** alongside it. The title bar and first row remain clear. The 1.20.1 Fabric entry view retains the native page spread and back control. The original runs have four frames each. The `ac26c102f` and `605a1da41` desktops passed 35 steps and checks with seven frames each.

## LaserIO 101 in the packs

Neither pack sets an inventory guide or changes the default Control lookup. Leave both settings untouched. The [ATM10 lock](../../qa/atm/pack10.json) carries LaserIO 1.9.11 with Patchouli 1.21.1-93. The [ATM11 lock](../../qa/atm/pack11.json) carries LaserIO 1.10.2 with Patchouli 26.1-94. Both LaserIO releases include `laserio:laseriobook` and a Laser Node entry with the `laserio:laser_node` crafting recipe.

The [pack fixture](../../functional-tests/src/main/java/org/siu/fixture/PatchouliFixture.java) gets the guide stack from the publisher's API. It opens the held book, checks its ID, then hovers the node with the physical Control key on the hosted display. It checks the book and entry IDs, inventory contents, cursor and absence of an unconfigured guide button. Full-pack evidence is tracked separately from the isolated guide configuration.

## Full-pack LaserIO guide

At `993d87127`, the [ATM11 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949914455) passed 476 stages and checks with 70 captures. Hovering the Laser Node shows LaserIO and the **Ctrl** hint beside the first inventory cell, clear of the Guidebook button below. Holding Ctrl opens the **Laser Node** recipe. The [original ATM11 client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949918159) recorded this entry before failing later during Theurgy Creative tab population. The two entry views show the same nine recipe cells, node result, crafting-table icon, bookmark and page controls. The desktop checks also confirmed the entry ID, return from the book, reopening and item conservation on the server.

ATM10's [desktop client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949908012) at `993d87127` passed 688 checks and stages with 112 frames. The [original client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51951565204) at `8f0818ebe` recorded the comparison, then failed validation because the observer treated guidebook pages as machine editors. Both **Laser Node** pages retain the four iron corners, glass panes, empty right-hand page with the cube illustration, bookmark and bottom navigation. The earlier filter confirmation on SIU remains below the book.

## Croptopia's own guide

The [publisher-book profile](../../qa/atm/cropguide.py) starts with a single Croptopia guide in the main hand and Almond Brittle in the first storage cell. It uses the guide from the world, checks the book ID, closes it and opens the inventory without a configured guide button. Holding Control over the sweet must reach `croptopia:desserts/almond_brittle`. The desktop checks the same window returns on close, then verifies both items and the empty cursor on the server. All six packaged runs below passed 26 steps and checks with five captures apiece.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52254157594](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52254157594) | [52254152327](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52254152327) | [52255641834](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52255641834) |
| 1.21.1 | NeoForge | [52254146658](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52254146658) | [52254141492](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52254141492) | [52255094837](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52255094837) |
| 26.1.2 | NeoForge | [52254136293](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52254136293) | [52254130878](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52254130878) | [52255099861](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52255099861) |
| 1.20.1 | Fabric | [52255110010](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52255110010) (timeout) | [52255104776](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52255104776) | Partial original |
| 1.21.1 | Fabric | [52255121334](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52255121334) (timeout) | [52255114961](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52255114961) | Partial original |
| 26.1.2 | Fabric | [52254167248](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52254167248) (timeout) | [52255625148](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52255625148) | Partial original |


The paired NeoForge 26.1.2 images show the same blue book, category icons, crafting cells, two-piece output and back arrow. The lookup hint sits to the left of the SIU inventory, aligned with the first storage cell and clear of the title bar. The three Fabric original clients reached the book and inventory, then timed out waiting for the entry. Their incomplete captures cannot demonstrate native Control lookup parity. On Fabric 1.20.1 and 1.21.1 Patchouli hooks the item-stack tooltip overload. The ordinary inventory showed the food name without a lookup hint. The desktop's item tooltip reached the entry on both releases.

Fabric 26.1.2 also lacked synchronized recipes. The original and the [first desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52254162363) reported missing crafting recipes. Patchouli 26.1-94 listens for Fabric recipe synchronization without requesting the five serializers used by this book. [Compatibility](../versions/26.1.2/fabric/src/main/java/com/salts_inventory_update/compat/SaltsInventoryCompatibilityFabric.java) now requests shaped and shapeless crafting, smelting, smoking and campfire cooking when both mods are present. These cover the book's 356 English recipe pages. Synchronization is by serializer, so other recipes using the same types are included. Installing Compatibility on both sides lets the server supply its actual recipes. The integrated-server check at `8c6dca729` shows the complete Almond Brittle page and no missing Patchouli recipe warnings. This does not establish behavior against an unmodified remote server.

The isolated configured button still passed on Fabric 26.1.2 without Croptopia in [52255630507](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52255630507). The separate 1.21.1 Living Things Lexicon regression passed in [52255127383](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52255127383).

## Craftable guide without a reader

Croptopia 4.3.2 on both 26.2 loaders and Fabric 26.3, and 4.3.3 on NeoForge 26.3, include the guide item and its crafting recipe. The published `GuideBookItem.use` has no book-opening implementation in these files. Without Patchouli the player previously got no explanation. [CropGuide](../croptopia/src/main/java/com/salts_inventory_update/compat/nativewindows/CropGuide.java) supplies a single gray tooltip line through the loader's regular client item-tooltip event when Croptopia is present and Patchouli absent. It does not replace right click or change the recipe, inventory or server response. This notice doesn't imply there is a matching Patchouli release or that installing a different book would fix these upstream files.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 26.2 | NeoForge | [52257326758](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52257326758) | [52258099362](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52258099362) | [52258783854](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52258783854) |
| 26.3 | NeoForge | [52257336424](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52257336424) | [52258103567](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52258103567) | [52258832358](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52258832358) |
| 26.2 | Fabric | [52257346144](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52257346144) | [52258109097](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52258109097) | [52258837296](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52258837296) |
| 26.3 | Fabric | [52257355729](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52257355729) | [52258114249](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52258114249) | [52258789418](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52258789418) |


Each desktop passed 18 checks and stages with three captures. The original tooltip shows the item name alone. The desktop adds **Guide unavailable without Patchouli** on the next line, visible beside the hovered hotbar cell. The profile tries the item, checks the tooltip count on the guide and its absence on the food, and verifies both stacks and the cursor against the integrated server. No Patchouli classes are resolved for this route.
