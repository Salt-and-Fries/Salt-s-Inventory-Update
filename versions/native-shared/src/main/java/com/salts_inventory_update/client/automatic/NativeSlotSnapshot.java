package com.salts_inventory_update.client.automatic;

import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotGeometry;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;

/** Convert one published slot without changing the publisher's slot indices. */
final class NativeSlotSnapshot {
    private static final DesktopWindowBounds PARKED = new DesktopWindowBounds(-18, -18, 18, 18);

    private NativeSlotSnapshot() {}

    static DesktopNativeView.Slot capture(int id, Slot slot, boolean player,
            @Nullable DesktopNativeSlotGeometry geometry, @Nullable DesktopNativeTemplate<?, ?> template) {
        // Scrolling inventories can park cells at an integer sentinel. Do the
        // range check before subtracting the frame, leaving real side rails alone.
        if (!fits(slot.x) || !fits(slot.y)) return new DesktopNativeView.Slot(id, PARKED, player, false);
        var original = new DesktopWindowBounds(slot.x - 1, slot.y - 1, 18, 18);
        var cell = template != null && geometry != null ? geometry.desktopSlotBounds(id, original) : original;
        if (template != null && cell != null) cell = template.nativeSlotBounds(id, cell);
        return new DesktopNativeView.Slot(id, cell == null ? original : cell, player, cell != null && slot.isActive());
    }

    private static boolean fits(int coordinate) {
        return coordinate > Integer.MIN_VALUE && coordinate <= Integer.MAX_VALUE - 17;
    }
}
