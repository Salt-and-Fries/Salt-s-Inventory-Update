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

## Additional verification

`qa/atm/farming.py` stages Forge 1.20.1, NeoForge 1.21.1, 1.21.11, 26.1.2, 26.2 and 26.3, plus Fabric for all six versions. Treat targets without a hosted result above as unverified. Also check a full pack's edited vendor listings and missing-payment hints, two different stalls open together, long localized prices and the completed sale or catch after time passes. In ATM11, verify the configured Twilight Forest exclusions against an ordinary stall with the same pack data.
