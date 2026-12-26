# Sophisticated Storage tanks and mobile storage

The ATM10 and ATM11 inventories missed a stationary tank menu and two families
of entity menus. Opening a barrel on a minecart, donkey or Create bearing
can produce a different menu type, source and settings packet from a placed
barrel. These routes live in Compatibility and use the host's installed
Sophisticated Core, Storage and optional add-on classes.

## Releases inspected

| Minecraft | Loader | Sophisticated Core | Storage | In Motion | Create Integration |
| --- | --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [1.5.50.2543](https://www.curseforge.com/minecraft/mc-mods/sophisticated-core/files/10466961) | [1.5.32.2285](https://www.curseforge.com/minecraft/mc-mods/sophisticated-storage/files/10466946) | [0.10.45.412](https://www.curseforge.com/minecraft/mc-mods/sophisticated-storage-in-motion/files/10196763) | [0.1.29.261](https://www.curseforge.com/minecraft/mc-mods/sophisticated-storage-create-integration/files/9922502) |
| 1.21.1 | NeoForge | 1.5.51.2541 | [1.6.30.2280](https://www.curseforge.com/minecraft/mc-mods/sophisticated-storage/files/10407987), 1.6.31.2284 | [0.10.40.413](https://www.curseforge.com/minecraft/mc-mods/sophisticated-storage-in-motion/files/10196808) | [0.1.25.260](https://www.curseforge.com/minecraft/mc-mods/sophisticated-storage-create-integration/files/9895343) |
| 1.21.11 | NeoForge | [1.5.2.2348](https://www.curseforge.com/minecraft/mc-mods/sophisticated-core/files/8985874) | [1.5.102.2142](https://www.curseforge.com/minecraft/mc-mods/sophisticated-storage/files/8985993) | [0.10.32.361](https://www.curseforge.com/minecraft/mc-mods/sophisticated-storage-in-motion/files/8687972) | Parent dependency hold |
| 26.1.2 | NeoForge | 1.5.53.2545 | [1.5.146.2286](https://www.curseforge.com/minecraft/mc-mods/sophisticated-storage/files/10466923) | [0.10.42.424](https://www.curseforge.com/minecraft/mc-mods/sophisticated-storage-in-motion/files/10466982) | Parent dependency hold |
| 26.2 | NeoForge | 1.5.51.2546 | 1.5.146.2287 | [0.10.43.422](https://www.curseforge.com/minecraft/mc-mods/sophisticated-storage-in-motion/files/10466971) | Parent dependency hold |
| 26.3 | NeoForge | 1.5.53.2547 | 1.5.147.2288 | [0.10.43.423](https://www.curseforge.com/minecraft/mc-mods/sophisticated-storage-in-motion/files/10467075) | No target in audit |

ATM10 8.8 uses Storage 1.6.30.2280 and [Create 6.0.10](https://www.curseforge.com/minecraft/mc-mods/create/files/7963363).
ATM11 1.0.0 contains In Motion. The audited Create parent was unavailable on
1.21.11, 26.1.2 and 26.2 NeoForge. Keep those three dependency holds open.
Code gated by optional menu IDs cannot establish runtime compatibility on
targets missing a required parent.

### Create dependency evidence

On December 22, 2026, the [publisher Maven directory](https://maven.createmod.net/com/simibubi/create/)
listed `create-1.20.1` and `create-1.21.1`. The [project releases](https://github.com/Creators-of-Create/Create/releases)
and [Modrinth version metadata](https://api.modrinth.com/v2/project/LNytGWDc/version)
also lacked releases for the four later targets below. Each inspected
add-on manifest marks Create 6.0.7 or later as **required**. An add-on
listing alone therefore cannot release any of these seven holds.

| NeoForge target | Storage Create Integration | Backpacks Create Integration |
| --- | --- | --- |
| 1.21.11 | [0.1.16.196](https://modrinth.com/mod/sophisticated-storage-create-integration/version/Pu0HVddX) | [0.1.7.114](https://modrinth.com/mod/s85zLEDe/version/U45VfSiz) |
| 26.1.2 | [0.1.16.189](https://modrinth.com/mod/sophisticated-storage-create-integration/version/Jw2XSNFf) | [0.1.7.117](https://modrinth.com/mod/s85zLEDe/version/kLOzI1BQ) |
| 26.2 | [0.1.16.188](https://modrinth.com/mod/sophisticated-storage-create-integration/version/PiBH2Lqy) | [0.1.10.198](https://modrinth.com/mod/s85zLEDe/version/DkNONsoR) |
| 26.3 | No listed release | [0.1.10.199](https://modrinth.com/mod/s85zLEDe/version/9ZSDhnkM) contains zero Java classes |

The Create backpack fixture uses the ATM10 files for
[Backpacks 3.26.27.2292](https://www.curseforge.com/minecraft/mc-mods/sophisticated-backpacks/files/10219337)
and [Create Integration 0.2.3.194](https://www.curseforge.com/minecraft/mc-mods/sophisticated-backpacks-create-integration/files/9151543).
The Forge equivalents are [3.26.27.2293](https://www.curseforge.com/minecraft/mc-mods/sophisticated-backpacks/files/10219307)
and [0.1.13.193](https://www.curseforge.com/minecraft/mc-mods/sophisticated-backpacks-create-integration/files/9151525).
Those Forge files differ from their Modrinth uploads in `META-INF/MANIFEST.MF`.
Their Java classes and assets match. The hosted fixture pins the CurseForge
hashes and runs without Sophisticated Storage or either storage add-on.

For Forge 1.20.1 use Core 1.5.50.2543. The older 1.5.14.2419 build used
for initial source inspection does not meet Storage 1.5.32.2285's declared
minimum of 1.5.43. The Create fixture uses
[6.0.8](https://www.curseforge.com/minecraft/mc-mods/create/files/7178761)
with bundled Ponder 1.0.91, Flywheel 1.0.5 and Registrate MC1.20-1.3.3.

The inspected [1.20.1](https://modrinth.com/mod/sophisticated-storage-unofficial-fabric-port/version/xezSXA8y)
and [1.21.1](https://modrinth.com/mod/sophisticated-storage-unofficial-fabric-port/version/kjNlOByJ)
Fabric ports provide ordinary storage and limited barrels. Neither JAR contains
`TankContainerMenu`, `TankScreen` or a tank block entity. The 1.21.11 NeoForge
Storage release also lacks the tank. Its In Motion release contains the four
storage and settings menus without a moving tank. Keep the existing Fabric
port and compile the five tank targets separately from the six mobile targets.

## Opening contracts

| Publisher namespace | Registered paths | Source |
| --- | --- | --- |
| `sophisticatedstorage` | `tank` | Native tank block position and dimension |
| `sophisticatedstorage` | `decoration_table` | Native table position, recipe menu and original preview |
| `sophisticatedbackpacks` | `backpack`, `settings` | Physical parent slot and content identity for item contexts |
| `sophisticatedstorageinmotion` | `moving_tank`, `moving_storage`, `moving_storage_settings`, `moving_limited_barrel`, `moving_limited_barrel_settings` | Vehicle dimension and UUID |
| `sophisticatedstoragecreateintegration` | `mounted_tank`, `mounted_storage`, `mounted_storage_settings`, `mounted_limited_barrel`, `mounted_limited_barrel_settings` | Contraption dimension, UUID, local block position and storage family |
| `sophisticatedbackpackscreateintegration` | `mounted_backpack`, `mounted_backpack_settings` | Contraption dimension, UUID and local block position shared with child backpack |

- [MobileStorageRoute](sophisticated-mobile/src/main/java/com/salts_inventory_update/compat/sophisticated/MobileStorageRoute.java)
  validates the native entity ID against the authenticated menu before using
  its source. The original opening buffer goes intact to the publisher's
  `fromBuffer` factory, including linked storage data. Runtime entity IDs and
  changing snapshots must never become persistent window identities.
- Core matches a mounted inventory using `entity:<dimension>:<uuid>`. A
  mod-specific prefix caused it to miss an already open rider window. A
  window opened while riding the matching vehicle closes on dismount. The
  check records the mount only when the window opens, so mounting later
  cannot cause an on-foot window to close. Create needs a separate source
  per block on the same moving structure.
- Settings use the server menu's entity ID and, for Create, its local position.
  Escape and the return tab reuse the publisher's open-inventory action
  inside the current session transition. The client supplies no target.
  Forge dispatches the original message and NeoForge the original payload.
- [MountedBackpack](sophisticated-mobile/src/create/java/com/salts_inventory_update/compat/sophisticated/MountedBackpack.java)
  reads the authenticated Create backpack context. Its buffer has a context
  type before the entity ID and can include a child slot and linked storage
  data. Applying the barrel decoder would misread this header. Main and
  settings windows use the add-on's own menu factories and tab controls.
  To navigate to a child, the client sends a storage slot. The server checks
  the current item, count, slot role, range and nesting depth before invoking
  the publisher's open method. Returning uses the live menu's context.
- The [Backpack shortcut handler](sophisticated-backpacks/src/main/java/com/salts_inventory_update/compat/sophisticated/client/BackpackShortcuts.java)
  reads the current input binding. Native key conflict rules look for a
  vanilla inventory screen. On the desktop, Core first handles text input
  and modal controls, then supplies the hovered player slot or storage
  session. A player slot uses the publisher's open request. An Inception
  slot uses the current session and the publisher's child index. Switching
  to a child keeps the physical parent item locked, using its contents
  identity. The child wrapper identifies a different item. The
  [slot mapping](sophisticated-backpacks/src/main/java/com/salts_inventory_update/compat/sophisticated/BackpackInventorySlots.java)
  resolves handler slot zero to the chest or offhand. The Fabric ports
  also encode a hovered chest slot as armor index two. Both encodings
  require the item returned by the native handler to be the same stack
  as the one in the physical inventory slot. Expanded slots have no
  vanilla handler.
- [SophisticatedTank](sophisticated-tank/src/main/java/com/salts_inventory_update/compat/sophisticated/SophisticatedTank.java)
  validates the menu, remaining reach and single-item cursor before invoking
  the original tank container handler. It returns the result through SIU's
  shared cursor. The publisher's tank update normally targets the current
  vanilla menu. The bridge forwards its container ID, amount and capacity
  to the matching detached session. A stale container ID is ignored.

## Layout and visual review

The native tank background begins at (7, 17). The SIU content starts at that
point. The original fluid gauge is 18 × 90 and the two columns of bucket
items start at (25, 41), (46, 41), (25, 73) and (46, 73). The native arrows,
ghost items, fluid color, labels and hover use that same transform. Pressing
inside the gauge and releasing outside cancels. The desktop shows the fluid
tooltip after the cursor is empty. The original can also display it while
carrying an item. This is the standard SIU cursor rule.

An empty top strip came from reserving a toolbar for a fluid-only wrapper.
The frame now reserves 90 pixels for the gauge and grows with the upgrade
rail. Five upgrades need 98 pixels at the default spacing. Compare
`tank-advanced-pump.png` and `tank-pump-disabled.png`. The fifth toggle should
stay immediately left of its own item while the full pump tab opens on the
right. In the first hosted layout that toggle detached to the far side because
the native widget positions had already been translated. Row-based placement
fixed the switch without modifying the publisher's toggle behavior.

The minecart comparison uses `moving-barrel`, `moving-limited` and their
`-settings` and `-returned` frames. The 27-cell grid, two enlarged barrel
cells, individual fill bars and percentages, sort and transfer controls
remain visible. Normal settings retain five right tabs, limited settings
four, and both retain three template buttons on the left. The extra height
under a short grid keeps all side tabs attached. The SIU player inventory is
independent. Horse storage keeps the publisher's 88 × 66 portrait and active
equipment slot in the spare space beside the tank cells or below the barrel.

## Tank interactions

[StorageTankFixture](../functional-tests/src/main/java/org/siu/fixture/StorageTankFixture.java)
reads the publisher’s own slots and pump settings for both capture drivers.
The ordinary tank exposes two independent ways to use a bucket. The gauge
exchanges the item on the cursor. The upper-left cell instead accepts a
water bucket, adds 1,000 mB and produces an empty bucket in the lower-left
cell. Moving that bucket to the upper-right cell drains the tank and
returns a water bucket in the lower-right cell. Both result cells reject
manual insertion. Each step checks all four slots, the cursor, the expected
fluid and the server’s inventory. In `tank-bucket-emptied`, the empty bucket
sits below the left arrow in both the original and the desktop. The
8,000 mB gauge shows the same fill height.

The netherite fixture installs an advanced pump on the fifth rail slot.
After switching it off and back on, open the right tab. Toggle direction,
fluid handlers, world and hand in that order. The server must mirror each
change. Click the first filter with the water bucket, store the bucket and
clear the filter with an empty cursor. In `tank-filter-water` the red arrow
points right, the second and fourth controls show prohibition signs, the leftmost
filter is blue and the gauge remains empty at 0 / 128,000 mB. The bucket
stays on the cursor. The separate player grid stays clear of the tab.

At `9bf96a741`, [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928204043),
[NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928191202) and [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928197599)
passed 198, 201 and 221 checks respectively. The corresponding
[Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928207059) and [1.21.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928194396) recorded
all 11 frames, then failed verification because the plan omitted the new
tier from the list of blocks to close. The [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928200863)
timed out after replacing one tank with a different tier at the same
position. The plan now declares both blocks, checks closure in order and
waits for the original block entity to disappear on both sides before
placing the netherite tank.

### Stationary tanks after the corrections

All five originals recorded 11 frames. The desktop counts include the
In Motion sequence on the first three releases. All five desktop runs
pressed the gauge with a water bucket, changed GUI scale from 2 to 3,
released on the new gauge, then repeated at scale 2. Each time the four
slot centers resolved to the original menu, the cursor retained the water
bucket and the server still reported an empty tank. In the 26.3
`tank-resized` frame the recipe toast clears the separate inventory and
the upgrade rail remains attached to the tank. After returning to scale 2,
`tank-bucket-filled` shows the full bucket under the right arrow, with the
same empty 8,000 mB gauge and two intact upper guides as the original.

| Target | Original | Desktop | Desktop checks | Desktop frames |
| --- | --- | --- | ---: | ---: |
| 1.20.1 Forge | [b2e005a52](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928987551) | [b2e005a52](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928983848) | 206 | 30 |
| 1.21.1 NeoForge | [b2e005a52](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928971434) | [b2e005a52](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928968032) | 209 | 30 |
| 26.1.2 NeoForge | [b2e005a52](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928979927) | [b2e005a52](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928975219) | 229 | 32 |
| 26.2 NeoForge | [b2e005a52](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928994948) | [b2e005a52](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928991186) | 105 | 13 |
| 26.3 NeoForge | [b2e005a52](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929002305) | [b2e005a52](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51928998498) | 105 | 13 |

Paired captures from [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929679473) and [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929676010)
show the same two-line water tooltip and red disabled indicator beside the
pump. In [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929672694) and [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929682854) the full and empty
bucket results match the corresponding lower wells. In [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929686324)
the fifth upgrade remains inside the taller frame with all four advanced
pump buttons visible. Compare `tank-bucket-filled` for the whole item.
The desktop gauge-only captures park the cursor at the top right to avoid
covering the controls.

The full ATM10 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932205327) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932201421)
at `342b0230b` include the bucket transfers and fluid tooltip. In the
[ATM11 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932209537) at the same checkout,
`tank-fluid-tooltip` shows 1,000 of 8,000 mB while the minimap, FTB
shortcuts and inventory buttons remain visible. The [ATM11 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932213160)
also captured the tank before a later creative-tab failure.

### Moving and mounted storage

The `mobile-` profiles use the In Motion minecart and riding menus. The
`mounted-` profiles assemble real blocks on a Create bearing. Both drivers
open the publisher's menu, fill and drain via the gauge, then repeat using
both bucket inputs and outputs. The desktop checks server contents at each
result, returns the water bucket, and confirms the window closes when the
cart disappears or the bearing stops. Both ordinary and limited barrel
settings open via the tab and return to the loaded barrel via Escape. The
Create cases also check that disassembly returns the storage block and its
contents. The placed-barrel transfer controls below have separate coverage.

| Target | Original | Desktop | Desktop checks | Desktop frames |
| --- | --- | --- | ---: | ---: |
| Create 1.20.1 Forge | [c70345cde](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930297778) | [c70345cde](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930294568) | 73 | 15 |
| Create 1.21.1 NeoForge | [0e2ade79a](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929550407) | [0e2ade79a](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929546736) | 73 | 15 |
| In Motion 1.20.1 Forge | [c70345cde](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930309906) | [c70345cde](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930306882) | 126 | 21 |
| In Motion 1.21.1 NeoForge | [c70345cde](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930303859) | [c70345cde](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930300666) | 129 | 21 |
| In Motion 1.21.11 NeoForge | [86823ea2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51155015518) | [47a79654a](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51882719047) | 87 | 14 |
| In Motion 26.1.2 NeoForge | [8b08b58ec](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931034621) | [8b08b58ec](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931031501) | 149 | 23 |
| In Motion 26.2 NeoForge | [8b08b58ec](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931040942) | [8b08b58ec](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931037967) | 149 | 23 |
| In Motion 26.3 NeoForge | [8b08b58ec](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931025023) | [86118b8e2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930783606) | 149 | 23 |

In the 1.21.1 `mounted-tank-bucket-emptied` comparison both clients show
1,000 / 8,000 mB and an empty bucket beneath the left guide. The
`moving-tank-bucket-filled` pair shows an empty tank and a water bucket in
the opposite well. In 1.20.1 `horse-tank-saddled`, the portrait sits beside
the bucket cells in SIU and beside the inventory in the original. Both
retain the lower-left equipment socket. In both Forge `mounted-limited-returned`
frames the first large cell contains 64 cobblestone at 6%, the second
reads 0%, and the water bucket is back in the player's inventory.
The 1.21.11 release has only the barrel families. Compare the
[Forge riding panels](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931133317), [Create barrel settings](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930947615)
and [1.21.1 minecart](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930944226) for the original and detached layouts.

The [26.3 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929543378) completed the cart cases before
crashing when placing a saddle through the equipment cell. It reproduces the
[upstream saddle issue](#donkey-comparison-and-in-motion-saddle-defect).
`reference-mobileslot-` keeps the failing click available on all three
affected 26.x releases. Use `reference-mobile-` for the alternative world
interaction on these releases. Dismount, use the saddle on the donkey,
remount with an empty hand and check the item on both sides after reopening.
The SIU profiles always exercise the actual equipment slot. Llamas use the
separate body slot in both clients. Each 26.x original recorded 26
frames, including three saddled donkeys and the llama in red carpet.
Compare `horse-barrel-saddled` on [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932065063) and `llama-barrel-carpeted` on
[26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931696983). The desktop shows the same equipped item on the animal and in a
recessed cell. Its location beside the tank inputs or below the barrel
keeps the animal attached to its own storage. Both [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932060939)
`moving-tank-bucket-emptied` frames show the result under the left arrow
and matching water height. Original cart runs include a hover frame.
The SIU hover check uses the same tank control on the stationary block.

## Hosted evidence

These are focused integrated-server checks at GUI scale 2. The paired
reference profiles load no SIU classes from the shipping JARs. See
[tank fixtures and assertions](../qa/atm/tanks.py) and
[reference validation](../qa/atm/reference.py) for the exact releases and
required frames. A successful job on an earlier revision is historical
evidence only.

| Revision | Checks | Result |
| --- | --- | --- |
| `024d64cd` | [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51138170964), [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51138179127) | Earlier stationary tank opening, transfer and close passed without either mobile add-on |
| `317b36d8` | Native [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51141242770), [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51141249199), [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51141256869), [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51141265366) | Stationary reference frames passed |
| `3bad5544` | [26.1.2 pump](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51140811619) | Corrected switch passed both click directions and server checks |
| `e356be69` | [Six-target checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51142105259), native [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51141944826) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51141952027) | Unit checks and original pump and minecart scenarios passed |
| `e356be69` | SIU [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51141931656), [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51142097535) | Failed. One opening timed out on each target. The moving tank on 26.1.2 returned the empty bucket and stored water on the server but its client gauge stayed empty |
| `b6c9f1475c370a6bb03044d5afd9a7ccd6f33ab5` | [Six-target tank and mobile JUnit suite](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51155209946) | 83 tests passed with zero skipped. Mixin startup was outside this suite. |
| `64c94166` | [Eight-target Sophisticated JUnit suite](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51174632831) | 115 cases passed with zero skips, including the two unofficial Fabric targets. |

The moving tank failure exposed a missing client refresh. Sophisticated Core
checks for a changed vehicle storage stack inside its full native background
pass. The hosted layout replaces that pass. The hosted tick now runs
`detectSettingsChangeAndReload()` before laying out the current slots. The
fixture waits for the actual synchronized storage item or block entity and
an empty main hand before sending the opening packet.

The [next 1.21.1 SIU run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51147709225)
at `031080be` passed moving tank fill and drain. It failed later on rider
checks. The [1.21.1 reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51148030547)
at `443cdf83` also exposed a fixture bug. Replacing the upgraded tank with
air dropped items that the player picked up. The water bucket returned but
the player's hotbar now contained a tank. The fixture now keeps both
stationary blocks and spawns the vehicle in its own clear cell. This
preserves the conservation assertion. The [26.1.2 reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51147717404)
at `031080be` timed out opening the first minecart before the rider cases.

### Donkey comparison and In Motion saddle defect

At `f065242ce2b02d83483dc76de383e2b1453dac46` the 1.21.1
[original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51150683966)
and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51150675800)
both passed. The former took 20 captures, the latter 24 with 155 passing
steps and checks. Compare `horse-tank-saddled`, `horse-barrel-saddled` and
`horse-limited-saddled`. Each shows the same saddle in the lower left of
the live portrait panel. The original panel sits to the left of the player's
inventory. SIU keeps it with the source, inside the lower right of the tank
or immediately below the storage grid. The title and toolbar stay clear of
the body and the saddle is clickable at its drawn position. SIU checked the
server equipment slot, toggled the matching window, reopened, dismounted
and checked it closed while still near the source.

The [expanded 1.21.1 checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51153920614)
at `2bf02801574cfc8e12702c67207e083abce0cf05` passed with 170 steps and
checks and 26 captures. Each active saddle slot rejected cobblestone,
accepted a saddle and rejected another saddle after the server equipped it.

The [1.21.11 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51155015518)
and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51155009541)
passed at `86823ea2a1ef93b4dbe220ca2b9909907e75c16a`. The two available
barrel families produced 13 native frames and 14 SIU frames, including the
final world. SIU recorded 84 passing steps and checks. The paired
`moving-barrel-loaded` images show 64 cobblestone in the upper left cell,
the original 27 cells, upgrade rail, settings tab and all five toolbar
actions. The `horse-barrel` and `horse-limited-saddled` images exposed a
missing recessed slot behind the saddle in SIU. The same missing well
appeared on 26.1.2. From 1.21.11 the In Motion artwork supplies only the
transparent equipment icon. SIU now draws a slot background for each
active equipment cell on these versions, leaving the four native tank
cells and older releases' complete equipment artwork intact.
The [1.21.11 rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51157470576)
at `5343099f93243557c9d0c6a2415b268fed774af3` passed the same 84 checks
and produced 14 captures. In `horse-barrel` the ghost icon now sits inside
the recessed well. In `horse-limited-saddled` the equipped item fills the
same well below the two large storage cells.

The [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51150691203)
at `f065242ce2b02d83483dc76de383e2b1453dac46` and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51151130306)
at `c02ecabfeb76e26a079acb9249a9a9122a22c632` both failed at the first
saddle click. The original In Motion `MixinAbstractChestedHorse$2.mayPlace`
casts the anonymous equipment slot itself to `AbstractChestedHorse` when
checking `CAN_EQUIP_SADDLE`. The audited 26.2 and 26.3 JARs contain the same
invalid cast.

[SophisticatedSaddleGuard](sophisticated-mobile/src/modern/java/com/salts_inventory_update/compat/sophisticated/SophisticatedSaddleGuard.java)
checks the actual In Motion bytecode before enabling the repair on 26.x
NeoForge. It looks for that specific receiver, cast and tag in the original
slot method. A missing add-on or a corrected method bypasses the repair.
An [initial repair](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51156823227)
at `8bdf70ff4a6443f5e629de2205088c2ff3295641` targeted both moving menu
constructors and failed to replace the broken slot. The shared horse
equipment factory now binds the saddle slot to its actual horse for
all three moving inventories on client and server. The replacement retains the
publisher's inventory, equipment callbacks, pickup policy and active state.
It checks the horse's saddle eligibility, the item and the empty slot.
Other equipment and vehicles use the original slots.

The [26.1.2 repair run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51159084194)
at `9d12fa04121da16a8243e8d369a0c101bda5cde8` passed 170 steps and
checks with 26 frames. The native `horse-tank` frame shows the transparent
ghost icon beside the inventory. In SIU the same icon has a recessed cell
beside the tank and `horse-tank-saddled` shows the saddle both there and
on the donkey. The barrel and limited barrel also accepted the first
saddle, rejected another and closed after dismount. This repair requires
the Compatibility JAR on both sides when using the affected releases.

The [26.1.2 llama check](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51160623532)
at `12237929d9b1f3f0aaf5cc788e3a0b28bbad0215` passed 190 steps and
checks with 28 frames. It installed a red carpet on a llama, rejected
a saddle in that slot and retained the normal rider toggle and dismount
behavior. The [six-target unit checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51160632622)
passed on that revision.

The [26.2 mobile run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51161715041)
at `83a0cda5602c977c4bf4ff39cb65a515d48cd4c4` passed 138 steps and checks
with 21 captures. The fixture uses the registered red carpet item because
the 26.2 carpet item constants moved into a color collection. Compare
`horse-barrel-saddled` on 26.2 with `llama-barrel-carpeted` on 26.1.2.
Both show the equipped item in the lower left of the portrait and
the corresponding model with all 27 barrel cells unobstructed.

The [26.3 mobile run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51163202623)
at `46ffd967e66b0e8acd0a7ab402fe090be389d36c` passed 138 steps and
checks with 21 captures. In `llama-barrel-carpeted`, the red carpet
appears in its recessed cell and on the model. The three barrel rows,
upgrade slot and settings tab remain clear of the equipment panel.

### Create contraption comparison

Both [native](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51148391968)
and [packaged SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51148618969)
passed at `969e1b24a462fb2aed98a6ad0ee289f064140c19` with Create 6.0.10,
Flywheel 1.0.6 and Ponder 1.0.82+mc1.21.1. Neither client loaded In Motion.
SIU recorded 49 passing steps and checks plus 11 captures. The
[fixture](../functional-tests/src/main/java/org/siu/fixture/MountedStorageFixture.java)
powers an upward mechanical bearing with a creative motor. The client
sends Create's normal interaction packet for the local anchor on the
assembled entity. This exercises the server opening route and the
publisher's local block lookup. It does not test aiming at a rotating
contraption with the mouse.

The paired `mounted-tank-filled` and `mounted-tank-drained` frames show
1,000/8,000 mB and then 0/8,000 mB. The blue fill rises from the base of
the gauge and both arrows stay above the output wells. The server confirmed
the water amount and bucket in each direction. The original `mounted-barrel`
had three top controls and two transfer buttons above the player inventory.
SIU groups all five above the 27 storage cells. The limited view keeps two
oversized cells with their vertical bars and percentages. The paired
`-settings` views keep the three template buttons and the correct five or
four side tabs. Escape returned to the correct menu in each case. Breaking
the bearing closed the session and restored each block.

These first SIU captures had a QA diagnostic overlay across part of the
title area. The [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51151564264)
and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51151556542)
reruns at `41af1525bd5644f69972ced334d4a88e578728f7` passed with unobscured
titles and 13 captures each. SIU recorded 65 passing steps and checks.
In both `mounted-barrel-loaded` frames the first slot holds 64 cobblestone.
Both `mounted-limited-loaded` views show 64 in the upper cell, 6% and 0%
at right, and a short green segment at the bottom of the upper indicator.
The player still has the water bucket. The probes checked the stack on
the server after returning from settings and in each restored barrel after
disassembly.

### Forge staging

The Forge 1.20.1 hosted client uses the same published inputs and
[SRG to named remapper](../tools/remap-controlify-forge-qa.py) as the
packaged Forge suites. The named runtime uses copies in the runner's
`mods` directory. The [lineage check](../qa/atm/forge.py) retains both
hashes and verifies the original file, its preserved copy, the mapped
file, installer tool and mapping file. Native reference launches omit SIU
and its gameplay driver. The [first three fixture checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51155958786)
passed at `ef4e8de852f2e0ae5f39defe61de0b8f5fced315`. They verified
input selection, the menu expectations by release and rejection of changed
inputs. The [expanded five checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51158062657)
at `9470ac578d158906e97c1775fd284c0772b8b252` also verified the upstream
artifact hashes before remapping and isolation of Create and In Motion
fixtures. These checks did not launch Minecraft.

At `73c2d24226082eba72240fb59101a5a2dd49089b`, the [stationary reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51156716450)
and [mobile reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51156710641)
passed on Forge 47.4.0. The [1.21.1 observer regression check](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51156723492)
passed on NeoForge with the new loader entry point.

The [first Forge SIU run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51155973684)
at `ef4e8de852f2e0ae5f39defe61de0b8f5fced315` failed four client checks.
The server stored 1,000 mB and returned the expected bucket. The stationary
and moving gauges read 0/0 mB. Compare the donkey's empty tank with the
original's 0/8,000 mB and the corresponding recessed saddle wells. The
1.20.1 desktop tick and immediate broadcasts called the menu without
associating its network session. Forge's menu update handler therefore
looked for the tank on the player's ordinary container. Both broadcasts
now carry the same session context as the newer versions. This preserves
the existing Forge message bridge and original menu handler.

At `7e201462e13b9837e8da21a6568d25c0d61f1c42` the [Forge tank and In Motion checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51158818564)
passed with 170 steps and checks plus 26 frames. The paired `tank-filled`
images show 1,000/8,000 mB and blue water at the base of the gauge.
The two `tank-advanced-pump` views show 128,000 mB capacity, the switch
beside the fifth cell, all four pump controls and the four filters.
SIU leaves room between the pump and the player inventory.

The [Forge Create original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51158831574)
and [SIU checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51158824478)
at the same revision passed with 13 frames each. SIU recorded 65 passing
steps and checks. Both `mounted-limited-loaded` images show the full
64-item stack and 6% and 0% bars with the player's water bucket intact.
The restored block and stack checks passed. Both Create launches logged
an unsupported GLSL 4.60 shader on the hosted renderer, which supports
through 4.50. The game continued and the menus rendered. These captures
do not establish graphics performance on a player's GPU.

### Create backpacks

The [first Forge reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51162367189)
at `83fdb8c194d73423ecff3f72561e47748d6fced2` failed before opening
the menu. The publisher's backpack item places its block directly, so
the block's ordinary `asItem()` lookup produced air. The fixture now
resolves the matching item from the registry and supplies it to the
backpack block entity before assembly.

The expanded originals passed on [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51164131185)
and [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51164137335)
at `b91173f25d418803d6a9fe0ec13907d5bb0f5851`. The matching
[Forge SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51165116317)
and [NeoForge SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51164576529)
profiles passed at `0c2032208622d2272ecbb5ec184d48d66ab3cd3a`
with 46 steps and checks plus ten captures each. These runs used
the mounted window's original shortcut path.

Compare `mounted-backpack-settings` on Forge. Both views have the
27 original cells, three template tools on the left and five vertically
stacked tabs on the right, with room for the last tab under the last
row. SIU moves the player's actual item slots into the inventory to the
right. On NeoForge, `mounted-backpack-child` retains the breadcrumb title,
54 iron backpack cells, two upgrade slots and the settings tab. The
search, sort and transfer controls sit together under the title. The
client and server returned to the parent with the child and Inception
upgrade installed. Stopping the bearing restored the first stack.

The desktop also supports a separate player backpack while the mounted
one remains open. Both [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51933692901) and [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51933696230)
passed 58 checks with 11 frames at `64644962b`. In `mounted-backpack-pair`
the upper window retains 64 cobblestone, the child, the Inception
switch and both tabs. The lower window has an empty upgrade well and
a highlighted first cell. The player inventory to the right contains
the second bag. B over this player item opened that independent source
and locked its slot. B over its empty storage cell closed only the
second bag and released the slot. Both clients retained the original
mounted window instance, and both servers kept the mounted contents
through disassembly. Vanilla has no simultaneous two-window reference.

### Portable backpack comparisons

The [1.21.1 reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51168956057)
and [26.1.2 reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51168965946)
at `48b8fede` use the publisher’s key handler. Compare the title, Inception
toggle, count tooltip and two tabs in `backpack-parent` on 1.21.1. In
`backpack-child` on 26.1.2 the original breadcrumb, 54 iron backpack cells,
two upgrade sockets and settings tab remain. SIU groups the five toolbar
buttons below the title and separates the player slots. The parent stays
in its original player slot throughout.

The first [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51168603651)
and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51168612845)
checks at `314169c2` disconnected on the child. The native factory looked
for the parent in the client’s active vanilla menu and received an empty
wrapper. The server sent 92 slots, while the client reconstructed just 36.
The [transition factory](../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopMenuFactories.java)
now supplies the replaced session’s menu when the authenticated source
matches. Only the [backpack menu factories](sophisticated-backpacks/src/main/java/com/salts_inventory_update/compat/sophisticated/client/BackpackMenus.java)
expose that parent during native construction, restoring the previous
player menu in a `finally` block. Slot-count validation remains in force.

At `1b639d0f`, [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51171979341)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51171986222)
each recorded 48 passes and eight frames, including the nested transition,
client and server source locks, return to parent, close and reopen with
a side mouse button, and lock release. These runs used the audited pack
versions of Core and Backpacks without the rest of either pack.

The other four portable backpack profiles each passed the same 48 checks
and recorded eight frames. [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51173302573)
ran at `ce72cb24`, [NeoForge 1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51173202314)
and [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51173209763)
at `dcc3f099`, and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51174626680)
at `64c94166`. The earlier [26.3 attempt](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51173215441)
failed before launch on the Crafting Tweaks key event accessor.

### Backpack controls and equipment

The desktop now uses a visible character window as the shortcut owner
when the inventory and creative windows are both closed. Opening both
windows still dispatches one shortcut. The equipped checks move the same
bag from slot 9 to the chest slot and then to the offhand, checking
the physical lock on both the server and client. The character-only
case uses the chest slot. The offhand case uses the inventory HUD setting
that displays the offhand inside the character window.

On NeoForge the old client sync bridge changed the inventory stack before
asking the open backpack if the update applied. This could mask a change
in the column count used to rebuild the menu. The [shared receiver](sophisticated-backpacks/src/neoforge/java/com/salts_inventory_update/compat/sophisticated/client/SophisticatedBackpackClientState.java)
checks the menu, slot and payload type before dispatching the original
publisher handler against the scoped menu. Releases with linked items
keep their native render data and identity updates. A tank upgrade uses
two columns. The probe checks 21 storage slots after installation, the
last visible cell and the return to all 27 slots after removal.

At `d32e3a10`, the original [ATM10 versions](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51185336342)
and [ATM11 versions](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51185343340)
each produced twelve frames. The original menu drops from 63 slots to
57 when the tank is installed, including the player's 36 slots. It
returns to 63 when the tank is removed. The gauge spans all three rows,
with half a slot of space on either side. Filling it from the cursor
produces a short blue column at the bottom and an empty bucket. Draining
it reverses both changes. The probe checks the fluid amount on the
client and server along with the item on the cursor.

The [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51184270565)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51184279168)
SIU checks at `a26b6bf3` exposed a disconnect on tank removal.
SIU counts the upgrade socket and four tank panel slots separately.
The client still expected 68 slots when the server sent 64. The
[snapshot preparation](sophisticated-backpacks/src/main/java/com/salts_inventory_update/compat/sophisticated/SophisticatedSnapshot.java)
now reads the physical slots and sockets before checking the panel size
for both shrinking and expanding menus. Core still requires the full
server and client counts to agree. The layout also uses the edge of the
18-pixel frame for the gauge, correcting a one-pixel offset from using
the 16-pixel item origin. The separate [storage run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51184294584)
at `a26b6bf3` passed 170 checks with 26 captures without Backpacks installed.

The next [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51185963433)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51185969753)
runs at `59abc357` exposed a stale window in the probe after the resize.
The probe now reads the current window before inspecting the installed
control. At `24e988bb`, [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51187485098)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51187493154)
each passed 98 checks and captured 15 frames without Curios installed.
These cover the tank cycle, upgrade switch position and state, nested
backpacks, mouse bindings, chest and offhand equipment and source locks.
The [compatibility suite](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51187526863)
ran 141 cases.

The [1.21.1 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51188933047)
and [26.1.2 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51188939603)
at `8717fed9` paired those frames with the originals at `d32e3a10`.
In the full frames the SIU gauge aligns with the three rows and keeps
the original half-slot margin and short blue fill at the bottom. The
upgrade switch stays beside the socket on the left. The player grid
is separate from the bag. One discrepancy was visible when holding a
bucket. The iron backpack in the original inventory had a yellow
stash indicator that the detached inventory lacked.

At `2e23e0df`, the same 98 checks and 15 frames passed on
[Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51193328678),
[NeoForge 1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51193334648),
[26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51193340142)
and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51193346374).
In all four `backpack-tank-filled` frames the blue fill sits at the
bottom of a three-row gauge beside seven storage columns. The inventory
has a yellow plus over the compatible iron backpack, while the open
backpack remains unmarked. The Fabric port evidence appears below.

### Stash indicators and contents preview

The publisher renders the markers during vanilla container foreground
events. Separate desktop windows do not receive that pass. The
[attachment](sophisticated-backpacks/src/main/java/com/salts_inventory_update/compat/sophisticated/client/SophisticatedStashIndicators.java)
uses the same storage item's capacity check, the real source lock,
the normal authorized slot click and the native contents tooltip.
A yellow plus identifies available space and a green plus a matching
item. The minus marks an item a carried bag can accept. Only valid
targets show the right-click hint while the cursor holds a stack.
For example, an empty slot under a carried bag has no action and
retains the ordinary desktop tooltip suppression.

The existing `builtinSlotBounds` now resolves visible logical slots in
the player inventory and plain resizable storage grids. It shares the
grid's scrolling, filtering and hotbar coordinates. A render context
builds the lookup only on first use. Sophisticated's hosted storage
uses its own placed cells directly. The [grid test](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51193322264)
at `2e23e0df` ran four cases with no skips.

The first [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51194328983)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51194335664)
comparisons paired `570676a5` originals with `975ecf95` desktop frames.
Both desktop runs passed 29 checks. The hint and a yellow marker appeared,
but the original hint also included a preview. The revised probe pauses
on the target until the publisher's contents request has had time to
complete, then moves the pointer to expose the matching marker.

At `59838923` each desktop ran 50 checks and captured 11 frames.

| Minecraft | Original | SIU | Comparison |
| --- | --- | --- | --- |
| 1.21.1 | [51194597522](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51194597522) | [51194584942](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51194584942) | Both previews show the localized title, the yellow inventory heading and three stone while the cursor holds five more. |
| 26.1.2 | [51194603935](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51194603935) | [51194590853](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51194590853) | Both show a green plus at the bag's lower right and a green minus at the chest stack's upper left, clear of the count. |

The probe checks eight stone and seven dirt in the first two bag cells.
After stashing another 32 dirt directly from a vanilla chest, the server
reports an empty chest. The reopened backpack contains eight stone and
39 dirt on both sides. These scenarios use the pack versions in isolation.
At `fea2ff17`, the [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51196952205)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51196958106)
runs each passed 59 checks and produced 13 captures. I reviewed
`stash-hosted-hover` and `stash-overlap` in both sets. When a second
bag is on the cursor, the exposed dirt stack shows the localized action
and contents hint. Moving the detached inventory over that same point
leaves just its empty front cell and the carried bag. No hint bleeds
through from the storage window. Both bags retain their expected contents.

The [Forge 1.20.1 compilation](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51194866857)
caught a Java 17 pattern match against an interface already implemented
by every render context. The stash renderer now uses the interface
directly. The [focused eight-target suite](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51196704661)
at `024b231b` ran 141 JUnit cases with no failures, errors or skips.

#### Stash controls across releases

The eight matching Core JARs use the same two offsets in
`ClientEventHandler.renderStashSign`. The plus sits ten pixels across
and eight down. The minus sits one across on the top edge. All eight
use `IStashStorageItem` for the capacity result and contents preview.
The item transfer implementation differs in `BackpackItem`. The Fabric
1.20.1 port enters a Fabric transaction. NeoForge 1.21.11 uses a root
transaction, while 26.x also checks how much the slot allowed the player
to take. The 26.3 original uses SDL mouse buttons. The driver now sends
the actual secondary button and dispatches B to the port's own handler.

| Target | Original | Desktop | SIU checks | SIU frames |
| --- | --- | --- | ---: | ---: |
| 1.20.1 Fabric | [26e384778](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932582196) | [26e384778](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932579097) | 59 | 13 |
| 1.21.11 NeoForge | [26e384778](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932588532) | [26e384778](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932585247) | 59 | 13 |
| 26.3 NeoForge | [26e384778](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932595263) | [26e384778](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932591954) | 59 | 13 |

Each original recorded ten frames. In the Fabric 1.20.1 and NeoForge
1.21.11 `stash-preview` pairs the carried five stone remain visible
beside the hint and the yellow heading above the three already stored.
In both 1.21.11 `stash-chest-marker` frames the green minus clears the
stack count. Both 26.3 `stash-match` frames have a green plus in the
lower-right corner while carrying five stone.

Forge 1.20.1 and Fabric 1.21.1 use the same direct simulated transfer
as the tested 1.21.1 NeoForge build. Forge shares its two-argument
capacity query with Fabric 1.20.1. The others pass the registry lookup.
26.2 uses the same transfer and mouse path as 26.1.2. The earlier
per-target backpack checks cover opening and upgrades there. The stash
conclusions for these three versions rely on that source comparison
and the corresponding shared interaction runs.

#### Packs

The full ATM10 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934625413) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934621879)
at `248eb8f6a` include all six stash frames. The desktop passed 566
checks with 90 captures. In `stash-contents` both show eight stone and
seven dirt in the first two cells with the backpack tooltip below.
The desktop checks the backpack lock, its release after closing and
restoration of the player inventory on both client and server.

The [ATM11 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934631886) reached `stash-contents` before
a later Theurgy creative-tab error. The [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934628529)
reached the reverse deposit, then crashed on open when TrashSlot's
world hint tried to cast SIU to a vanilla container screen.

The [ATM11 desktop rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51936471212) at `2ea4b955b` passed 299 checks with 45
frames. In the original and desktop `stash-contents` frames the first
two cells hold eight stone and seven dirt. The full “Slot: Back” and
Shift hint remain visible. The desktop keeps the backpack controls
clear of its title and both side tabs. TrashSlot and Guidebook stay on
the detached player window. The server confirmed the contents, the
source lock, release on close and conservation after inventory restore.

### Curios back slot

The vanilla inventory lock could not protect an equipped backpack in
Curios. The upstream equipped-item context can remain valid after the
item has moved. [External item sources](../versions/native-shared/src/main/java/com/salts_inventory_update/api/desktop/DesktopExternalItemSources.java)
let Compatibility acquire a guard on both sides after ordinary inventory
source resolution returns no match. The guard follows the same session
lifetime as vanilla source locks. Core validates it on the server.
The [Curios adapter](sophisticated-mobile/src/main/java/com/salts_inventory_update/compat/sophisticated/CurioBackpackSources.java)
resolves the group, physical index and original backpack identity for
main, child and settings contexts. Overlapping transitions share the
guard until the last menu releases it. A replacement backpack invalidates
the stale session. Cosmetic slots remain independently usable.

The [ATM10 versions](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51190258914)
at `9fcd5a22` and [ATM11 versions](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51189584745)
at `5bb0e8bb` each passed 37 checks with seven frames. The runs equipped
the backpack, opened it from the world, opened the Curios window, checked
that pickup was blocked and verified release after closing. They also
replaced the equipped item on the server while the old bag was open.
The ATM11 locked frame shows the back slot and visibility control above
the character panel with a four-pixel gap. The [focused suite](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51190265088)
at `9fcd5a22` passed 141 cases with no skips.

### Placed barrels and Escape on 26.3

Both drivers right-click the ordinary barrel and the top of a Limited
Barrel II. Using the front of the limited barrel would deposit contents
instead of entering settings. Move 64 cobblestone to the first cell,
enter settings via the right tab, return with Escape, withdraw the stack
and confirm the server has the same items as the client. In the 1.21.1
[Fabric original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929924731) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929921632), the two large cells read
6% and 0%, with the stack centered and the two transfer arrows clear of
the gauges. In the [NeoForge original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929938613) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929935508)
the settings page retains all five right tabs and three template controls.

The [26.3 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929931886) closed the entire Decoration Table on
Escape in the color picker. Storage 1.5.147.2288 and Core 1.5.53.2547 use
GLFW key 256 in `DecorationTableScreen.keyPressed` and
`SettingsScreen.keyPressed`. Minecraft 26.3 uses SDL scancode 41.
The old desktop harness supplied the same incorrect constant, so
[its green result](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929928103) does not demonstrate actual Escape behavior.

The [26.3 NeoForge mixin](versions/26.3/neoforge/src/main/java/com/salts_inventory_update/compat/sophisticated/mixin/SophisticatedEscapeMixin.java)
replaces only the old key comparisons. The Storage and Backpacks targets
each require their respective mod. The Core target is available to either
Storage or Backpacks. If a release uses the actual SDL constant, the injection
has no matching instruction. The harness now drives the game's key and
translated keycode through the shared input helper.

At `86118b8e2` the [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930776336) passed 92 checks and captured
17 frames. Escape dismissed the picker without losing the original barrel.
Both barrel settings screens returned to the loaded menu. The
[original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930780075) uses the red Cancel button on this specific
release and recorded 16 frames. Compare `decoration-picker` to see the
same gradient, 16 swatches, hex code and three buttons. A transient recipe
or advancement toast can overlap the separate inventory title, clear
of the picker. The [In Motion profile](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930783606) passed 149 checks
with 23 frames including both settings returns with the actual Escape key.

The first [26.3 backpack check with real Escape](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51930786968) exposed
the same error in three branches of Backpacks 3.26.30.2302
`BackpackScreen.keyPressed`. The desktop closed instead of returning to the
parent, leaving the nested session active. The following nested-content
and close checks then failed. The same mixin now corrects the three
comparisons. Use B on this original release to return from a child. SIU
must return with Escape and retain the source lock, child and upgrade.

At `4ab7745c6` the [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931675068) recorded 12 frames and the
[desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931671205) passed all 98 checks with 15 frames. Both
`backpack-parent` images show the Inception upgrade, its enabled switch and
the iron backpack in the second cell. The desktop also shows the item
tooltip under the stationary pointer and keeps the tank upgrade and water
bucket in the player window. The parent lock, child contents, keyboard
close, mouse close and both equipment releases passed. Both clients warned
about the publisher's missing particle texture on `sleeping_bag_preview`.
These captures do not cover that separate model.

In [the side-by-side review](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932197262), installing a tank replaces two columns
with a gauge on both clients. The same low water band appears in
`backpack-tank-filled` and disappears in `backpack-tank-drained`.
The desktop probe parks the pointer in the upper-right corner to expose
the gauge. A recipe toast can cover the carried bucket in this view.
Both the client and server checks read the actual carried stack.

#### Placed barrel transfer, sort and search

The transfer arrows normally restrict a click to items already present
on the receiving side. The first [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931459273) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931465426) originals
sent a filtered click to an empty barrel. The [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51931456232) behaved the same.
The fixture now puts one dirt and one apple in each destination before
each transfer. The first deposit gives four dirt and six apples.
Click Sort by Name to move the apples to the first slot, then change
the mode to Mod. Withdrawing gives five dirt and seven apples in the
inventory. Repeat the two arrows on the limited barrel to finish with
seven dirt and nine apples. Confirm the full cobblestone stack and
decorated hotbar barrel remain untouched on both clients and the server.

Both desktop pilots at `a64eebf2b` passed 114 checks with 19 captures.
Compare `sophisticated-placed-transferred` on 1.21.1 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932372054) and
[desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932894915). The M icon sits next to the desktop magnifier, the apples
precede the dirt and neither transfer arrow covers a slot. Compare
`sophisticated-limited-transferred` in the 26.3 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932375372) and
[desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932898427). Both show six dirt above eight apples in the two recessed
cells. Both rounded percentages are 0%. The desktop moves the arrows
to the right of the two gauges.

