# Industrial Foregoing, Industrial Foregoing Souls and Titanium

[The fixture list](../../qa/atm/industrial.py) identifies each hosted block and
tool. Both clients open a real placed block or use the held item. The reference
launch excludes SIU. Each desktop launch includes Core and Compatibility. The
Forge jobs use remapped development dependencies. Production Forge still needs
a release-namespace check.

| Target | Industrial Foregoing / Souls / Titanium CurseForge file IDs | Scope |
| --- | --- | --- |
| 1.20.1 Forge | 7949862 / 5240383 / 9441193 | Standalone dependency set, includes black hole storage |
| 1.21.1 NeoForge | 9917947 / 7441306 / 9917135 | Exact ATM10 8.8 versions |
| 26.1.2 NeoForge | 10412926 / 10285472 / 10306885 | Standalone beta ports with ATM11's Titanium |

The audit catalogue listed Titanium 9627555 and Souls 6235883 on 1.21.1 and
Titanium 9341907 on 26.1.2. The probes use the actual pack selections above.
The beta Industrial Foregoing modules are absent in the normal ATM11 profile.

## Machines and generators

Titanium uses `titanium:addon_container` for unrelated providers. A generic
check for slots above the player inventory missed machines with no physical
upper slots and machines with fluid-container wells beside the hotbar. The
first 1.21.1 desktop pilot [51250498017](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250498017) exposed the missing windows.
[TitaniumWindows](../titanium/src/main/java/com/salts_inventory_update/compat/titanium/TitaniumWindows.java)
checks the precise provider before accepting native geometry. Other providers
keep their own registration or the normal structural test.

[IndustrialLayout](../titanium/src/layout/java/com/salts_inventory_update/compat/titanium/IndustrialLayout.java)
uses native GUI coordinates. Keep the whole upper panel through y=98. Move the
bucket input, arrow and output together beside the augment rail. Leave off the
player inventory and the empty hotbar plate. Show the six-sided controls only
while Titanium temporarily replaces the inventory. Preserve the donation
setting in NeoForge. On the two enchantment machines, move the info button
out of the publisher title and above redstone. A separate region owns clicks
and tooltips at the new position.

| Target | Original | SIU | Checks and comparison |
| --- | --- | --- | --- |
| 1.20.1 | [51260132841](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260132841) | [51264308435](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264308435) at `f5a6e6c7` | 583 checks and 79 frames. Includes Black Hole Unit, Tank and Controller. |
| 1.21.1 | [51260595598](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260595598) | [51264302981](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264302981) at `f5a6e6c7` | 547 checks and 74 frames. Includes MIFA and tint checks. |
| 26.1.2 | [51255998137](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51255998137) | [51256003248](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256003248) at `07980fc9` | 541 checks and 72 frames |

Both NeoForge clients cover 64 forms, including the Souls laser base. Compare
`industrial-dissolution_chamber-sides`, `-top` and `-upgraded` against the
same upstream version. The fixture changes redstone from IGNORE to NO_REDSTONE,
sets only the input's TOP face to PUSH, exits the selector and installs the
speed add-on. Server checks inspect all six sides and the installed stack.
On Forge, [51257248176](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51257248176) exposed an invalid synthetic speed add-on. The authentic
tier-one recipe includes `TitaniumAugment.Speed = 2.0f`. The fixture now uses
Titanium's own writer and verifies the type before pickup. The gameplay checks
continue to require a real click and a matching server slot.

The two enchantment help frames show the translated tooltip above the right
control. The Soul Laser Base retains its lens indicator, arrow, large gauge,
side selector, redstone button and augment rail on both releases. The focused
input ring needed one more row at y=14. The layout unit [51258497996](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51258497996) at
`c8104545` covers this adjustment. The Forge and ATM10 clients at `f5a6e6c7`
also show the complete ring.

