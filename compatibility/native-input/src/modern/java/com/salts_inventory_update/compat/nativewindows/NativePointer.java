package com.salts_inventory_update.compat.nativewindows;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;

/** Forward native-screen coordinates using the input event for this game version. */
public final class NativePointer {
    private NativePointer() {}

    public static boolean scroll(AbstractContainerScreen<?> screen, double x, double y, double dx, double dy) {
        return screen.mouseScrolled(x, y, dx, dy);
    }

    public static boolean click(AbstractContainerScreen<?> screen, double x, double y, int button, boolean alt) {
        return screen.mouseClicked(new MouseButtonEvent(x, y, new MouseButtonInfo(button, alt ? com.mojang.blaze3d.platform.InputConstants.MOD_ALT : 0)), false);
    }
}
