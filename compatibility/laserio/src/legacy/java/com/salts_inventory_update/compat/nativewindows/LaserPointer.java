package com.salts_inventory_update.compat.nativewindows;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public final class LaserPointer {
    private LaserPointer() {}

    public static void click(AbstractContainerScreen<?> screen, double x, double y, int button) {
        screen.mouseClicked(x, y, button);
    }
}
