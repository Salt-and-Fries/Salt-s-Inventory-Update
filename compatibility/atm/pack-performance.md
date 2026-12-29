# Full-pack startup and frame measurements

## Joining the world

The [ATM10 8.8 failure](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875181418) happened before the first SIU window.
The real pack advertised 1,112 distinct supported menus. Core limited each
handshake to 1,024 and refused its own advertisement. All six Core versions now
allow 2,048, retaining a finite decoder limit and the existing packet format.
Always install matching Core versions on both sides when playing in desktop mode.

* [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876920490), [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876913281) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876916854)
  ran the advertisement codec tests at `9b6e850d4`. Earlier loader targets
  that had no test sources do not count.
* [ATM10 with SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876421580) at `9077f94de` joined, passed 182 checks
  and captured 31 frames. Compare [the original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875184809) at
  `be368205e` and [the paired review](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877871432). The ME Drive
  keeps its two columns of cells and external tabs. The Sky Stone Chest keeps
  its dark native grid and follows the 32-item stack onto the cursor. The
  original player slots move to the independent inventory window.
* [ATM11 1.0.0 with SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875188099) passed 87 checks with 15 captures
  at `be368205e`. [The original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875191459) finished both frame
  samples before it failed in Creative. Theurgy added the Mercurial List
  Filter to the same tab twice. No complete native pass is claimed.
  The SIU inventory and Character views leave the minimap separate from the
  equipment, offhand, guide and trash controls. JEI has its own window.

## Initial samples on independent GitHub machines

Both clients use the normal pack exports, Xvfb, llvmpipe, a 1280 by 900
framebuffer, GUI scale 2 and a 9,216 MiB heap limit. An observer on NeoForge's
post-render event waits three seconds and records at least ten seconds of
consecutive frame intervals. Times below are milliseconds, p95 uses nearest
rank, and the heap columns include uncollected allocations.

| Pack | Client | Scene | Intervals | Median | p95 | Heap MiB start → end | GC ms |
|---|---|---|---:|---:|---:|---:|---:|
| ATM10 | Original | World | 160 | 56.24 | 93.85 | 5241 → 5537 | 43 |
| ATM10 | Original | Inventory | 115 | 78.45 | 134.84 | 4549 → 4997 | 68 |
| ATM10 | SIU | World | 77 | 125.06 | 207.85 | 4811 → 5083 | 64 |
| ATM10 | SIU | Inventory | 85 | 114.22 | 155.44 | 5259 → 4853 | 48 |
| ATM11 | Original | World | 190 | 51.17 | 62.51 | 6322 → 3283 | 113 |
| ATM11 | Original | Inventory | 181 | 54.16 | 65.29 | 3571 → 4011 | 0 |
| ATM11 | SIU | World | 150 | 64.39 | 89.22 | 3539 → 3905 | 0 |
| ATM11 | SIU | Inventory | 123 | 76.62 | 114.73 | 3256 → 3628 | 65 |

The SIU runs were slower in all four scenes. The ATM10 difference was largest
with no inventory open. Independent runners, late recipe initialization and
short samples make attribution uncertain. These figures cannot establish the
cost of the window system, long-term memory retention or player GPU performance.

## Paired jobs

Use `packaged` with `timing-atm10` or `timing-atm11` on GitHub Actions.
The observer measures the original first, closes its inventory, records
`native-timing` / `measured`, and deletes that installation. A new full SIU
installation then runs the normal gameplay profile on the same machine.
The job requires identical pack receipts, settings and revision. The native
measurement has no weight as a complete reference run. Use the separate
`reference-atm10-client` and `reference-atm11-client` profiles for gameplay.

In the [first paired ATM10 job](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878851872), JEI took 47.42 seconds
to initialize while the observer waited for a rendered frame. The timing stage
expired at 45 seconds. From `ddd67cdf9` both drivers explicitly wait for the
pinned JEI runtime and twenty additional ticks before observing the world.
Frame collection retains the original ten-second minimum. Jobs report
`report/performance.json` and per-client interval data. The first client
can warm disk and compiler caches. Verify sustained play, crowded worlds,
shaders and high-resolution settings separately.

