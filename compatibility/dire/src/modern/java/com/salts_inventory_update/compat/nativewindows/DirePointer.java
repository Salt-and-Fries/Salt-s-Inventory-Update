package com.salts_inventory_update.compat.nativewindows;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;

/** Invoke the original press handler without constructing a second input route. */
public final class DirePointer {
    private DirePointer() {}

    public static void click(AbstractContainerScreen<?> screen, double x, double y, int button) {
        screen.mouseClicked(new MouseButtonEvent(x, y, new MouseButtonInfo(button, 0)), false);
    }
}
