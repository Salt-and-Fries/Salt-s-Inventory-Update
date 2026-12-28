# Epitaphs

The interaction has three owners. Minecraft owns death and respawn. Epitaphs handles the world marker, grave, server backups and operator preview. SIU resumes control when the player opens their own inventory. Turning the backup preview into a second live player menu would misrepresent a saved snapshot as editable storage.

| NeoForge profile | Release and file | Original | SIU | Paired review | SIU checks / frames |
| --- | --- | --- | --- | --- | --- |
| 1.21.1 | 2.2.0, 8741091 | [52121958687](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52121958687) | [52121954670](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52121954670) | [52122763017](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52122763017) | 25 / 5 |
| 26.1.2 | ATM11 2.4.0, 8577504 | [52121966492](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52121966492) | [52121962667](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52121962667) | [52122766727](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52122766727) | 28 / 6 |

Both [profiles](../../qa/atm/epitaphs.py) ran on `d15428598`, with paired reviews on `8ca811416`. These are separate integrated survival worlds with the release JARs.

* **Death and recovery.** Start with seven emeralds in inventory slot 10, a clock in the offhand and a gold helmet. After death, click Respawn. Inspect the actual grave and check that the player no longer has its contents. The observer positions the player near the grave and issues `highlight latest`. Both clients show the outlined block, name, date and distance. The newer version also shows the trapped soul hint. World coordinates, timestamps and particles differ. Clear the marker, use the block through the normal client interaction path and check the returned stacks, equipment, cursor and removal of the grave on the server.
* **Permissions.** Save a different inventory. Record the new backup and empty the player inventory. Check command access and execute save, recover and, where available, preview with an unprivileged command source. The backup list stays unchanged, there is no new menu and no restored stack.
* **Operator path.** The newer version opens the publisher's preview with the saved equipment, grid, metadata, health and hunger, Restore and Backups controls. Both columns line up in the paired views. The older release has no preview. The operator recovery command restores exactly 17 amethyst shards in slot 9, a spyglass in the offhand and iron boots. Opening the player inventory and reloading resources retains the recovered items. The SIU frame shows the separate inventory and HUD instead of duplicating the equipment panel.

The command checks exercise server permission levels within one integrated server. They do not exercise a second player, cross-dimension navigation, third-party permission plugins, external backup maintenance or a direct click on the preview's Restore button.
