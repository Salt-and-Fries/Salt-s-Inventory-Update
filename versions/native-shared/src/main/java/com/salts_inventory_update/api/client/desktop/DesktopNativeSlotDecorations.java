package com.salts_inventory_update.api.client.desktop;

/** Implement on the original screen when its empty slots draw additional artwork. */
@FunctionalInterface
public interface DesktopNativeSlotDecorations {
    /**
     * Return true to capture the screen's empty-slot rendering, including its placeholder
     * and any ghost or disabled overlay. Use the original menu slot index. The desktop
     * retains stacks, drag previews, hit testing and clicks. This query must be side-effect free.
     */
    boolean desktopDecorateEmptySlot(int menuSlotId);
}
