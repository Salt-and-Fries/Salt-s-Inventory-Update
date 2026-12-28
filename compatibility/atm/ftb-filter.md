# FTB Filter System

The Smart Filter opens `FilterScreen` directly and uses a nested `ItemConfigScreen` for an item rule. The editor has no player slot grid or server container to detach. FTB owns these screens, the selection model, cancellation and the hand-specific update. A second SIU editor or menu would duplicate that state.

The hosted `fts` profiles use the actual JEI runtime's ghost ingredient handler. They equip two indistinguishable fresh filters and leave seven emeralds in the inventory. Use the offhand filter, choose Add and Item, submit an emerald to the registered target, accept the picker and save. Check the original filter serialization on both sides. Reopen, choose a diamond, cancel the nested picker and cancel the parent. The offhand rule must still contain emerald, the main-hand filter must still be pristine, all seven emeralds must remain and the cursor and player menu must return to normal.

| Isolated NeoForge client | Original | With SIU |
|---|---|---|
| ATM10 1.21.1, FTB Filter System 21.1.5 and JEI 19.76.1.484 | [687edf7b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51312512678) | [687edf7b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51312518970) |
| ATM11 26.1.2, FTB Filter System 26.1.2.3 and JEI 29.54.0.123 | [687edf7b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51312505194) | [687edf7b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51312524889) |

Both pack-version SIU runs passed 23 checks with six captures. Both originals also passed. At GUI scale 2 the paired 1.21.1 picker captures match in selection, search, tooltip, item grid, scrollbar and Done/Cancel positions. The 26.1.2 preview pair shows the same saved rule, actions and hierarchy. The original frame catches the rename pencil over the left title edge, while the SIU frame places it after the label. There is no SIU title or screen adapter in this path.

## Additional isolated releases

Forge 1.20.1 [3cf763ec](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317140137), Fabric 1.21.1 [3cf763ec](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317174364), Fabric 1.21.11 [d870727d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317355303) and Fabric 26.1.2 [3cf763ec](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317167105) each passed the same 23 checks with six captures.

NeoForge 1.21.11 [dbd09077](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51322257562) also passed 23 checks and six captures. This profile uses NeoForge 21.11.44 for the pinned JEI and Mezz Config requirements.

Fabric 1.20.1's [d870727d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317362156) found a missing registered ghost handler. Filter System 20.0.1 file 6466152 includes its JEI integration but omits the `jei_mod_plugin` entrypoint. Compatibility loads a Fabric-only JEI plugin for this exact release. It checks whether the publisher already supplies the entrypoint before delegating registration of the original item, NBT and mod handlers. [The corrected client at 0740d5f3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51319575112) passed all 23 checks with six captures.

See [SmartFilterFixture](../../functional-tests/src/main/java/org/siu/fixture/SmartFilterFixture.java) and [fixture pins](../../qa/atm/fts.py). The initial 1.21.1 original missed JEI’s required Mezz Config dependency. The hosted launch now stages that pinned dependency with JEI. The driver exercises the actual target and completion callbacks, without simulating a continuous physical drag from a JEI sidebar. The isolated cases cover the item rule. Other rule types and nested logical expressions remain outside these captures.

## Independent hand edits and native search

A second branch in the same world now opens the main-hand filter, clicks the pencil, types **Gems**, presses Enter and adds an Item rule. In the original Creative picker the driver types **diamond** and clicks the actual diamond result by inspecting its widget stack. The picker and parent each receive Done. Closing and reopening must retain Gems and the diamond rule in the main hand. The offhand filter must still hold emerald with no diamond or Gems title. Both client and server check all seven source emeralds, the player menu and empty cursor.

| NeoForge target at `d0cf8ded4` | Original | With SIU |
|---|---|---|
| 1.21.1 | [10 frames](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944907383) | [49 steps and checks, 11 frames](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944903868) |
| 26.1.2 | [10 frames](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944914412) | [49 steps and checks, 11 frames](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944910692) |

The [1.21.1 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945628831) and [26.1.2 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945754258) pair the nine editor states and the inventory after reload. The [NeoForge 1.21.11 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944921983) also passed 49 steps and checks with 11 frames. The 1.21.1 picker pair shows the same diamond search, filtered grid, hover description, selected-item field and unobstructed Done and Cancel buttons. The 26.1.2 reopening pair preserves the custom title and pencil, the diamond child under the root rule and the right-side actions. SIU leaves those native screens in place. Its held-item and inventory state checks run before opening the desktop inventory again.

