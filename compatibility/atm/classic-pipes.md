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

Remaining checks include live runs for 1.21.11, 26.2 and 1.20.1 Fabric, recipe browser transfers, multi-page inventories and simultaneous requesters. These are isolated game runs. They do not establish full-pack throughput or compatibility with every optional addon.
