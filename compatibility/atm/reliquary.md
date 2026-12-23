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

Each isolated desktop run passed 31 checks and captured five states. The fixture inserts actual zombie and creeper charms, checks their backing item against a duplicate belt, closes and reopens the menu, retrieves the charms and verifies their exact server contents with an empty cursor. It also opens and closes the native tome. The older tome ID is `alkahest_tome` through 1.21.1. Newer targets use `alkahestry_tome`. The 26.1.2 original and desktop comparison retains the belt icon and free cell, both charm variants, and the illustrated tome page. Exhaustive ring capacities, every tome page and separate original captures on the three other modern releases remain unverified.
