# Direwolf20 compatibility

## Building Gadgets 2 and Mining Gadgets

The [publisher pins and fixture setup](../../qa/atm/gadgets.py) cover the two pack versions and their Forge predecessors. The 1.20.1 fixture uses Mining Gadgets 1.15.7, file 4864219. The adjacent listing for 1.15.6 in the audit belongs to the same target. Building Gadgets 2 has a real server menu even though the original audit treated this project as a native tool.

| Target | Mining Gadgets | Building Gadgets 2 | Original | Desktop |
| --- | --- | --- | --- | --- |
| Forge 1.20.1 | 1.15.7 | 1.0.8 | [51289354465](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51289354465) | [51289347424](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51289347424) |
| ATM10, NeoForge 1.21.1 | 1.18.8 | 21.1.1 | [51288839193](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288839193) | [51288961142](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288961142) |
| ATM11, NeoForge 26.1.2 | 1.19.3 | 26.1.2.4 | [51288845535](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288845535) | [51288968957](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288968957) |

The hosted probes used real block interactions and opened the Void Junk filter from the held gadget's settings. The Forge pair used `2d42aa13`. The two NeoForge pairs above used original `a01182da` and desktop `123def0c`.

The two NeoForge runs with the publisher's native menu factory passed again on `75d6669c` ([51292698007](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51292698007) and [51292705809](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51292705809)). I compared all fourteen matched frames per target in [51294077603](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51294077603) for Forge, [51294070973](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51294070973) for ATM10 and [51294063422](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51294063422) for ATM11. The icon, tooltip, left tool well, five-button column, template preview, sample and cleared filter all align with the original states. ATM10's in-panel empty helper says “Modification Table” in both versions, while Forge prints instructions and ATM11 leaves the panel blank. The desktop uses the window bar as the sole exterior title. The filter keeps the sample cells but drops the original redundant item-name strip between the sample cells and inventory.

### Modification Table

The tool well stays attached to the left of the scroll panel. The separate player inventory supplies the tool and the Magnet card. Installing the card, hovering the icon and retrieving it must leave exactly one card in the player's inventory and no duplicate upgrade in the gadget.

The [first ATM10 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51284258075) exposed an empty panel after installation even though the server checks passed. Forge and NeoForge's older ScrollPanel implementations clip in framebuffer coordinates. During native capture, Core now projects those coordinates and the scrollbar vertices into the target, restoring the panel's blend behavior. [51286379080](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51286379080) checks the clip transform. The updated Forge and ATM10 captures show the Magnet icon in the upper left with the tool in the external well.

### Void Junk filter

The desktop protects the exact held gadget, presents the 27 sample cells without a duplicate inventory and sends a sample index to the owning server menu. Tests carry three coal, set a sample, return all three to the inventory, clear the sample and check server state. The tests also check that the source slot becomes movable after close. Using a native payload registration preserves the publisher's opening buffer.

### Template Manager

The text field, preview surface and two wells remain together with the original five controls on their right. The probe switches the materials view on and off, names a two-block copy and saves it to a blank template. Both legacy original screens and both legacy desktop captures have an empty preview after this exact operation. This does not demonstrate populated 3D rendering on those two releases. ATM11's matched state shows oak planks above stone in the desktop's transformed picture. The 26.1.2 adapter preserves the publisher's mesh, pan, zoom and rotation. The pre-fix [render failure](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51286906436) only occurred with block data present.

Desktop probes additionally rename the source with no template in the second well. In the original 1.21.1 screen, an absent template UUID repeatedly reset the name field in [51284399253](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51284399253). In the original 26.1.2 screen, the handler in [51284385408](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51284385408) updated a detached stack without committing it. The 1.21.1 correction stabilizes the empty identity while preserving real template changes. The authenticated 26.1.2 rename writes the copy back to the source slot and broadcasts the update. Neither changes the publisher's original screen outside SIU.

Remaining interaction checks include clipboard import and export, extended drag and wheel gestures, long material lists, and concurrent editing on separate clients.

## LaserIO

[LaserIO fixtures](../../qa/atm/laserio.py) cover 1.6.8 on Forge, 1.9.11 on ATM10 with Mekanism present, and 1.10.2 on ATM11. Initial unmodified runs [51289340322](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51289340322), [51288976028](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288976028) and [51288832197](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288832197) confirmed the laser node, item, fluid, energy and redstone cards, basic, mod, counting, tag and NBT filters, and the card holder. Only the ATM10 artifact registers the chemical card. Mod and basic filters share their menu and screen.

The desktop keeps the six face tabs and adjacent block indicators above the nine card wells. The overclocker remains at the lower right. The optional card holder attaches on the left and the tag and NBT sample attaches on the right. Nested cards need a return control above the holder. Sample clicks copy the cursor temporarily and preserve real cursor ownership. Editor settings are sent during the live native action since desktop sessions can end without calling the original screen's close handler. The native color dialog can only borrow a node that holds its exact menu instance.

The initial layout suite [51290345921](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51290345921) passed at `5edae11c`. The three initial desktop pilots reached the final save but lacked two required node assertions. Those runs do not count as acceptance. Follow-up checks include changes to held items, filter samples, color, face switching and a nested card return.
