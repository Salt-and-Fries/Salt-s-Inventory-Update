# Railcraft Reborn

Railcraft menu handling lives in `compatibility/railcraft`. Both packs use their own locked file, 10306477 (1.2.19) on ATM10 and 10306839 (1.4.15) on ATM11. The Forge 1.20.1 fixture pins 8044082 (1.1.11). See [QA definitions](../../qa/atm/railcraft.py) for concrete routes, IDs and file selection.

## Preserved behavior

The 38 menu IDs in `RailMenus` map to 23 station routes, 11 vehicle routes and 10 formed structures on each NeoForge release. The Forge release lacks the three stationary steam engines and cargo and diesel vehicles. Several variants use the same menu with different slots and art. Each profile opens a real vehicle or placed block and checks its own menu. The structures form by placing the complete pattern and waiting for membership before use.

* Native opening retains the menu's entity or position lookup, its own transfer logic and live permissions. Locomotives have their own continued-validity rules. They are closed before removal. Other vehicles exercise invalidation by removal.
* The machine area stays intact while SIU supplies the title, frame and player inventory. Rail routing locks cross into the title row. Maintenance toggles and the steam turbine usage gauge extend into the inventory caption row. Each is explicitly retained. A fixed cut along the inventory caption clipped multiple slots in [51359321235](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51359321235) and the tank car in [51361738147](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51361738147). The hosted checks now include complete cell bounds and side-by-side review of the lower controls.
* Native fluid and energy widget changes address one open menu ID and expected type. The client index drops the type on close and holds no menu references. Each station profile changes a tank after opening and checks the 2,000 mB update. The detector button changes the active filters on the server.
* Phantom slots remain virtual. The optional JEI sample handler checks the live session, visibility, active phantom slot, stack and placement validity, spectator status and empty cursor. Forge binds JEI's drag target to the actual owning screen. The separate JEI profile checks cancellation, a sample dropped into the loader, the server-side result and ordinary recipe access. The station, vehicle and structure profiles run without JEI.
* Signal boxes, track settings, tickets and routing books remain standalone publisher screens. The `railedit` profile checks opening, editing, saving, escaping and reopening the same block or held item.

## Hosted evidence

IDs below link to the hosted evidence. The desktop checks ran independently on the indicated releases. The originals load no SIU.

| Scope | Forge 1.20.1 | NeoForge 1.21.1 | NeoForge 26.1.2 |
| --- | --- | --- | --- |
| Stations and tracks, original | [51361128563](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51361128563) | [51361120284](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51361120284) | [51360431094](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51360431094), detector crash |
| Stations and tracks, desktop | [51361112296](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51361112296) | [51361097077](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51361097077) | [51363861742](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51363861742) |
| Carts and locomotives, original | [51360417244](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51360417244) | [51360409790](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51360409790) | [51360424440](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51360424440) |
| Carts and locomotives, desktop | [51363871184](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51363871184) | [51363888895](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51363888895) | [51363881135](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51363881135) |
| Fleet comparison | [51365687445](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51365687445) | [51365695195](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51365695195) | [51365703661](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51365703661) |
| Loader with JEI, desktop | [51363852752](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51363852752) | [51363836644](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51363836644) | [51363843750](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51363843750) |
| Structures, original | [51363002021](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51363002021) | [51362983212](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51362983212) | [51365033357](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51365033357), turbine crash |
| Structures, desktop | [51365018039](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51365018039) | [51365010166](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51365010166) | [51365025760](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51365025760) |
| Structures comparison | [51366338428](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51366338428) | [51366346909](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51366346909) | Reviewed nine original captures directly |

Station desktops at `e2a1c667` (Forge and ATM10) and `701909ab` (ATM11) passed 217 and 247 checks respectively. Fleet and JEI checks ran at `701909ab`. Structure desktops at `aedbd459` passed 142 checks per version. Visual comparison confirmed that the smaller bodies retain the original gauges, labels, controls, slot groupings and locks. The two-state locomotive controls can appear in either order between launches because the publisher iterates its supported mode set. Each button stays associated with its original mode.

### Two original 26.1.2 renderer failures

1. The item detector draws a plain fill through a textured pipeline that requires UV0. Original [51358263926](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51358263926) failed in that branch. Original [51360431094](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51360431094) opens it last to preserve the other station captures and still fails. The 26.1.2 adapter uses a solid fill at that call site. It also supplies missing label alpha on the affected screen methods. The desktop capture shows the restored controls and tested filter transition.
2. The turbine fails while rendering the assembled machine before the original menu can open. In [51362991829](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51362991829) and [51365033357](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51365033357) the renderer requires an unbound Sampler0. The 26.1.2 fix uses the position/color/lightmap pipeline matching the supplied vertices and texture bindings. The last original run retained the other nine structured cases. For the turbine, the two earlier releases supply the working original references. All three desktop runs reached the rotor slot, output and usage gauges.

The original failures remain failures. Equivalent original screenshots are unavailable for those two routes. These are focused integrated-world checks. They do not establish long-running train behavior, all recipes, full-pack resource overrides or dedicated-server performance.

## Void Chest and accidental disposal

