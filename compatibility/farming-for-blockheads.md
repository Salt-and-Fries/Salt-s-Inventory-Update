# Farming for Blockheads

## Menus and authority

The Market is a vendor, not a 14-slot inventory. Wells 0 and 1 hold real payment and result stacks. Wells 2–13 are a virtual page of offers. The template retains the raised search box, right-hand category rail, scrollbar, exchange arrow and live price. It uses SIU's title once and leaves the player's inventory in its own window. The Cooking and Farming catalogs use the same search input handling so typing and clearing both reach the publisher screen's filtering code.

The [publisher](https://github.com/TwelveIterationMods/FarmingForBlockheads) uses three different transports across SIU's Minecraft targets.

* **1.20.1** sends the first list from the server menu and constructs a distinct MarketClientMenu. A session-addressed stream delivers the publisher's list to its own viewer. The original selection handler gets the authenticated server menu.
* **1.21.1** keeps the login catalog and per-stall opening data. The basket message runs in a scoped transition only for the actual Market menu.
* **1.21.11 and 26.x** deliver the exact per-player categories and recipe displays from the new stall in publisher order. Large catalogs use bounded fragments. Recipe requests must match the active container and an available display. Missing payment prompts return to that same window. The server's result snapshot reaches the desktop before the detached menu can consider its vanilla packet delivered.

The standard non-desktop path keeps the publisher's handlers. None of these paths creates an independent price table. This matters for ATM10's KubeJS recipe edits and the stall exclusions in ATM11's `farmingforblockheads-common.toml`. The hosted isolated clients use the exact Farming and Balm files from ATM10 8.8 and ATM11 1.0.0. They do not reproduce every pack script.

The **Shipping Bin** and **Fishing Barrel** on 26.x keep the two 3×2 sale wells, progress arrow and payment meter, or the rod and 4×2 catch grid, respectively. The actual menus enforce item acceptance. No machine offers bulk sorting across the separate inputs and outputs.

## Hosted evidence

| Target | Original mod | SIU and Compatibility |
| --- | --- | --- |
| 1.20.1 Forge | [51264264229](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264264229) at `f5a6e6c7` | [51264730783](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264730783) at `2a8e1ffe` |
| 1.21.1 NeoForge | [51264269626](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264269626) at `f5a6e6c7` | [51264724968](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264724968) at `2a8e1ffe` |
| 26.1.2 NeoForge | [51263288472](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51263288472) at `d3a681cc` | [51264718466](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264718466) at `2a8e1ffe` |

All three pairs opened the real Market, typed an unmatched query, cleared the search, toggled a category, selected wheat seeds, paid one emerald and stored the seeds. The checks require 11 of 12 emeralds left, one seed and an empty cursor. The 26.1.2 clients also moved 32 wheat into the Shipping Bin and a fishing rod into the Fishing Barrel, with server verification. [FarmWindowsTest](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264252221) at `f5a6e6c7` checks bounds, inverse hit mapping, virtual slots and category rails. These were isolated GitHub-hosted launches.

Compared the 1.20.1 and 26.1.2 selected frames and the 1.21.1 filtered frames with their unmodified counterparts. SIU keeps the price and selection feedback on releases that render it, the matching category tabs and the full-width scrollbar. The populated bin retained its green meter and sale arrow. The rod and all eight catch slots remained visible in the barrel.

## Additional isolated releases

| Target | Desktop | Revision | Passed checks and captures |
| --- | --- | --- | --- |
| 1.20.1 Fabric | [51876924156](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876924156) | `9b6e850d4` | 31 and 7 |
| 1.21.1 Fabric | [51876927686](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876927686) | `9b6e850d4` | 31 and 7 |
| 1.21.11 NeoForge | [51876931177](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876931177) | `9b6e850d4` | 31 and 7 |
| 26.3 Fabric | [51877385711](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877385711) | `853f06766` | 57 and 11 |

The 1.20.1 Fabric selected frame matches the original Forge payment wells, green price and three exterior category buttons. The 1.21.11 NeoForge selection uses the newer design seen in the 26.1.2 original. It keeps the exchange arrow and a full three-column list without adding a price caption. The 26.3 Fabric loaded bin shows 32 wheat, a full green meter and the moving arrow. These runs predate the completed sale and fishing checks. The first 26.3 Fabric launch [51876934716](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876934716) stopped before startup because the shared villager fixture referenced a removed entity constant. The retry used the registry key.

## Missing payment, complete sale and fishing

| Target | Desktop | Revision | Passed checks and captures |
| --- | --- | --- | --- |
| 1.21.11 Fabric | [51878280932](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878280932) | `148c448ef` | 38 and 8 |
| 26.1.2 NeoForge | [51878274573](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878274573) | `148c448ef` | 76 and 14 |
| 26.1.2 Fabric | [51879092764](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51879092764) | `a2aa43c8b` | 76 and 14 |
| 26.2 NeoForge | [51878287948](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878287948) | `148c448ef` | 76 and 14 |
| 26.2 Fabric | [51878291678](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878291678) | `148c448ef` | 76 and 14 |
| 26.3 NeoForge | [51879191392](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51879191392) | `321d0b30b` | 82 and 14 |
| 26.3 Fabric | [51879194706](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51879194706) | `321d0b30b` | 82 and 14 |

Picking up the 12 emeralds before selecting wheat seeds leaves the vendor without payment. In `farm-market-unpaid` the preview appears in the two red-tinted wells. The server retains all 12 emeralds on the cursor and neither well holds a real stack. Returning the emeralds to inventory and selecting the offer again clears both previews. The server confirms one seed purchased for one emerald.

The 26.1.2 [original run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878277839) saved 12 frames at `148c448ef`. In the original and desktop `farm-shipping_bin-finished` frames, 32 wheat have cleared from the left grid, the meter is empty and a single emerald sits in the first payment well. `farm-fishing_barrel-finished` shows rod wear and the caught cod in the first of eight storage cells. The fixture places water in front of the barrel and waits for a real catch. Other runs may catch a different item. The desktop Shift-clicks each result and verifies its exact stack on the server.

The [first Fabric 26.1.2 launch](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878284212) stopped before gameplay because Balm 26.1.2.16 requires Fabric API 0.155.2 or newer. All fixtures using this Balm release now share 0.155.3.

On [26.3 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878295408) the client hit a movement assertion when the shipping balloon began to rise after the sale. In both Farming 26.3.0.2 releases the balloon and the falling crate move themselves on both sides. Their inherited Minecraft 26.3 simulation mode allows only the authoritative side. Compatibility declares the same two-sided simulation mode used by vanilla falling blocks for those two entities alone. The publisher still owns spawning, breakage, drops and removal on the server.

The revised 26.3 runs on both loaders observed the actual balloon rise eight blocks above the bin, damaged it through the publisher's server handler and observed the resulting crate fall. Both verified that the server had removed both entities after landing. This exercises the carrier after collecting the emerald. The self-moving entities are separate from the stationary crate spawned by a bin with a covered roof.

## Additional verification

`qa/atm/farming.py` stages Forge 1.20.1, NeoForge 1.21.1, 1.21.11, 26.1.2, 26.2 and 26.3, plus Fabric for all six versions. Treat targets without a hosted result above as unverified. In the full packs, check edited listings and missing-payment hints, two different stalls open together and long localized prices. In ATM11, verify the configured Twilight Forest exclusions against an ordinary stall with the same pack data.
