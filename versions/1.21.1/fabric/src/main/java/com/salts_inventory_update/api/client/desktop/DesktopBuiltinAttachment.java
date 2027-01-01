package com.salts_inventory_update.api.client.desktop;

import java.util.List;
import java.util.Set;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.inventory.AbstractContainerMenu;
import com.salts_inventory_update.api.client.input.MouseButtonEvent;

/**
 * An independently owned contribution to a built-in window. Coordinates use desktop GUI units.
 * Returned slots are real player-menu slots; Core routes their normal authenticated gestures.
 * Instances belong to one window, and must not install a second inventory click transport.
 */
public interface DesktopBuiltinAttachment {
    /** Opt out of auto-focus on creative tab clicks. Explicit search shortcuts still focus the input. */
    default boolean manualCreativeSearchFocus() { return false; }

    /** Return false to keep this attachment fixed. The host can tuck a group of
     * exterior controls anchored to one edge. Mixed layouts can instead use
     * {@link DesktopWindowExtension} per part in their render and hit callbacks. */
    default boolean canRetract(DesktopWindowContext<AbstractContainerMenu, Void> context) { return true; }
    /** Right-clicking the creative search field clears the query and focuses the field. */
    default boolean clearCreativeSearchOnRightClick() { return false; }
    /**
     * Optional creative category selection by item type. Return the same immutable set until the
     * selection changes, or null to leave the list alone. Active sets intersect. The first native
     * entry for each accepted type is retained in tab order. Never affects search or the global tab.
     */
    default @Nullable Set<Item> creativeCategoryFilter(
            net.minecraft.world.item.CreativeModeTab tab) { return null; }
    /**
     * Enter any item-rendering state specific to creative category and search cells.
     * Return the matching cleanup, or null when unused. The grid invokes cleanups in
     * reverse order, even on failure. Nested draws must each balance their own state.
     */
    default @Nullable Runnable beginCreativeCatalog() { return null; }
    /** Shortcut on the owner's menu after modal and text input. -1 indicates no hovered slot on that menu. */
    default boolean inventoryKeyPressed(DesktopInputContext<AbstractContainerMenu, Void> c, int slotId,
                                        com.salts_inventory_update.api.client.input.KeyEvent event) { return false; }
    /** A carried survival stack was clicked outside all windows. Only the visible player
     * inventory or its focused storage receives this event. Return true to replace the ordinary drop. */
    default boolean inventoryOutsidePressed(DesktopInputContext<AbstractContainerMenu, Void> c,
                                            MouseButtonEvent event) { return false; }
    /** Rebound mouse shortcuts on real slots in the owner's menu, before the ordinary slot gesture. */
    default boolean inventoryMousePressed(DesktopInputContext<AbstractContainerMenu, Void> c, int slotId,
                                          MouseButtonEvent event) { return false; }
    /** Called once on entering a different real slot during a slot press. A handled drag
     * cancels pending native slot distribution. A mouse release or cancellation disarms it. */
    default boolean inventoryMouseDragged(DesktopInputContext<AbstractContainerMenu, Void> c, int slotId,
                                          MouseButtonEvent event) { return false; }
    /** Exclusive internal page: suspend other Character contributions and close attached windows. */
    default boolean isolatesContent() { return false; }
    /** Optional complete built-in frame size, including its title strip. */
    default java.util.Optional<DesktopWindowSize> windowSize() { return java.util.Optional.empty(); }
    default boolean mouseReleased(DesktopInputContext<AbstractContainerMenu, Void> c, MouseButtonEvent event) { return false; }
    default boolean mouseDragged(DesktopInputContext<AbstractContainerMenu, Void> c, MouseButtonEvent event, double dx, double dy) { return false; }
    default boolean mouseScrolled(DesktopInputContext<AbstractContainerMenu, Void> c, double x, double y, double dx, double dy) { return false; }
    default boolean keyPressed(DesktopInputContext<AbstractContainerMenu, Void> c, com.salts_inventory_update.api.client.input.KeyEvent event) { return false; }
    default boolean keyReleased(DesktopInputContext<AbstractContainerMenu, Void> c, com.salts_inventory_update.api.client.input.KeyEvent event) { return false; }
    default boolean charTyped(DesktopInputContext<AbstractContainerMenu, Void> c, com.salts_inventory_update.api.client.input.CharacterEvent event) { return false; }
    default boolean wantsTextInput(DesktopWindowContext<AbstractContainerMenu, Void> c) { return false; }
    default void cancelPointer(DesktopWindowContext<AbstractContainerMenu, Void> c) { }
    default void keyboardFocusChanged(DesktopWindowContext<AbstractContainerMenu, Void> c, boolean focused) { }
    /** Opt-in content replacement. Core retains its frame, guide and effects. */
    default boolean replacesContent(DesktopWindowContext<AbstractContainerMenu, Void> context) { return false; }
    default void renderContent(DesktopRenderContext<AbstractContainerMenu, Void> context) { }
    /** Absolute GUI bounds; empty retains normal built-in geometry. */
    default java.util.Optional<DesktopWindowBounds> builtinSlotBounds(DesktopWindowContext<AbstractContainerMenu, Void> context, int menuSlotId) { return java.util.Optional.empty(); }
    default java.util.Optional<DesktopWindowBounds> recipeBookButtonBounds(DesktopWindowContext<AbstractContainerMenu, Void> context) { return java.util.Optional.empty(); }
    /** A real cell of a live, registered embedded session; Core validates ownership and slot ID. */
    default @Nullable DesktopSessionSlotHit embeddedSlotAt(DesktopSlotContext<AbstractContainerMenu, Void> context, double x, double y) { return null; }

    default void opened(DesktopWindowContext<AbstractContainerMenu, Void> context) { }
    /** Release transient hover/global native state while hidden; the instance may resume later. */
    default void suspended(DesktopWindowContext<AbstractContainerMenu, Void> context) { }
    default void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) { }
    default void tick(DesktopWindowContext<AbstractContainerMenu, Void> context) { }
    /**
     * Keep a normally conditional built-in slot visible and interactive in the owner.
     * Character currently supports the native offhand (45). Other presentations of the
     * same menu slot are retained; all of them address the same server-owned stack.
     */
    default boolean requestsBuiltinSlot(int menuSlotId) { return false; }
    /** Foreground of the owning window, above its preview and controls, below later windows. */
    default void render(DesktopRenderContext<AbstractContainerMenu, Void> context) { }
    default @Nullable DesktopSlotHit slotAt(DesktopSlotContext<AbstractContainerMenu, Void> context, double x, double y) { return null; }
    /** Blocks underlying owner slots, without blocking other windows or creating a global modal. */
    default boolean occludes(DesktopWindowContext<AbstractContainerMenu, Void> context, double x, double y) { return false; }
    /** Reserve surface-relative space for expandable panels, without painting or blocking that space. */
    default List<DesktopWindowBounds> placementBounds(DesktopWindowContext<AbstractContainerMenu, Void> context) { return List.of(); }
    default boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> context,
                                 MouseButtonEvent event, boolean doubleClick) { return false; }
    default boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> context,
                                  int mouseX, int mouseY) { return false; }
    /** Surface-relative bounds used for input, controller slot discovery and viewport placement. */
    default List<DesktopWindowRegion> regions(DesktopWindowContext<AbstractContainerMenu, Void> context) { return List.of(); }
}
