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