The extended runs type `dirt` in the magnifier between Sort and the
mode change. Four dirt occupy the first visible cell. The actual stack
remains in logical slot 1 and the hidden apples in slot 0. Right-click
clears the text and restores all 27 hit targets. The desktop test checks
the first cell's mapping both ways before using the restored controls.
The expanded field temporarily occupies the toolbar on the desktop.
The title controls stay accessible above it. In the Fabric 1.20.1 pair,
the original leaves the sort and mode controls beside the shorter field.

Escape defocuses the field on Forge and NeoForge. On both Fabric ports
click an empty cell. The [first Fabric reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934208360)
waited for the screen to forget the last child. The publisher clears
focus on the widget itself. The corrected driver checks the widget
before and after the click, followed by the mode and transfer actions.
Shared originals below use the same NeoForge search and barrel controls.
Each desktop was tested on the target shown.

| Target | Original | Desktop | Desktop checks | Desktop frames |
| --- | --- | --- | ---: | ---: |
| 1.20.1 Forge | [aed9194da](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935382550) | [aed9194da](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935379098) | 120 | 20 |
| 1.20.1 Fabric | [aed9194da](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935376091) | [aed9194da](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935372358) | 120 | 20 |
| 1.21.1 NeoForge | [65b00b896](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934195268) | [65b00b896](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934191816) | 120 | 20 |
| 1.21.1 Fabric | [aed9194da](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935368931) | [65b00b896](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934204953) | 120 | 20 |
| 1.21.11 NeoForge | Shared [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934195268) | [aed9194da](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935385839) | 120 | 20 |
| 26.1.2 NeoForge | Shared [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934201759) | [aed9194da](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935389111) | 120 | 20 |
| 26.2 NeoForge | Shared [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934201759) | [aed9194da](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51935392602) | 120 | 20 |
| 26.3 NeoForge | [65b00b896](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934201759) | [65b00b896](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934198481) | 120 | 20 |