## Independent drafts on 1.20.1

FTB Filter System 20.0.1 hands its editor a mutable tree from the parser cache. A second new filter uses the same empty key. In the [unmodified Forge run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946230151) the first emerald rule appears under **Gems** before any main-hand rule has been entered. The [initial Fabric desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944918168) had the same defect. Both stopped at `fts-primary-save` because the second filter did not contain exactly the intended diamond rule.

The 1.20.1 client now gives the editor a fresh tree from FTB's uncached parser when SIU is active. The mixin plugin checks the original cached call site. Invalid filters retain the publisher's error handling. The later editors already parse private drafts. Neither the parser's general cache nor the network format changes.

[Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946609783) and [Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946613220) at `b5f535b2d` each passed 50 steps and checks with 11 frames. The Forge **Gems** screen now has an empty root, with unchanged controls and placement. The reopened Fabric screen shows just the diamond child. The server kept the offhand emerald rule and seven loose emeralds intact.

Fabric 1.21.1 ([51948794688](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51948794688)), 1.21.11 ([51948797928](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51948797928)) and 26.1.2 ([51948800952](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51948800952)) at `87fd96d1b` each passed 49 checks and stages with 11 frames. In the reopened editor, **Gems** contains a single diamond branch. The offhand draft keeps its emerald rule. Selecting the root leaves **Add** active and disables the controls for editing a child.

## Full-pack editor

At `993d87127`, the [ATM11 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949914455) passed 476 stages and checks with 70 captures. Its JEI ghost handler, cancelled edit, restored offhand rule, main-hand search and paired server state checks all passed. The reopened **Gems** editor shows one diamond rule and a selected root. The [original client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949918159) failed before this case on the duplicate Theurgy **Mercurial List Filter** in Creative. The ATM11 filter picker itself calls `CreativeModeTabs.tryRebuildTabContents` in `ItemConfigScreen.ItemSource` to build its search index. The complete original editor comparison therefore comes from the isolated 26.1.2 release above.

ATM10's [desktop client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949908012) at `993d87127` passed 688 checks and stages with 112 frames. The [original client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51951565204) at `8f0818ebe` recorded the comparison, then failed validation because the observer treated guidebook pages as machine editors. Both **Gems** screens retain the selected **Root (All Of)**, one diamond rule, Add, Delete, Configure, Done and Cancel. The first rendered SIU frame has the pencil over the title edge, reversing the earlier isolated 26.1.2 comparison. In FTB 21.1.5 and 26.1.2.3, `FilterScreen` assigns the pencil's horizontal coordinate after drawing the widgets. Its settled position follows the measured title width on both clients.

The [1.21.1 reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51953888012) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51953884482) at `3fcf2914c` wait for the actual pencil position before clicking or capturing. The pencil follows the right edge of **Gems** with no overlap. The desktop passed 49 checks and stages with 11 captures.

## Waiting for the item picker

The profiled ATM11 run [52384046900](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52384046900) restored the offhand emerald rule, then timed out on `fts-reopen-choose`. The failure frame shows the editor with the popup dismissed. `SelectionPanel.setVisible` exposes the buttons immediately. The subsequent render establishes the panel bounds. Before that render, `FilterScreen.mouseClicked` treats a click at the item's nominal center as an outside click and closes the options.

At `ccc5c748f`, [both observers](../../functional-tests/src/main/java/org/siu/fixture/SmartFilterFixture.java) wait for the publisher's own panel hit test to accept the center. They still click the button once, select a JEI ingredient, cancel the second edit, save a different filter in the main hand and check both hands on the server. No production behavior or timeout changed.

* 1.20.1 Forge [52388702892](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52388702892) passed 50 checks with 11 captures.
* 1.21.1 NeoForge [52388718901](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52388718901) and 1.21.11 NeoForge [52388724175](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52388724175) each passed 49 with 11 captures.
* 26.1.2 NeoForge original [52388708077](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52388708077) and SIU [52388713479](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52388713479) passed. SIU recorded 49 checks and 11 captures. Review [52389553586](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52389553586) shows matching item choices and the separate saved emerald and diamond rules.
