package com.salts_inventory_update.compat.nativewindows;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

/** Forward native-screen coordinates using the input event for this game version. */
public final class NativePointer {
    private NativePointer() {}

    public static boolean scroll(AbstractContainerScreen<?> screen, double x, double y, double dx, double dy) {
        return screen.mouseScrolled(x, y, dx, dy);
    }

    public static boolean click(AbstractContainerScreen<?> screen, double x, double y, int button, boolean alt) {
        return screen.mouseClicked(x, y, button);
    }
}
