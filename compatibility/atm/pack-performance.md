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
