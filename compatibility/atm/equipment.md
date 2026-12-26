# Aquaculture, Charging Gadgets and DimStorage

The `equipment` profiles launch the publisher menus through block or held-item use. Their `reference-equipment` counterparts use the same release pins without SIU. The 1.21.1 and 26.1.2 files come from ATM10 and ATM11 respectively. See [the profile definition](../../qa/atm/equipment.py) for the remaining files, loaders, dependencies and checksums. These are focused launches with the integrated server.

## Aquaculture

The tackle box has sixteen storage cells and five other slots. Slot 0 holds the rod, slots 1–4 hold its hook, bait, line and bobber, and slots 5–20 hold loose tackle. `EquipmentWindow` keeps the full 72 × 72 grid and the original 41 × 64 rod assembly beside it. Cropping the entire texture at the player inventory caption cuts off the lower accessory sockets. The two regions avoid that cut while removing the duplicate player grid.

Compare the 1.21.1 `eq-tackle_box-hook` frames. The iron rod activates its sockets, the iron hook appears on the rod and the remaining silhouettes are visible. The interaction check requires the rod and hook to persist on both sides and the player's source slot and cursor to be empty.

### Sorting and Shift-click

The publisher used the 4 × 4 storage size for the first player index in three places. With five additional equipment positions, the last five storage cells were treated as player inventory. The [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870577697) and [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51870571082) original runs at `7211637bc` confirmed that Shift-clicking the last cell moved a spare hook to the first storage cell.

`TackleBoxTransferMixin` corrects the three boundaries together when the original menu has the verified equipment, grid and player arrangement. The publisher still manages placement and the physical rod inventory. Compatibility belongs on the authoritative server. Compare `eq-tackle_box-quick-move` in the 26.2 reference and [desktop run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871274601) at `7bbf34955`. The desktop kept the fitted hook on the rod and transferred exactly one spare to the hotbar. Before the transfer, sorting moved that spare to the first cell and the test restored it to the last.

The [1.21.1 sort](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871270844) initially failed because the older loaders give several slot handlers the same placeholder container. Core rejected a sort containing what appeared to be duplicate physical slots. The loader bindings now identify the real handler for each slot. The test checks that all sixteen tackle cells are distinct from one another and from every attachment.

NeoForge 1.21.11 has a different failure. Its `ResourceHandlerSlot` hides the handler index and supplies index zero to the vanilla slot. [51872853141](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872853141) detected the collision on the client and server. The loader binding now identifies the actual handler, maps the rod to 0 and maps menu cells 5 through 20 to physical cells 1 through 16. The four accessories keep their own container and indices.

## Charging Gadgets

The power column extends beyond both slots. Keep all 162 × 72 pixels of the machine face, hiding just the original caption. The desktop title uses the block's localized name, as the original client does. The block entity supplies a different title ending in “Tile” in English.

The check inserts coal into the fuel slot and waits for positive stored energy on the server and client. The Forge and 26.1.2 `eq-charging_station-active` comparisons show the fire, battery socket and meter. Charging a separate portable battery is a distinct interaction.

## DimStorage

The dimensional chest and tablet share a 54-cell grid. The tank has a 162 × 68 gauge in its place. Only the two block screens have a settings drawer. The tab follows the publisher's animation, using just the exposed width for pointer input. It folds to the left when there is insufficient room on the right and moves up to fit shorter screens. Detaching the player inventory exposed an unfinished vertical edge. Two noninteractive pieces of the original texture now complete that edge and its bottom corner.

The ordered settings handler checks the menu, device identity, position, loaded level, spectator state and publisher access before invoking the original update. Changing settings can reopen the menu. The test places an emerald in the final chest cell, switches the chest to private storage, and separately enables automatic ejection on a tank. Compare `eq-dimensional_chest-settings` on 1.21.1 and `eq-dimensional_tank-settings` on 26.1.2 for the drawer and its bottom edge.