### Decoration Table

The [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51171505362)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51171513940)
checks at `5fffd9f5` showed that the first inheritance arrow toggled locally
while the server kept its original setting. The 1.21.1 result preview also
timed out. The decoration controls use a separate publisher packet. A
successful slot transfer does not prove these controls work. The
[decoration integration](sophisticated-decoration/src) forwards single
tint and inheritance actions to the owning menu. Both 1.20.1 channels use
a discriminator followed by NBT. Newer versions have their own payload codec.
Starting at 1.21.11, the slot field uses named parts instead of integers.
The picker’s original center assumes a 250 × 226 canvas that includes the
player inventory. Centering the picker among the four material rows
keeps confirm, clear and cancel inside the detached workspace.

At `93c57a82`, [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51173415107)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51173423317)
both confirmed tint, clear and inheritance on the server. The first pack's
`decoration-tint` showed a rotating tinted barrel. In `decoration-picker`
the dye and barrel sprites overlapped the opaque picker border. Native
modal regions now clip the overlapping portion of each item and block
underlying hits. The ordinary barrel is in the publisher’s list of items
without an independent inner top trim. The recipe check now turns the
first inheritance arrow off and back on, with two server assertions, so
the topmost material can reach the outer trim and produce a recipe.

The second pack also reported `Unsupported custom native picture state`
during tint selection. The renderer selects its handler by concrete
state class. The [picture callback](../versions/identifier-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopNativePicture.java)
lets the publisher's original item and storage preview states keep their
model, motion and rotation while moving to a clipped native region.
At `9cde18ec`, [1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51174472704)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51174466333)
each ran two Fabric unit tests with no failures or skips. They check
transforms, intersecting and empty scissors, type preservation and
invalid return geometry. They do not establish in-game rendering.

