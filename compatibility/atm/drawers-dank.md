# Functional Storage, Titanium and Dank Storage

The runs below are GitHub Actions gameplay cases. Each original starts without SIU.
Each desktop run uses the same upstream files with SIU. The Forge clients run in
the remapped development namespace. They leave production mapping checks open.
See [the drawer lock selections](../../qa/atm/drawers.py) and [the bag lock selections](../../qa/atm/dank.py)
for version and hash selection. A comparison on one loader does not cover another.

## Functional Storage on Titanium

| Minecraft and loader | Storage / Titanium file IDs | Original at `d75a6a4d` | Desktop at `ab23fb91` |
| --- | --- | --- | --- |
| 1.20.1 Forge | 5169765 / 9441193 | [51244212821](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51244212821) | [51246743287](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246743287), 142 checks |
| 1.21.1 NeoForge | 8459097 / 9917135 | [51244219039](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51244219039) | [51246748380](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246748380), 160 checks |
| 26.1.2 NeoForge | 9896865 / 10306885 | [51244224601](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51244224601) | [51246754700](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246754700), 160 checks |

The probes aim at the body of a real placed block. The front consumes ordinary
inventory actions. Controllers require sneaking. The captures include one, two
and four storage faces, liquids, framed and compacting variants, both controllers
and Ender drawers. Modern versions add a framed fluid variant and the Armory
Cabinet. The 1.20.1 Armory has no corresponding menu. The ATM11 pack actually
loads Storage 1.6.6, so the fixture follows that build.

The automatic desktop on 26.1.2 in [51244544737](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51244544737) exposed a second Armory title
and left large empty areas above the controller and Ender controls. The
[dedicated matcher](../functional-storage/src/main/java/com/salts_inventory_update/compat/drawers/DrawerClient.java)
uses the provider of Titanium's shared `addon_container`. The other providers
still follow their own eligibility rules. Compare the following frames.

* `drawer-oak_1`, `drawer-framed_4`, `drawer-fluid_4` and
  `drawer-compacting_framed_drawer` retain the original front, upgrade banks and
  labels. The player inventory is separate. The live priority field exists on
  modern drawers.
* `drawer-ender_drawer` retains the dark front on 1.20.1 and 1.21.1. The
  publisher removed it in 26.1.2, where the utility wells sit beside priority.
* `drawer-storage_controller` has four Range wells before 26.1.2 and four
  Storage wells plus priority on 26.1.2. Older narrow titles in the first
  desktop captures can read “Storage…” or “Framed …”. The subsequent layout
  uses the measured title to center the controls within nine columns.
* `drawer-armory_cabinet` keeps all 32 cells, the entire track and one search
  field. The desktop query sends the complete value because the original
  clear, append and scroll messages can arrive during a pending menu action.
  The scoped channels call the original filter and row setters. Only successive
  edits on the same channel can supersede each other.

The layout cases [51246737686](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246737686) and [51248845240](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248845240) include the compact Ender
variants, long controller names and exact inverse hits across the Armory.

The extended runs place a copper upgrade in the first Storage well. The
NeoForge cases also enter priority 47, type `sword` in the Armory, scroll
40 matches to the bottom, pick up the unique diamond sword from backing slot
9 and put it back. They check the cursor, backing inventory and server view.
Compare `drawer-oak_1-upgraded`, `drawer-oak_1-priority` and
`drawer-armory_cabinet-scrolled`.

| Minecraft | Original at `3b1ca4d4` | Desktop at `99a739d3` |
| --- | --- | --- |
| 1.20.1 Forge | [51248765099](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248765099) | [51250723227](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250723227), 147 checks |
| 1.21.1 NeoForge | [51248769808](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248769808) | [51250728328](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250728328), 176 checks |
| 26.1.2 NeoForge | [51248774676](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51248774676) | [51250734436](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250734436), priority failed |

The 26.1.2 capture shows an unfocused field with the original zero. Titanium
4.0.19 now offsets absolute positions using the current screen, which is
the desktop while hosted. A widget can resolve only its own screen during
an active callback. The other releases keep their existing local hit tests.
Run [51253309931](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51253309931) at `c570556e` passed 176 checks. Its focused priority
field shows the same `047` as the original, and the server stored 47.

### Reopening and pointer boundaries

The upgrade tests now close each oak drawer, reopen it by clicking the actual
block, and recover exactly one copper upgrade through the separate inventory.
Forge 1.20.1 original [52088189336](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088189336) and desktop [52088186161](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088186161) at `7a67ccaa4`
passed with 157 desktop checks and 18 frames. In [52089577814](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089577814) the entire
316 × 142 region covering the oak front, labels and both banks of wells
matched the original exactly after reopening.

