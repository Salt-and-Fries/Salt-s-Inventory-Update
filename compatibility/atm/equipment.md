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

The check inserts coal into the fuel slot and waits for positive stored energy on the server and client. The Forge and 26.1.2 `eq-charging_station-active` comparisons show the fire, battery socket and meter.

The extended profile mounts an uncharged Mining Gadget from the corresponding pack or Forge release. It checks the tool's own energy capability at zero before insertion and above zero while mounted. Shift-clicking the charged tool returns exactly one to the player. The check compares its final charge on client and server once it stops drawing power and verifies empty sockets and cursors. Compare `eq-charging_station-laser` and `eq-charging_station-returned` for the mounted tool and its return to the hotbar.

## DimStorage

The dimensional chest and tablet share a 54-cell grid. The tank has a 162 × 68 gauge in its place. Only the two block screens have a settings drawer. The tab follows the publisher's animation, using just the exposed width for pointer input. It folds to the left when there is insufficient room on the right and moves up to fit shorter screens. Detaching the player inventory exposed an unfinished vertical edge. Two noninteractive pieces of the original texture now complete that edge and its bottom corner.

The ordered settings handler checks the menu, device identity, position, loaded level, spectator state and publisher access before invoking the original update. Changing settings can reopen the menu. The test places an emerald in the final chest cell, switches the chest to private storage, and separately enables automatic ejection on a tank. Compare `eq-dimensional_chest-settings` on 1.21.1 and `eq-dimensional_tank-settings` on 26.1.2 for the drawer and its bottom edge.

The tank now starts with a real bucket interaction. A single bucket leaves 1,000 mB of water in the tank and an empty bucket in the player's inventory. In the open drawer, replace frequency 1 with 42 using the keyboard and click **Change**. The tank reads **Liquid: Empty**. Type 1 and submit again. The water line and the full readout return, including the temperature and amount. The drawer remains attached and the auto-eject setting survives. The checks follow the new sessions and verify the owner's channel, server storage sample and client gauge for both changes.

The tablet menu resolves the main hand at construction. The desktop locks that exact stack on the server until the session is released. The check links a tablet to a private chest by crouch-using it, opens it, deposits two diamonds into the second-to-last cell and closes it. The final assertion reads the backing chest storage directly. The paired 1.21.1 `eq-dimensional_tablet-active` frames show the corresponding cell on the tablet.

In all five pinned DimStorage releases, `DimTablet.use` checks the main hand before asking the server to open a menu. Version 8.0.1 compares the hand enum by ordinal and the four newer releases compare by identity. Crouch-use on a block can read the interaction hand for linking. It does not provide an offhand menu route. SIU retains this distinction.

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

### Fitted rod, charged gadget and frequency round trip

The tackle check now attaches a worm, fishing line and bobber alongside the fitted iron hook. Compare `eq-tackle_box-rigged`, `eq-tackle_box-stowed` and `eq-tackle_box-restored`. Moving the rod to the player's inventory removes all four sockets, leaving the rod silhouette. Putting the rod back restores the four occupied sockets in the original arrangement. The checks track the separate spare hook through every transition and compare the restored contents on the server.

The first Forge reference [51940183575](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940183575) stopped because it expected the spare in the first storage cell as on NeoForge. Forge 1.20.1 instead merges the spare into the equipped stack before looking for a free cell. Its merge pass uses the placeholder handler's slot limit. The repeated original at `0d05160b8` reported `hook=2 iron_hook first=0 air last=0 air cursor=0 air` and verified the same two hooks after removing and refitting the rod. On the desktop at `f661be34f`, Shift-click kept one hook fitted and moved the spare to the player. Neither path lost or created a hook.

| Target | Original | Desktop | Passed desktop checks / frames |
| --- | --- | --- | --- |
| Forge 1.20.1 | [51942050543](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51942050543) | [51940180239](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940180239) | 153 / 27 |
| NeoForge 1.21.1 | [51940176615](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940176615) | [51940173211](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940173211) | 153 / 27 |
| NeoForge 1.21.11 | [51940156915](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940156915) | [51940153060](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940153060) | 130 / 23 |
| NeoForge 26.1.2 | [51940149856](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940149856) | [51940146233](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940146233) | 153 / 27 |
| NeoForge 26.2 | [51941058007](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51941058007) | [51941054815](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51941054815) | 57 / 11 |
| NeoForge 26.3 | [51940809605](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940809605) | [51940806453](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51940806453) | 130 / 23 |

The 1.21.1, 1.21.11 and 26.1.2 pairs used `f661be34f`. A separate pipe fixture failed compilation on the two newer releases. The successful reruns used `c01c9b384` for 26.2 and `1ec465005` for 26.3. The shorter profiles follow the publisher availability table above.

## Dimensional network and changing permissions

The pack-version profiles at `806067a68` connect the original tank to a real Pipez fluid pipe and a second tank on public channel 42. The profiles first switch a filled tank from channel 1 to an empty 42 and back. After the pipe starts extracting, the server must find an empty source and exactly 1,000 mB of water at the destination. Compare `eq-dimensional_tank-channel-1` and `eq-dimensional_tank-drained`. Both clients drop the water line and liquid details together while the drawer still shows channel 1, public ownership and auto-eject.

| Target | Original | Desktop, 166 checks and 28 frames | Extended desktop, 177 checks and 32 frames |
| --- | --- | --- | --- |
| NeoForge 1.21.1 | [51943831853](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943831853) | [51943827876](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943827876) | [51945227296](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945227296) |
| NeoForge 26.1.2 | [51943839172](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943839172) | [51943835577](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943835577) | [51945230719](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945230719) |

The server compares a connected player and a second identity created through NeoForge's `FakePlayerFactory` at the same distance. Both can reach a public chest. Only the owner retains private access. Changing the owner invalidates the first player's open menu. The extended desktop runs at `760bf6e85` additionally try a normal use action while revoked, check for the absence of both desktop and native menus on client and server, restore ownership and require a fresh authorized session.

Those runs also resize the exposed chest and tank controls from GUI scale 2 to 3 and back before changing settings. The controls remained usable, but visual comparison found that clamping the chest with its old right-hand drawer shifted it over the player inventory. Core now asks an overflowing native template to recompute its attachments before moving the owner. The regression checks the entire drawer and the player grid for overlap.

At `3509b8043`, runs [51947024956](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51947024956) on 1.21.1 and [51947028654](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51947028654) on 26.1.2 each passed all 177 checks with 32 frames. In `eq-dimensional_chest-scale-3` the drawer folds to the left. At scale 2 it returns to the right, with the player cells and header clear in both views. The tank kept its water reading, and the controls worked again after both scale changes. This correction leaves pinned positions and player placement preferences intact.

## Linked tablet across dimensions

At `5ffdf2307`, the 1.21.1 pair ([51949259718](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949259718) original, [51949255719](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949255719) desktop) and 26.1.2 pair ([51949267321](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949267321) original, [51949263394](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949263394) desktop) each passed. Both desktop runs recorded 187 checks and 34 frames.

The player closes the linked tablet after depositing two diamonds in the private Overworld chest. The same tablet opens in the Nether. Both versions show the two diamonds in the penultimate cell of the bottom row. A shift-click returns both to the player. The server checks the active menu and the physical chest after returning to the Overworld. The original closes the tablet before the return. SIU travels back with it open and must discard the session, release the item lock on both sides and have no pending slot changes.

## Further checks

Check permissions with two connected players, resize during the drawer animation, and confirm tablet persistence across reconnect. Compare all three mod families in the actual packs with their normal resource packs and controls.