The Forge and ATM10 Mycelial Generators previously left a white rectangle on
the captured surface. IF sets a color blend function which changes the alpha
of the otherwise opaque machine. Keep the original color factors and use
source-over alpha during the generator background draw on a hosted target.
The desktop evidence above shows the full generator family with its original
gray panel, tinted slots and gauges. A pixel check on the Furnace generator
protects against an opaque white overlay returning.

MIFA files 5849860 and 6288756 extend Titanium's augment system. The two
`f5a6e6c7` clients installed a recipe-equivalent tier-three Processing augment
alongside Speed. The tooltip reads `Processing: x4.0` in the second socket.
Check both player and machine inventories after the click. This exercises
the native item, component or NBT and tooltip path. The powered probes below
use the same Processing item. The other tiers share that socket and have no
separate screen. Their multipliers were not measured.

## Powered production and soul collection

[IndustrialCycle](../../functional-tests/src/main/java/org/siu/fixture/IndustrialCycle.java)
supplies energy and a live target. The machines advance on normal server ticks.
The isolated clients place the blocks and operate their actual menus.

| Target | Original | Desktop | Visual comparison |
| --- | --- | --- | --- |
| Forge 1.20.1 | [52088699481](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088699481) at `1027a7305` | [52088696093](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088696093) at `1027a7305`, 634 checks and 88 frames | [52089890723](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089890723) |
| NeoForge 1.21.1 | [[52085889191](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085889191)](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085889191) at `223fe48bb` | [52087217002](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52087217002) at `b16190b2a`, 598 checks and 83 frames | [52088169137](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088169137) |
| NeoForge 26.1.2 | [52086150812](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52086150812) at `3c9bebce5` | [52086146680](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52086146680) at `3c9bebce5`, 589 checks and 80 frames | [52087518862](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52087518862) |

