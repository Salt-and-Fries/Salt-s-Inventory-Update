package com.salts_inventory_update.client.automatic;

import net.minecraft.client.gui.navigation.ScreenRectangle;

/** Converts an already translated GUI scissor to bottom-origin framebuffer pixels. */
record NativePanelClip(int x, int y, int width, int height) {
    static NativePanelClip resolve(ScreenRectangle bounds, int pixelHeight, double scale) {
        return new NativePanelClip((int) Math.floor(bounds.left() * scale),
                (int) Math.floor(pixelHeight - bounds.bottom() * scale),
                Math.max(0, (int) Math.ceil(bounds.width() * scale)),
                Math.max(0, (int) Math.ceil(bounds.height() * scale)));
    }
}