The Armory in 1.5.8 and 1.6.6 draws 32 wells from (7, 18), but its wheel
rectangle starts at (8, 29). The center of the first sword misses the
rectangle. The original runs [52088182872](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088182872) and [52088176022](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088176022) and the SIU runs
[52088179440](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088179440) and [52088172584](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088172584) stopped there. The [hosted wheel correction](../functional-storage/src/neoforge/java/com/salts_inventory_update/compat/drawers/mixin/ArmoryScreenMixin.java)
anchors both edges to the actual first slot minus its border while keeping
the publisher's row calculation. The reference cases [52089615335](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089615335) and
[52089622806](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089622806) require that original miss, then exercise the wheel over row two.

The final NeoForge pilots at `0b6a824df` passed 221 checks with 25 captures each.
The seven wheel probes include the first row center, opposite corners, both
clamps and the old strip at x=151. The server verifies the row after each
event. Shift-click withdraws the unique sword. Clearing the query exposes the
empty ninth backing index. Opening Inventory sets it as the transfer target,
so the probe then clicks the Armory's focus control before the return.
Reopening shows the sword at row two, column two with the axe and all other
items intact, including those outside the viewport. Both comparisons measured
zero differing pixels across the grid and scrollbar in filtered, scrolled and
reopened states and across the reopened oak drawer and upgrade wells.

| NeoForge | Desktop | Comparison |
| --- | --- | --- |
| 1.21.1 | [52091198757](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52091198757) | [52092085172](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092085172) |
| 26.1.2 | [52091202586](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52091202586) | [52091957649](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52091957649) |

## Industrial Foregoing and Industrial Foregoing Souls

[The machine inputs](../../qa/atm/industrial.py) use the same Titanium builds
as the corresponding drawer runs. Industrial Foregoing and Souls use files
7949862 and 5240383 on Forge, 9917947 and 7441306 in ATM10 and 10412926 and
10285472 for the optional 26.1.2 ports. The two NeoForge machine JARs are
also compile-only dependencies for their public `ClientConfig` donation flag.
Forge has no such switch or tab. ATM11 supplies Titanium alone.

The original 1.21.1 run [51250492782](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51250492782) shows the 64 machine forms. Preserve
the gauges, recipe and process art, colored slot wells, item and fluid side
buttons, redstone controls and status lines. The purple augments attach
on the right. The separate bucket strip with two wells and an arrow moves
beside them, keeping the original relationship without hanging below the
frame. The side selector replaces the original player wells while open.

Ordinary structural detection rejects a Mycelial Reactor with no machine
slots and a Fluid Laser Base with an output well below the player's top row.
Explicit machine geometry therefore applies only to the registered Titanium
machine and generator providers and the Souls laser base. The shared menu
type still uses normal eligibility on unrelated items and drawers. A server
handler for the entire type would take over the original opening writer.

## Dank Storage

| Minecraft and loader | File | Original | Desktop |
| --- | --- | --- | --- |
| 1.20.1 Forge | 7300650 | [51955249420](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955249420) at `335790b56` | [52025960422](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025960422) at `79e45ab74`, 134 checks |
| 1.20.1 Fabric | 7300644 | [51257884652](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51257884652) at `43fe61109` | [52025963639](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025963639) at `79e45ab74`, 134 checks |
| 1.21.1 NeoForge | 7539725 | [51955252919](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955252919) at `335790b56` | [51955242282](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955242282) at `335790b56`, 151 checks |
| 1.21.1 Fabric | 7539722 | [51955256310](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955256310) at `335790b56` | [52024112919](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52024112919) at `946ab659c`, 151 checks |
| 26.1.2 NeoForge | 9262867 | [52026320898](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026320898) at `4219ccde0` | [51955246014](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955246014) at `335790b56`, 151 checks |
| 26.1.2 Fabric | 9262860 | [51955260096](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955260096) at `335790b56` | [52024116507](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52024116507) at `946ab659c`, 151 checks |

Use each portable tier in survival. On tier one open the inventory and focus the
bag before shift-clicking the two player stacks. Hover a player slot, press the
bound lock key and confirm no bag slot is reserved. Hover the 97 stone in slot
zero and press the same key. After using the sort controls, close, insert the
bag into an empty dock and open the block empty-handed. Verify the server
still owns 97 stone and the filter and that the equipped item is unlocked.

* `dank-1` through `dank-7` retain the native toolbar, wells, frequency field
  and Save control. The player label and wells live in SIU's player window.
* `dank-count`, `dank-ghost` and `dank-dock` show the publisher's compact
  quantity, red reserved well and original lock hint. The desktop sends ghost
  deltas to the exact menu, including a clear when a lock is removed.
* `dank-config` and `dank-auto` preserve modern sorting direction and auto
  sort controls. The original 1.21.1 drawer has a large unused background.
  The 26.1.2 original draws both buttons over the world. A later revision
  frames only the two buttons with native bevel and divider strips. Legacy
  clients only have inline Sort.

The early desktop runs [51240991423](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240991423) and [51240987106](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240987106) exposed missing held-item
protection. Keeping automatic menu ownership fixed the lock. The real transfer
test then exposed keyboard focus moving to the player window. In [51244402045](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51244402045)
and [51244407378](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51244407378) the lock failed even while pointing at a bag slot. The
attachment now checks the actual menu and hovered slot, leaving all other
menus and ordinary controls alone. Fabric 1.20.1 required Forge Config API
Port after [51241516397](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51241516397) failed to resolve IConfigSpec.

