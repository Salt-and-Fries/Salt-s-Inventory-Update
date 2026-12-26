# Inventory Essentials

Inventory Essentials changes how players move items. Its chest is the
vanilla `generic_9x3` menu. With SIU, the chest keeps its three rows and
the player's three rows live in the movable Inventory. The hotbar stays
on the HUD and equipment lives in Character. There is no second inventory
inside the chest and there are no extra sorting or transfer buttons.

In the SIU-free [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883448054) and
[NeoForge 26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883451617) captures at `210b5f640`,
and the [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884935526) capture at `00f9e74d6`,
the same 27-slot chest has a stack of 32 dirt in its first slot and the
usual 36 player slots beneath it. These references document the layout.
The desktop profiles separately verify the item movements.

## Release scope

The [hosted profiles](../../qa/atm/essentials.py) use the exported ATM11
dependencies on NeoForge 26.1.2. ATM10 provides Balm on NeoForge 1.21.1.
That target adds Inventory Essentials separately. The remaining targets
use [pinned releases](../../qa/atm/essentials.json) with the same
[Balm files](../../qa/atm/kitchen.json) as the kitchen fixtures.

| Minecraft | Loaders | Inventory Essentials | Balm |
|---|---|---|---|
| 1.20.1 | Fabric, Forge | 8.2.19 | 7.3.44 |
| 1.21.1 | Fabric, NeoForge | 21.1.20 | 21.0.68 |
| 1.21.11 | Fabric, NeoForge | 21.11.5 | 21.11.9.1 |
| 26.1.2 | Fabric, NeoForge | 26.1.2.8 | 26.1.2.16 |
| 26.2 | Fabric, NeoForge | 26.2.0.7 | 26.2.0.10 |
| 26.3 | Fabric, NeoForge | 26.3.0.6 | 26.3.0.4 |

## Input and authority

The publisher's handlers normally operate on the player's current menu.
SIU routes each shortcut to the authenticated desktop session. The client
uses Kuma's active bindings, including the old Controls-backed mappings.
The server checks the actual menu, eligible slots, source locks, carried
item and active Inventory Essentials options before moving items.

The 8.2.19 client exposes no restock or dump bindings. The server previously
accepted those operations anyway. Compatibility now detects the common
restock and dump packet types at registration and rejects unsupported
requests before resolving a transfer. The registration uses no client key mappings.

Two input failures surfaced in the hosted clients.

- Forge 1.20.1 [rejected a matching drop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883434277) with the chest focused.
  This Core release mirrors the authoritative cursor to each live menu.
  Its server now checks exact agreement between the two stacks, including
  quantity and tags. Only `DropMatching` can operate with a carried stack,
  and the provider must explicitly accept it. Newer releases use detached
  menus and keep their separate cursor checks.
- NeoForge 26.3 [failed to insert into the bundle](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883444490).
  SDL left click is 1 while the container protocol still uses 0. The 26.3
  adapter converts at the menu boundary. The physical event continues
  unchanged to native widgets and the binding resolver.

The disposable fixture uses a real chest and the player's inventory.
For each transfer the probe compares item totals on client and server
and keeps a two-item source stack locked. The stages exercise the following.

- Move one item in either direction, all of one type, one from each stack
  and all eligible stacks. Restock both ways and dump on supported releases.
- Sort with middle-click. Shift-drag across two slots, repeat a slot and
  release. A full target must leave the source intact.
- Reject an action while carrying an item and after the storage window
  closes. Shift-click outside with either Inventory or the chest focused.
  The server counts five or six dropped stone items respectively.
- Move one item into the hotbar after closing storage. Equip a matching
  iron set, keep unrelated diamond pieces and take the set off in Character.
- On 1.21.11 and the 26.x targets, drag a bundle to insert and extract five
  stone, then verify vanilla wheel selection and restoration.
- On NeoForge 26.1.2, break an iron pickaxe with one use left on the
  integrated server. With Character open the spare stays in Inventory.
  After returning to the world, breaking another pickaxe makes the
  publisher move the spare to the selected slot. Client and server
  must agree on one healthy tool, its exact location and an empty cursor.

## Hosted desktop results

Counts cover all PASS records and framebuffer captures in the focused
profile. The checks use a running integrated server with the named release.

| Target | Run | Revision | Checks / captures |
|---|---|---|---|
| 1.20.1 Fabric | [51885629483](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885629483) | `88c8dbaaa` | 86 / 9 |
| 1.20.1 Forge | [51885626468](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885626468) | `88c8dbaaa` | 86 / 9 |
| 1.21.1 Fabric | [51883437771](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883437771) | `210b5f640` | 94 / 9 |
| 1.21.1 NeoForge | [51885085084](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51885085084) | `74d811c8c` | 94 / 9 |
| 1.21.11 Fabric | [51883441197](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51883441197) | `210b5f640` | 111 / 9 |
| 1.21.11 NeoForge | [51884924351](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884924351) | `00f9e74d6` | 111 / 9 |
| 26.1.2 Fabric | [51884931712](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884931712) | `00f9e74d6` | 111 / 9 |
| 26.1.2 NeoForge | [51886099229](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51886099229) | `42fbd1d83` | 119 / 9 |
| 26.2 Fabric | [51884920723](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884920723) | `00f9e74d6` | 111 / 9 |
| 26.2 NeoForge | [51884917084](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884917084) | `00f9e74d6` | 111 / 9 |
| 26.3 Fabric | [51884906796](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884906796) | `00f9e74d6` | 111 / 9 |
| 26.3 NeoForge | [51884903252](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884903252) | `00f9e74d6` | 111 / 9 |

An additional [1.21.1 NeoForge run with ReFoxed](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51887478453)
at `f994f6389` passed 99 checks with 9 captures. It exercises drop
priority and the server result of a bulk drop with both shortcuts present.

The 26.1.2 desktop mixed-state capture shows the same nine-column storage
grid as the reference, a clear gap above Inventory and one Dirt tooltip
over the active stack. The 26.3 equipment captures show all four iron
pieces on the player and in the correct slots, then four empty slots on
removal. The hotbar remains separate in both views. These are isolated
profiles with a local player on the hosted runner. They do not establish
dedicated-server behavior, interactions with every input mod or full-pack
resource-pack appearance.
