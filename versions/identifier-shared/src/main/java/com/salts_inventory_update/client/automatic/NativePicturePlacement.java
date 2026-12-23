package com.salts_inventory_update.client.automatic;

import com.salts_inventory_update.api.client.desktop.DesktopNativePicture;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Matrix3x2fc;
import org.jspecify.annotations.Nullable;

/** A custom picture keeps its full geometry even when a region shows only one fragment. */
record NativePicturePlacement(ScreenRectangle area, ScreenRectangle scissor) {
    static @Nullable NativePicturePlacement place(DesktopNativePicture<?> adapter, int left, int top, int right, int bottom,
            @Nullable ScreenRectangle nativeScissor, Matrix3x2fc transform, ScreenRectangle clip) {
        if (right <= left || bottom <= top) return null;
        var source = new ScreenRectangle(left, top, Math.subtractExact(right, left), Math.subtractExact(bottom, top));
        var area = adapter.desktopPictureBounds(source).transformMaxBounds(transform);
        var visible = area.intersection(NativeFrameBuffer.clip(nativeScissor, transform, clip));
        return visible == null || visible.width() <= 0 || visible.height() <= 0
            ? null : new NativePicturePlacement(area, visible);
    }

    Object move(DesktopNativePicture<?> source) {
        var moved = source.moveDesktopPicture(area, scissor);
        if (moved == null || moved == source || moved.getClass() != source.getClass())
            throw new IllegalArgumentException("Native picture adapter must rebuild " + source.getClass().getName());
        return moved;
    }

    void validate(int left, int top, int right, int bottom, @Nullable ScreenRectangle actualClip) {
        if (area.left() != left || area.top() != top || area.right() != right || area.bottom() != bottom
                || !scissor.equals(actualClip))
            throw new IllegalArgumentException("Native picture adapter changed the destination or scissor");
    }
}
