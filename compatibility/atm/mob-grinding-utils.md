# Mob Grinding Utils

The two audited releases have the same five menu faces. Each uses the original opening payload and menu. SIU moves the heading to the title bar and separates the player inventory. The fan and masher need only their work slots and the fan's button. In the other three windows, a second crop keeps the tall right-side controls aligned with the gauge, machine slots and status text. All visible controls use the publisher's hit targets and values.

| Route | Hosted action and state check |
| --- | --- |
| Mob Fan | Toggle area visibility |
| Mob Masher (`saw`) | Pick up one Sharpness upgrade in the player inventory, place it in the real masher slot and verify its count |
| Absorption Hopper | Set the Down output to items, increase Y offset and toggle area visibility |
| Entity Spawner | Increase Y offset and toggle area visibility |
| XP Solidifier | Set push direction to North and switch power on |

The authenticated active menu selects the machine. Controls reject stale block entities, wrong locations, spectator input and invalid button IDs. The Forge release uses four packet discriminators, with world and player checks for the two messages containing those fields. Its native toggles run on the matching block entity. The NeoForge release uses one position and button payload and the original `buttonClicked` handler.

## GitHub evidence

| Release | Original `b0bad47c` | Packaged SIU `7cf4eb73` | Review `89f986fd` |
| --- | --- | --- | --- |
| Forge 1.20.1 file 5131447 | [51347085509](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51347085509) | [51348048749](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348048749) | [51349174839](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51349174839) |
| ATM10 NeoForge 1.21.1 file 6804869 | [51347078443](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51347078443) | [51348055468](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348055468) | [51349181771](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51349181771) |

All four clients passed. [Geometry and message checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51346593420) passed at `8bfb268d`. The six reviewed sheets show matching before and after states, complete control groups, visible area outlines and the detached inventory beneath the masher during transfer. Buttons appear lighter on the desktop, with legible labels in both states. The probes confirm authoritative state after each action. They do not exercise mob spawning, sustained XP conversion, every orientation, latency under multiplayer load or other mods modifying these machines.
