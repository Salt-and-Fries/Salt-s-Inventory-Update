package com.salts_inventory_update.api.client.desktop;

import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Set;
import net.minecraft.world.item.Item;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.client.input.MouseButtonEvent;

/**
 * A contribution to one built-in window, using its normal desktop coordinates and lifetime.
 * Surface regions extend the owner's hit/placement bounds. Use a separately registered
 * menu window for another inventory; this contribution does not create a second slot transport.
 */
public interface DesktopBuiltinAttachment {
    /** Opt out of auto-focus on creative tab clicks. Explicit search shortcuts still focus the input. */
    default boolean manualCreativeSearchFocus() { return false; }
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
                                        net.minecraft.client.input.KeyEvent event) { return false; }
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
    default boolean keyPressed(DesktopInputContext<AbstractContainerMenu, Void> c, net.minecraft.client.input.KeyEvent event) { return false; }
    default boolean keyReleased(DesktopInputContext<AbstractContainerMenu, Void> c, net.minecraft.client.input.KeyEvent event) { return false; }
    default boolean charTyped(DesktopInputContext<AbstractContainerMenu, Void> c, net.minecraft.client.input.CharacterEvent event) { return false; }
    default boolean wantsTextInput(DesktopWindowContext<AbstractContainerMenu, Void> c) { return false; }
    default void cancelPointer(DesktopWindowContext<AbstractContainerMenu, Void> c) { }
    default void keyboardFocusChanged(DesktopWindowContext<AbstractContainerMenu, Void> c, boolean focused) { }
    /** Opt-in content replacement. Core retains its frame, guide and effects. */
    default boolean replacesContent(DesktopWindowContext<AbstractContainerMenu, Void> context) { return false; }
    default void renderContent(DesktopRenderContext<AbstractContainerMenu, Void> context) { }
    /** Request a normally hidden player-menu slot while this attachment is active. */
    default boolean requestsBuiltinSlot(int menuSlotId) { return false; }
    /** Absolute GUI bounds; empty retains normal built-in geometry. */
    default java.util.Optional<DesktopWindowBounds> builtinSlotBounds(DesktopWindowContext<AbstractContainerMenu, Void> context, int menuSlotId) { return java.util.Optional.empty(); }
    default java.util.Optional<DesktopWindowBounds> recipeBookButtonBounds(DesktopWindowContext<AbstractContainerMenu, Void> context) { return java.util.Optional.empty(); }
    /** A real cell of a live, registered embedded session; Core validates ownership and slot ID. */
    default @Nullable DesktopSessionSlotHit embeddedSlotAt(DesktopSlotContext<AbstractContainerMenu, Void> context, double x, double y) { return null; }

    /** Native player-menu hit; Core retains its normal authenticated gesture transport. */
    default @Nullable DesktopSlotHit slotAt(DesktopSlotContext<AbstractContainerMenu, Void> context, double x, double y) { return null; }
    /** Blocks underlying owner slots within an active content replacement. */
    default boolean occludes(DesktopWindowContext<AbstractContainerMenu, Void> context, double x, double y) { return false; }
    default void opened(DesktopWindowContext<AbstractContainerMenu, Void> context) { }
    default void suspended(DesktopWindowContext<AbstractContainerMenu, Void> context) { }
    default void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) { }
    default void tick(DesktopWindowContext<AbstractContainerMenu, Void> context) { }
    /** Above the owner's content and below later windows. */
    default void render(DesktopRenderContext<AbstractContainerMenu, Void> context) { }
    default boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> context,
                                 MouseButtonEvent event, boolean doubleClick) { return false; }
    default boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> context,
                                  int mouseX, int mouseY) { return false; }
    default List<DesktopWindowRegion> regions(DesktopWindowContext<AbstractContainerMenu, Void> context) { return List.of(); }
}