### First comparisons on one machine per pack

The [ATM11 pair](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51878847804) on `23ad59159` completed JEI startup at least
eight seconds before each world sample. The [ATM10 pair](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51880118521) on
`ddd67cdf9` included the explicit JEI wait. Both jobs also completed the SIU
gameplay sequence. Each client had a three-second warmup in each scene.

| Pack | Client | Scene | Intervals | Median ms | p95 ms | Heap MiB start → end | GC ms |
|---|---|---|---:|---:|---:|---:|---:|
| ATM10 | Original | World | 150 | 65.43 | 92.82 | 4615 → 4911 | 39 |
| ATM10 | Original | Inventory | 118 | 84.33 | 112.89 | 5179 → 4864 | 98 |
| ATM10 | SIU | World | 113 | 84.64 | 126.32 | 5325 → 5608 | 0 |
| ATM10 | SIU | Inventory | 97 | 103.27 | 129.44 | 4604 → 4955 | 58 |
| ATM11 | Original | World | 125 | 74.11 | 112.29 | 3691 → 4043 | 47 |
| ATM11 | Original | Inventory | 118 | 83.29 | 102.92 | 4307 → 4707 | 0 |
| ATM11 | SIU | World | 125 | 76.44 | 108.51 | 4452 → 3052 | 109 |
| ATM11 | SIU | Inventory | 115 | 83.46 | 118.81 | 3237 → 3756 | 0 |

ATM10 shows a roughly 19 ms increase in median frame interval in both
scenes. ATM11 shows 0.17 ms more at the inventory median and 15.89 ms more
at p95, including one frame of 232.96 ms. Neither ATM11 inventory sample
included a reported garbage collection. One short sample per scene leaves
considerable uncertainty about ongoing world loading, CPU scheduling and
software rendering. These results do not establish how much time SIU uses.

From `5cdda0a69`, the paired jobs allow twelve seconds to settle, then
sample for at least twenty seconds. They also measure render thread CPU
and allocated bytes per frame. The [observer](../../functional-tests/src/main/java/org/siu/fixture/PackProfile.java)
keeps aggregate Java Flight Recorder samples for the render and server
threads. Each sample can count once by leaf method and once by its first
recognizable SIU frame. Native and Java events have different sampling
periods. Counts help locate work but cannot be summed to estimate CPU
percentages. The recording itself is discarded. Ordinary pack runs
continue to use the shorter unprofiled intervals.

## Second same-runner sample

[ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883282324) and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883285905) at
`5cdda0a69` completed both scenes in both modes. The original run stops
after timing. The desktop continued through 255 checks and 41 captures
on ATM10 and 103 checks and 16 captures on ATM11, including a wheel transfer,
right drag and left collection in an AE2 Sky Stone Chest. Each pack had its
own hosted runner. Values for CPU and allocations cover the render thread.

|Pack|Client|Scene|Frames|Median ms|p95 ms|CPU ms/frame|KiB/frame|GC ms|
|---|---|---|---:|---:|---:|---:|---:|---:|
|10|Native|World|167|114.10|187.82|31.46|2059.28|152|
|10|Desktop|World|165|109.45|202.29|29.61|1907.39|108|
|10|Native|Inventory|208|92.80|126.30|26.30|2079.21|95|
|10|Desktop|Inventory|225|84.75|123.35|21.03|1611.02|115|
|11|Native|World|286|65.83|91.30|22.00|2311.35|262|
|11|Desktop|World|308|62.64|83.75|21.80|2105.85|0|
|11|Native|Inventory|288|66.81|82.53|23.72|2302.57|0|
|11|Desktop|Inventory|324|59.06|75.80|20.29|1720.46|0|