The [ATM10 reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51176738230)
and [ATM11 reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51176746604)
at `94b95b77` each captured eight frames. The observer now resolves the
barrel when the world loads. Resolving it in the mod constructor returned
air before registration and falsely treated the empty cursor as a pickup.
The [ATM10 SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51176063107),
[ATM11 SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51176056072)
and [26.3 SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51176075934)
profiles at `8bd57984` each passed 47 checks with nine captures. The
[modal unit checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51176048320)
also passed all three cases. At `9ab43a21`, [1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51177743877)
and [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51177753691)
passed the same 47 checks and nine captures.

In both pack comparisons, `decoration-picker` kept the original color
gradient, swatches, hex value and three buttons. SIU centers it over the
material rows and clips the underlying barrel, leaving the player window
visible. The cobblestone model and result in `decoration-preview` matched
the original. The six inherited material cells still showed generic
placeholder cubes. A [screen callback](../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopNativeSlotDecorations.java)
lets the native renderer draw these empty cells and their ghost materials.
Actual stacks, drag previews and clicks stay with the desktop.

The [1.20.1 Forge check](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51176069614)
at `8bd57984` passed the recipe but failed both server checks for changing
the tint and toggling the arrow. The official Forge core registers a
split-packet handler before the menu sync message. Its discriminator comes
from the installed channel's registered type. The Fabric port registers
the sync message first and uses zero. After the Forge channel lookup was
corrected, the [Forge 1.20.1 rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51178031902)
at `ceffe651` passed all 47 checks and captured nine frames.

