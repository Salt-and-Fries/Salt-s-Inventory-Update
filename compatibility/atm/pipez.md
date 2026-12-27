# Pipez extraction arms and filters

The [publisher pins](../../qa/atm/pipez.py) cover Forge 1.20.1 and five
NeoForge releases. The item arm opens directly. The universal arm has a
separate type rail. Both profiles place a barrel on the south side, install
the Ultimate Upgrade and target that connected arm. This matters on Forge,
which checks the player's aim on the server.

## What owns the input

The [template](../pipez/src/main/java/com/salts_inventory_update/compat/nativewindows/PipeWindow.java)
keeps the original filter rows, selection, scrollbar, mode buttons and text
fields. Only the universal window adds the connecting tabs on the left.
The editor has 36 player cells and no machine slots. Its item and destination
wells are native controls. The detached inventory must remain the only
physical player grid.

The original [52035347356](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035347356)
adds a sample before native quick move. The detached player click originally
lost that step in [52035343438](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035343438). The focused pipe now sees a physical Shift-click
on its matching unlocked player cell before the normal transfer. The extractor
calls `addQuickFilter`. The editor invokes only `onInsertStack(ItemStack)`,
so optional Mekanism overloads do not need to load. A directed transfer API
call and a Shift-click with the inventory focused both leave the pipe unchanged.

Several actions replace the menu. For example, the first repaired sample
in [52036482595](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52036482595) replaced session 6 with 7. The [server bridge](../pipez/src/main/java/com/salts_inventory_update/compat/nativewindows/PipeSessions.java)
validates the current pipe, face, message kind and type index, then lets
the publisher open its successor. The checks require that the old window
is gone and verify stock and filters on the new server menu.

## What to look for

* Compare `pipe-controls` in [52038021020](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038021020) and [52038017890](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038017890). Both show
  diamond, emerald and gold, the three mode icons and enabled edit controls.
  The desktop keeps the rail out of the title and the inventory below it.
  Scroll down one row and back, select the saved stone entry, edit and
  cancel, then remove only stone. Check redstone, distribution and inversion
  independently on the server.
* In the editor, Shift-click emerald, Shift-click the well to clear, then
  copy five carried gold ingots and return them. Cancel must leave the original
  stone row intact. The paired checks at `67eb25862` passed on 1.21.1
  ([52039736187](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039736187) and [52039733131](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039733131)) and 26.1.2 ([52039742279](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039742279) and [52039739175](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039739175)).
* Edit diamond and copy the marked Filter Destination Tool into the second
  well. Clear with an empty click and copy again. The first field must
  remain diamond. Submit, reopen the same arm, and check the exact barrel
  position and north face only on diamond. One tool must remain in inventory.
  The fixture uses the publisher's setter to prepare the tool. Marking a
  block out in the world is separate from this screen test.
* Only publisher files 4916633 and 8351631 include the JEI plugin and
  `FilterScreenGhostIngredientHandler`. The native check calls the live JEI
  target. The desktop cancels a drag, drags a crafting table from the real
  browser, opens its recipe and submits the editor. The desktop tooltip in
  `pipe-jei-applied` follows the pointer over the sample. No physical table
  appears. Files 8351633, 8351634, 8630085 and 9027386 lack that plugin.
  They retain the physical sample and typing paths.

## Hosted results

These pairs reached the marked destination, physical editor samples, control
changes and the final reopen on both sides. The desktop counts include
explicit checks that the wrong focus and a directed transfer cannot add
a filter. JEI interaction applies only on the two releases with the plugin.

