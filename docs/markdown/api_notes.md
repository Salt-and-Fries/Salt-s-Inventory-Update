# Public API usage notes

These notes accompany the matching types in the [generated reference](api_reference.md).

## RecipeBrowserAccess

`beginIngredientCatalog` runs once before a nonempty ingredient grid is drawn.
Providers that need a temporary render state return its cleanup callback.
The desktop invokes it in `finally` before drawing the scrollbar or any
other panel. Tab icons, recipes, carried ingredients and inventory slots
stay outside this scope. The default returns null.

## RecipeIngredientOptions

A provider can return a pin from `RecipeBrowserAccess.pinRecipeOptions` while
its ingredient cycling key is held over a slot with multiple alternatives.
The recipe has already been drawn at its current position. Use GUI coordinates
for both the pointer and the rendered panel, even outside the recipe bounds.
Return the same ingredient identity for a cell across press and release.
Padding and scrollbar space belong to the panel but return no ingredient.

The desktop owns the pin for that placement only. It routes scroll and drag
events before inventory input, draws the option tooltip after other windows,
and uses left and right clicks for recipes and uses respectively. Changing
the placement, leaving the recipe, or releasing the key cancels the pending
selection. Keep provider state local to the returned pin.

## DesktopNativeInventoryShiftClick

Implement this on a native template to observe an explicit Shift-click from the
detached main inventory or hotbar to this focused target. The callback runs
synchronously within the live screen's input scope, before normal quick move.
Do not retain the screen or slot, move the stack yourself or dispatch another
quick move. API transfers and bulk moves never send this gesture.

## DesktopMenuBindings

Register `registerCraftingResultSlot` on both sides for an exact replacement
that reads vanilla's result container and ignores ordinary slot writes.
Only slot zero on a vanilla crafting table or player inventory may commit
a server-side decrement through that container. Native item consumption
and transaction verification still apply. For a display-only correction
use `DesktopMenuFactories.synchronizeResult` on the client.

Use `registerManualStorage` on a dedicated disposal or sale menu. Use
`excludeChestStorage` for a specific block or provider that repurposes a
vanilla chest. The server identifies the provider at open time and syncs
that choice during open and restoration. Automatic deposits, sorting
and recipe pools exclude reserved storage. Explicit player actions are
still available.

Use `registerPassiveMetadata` only when an item advances a passive statistic
while another inventory slot is clicked. Register the exact item once during
common setup. Close the returned subscription to remove the rule. The predicate
receives copies of the previously published and live stacks with the same item
and count. Reconstruct the one expected change from the older copy and compare
the entire result with the newer copy, including nested inventories. Return false
for any other difference. The server still verifies the original publication,
slot identities, clicked stack and cursor. This rule can admit an ordinary
pickup of a different stack. It never permits a quick transfer or an edit to
the clicked stack.

## DesktopServerWindowHandler

When `usesNativePlayerInventoryQuickMove` returns true, a directed player inventory
transfer calls the target menu's `quickMoveStack` once for the matching physical
slot. Sampling a filter or rejecting a transfer may leave the stack unchanged.
SIU still synchronizes the menu and never retries that gesture through a second
transfer policy. Return false to leave routing to the ordinary menu policy.
A missing slot match also leaves normal routing in charge.

`openingTitle` defaults to the provider's title. When a vehicle opens the menu
of a different object, an editor may need the name of that object instead.
Read it from the authoritative menu without changing either owner. The
server resolves the title before state creation and the initial snapshot.

## DesktopEnderChestMenu

The server asks this [optional menu interface](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/server/desktop/DesktopEnderChestMenu.java)
during vanilla Ender Chest viewer recounts and before restoring a retained
vanilla or keyed Ender Chest menu. The shared server-side `LidBlockEntity`
type allows a modded chest with its own block entity to participate.
Return true only for the exact chest that opened the menu, including
while the window is hidden, and false after removal. Only visible sessions
count as viewers. A retained menu also needs a valid, reachable source and
an unobstructed lid. Handheld items and other chests can share the same
storage without owning this lid. The predicate must have no side effects.
The publisher remains responsible for access checks and balanced opening
and closing, including any transitions in `DesktopServerWindowHandler.visibilityChanged`.

## RecipeBrowserNativeTransfer

An action may provide feedback even when a partial transfer is allowed.
The desktop draws its ARGB color over the button and calls the overlay
on hover with the current recipe origin and pointer in screen coordinates.
Draw only inside the recipe. Do not store the graphics object, send a
packet or change slots in a preview. The click resolves a fresh action
against the live menu. Its server still authorizes the transfer.