* Five bucket clicks deliver 3,000 mB of latex and 2,000 mB of water. All five
  empties return to the player. With 2,000 FE, the Latex Processing Unit runs
  one 100-tick cycle. The tier-three MIFA augment produces four Dry Rubber
  and empties both tanks. The 26.1.2 port without MIFA produces one and retains
  2,250 mB of latex and 1,500 mB of water. The player takes the full output.
  The 26.1.2 original rejects each gauge click and needs that same bucket used
  on the block. The [Titanium bucket fix](sushi-go-crafting.md#2612-beta-behavior)
  enables the publisher's cursor exchange from the SIU window.
* A blue lens, a Warden and four correctly oriented drills exercise the live
  Soul Laser Base. Each drill spends 5,000 FE and points at the same base.
  One cycle takes four health and stores two souls. The player recovers the
  only lens while both souls remain. The fixture removes the target and drills
  and restores the original difficulty.
* The paired views retain the bar, lens, processor arrow, all nine outputs and
  colored controls. The detached player inventory clears the bucket and upgrade
  rails. The measured static regions match exactly on all three targets. Preserving
  the opaque well under the 1.21.1 fluid sprite removes the extra sky tint seen
  in [52085885625](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085885625). The maximum mean channel difference in the animated water
  sample is 0 on 1.20.1 and 1.21.1 and 1 on 26.1.2.

## Infinity equipment

The server creates an optional harness for the six standard tools and a
dedicated backpack menu with a direct harness. The client decodes both into
Titanium's basic container. Read the exact live stack from the harness, check
the seven item classes and let Core own its physical inventory slot for the
session. The six tools share their full upper control panel, including the
Trident's last channeling switch. The backpack keeps all 32 authored virtual
cells and its two rails. The left fluid rail extends below the body and
includes its exposed inner edge.

1.21.1 original [51255154941](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51255154941) and SIU [51257449935](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51257449935) at `7ac27fb1` cover the
seven main-hand opens, captured menu and slot protection through close. The
first SIU backpack showed a stray line below the switches. The switch rail
uses the 84-pixel Titanium plate. Only the fluid rail uses 160 pixels. The
expanded original [51257895298](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51257895298) toggled charging on the drill and backpack,
deposited 13 stone, hovered the filled cell and withdrew the same stack.
Desktop [51258487544](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51258487544) at `c8104545` passed 124 checks. The paired frames
show matching charging state, all 32 cells, the intact tall fluid plate,
the corrected short switch panel and the 13-stone Void/Refill tooltip.
Server checks inspect all 32 backing cells and the player inventory.

Forge 3.5.22 initializes the drill's charge flag during crafting. A bare
admin-created stack has no such tag, and both [51269919186](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51269919186) and [51269913820](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51269913820)
failed to pause charging. The fixture now uses the publisher's
`createStack(0, 0, false)`, which runs the same initializer as crafting.
Original [51271480519](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51271480519) and SIU [51271473951](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51271473951) at `107a4bce` show the red X
and disabled message, followed by the original enabled state. The SIU run
passed 276 checks and captured 32 frames. The uninitialized command stack
is a separate upstream edge case and remains outside this pass.

## Conveyor and transporter

Seven conveyor upgrades and three transporter connectors use distinct custom
controls on two menu types. The fixture aims at the selected upgrade's actual
voxel shape. On a transporter the center toggles direction, so use a visible
rim. After the click, compare the menu facing to the installed part. The
title comes from the exact publisher key for that upgrade and follows the
current language resources.

ATM10 [51264286740](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264286740) at `f5a6e6c7` opens all ten controls, tests the
splitter ratio in both directions and toggles whitelist and regulated mode.
Desktop [51261298910](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51261298910) at `6f0f0586` passed 270 checks before ghost copy
was added. Both runs include actual placement of the Infinity Backpack and
charging toggles while placed.

The expanded ATM10 check [51270103440](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51270103440) at `f4aeeb37` passed 290 checks,
including immediate ghost copy and clear on both transporters and conveyors.
The Forge and ATM10 extraction panels showed a truncated upgrade name.
Center the original body within a wider canvas when needed and place the
augment plate at the adjusted edge. Forge also has a title-row information
button listing installed addons. Preserve it beside the whitelist switch
on the item, fluid and world transporters. NeoForge uses an augment rail
instead. The 26.1.2 machine rerun [51270109445](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51270109445) at `f4aeeb37` passed
542 checks with the active outline and original colored gauges intact.

The 26.1.2 beta shipped a stale connector map. The original
[51261915416](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51261915416) missed an installed part, then [51264292068](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264292068) showed no live
filter after real item placement. The server had changed the connector, but
Titanium's annotated block update omitted the unannotated Transporters map.
Use the block's own full update tag. Reconcile only client connectors that
were removed or replaced and retain each matching part for its open menu.
Original [51266126074](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51266126074) at `601148c7` reproduces both stale frames and
requires the client to catch up after leaving and reentering the chunk.
Compare `transporter-item-ghost-reloaded` and `-cleared-reloaded` to
SIU [51264297648](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264297648) at `f5a6e6c7` (292 checks, 35 frames). The desktop
must show the ghost and clear immediately, retain the carried item, return all
13 stone to the inventory and reflect replacement and removal without travel.
Its body keeps the original five-by-three filter and buttons in place and
the hover shows the native count adjustment hint. A second ghost test covers
the separate conveyor extraction upgrade.

The paired Forge reruns at `6b52dacb` show the information button listing
“No Addons” in the original [51274112178](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51274112178) and desktop [51274106527](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51274106527).
The 279 desktop checks include all three information tooltips, drill pause
and resume, ghost counts, clear actions and item return. Comparing
`conveyor-extraction` in that desktop run and ATM10 [51274118293](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51274118293)
(290 checks) shows the full name beside the compact window controls.
The same revision passed 542 machine checks in 26.1.2 [51274123967](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51274123967).

## Acceptance still open

Keep the production Forge namespace, full-pack integration, long translations,
small windows, sustained operation, inventory movement under contention,
world transitions and dedicated-server sessions visible. These isolated runs
provide no frame-time or memory comparison.