At `415ad47d`, [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51179645810),
[NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51179651885)
and [Fabric 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51179658645)
each passed the same 47 checks and captured nine frames. In all three
`decoration-preview` comparisons, six translucent cobblestone icons now
match the original alongside the green arrows. The solid stack still shows
16, the 3D model is centered and the barrel output occupies its own cell.
The [modal and slot tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51179617618)
passed all four cases.

### Fabric ports

The [Fabric launcher](../qa/atm/fabric.py) stages the relevant unofficial
port, Sophisticated Core and Forge Config API Port under the hosted
runner's temporary directory. Fabric Loader 0.19.5 uses Fabric API
0.92.11+1.20.1 or 0.116.5+1.21.1. The launcher checks the published
hashes, exact mod versions and both remapped code sources. Captures
record the shipping and remapped archive hashes separately. The
[1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51177724481)
and [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51177732484)
Decoration Table runs at `9ab43a21` each passed 47 checks and captured
nine frames without Backpacks installed. The [1.20.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51178703430)
and [1.21.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51178710084)
at `9ee58ca4` each captured eight frames without SIU.

The first [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51177710106)
and [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51177716030)
Backpacks checks at `9ab43a21` opened the outer bag and installed Inception,
but the hosted screen consumed B before the desktop could target the child.
The Fabric screen now yields the backpack binding after text entry has had
priority. This exposed a second problem on [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51180080885)
and [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51180087843)
at `137365d3`. The Fabric port looks up another wrapper from the outer
inventory item and loses the parent menu's synchronized child slots.
The server sent 92 slots and the client built only the 36 player slots.
The [Fabric child context](sophisticated-fabric/src/main/java/com/salts_inventory_update/compat/sophisticated/mixin/BackpackChildContextMixin.java)
now reuses the preceding menu's wrapper on the client only when the saved
handler, identifier and parent slot all match.

