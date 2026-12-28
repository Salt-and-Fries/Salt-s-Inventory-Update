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

## Drawer, HUD and native screen comparisons

| Target | Captured revision | Original | Desktop | Paired review |
| --- | --- | --- | --- | --- |
| Forge 1.20.1 | `6b8779c49` | [51917967264](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917967264) | [51917964014](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917964014) | [51918797083](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918797083) |
| NeoForge 1.21.1 | `6b8779c49` | [51917960530](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917960530) | [51917957049](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51917957049) | [51918794078](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918794078) |
| Fabric 1.20.1 | `145f11992` | [51918575525](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918575525) | [51918572566](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918572566) | [51919276870](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919276870) |
| Fabric 1.21.1 | `145f11992` | [51918569927](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918569927) | [51918566923](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51918566923) | [51919280309](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919280309) |

Each comparison covers 38 paired frames. The desktop adds two sensor drawer
states and a final world frame. Each Forge and NeoForge desktop passed 238
checks. The Fabric desktops passed 242, including a second port change after
a forced server block update while the sensor drawer remained open. Its
current client entry must change identity, keep the UP face on PUSH, advance
to PULL on the next click and reset to NONE. Each value is checked on both
sides. The coal generator switches from item input to energy before changing
and resetting UP.

The original sensor has no inventory area and draws the face buttons across
its own heading. `gis-gear` and `gis-face` show the SIU drawer below that
machine with six native faces and reset, leaving its list and toggle exposed.
The original and projected lander, coal apparatus and automated NASA bench
match pixel for pixel within their measured working areas. The NASA preview
and sensor comparisons include native hover overlays when the pointer rests
on a fin or list row. The older reports' solar alignment stopped two pixels
before the projected panel and overstated its difference. The follow-up
measurement includes the readout attached above the panel.

The [suit fixture](../../functional-tests/src/main/java/org/siu/fixture/AstraSuit.java)
equips a full suit, opens the radio and changes the displayed volume from 50
to 49 and back without selecting a station. It cancels the blank flag form
with Confirm disabled. It then checks the oxygen can in idle and armor charge
modes, including the server value. The combined can and suit HUD matches
across all 29,880 sampled pixels on all four targets. In the standalone suit
pair on 1.20.1 Fabric, the original player still holds a rocket behind the
gauges. Both clients show two oxygen bottles and 0.0%.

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

## Header and readout refinement

The paired captures revealed two legibility problems. The addon renders the
live sensor output and normalizer usage with dark gray lettering on dark
metal. Its 1.20.1 inversion checkbox does the same. During desktop capture
only, [the addon readout hook](../ad-astra/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/GiselleReadoutMixin.java)
and the legacy checkbox use the light header palette for this exact default.
The publisher retains all label translation, formatting, measurements and
updates. The ordinary native screens keep their original colors.

The previous desktop cropped the end of Automation NASA Workbench and
Gravity Normalizer(Deprecated). The [header renderer](../ad-astra/src/main/java/com/salts_inventory_update/compat/adastra/AdAstraClient.java)
fits the measured localized component between the left margin and the
first control. Titles that already fit retain their size. It limits
reduction to 80% and ellipsizes longer translations beyond that bound.

At `c55de8bb5`, all four desktops passed 242 checks with 41 captures each,
including the open drawer refresh. Reviewed `gis-invert` on
[Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919562684) and
[NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919559629),
`gis-automation_nasa_workbench` on [Fabric 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919565679)
and `gis-length` on [Fabric 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919570113).
Both full titles fit alongside the overflow and close buttons. The inverted
signal reads 15 and the widened field displays its updated energy cost.

The final paired reviews at `f9bfcb8b4` compare Forge [51921995317](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921995317),
NeoForge [51921998638](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921998638), Fabric 1.21.1 [51922003555](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51922003555) and
Fabric 1.20.1 [51922007815](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51922007815). In every pair, every changed pixel
in the measured signal and energy labels moved from dark to light
(728/728 and 464/464 in the edited states). The framebuffer recorded
`#2f2f2f` and `#dcd8e0`. Looking for the exact input RGB values in the
earlier comparison missed the change. The legacy checkbox brightened
548/548 pixels, and the newer checkbox retained its original palette.

The solar display, gear, and add-on oxygen and charge regions matched
pixel for pixel on all four releases. The suit HUD region matched on three.
On Fabric 1.20.1 the original player held a rocket over the sky behind
the two bottles, accounting for 4,192 differences among 15,872 samples.
Both bottles and the green 0.0% reading remain in their original positions.
The sensor's native hover tooltip covers part of the original list, so
the whole sensor panel cannot be compared by raw pixel count.

## Limits

These profiles use an integrated server. They do not fly through a dimension
transition, visit every planet, exercise every recipe or automation direction,
or establish performance in a complete modpack. The original commissioning
notes in [the design record](../ad-astra-all-targets.md) describe older add-on
builds and a different test fixture.

## Common Storage Lib 0.0.10

The 1.21.1 NeoForge and Fabric fixtures in [51919559629](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919559629) and [51919565679](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51919565679) match the audited 8421542 and 8421543 archives by SHA-512. Ad Astra 1.16.26 reads the library's `ValueStorage` in the energy widget and `CommonStorage` in the fluid bar, vehicle screens and oxygen overlay. Both clients captured the oxygen distributor and loader, solar panel, fuel refinery, rover, rocket and worn gear. See the corresponding comparisons at [51921998638](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51921998638) and [51922003555](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51922003555).

The library supplies storage and slot wrappers. It does not register a player-facing menu. These consumers own the artwork, item movement and server state. The checks above cover actual consumers, without claiming a transaction for every optional energy or fluid provider.
