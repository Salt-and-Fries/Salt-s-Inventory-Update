# ForceCraft

## Targets and original screens

| Upstream target | Publisher file | No-SIU openings on `01367759` |
| --- | --- | --- |
| 1.20.1 Forge 4.2.5 | [6107740](https://www.curseforge.com/minecraft/mc-mods/forcecraft/files/6107740) | [51353007345](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51353007345) |
| 1.21.1 NeoForge 6.2.9 | [10171053](https://www.curseforge.com/minecraft/mc-mods/forcecraft/files/10171053) | [51352986291](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51352986291) |
| 26.1.2 NeoForge 7.0.9, ATM11 | [9777701](https://www.curseforge.com/minecraft/mc-mods/forcecraft/files/9777701) | [51352977927](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51352977927) |
| 26.3 NeoForge 9.0.1 beta | [9979180](https://www.curseforge.com/minecraft/mc-mods/forcecraft/files/9979180) | [51352999583](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51352999583) |

The ATM11 profile stages the locked ReDarted resource pack (9272947) under the usual resource activation rules. Its block and item art includes the pack and belt, with no replacement GUI atlas. Matching an isolated frame does not establish pack activation or ordering. The 1.21.1 profile supplies the publisher's Patchouli dependency.

## Layout and ownership

* `forcecraft:infuser` retains the radial ingredient layout, tome and gem, tank, energy, progress and action buttons. The 26.x in-place guide takes the original 207 by 167 panel from (-20, 20), including the overhang and row that would otherwise be lost with the detached inventory. The publisher still selects entries and pages. The desktop modal suppresses covered slot hits. The legacy guide follows the publisher's book route. The container's unlocalized infuser title falls back to the translated block name.
* `forcecraft:force_engine` retains the four wells and both gauges. `forcecraft:force_furnace` keeps the corner upgrade and recipe control separately from the smelting area, omitting the original heading.
* `forcecraft:force_pack`, `forcecraft:force_belt` and legacy `forcecraft:spoils_bag` take the union of their own live cells. Pack rows follow the menu, including upgraded sizes. All four releases use extended menu factories. Only the pack and machines actually require a row count or position on the wire. The empty belt writer in [51355005924](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51355005924) caused a vanilla fallback before this distinction was made.
* Legacy `forcecraft:item_card` opens by crouch-use. The ten virtual slots comprise the preview and nine one-item samples. The save control uses the original upper-right corner. The authenticated route validates the exact opening card in hand, discards the JEI preview, and lets the publisher recalculate the result under the current crafting rules. The persisted ingredients and output come from that menu. Forge uses a channel discriminator and `RecipeContents` NBT. NeoForge uses two distinct payloads and the recipe-contents component.
* The 26.x `forcecraft:force` screen opens with the upstream Force key on an eligible item. The retained reservoir and input stay together. There is no item-card or spoils-bag menu in these builds.
* Shift-use on packs and belts opens `RenameAndRecolorScreen`. The 26.x Ender rod opens `ChangeEnderPosScreen`. These are standalone screens, with their own item actions and no menu or inventory grid. They remain native.

## Hosted comparisons

Original profiles ran at `22c256bf`. Desktop profiles ran at `22c256bf` on Forge and `3913396b` on NeoForge. Pair review jobs at `8a1538fd` and `e705caa0` matched the named frames. All five overview sheets per target were visually inspected.

| Target | Original | SIU | Review |
| --- | --- | --- | --- |
| Forge 1.20.1 | [51358776663](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51358776663) | [51358769134](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51358769134) | [51360450404](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51360450404) |
| NeoForge 1.21.1 | [51358784700](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51358784700) | [51359349489](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51359349489) | [51360824308](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51360824308) |
| NeoForge 26.1.2 | [51358734626](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51358734626) | [51359342631](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51359342631) | [51360831255](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51360831255) |
| NeoForge 26.3 | [51358742817](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51358742817) | [51359357191](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51359357191) | [51360837521](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51360837521) |

* Empty and loaded engine captures keep the fuel and throttle gauges beside the corresponding bucket pairs. The hosted actions feed a lava bucket and a water bucket, check both returned containers, and compare tank levels on both sides. The furnace upgrade stays reachable alongside the smelting wells. The test places a speed core into the real upgrade cell, which moved from slot 3 to 39 in 26.x.
* Loaded belt and pack cells retain their original spacing. The checks close and reopen storage, exercise the standalone rename and color controls and verify cancel behavior. Forge and 1.21.1 show the sampled ingredient and result without a second inventory. The two 26.x pairs show the Force key screen and Ender editor, plus the guide and a selected entry. No clipped guide actions or repeated inventory rows were visible.
* [Focused layout and mapping checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51357385583) passed at `a7cdf629`. They independently check extra pack rows, the guide overhang and both corner controls.

## Verification limits

The opening runs at the top used unmodified clients. Remaining coverage includes a browser-driven item-card transfer, all infusion outcomes, a live upgraded pack, sustained smelting and energy output, color and coordinate behavior after reconnect, and full-pack resource ordering.
