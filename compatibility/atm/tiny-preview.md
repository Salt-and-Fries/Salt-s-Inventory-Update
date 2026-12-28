# Tiny Multiblock Lib

[TinyPreview](../../functional-tests/src/main/java/org/siu/fixture/TinyPreview.java) uses the public `show_preview` item tag on both clients.
The hosted test pack opts gold into the preview and leaves iron out. It checks a
single held item, an empty target, the highlighted face, switching away and
back, then a normal main-hand placement. The integrated server checks that
the preview did not spend the stack or place the block early, then confirms
placement and consumption. There is no slot menu to split. The ghost belongs
in the world. The renderer and the settings page stay with the library.

The [options scenario](../../qa/atm/modoptions.py) also uses the actual loader
configuration factories. Both 1.20.1 editions and 1.21.11 Fabric have no such
factory. 1.21.11 NeoForge has one setting (3.1). The other releases have four
(4.0.1). Escape returns to the calling screen with no open desktop session.
The measurements below use the mean red channel minus blue over 18,000
pixels on the block face. Both clients gave the same rounded values, including
after switching away and back. Foreground masks on the configuration page
matched at the original coordinates.

| Target | Reference | Packaged SIU | Comparison | Empty / ghost / placed | Settings pixels |
| --- | --- | --- | --- | --- | --- |
| 1.20.1 Forge | [52218129921](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52218129921) | [52218126125](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52218126125) | [52219175925](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219175925) | 0 / 45 / 90 | Absent |
| 1.21.1 NeoForge | [52217630293](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52217630293) | [52217626536](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52217626536) | [52218360052](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52218360052) | 0 / 45 / 90 | 5,372 |
| 1.21.11 NeoForge | [52218371461](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52218371461) | [52217648385](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52217648385) | [52219180002](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219180002) | -1 / 54 / 95 | 2,336 |
| 26.1.2 NeoForge | [52218084127](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52218084127) | [52218080220](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52218080220) | [52219184104](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219184104) | -1 / 23 / 96 | 5,372 |
| 26.2 NeoForge | [52218091576](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52218091576) | [52218087870](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52218087870) | [52219188992](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219188992) | -1 / 23 / 96 | 5,372 |
| 26.3 NeoForge | [52218099393](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52218099393) | [52218095687](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52218095687) | [52219193011](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219193011) | -1 / 34 / 96 | 5,372 |
| 1.20.1 Fabric | [52218363771](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52218363771) | [52217641106](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52217641106) | [52219196904](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219196904) | 0 / 45 / 90 | Absent |
| 1.21.1 Fabric | [52218367497](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52218367497) | [52217644593](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52217644593) | [52219201042](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219201042) | 0 / 45 / 90 | 5,372 |
| 1.21.11 Fabric | [52218375072](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52218375072) | [52217651880](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52217651880) | [52219205101](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219205101) | -1 / 54 / 95 | Absent |
| 26.1.2 Fabric | [52219139804](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219139804) (adjusted) | [52219135674](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219135674) | [52219744544](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219744544) | -1 / 48 / 96 | 5,372 |
| 26.2 Fabric | [52219149428](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219149428) (adjusted) | [52219144546](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219144546) | [52219749315](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219749315) | -1 / 48 / 96 | 5,372 |
| 26.3 Fabric | [52219157942](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219157942) (adjusted) | [52219153620](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219153620) | [52219753254](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219753254) | -1 / 48 / 96 | 5,372 |

## Fabric 26.x launch and preview failure

Each published 4.0.1 JAR includes `tinymultiblocklib.accesswidener` but omits
the declaration in `fabric.mod.json`. The following failures occurred with the
unchanged upstream metadata, including in clients with neither SIU JAR.

| Release | Original failure | SIU before fix | First illegal field access | SIU without Tiny after fix |
| --- | --- | --- | --- | --- |
| 26.1.2 | [52218106970](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52218106970) | [52218103158](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52218103158) | `RenderType.state` during the preview | [52219162349](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219162349) |
| 26.2 | [52218114815](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52218114815) | [52218110977](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52218110977) | `LevelRenderer.submitNodeStorage` during world rendering | [52219166769](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219166769) |
| 26.3 | [52218122470](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52218122470) | [52218118675](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52218118675) | `LevelRenderer.submitNodeStorage` during world rendering | [52219171766](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52219171766) |

The three adjusted comparison clients register the publisher's original
file through the reference observer. Their receipts and comparison reports
record this change. No untouched client could provide these frames.

[Compatibility](../../compatibility/tinymultiblocklib/src/main/resources/siu-tiny-preview.accesswidener) grants access only to the render state,
textures, texture binding class, pipeline and submit storage. The 26.3 pipeline
uses the RenderPearl descriptor. Fabric applies those visibility changes on the
three releases even when Tiny is absent. There is no runtime listener or Tiny
dependency. The unrelated block-properties constructor stays private.
Recheck this declaration if upstream registers its own file.

These results cover the standalone pins. The [Starcatcher scenario](fishing.md)
covers the separate pack consumer. It bundles a different Tiny release.
