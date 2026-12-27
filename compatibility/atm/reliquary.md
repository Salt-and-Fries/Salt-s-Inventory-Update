# Reliquary

The item `mob_charm_belt` opens `mob_char_belt`. The registration uses the latter exact menu ID, preserves its hand and capacity buffer, and lets the native menu arrange the ring and hide inactive cells. The 114 by 114 crop includes the free socket above the original origin. It keeps the belt artwork and clickable charms aligned as items enter and leave. The player inventory stays separate. The Alkahestry Tome uses a second, zero-slot menu. Its page is centered independently of the container's declared size. A small allowance around the page preserves its edges across integer centering differences.

| Minecraft | Reliquary | Original | SIU |
| --- | --- | --- | --- |
| 1.20.1 Forge | 2.0.69.1603 | [a3f36375](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51301189380) | [a3f36375](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51301195895) |
| 1.21.1 NeoForge | ATM10 2.0.87.1606 | [623ae4a8](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51299456264) | [0b7b8702](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51299715935) |
| 1.21.11 NeoForge | 2.0.84.1569 | Shared modern reader | [550576ed](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51301750458) |
| 26.1.2 NeoForge | ATM11 2.0.103.1620 | [623ae4a8](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51299463988) | [0b7b8702](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51299723396) |
| 26.2 NeoForge | 2.0.103.1617 | Shared modern reader | [4ba10271](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51303045682) |
| 26.3 NeoForge | 2.0.105.1618 | Shared modern reader | [4ba10271](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51303053126) |

Each isolated desktop run passed 31 checks and captured five states. The fixture inserts actual zombie and creeper charms, checks their backing item against a duplicate belt, closes and reopens the menu, retrieves the charms and verifies their exact server contents with an empty cursor. It also opens and closes the native tome. The older tome ID is `alkahest_tome` through 1.21.1. Newer targets use `alkahestry_tome`. The 26.1.2 original and desktop comparison retains the belt icon and free cell, both charm variants, and the illustrated tome page. Inspection of all six publisher readers found one illustrated page with no page-turn or scroll handler.

## Dense charm belts

The original always uses a radius of 44 pixels, even with a full registry.
The 1.20.1 [52026961803](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026961803), 1.21.1 [52026968584](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026968584) and 26.1.2
[52026975577](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026975577) originals at `9822ddf7a` expose 31, 33 and 38 charms,
respectively, plus one free socket and 36 inventory slots. The original
icons overlap until the ring looks nearly solid. Ten charms plus the free
socket are the last arrangement with separate 18-pixel cells.

For a hosted belt only, the native slot positioning method uses the same
ten-charm ring and places the remaining pairs in columns either side of it.
The extra columns use 20-pixel spacing, five cells per side. The publisher
still draws the sockets and assigns the slot coordinates from the same
offsets. Expanding the crop in 20-pixel steps on both sides keeps the belt
centered. The original item, slot indices, charm order, inventory exclusion
and server click handling remain in use.

The first desktop attempts ([52026958210](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026958210), [52026965203](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026965203) and
[52026971899](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026971899)) displayed the separate sockets and passed the initial
hit checks but stopped at a title drag while the position was locked.
The next attempts ([52028520944](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028520944),
[52028525268](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028525268) and
[52028528990](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028528990))
unlocked each window but immediately restored the lock. The default
`resetLockedWindows` option correctly reset the position on Lock. The fixture
now keeps the moved windows unlocked until it finishes inspecting the edge
and overlapping states, then restores the original locks before closing.

The following hosted desktops at `b24fdd66b` each passed 65 checks with ten
captures.

| Target | Hosted run | Dense belt and reflow |
| --- | --- | --- |
| 1.20.1 Forge | [52029836812](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029836812) | 31 to 30 charms. The last pair of outer columns folds away without clipping the remaining artwork. |
| 1.21.1 NeoForge | [52029840047](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029840047) | 33 to 32. The lighter original socket shading and ring remain visible. |
| 26.1.2 NeoForge | [52029843540](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029843540) | 38 to 37. All three pairs of columns and the free socket fit beside the original belt. |

In the comparisons with the originals above, the small arrangements keep
their original angles. Full belts expose separate charm icons and sockets.
Each desktop checks nine points per visible cell, repeats at the left edge,
covers the extraction target with the offhand tome and confirms that the
covered slot is unreachable. Moving the tome away restores the same target.
A real click removes the charm to player inventory. The server confirms the
remaining order and exact item, and closing and reopening checks the new
geometry, source lock and eventual release.

Additional pairs at `84276ff46` each passed the same 65 desktop checks and
ten captures. On 1.21.11 the original [52031076202](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031076202) had 38 charms and
the desktop [52031072904](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031072904) displayed the full set and then 37 after
removal. On 26.2 the original [52031082669](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031082669) had 39 charms and the
desktop [52031079370](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031079370) displayed all 39 and then 38. Both comparisons
show the unchanged two-charm ring, side columns in the dense case, correct
tome layering and clear space around the moved player's inventory.

The 26.3 original [52031089756](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031089756) and desktop
[52031086095](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031086095) at the same revision also passed. The original
packed 39 charms into the single ring. The desktop kept the two-charm
silhouette, separated all 39 targets, then reflowed to 38 after removal.
The tome covered the right side of the moved belt without exposing its
underlying slots to clicks. All 65 desktop checks passed with ten frames.
