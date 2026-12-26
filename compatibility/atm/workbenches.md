# Chipped and Sawmill

[Release pins](../../qa/atm/workbenches.json) and
[the shared stock and payment checks](../../functional-tests/src/main/java/org/siu/fixture/Workbenches.java)
cover real block placements. The same oak logs or stone stacks are used
with and without SIU. Comparison runs validate the two input receipts.
Here the comparison column describes the initial visual baseline. The
extended checks ran on the newer Chipped layout.

| Platform | Original | Initial desktop | Comparison | Extended desktop |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge | [51916350972](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916350972) | [51916346947](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916346947) | [51917638342](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917638342) | [51919097003](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919097003) |
| 1.20.1 Fabric | [51916339783](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916339783) | [51915418612](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51915418612) | [51917642512](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917642512) | [51918558431](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918558431) |
| 1.21.1 NeoForge | [51916335905](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916335905) | [51915411605](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51915411605) | [51917627306](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917627306) | [51918555609](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918555609) |
| 1.21.1 Fabric | [51916358666](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916358666) | [51916354955](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916354955) | [51917631150](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917631150) | [51919100683](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919100683) |
| 26.1.2 NeoForge | [51916343267](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916343267) | [51915425892](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51915425892) | [51917646002](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917646002) | Sawmill only |
| 26.1.2 Fabric | [51916368043](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916368043) | [51916362920](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916362920) | [51917649569](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917649569) | Sawmill only |

## Chipped 3 and 4

The seven benches share the [approved workshop layout](../chipped-1.20.1.md).
The source line already identifies an empty selection and provides Choose.
The extra instruction over the empty native grid overlapped the cell borders.
The grid is now clear before material selection. An unsuccessful search shows
its message on a centered brown backing so grid lines cannot cross the text.
The inactive search field no longer acquires focus or exposes a text input
rectangle. The original preview, four arrangement icons and six visible rows
retain their existing placement.

The four extended runs at `145f11992` and `68ee99ede` each passed 113 checks
with 22 captures. The Mason scenario verifies the separate inventory remains
unchanged during selection, a failed search, Backspace and Escape, a partial
scroll, the last pixel row of the last variant, preview mode and single craft.
Converting eight stone leaves the other three untouched. Replacing the chosen
stack with dirt on the server clears the choice. The next Shift-click converts
both restored stacks with the cursor empty. Breaking the side of the bench
invalidates the session and preserves the result. The other six fixtures check
the actual menu, window class, dimensions and closure rather than repeating
the shared conversion recipe.

## Sawmill

The detached saw keeps the native input, output, tile spacing and scroll
track. The 26.1.2 setup has a visible search field over two rows. The older
setups show three rows without that field for the supplied oak log recipes.
Both observers select a real recipe and check its declared output and cost,
the remaining log count, the exact deposited item stack and empty cursors on
the integrated server. This matters because each version can order the
publisher recipes differently. The 26.1.2 output count comes from
`WoodcuttingEntry`, while earlier releases use the recipe wrapper.

## Follow-up with input and visual review

| Target | Native | Desktop | Checks and frames |
| --- | --- | --- | --- |
| Forge 1.20.1 | [51921536503](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921536503) | [51921518356](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921518356) | 117 and 23 |
| Fabric 1.20.1 | [51921127755](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921127755) | [51921529788](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921529788) | 117 and 23 |
| NeoForge 1.21.1 | [51920472644](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51920472644) | [51921522053](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921522053) | 117 and 23 |
| Fabric 1.21.1 | [51921539994](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921539994) | [51921525921](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921525921) | 117 and 23 |
| NeoForge 26.1.2 | [51921120764](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921120764) | [51920592977](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51920592977) | 37 and 9 |
| Fabric 26.1.2 | [51921543380](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921543380) | [51921533239](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921533239) | 37 and 9 |

Both observers now wheel through the saw recipes and return to the first
row before selecting one. On 26.1.2 the field narrows the list to a fence
and a gate, then clears without moving or consuming any stock. The two
`host-sawmill-filter` captures on NeoForge show the same 32-log stack,
three-fence yield, gate, scroll thumb and empty output. The title and
controls have their own row above the input. All three rows remain in
the older variant without a visible filter.

For the Mason Table, compare the original `bench-mason_table` with
`mason-picker`, `mason-bottom`, `mason-none` and `mason-chosen`. The
material list previously ended three logical pixels before the last
selectable row. Its pale footer was hard to distinguish against the tan
frame. At `fc86f55c6` the last row and its highlight fit entirely inside
the dark inset and the footer uses the heading ink. The popup covers
the variant grid while open. The preview remains clear and the bottom
variant row has the same spacing as the first. The four older desktop
targets exercised both the two-stack picker and the invalidated selection.
The 26.1.2 pair contains Sawmill alone.
