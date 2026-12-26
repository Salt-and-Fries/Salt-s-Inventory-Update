# Additional Enchanted Miner (QuarryPlus)

## Routes and pack settings

[Hosted profiles](../../qa/atm/quarry.py) and the [release lock](../../qa/atm/quarry.json) select QuarryPlus and its Scala runtime per loader. The two pack-version NeoForge profiles use the exact pack files for projects 320926 and 282837. The isolated profiles exercise upstream defaults, including the machines normally unobtainable through pack crafting.

ATM10 8.8 disables the Advanced Quarry, Repeat Tick Module and Remove Bedrock Module in `config/quarryplus.toml`. Its QuarryPlus and AdditionalEnchantedMiner KubeJS scripts remove the advanced recipe and replace the basic one. ATM11 1.0.0 does the corresponding recipe changes in `kubegroovy/server_scripts/recipes/quarryplus.groovy`. Both retain the Enchantment Mover. The full-pack scenario opens that block, inserts a real enchanted pick and a quarry, clicks transfer, and checks both stacks on the integrated server. This tests the action independently of recipe availability.

[QuarryMenus](../quarryplus/src/main/java/com/salts_inventory_update/compat/nativewindows/QuarryMenus.java) covers the Enchantment Mover, Placer Plus, Remote Placer, Solid Fuel Quarry, Advanced Pump, Advanced Quarry, Chunk Marker, Flexible Marker, Debug Storage and Y Setter. NeoForge opens a module rack from the basic quarry and from the advanced quarry and pump buttons. Fabric instead has a basic quarry fluid toggle and no rack buttons. The two platforms also open Filter Modules from the held item. The session records its block or item source. Server controls use the native message handler with the active menu and its original target. The two advanced module transitions replace the machine page under server authority. The client drops late updates for incompatible menus, rebuilds marker controls on resize and refreshes debug list data when the machine snapshot changes.

[1.20.1](../versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/ClassicQuarryMenus.java) has a separate menu family. Both loaders have Placer Plus, Remote Placer, Filler, Advanced Quarry, Flexible Marker, Chunk Marker and Y Setter. Fabric adds the basic quarry. Forge adds Enchantment Mover, Book Mover, Solid Fuel Quarry, Workbench, Advanced Pump, the module rack, Creative Generator, Mini Quarry and the handheld filter. The earlier Fabric ledger note incorrectly attributed the Forge mover and expanded filters to this build.

## Corrections and checks

* Compare the [original 1.20.1 Fabric marker](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51276670240) and [earlier desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51278474681). Fabric's lower buttons extend to y125 and its distance shares a line with the inventory label. The previous crop lost the lower seven pixels and the value. [ClassicQuarryWindows](../versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/ClassicQuarryWindows.java) keeps the full button band and only the centered value below it. In the new pair, Down reads 1, both coordinate bounds reflect the changed floor and the duplicate player inventory is gone. The test clicks both buttons at y123, checks the changed and restored bounds on the server, and also reverses a 16-block marker step and a 16-block advanced quarry adjustment.
* Untouched 1.20.1 Forge filters write item data without a row count. The [original 4c4954dbc run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51278065675) reopens an expanded module but fails to reopen the two-row default. [The row reader](../versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/ClassicQuarryRowsMixin.java) preserves the default for missing row data. Keep that upstream failure visible when comparing captures.
* [QuarryFixture](../../functional-tests/src/main/java/org/siu/fixture/QuarryFixture.java) now exercises the two-, four- and six-row item forms. The largest starts with 53 different block items, places coal through the final cell and checks all 54 in order on reopen. The two pack-version NeoForge pairs show the same six complete rows through the lower-right coal with one desktop title. Server checks cover persistence, the held source, duplicate exclusion and release.
* Modern clients verify counts of movable controls after resizing to GUI scales 3 and 2, changing and restoring live settings, moving the enchantment and scrolling a refreshed debug list of eight stacks. NeoForge additionally verifies both module page replacements on the server.

## Hosted runs

Entries show the tested revision, passing desktop steps and assertions, and frame count. A blank original means there is no separate reference in this table. The two early pilots precede the six-row extension.

| Minecraft | Loader | QuarryPlus | Original | Desktop | Passing | Frames |
| --- | --- | --- | --- | --- | ---: | ---: |
| 1.20.1 | Fabric | 20.1.1556 | [9cc0cd611](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894871693) | [9cc0cd611](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894868352) | 112 | 22 |
| 1.20.1 | Forge | 1201.1.136 | [stock failure](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51278065675) | [ba3cc4769](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894501936) | 238 | 33 |
| 1.21.1 | Fabric | 21.1.171 | | [97b889e7c](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894227927) | 183 | 33 |
| 1.21.1 | NeoForge | 21.1.171 | [ba3cc4769](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894513634) | [ba3cc4769](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894505740) | 236 | 37 |
| 1.21.11 | Fabric | 21.11.172 | | [0cdb5f156](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51895421418) | 234 | 37 |
| 1.21.11 | NeoForge | 21.11.172 | | [0cdb5f156](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51895424875) | 236 | 37 |
| 26.1.2 | Fabric | 26.12.173 | | [0cdb5f156](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51895428330) | 234 | 37 |
| 26.1.2 | NeoForge | 26.12.173 | [ba3cc4769](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894517101) | [ba3cc4769](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894509974) | 236 | 37 |
| 26.2 | Fabric | 26.20.174 | | [0cdb5f156](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51895431926) | 234 | 37 |
| 26.2 | NeoForge | 26.20.174 | | [0cdb5f156](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51895435262) | 236 | 37 |
| 26.3 | Fabric | 26.30.176 | | [0cdb5f156](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51895438806) | 234 | 37 |
| 26.3 | NeoForge | 26.30.176 | | [97b889e7c](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894231469) | 185 | 33 |

These isolated checks exercise representative controls and an integrated server. Separate remote players changing the same machine concurrently, very large debug storage contents, sustained quarry workloads and the full-pack mover cases require their own evidence.
