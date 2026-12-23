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

See [SmartFilterFixture](../../functional-tests/src/main/java/org/siu/fixture/SmartFilterFixture.java) and [fixture pins](../../qa/atm/fts.py). The initial 1.21.1 original missed JEI’s required Mezz Config dependency. The hosted launch now stages that pinned dependency with JEI. The driver exercises the actual target and completion callbacks, without simulating a continuous physical drag from a JEI sidebar. The isolated cases do not claim every rule type, nested logical expression, loader or mod combination.
