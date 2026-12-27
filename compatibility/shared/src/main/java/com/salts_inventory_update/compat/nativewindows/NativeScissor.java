package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import net.minecraft.client.renderer.Rect2i;

/** Convert absolute GUI coordinates to a bottom-origin scissor in a captured native panel. */
public final class NativeScissor {
    private NativeScissor() {}

    public static Rect2i pixels(DesktopNativeRenderTarget target, int x, int y, int width, int height) {
        int left = x + DesktopNativeRenderTarget.scissorOffset(true);
        int bottom = y + height + DesktopNativeRenderTarget.scissorOffset(false);
        double scale = target.guiScale();
        return new Rect2i((int) Math.floor(left * scale), (int) Math.floor(target.pixelHeight() - bottom * scale),
                (int) Math.ceil(width * scale), (int) Math.ceil(height * scale));
    }
}
