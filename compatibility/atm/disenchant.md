# Dis-Enchanting Table

This mod and Draconic Evolution's Disenchanter have separate menus. The [fixture](../../qa/atm/disenchant.py) uses Dis-Enchanting Table 5.0.2 for 1.20.1 and 1.21.1 and 6.0.2 for 26.1.2 and 26.3. File and loader pins are in [disenchant.json](../../qa/atm/disenchant.json).

## Ownership and layout

* On 5.x the server's automatic disenchanting setting selects between the manual `disenchanting_menu` and the block's `disenchanting_table`. Both have 39 menu slots. A config switch between two normal openings exercises both implementations.
* On 6.x the block has a single menu. The button's empty payload is only valid for a visible, authenticated DisEnchantingMenu whose original tile is still present at the same position, in reach and in the current level. The server's automatic-mode setting must permit it. The block owns the change, including its refusal when automatic output is pending.
* The [native template](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/DisenchantWindow.java) keeps the upper 176 × 83 pixels, preserving the book art, XP text, mode control where applicable, original two input wells and the result. It removes the original lower inventory. The [menu adapter](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/DisenchantMenus.java) keeps native transfer rules in both directions and exposes no sortable storage.

## Original and manual interaction evidence

| Target | Original | Desktop | Paired review |
|---|---|---|---|
| 1.21.1 NeoForge | [ddd4e7df](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51343950743) | [a274058c](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51345163111) | [9d866caa](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51346268433) |
| 26.1.2 NeoForge | [26b81f49](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51346461753) | [26b81f49](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51346454624) | See `det-manual`, `det-mode-AUTO` and `det-mode-MANUAL` |
| 1.21.1 Fabric | [b295b146](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51350932097) | [34087d9d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51349546951) | Individual captures |
| 26.1.2 Fabric | [b295b146](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51350939081) | [34087d9d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51349560953) | Individual captures |
| 1.20.1 Forge | [334dd1f1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51379339377) | [f2386fbe](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51378661507) | Individual captures |
| 1.20.1 Fabric | [ca11f1a8](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51379173919) | [d9d9e573](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51377307397) | Individual captures |
| 26.3 NeoForge | [334dd1f1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51379346007) | [f2386fbe](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51378669503) | Individual captures |
| 26.3 Fabric | [f2386fbe](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51378676112) | [f2386fbe](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51378653747) | Individual captures |

On 1.20.1 both desktop reports contain 47 passing stages and assertions and seven frames. Both 26.3 reports contain 43 passing stages and assertions and eight frames. All four confirm manual output conservation, with zero failures. These runs establish automatic menu access on 5.x or a successful mode switch on 6.x. They cover XP and transfer for manual processing only.

Open the placed table. On 6.x switch to automatic and back, checking server and client state. Supply an enchanted diamond pickaxe and one plain book with 30 levels. Confirm an enchanted book preview. Fill every inventory slot, then Shift-click the result. The pick must still be enchanted, the book must remain in place and the XP total must be unchanged. Free one cell and repeat. The inventory now contains 35 full stone stacks and exactly one enchanted book. The pick remains without its enchantment, both the book input and the output are empty, XP decreases, and the cursor remains empty. Return the pick and close. These checks use an integrated server. They do not time an entire automatic cycle or establish dedicated-server behavior.

The earlier [26.1.2 fixture](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51345171732) wrote 32 dirt into the block via a generic storage seeder. The real input click swapped that dirt for the pick. Both launchers now leave the table empty, and the desktop probe checks all three wells before use.

## Full automatic cycles

The follow-up fixture now waits for a complete tile cycle with an enchanted pickaxe and a book. It checks the XP charge before collecting, Shift-clicks the enchanted book and verifies server-side conservation with no second XP charge. On 6.x it also clicks the mode button with output pending and checks that the original mode and result survive. After collection, the same button works again. Each run retains the manual extraction and full-inventory refusal checks.

| Target | Packaged desktop | Passing steps and assertions | Frames |
| --- | --- | ---: | ---: |
| 1.20.1 Forge | [875bdb040](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871833266) | 61 | 9 |
| 1.20.1 Fabric | [875bdb040](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871840244) | 61 | 9 |
| 1.21.1 NeoForge | [7211637bc](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870584497) | 61 | 9 |
| 1.21.1 Fabric | [875bdb040](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871844090) | 61 | 9 |
| 26.1.2 NeoForge | [7211637bc](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870587929) | 59 | 10 |
| 26.1.2 Fabric | [875bdb040](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871847406) | 59 | 10 |
| 26.3 NeoForge | [875bdb040](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871836739) | 59 | 10 |
| 26.3 Fabric | [875bdb040](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871851063) | 59 | 10 |

In the 1.20.1 Fabric `det-auto` pair, the book, two ghost books, rune circle and purple lower edge stay above the detached inventory. Compare the 26.3 NeoForge original `det-manual` to the desktop `det-cycle-ready`. The purple automatic symbol replaces the red X to the right of the book, with the enchanted result and green 25-point cost fully visible.

All eight reports have zero failures. [An intervening QA revision](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871371855) failed to import the new furniture profile before a game could start. The reruns above include the missing module. The integrated-server scope still applies.

## 26.2 availability

No 26.2 release was listed in the audit. The 26.3 Fabric artifact's broad metadata suggested a possible port, but [an original-only 26.2 launch](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51343963682) failed at the table renderer with `NoSuchMethodError` for `PoseStack.rotateDegrees(Axis, float)`. The NeoForge artifact requires NeoForge 26.3.0.99 or newer. Do not install these builds on 26.2.
