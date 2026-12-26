# Ad Astra and Giselle Addon

The [hosted profiles](../../qa/atm/adastra.py) load the original releases and their
required dependencies in a disposable world. The 1.21.1 NeoForge profile takes
both mods, Resourceful Lib, Resourceful Config and Common Storage Lib from the
ATM10 lock. The other three [pins](../../qa/atm/adastra.json) include the matching
Fabric or Forge builds. Botarium replaces Common Storage Lib on 1.20.1. These are
the four loader and game pairs shared by both projects and SIU.

| Loader and game | Ad Astra | Giselle Addon | Desktop run |
| --- | --- | --- | --- |
| Fabric 1.20.1 | 1.15.21 (8833668) | 6.27 (9106216) | [51916021332](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916021332) |
| Forge 1.20.1 | 1.15.21 (8833730) | 6.30 (10394948) | [51916011555](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916011555) |
| Fabric 1.21.1 | 1.16.26 (8874895) | 8.6 (9106183) | [51916016341](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916016341) |
| NeoForge 1.21.1 | 1.16.26 (8874894) | 8.9 (10394972) | [51916002571](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916002571) |

The four desktop jobs at `2a2bcbfa0` each passed 203 checks with 30 captures.
They cover all machine and vehicle routes, planet selection and the NASA and
fuel-loader interactions below.

## Session ownership and transfer

In [the first vehicle pilot](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914979672), removing the rocket or
lander left its session usable. Both Ad Astra releases return true unconditionally
from `BaseEntityContainerMenu.stillValid`. The shared
[server registration](../ad-astra/src/main/java/com/salts_inventory_update/compat/adastra/AdAstraWindows.java)
checks that the menu refers to the same inventory held by its vehicle, then binds
the exact vehicle to the player's session. Access expires upon removal, a level
change or a distance greater than eight blocks from the vehicle bounds. The
machine packet resolver separately matches a registered machine type, live session
and the exact loaded block entity before permitting a native machine action.

The lander's eleventh recovery cell was also stranded on Shift-click. The
publisher's quick move treats menu index 10 as the first player slot even
though all eleven slots belong to the lander. All eleven are take-only with
ordinary slot semantics. This binding uses SIU's server transfer route. The
rocket and rover retain their original quick move. Only eight rocket cargo
cells and sixteen rover cargo cells qualify for sorting. Fuel, bucket returns,
take-only recovery cells and machine slots remain excluded.

The rover radio and trunk hit targets use their parent vehicle's entity type.
[The first original capture](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914983630) failed because the fixture
counted these parts as additional rovers. It now targets the one actual vehicle.

## Side configuration

[The original Forge pilot](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917046343) reached the coal
generator's energy controls, changed the upper face and reset it. The first
close dismissed its drawer and left the machine open. The reference now checks
that intermediate state explicitly before requiring the ordinary server close.

On [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917042814) and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917033413)
the sensor's UP button visibly lit up, and the server stored PUSH, but the
live client entry stayed at NONE. The publisher replaces its side entries on
block updates. Inverting the sensor previously left the buttons bound to
the old entries. The [desktop projection](../ad-astra/src/main/java/com/salts_inventory_update/compat/adastra/AdAstraScreenAccess.java)
now binds the native buttons to the current entry when opening or when its
identity changes. It retains the selected index and calls the native initializer.
It caches method and drawer-field lookups per type to avoid rescanning them during
layout. No frame-time measurement is claimed.

## Gameplay coverage

The [original NeoForge run at 2a2bcbfa0](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51916007248) covers all 18
inventory interfaces. It includes all eleven base machines, the four addon
machines, a rocket, rover and lander. The desktop probe projects each non-player
slot into a single interactive region and resolves its hit back to the session
and slot index. The sensor has no player slots. The tests use the same four native
controls in both clients and inspect the resulting server values for coal generator
redstone mode, gravity target, addon field length and sensor inversion.

[The machine fixture](../../functional-tests/src/main/java/org/siu/fixture/AstraMachine.java)
places thirteen NASA workbench inputs. The player places the final rocket fin,
waits for the publisher's recipe update and clicks the result. Checks require
all ingredients consumed, an empty cursor, and exactly one tier 1 rocket on the
ground or in inventory. The Giselle fuel loader receives a fuel bucket through
its input. Checks require a returned empty bucket and one bucket of Ad Astra
fuel in storage, accounting for Fabric's droplet units.

[The vehicle fixture](../../functional-tests/src/main/java/org/siu/fixture/AstraFlight.java)
crouch-interacts, recovers four diamonds and checks authoritative inventory
and empty cursors. Original lander recovery uses pickup and deposit because
of the upstream quick-move boundary. Desktop recovery uses Shift-click,
then discards the vehicle with its window open and verifies cleanup on
both sides. The planet selector opens with the publisher's command, visits
two successive pages and unwinds through Escape. It remains a native screen.

## Limits

These profiles use an integrated server. They do not fly through a dimension
transition, visit every planet, exercise every recipe or automation direction,
or establish performance in a complete modpack. The original commissioning
notes in [the design record](../ad-astra-all-targets.md) describe older add-on
builds and a different test fixture.
