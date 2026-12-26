# Inventory Tweaks ReFoxed

## Supported controls

The [release fixture](../../qa/atm/refoxed.py) stages 1.2.2 on Forge 1.20.1 and 1.4.0 on NeoForge 1.21.1 and 26.1.2. ATM10 supplies 1.21.1 and its original `invtweaks-client.toml`. The 26.1.2 port is a separate optional installation. ATM11 supplies [Inventory Essentials](inventory-essentials.md).

The [desktop attachment](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/RefoxedButton.java) keeps the 14×16 buttons, hover artwork and translated tooltips. Its right edge follows the window and clears adjacent controls. The [original and moved desktop inventory frames](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885947037) on `f0f7c8a52` show the same white sort glyph beside the first row. Hover turns the glyph green and shows the full player tooltip. ATM10 enables buttons for the player and sorting for both sides. Its chest has two quick-stack arrows. The external sort remains available through the configured shortcut and middle mouse. The deposit tooltip places the Shift-click instruction on a second line.

| Action | Owner and restrictions |
| --- | --- |
| Player sort | The player button and backslash use [ReFoxed categories, rules and ordering](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/RefoxedSort.java). Leased source slots and locked hotbar cells stay in place. |
| Storage sort | Grave accent uses the active external menu. Middle mouse targets the hovered side. The server validates the submitted ranks against that menu's current size. |
| Quick stack | The up arrow deposits and the down arrow withdraws. Normal click limits the operation to existing types. Shift-click includes unmatched items. Both actions use server permissions and locks. |
| Throw matching stacks | On 1.4.0, Control + Shift + the configured drop key operates on the hovered side with an empty cursor. The ReFoxed configuration can disable it. The mod delegates to Inventory Essentials when both are present. |

The publisher's `ThrowAll.execute` sends a throw for the selected slot followed by matching slots from `QuickStack.playerSlots` or `Sorting.externalSlots`. Those helpers use `player.containerMenu`. SIU keeps the real player menu there even with another window open. The [desktop resolver](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/RefoxedStorage.java) therefore sends just the hovered ID over the authenticated storage channel. [Core](../../versions/native-shared/src/main/java/com/salts_inventory_update/server/StorageActions.java) selects the inventory **or** storage side, snapshots exact item components and counts, and rechecks identity, permission and locks before each throw. It drops the anchor first. This operation is separate from Inventory Essentials' outside-cursor drop, which accepts a held stack and can include both sides.

## Hosted evidence

Counts are successful stages and assertions, followed by captured frames.

| Environment | Run | Checks | Frames | Scope |
| --- | --- | ---: | ---: | --- |
| Forge 1.20.1 | [f994f6389](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887466555) | 60 | 8 | Legacy sort buttons, both hotkeys, middle mouse, source lease, malformed request and creative exclusion |
| NeoForge 1.21.1 | [f994f6389](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887470499) | 86 | 9 | ATM10 settings, all four quick-stack directions and modes, stale request, matching drops |
| NeoForge 26.1.2 | [f994f6389](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887474340) | 86 | 9 | Default controls, quick stack, stale request and matching drops |
| NeoForge 1.21.1 with Inventory Essentials and Balm | [f994f6389](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887478453) | 99 | 9 | ReFoxed relinquished its shortcut. The rebinding in Kuma triggered the Essentials bulk drop and the server verified the result. |

The two modern runs submitted a stale menu state with a valid occupied anchor and waited for resynchronization. Both stacks remained. Each valid gesture then dropped eight stone as world items. The integrated server checked the opposite inventory, a named stack of the same item, a leased source, the locked hotbar, dirt, gravel and cursor. The [CC printer checks](cc.md#printer-paper-tray) separately verify sorting and transfer in a mixed menu while leaving ink and printed work in place.

## Crafting tables and crafters

The [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888337890) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51888341146) runs on `370b59e09` each passed 112 checks with 13 frames. The two 3×3 layouts show three and five stone side by side with a pressure plate preview. Pressing the drop shortcut on the title and the external sort key on a grid input preserved the recipe. The drop shortcut on a real input removed exactly eight stone, cleared the preview and left the first crafter cell disabled. Both locked player slots kept their original counts.

## Explicit overrides and protected drops

The [1.21.1 pack configuration](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51889458322) passed 118 checks with 13 frames on `5eef25ade`. The [26.1.2 custom configuration](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51889455233) passed 140 with 17 frames. Both verified a held cursor and a locked anchor before the valid gesture. Selecting the locked source left both otherwise eligible matching stacks in place.

The custom file uses a hopper **screen** override to enable its controls and order the selected cells as `3-3,1-2`. The earlier `3,1-2` shorthand works on 1.4.0. On [Forge 1.2.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51889451957) the publisher’s range parser threw while loading this shorthand and discarded both rules. Use both endpoints even when they match. Only the two selected dirt stacks merged. The server reported eight in slot 3 and unchanged stacks of two and six on the outer edges. An empty range for the dispenser **menu** disabled controls, shortcuts and transfers. Its four stacks stayed separate. The pre-fix hopper frame showed the bottom arrow hanging below the one-row window. The attachment now moves the controls up and closes their vertical gaps when needed. The original 14×16 hit areas remain intact.

[Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51890797395) passed 84 checks with 12 captures and [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51890800889) passed 142 with 17 on `4c199a674`. The hosted hopper frames show the expected two, eight and six items. Forge has a single sort tab and NeoForge keeps all three controls within the window height. Hit tests verified that each button targets its own action and covers no item slot. See [Iron Furnaces](furnaces.md#mixed-factory-actions) for a factory whose eligible cells change with its augment.

## Boundaries

Original 1.4.0 `ClientEvents.onScreenEventInit` excludes crafting containers when counting eligible cells for sorting. Both vanilla 3×3 grids therefore have no external sort controls. The throw action checks pickup permission and excludes the preview and disabled cells. The crafting table has its result at ID 0 and the crafter at ID 45. A machine that can accept one action stays outside generic storage unless its own binding explicitly declares storage slots.

These runs use an integrated server. Dedicated-server packet latency, arbitrary third-party slot wrappers, custom translations and every combination of configured key conflicts remain outside their scope.
