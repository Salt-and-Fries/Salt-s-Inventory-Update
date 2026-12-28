# Sky Aesthetics

The renderer, settings and editor have no menu slots or server-side
inventory. Keep their original screens full-size. The [hosted route](../../functional-tests/src/main/java/org/siu/fixture/SkyEditor.java)
looks up at the sky, verifies the loaded configuration, checks the available
publisher controls and returns through inventory to the game.

* The 1.21.1 files 6787167 and 6787168 have a renderer and file
  configuration. No editor is registered. Check the sky before, during and
  after the inventory transition.
* Both 1.21.11 releases request a config screen. NeoForge handles the
  registration. Fabric ExoConfig 0.3.0 (7344957) logs a warning and drops it,
  reproduced in [52246958480](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246958480) and [52246954010](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246954010). Only with that release, Sky
  Aesthetics 2.0.16-alpha and Minecraft 1.21.11, Compatibility's
  [Mod Menu entry](../../compatibility/fabric-modmenu/src/main/java/com/salts_inventory_update/compat/modmenu/SaltsInventoryModMenu.java) instantiates the publisher's
  screen with the live config and the supplied parent. The Fabric reference
  first asserts the missing entry then constructs the publisher screen for
  visual comparison. The SIU client must reach it through Mod Menu.
* Both 1.21.11 files call the weather setting “Disable Custom Skies” as
  well. The first language resource lost to the publisher's on Fabric
  ([52249906545](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249906545)). [The corrected label](../../compatibility/versions/1.21.11/common/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin/SkyWeatherLabelMixin.java) only
  replaces that duplicate English pair when the language map is finalized.
  Clouds, weather and skies now have three distinct labels. Test with
  neither optional mod installed in [52250921840](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250921840) and [52250926004](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250926004).
* On 26.x use the editor key, start preview, peek into the world, return
  to the same editor and stop preview. Open Export and cancel it. Escape
  to the world and reopen inventory. Preview must be absent after closing.
  The 26.1.2 NeoForge file is ATM11's 9279606. The editor and export controls
  retain the publisher layout including its abbreviated tab captions.
  No file is exported or overwritten by the test.
* In Minecraft 26.2 vanilla Friends and the editor both default to **O**.
  The original client [52248371339](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52248371339) opened Friends, as did [52248388939](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52248388939) with
  SIU. Assign a free key in Controls if using the editor on this release.
  The test temporarily assigns K to the editor, presses it and restores the
  old key. SIU never rewrites saved key bindings.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.21.1 | NeoForge | [52246930658](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246930658) | [52246925652](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246925652) | [52247721939](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52247721939) |
| 1.21.11 | NeoForge | [52249901688](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249901688) | [52250917456](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250917456) | [52251858244](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52251858244) |
| 26.1.2 | NeoForge | [52246920538](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246920538) | [52246915936](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246915936) | [52247729058](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52247729058) |
| 26.2 | NeoForge | [52249275968](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249275968) | [52249271625](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249271625) | [52249915799](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249915799) |
| 26.3 | NeoForge | [52248383054](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52248383054) | [52248377399](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52248377399) | [52249289394](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249289394) |
| 1.21.1 | Fabric | [52248360337](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52248360337) | [52248354930](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52248354930) | [52249293914](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249293914) |
| 1.21.11 | Fabric | [52249911290](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249911290) | [52251935762](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52251935762) | [52252602305](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52252602305) |
| 26.1.2 | Fabric | [52248405515](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52248405515) | [52248399876](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52248399876) | [52249302892](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249302892) |
| 26.2 | Fabric | [52249284924](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249284924) | [52249280740](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52249280740) | [52250095815](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52250095815) |
| 26.3 | Fabric | [52246949739](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246949739) | [52246944846](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246944846) | [52248426665](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52248426665) |
