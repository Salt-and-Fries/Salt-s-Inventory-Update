# Tool Belt

## Window boundaries

The [Tool Belt template](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/ToolBeltWindows.java) has two jobs. The storage window centers the live tool cells below the publisher's item title. The equipment window retains the active belt slot with its empty glyph and uses the localized belt name. The game's crafting grid, armor, offhand and player inventory stay with SIU. Tool Belt's independent V slot and Curios' belt group have different owners and can both be enabled. The R menu stays with the mod, including pointer selection and the swap request.

[ToolBeltSources](../shared/src/main/java/com/salts_inventory_update/compat/nativewindows/ToolBeltSources.java) reads the blocked inventory index. Some releases replace the source stack after a cell changes. A lock on the original object alone would miss this. The hosted checks inspect the source on both sides while the storage window is open and verify release after close.

## Release-specific failures

- [26.2 with Curios](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902345047) could use the belt's storage but never opened an equipment panel. Curios knew the slot definitions and had no entity assignment. Tool Belt 2.10.0 omits the player mapping and item tag in this release. The [entity resource](../versions/26.2/neoforge/src/main/resources/data/salts_inventory_compat/curios/entities/tool_belt.json) and [tag](../versions/26.2/neoforge/src/main/resources/data/curios/tags/item/belt.json) require both mods and reuse Curios' own belt group. They add no slot definition. Curios 16.0.1 and 17.0.2 also need explicit registration in the corresponding version gates.
- [26.3 with Tool Belt 2.11.0](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902349046) failed before the first insertion. A separate [run without SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51904842594) reproduces the same crash at `ItemContainerWrapper.java:32`. The publisher's wrapper dereferenced a missing container on fresh belts. It wrote only beyond the current list size, skipping insertion at the end and replacement in place. Removal also passed the pre-split copy back into the setter. The [wrapper correction](../versions/26.3/neoforge/src/main/java/com/salts_inventory_update/compat/toolbelt/mixin/BeltContentsMixin.java) supplies an empty view and handles replacement, clearing, append and the live remainder. It retains native gap handling and serialization. The [loader gate](../versions/26.3/neoforge/src/main/java/com/salts_inventory_update/compat/toolbelt/mixin/ToolBeltMixinPlugin.java) requires exactly 2.11.0. The correction also checks the wrapper holds a nonempty `toolbelt:belt`. Future versions do not match this gate. The audit had no later 26.3 publisher release to exercise.
- [The first retest](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51904829194) completed the empty, removal, gap and replacement checks. It stopped at R because the 26.3 QA input hook only modeled Shift. The new QA hook feeds the held key into the same input query already used by other versions. It is outside the production JARs.

## Focused GitHub runs

[Tool Belt](../../qa/atm/toolbelt.py) and [the standalone slot](../../qa/atm/beltslot.py) use [shared equipment pins](../../qa/atm/curios.py). The two pack rows resolve the pack files in isolated integrated-server clients. The original clients at `32fc79b46` use main-hand interaction, real menu clicks and the V binding in the absence of SIU. The extra native preview inside the desktop profile is a constructed client view.

| Target | Tool Belt / Curios | Original, 3 frames | With SIU and Curios | Revision | Checks |
| --- | --- | --- | --- | --- | ---: |
| Forge 1.20.1 | 1.20.03 / 5.14.1 | [51903738770](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903738770) | [51902810739](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902810739) | `0de0b8ca5` | 57 |
| NeoForge 1.21.1 | 2.2.10 / 9.6.1 | [51903742649](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903742649) | [51904833076](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51904833076) | `aebe766bd` | 74 |
| NeoForge 1.21.11 | 2.8.2 / 14.0.0 | — | [51902341228](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902341228) | `5f9223b67` | 57 |
| NeoForge 26.1.2 | 2.9.5 / 15.0.1 | [51903746455](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903746455) | [51904838111](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51904838111) | `aebe766bd` | 74 |
| NeoForge 26.2 | 2.10.0 / 16.0.1 | — | [51904503766](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51904503766) | `9ff3b3bd0` | 57 |
| NeoForge 26.3 | 2.11.0 / 17.0.2 | [Publisher crash](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51904842594) | [51906005303](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51906005303) | `51b59c95d` | 74 |

All successful desktop rows exercise two-cell storage, equipment, V while equipped in Curios, radial selection and server swap, unequipping and conservation on reopen. The 74-check runs additionally remove both tools and reopen an empty belt. They insert into the second cell first, replace it, return the displaced tool to the first cell and verify the two server cells, cursor and inventory. Tools are unstackable by default, so the partial split branch is covered by publisher bytecode inspection only.

With Curios absent, [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902815119) at `0de0b8ca5` and [NeoForge 26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903730169) at `32fc79b46` passed 35 checks each. These reject an axe in the V slot, equip a belt, reopen and recover it. With Tool Belt absent, the separate Baubley Heart Canisters runs on [1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902357894), [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51904507296) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51904510974) passed 120, 120 and 130 checks respectively. The last two used the updated Curios gate at `9ff3b3bd0`.

## Additional equipment and wheel comparisons

The following isolated pairs use the same pins on both sides at `54a086c6b`. The
[original wheel fixture](../../functional-tests/src/main/java/org/siu/fixture/BeltWheel.java)
puts the belt in the V slot, holds R, points at a tool, swaps and removes the
belt through V. It checks the server result and opens the same belt again.
The desktop uses Curios for equipment and checks that V remains independent.
Each desktop run logged 74 passing checks and nine frames. Both routes
check that the player keeps the selected tool and the belt gets the displaced shovel.

| Target | Original | SIU | Pixel comparison |
| --- | --- | --- | --- |
| Forge 1.20.1 | [52061355733](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061355733) | [52061352639](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061352639) | [52063147626](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063147626) |
| NeoForge 1.21.11 | [52061362003](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061362003) | [52061358829](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061358829) | [52063150820](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063150820) |
| NeoForge 26.2 | [52061368065](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061368065) | [52061365173](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52061365173) | [52062721218](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062721218) |

On Forge the iron pickaxe and axe occupy the same centered cell pair before
the swap. SIU moves the cells up 58 physical pixels and the inventory to its
own window. Both 1.21.11 wheels highlight the pickaxe and show its attack
statistics. On 26.2, both reopened belts contain the diamond shovel followed
by the axe. Neither tool overlaps the title or window controls.
The V screen preserves the empty belt glyph above the original offhand slot
and centers it alone on the desktop. The reviewer measured zero changed
pixels in both 72 × 36 storage crops and in the wheel's SWAP lettering on
all three targets. The first [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062715552) and
[1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062718465)
comparisons missed the off-white lettering. The corrected mask locates bright
glyphs in either image and still requires an exact color match.

## Capture comparison

At 1280 × 900 and scale 2, the 1.21.1 `toolbelt-storage` frames have the same pickaxe and axe in centered, adjacent 18-unit slots. The desktop window ends below the slot rims. The separate inventory is visible to the right, with the held belt still visible in the hotbar. In the 26.1.2 `toolbelt-slot` pair the outlined belt glyph above the original offhand slot is centered alone in the SIU equipment window. The surrounding mannequin and crafting slots do not appear twice. The desktop player is already wearing the other belt through Curios. On 26.3, `toolbelt-radial` highlights the iron pickaxe and shows its attack statistics. After the swap, `toolbelt-reopened` shows the previous diamond shovel in cell one and the iron axe in cell two. These selected images do not verify every scale, resource pack, upgraded capacity or non-default key binding.