The tablet menu resolves the main hand at construction. The desktop locks that exact stack on the server until the session is released. The check links a tablet to a private chest by crouch-using it, opens it, deposits two diamonds into the second-to-last cell and closes it. The final assertion reads the backing chest storage directly. The paired 1.21.1 `eq-dimensional_tablet-active` frames show the corresponding cell on the tablet.

### Server checks

DimStorage 8.0.1, 9.1.1 and 9.4.0 returned unconditional success for tank validity. The chest delegated to a storage inventory which also returned true. Those versions also transmitted a complete target frequency with an owner. The two 10.x releases validate the live device and derive private owners from the sender.

Compatibility adds those checks to the three earlier targets. A block menu requires the same loaded device, access to the current frequency and Minecraft's interaction range. A settings edit must refer to that player's active menu, position and device type. Both current and requested frequencies must grant access, the target channel must be nonnegative and the server's channel and private-network options still apply. The guard covers the original server handler and the desktop's ordered call to it. Portable tablets do not acquire a block range restriction. Install Compatibility on the server as well as the client.

## Hosted evidence

All the paired runs below passed. The desktop columns count recorded checks and captures from each run. Revision `4665f684a` adds the tablet path and finishes the drawer edge. The 26.2 fixture has only Aquaculture and uses `2d17558a3`.

| Target | Aquaculture | Charging Gadgets | DimStorage | Original | Desktop | Desktop checks / frames |
| --- | --- | --- | --- | --- | --- | --- |
| Forge 1.20.1 | 2.5.7 | 1.11.0 | 8.0.1 | [51869841885](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869841885) | [51869845187](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869845187) | 100 / 16 |
| NeoForge 1.21.1 | 2.7.22 | 1.14.1 | 9.1.1 | [51869828515](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869828515) | [51869831889](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869831889) | 100 / 16 |
| NeoForge 1.21.11 | 2.8.10 | — | 9.4.0 | [51869848700](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869848700) | [51869851953](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869851953) | 86 / 14 |
| NeoForge 26.1.2 | 2.9.4 | 1.16.1 | 10.0.2 | [51869835302](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869835302) | [51869838640](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869838640) | 100 / 16 |
| NeoForge 26.2 | 2.10.2 | — | — | [51868899693](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51868899693) | [51868903567](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51868903567) | 30 / 5 |
| NeoForge 26.3 | 2.11.3 | — | 10.1.2 | [51869855306](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869855306) | [51869858747](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869858747) | 86 / 14 |

[DimWindowTest](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869824756) checked the animation and viewport-edge layouts on 1.21.1. In-game drawer checks above used the default opening position.

### Repeat checks after the fixes

The desktop tests verified separate physical tackle slots, sorting, Shift-click, the private chest change, linked tablet write and automatic session release on tank removal. Most runs used `5b26ff076`. The 1.21.1 charge capture also shows the corrected “Charging Station” title. On 1.21.11, `1cc64c347` passed and `eq-tackle_box-sorted` shows the spare hook in the first cell with the fitted hook still in the rod. The Aquaculture-only test at `b9942ba71` exercised the same inventory steps on 26.2.

| Target | Desktop | Passed checks / frames |
| --- | --- | --- |
| Forge 1.20.1 | [51872864550](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872864550) | 113 / 19 |
| NeoForge 1.21.1 | [51872867972](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872867972) | 113 / 19 |
| NeoForge 1.21.11 | [51873879069](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873879069) | 99 / 17 |
| NeoForge 26.1.2 | [51872856885](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872856885) | 113 / 19 |
| NeoForge 26.2 | [51872452398](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872452398) | 41 / 8 |
| NeoForge 26.3 | [51872860790](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872860790) | 99 / 17 |

## Further checks

Check the tank with liquid flowing, edit a frequency by keyboard, resize with a drawer partially open, and check permissions with two connected players. Confirm tablet persistence across reconnect and interactions with an offhand tablet. Compare all three mod families in the actual packs with their normal resource packs and controls.
