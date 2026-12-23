package com.salts_inventory_update.client.automatic;

import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotGeometry;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import net.minecraft.world.Container;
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
        if (!fits(slot)) return new DesktopNativeView.Slot(id, PARKED, player, false);
        var original = new DesktopWindowBounds(slot.x - 1, slot.y - 1, 18, 18);
        var cell = template != null && geometry != null ? geometry.desktopSlotBounds(id, original) : original;
        if (template != null && cell != null) cell = template.nativeSlotBounds(id, cell);
        return new DesktopNativeView.Slot(id, cell == null ? original : cell, player, cell != null && slot.isActive());
    }

    static boolean fits(Slot slot) {
        return fits(slot.x) && fits(slot.y);
    }

    // Called before the template's first snapshot, when the upper/lower crop
    // cannot be inferred. Hidden cells must not enlarge the fallback crop.
    static @Nullable DesktopWindowBounds fallback(Iterable<Slot> slots, Container inventory) {
        int x = Integer.MAX_VALUE, y = Integer.MAX_VALUE, right = Integer.MIN_VALUE, bottom = Integer.MIN_VALUE;
        for (Slot slot : slots) {
            if (slot.container == inventory || !fits(slot) || !slot.isActive()) continue;
            x = Math.min(x, slot.x - 1);
            y = Math.min(y, slot.y - 1);
            right = Math.max(right, slot.x + 17);
            bottom = Math.max(bottom, slot.y + 17);
        }
        if (x >= right || y >= bottom || (long) right - x > Integer.MAX_VALUE || (long) bottom - y > Integer.MAX_VALUE)
            return null;
        return new DesktopWindowBounds(x, y, right - x, bottom - y);
    }

    private static boolean fits(int coordinate) {
        return coordinate > Integer.MIN_VALUE && coordinate <= Integer.MAX_VALUE - 17;
    }
}
