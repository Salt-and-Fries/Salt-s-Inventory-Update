package com.salts_inventory_update.compat.nativewindows;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;

public final class LaserPointer {
    private LaserPointer() {}

    public static void click(AbstractContainerScreen<?> screen, double x, double y, int button) {
        screen.mouseClicked(new MouseButtonEvent(x, y, new MouseButtonInfo(button, 0)), false);
    }
}
