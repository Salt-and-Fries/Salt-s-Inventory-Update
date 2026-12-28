# Creative search with All The Tweaks and XyCraft Core

## When typing should work

Inspect the first three captures in each profile. Select Search, type
a value before clicking the field, then focus the field and enter the
query. When a publisher explicitly disables auto-focus the first text
must have no effect. While the field owns input, the final E in
`crafting table` must reach the query without toggling inventory.
On the manual-focus profiles the observer sends real E press, text
and release events. Secondary click behaves differently in the two
packs.

| Release | Actual input contract | Original | SIU |
|---|---|---|---|
| Forge 1.20.1 | All The Tweaks 9384274 and XyCraft Core 4788862 do not replace Search focus. Selecting Search and immediately typing finds the ATM Star results. | [51245137952](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51245137952) | [51245150303](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51245150303) |
| NeoForge 1.21.1 | All The Tweaks 9047119 and XyCraft Core 6872525 both require a click to edit. XyCraft also clears and refreshes the list on right-click. | [52070073530](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52070073530) | [52070070279](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52070070279) |
| NeoForge 26.1.2 | XyCraft Core 8201469 alone allows typing immediately after tab selection. | [51245144116](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51245144116) | [51245156252](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51245156252) |
| NeoForge 26.1.2 | All The Tweaks 10151909 requires a click to edit and keeps the query on right-click. This is the ATM11 configuration. | [52070080062](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52070080062) | [52070076943](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52070076943) |

The automatic profiles have paired reviews [51248060576](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248060576)
and [51248065592](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248065592). Both manual profiles at `b8e61a050` passed 25
desktop checks and captured six frames each. Compare
`pack-creative-filter` and `pack-creative-secondary`. Each filtered
grid shows a single crafting table. SIU's narrower field scrolls to
show the query suffix. The 1.21.1 secondary click restores the first
page of blocks. On 26.1.2 the single table stays visible. A secondary
click never picks up an item.

## Hover and keyboard ownership

Reviewing `creative-tab-search` exposed a separate missing detail.
Without either tooltip provider, the native hover showed the item's
blue category under its title. The original SIU fallback omitted it.
Core now supplies the matching category and tag labels only for a
Search result. The loader's stack-aware item renderer still runs.
The label helper is shared by [Jade and Better Advanced Tooltips](jade.md)
and by the ordinary path. Only the exact stack being drawn in the
current hover can receive extra lines. Nested draws restore the
previous context even after an exception. Two categories sharing a
translated name give one label.

At `afd4c753e`, compare the oak log in `pack-creative-labels` on
1.21.1 [52072025987](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072025987) / [52072023138](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072023138) and 26.1.2
[52072032273](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072032273) / [52072029333](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072029333) (original / SIU).
Both desktops passed 28 checks with seven frames. Each shows Building
Blocks and Natural Blocks once, blue and in the original order.
The 26.3 Fabric tests at the same revision cover stack identity and
failure cleanup ([52072007996](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072007996)) and the existing deferred
hover queue ([52072011244](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072011244)).

A second test at [52070774413](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52070774413) reproduced a keyboard problem.
With `iron` in Creative Search, the Fabricator changed its redstone
mode on the server but typing `zz` still edited Search. Returning to
the field and adding ` ingot` then gave no results. A left press on
another desktop window now releases Creative editing before its
controls handle the press. The query remains available for refocus.
This path includes controls attached outside the machine rectangle.
The equipment and Creative windows remain independent.
On the corrected 1.21.1 desktop [52071818284](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071818284)
at `2e35d5860`, the Fabricator rail lights up while the iron results
remain unchanged. The final grid shows just one iron ingot after
refocusing (94 checks, 15 frames). The capture includes the detached
rail and verifies the server mode alongside the input owner.

## Boundaries

All The Tweaks' title changes, 1.20.1 loading overlay, 1.21.1 shader
screen blur and 26.1.2 update toast belong to the publisher. These
are window title, overlay, optional shader and toast hooks. They do
not operate on a detached inventory menu. These checks do not force
remote news, a shader installation or a pack update. XyCraft Core's
NeoForge Mods configuration and client color options also stay native.
Its shared machine controls are exercised through the [XyCraft
machine routes](verification.md#machine-sources-cursor-conservation-and-native-controls).

The automatic Forge search ran again in [52071637734](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071637734) with the shared
label hook. The existing tooltip providers passed on Fabric 1.21.11
in [52072037703](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072037703) and NeoForge 26.1.2 and 26.3 in [52072034906](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072034906) and
[52071640666](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071640666). The manual pack runs above are isolated mod fixtures,
including the exact versions of the focus hooks. Combined play uses
the separate full-pack profiles.

## Capture timing in the full packs

The ATM11 comparison [52399749634](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52399749634) caught a stale frame in `creative-tab-search` from [52397525304](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52397525304). The bottom Ingredients tab was still visible even though the selection and field checks had already advanced. The later `pack-creative-filter` correctly showed the query results. The analogous ATM10 pair [52399854055](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52399854055) already showed the empty Search field.

Minecraft can process several ticks between rendered frames. The harness now records the frame time before the physical tab click and waits for a new frame as well as the selected tab. It keeps the state intact until the asynchronous screenshot finishes before typing. The original hit, focus, search result and secondary click checks still run. This change affects capture ordering only.

The 1.20.1 Forge run [52400238001](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52400238001) on `a530193ea` passed 24 checks with five captures. The empty field and spruce door hover are visible before input. The next capture shows the `atm star` query and three results, with the star still visible on its own bottom tab.

At `b1b88791b`, ATM10 [52400573935](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52400573935) and ATM11 [52400578876](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52400578876) both completed the new readback stage. In [52403386124](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52403386124) and [52402974304](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52402974304) the empty field and selected compass now match the corresponding state in the original. Filtering then produces the crafting table results. In ATM10 Dark Mode remains below the lower tabs. In ATM11 the Guidebook occupies that position.
