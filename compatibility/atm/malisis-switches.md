# MalisisSwitches Reborn

## Finding the UI

The [five release overrides](../../qa/atm/lights.json) and
[ATM11 pin](../../qa/atm/pack11.json) point to version 1.0.13. Inspection
of each JAR identified the same interface boundaries.

* The blocks have no menu type, menu provider or custom screen. The Power
  Linker changes the selected device option in the world with a crouched
  mouse wheel action. Its references to the player's menu broadcast the
  resulting stack changes. The link overlay draws in the level renderer.
* The remote transmitter shows its linked-device details in an item tooltip.
  On 1.20.1 and 1.21.1 `RemoteTransmitterItem` queries the screen's Shift
  state. Newer releases use the tooltip flags.
* `AbstractContainerScreenMixin` brackets creative item catalogue cells.
  `JeiIngredientListOverlayMixin` separately brackets JEI's ingredient list.
  These previews cycle through colours for unconfigured lights. Ordinary
  player stacks and explicitly configured lights keep their own colour.

## Creative comparisons

The SIU creative grid renders catalogue results through a built-in attachment.
`MalisisCatalogue` calls the publisher's begin and end methods around creative
category and search cells. Closing the scope restores normal item rendering.
The [hosted profile](../../qa/atm/lights.py) selects the mod's category,
searches for “industrial lamp”, checks the item at the first cell's centre and
compares its 16 by 16 GUI cell across a change of the publisher's colour
clock. Each desktop recorded 27 checks and six frames, with **92 changed
pixels** in that cell at the captured scale.

| Target | Publisher file | SIU capture | Commit |
| --- | --- | --- | --- |
| 1.20.1 Forge | 10225099 | [51899459305](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899459305) | `f19429732` |
| 1.21.1 NeoForge | 10224429 | [51899463216](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899463216) | `f19429732` |
| 1.21.11 NeoForge | 10224515 | [51898978844](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51898978844) | `b68332f02` |
| 26.1.2 NeoForge | 10224740 | [51203321599](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51203321599) | `661f2c78a` |
| 26.2 NeoForge | 10224923 | [51898982604](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51898982604) | `b68332f02` |
| 26.3 NeoForge | 10224977 | [51899467283](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899467283) | `f19429732` |

The [original 26.1.2 screenshots](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51203326925)
show the same category ordering, lamp model and changing search result.
SIU uses its own creative tabs and inventory separation. The desktop frames
on the other releases show the same layout and colour transition. These
creative checks do not establish behaviour in JEI or the world.

## JEI ingredient previews

The `39c323842` comparison placed one ordinary Industrial Lamp in the
player's inventory and filtered JEI for the same item. The two pictures
span a real change of the mod's colour clock.

| Target | Original | SIU before correction |
| --- | --- | --- |
| 1.21.1 | [52033926531](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033926531) | [52033923391](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033923391) |
| 26.1.2 | [52033932543](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033932543) | [52033929402](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033929402) |

On 26.1.2 the original JEI lamp went from yellow to green while the
inventory lamp stayed grey. On 1.21.1 both lamps stayed grey. File 10224429
looks for an optional `IngredientGridWithNavigation.draw` call in
`drawScreen`. JEI file 9882346 delegates to
`IIngredientListOverlayContents.drawForeground` instead. File 10224740
also targets that path on 26.1.2.

Both initial SIU runs failed the colour check with zero changed pixels
in the ingredient cell. SIU draws the provider's entries directly and
therefore never entered the publisher's overlay callbacks. The new
[catalogue scope](../../docs/markdown/api_reference.md#recipebrowseraccess)
enters the same colour callbacks once around the JEI grid. It ends before
other windows draw, including when drawing a cell fails. This also restores
the intended colour preview on the affected 1.21.1 JEI build. Equipment
and ordinary item stacks must stay outside that scope.

The [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034853493)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034856815)
reruns on `f074fd5d7` passed all 36 checks with eight frames each.
In both comparisons 92 pixels changed inside the JEI cell and zero
inside the player's lamp cell. The 26.1.2 frames match the original's
yellow-to-green transition. The 1.21.1 frames show the restored colour
cycle with no change to the lamp in the player's inventory.

## World tools and inventory tooltips

The first [1.21.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035674001)
and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035670434)
and the [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035681008)
and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035677678)
missed the small wall switch. The fixture now crouches before aiming
at the actual outline, so the change in eye height cannot move the
crosshair off the switch.

Both clients scroll the Power Linker from Linking to Redstone State,
bind a Remote Transmitter to the switch, stand up and activate it.
The server checks the switch, the saved mode and exactly one link.
The same stacks then appear in the inventory. The ordinary tooltips show
the mode and **1 / 16** devices. Holding Shift over the remote replaces
the hint with Switch, Overworld and the exact coordinates. The original
and SIU captures keep all three tooltips readable, including the long
instruction line near the right edge.

At `a2c147111` the [1.21.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52036520681)
and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52036517516)
and the [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52036526954)
and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52036523676)
passed. Each desktop recorded 51 checks and 11 frames, including the
creative, JEI and ordinary-inventory colour checks. These focused worlds
use the publisher's default tool settings and a single linked switch.

## Other releases

Each desktop on `7eb0a4022` passed 51 checks with 11 frames. The original
builds initially failed to compile because their harness still called the
removed browser guard. The table links the corrected originals on
`482cdfe4f` and the corresponding desktop runs.

| Target | Original | Desktop | JEI preview in the two captures |
| --- | --- | --- | --- |
| Forge 1.20.1 | [52038036628](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038036628) | [52037404596](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037404596) | Original grey, SIU green to pink |
| NeoForge 1.21.11 | [52038039598](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038039598) | [52037411305](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037411305) | Original grey, SIU yellow to green |
| NeoForge 26.2 | [52038042455](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038042455) | [52037418024](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037418024) | Both yellow to green |
| NeoForge 26.3 | [52038045522](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038045522) | [52037424347](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037424347) | Both yellow to green |

All four desktops recorded 92 changed pixels in both the creative and
JEI samples and zero in the player's lamp. As with 1.21.1, the two older
JEI overlays kept the original preview grey across the sampled interval.
The SIU previews follow the mod's colour clock. Each pair also showed the
world-tool mode and device count in the inventory, then the linked switch
coordinates on Shift. The full tooltip stayed inside the screen edges.