Both original [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51178688235)
and [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51178696103)
profiles at `9ee58ca4` timed out opening the nested backpack without SIU.
The [1.21.1 diagnostic run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51180498449)
at `00c60399` logged 63 parent slots on both sides, followed by a 36-slot
child on the client and a return to the inventory menu on the server.
The native Fabric captures therefore establish the parent appearance only.

At `6608b50e`, [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51181941639)
and [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51181935499)
both reached the 54-cell iron backpack, returned to the parent and
reopened both menus with the side mouse button. Both runs then failed
on the equipment probe. The same [NeoForge run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51181542688)
at `8267b256` showed that the fixture retained a previous session ID
while reading the chest, and looked for the offhand in a configuration
that hides it. The fixture now records the newly opened menu and enables
the inventory HUD for the offhand stage.

The first Fabric `backpack-inception` comparison also showed the green
upgrade switch covering the right-hand settings tab. The port had retained
a translation based on the slot's old position after an upgrade replaced
its switch. The [shared rail geometry](sophisticated-backpacks/src/main/java/com/salts_inventory_update/compat/sophisticated/client/SophisticatedUpgradeRail.java)
uses the original row and positions the switch beside the relocated socket
on the left. The probe checks this alignment and confirms each switch
state on the server.

The [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51187519439)
and [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51187501035)
Fabric runs at `24e988bb` showed six player cells inside the backpack
after installing a tank. The ports expect a local click to resize the
menu, while SIU processes the change on the server. Updating the saved
column count alone left the client's slot list at its old size. The
[Fabric synchronizer](sophisticated-fabric/src/main/java/com/salts_inventory_update/compat/sophisticated/mixin/StorageContainerSynchronizerMixin.java)
sends the authoritative column count to the owning desktop session
before the newly indexed slots and explicitly clears empty sockets.
The receiving menu rebuilds its slots and upgrade controls. On 1.20.1
Core also scopes normal clicks to the current network session.

