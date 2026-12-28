# Oracle Index

Use the publisher's standalone wiki, search and article screens. The
[driver](../../functional-tests/src/main/java/org/siu/fixture/OracleGuide.java) opens the wiki using its key binding,
dismisses it and activates the normally unbound search mapping with a
temporary key. Type `markdown`, follow the real result row and require its
target to become the active entry. Escape to the same search instance,
then to the game. Inventory must still open after the resource reload.
The 26.1.2 Fabric frame in [52250531457](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250531457) shows the navigation tree, selected
entry, article body and close and search controls together without an
inventory or desktop overlay. This tests the bundled developer guide.
It does not check every third-party book or external link.

## Search on Linux

Both pinned releases distribute Windows libraries only. The original
Linux runs [52247689567](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52247689567) and [52247698473](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52247698473) opened the wiki, reported that
search was unavailable and dismissed the search screen. The same failure
occurred with SIU in [52247694039](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52247694039). Oracle's published cross-platform
artifacts at [its releases page](https://github.com/Rearth/Oracle-Index/releases)
did not include versions 1.4.1 or 2.0.1 when inspected.

For isolated GitHub checks only, [the profile](../../qa/atm/oracle.py)
verifies the SHA-512 of the matching Maven artifacts, extracts just the
Linux x64 ONNX Runtime 1.20.0 and DJL tokenizer 0.31.1 libraries in the
temporary installation, and uses their supported runtime paths. ONNX
alone left a missing tokenizer in [52248939226](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52248939226). The directory override
also failed in [52249736716](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249736716). The full CPU library filename worked in
[52250526546](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250526546). Neither SIU JAR bundles those libraries or changes the
publisher's search implementation. These results cover the UI with its
native prerequisites available. **Unmodified Linux packs still have
the upstream search limitation.** Check Windows separately on the ordinary
pack by assigning the search key and following the same article.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.21.1 | NeoForge | [52250526546](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250526546) | [52251092956](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52251092956) | [52251849353](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52251849353) |
| 26.1.2 | NeoForge | [52251102418](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52251102418) | [52252062189](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52252062189) | [52252607629](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52252607629) |
| 1.21.1 | Fabric | [52251111720](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52251111720) | [52251107397](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52251107397) | [52251853603](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52251853603) |
| 26.1.2 | Fabric | [52251116276](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52251116276) | [52250531457](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250531457) | [52251940586](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52251940586) |
