# Publisher structures and vanilla screens

The four structure projects were originally listed under `None`. The archive
[review](route-evidence.md) identified real inventories, books and trade offers.
Use the existing Minecraft owners for these interactions. No client hook or
new menu ID is necessary for the structures themselves.

## What to compare

Use the [pinned releases](../../qa/atm/landmarks.py) with the
[landmark fixture](../../functional-tests/src/main/java/org/siu/fixture/Landmark.java).
The profile places each real publisher template above the test world and
clones the single block with its block entity and loot table intact to a
reachable position. The player uses the block. The Vagabond comes from
the publisher's entity template. No test builds a replacement menu or
manufactures trade offers. These runs exercise opening and using the
structures' UI. Terrain generation, spawn frequency and finding them in
a survival world are outside the scenario.

| Owner | State | Expected result |
| --- | --- | --- |
| Explorify | Mangrove hut, `main/01` | The reader shows the same blank writable book as the original. Take Book transfers one copy and clears the lectern on the server. |
| Structory | Harvest old manor and mansion | Each lectern retains the original page bounds and controls. An ordinary barrel opens the manor treasure loot table. |
| Structory Towers | Nomad outpost | The 27 loot cells stay in three rows. Pick up a generated stack and return it to the same cell. Compare its server count before closing. |
| Illager Warship | Ship lectern | Fabric 1.20.1 uses `illager-warship` at (4, 8, 11). Other tested pools select `warshipfix` at (11, 8, 43). Some releases contain both. The test follows the pool. |
| Structory | Vagabond | Six published offers. Scroll down and back, select the fifth row and pay one End Crystal for 16 Sea Lanterns. Check the spent input, output, trade count and inventory after reload. |

The narrow merchant window showed the merchant name twice and clipped
“Apprentice”. When the complete line would overflow, the title bar keeps
the name and the trade panel keeps the rank. A trader that does not show
progress gets no invented rank. The [Red Merchant regression](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931667042)
covers the separate custom seller. The player grid opens on demand below
the merchant, with four visible trades and scroll access to the other two.
Loot varies between worlds. Compare the geometry and behavior while
allowing for the random contents.

## Hosted evidence

Run `packaged landmarks-<version>` and its `reference-` counterpart.
Append `-fabric` on Fabric. Each listed desktop at `0b9d43258` passed
61 checks with ten captures. The ATM10 row uses the pack's Towers 1.0.16.
Its Warship file 6561660 has the same SHA-512 digest as Modrinth hT0OWFS2.
The other Towers pins are recorded in [landmarks.json](../../qa/atm/landmarks.json).

| Minecraft | Loader | Original | Desktop | Paired review |
| --- | --- | --- | --- | --- |
| 1.20.1 | Fabric | [51934792767](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934792767) | [51934789663](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934789663) | [51936039081](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936039081) |
| 1.20.1 | Forge | Same reader, barrel and merchant layout as Fabric | [51934808213](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934808213) | Shared comparison |
| 1.21.1 | NeoForge | [51934799039](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934799039) | [51934795778](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934795778) | [51935569791](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935569791) |
| 26.3 | NeoForge | [51934805133](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934805133) | [51934802132](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934802132) | [51936042333](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936042333) |

In the ATM10 pair, overview 1 shows both barrel layouts and the retained
16 lanterns. Overview 2 shows the reader controls and the paid offer with
an unobstructed result slot. Overview 3 shows the full rank and scrollbar.
The [earlier comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934487696)
used the older ship template. It is supplemental evidence only.

Each additional target below passed the same 61 checks with ten frames.
They share the reader, merchant and barrel designs compared above.

| Minecraft | NeoForge | Fabric |
| --- | --- | --- |
| 1.21.1 | See original pair | [51936497709](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936497709) |
| 1.21.11 | [51936490917](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936490917) | [51937364594](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51937364594) |
| 26.1.2 | [51936494383](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936494383) | [51937367837](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51937367837) |
| 26.2 | [51937374350](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51937374350) | [51937371205](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51937371205) |
| 26.3 | See original pair | [51936500829](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936500829) |

Fabric 1.21.1 and 26.3 and NeoForge 1.21.11 and 26.1.2 used `2ea4b955b`.
The other four additional targets used `e70ddfa48`.
