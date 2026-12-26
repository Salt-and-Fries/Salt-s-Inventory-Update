# AE2 wireless access and network instruments

## What runs

The [packaged profile](../../qa/atm/aenet.py) uses AE2, the booster add-on, its dependencies and the diagnostic items where published. It deliberately excludes the wireless terminal expansion. Both the original and desktop clients use the AE2 handheld, a powered access point and a stocked drive in an integrated world. The fixtures keep the grid chunks loaded during Nether travel and remove that ticket after the player comes back. A dimension upgrade alone does not load the grid.

* Install the Infinity and Dimension cards separately. With either card the server and client must agree on the booster and maximum range. Remove each and verify finite range again. The readouts go from 16 m and 8 AE/t to infinite range and 50 or 100 AE/t. The older gray panel has a separate framed linking column. Modern panels keep the connecting arrow inside the frame. The far side of the column and the status text remain visible with the detached inventory.
* With the Dimension card installed, open the linked handheld in the Nether, withdraw iron and put it back. Break the access point in the Overworld. The 1.20.1 clients close the terminal automatically. On later versions the red reason spans two lines inside the empty grid and leaves the full search row available. Verify that the physical cell still has its stock even after its drive watcher disappears, then close and return home.
* [PortableItemSource](../ae2/src/main/java/com/salts_inventory_update/compat/ae2/server/PortableItemSource.java) resolves the physical inventory slot. A charge update can replace the client copy. The client must see the replacement at that address and the server requires the actual originating stack. This protects the held item against a pickup while its menu is active without locking other identical terminals. The rejected pickup, continued protection while connected and unlock on close are explicit checks.

## Wireless results

Each row is a passing original and desktop run plus an aligned comparison. The check counts include other actions in the profile. These are isolated integrated clients. They do not measure dedicated-server latency.

| Target | Original | Desktop | Comparison | Desktop checks / frames |
| --- | --- | --- | --- | ---: |
| Forge 1.20.1 | [51942850128](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51942850128) | [51942949563](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51942949563) | [51943525991](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943525991) | 76 / 14 |
| Fabric 1.20.1 | [51943683244](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943683244) | [51943679930](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943679930) | [51944551224](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944551224) | 65 / 10 |
| NeoForge 1.21.1 | [51942837193](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51942837193) | [51942943471](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51942943471) | [51943693407](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943693407) | 93 / 18 |
| NeoForge 26.1.2 | [51943662404](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943662404) | [51943658796](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943658796) | [51944699325](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944699325) | 92 / 18 |
| NeoForge 26.2 | [51944212973](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944212973) | [51944209846](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944209846) | [51945238176](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945238176) | 73 / 14 |
| NeoForge 26.3 | [51944218963](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944218963) | [51944215944](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944215944) | [51945242074](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945242074) | 62 / 10 |

## Analyser overlay

Crouch-use on the live access point before opening the hand tool. The client must receive all three node positions and at least two links, return to normal stance and keep the world visible with no desktop menu. The comparison shows the three blue markers, white counts and connecting line over the radio, drive and power cell. The hand tool opens its native configuration page. Both pack versions also open and cancel the color picker and provide the separate tick profiler. Neither legacy release includes the profiler.

| Target at `763546436` | Original | Desktop | Comparison | Desktop checks / frames |
| --- | --- | --- | --- | ---: |
| Forge 1.20.1 | [51944799537](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944799537) | [51944796274](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944796274) | [51945761447](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945761447) | 80 / 15 |
| Fabric 1.20.1 | [51944806547](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944806547) | [51944803098](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944803098) | [51945757814](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945757814) | 69 / 11 |
| NeoForge 1.21.1 | [51944786218](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944786218) | [51944782708](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944782708) | [51945622223](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945622223) | 97 / 19 |
| NeoForge 26.1.2 | [51944793084](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944793084) | [51944789607](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944789607) | [51945625613](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945625613) | 96 / 19 |

## Profiling on the two pack versions

At `c6220b314`, click **Start** and verify a job exists on the integrated server. Abort it and verify that no job or completed sample remains. Replace the duration using keyboard input, start a fresh two-second measurement and wait for a valid response from the publisher. The queue must be empty again. The comparison shows the same four time bands, duration field, Start and Abort buttons. The analyser retains the three normal nodes behind its color selector. The test checks the response and lifecycle, without making assumptions about how long a node should take on different runners.

| NeoForge | Original | Desktop | Comparison | Desktop checks / frames |
| --- | --- | --- | --- | ---: |
| 1.21.1 | [51946536983](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946536983) | [51946533429](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946533429) | [51947300721](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51947300721) | 108 / 20 |
| 26.1.2 | [51946544112](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946544112) | [51946540529](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946540529) | [51947304223](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51947304223) | 107 / 20 |
