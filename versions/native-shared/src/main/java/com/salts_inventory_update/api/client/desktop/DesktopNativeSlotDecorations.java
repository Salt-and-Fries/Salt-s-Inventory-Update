package com.salts_inventory_update.api.client.desktop;

/** Implement on the original screen for custom slot artwork. */
@FunctionalInterface
public interface DesktopNativeSlotDecorations {
    /**
     * Return true to capture the screen's empty-slot rendering, including its placeholder
     * and any ghost or disabled overlay. Use the original menu slot index. The desktop
     * retains stacks, drag previews, hit testing and clicks. This query must be side-effect free.
     */
    boolean desktopDecorateEmptySlot(int menuSlotId);

    /**
     * Paint the occupied item on top of the native slot frame. The coordinates
     * identify the upper left of the normal 16 by 16 item. Return true only if
     * the item was painted, or false for the original stack. Called inside the
     * current clip and never for drag previews. Do not mutate the slot, its
     * stack or the menu. The desktop owns highlights, tooltip and input dispatch.
     */
    default boolean desktopRenderOccupiedSlot(DesktopRenderContext<?, ?> context, int menuSlotId, int x, int y) {
        return false;
    }
}
