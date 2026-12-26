# Iron's Arms 'n Artifice

The [hosted profiles](../../qa/atm/artifice.py) use Artifice 1.2.0 and Iron's
Lib 2.5.0. ATM11 includes Artifice. The other profiles install the matching
Artifice ports in their own disposable worlds. Each original was launched
without SIU.

| Target | Original | SIU | Comparison |
| --- | --- | --- | --- |
| 1.20.1 Forge | [37e2d1d6](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51268064805) | [0c7d199b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51269902340) | Reviewed individual frames |
| 1.21.1 NeoForge | [a7747078](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51266805545) | [37e2d1d6](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51268053064) | [compare](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51269639949) |
| 26.1.2 NeoForge | [37e2d1d6](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51268046518) | [37e2d1d6](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51268039930) | [compare](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51269645012) |

## Gun modifiers

The publisher's modifier key opens `irons_artifice:gun` with the held
weapon. SIU takes the window title from that weapon and protects its
inventory slot while open. The rotating musket needs the full 176-pixel
native preview. The window also measures how far the outermost active
socket extends so the frame can accommodate longer rows. The original
copper rims and shaded background stay in place below the preview. The
desktop inventory opens separately.

The musket and flintlock each exposed five sockets at the tested settings.
The probes hit every socket, checked that the first accepts a Lead Core
modifier and refuses stone, inserted the modifier and reopened the menu
through its key. Server and client agreed on the saved item, empty cursor,
source lock and release. The empty and loaded comparison frames show the
same silhouettes, socket spacing and modifier position as the originals.

## Bullet Box

Artifice's selection packet identifies a slot by number. The same number can
belong to several open menus on a desktop. The optional `DesktopItemSelection`
adapter uses the authenticated slot owner and checks the actual item and
visible selection range. Forge stores selection on the player. NeoForge
stores it in the box's components. Both paths use Artifice's methods.

The original `artifice-bullets` frame shows the box inside the gun screen.
The SIU frame uses the separate inventory beside a chest. Scrolling
selected the first stack, leaving the box cleared it, and moving the box
into the chest let the player select the second stack and clear it again.
The probes checked both ends after each change. The original tooltip,
highlight and 71 / 256 count appeared with the two stacks of 64 and 7.

The 26.1.2 probe repeated wheel selection with a vanilla bundle. The
[separate run without Artifice](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51269491798)
at 5a44e03f exercised the same insert, select, clear and extract sequence.
The server ended with five stone, an unselected bundle and an empty cursor.

These runs cover the released menus and selection gestures at GUI scale 2.
They do not exercise weapon damage, custom socket counts or concurrent
players in the same chest.

## Selection with Mouse Tweaks installed

The [26.1.2 reproduction](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884184102) on `5580072fe` loaded the ATM11 release of Mouse Tweaks 2.31. The first wheel event in `artifice-select` left **64 of 71 bullets** in the box and put seven rounds in the first chest slot. The server-side check also found different contents from those expected. Subsequent steps depended on the original ammunition count. The report records 15 failed stages and assertions.

The desktop used to offer the wheel to Mouse Tweaks before the hovered item's own contents. Its slot handler consumes even a fractional wheel event on a valid slot. The updated order lets filled bullet boxes and bundles select contents before Mouse Tweaks handles ordinary items. The same profile now checks a three-flint stack in the adjacent chest slot. A wheel notch must transfer one flint to the player, leave two in the chest and keep all 71 rounds in the box.

On `90b0b94d5` the [1.20.1 Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885499076) and [1.21.1 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885502412) profiles each passed 82 stages and assertions. The [26.1.2 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885505786) run passed 92, including the five-stone bundle round trip. Each produced nine captures. On 26.1.2 the tooltip still shows both stacks of 64 and 7 with the selected stack highlighted, first in the player inventory and then in the chest. The server confirmed the flint transfer, box selection, cleared selection and unmodified ammunition counts.

A renewed comparison pairs the [original Forge musket](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51268064805) and [original 1.21.1 flintlock](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51266805545) with the loaded-weapon captures from the Mouse Tweaks runs above. The five sockets, Lead Core in the first slot, copper outlines and model previews occupy the same relative positions. The desktop places the weapon's name in the title bar and leaves the player inventory separately accessible. The Forge original already has the loaded Bullet Box in slot 10, while the desktop receives it in the subsequent wheel test. This accounts for the different reserve counts in those two preview frames.

## ATM11 with Mouse Tweaks

At `993d87127`, the [ATM11 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949914455) passed 476 stages and checks with 70 captures. Both weapons retained their locked source and returned it on close. The [original ATM11 client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949918159) captured both loaded weapons and the Bullet Box before failing later during Theurgy Creative tab population. Both clients show the two stacks of 64 and 7, the smaller stack selected and the full **71 / 256 Bullets** tooltip. The original hover occurs over the inventory in the weapon menu. SIU exercises the same box while a chest is open, with both the Guidebook button and trash control accessible. Separate server checks confirm the ordinary flint transfer, selection in the stored box and clearing each selection.
