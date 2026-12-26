# Security Craft

## Routes and designs

Project 64760 ships 1.10.2.1 for Forge 1.20.1 and NeoForge 1.21.1, 1.21.11, 26.1.2 and 26.2. NeoForge 26.3 uses 1.10.2.1-beta4. The six file IDs in target order are 8336490, 8336498, 8336503, 8336505, 8611828 and 9139293. The 1.21.1 fixture uses ATM10's file lock. Other targets are standalone pins in `qa/atm/security.py`.

`SecurityCraftMenus` opts into publisher construction and preserves the original checks. `SecurityCraftWindows` retains the device artwork, excludes duplicate player cells and uses the original control geometry. The template contains 18 device menu types. Its registration count exceeds the number of player routes exercised below.

| Device | Retained behavior |
| --- | --- |
| Alarm and security sea boat | The modifier opens block and entity module rows respectively. The boat test crouches to edit, checks the exact entity and backing module inventory, then fits a Smart Module. |
| Projector and disguise module | Preserve the negative-X block-state page, property buttons, preview and editor as one composition. The projector's live updates stay with the publisher. On the hosted disguise screen the publisher's save routine runs on actual selector changes. Only its parent screen teardown is suppressed during that save. A replacement selector detaches the previous slot listener. |
| Keycard reader | The card slot and linking control stay in their original positions. Usage and settings messages retain the original codec, validated menu, position and player context. |
| Scanner and trading station | Ghost writes must reach the client display inventory. The scanner's first ten cells and the station's payment and reward cells use the exact block entity and owner. Real payment or confiscation slots remain normal slots. SIU keeps the optional confiscation grid on the right. |
| Laser, trophy system and camera | Preserve directional switches, the projectile list, module hints and lens wells. The directional check requires an installed Smart Module. |
| Block pocket manager and change detector | Keep version-specific controls and history panel. The detector omits the inventory caption before joining the lower strip. |
| Reinforcer, keycard holder and briefcase | Retain mode and contents under the original source stack. The briefcase storage policy excludes the player's cells. |
| Keypad furnace, smoker and blast furnace | Retain the cooking area, fuel and output under each original menu. |
| Reinforced lectern | Remains the original book interface. |

The server keeps the locked item identity for the three hand-backed containers. The client may have a reconstructed copy. The scanner's browser action is scoped to a loaded, matching, owned block entity and a genuine sample slot. A physical stack remains in the player's inventory when used as a sample.

## Hosted evidence

The first three desktop device runs included scanner sampling, a projected stair block, lens and Smart Module insertions, linking a card and assigning three emeralds as a trade sample. The second set of original runs added the sea boat and changed a stair facing inside the disguise module before closing and reopening it. Run identifiers link to the source artifacts and commit.

| Target | Desktop through trade, `74d7b572` | Original with boat and disguise, `aa983a26` |
| --- | --- | --- |
| Forge 1.20.1 | [51370778925](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370778925) | [51373772274](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51373772274) |
| NeoForge 1.21.1 | [51370763935](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370763935) | [51373765120](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51373765120) |
| NeoForge 26.1.2 | [51370772415](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370772415) | [51373779300](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51373779300) |

The [ATM10 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51372526956) showed faded module hints turning almost white against the world. The Forge trophy image showed the same symptom. On those two versions the publisher draws the hint with half opacity onto an opaque panel. Its default blend settings replaced the destination alpha, so the desktop blended the world back in. `SecurityModuleBlendMixin` preserves accumulated opacity for that upload under the exact hosted owner and restores the publisher's blend settings in a finally block.

The expanded desktop runs cover the real boat modifier path, one module insert, source release and a saved stair orientation. [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51378210049) on `2e3852ba` confirmed south-facing stairs after reopen. Forge constructs the screen before creating its session snapshot, so the observer attaches during initialization and checks the live owner when saving. The new trophy capture also shows the original amber icon. [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51375966969) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51375978629) on `ce207b45` passed before that lifecycle adjustment. Both also canceled a JEI drag, applied a crafting table to the second scanner filter, checked that the original diamond sample survived and verified an ordinary recipe click. The scanner frames retain the full sample stack on the player side.

## Sea boat sessions

At `992122f10` the expanded desktop run passed on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51380406127). On 26.2 [51380380773](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51380380773) and 26.3 [51380390375](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51380390375) the publisher's `CustomizeBlockMenu.stillValid` cast a sea boat's module inventory to a block entity. The two preceding modern releases checked the position recorded at opening, which can outlive a removed boat.

For 1.21.11 and later `CustomizeEntityMenuMixin` validates the live entity, its identity in the player's current world, the publisher's owner check and Minecraft's interaction range with the original four-block allowance. The separate block constructor retains its original validation. Compatibility must be present on the server for this fix.

All four desktop runs at `a0382918c` passed. They opened a boat using the modifier while crouching, installed a Smart Module, closed and reopened the editor, checked the installed module and removed the boat while editing. Both `security-boat-reopen` and `security-boat-release` passed on [1.21.11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869400637), [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869397586), [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869391664) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51869394548). The 26.1.2 active frame shows all four sockets, the amber module, the enabled indicator and the external option controls.

## Further checks

Exercise the original owner setup on a briefcase and the three keypad cooking devices, including a second player without permission and a legitimately authorized player. Verify that revoking access and removing the device both close the session. Recheck the scanner storage variant with confiscated items, its lens and a second scanner active. Check switched property pages and a resize with the disguise editor open. Captures of owned machines alone do not demonstrate those cases or full-pack acceptance.
