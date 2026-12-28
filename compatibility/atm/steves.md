# Steve’s Carts

The `steves` hosted scenario uses the ATM10 lock for NeoForge 1.21.1 (1.2.18, PolyLib 2100.1.0-build.183, Architectury 13.0.12) and separate file pins for Forge 1.20.1 (1.1.21, PolyLib 2000.0.3-build.143, Architectury 9.2.14). The Forge runs use the hosted development remapper. The pack subset contains no other cart mods.

* Cart Assembler keeps the grouped module wells, hull preview, output sockets, information and assembly control together. Cargo Manager and Liquid Manager keep their four corner controls and central grouping button. Their two-part heading becomes one SIU caption. In the grouped cargo state, each black border follows its own group of slots.
* Upgrade windows follow the installed effect. Module input and thermal engine have different inventory geometry. A generic passive engine has no controls or storage of its own. Removing the player section would leave a blank card, so this case displays the upgrade’s localized effect descriptions.
* The modular cart is opened through a real entity interaction with a reinforced hull, coal engine, side chests and internal tank. Module coordinates come from the actual cart. Its direct vertex drawing and physical-pixel scissor need the desktop render target's offsets and scale. Earlier runs [51366576922](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51366576922) and [51366568485](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51366568485) passed functional checks but drew displaced wells and lost the engine label. The corrected [51368695357](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51368695357) and [51368688556](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51368688556) captures show the module headings, fuel text, controls and wells in their proper columns.
* PolyLib’s cart data receiver normally looks at the active player menu. A detached cart has its own menu. Resolve that packet by container ID and exact cart type while the desktop is active. Other machine controls already address the world target. Fake cells stay virtual. Module Toggler and External Distributor are slotless original control panels, so the original screens keep their own network lifecycle.

## Evidence

| Line | Original `f6ad044e` | Desktop `833decf7` |
|---|---|---|
| Forge 1.20.1 | [51367766289](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51367766289) | [51370489805](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370489805) |
| NeoForge 1.21.1 | [51367758994](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51367758994) | [51370483160](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370483160) |

The original runs capture 11 frames each. Both desktop runs pass 89 checks with 12 frames each. Compare `sc-cargo` and `sc-grouped` for the real grouping click and matching server state. The replacement of the original split header and alignment of colored controls are visible in both desktop runs. `sc-engine` shows the passive description. `sc-minecart` retains its scroll track and return button after the inventory has been separated.

The first runs used one modular build and three upgrade configurations. The freight checks below extend that baseline.

## Scrolling freight and owner removal

The later runs below add a long creative-hull cart alongside the reinforced cart. Both original clients stalled on a drag in [52232671914](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52232671914) and [52232663973](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52232663973). The stock superclass can consume the drag before the cart sees it. The reference driver records the same endpoint by clicking the track if needed. Both desktops must reach 198 and 0 by drag alone. The compatibility hook only takes over when the publisher already grabbed the thumb. It also avoids the stock wheel calculation when content fits, including a zero denominator at exactly 168 pixels.

In [52232660036](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52232660036) and [52232668085](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52232668085) a wheel step detached the track. A full 16-pixel item can start at Y=4, so the frame must include Y=3. In [52233520551](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52233520551) the hidden last rows were briefly visible to layout before the first render. Slot measurement now applies the same upper and lower limits as the native view. This leaves the publisher's menu indices and server inventory intact. The first subsequent NeoForge run [52234221025](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52234221025) timed out before opening an upgrade. The fixture now checks that the client has the right station, block entity, empty hand and standing posture before use. It also checks that the upgrade accepted the click.

Each packaged client at `1555b5d03` passed 108 checks and recorded 17 frames. Compare `sc-wheel`, `sc-bottom`, `sc-freight-move` and `sc-top`. The wheel and drag reveal the last stack of eleven diamonds in Side Chests. Shift-click clears the slot and moves exactly eleven into the player's inventory. The server counts both sides. After returning to the top the slot is parked again. Discarding the entity while the desktop is open releases the session. The stock menu always reports valid, so the original driver closes it before discarding. SIU checks cart life and dimension without adding a distance limit. The inventory after resource reload retains the stack.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52233532376](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52233532376) | [52235112716](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52235112716) | [52236389266](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52236389266) |
| 1.21.1 | NeoForge | [52233524478](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52233524478) | [52235108831](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52235108831) | [52235785243](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52235785243) |

Linked automation, moving range changes and a full production assembly cycle are separate from these menu and transfer checks. The creative hull exercises overflow without requiring the assembler to accept every combination of installed modules.
