# Neo Vitae

## Scope

All three NeoForge routes use Neo Vitae 1.1.60 and the [pinned libraries](../../qa/atm/vitae.py). The 17 routes include 12 placed blocks and five held items. The alternator, dungeon seal, experience tome, ritual diviner, ritual ledger and training bracelet keep their native selector screens. The Sigil of Holding retains its item lock. The machines and routing nodes keep their own artwork, gauges and controls inside the SIU frame. The operator's inventory sits outside the working panel. Only the Spirit Cache exposes general storage.

The original and desktop views show the same input grid, direction buttons and power state, the same ring around the Hellfire Forge slots, and the master node's separate item, fluid and energy rates. The original selector windows retain JEI's own sidebar. The hosted Sanguine Crafter has room for SIU's recipe browser on the right and the detached inventory below.

## Three failures with JEI

1. The crafter accepted a dragged item but offered no recipe transfer on `6278559e1` ([52095494571](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095494571), [52095502065](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095502065)). [VitaeCrafterMixin](../neovitae/src/main/java/com/salts_inventory_update/compat/neovitae/mixin/VitaeCrafterMixin.java) now supplies the publisher's own `SanguineCrafterTransferHandler`. [VitaeWindows](../neovitae/src/main/java/com/salts_inventory_update/compat/neovitae/VitaeWindows.java) attaches the menu to its live host on open and releases that reference on close.
2. The node treated every location as a button, blocking JEI drops on `57aac34f2` ([52096646467](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096646467), [52096649933](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096649933)). [VitaeRoutingMixin](../neovitae/src/main/java/com/salts_inventory_update/compat/neovitae/mixin/VitaeRoutingMixin.java) returns only the active virtual cell under the pointer. The component picker hides the underlying cells until it closes.
3. The publisher checks its last hovered slot before dispatching a button click. Switching to Fluids directly from a sampled cell on the same frame could instead copy a water bucket into an item filter ([52098310731](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52098310731), [52098313964](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52098313964)). Moving off the grid now clears that stale hover before the click. The check explicitly requires the Fluids tab, then verifies a real water sample and its removal on the server.

## Hosted evidence

| NeoForge | Original | Desktop | Comparison |
| --- | --- | --- | --- |
| 1.21.1 | [52095498062](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095498062) | [52099419871](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099419871) | [52100398611](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52100398611) |
| 26.1.2 | [52095505785](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095505785) | [52099423201](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52099423201) | [52100402406](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52100402406) |
| 26.3 | [52100264742](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52100264742) | [52100261023](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52100261023) | [52101077906](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52101077906) |

The first two originals ran on `6278559e1` and the corrected desktops on `a65bca0df`. Both 26.3 clients used `fd681a625`. Each original captured 18 frames including reload. The corresponding SIU run passed 258 checks and recorded 32 frames. The paired sheets compare the shared layouts. The extra JEI interaction frames are desktop evidence.

* Click the recipe browser's move button for a block of emerald with zero emeralds available. The publisher switches to crafting mode and sets all nine template cells, with no material withdrawal. The server sees the template. The capture still shows the incomplete structure warning. This does not exercise a powered multiblock.
* Drag a crafting table into the crafter and an input node. Cancel the drag, then apply it. Confirm the server sees a sample, no real crafting table enters the inventory, and an ordinary browser click still opens recipes. Clear the sample and verify the original three items remain. The component picker accepts the any-item selection, then Escape returns to the node.
* Drag the fluid ingredient for water from the JEI fluid tab. Check cancellation, the publisher's one-unit water sample on both sides, an intact bucket in inventory, and right-click removal. The 26.x publisher draws the still sprite without a fluid tint in `RenderHelper.renderGuiFluid`. The water sample therefore looks pale gray when hovered. The native tooltip identifies it as Water and the server confirms the actual fluid.
