# Entangled

[The hosted scenario](../../qa/atm/entangled.py) uses the exact audited
Entangled 1.3.22 file for each target and only the two required SuperMartijn642
libraries. The 1.20.4 filenames cover Minecraft 1.20.1 in both loader manifests.
The 26.2 NeoForge Config Lib file has `1.1.8a` in the filename and reports
`1.1.8+a` to the loader. The receipt checks the reported version as well as
the published artifact hash.

| Target | Original | Desktop | Visual comparison |
| --- | --- | --- | --- |
| 1.20.1 Forge | [52216870548](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52216870548) | [52216866978](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52216866978) | [52217788685](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52217788685) |
| 1.21.1 NeoForge | [52215933828](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52215933828) | [52216670140](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52216670140) | [52217363333](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52217363333) |
| 1.21.11 NeoForge | [52216698259](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52216698259) | [52216693495](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52216693495) | [52217381229](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52217381229) |
| 26.1.2 NeoForge | [52215941968](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52215941968) | [52216673910](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52216673910) | [52217367551](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52217367551) |
| 26.2 NeoForge | [52217358908](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52217358908) | [52217353930](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52217353930) | [52217934501](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52217934501) |
| 26.3 NeoForge | [52216731979](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52216731979) | [52216728216](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52216728216) | [52217394818](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52217394818) |
| 1.20.1 Fabric | [52216878438](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52216878438) | [52216874479](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52216874479) | [52217792475](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52217792475) |
| 1.21.1 Fabric | [52216681429](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52216681429) | [52216677606](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52216677606) | [52217372036](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52217372036) |
| 1.21.11 Fabric | [52216707183](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52216707183) | [52216702741](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52216702741) | [52217385399](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52217385399) |
| 26.1.2 Fabric | [52216689687](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52216689687) | [52216685107](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52216685107) | [52217376884](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52217376884) |
| 26.2 Fabric | [52216724202](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52216724202) | [52216720151](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52216720151) | [52217390251](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52217390251) |
| 26.3 Fabric | [52216740668](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52216740668) | [52216736519](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52216736519) | [52217399244](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52217399244) |

Every desktop reported 32 passing steps and nine captures, including the shared
world and reload steps. The hosted originals and desktops used `3467652c3`
for 1.20.1 and `79f6de871` for 26.2 NeoForge. The two pack-version originals
used `0e2492aec`. The remaining original and desktop runs used `48bb18a3d`.
These are isolated integrated worlds. The runs cover the binder without Jade,
cross-dimension travel, chunk unloading or additional players.

## Player interaction

The [fixture](../../functional-tests/src/main/java/org/siu/fixture/EntangledFixture.java)
places a source, relay and adjacent unpowered lamp. The binder is selected in
the first hotbar slot. Using it on the empty relay first gives the native red
warning. Use it on the redstone block and the source is highlighted. The
inventory tooltip includes the dimension, block name and actual coordinates.
The SIU inventory is detached. Its default HUD owns this slot, so the test
locates it through the HUD transform. The vanilla inventory contains its own
hotbar. Hard-coding the inventory window for both originally failed to hit the
SIU slot.

Using the binder on the relay connects it. The server and client see the lamp
light up. Sneaking and using the binder in air removes the target line from
the tooltip while the lamp stays lit. Sneaking and using an empty hand on the
relay breaks the link and turns the lamp off. The server still owns the source
block and one binder. These actions stay with Entangled. They need no additional
container or replacement tooltip in Compatibility.

All five action messages matched in color and position. The anchored tooltip
comparison matched 4,196 foreground pixels while selected and 2,500 after
clearing. It checks the fixed portion of the target line because world spawn
coordinates differ. The gameplay assertions check each client's full coordinate
string and read the selected position back on the server.