In this sample the desktop used less render-thread CPU and allocated fewer
bytes per inventory frame in each pack. ATM10 world p95 was 14.47 ms higher.
The earlier sample went the other way on median inventory time. The runs
differ in warmup, sampling, host hardware and world activity. Neither pair
establishes a sustained speedup or a guarantee about hardware rendering.
Of 144 ATM10 and 340 ATM11 Java execution samples on the render thread with
inventory open, 15 and 28 respectively had an SIU frame. The most common
were attachment drawing methods. These are inclusive stack counts, including
the Minecraft and publisher rendering they call.

The original ATM10 registry had 1,259 menu IDs, 1,237 with a screen factory.
ATM11 had 1,038 and 1,024 respectively. Comparing the paired
`pack-menus.json` files showed all original IDs retained. Only the 24
desktop-managed vanilla screen factories changed owner. The lectern
and all registered mod factories retained theirs. Compatibility added
Curios on both, plus Accessories, Aether equipment and Ministrosity on ATM10.
A retained registration alone does not demonstrate a working window.

## Expanded gameplay comparison at `4ddaf5d8d`

The paired jobs ran the stock pack timing sequence first and then the SIU
gameplay sequence on the same runner. Each scene below lasted just over
20 seconds. The original client was measured through inventory only.

* ATM10 8.8, [52245082015](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245082015). The client loaded 538 mods before SIU and
  540 with it. The desktop recorded 798 passes, 129 captures, one
  informational record and zero failures. Coverage included quests,
  storage tank drain, seed processing, appliances, turtles and search.
* ATM11 1.0.0, [52245086237](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245086237). The counts were 346 and 348. The desktop
  recorded 609 passes, 98 captures and zero failures. Coverage included
  stack splitting, stash matching, magnets, the auto trader, energy
  controls, Dank cursor behavior and search. Both reached inventory
  after resource reload.

| Pack | Client | Scene | Frames | Median ms | p95 ms | Render CPU ms/frame | Render KiB/frame | GC ms |
|---|---|---|---:|---:|---:|---:|---:|---:|
|10|Original|World|161|99.93|222.46|34.03|1973.10|80|
|10|SIU|World|123|152.24|264.11|42.84|2399.64|136|
|10|Original|Inventory|229|84.40|107.96|26.79|1971.67|0|
|10|SIU|Inventory|196|99.20|141.17|25.70|1725.24|90|
|11|Original|World|382|49.82|69.97|17.69|1810.39|168|
|11|SIU|World|444|43.88|56.96|13.51|1599.57|0|
|11|Original|Inventory|368|52.10|64.10|19.90|1871.47|0|
|11|SIU|Inventory|430|44.26|57.54|14.05|1418.16|127|

ATM10 remains a performance concern. Both frame intervals rose even though
inventory render-thread CPU and allocation fell. Of 214 render-thread Java
samples in the world, two included SIU. Eight of 152 did in inventory. Biome
lookups were the most frequent leaf in both. The menu registry discovery
appeared once in inventory and runs on periodic advertisement refresh. ATM11
had zero of 305 world and 25 of 304 inventory samples in SIU, mostly drawing
attachments. The samples do not isolate a causal slowdown or establish
hardware GPU performance. Repeat on later pack builds before closing this risk.

## Script and selector comparisons

