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
| 1.21.1 | [51255992474](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51255992474) | [51257253362](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51257253362) at `19a1caab` | 541 checks and 72 frames |
| 26.1.2 | [51255998137](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51255998137) | [51256003248](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256003248) at `07980fc9` | 541 checks and 72 frames |

These clients cover 64 forms, including the Souls laser base. Compare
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
`c8104545` covers this adjustment. The earlier desktop captures predate it.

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

## Conveyor and transporter

Seven conveyor upgrades and three transporter connectors use distinct custom
controls on two menu types. The fixture aims at the selected upgrade's actual
voxel shape. On a transporter the center toggles direction, so use a visible
rim. After the click, compare the menu facing to the installed part. The
title comes from the exact publisher key for that upgrade and follows the
current language resources.

## Acceptance still open

Keep the production Forge namespace, full-pack integration, long translations,
small windows, loaded and powered machines, inventory movement under contention,
world transitions and dedicated-server sessions visible. These isolated runs
provide no frame-time or memory comparison.
