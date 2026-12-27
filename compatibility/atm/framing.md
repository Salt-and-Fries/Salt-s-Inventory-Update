# FramedBlocks

The [ordinary profile](../../qa/atm/framing.py) exercises placed storage, the Framing Saw and the Powered Framing Saw. The [menu binding](../framed/src/main/java/com/salts_inventory_update/compat/nativewindows/FramedMenus.java) keeps machine inputs and results out of automatic storage operations. The saw uses the publisherâ€™s own selection, costs, working slots, recipe and target controls.

## Ordinary and powered cuts

The [paired cut probe](../../functional-tests/src/main/java/org/siu/fixture/FramingCut.java) checks real slot actions, including intermediate state on both client and server.

* Select recipe 1, then recipe 0. Try placing two framed slabs into the result and require both to remain on the cursor. Right-click one into the input. Its 3,072 material units cannot make a cube. Add the second slab for 6,144 units, then Shift-click the result. Exactly one cube reaches the player.
* In the powered saw, set the target with a carried slab, return the slab, clear the target with an empty cursor and set it again. Feed one cube. The player keeps the original sample and collects two slabs by Shift-click. The three extra input slots must stay empty throughout.
* The server logs record the actual energy supply. Forge begins empty and accepts 5,000 through the energy capability. Simulation and insertion must agree and the completed cut must spend energy. The two NeoForge development runtimes start at 5,000 because FramedBlocks refills the saw every tick there. These two runs prove target selection and cutting. A net energy decrease in packaged NeoForge remains unmeasured.

## GitHub Actions evidence

The game runs use `3c9f8d86a`. The reviews pair captures from each listed client.

| Target and release | Original | Desktop (checks / frames) | Paired review |
| --- | --- | --- | --- |
| 1.20.1 Forge 9.4.3 | [52092715841](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092715841) | [52092712175](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092712175) (103 / 13) | [52093911590](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52093911590) |
| 1.21.1 NeoForge 10.6.3 | [52092701586](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092701586) | [52092697705](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092697705) (112 / 14) | [52093367501](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52093367501) |
| 26.1.2 NeoForge 11.4.1 | [52092729786](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092729786) | [52092726503](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092726503) (112 / 14) | [52093915100](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52093915100) |

The 9.x ordinary grid has a scrollbar and no search field. The newer saw keeps its search bar above the recipe grid. The disabled recipes stay red until the material requirement is met. On the powered saw the target ghost, charge bar, output count and status line remain above the separate player window. Both clients show the publisherâ€™s red recipe status after the input has been consumed, even while two slabs are ready for pickup. Normal and secret storage retain their individual names. The two NeoForge builds also expose double storage.

The shared energy helper also ran through [the Forge meter](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092740815) and [the 26.1.2 meter](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092744351).

## AE2 pattern encoder

Adding AE2 changes the class behind the same saw menu ID and appends two pattern slots to the ordinary 41 slots. The [AE2 profile](../../qa/atm/framingae.py) checks both left mode tabs, starting with a hidden arrow in crafting mode. The encoder arrow appears in pattern mode and disappears when returning to crafting. The [pattern probe](../../functional-tests/src/main/java/org/siu/fixture/FramingPattern.java) scrolls the recipe list, types `framed cube` and requires exactly one matching recipe. It clicks two carried slabs onto the local input ghost and returns them, then tries the arrow without a blank. No pattern is made. Loading one blank and pressing again yields one encoded pattern. The component must specify two slabs, no additives and one cube both before and after Shift-click withdrawal. The real input and output wells stay empty and both sample slabs stay with the player.

At `cab4b0654`, 1.21.1 original [52095112724](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095112724) and desktop [52095109554](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095109554) completed the sequence. The 26.1.2 desktop [52095115801](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095115801) passed as well. Each desktop captured ten frames and passed 65 checks. Both versions retain the named search, slab count, selected recipe, pattern wells, arrow and active lower tab. The playerâ€™s two slabs remain visible in the separate SIU inventory. The first 26.1.2 reference [52095119249](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095119249) stopped on a NeoForge metadata HTTP 502 before compilation. The retry [52095929741](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095929741) completed on `754d789fe`. The paired reviews passed on 1.21.1 ([52095933333](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095933333)) and 26.1.2 ([52096457965](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096457965)).
