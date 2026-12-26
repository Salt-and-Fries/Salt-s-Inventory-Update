# Classic Pipes

The integration covers the eleven controls registered by Classic Pipes. The item and fluid versions of Diamond retain six colour-coded direction labels outside their corresponding rows. Both Advanced Copper versions, Routing, Provider and Stocking keep their filter cells. Matching, Storage and Recipe retain their checkboxes, with the latter also preserving the directional grid. These ten layouts detach the 36 player cells. Request keeps its original search, paging and sort controls, with no player cells to detach.

## Ownership and input

- Treat a filter as a sample. Picking it never extracts an inventory item. Validate the target slot before forwarding sample or recipe transfers and reject repeated or out-of-range recipe cells. Direction changes require the correct recipe pipe and one legal step.
- The Request opener carries a network position and an initial item list. Keep that native opening data even while a desktop server handler observes the terminal. The handler explicitly opts into the native opener through `usesNativeOpening()`. Existing handlers with custom codecs retain their own opening transport.
- The original network enumerates active vanilla viewers. A detached window would otherwise miss stock updates. Observe its cache refresh and send a bounded list to each still-valid visible requester only after the network or cache revision changes. Route replies by the authenticated session and verify the request and network positions. The extra stream retains an incomplete snapshot only for the lifetime of its owner.
- The quantity dialog belongs to one live request screen. Cancel returns to that exact owner with search and sorting intact. A submitted request is checked against its source position before the publisher processes the transfer.

## Hosted checks

The profiles use publisher-pinned archives in `qa/atm/classicpipes.py`. All released overlaps have source registration and test fixtures. The five Fabric versions are 1.20.1, 1.21.1, 1.21.11, 26.1.2 and 26.2. The corresponding Forge-family loaders are Forge for 1.20.1 and NeoForge for the remaining four. Classic Pipes is 1.1.7 except for 1.21.11, which targets 1.1.0.

| Target | Original | SIU | Paired review |
| --- | --- | --- | --- |
| 1.21.1 NeoForge | [51315718319](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51315718319) at `c26a4fdb` | [51308743525](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51308743525) at `edf3b49b` | [51316703162](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51316703162) |
| 26.1.2 NeoForge | [51307883699](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51307883699) at `45c5c714` | [51312211657](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51312211657) at `77797819` | [51315725824](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51315725824) |
| 1.20.1 Forge | [51303720178](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51303720178) initial menus | [51308736105](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51308736105) at `edf3b49b` | Open |
| 1.21.1 Fabric | [51305676225](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51305676225) initial menus | [51313453414](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51313453414) at `3fdc2616` | Open |
| 26.1.2 Fabric | Open | [51313460363](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51313460363) at `3fdc2616` | Open |

The two NeoForge comparisons cover all eleven original surfaces. The Provider frame shows a copied coal sample, the original stack of three back in the inventory and Leave one enabled. The quantity dialog shows two and a working Cancel button. The review thumbnails crop off-centre terminals, so the full-size request screenshots were inspected separately. The search field, count, page controls and ascending sort selector fit inside the frame. Long native captions can abbreviate in the SIU title bar.

The expanded host opens a connected network with 24 ingots. An external change to 17 reaches the open terminal. Opening, incrementing and cancelling the dialog restores the same live session with 17 ingots and ascending order. A right-click request leaves 16 on the server. Geometry and payload-index checks ran separately in [51310956933](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51310956933).

## Filtering at a page boundary

The expanded fixture connects three provider barrels. Restock 72 coloured items alongside the 16 remaining iron ingots, then click Next. Amount ascending puts the iron on the second page. Typing `e` into the English search field matches all 72 coloured items and excludes the iron. The originals on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51939555521) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51939571855) at `5690f2604` both show an empty page 2/2. The [1.21.1 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51939552012) reproduced this at `classic-request-page`. This was a count error in the publisher's page calculation.

The [hosted request menu](../classic-pipes/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/ClassicPipePageMixin.java) now divides the last valid matching index by the page size. An empty search result still has page index zero. The normal search, sort order and network stock remain the publisher's responsibility. The desktop must move back to a full 1/1 after filtering. Both clients then type `red carpet` and request one, checking the original four become three on the server and the ingot count stays at 16.

Desktop runs at `222595f9c` on Forge 1.20.1 ([51940896244](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940896244)), NeoForge 1.21.1 ([51940889976](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940889976)) and NeoForge 26.1.2 ([51940893146](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940893146)) each passed 123 checks, captured 23 frames and completed this boundary case without a recipe browser.

Paired GitHub reviews [51943298738](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943298738) and [51943302167](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943302167) confirmed the difference on both targets. In the boundary frame exactly 45,976 of 93,312 grid pixels and 252 of 5,928 page pixels changed. The search field and arrow controls matched. After narrowing to red carpet the page indicator matched again and the grid differed by 1,024 pixels. The extended request test now submits a quantity of two from that same terminal and verifies the barrel contains one carpet.

## JEI on the pack releases

The publisher supplies a universal crafting transfer and a ghost handler. Compatibility recognizes its wrapped transfer in the live recipe browser, checks that the inputs and result fit the item pattern, and routes it to the same server-owned recipe module. The first ghost attempts on [51943101176](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943101176) and [51943104508](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943104508) failed before releasing a sample. The Classic Pipes plugin supplies targets only for a starting drag. The [bridge](../shared/src/main/java/com/salts_inventory_update/compat/jei/JeiGhostTargets.java) requests those targets again when validating this particular handler. Its target lookup has no side effects. Only accepting a target sends the update.

At `54e85e732`, NeoForge 1.21.1 ([51943758693](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943758693)) and 26.1.2 ([51943762224](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943762224)) each passed 148 checks with 27 frames. The routing module shows the crafting table in its first filter cell with the browser open beside it. The test cancels a drag before applying one, checks the server sample and follows it back to recipes. In the recipe module the nine ingots fill the native three-by-three grid and the iron block appears over its output slot. The test verifies the pattern on the server and rejects the expired transfer after close.

## Remaining released targets

The eight desktop checks without JEI each passed 128 assertions with 23 frames, including the filtered request, quantity change, cancel and submit against the connected network.

| Minecraft | Fabric at `5d9064f5d` | Forge family |
| --- | --- | --- |
| 1.20.1 | [51944561474](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944561474) | [51944695527](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944695527) at `5246d1102` |
| 1.21.1 | [51944566299](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944566299) | JEI pair above |
| 1.21.11 | [51944575890](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944575890) | [51944571085](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944571085) at `5d9064f5d` |
| 26.1.2 | [51944580161](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944580161) | JEI pair above |
| 26.2 | [51944588638](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944588638) | [51944584638](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944584638) at `5d9064f5d` |

Only the two pack release profiles exercise JEI. Simultaneous requests from multiple players remain unverified. These are isolated game runs. They do not establish full-pack throughput or compatibility with every optional addon.