At `35afbf02`, [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51190779578)
and [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51190787070)
each passed 98 checks and captured 15 frames. A full bucket on the
Fabric port is 81,000 droplets. After filling, the 1.21.1 frame shows
seven columns and water in the gauge with the inventory on the right.
The 1.20.1 Inception frame shows the returned nine columns and the
switch in the left rail, clear of the tabs.

## Reproduction and remaining checks

- Use `tanks-` and `reference-tanks-` with 1.20.1, 1.21.1, 26.1.2, 26.2
  or 26.3. Compare gauge transfers, both bucket results and pump settings
  using the sequence above. The desktop also changes GUI scale from 2 to
  3 and back during a press. Release on the relocated gauge at each size.
  The next click should still have a full bucket and the original four targets.
- Use `mobile-` and `reference-mobile-` with any of the six targets to focus
  on In Motion. Compare the two bucket results in the minecart with the
  stationary tank where available. Close the source with the window open.
  Open both barrel settings screens and return with Escape. While riding
  each donkey, open the vehicle inventory, fit the saddle and toggle the menu.
  The 1.21.11 release has no tank. On 26.2 and 26.3 the stationary
  profiles use only Sophisticated Core and Storage, without In Motion.
  The 26.x In Motion fixtures also open a llama barrel, check that its
  equipment slot rejects saddles and equip a red carpet through the cell.
