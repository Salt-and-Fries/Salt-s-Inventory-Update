# FramedBlocks

The [ordinary profile](../../qa/atm/framing.py) exercises placed storage, the Framing Saw and the Powered Framing Saw. The [menu binding](../framed/src/main/java/com/salts_inventory_update/compat/nativewindows/FramedMenus.java) keeps machine inputs and results out of automatic storage operations. The saw uses the publisher’s own selection, costs, working slots, recipe and target controls.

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

The 9.x ordinary grid has a scrollbar and no search field. The newer saw keeps its search bar above the recipe grid. The disabled recipes stay red until the material requirement is met. On the powered saw the target ghost, charge bar, output count and status line remain above the separate player window. Both clients show the publisher’s red recipe status after the input has been consumed, even while two slabs are ready for pickup. Normal and secret storage retain their individual names. The two NeoForge builds also expose double storage.

The [AE2 profile](../../qa/atm/framingae.py) is separate. It checks initial button visibility and entering and leaving pattern mode. These ordinary cuts do not cover encoding a pattern. The shared energy helper also ran through [the Forge meter](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092740815) and [the 26.1.2 meter](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092744351).
