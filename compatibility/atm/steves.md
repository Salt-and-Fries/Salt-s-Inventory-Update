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

This is one modular build and three upgrade configurations. It does not exercise every module, a long scrolled module list, moving-cart range changes, a complete assembly cycle or automation between a live distributor and manager. For those cases, link an assembler and upgrades, assemble a cart with enough modules for multiple pages and run it between linked managers. Check slot and hover alignment after scrolling and resizing, grouped transfers, fluid quantities and closure when the cart is removed.