| Release | Source revision | Original | Desktop | Desktop checks / captures |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge | `b85c5d5c5` | [52041036027](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041036027) | [52041032912](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041032912) | 157 / 29 |
| 1.21.1 NeoForge | `153b89eea` | [52040449009](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040449009) | [52040445458](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040445458) | 157 / 29 |
| 1.21.11 NeoForge | `b85c5d5c5` | [52041042357](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041042357) | [52041039227](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041039227) | 136 / 25 |
| 26.1.2 NeoForge | `153b89eea` | [52040455815](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040455815) | [52040452547](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040452547) | 136 / 25 |
| 26.2 NeoForge | `b85c5d5c5` | [52041048566](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041048566) | [52041045595](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041045595) | 136 / 25 |
| 26.3 NeoForge | `b85c5d5c5` | [52041054676](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041054676) | [52041051623](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041051623) | 136 / 25 |

In the two pack-version `pipe-route` pairs, diamond stays visible above the
destination well. The tool tooltip follows the player inventory cell below
the window. The editor's values match the selected tool, including north
face. Barrel coordinates naturally vary across worlds. The comparison
therefore excludes the coordinate string while the two clients check the
actual destination on their own server. The `pipe-controls` views show the
same ordered three sample rows, three type icons and the barrel on diamond.

The strict original versus desktop reviews on Forge 1.20.1 ([52042589491](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52042589491)),
NeoForge 1.21.11 ([52042135215](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52042135215)), 26.1.2 ([52042108766](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52042108766)), 26.2 ([52042593202](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52042593202))
and 26.3 ([52042596715](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52042596715)) found zero differing pixels in the filter list and
controls, three tab icons, editor fields, destination well, modes or actions.
On 1.21.1 ([52042782488](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52042782488)) the same comparisons matched except for four pixels
in the three tab icons. The largest absolute channel change was 13.

### How the 1.21.1 tab pixels were checked

The [fixture](../../qa/atm/pack10.json) uses CurseForge project 443900,
file 8351631. In that archive, `ExtractScreen` calls the ordinary item
renderer on `PipeType.getIcon()`. The item and fluid models inherit
`assets/pipez/models/block/pipe_core.json`. This is a single unshaded cube
from (5,5,5) to (11,11,11), scaled by 1.4 and rotated 30° and −135°.
Each face samples UV (10,0) to (16,6) from the matching 16×16 texture.

The diagnostic review [52043309522](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043309522) looked at each render with the item tab
selected and then with the fluid tab selected. Selection moves the icon by
four physical pixels. These coordinates are local to a 32×32 icon. Values
are RGB, shown first with the item tab active and then with the fluid tab
active.

| Icon | Pixel | Original | SIU |
| --- | --- | --- | --- |
| Item | 23,8 | `37372f / 37372f` | `424239 / 424239` |
| Item | 25,9 | `2a2a24 / 2a2a24` | `37372f / 2a2a24` |
| Fluid | 15,4 | `242a2a / 242a2a` | `2e3536 / 2e3536` |
| Fluid | 17,5 | `2e3536 / 2e3536` | `394142 / 2e3536` |

All four lie on `2y − x = −7`, the projected diagonal through the two
dark corners on the top face. The colours correspond to adjacent texels.
The second pixel of each pair changes even within the same SIU run when
the renderer moves the cube. Geometry, lighting and the visible outline
remain unchanged.

The [comparison](../../qa/atm/FrameReview.java) still records raw differences.
It requires identical archive pins on both clients. Only these models on
file 8351631 can use the texel rule. On the diagonal's dark corners, each
changed pixel must have four unchanged direct neighbours. The actual two
colours must appear on opposite sides of the diagonal in **both** images.
Other changes, including any change to the tab position, silhouette, button
or text field, still fail. Every `pipe-controls` review runs synthetic
cases for a valid tie in each direction, other files and tabs, an invented
colour, a missing texel and a shifted texture edge.

The final 1.21.1 review [52043928192](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043928192) recorded four raw differences and
four matching neighbour pairs. Its 26.1.2 control [52043931447](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043931447) recorded
zero differences and zero matches requiring the rule. Both ran the
synthetic checks at `449f8fa53`.

The [review of the 1.21.1 pair](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043928192)
reported four raw differences, all four on the identified diagonal.
The 26.1.2 control ([52043931447](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043931447)) found zero differences and zero ties.
Both included the negative cases above.
