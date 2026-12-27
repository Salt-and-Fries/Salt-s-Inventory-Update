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

## Production, extra storage and recipe transfer

The four-row upgrade is applied to the same publisher storage already
holding coal. On reopening, the probe checks for 40 storage cells and
36 player slots, clicks a diamond into the very last cell, closes the
pack and checks both corners again on the server and client. The upgrade
itself is fixture setup. The probe exercises the menu that reads that
capacity when opened from the player's hand.

In the furnace the script installs a speed core, adds one cobblestone
and one coal, waits for the real output, and Shift-clicks the stone
into inventory. It checks the server count, empty input, fuel, output
and cursors. The 1.20.1 and 26.1.2 original and desktop frames keep the
flame below the input and a single stone in the result. Only 26.x has
the vanilla book button below the upgrade. In the 26.1.2 pack frames
the coal and diamond occupy the same first and fortieth cells, with no
duplicated inventory rows.

On both legacy releases the desktop also reopens a manually saved oak
log card and uses the actual JEI transfer button to replace that design.
The nine iron samples and matching block preview are virtual. Reusing
the old transfer after closing does not reopen the editor. The saved
card reopens from the same hand with all nine samples, a single block
preview, no real iron and the original three logs. In both
`fc-card-jei-preview` captures, the card and the Crafting recipe are
visible side by side. Neither obscures the save checkmark.

At `18965a062`, Forge 1.20.1 passed [52064512753](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064512753) and [52064509847](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064509847),
with 192 desktop checks and 23 frames. NeoForge 1.21.1 passed
[52064506939](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064506939) with the same desktop counts. On NeoForge 26.1.2 the
original [52064518501](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064518501) and desktop [52064515573](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52064515573) passed with 172 desktop
checks and 22 frames. Reload warnings also appeared without SIU,
including a missing fluid model texture on Forge and subtitle keys on
26.1.2. The reviewed machine and pack textures remained present.

On 26.1.2 at `c24179873`, the original [52065451300](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065451300) and desktop
[52065448266](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52065448266) passed the furnace recipe book check. The 182 desktop
checks and 25 captures include opening the book, typing `smooth stone`,
selecting the one result, placing the stone just earned and collecting
the finished smooth stone. The server retains the speed core and
receives exactly one smooth stone. The `fc-book` frames show the same
left attachment with an unobstructed search field, recipe and toggle.
The separate player inventory sits below the furnace on SIU.

At `2aba52e02` NeoForge 26.3 original [52066717215](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066717215) and SIU [52066713981](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066713981)
passed with the same 182 desktop checks and 25 frames. In `fc-placed`,
both clients show stone above the flame, a partially filled arrow
and a single matching result in the book. The transient recipe
notification stays clear of the desktop controls. The 1.21.1 original
[52066720147](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066720147) at this revision confirms the expanded pack and smelting
sequence, including the coal and diamond in opposite corners.

## Verification limits

The opening runs at the top used unmodified clients. Remaining coverage includes other infusion outcomes, sustained automation and energy output, color and coordinate behavior after reconnect, and full-pack resource ordering.