Two later pairs per pack record frame interval median / p95 in ms, frame count and total GC time in ms for each ten-second sample. See [the pack evidence](scripting.md#full-packs-with-the-updated-selector-handling) for the interactions. All are software-rendered hosted clients. These short samples include GC, startup work and different runner speeds.

| Pack and comparison | View | Original ms | Frames | GC | SIU ms | Frames | GC |
| --- | --- | --- | --- | --- | --- | --- | --- |
| ATM10 [52369391866](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52369391866) | World | 74.1 / 111.2 | 130 | 41 | 68.0 / 117.7 | 138 | 1 |
| ATM10 [52369391866](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52369391866) | Inventory | 83.8 / 116.4 | 116 | 107 | 69.0 / 111.9 | 138 | 44 |
| ATM10 [52372911897](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52372911897) | World | 121.4 / 189.8 | 79 | 38 | 59.1 / 88.0 | 160 | 49 |
| ATM10 [52372911897](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52372911897) | Inventory | 124.5 / 165.0 | 79 | 96 | 61.4 / 94.3 | 150 | 76 |
| ATM11 [52369435472](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52369435472) | World | 42.1 / 67.1 | 220 | 102 | 50.7 / 69.6 | 189 | 158 |
| ATM11 [52369435472](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52369435472) | Inventory | 53.4 / 85.3 | 167 | 131 | 50.1 / 63.4 | 196 | 0 |
| ATM11 [52372692035](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52372692035) | World | 53.7 / 70.2 | 177 | 174 | 55.2 / 70.6 | 176 | 0 |
| ATM11 [52372692035](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52372692035) | Inventory | 57.3 / 70.2 | 170 | 0 | 63.4 / 108.4 | 144 | 191 |

The previous ATM10 gap reversed, including in the world sample. ATM11 inventory p95 increased in the last pair with a concurrent increase in GC time. Its prior pair was faster with SIU. These comparisons show substantial variance. They do not establish that SIU speeds up ATM10 or causes a sustained ATM11 regression.

## Earlier full-pack checks on independent machines

The four full gameplay clients at `34c944929` sampled ten seconds per scene at 1280 × 900 and GUI scale 2. Each pair below lists original and SIU in that order. The machines differed.

| Review | Scene | Median ms | p95 ms | GC ms |
| --- | --- | ---: | ---: | ---: |
| ATM10 [52387766779](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52387766779) | World | 60.0 / 62.5 | 92.2 / 91.4 | 48 / 29 |
| ATM10 [52387766779](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52387766779) | Inventory | 72.6 / 59.0 | 112.3 / 82.8 | 43 / 0 |
| ATM11 [52387369563](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52387369563) | World | 43.8 / 55.4 | 52.5 / 84.2 | 0 / 147 |
| ATM11 [52387369563](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52387369563) | Inventory | 55.5 / 55.4 | 70.5 / 72.0 | 157 / 0 |

## Follow-up on one runner per pack

The native client runs first in a clean directory. The second installation starts from the same pack files. Each scene lasts at least twenty seconds. CPU and allocation values cover only the render thread. Heap readings include objects awaiting collection. Compare the world scene too, since a slower runner or a GC pause can affect both views.

ATM10 [52384872137](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52384872137) at `34c944929` passed all 814 desktop checks with 132 captures. The median inventory frame was 6.16 ms shorter and render-thread allocation fell by 546 KiB per frame. World p95 increased by 16.36 ms. The same-runner result supports lower render work in this inventory sample. The world tail and earlier variance preclude a general claim of improved performance.

| Pack | Client | Scene | Frames | Median ms | p95 ms | CPU ms/frame | KiB/frame | GC ms | Heap MiB start → end |
| --- | --- | --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| ATM10 | Original | World | 266 | 70.90 | 113.39 | 20.84 | 1,389.54 | 114 | 5,031 → 5,057 |
| ATM10 | SIU | World | 254 | 70.36 | 129.75 | 20.88 | 1,569.21 | 74 | 4,615 → 5,435 |
| ATM10 | Original | Inventory | 298 | 64.32 | 89.71 | 20.81 | 1,848.60 | 1 | 4,741 → 5,625 |
| ATM10 | SIU | Inventory | 329 | 58.16 | 76.83 | 16.32 | 1,302.63 | 0 | 5,011 → 5,891 |
| ATM11 | Original | World | 351 | 54.88 | 72.16 | 21.22 | 1,949.06 | 0 | 3,224 → 4,176 |
| ATM11 | SIU | World | 376 | 51.35 | 64.33 | 18.75 | 1,808.01 | 0 | 3,280 → 4,204 |
| ATM11 | Original | Inventory | 280 | 68.53 | 89.21 | 27.44 | 2,328.07 | 48 | 3,016 → 4,080 |
| ATM11 | SIU | Inventory | 357 | 53.73 | 67.93 | 17.85 | 1,652.49 | 174 | 4,788 → 3,791 |

ATM11 [52388697509](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52388697509) at `ccc5c748f` passed 612 desktop checks with 99 captures. The first attempt [52384046900](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52384046900) stopped during gameplay at the [FTB picker](ftb-filter.md#waiting-for-the-item-picker). Its incomplete comparison is excluded above. The completed run showed lower frame intervals and render-thread CPU and allocation per frame in both scenes. Inventory GC time was higher with SIU. Neither the heap decrease during collection nor the short samples establish long-term memory behavior.

## Repeat with the repaired recipe views

The repeat used the same order and duration. ATM10 [52393529172](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52393529172) at `4e7adf8ce` includes the [Undergarden Infuser](hosted.md#atm10-infuser-recipes-in-jei) and passed 818 checks with 134 captures. ATM11 [52394036110](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52394036110) at `9774de10e` includes the [Pollen Sieve lookup](productive.md#the-big-book-of-trees-in-atm11) and passed 626 checks with 102 captures. Both runs precede the AE2 translation reference update. The ATM11 run also precedes the book model repair. Use the [client runs](coverage.md#what-ran-in-the-packs) to identify the distributed bytes.

| Pack | Client | Scene | Frames | Median ms | p95 ms | CPU ms/frame | KiB/frame | GC ms | Heap MiB start → end |
| --- | --- | --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| ATM10 | Original | World | 256 | 68.82 | 130.43 | 19.92 | 1,519.89 | 146 | 5,746 → 5,205 |
| ATM10 | SIU | World | 281 | 65.07 | 121.41 | 16.38 | 1,178.42 | 117 | 4,517 → 5,154 |
| ATM10 | Original | Inventory | 299 | 65.55 | 82.09 | 17.56 | 1,749.61 | 0 | 4,962 → 5,826 |
| ATM10 | SIU | Inventory | 319 | 60.49 | 78.32 | 14.33 | 1,217.30 | 0 | 4,857 → 5,621 |
| ATM11 | Original | World | 370 | 52.00 | 65.71 | 20.23 | 1,952.58 | 0 | 3,121 → 4,102 |
| ATM11 | SIU | World | 370 | 52.56 | 66.00 | 17.65 | 1,885.71 | 43 | 3,138 → 4,090 |
| ATM11 | Original | Inventory | 335 | 56.85 | 74.98 | 21.64 | 2,166.90 | 58 | 4,822 → 3,689 |
| ATM11 | SIU | Inventory | 361 | 52.73 | 67.62 | 17.50 | 1,681.65 | 119 | 4,682 → 3,730 |

Inventory p95 and median frame times fell again in both packs. The render thread allocated about 532 KiB less per inventory frame in ATM10 and 485 KiB less in ATM11. World p95 varied in both directions across runs. ATM11 spent 61 ms longer collecting garbage in the inventory sample despite the lower allocations per render frame. JVM-wide GC depends on the starting heap and other threads too. These short runs cannot distinguish a persistent memory issue from collection timing.

## Full clients on separate runners

The clients at `b1b88791b` recorded the following ten-second samples before the final packaging and settings fixes. The comparisons reuse the same original runs from `34c944929` as the earlier independent-machine table. Each pair lists original followed by SIU.

| Review | Scene | Frames | Median ms | p95 ms | GC ms |
| --- | --- | ---: | ---: | ---: | ---: |
| ATM10 [52403386124](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52403386124) | World | 154 / 97 | 59.97 / 100.49 | 92.18 / 140.05 | 48 / 50 |
| ATM10 [52403386124](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52403386124) | Inventory | 130 / 115 | 72.60 / 84.90 | 112.29 / 111.87 | 43 / 0 |
| ATM11 [52402974304](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52402974304) | World | 223 / 169 | 43.78 / 55.88 | 52.45 / 81.42 | 0 / 43 |
| ATM11 [52402974304](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52402974304) | Inventory | 174 / 159 | 55.54 / 59.22 | 70.49 / 82.23 | 157 / 0 |

Both SIU clients had longer median intervals in these runs. The largest differences appeared in the world scene before opening the inventory. A comparison between machines cannot isolate the effect of the mod.

## Same-runner comparison for the pack builds

At `b1b88791b` the two comparison jobs repeated the original-first order with separate installations and at least 20 seconds per scene. Both checks include the new creative tab readback. The ATM11 download includes the subsequent BiblioCraft metadata change and ran in [52404149316](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52404149316). The ATM10 download includes the later Borderless Window and Glass Boots fixes and ran in [52410292039](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52410292039). The [installation guide](installation.md) links the exact downloads.

| Pack | Hosted pair | SIU checks | SIU captures |
| --- | --- | ---: | ---: |
| ATM10 | [52403675049](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52403675049) | 819 | 134 |
| ATM11 | [52403680274](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52403680274) | 627 | 102 |

| Pack | Client | Scene | Frames | Median ms | p95 ms | CPU ms/frame | KiB/frame | GC ms | Heap MiB start → end |
| --- | --- | --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| ATM10 | Original | World | 243 | 76.54 | 124.05 | 21.42 | 1,526.40 | 117 | 5,635 → 5,076 |
| ATM10 | SIU | World | 244 | 77.35 | 123.69 | 19.97 | 1,314.38 | 118 | 5,756 → 5,171 |
| ATM10 | Original | Inventory | 293 | 66.64 | 83.18 | 20.55 | 1,787.98 | 0 | 4,828 → 5,664 |
| ATM10 | SIU | Inventory | 294 | 66.36 | 84.20 | 16.63 | 1,273.36 | 0 | 4,899 → 5,584 |
| ATM11 | Original | World | 412 | 46.89 | 62.48 | 15.56 | 1,665.00 | 52 | 3,619 → 3,511 |
| ATM11 | SIU | World | 400 | 48.27 | 59.57 | 16.95 | 1,673.81 | 0 | 3,243 → 4,156 |
| ATM11 | Original | Inventory | 402 | 48.64 | 59.47 | 15.80 | 1,822.01 | 0 | 4,219 → 5,339 |
| ATM11 | SIU | Inventory | 405 | 46.46 | 60.91 | 15.32 | 1,446.40 | 165 | 4,711 → 3,623 |

The inventory render thread allocated about 29% less per frame in ATM10 and 21% less in ATM11. Median inventory frame intervals were 0.28 ms and 2.18 ms shorter. Inventory p95 intervals were 1.02 ms and 1.44 ms longer. World median intervals rose by 0.81 and 1.38 ms, while world p95 fell in both packs. The large world-time differences observed across independent runners did not recur here. The repeated reduction in inventory render allocation is more consistent than changes in frame intervals. Collection timing, machine variation, order and software rendering limit extrapolation to a player's machine.

## Samples from the exact downloads

The comparisons below use the same original recordings at `34c944929` and the two SIU clients in the [installation guide](installation.md). The original and SIU sides ran on separate machines for about ten seconds per scene. Each cell lists original followed by SIU.

| Review | Scene | Frames | Median ms | p95 ms | GC ms |
| --- | --- | ---: | ---: | ---: | ---: |
| ATM10 [52412395832](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52412395832) | World | 154 / 169 | 59.97 / 54.22 | 92.18 / 87.08 | 48 / 1 |
| ATM10 [52412395832](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52412395832) | Inventory | 130 / 154 | 72.60 / 59.73 | 112.29 / 97.91 | 43 / 47 |
| ATM11 [52407059020](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52407059020) | World | 223 / 146 | 43.78 / 64.23 | 52.45 / 93.60 | 0 / 0 |
| ATM11 [52407059020](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52407059020) | Inventory | 174 / 127 | 55.54 / 74.75 | 70.49 / 117.36 | 157 / 46 |

The final ATM10 recording had shorter intervals in both scenes. ATM11 had longer intervals in both, including a 20.45 ms increase in the world median before opening the inventory. The ATM10 result also changed direction from the previous independent comparison. These measurements describe the recordings. For estimating the effect of opening the inventory, the longer samples on the same runner above control more sources of variation.
