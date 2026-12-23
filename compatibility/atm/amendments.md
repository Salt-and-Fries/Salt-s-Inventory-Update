# Amendments

## Lectern and container pickup

The authentic writable-book interaction presents `LecternBookEditScreen`. Its one-slot `amendments:lectern_edit` menu represents the book on the lectern. The screen has its own text input, page decoration and save controls. There is no bottom inventory to split out. Keep the screen and the original server book update.

The held-container shortcut is separate. On the newer releases the item entity tries `HeldContainerPickup` ahead of ordinary inventory insertion. A hosted held item can already have a live inventory controlled by a server menu. Changing the backing stack behind that menu risks overwriting one of the changes. The [first hosted probe](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51308065102) on `0898158f` failed only the protected-hand case.

`AmendmentsPickupMixin` checks the exact server hand through `DesktopItemSources.isHandLocked` in `insertIntoHandItem`. Skipping that hand leaves the other configured hand and normal inventory pickup available. The hook is conditional on the upstream class on 1.21.1 and 26.1.2. The 1.20.1 release has no such hook.

| Isolated NeoForge client | Original | With SIU | Evidence |
|---|---|---|---|
| 1.21.1, ATM10 pin 1.21-2.3.7 | [0898158f](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51308057769) | [2c312b69](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51310200424) | 17 passing checks and two lectern captures |
| 26.1.2, release 3.1.1 | [2c312b69](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51310214031) | [77797819](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51312198484) | 17 passing checks and two lectern captures |

The hosted driver typed “Emerald exchange”, pressed Done, checked the actual stored book, reopened it and returned to play. At GUI scale 2 the original and SIU reopen frames preserve the ink, quill, page controls and buttons. A real three-emerald pickup left the locked offhand shulker unchanged and reached player inventory. Repeating after release changed the shulker and did not add another three to player inventory. The probe acquires an actual item-source lease on a test menu. It does not claim every third-party portable container or pickup setting.

These are disposable worlds and isolated releases. The 26.1.2 port is outside the ATM11 manifest. Lectern checks also passed on Forge 1.20.1 [3cf763ec](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317154484) and Fabric 1.20.1 [d870727d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317368500). Fabric 1.21.1 [3cf763ec](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51317160497) also verified both pickup paths. Signing and page navigation were not exercised.