The expanded scenario clicks the frequency lock twice, enters an unavailable
frequency and saves. The storage and cursor must remain unchanged. With
Auto Sort off, draining both stacks leaves an empty locked well. Unlock it,
enable Auto Sort, reserve the refill and drain it again. Upstream rebuilds
the locks for occupied stacks only, so the last empty filter now disappears.
Compare `dank-frequency-unavailable`, `dank-empty-filter` and `dank-auto-clear`.

On 26.1.2 NeoForge, [51249775459](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249775459) established the original. Run [51249780162](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51249780162)
lost focus in the editor because the invisible last pixel of its hitbox was
cropped. Retaining the entire widget and masking the neighboring inventory
edge passed 141 desktop checks in [51252282634](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51252282634) at `602b91fd`. The layout
test [51251559754](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51251559754) independently checks the complete editor geometry.

Forge 1.20.1 run [51254610135](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51254610135) at `32e8d473` passed 124 checks. The Fabric
release on the same Minecraft version extracts the entire oversized stack
through a vanilla slot. Initial SIU [51254621360](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51254621360) and original [51256284689](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256284689) both
failed the 64-item cursor expectation. Compare `dank-cursor` in [51257884652](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51257884652)
and [51257890062](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51257890062) at `43fe6110`. Both show all 97 stones in hand. Depositing
64 leaves 33 on the cursor, then the second destination consumes the rest.
Other loaders continue to require two separate dock extractions. Server
checks require both returned stacks, no remaining contents and no held item.

Both 1.21.1 clients passed 141 checks in [51257236921](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51257236921) and [51257242227](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51257242227) at
`19a1caab`. The settings panel now stops at the bag bevel and keeps its
original Sort and Auto Sort controls. Fabric 26.1.2 desktop [51254626916](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51254626916)
passed the same interaction sequence. Its updated original
[51955260096](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955260096) and desktop [52024116507](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52024116507) show the same Ascending
and Auto Sort ON state, the 97-stone lock hint and the unavailable entry.
The left tray fits both native buttons without the original 1.21.1 panel's
extra background. The 1.21.1 NeoForge pair also shows the original
Descending and Auto Sort ON state before clicking either button.

The paired Fabric reviews [52026356357](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026356357) on 1.21.1 and
[52026360045](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026360045) on 26.1.2 each matched 19 labels. In the 1.21.1
dock comparison, the original and desktop show one stack on the cursor,
then 64 and 33 in the first two player cells with a translucent filter at
the top left of the empty bag. In the 26.1.2 comparison, Auto Sort changes
from OFF to ON and the direction from Descending to Ascending. The lock
tooltip clears the two settings buttons on the left.

The refreshed comparisons for 1.20.1 Forge [52027007208](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027007208), 1.21.1
NeoForge [52027013739](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027013739) and 26.1.2 NeoForge [52027373911](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027373911) each pair the
`dank-dock` and `dank-cursor` frames. A paired capture documents the
bag and cursor state. The save and reconnect assertions run separately
in the desktop session.

### Save and reconnect

The standalone desktop first closes normally and verifies the source is
released. It then reopens the same item, checks its live source lock,
disconnects with the window open and rejoins the same save. Require the
same player, a second server handshake, no stale menu, no item lock or
cursor and exactly one bag. Dock that surviving bag. Both sides must
still see 97 stone and the reserved first cell before extraction.

On release 16, [51955238363](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955238363) showed all 97 stones in the dock
after rejoin but no reservation. The [52024105253](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52024105253) Forge and
[52024109288](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52024109288) Fabric probes compared the live inventory's serialized
state with `CDankSavedData` *before* disconnect. Both had the right
physical item count but an empty saved `GhostItems` list. The upstream
sort writes each physical stack before restoring the matching filter.
The final filter update has no corresponding save. The
[1.20.1 menu hook](../versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/DankGhostMixin.java)
now calls the publisher's change notification once after sorting in an
open desktop session. The probe checks the publisher's stored value
against the live snapshot before shutdown and after restart. It never
writes the snapshot back. At `79e45ab74`, both
[52025960422](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025960422) (Forge) and [52025963639](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025963639) (Fabric) passed all
134 checks. The reopened dock retained both the count and the reservation.

After the protocol 7 opening change, [26.1.2 NeoForge at `bd600ece6`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033334322)
passed 151 checks and captured 20 frames. Both client and server accepted
the reopened bag. The dock retained the stock and reservation, returned
the cursor stack and saved Auto Sort. All seven tiers released their
inventory locks on closure.

## Remaining acceptance

The focused restart scenario covers one integrated-server player. Full
pack sessions, unusual GUI scales, long translations and concurrent
players need separate evidence. These runs do not measure frame time or memory.
See [Industrial Foregoing](industrial.md) for the other Titanium providers
and the ledger for current target-specific results.
