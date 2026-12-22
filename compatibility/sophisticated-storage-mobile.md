# Sophisticated Storage tanks and mobile storage

The ATM10 and ATM11 inventories missed a stationary tank menu and two families
of entity menus. Opening a barrel on a minecart, donkey or Create bearing
can produce a different menu type, source and settings packet from a placed
barrel. These routes live in Compatibility and use the host's installed
Sophisticated Core, Storage and optional add-on classes.

## Releases inspected

| Minecraft | Loader | Sophisticated Core | Storage | In Motion | Create Integration |
| --- | --- | --- | --- | --- | --- |
| 1.20.1 | Forge | 1.5.14.2419 | 1.5.32.2285 | 0.10.45.412 | 0.1.29.261 |
| 1.21.1 | NeoForge | 1.5.51.2541 | [1.6.30.2280](https://www.curseforge.com/minecraft/mc-mods/sophisticated-storage/files/10407987), 1.6.31.2284 | [0.10.40.413](https://www.curseforge.com/minecraft/mc-mods/sophisticated-storage-in-motion/files/10196808) | [0.1.25.260](https://www.curseforge.com/minecraft/mc-mods/sophisticated-storage-create-integration/files/9895343) |
| 1.21.11 | NeoForge | 1.5.2.2348 | [1.5.102.2142](https://modrinth.com/mod/sophisticated-storage/version/Y6cTQFva) | 0.10.32.361 | Parent dependency hold |
| 26.1.2 | NeoForge | 1.5.53.2545 | [1.5.146.2286](https://www.curseforge.com/minecraft/mc-mods/sophisticated-storage/files/10466923) | [0.10.42.424](https://www.curseforge.com/minecraft/mc-mods/sophisticated-storage-in-motion/files/10466982) | Parent dependency hold |
| 26.2 | NeoForge | 1.5.51.2546 | 1.5.146.2287 | 0.10.43.422 | Parent dependency hold |
| 26.3 | NeoForge | 1.5.53.2547 | 1.5.147.2288 | 0.10.43.423 | No target in audit |

ATM10 8.8 uses Storage 1.6.30.2280 and [Create 6.0.10](https://www.curseforge.com/minecraft/mc-mods/create/files/7963363).
ATM11 1.0.0 contains In Motion. The audited Create parent was unavailable on
1.21.11, 26.1.2 and 26.2 NeoForge. Keep those three dependency holds open.
Code gated by optional menu IDs cannot establish runtime compatibility on
targets missing a required parent.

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
| `sophisticatedstorageinmotion` | `moving_tank`, `moving_storage`, `moving_storage_settings`, `moving_limited_barrel`, `moving_limited_barrel_settings` | Vehicle dimension and UUID |
| `sophisticatedstoragecreateintegration` | `mounted_tank`, `mounted_storage`, `mounted_storage_settings`, `mounted_limited_barrel`, `mounted_limited_barrel_settings` | Contraption dimension, UUID, local block position and storage family |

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

## Reproduction and remaining checks

- Use `tanks-1.21.1` or `tanks-26.1.2` and the matching `reference-tanks-` and
  `reference-mobile-` profiles. Compare a water bucket before pickup, after
  filling and after draining. Close the source with the window open. Open
  both barrel settings screens and return with Escape. While riding each
  donkey, open the vehicle inventory, fit the saddle and toggle the menu.
- Use `mounted-1.21.1` and `reference-mounted-1.21.1` for the ATM10 mechanical
  bearing, local block interaction, settings and disassembly. A minecart
  pass cannot establish Create behavior. Check the original storage block
  reappears after the bearing is removed.
- Additional manual checks include independent players on a dedicated server,
  linked storage across dimension changes, llama equipment and resizing
  while dragging a fluid container.
  In a multi-block Create build, open two barrels on one contraption and
  confirm their contents and settings remain independent.
