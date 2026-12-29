package com.salts_inventory_update.api.client.desktop;

import java.util.List;
import java.util.UUID;
import com.salts_inventory_update.api.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Client-thread access to existing windows, without transferring their model/session ownership.
 * External presentations transform rendering and pointer coordinates themselves.
 */
public interface DesktopWorkspace {
    List<DesktopWorkspaceWindow> windows();
    DesktopWindowHandle ensureWindow(DesktopWorkspaceWindow.Kind kind);
    /** Restores an existing window's full surface without changing its lifetime or requesting screen focus. */
    void restoreWindow(UUID id);
    void initialize(int width, int height);
    void tick();
    void renderWindow(UUID id, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick);
    /** Draws Salt's ordinary resizable window frame and title without creating a window or session. */
    void renderWindowFrame(GuiGraphicsExtractor graphics, DesktopWindowBounds bounds, Component title);
    /** Read-only item representation of a window's source for inactive external previews. */
    ItemStack previewIcon(UUID id);
    void renderCarried(GuiGraphicsExtractor graphics, int mouseX, int mouseY);

    /** Shelves overlay the displayed pair in screen coordinates, above the window transforms. */
    void renderRecipeShelves(GuiGraphicsExtractor graphics, int mouseX, int mouseY, int availableHeight);
    boolean recipeShelfAt(double x, double y);
    List<DesktopControllerTarget> recipeShelfTargets();
    boolean recipeShelfPointer(PointerAction action, double x, double y, int button, double dx, double dy);
    boolean editingRecipeSearch();
    /** Tests a displayed window's native interactive extent, including external regions and popups.
     * Coordinates are before presentation transforms. A modal owner also receives outside presses
     * for native popup dismissal and blocks other displayed windows.
     */
    boolean containsPointer(UUID id, double x, double y);
    /** Dispatches native popup outside-press dismissal for this displayed owner only.
     * Coordinates are before presentation transforms; no body click or pointer capture is started.
     */
    boolean dismissOutsidePointer(UUID id, double x, double y);
    boolean pointer(UUID id, PointerAction action, double x, double y, int button, double deltaX, double deltaY);
    boolean keyPressed(int key, int scanCode, int modifiers);
    boolean keyReleased(int key, int scanCode, int modifiers);
    boolean charTyped(char character, int modifiers);
    /** Preserves the native Unicode code point on modern text-input events. */
    boolean charTyped(int codepoint, int modifiers);
    /** True only while this window owns an editable text field, rather than a modal dialog or button. */
    boolean textInputActive(UUID id);
    /** Current editable field rectangles, before presentation transforms; empty when an owner supplies focus only. */
    List<DesktopWindowBounds> textInputBounds(UUID id);
    net.minecraft.world.inventory.Slot hoveredSlot(UUID id, double x, double y);
    /** Visible native slot geometry for cursor snapping; coordinates are before presentation transforms. */
    List<DesktopSlotHit> visibleSlots(UUID id);
    /** Enabled native controls, including an attached recipe guide and its expanded choices.
     * Coordinates are before presentation transforms; slots remain available through visibleSlots.
     */
    List<DesktopWindowBounds> visibleControls(UUID id);
    /** Logical native navigation cells, including catalogs, tabs, slots and menu choices. */
    List<DesktopControllerTarget> controllerTargets(UUID id);
    /** Scrolls one row in the hovered list. Direction is -1 for up and +1 for down.
     * Edge-only requests scroll only at its first/last visible row and only if another row exists.
     */
    boolean scrollController(UUID id, double x, double y, int direction, boolean edgeOnly);
    /** Read-only test for a hovered native list with more rows in at least one direction.
     * Coordinates are before presentation transforms; custom handlers are not invoked as probes.
     */
    boolean controllerScrollAvailable(UUID id, double x, double y);
    /** Clears an occupied creative cursor, otherwise adds a catalog item to a compatible or empty hotbar slot.
     * Returns true when the pointer belongs to the catalog, including a full-hotbar rejection.
     */
    boolean creativeHotbarAt(UUID id, double x, double y, boolean stack);
    /** Read-only creative catalog hit test, without adding an item or changing the selected tab. */
    boolean creativeCatalogAt(UUID id, double x, double y);
    /** Read-only test for quick-move deleting an unlocked hotbar stack in a regular creative tab.
     * Other windows and the creative Inventory tab retain normal quick-move behavior.
     */
    boolean creativeHotbarDeleteAt(UUID id, double x, double y);
    /** Native visual extent of the window and attached panels, before presentation transforms. */
    DesktopWindowBounds presentationBounds(UUID id);
    void clickAt(UUID id, double x, double y, int button, net.minecraft.world.inventory.ClickType type);
    void dropCarried(int button);
    /** A defensive copy of the shared cursor stack, or empty when no item is carried. */
    ItemStack carriedStack();
    /**
     * Resolve an active, unlocked menu slot or the player's model under the desktop pointer.
     * Empty when obscured, dragging, outside the native desktop or carrying no tool.
     */
    default java.util.Optional<DesktopInspection> inspectionAt(double x, double y) {
        return java.util.Optional.empty();
    }
    void cancelInput();
    /** Route quick-move to the other member of this pair; an inventory-less destination rejects it. */
    void transferPair(UUID first, UUID second);
    /** Uses the normal sort-window action against all eligible open storage windows.
     * Force has the same meaning as holding Shift while pressing that window's sort button.
     */
    boolean sortWindow(UUID source, boolean force);
    /** Read-only eligibility for the normal sort action, including its empty-cursor requirement. */
    boolean canSortWindow(UUID source);
    /** Native unlocked crafting recipes or available creative tabs for this displayed window. */
    DesktopContextualMenu contextualMenu(UUID id);
    /** Crafts one native recipe operation and routes its complete result to the opposite window. */
    boolean craftToWindow(UUID source, UUID destination, net.minecraft.resources.ResourceLocation recipe);
    /** Crafts complete native batches up to one output stack, stopping at supply/destination limits. */
    boolean craftStackToWindow(UUID source, UUID destination, net.minecraft.resources.ResourceLocation recipe);
    /** Places one cooking input and fuel when needed; native furnace timing and output remain untouched. */
    boolean prepareCookingRecipe(UUID source, net.minecraft.resources.ResourceLocation recipe);
    /** Starts a server-owned reversible recipe preview, safely clearing native inputs/output. */
    boolean beginRecipeHover(UUID source);
    /** Stages available ingredients in the native grid while retaining their original source. */
    boolean updateRecipeHover(UUID source, net.minecraft.resources.ResourceLocation recipe);
    /** Restores unconsumed ingredients; native furnace fuel is never a preview ingredient. */
    void endRecipeHover(UUID source);
    /** Defensive copies of missing ingredient previews in native menu slot coordinates. */
    List<DesktopRecipeGhost> recipeHoverGhosts(UUID source);
    /** True when a server rejected or safely interrupted this active wheel's preview. */
    boolean recipeHoverRejected(UUID source);
    /** Replaces the normal guide button/panel only while an external host opts in. */
    void setContextualRecipePresentation(boolean enabled);
    /** Lets an external presentation draw Character effects separately; native desktop rendering stays unchanged. */
    void setCharacterEffectsPresentation(boolean enabled);
    /** Null for unsupported windows. Bounds are native coordinates, before host transforms. */
    DesktopContextualBookHint contextualBookHint(UUID id);
    boolean selectContextualTab(UUID id, net.minecraft.resources.ResourceLocation tab);
    void protectWindow(UUID id);
    void forceInventoryHud(boolean enabled);
    void closeClosableWindows();
    boolean isValid();
    boolean isNativeScreenActive();
    /** Native loader widget under the windows. Query at the current pointer on each event.
     * DESKTOP passes input to the covering UI, BLOCKED consumes it without activation
     * and AVAILABLE allows the widget to handle it. Never dispatch from a cached result. */
    BackgroundHit backgroundHit(double x, double y);
    enum BackgroundHit { DESKTOP, BLOCKED, AVAILABLE }
    enum PointerAction { PRESS, RELEASE, MOVE, DRAG, SCROLL }
}
