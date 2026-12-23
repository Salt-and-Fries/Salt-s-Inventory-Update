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

The layout unit case [51246737686](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246737686) passed at `ab23fb91`. These first openings
establish geometry, visibility, close and reload. Priority entry, upgrades and
server-side row identity after fast edits require the extended interaction case.

## Dank Storage

| Minecraft and loader | File | Original | Desktop |
| --- | --- | --- | --- |
| 1.20.1 Forge | 7300650 | [51241511266](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51241511266) at `b46a6273` | [51247261445](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51247261445) at `dfde9182`, 109 checks |
| 1.20.1 Fabric | 7300644 | [51242930625](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51242930625) at `cf8a28a8` | Pending |
| 1.21.1 NeoForge | 7539725 | [51240976923](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240976923) at `2184932c` | [51247266574](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51247266574) at `dfde9182`, 112 checks |
| 1.21.1 Fabric | 7539722 | Pending | Pending |
| 26.1.2 NeoForge | 9262867 | [51242181819](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51242181819) at `c3a951db` | [51246581961](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51246581961) at `44bbae6b`, 112 checks |
| 26.1.2 Fabric | 9262860 | Pending | Pending |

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

## Remaining acceptance

Keep the rows open for the extended interactions, full-pack sessions, unusual
GUI scales, long translations, concurrent players, reconnects and restart
persistence. None of these runs measures relative frame time or memory.
The Titanium cases cover its Functional Storage consumer only.
