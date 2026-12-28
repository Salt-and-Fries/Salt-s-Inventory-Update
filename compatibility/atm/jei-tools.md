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