- Use `mounted-1.20.1` and `reference-mounted-1.20.1` for Create on Forge.
  Use `mounted-1.21.1` and `reference-mounted-1.21.1` for the ATM10 mechanical
  bearing, local block interaction, settings and disassembly. A minecart
  pass cannot establish Create behavior. Check the original storage block
  reappears after the bearing is removed.
- On either Create target use `mountedpack-` and `reference-mountedpack-`
  followed by the Minecraft version. Open a backpack on the rotating
  bearing and move 64 cobblestone into the first cell. Enter settings
  and return with Escape. Install an Inception upgrade and place an
  iron backpack in the second cell. Hover over it, press the backpack
  key and return to the parent. Confirm the parent still holds the
  first stack, child and upgrade when the bearing stops.
- Use `backpack-` followed by the Minecraft version for the six
  Forge-family targets. Start with only Sophisticated Core and Backpacks
  added to the matching SIU pair. Press B over a backpack in the
  inventory. Install a tank upgrade, compare the seven-column grid,
  then click the gauge with a water bucket. Confirm one bucket of water
  and an empty bucket on the cursor. Click again to recover the water,
  stow the bucket and remove the upgrade. Check that all nine columns
  return. Install Inception, toggle it off and on and place an
  iron backpack in cell two.
  Check the outer slot remains locked in both menus. Escape returns to
  the parent. B over an empty cell closes it and releases the lock.
  Rebind the shortcut to a side mouse button and reopen both items.
  Wear the same backpack and open only the character window. Then move
  it to the offhand and show both windows with the inventory HUD.
  Hover over each equipped item and press B.
  Confirm the source slot is locked on both sides only while open,
  and the iron backpack still occupies the second cell.
- On 1.21.1 and 26.1.2 run `wornpack-` followed by the version. Wear
  the bag in Curios, press B from the world and open Curios with G.
  Try taking the back slot before and after closing the bag. Reopen
  it, replace it on the server and check that the old window closes.
- Compare `stash-` and `reference-stash-` on the six Forge-family targets
  and both Fabric ports.
  Hold three stone over an empty backpack, check the indicator and
  hover hint and right-click to deposit. Repeat with five more stone.
  Carry the backpack and right-click seven dirt, return the backpack
  to its slot and press B over it. Check for eight stone and seven dirt.
  Close the menu, carry the bag over a chest stack of 32 dirt and
  right-click. Confirm the chest is empty and the reopened bag has
  39 dirt. With another window in front of a hosted storage cell, check
  the hint only appears over the frontmost eligible item.
- On the six Forge-family targets compare `decoration-` and `reference-decoration-`
  followed by the version. Insert a barrel, choose the main tint, confirm
  a color, clear it and toggle inheritance off and back on. Supply cobblestone in the top
  material slot. Check the preview and output, then take the barrel and
  confirm that material was consumed and the original barrel is gone.
  Use the top of a Limited Barrel II to open it. Check ordinary and
  limited barrel settings, Escape, the two contents and the hotbar
  using the [placed barrel procedure](#placed-barrels-and-escape-on-263).
- For the unofficial Fabric ports, append `-fabric` to the 1.20.1 or
  1.21.1 backpack, stash and decoration profiles and their native references.
- Additional manual checks include independent players on a dedicated server,
  linked storage across dimension changes and llama equipment before 26.x.
  In a multi-block Create build, open two barrels on one contraption and
  confirm their contents and settings remain independent.
