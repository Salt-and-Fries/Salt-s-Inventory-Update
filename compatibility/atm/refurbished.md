# MrCrayfish’s Furniture Mod Refurbished

## Files and loaders

[Combined hosted profiles](../../qa/atm/refurbished.py) stage project 897116 with Framework 549225. The 1.21.1 and 26.1.2 NeoForge profiles use [the pack locks](../../qa/atm/categories.py) for ATM10 8.8 and ATM11 1.0.0. The [other eight pairs](../../qa/atm/refurbished.json) pin the file, release, size and digest per loader. The [publisher’s file list](https://www.curseforge.com/minecraft/mc-mods/refurbished-furniture/files/all?page=1&pageSize=20) reaches 26.2 for both loaders. There is no 26.3 target for these releases.

## What remains native

* [Creative filters](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/FurnitureFilters.java) use the mod’s category definitions and item groups. An original Fabric session needs the Fabric page arrow before the tab can be selected. In the 26.2 Fabric frames, the four icons and arrow spacing match the native strip. The selected chair joins the upper left of the grid and General’s two-line tooltip remains readable. The desktop checks single and combined categories, scrolling over items and the filter strip, page changes, no selection, search, picking an item, tab return and resource reload.
* [Furniture storage](../../functional-tests/src/main/java/org/siu/fixture/FurnitureFixture.java) uses the same chest menus as the original. The mailbox, drawer, kitchen drawer and cooler each have nine slots. The crate, fridge, cabinet and kitchen cabinet each have 27. The combined run opens each block, checks the parcel or sample stack on pickup and return, and follows the block opener count through close. The latest fixture clears the previous generator before removing it. Seven dropped coal had reached the hotbar before [a native parcel transfer](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897045652).
* The door mat and powered computer have zero slots. The mailbox name prompt is a text editor. All three keep their original screens. [WorkshopFixture](../../functional-tests/src/main/java/org/siu/fixture/WorkshopFixture.java) draws eight marks, clicks Save and checks that the world block contains those pixels and has ended editing. It opens Smart Home after boot, checks the program on the server and closes it through the native title button.
* [FurnitureHud](../../functional-tests/src/main/java/org/siu/fixture/FurnitureHud.java) aims at a cutting board, places dried kelp, connects a generator to a microwave with a wrench and attacks the highlighted wire. The checks follow both endpoints and the retained ingredient. The world HUDs use the original player inventory with no SIU session.

## Desktop actions

[WorkshopWindow](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/WorkshopWindow.java) retains the powered workbench’s materials, recipes, result and switches. [WorkshopActions](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/WorkshopActions.java) addresses the open session when processing the neighbour toggle, supply counts, parcel and response. In the Fabric 1.21.1 comparison the blue address list keeps its full native height on the left, the six parcel slots stay next to the letter, and Send remains outside the right edge. The original character counter fits below the envelope. The Fabric 26.2 pair keeps the four-plank Oak Chair tooltip, category buttons and result in the same relative positions, with one SIU title and the player slots detached. The test crafts a chair, addresses a message to the actual named mailbox and collects the package there. Unpacking must account for exactly seven emeralds in inventory or on the ground.

[ApplianceWindow](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/ApplianceWindow.java) keeps native slot art and status indicators, moving the power slider clear of title buttons. Freezer, microwave and stove have recipe books on Forge and NeoForge. The Fabric variants extend the bare appliance screen. The Fabric profiles assert those classes and the absence of a recipe widget. The other loaders open and close the books. The switches are checked on the server in both directions, including the generator and recycle bin.

On Forge 1.20.1 the block creates a plain recycling bin, while loading saved data creates a Forge capability subclass. Requiring exact class equality blocked experience withdrawal after reload. [FurnitureAppliance](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/FurnitureAppliance.java) now accepts the inherited bin while retaining the menu, session, visibility and player checks. [ApplianceFixture](../../functional-tests/src/main/java/org/siu/fixture/ApplianceFixture.java) saves and reloads a charged bin with the registered factory and checks its subclass and count before the withdrawal action.

## Hosted runs

Cells link to the tested commit in the corresponding run. Counts include setup steps, assertions and captures. Blank cells have no combined evidence recorded here.

| Minecraft | Loader | File | Furniture | Framework | Original | Desktop | Passing | Frames |
| --- | --- | ---: | --- | --- | --- | --- | ---: | ---: |
| 1.20.1 | Fabric | 7110920 | 1.0.20 | 0.8.0 |  |  |  |  |
| 1.20.1 | Forge | 7110922 | 1.0.20 | 0.8.0 | [defd6b8e6](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51896131098) | [defd6b8e6](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51896127587) | 219 | 32 |
| 1.21.1 | Fabric | 7473562 | 1.0.22 | 0.13.11 | [949397591](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897059943) | [949397591](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897056373) | 347 | 37 |
| 1.21.1 | NeoForge | 7473565 | 1.0.22 | 0.13.11 |  |  |  |  |
| 1.21.11 | Fabric | 7579266 | 1.0.23 | 0.13.11 |  |  |  |  |
| 1.21.11 | NeoForge | 7579270 | 1.0.23 | 0.13.11 |  |  |  |  |
| 26.1.2 | Fabric | 7943174 | 1.0.23 | 0.13.23 |  |  |  |  |
| 26.1.2 | NeoForge | 7943178 | 1.0.23 | 0.13.23 |  |  |  |  |
| 26.2 | Fabric | 8403606 | 1.0.25 | 0.13.26 | [949397591](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897052802) | [af861e320](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897798648) | 347 | 37 |
| 26.2 | NeoForge | 8403607 | 1.0.25 | 0.13.26 |  |  |  |  |

The `defd6b8e6` pilots precede the saved-bin and storage checks. `949397591` and `af861e320` include the eight storage routes. These precede the HUD, mat painting and Smart Home controls. Separate pack-version checks cover [ATM10 filters](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51220830236), [appliances](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51228273469) and [workshop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51233951858), plus [ATM11 filters](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51220846145), [appliances](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51228278915) and [workshop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51233946540). These are isolated client and integrated-server sessions. Multiple simultaneous players, the other computer programs and the entire furniture catalog still need separate coverage.