Railcraft Reborn 1.2.19 and 1.4.15 register `railcraft:void_chest`.
The 1.20.1 Forge release 1.1.11 has no such block. The block exposes
a vanilla 27-slot chest menu and clears deposited items every eight
ticks. SIU previously treated it like an ordinary barrel. The initial
26.1.2 desktop pilot [52029164922](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029164922) reported both client and server
balance failures after Shift+Sort. The first attempts also exposed
a setup issue. Breaking the control barrel could spill its contents
into the next case ([52029157795](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029157795), [52029168782](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029168782)). The fixture now
checks the closed barrel's exact stock, then clears it before replacement.

The [registration](../railcraft/src/main/java/com/salts_inventory_update/compat/railcraft/RailMenus.java)
uses the actual registered block and the server menu's backing block
entity. The [shared chest policy](../../docs/markdown/desktop_window_api.md)
sends the resulting role with the opening snapshot. No client-side
world lookup, title or menu-size test identifies a disposal menu.
The original lid counter also examines open SIU sessions belonging
to this player during periodic rechecks.

| NeoForge target | Original | SIU at `bd600ece6` |
| --- | --- | --- |
| 1.21.1 | [52029161458](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029161458) at `fd434a748` | [52033340649](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033340649) |
| 26.1.2 | [52030619455](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030619455) at `8affcfad6` | [52033343905](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033343905) |

Both originals captured three frames. Both desktops passed 76 checks
and captured four frames. The two `void-chest` comparisons retain
three complete rows of nine slots and the original title. The desktop
omits storage controls and opens the player inventory separately.
Shift+Sort leaves five emeralds with the player. A direct bulk request
listing the same destination leaves five diamonds with the player.
Both operations deposit their stacks into a same-size ordinary barrel.
A directed transfer of four apples and a pointer deposit of three
cobblestone in the last cell still dispose of them. The barrel retains
all four stacks. The lid stays open with one viewer through multiple
recounts and closes with zero viewers.

## Standalone editors

[RailEditors](../../functional-tests/src/main/java/org/siu/fixture/RailEditors.java)
uses a held item, a crowbar on a track or an empty-hand interaction on a
block. It clicks controls in the publisher's own screen and checks the
block entity, block state or item on the server after saving. It then
reopens the same source, checks the value on the client and verifies
that a subsequent Escape leaves the saved result intact. The player
keeps the inventory menu and an empty cursor throughout.

* Train detector size, signal capacitor delay, launcher force, embarking
  radius, default signal aspect, analog range, receiver actions and the
  switch motor trigger all change through their original controls.
  NeoForge additionally covers delayed locking and messenger tracks.
* The Golden Ticket opens Help and saves `Dest=Quarry`. The book
  visits Help and the title editor before saving and reopening a page.
  On 26.1.2 the Help and title screens have separate lifetimes.

On 26.1.2, [52050762419](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52050762419) and [52050759230](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52050759230) at `7bbe35614` produced 40
original and 41 SIU frames, with 153 SIU checks. In [52051715124](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051715124) the
analog range remains `2-4`, the launcher retains force 6 and the
signal controller reopens with Blink Yellow. The book retains its
blue frame, winding page corner, page indicator, Help text and Back
button. The Messenger Track's Action Bar caption scrolls through the
same narrow area in both captures, at slightly different phases.
These editor checks are independent of the two failed upstream
renderer cases above.

### Names after page revisions

The editor tests now also discard `Dest=Depot` on a Golden Ticket and
check that reopening still shows `Dest=Quarry`. The Routing Table Book
is named `Mining`, saved, reopened and edited to `Dest=Quarry2`.
The original Forge [52054199348](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054199348) and 1.21.1 [52053067341](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053067341) lost the name
when saving the revised page. Both older editors initialize the title
to a blank string, then include that string even in a page-only save.
On 26.1.2 the separate page editor writes an absent title directly
to the local component and the packet. This lost the name with SIU
in [52053057729](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053057729), as did [52053064103](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053064103) on 1.21.1. The 26.1.2 reference
[52053060696](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053060696) stopped earlier because the Help flag had changed and
the field was still hidden. The driver waits for the next visible
ticket field as well as the flag. The rerun [52055025623](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52055025623) at `f365ad2af`
then reproduced the same upstream failure as Forge and 1.21.1. The
server reported a plain Routing Table Book after saving `Dest=Quarry2`.

The client correction reads the saved title from the Forge item tag
or NeoForge book component. Versions 1.1.11 and 1.2.19 prefill the
existing title and move its caret to the end. Version 1.4.15 preserves
the name during page saves and initializes its separate title editor
with the name on the held book. Each publisher retains its own save
button, message, item checks, author selection and server storage.

At `eafdbf394`, [52054202638](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054202638) on 1.21.1 and [52054205866](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054205866) on 26.1.2 each
passed 179 checks and captured 47 frames. The reopened title is Mining
with the author below, the same blue bound page and the same Back, Help
and Done controls as in the original naming screen. The final server
read after Back and Escape still requires the new page and the old name.

Forge SIU [52054196151](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054196151) on `eafdbf394` passed 157 checks with 41 frames.
The reopened `Mining` title, author, Help and button row match the
initial naming view of [52054199348](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054199348), down to the blinking caret.
