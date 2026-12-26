# Refined Storage worn devices and chemical storage

The `rsgear` and `reference-rsgear` clients use the Curios integration files in each pack lock. Both clients put the device in the second available slot, leave the hand empty and invoke Refined Storage's key handler. The first slot must remain available. The checks cover creative and charged survival versions of the Portable Grid and Wireless Grid. Integration 2.0.1 on 26.1.2 also tags the Wireless Autocrafting Monitor as wearable. The 1.0.0 release on 1.21.1 omits that tag.

## Energy and ownership

- The fixture charges an ordinary device with the publisher's energy storage API. It reads the configured opening and transfer costs. The network contains a real transmitter with its support face connected to the cable. Earlier runs placed the transmitter facing away from the cable, leaving even the native Wireless Grid inactive.
- With power, a player deposits and retrieves 32 stone through the visible grid. A second wired grid independently observes the network count. Closing and unequipping must leave 32 stone in Inventory, no stored copies, an empty cursor and the expected remaining charge. With no charge the first deposit must leave the stack on the cursor and storage empty.
- After a second powered opening the server replaces the worn item through Curios with an identical copy. The desktop must close and release the equipment slot. Matching the item type or its components alone cannot authorize a new device.

Refined Storage 3 writes energy on a copy. In [the first 26.1.2 deposit](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51923077930) the network consumed power and SIU lost its source before it could update the cursor. [Tracking individual writes](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51924373084) still failed on the NeoForge energy bridge. Its item exchange removes the stack and inserts the updated one in separate calls.

Compatibility now follows the publisher's slot reference for the lifetime of the server lease. A complete network debit may advance that identity only when it started on the owned object, the charge changed by the expected amount and the count and remaining components match. The portable device's direct energy write also requires the original object and an energy-only change. The normal cursor and session checks remain in force.

## Hosted evidence

| Target | Original | Desktop | Coverage |
| --- | --- | --- | --- |
| 1.21.1 NeoForge | [51923074371](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51923074371) | [51925756662](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925756662) | 161 checks and 18 frames, including replacement and the separate Mekanism gauge fixture |
| 26.1.2 NeoForge | [51923081757](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51923081757) | [51925752967](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51925752967) | 157 checks and 12 frames, including powered monitor and replacement |

The original clients ran at `efa0eb695` and both desktops at `aaf3a8d6c`. In both comparisons the portable gauge moves from beside the original inventory to the right of the grid. The disk slot, left toolbar, search field, scrollbar and 9-column list remain visible. The powered deposit shows the native Stone tooltip. On extraction and the uncharged attempt the cursor retains 32 stone and the displayed grid clears. The wireless monitor preserves its task panes, scrollbars and two cancellation controls.

### Mouse actions while carrying

The first desktop comparison showed that hiding ordinary item tooltips while carrying also removed the publisher's mouse-button hints. Refined Storage now opts in only for lists consisting entirely of its mouse action components. The topmost native window can present those hints when idle. A mixed tooltip, covered cell or active drag stays suppressed.

At `79f19c0ad`, [51929202289](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929202289) on 1.21.1 passed 228 checks with 29 frames and [51929209254](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929209254) on 26.1.2 passed 176 checks with 15 frames. Compared with the originals above, both now show matching mouse buttons next to the stack on extraction and on a blocked deposit. The hint disappears behind the moved inventory and during a real two-slot drag. The two slots each show 16 stone. Returning them to the cursor restores the hint before the deposit. The test unlocks Inventory for the move and restores its previous coordinates before locking it again. With `resetLockedWindows` enabled, the lock itself then restores the configured default position.

These focused profiles exercise the locked releases outside the complete packs. They do not exercise a portable disk change during concurrent extraction or a second player changing network security.

## Mekanism chemical storage

The 1.21.1 profile uses the ATM10 files for the Mekanism integration 1.2.0, Mekanism 10.7.19 and Extra Disks 4.0.15. The 64B and Creative blocks come from the integration. The 65536B and Infinite blocks come from Extra Disks. All four open the integration's `chemical_storage_block` menu with 45 slots. SIU keeps the native gauge, nine resource filters and left control strip on the machine. Its player slots appear in Inventory. There is no corresponding Mekanism integration file in the ATM11 setup used here.

The fixture waits for the network before inserting 32 B of hydrogen through the storage API. Opening the block afterwards is significant because the publisher sends the stored amount with the opening data. The server also supplies a basic tank containing 1 B through Mekanism's chemical capability. The player picks it up and selects the first filter, returns the tank, then clears the filter empty-handed. Each click checks the filter resource, the 32 B still in storage, the unchanged sample and the cursor or inventory holding the tank. These are filter actions, so no chemical should move.

At `f8c450f5c`, [51929997648](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929997648) in the original game and [51929994240](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51929994240) on SIU passed. SIU recorded 236 checks and 29 frames. The 64B gauge showed half full. The 65536B gauge rounded down to 0% while reporting 32 B, and both unbounded variants displayed 32 B without a finite fill percentage. Comparing those frames exposed two further presentation cases. The compact title omitted the ends of the three longest names. The native filter tooltip also needed a separate capture after returning the tank, since SIU suppresses ordinary item tooltips while carrying a stack.

At `bf585409a`, [51932057099](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932057099) and [51932053584](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932053584) passed the extended comparison. The SIU run recorded 252 checks and 37 frames. With the tank returned, all four pairs display the publisher's “Hydrogen” and “Click to clear” tooltip. On the desktop, hovering the visible title text reveals the full Creative, 65536B or Infinite name. The complete 64B caption needs no hint. Moving onto a title control, padding or the machine body excludes the title hint, as does holding the sample tank.
