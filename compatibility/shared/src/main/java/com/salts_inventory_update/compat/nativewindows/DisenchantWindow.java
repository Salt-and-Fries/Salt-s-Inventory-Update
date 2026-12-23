package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

/** Both publishers paint the book, inputs, arrow and XP line on the original
 * 176-pixel work surface. The first inventory well starts at y=83. */
final class DisenchantWindow {
    private DisenchantWindow() {}

    static DesktopNativeLayout layout(DesktopNativeView view) {
        if (view.imageBounds().width() != 176 || view.slots().size() != 39)
            return NativeWindowPolish.machine(view);
        return DesktopNativeLayout.builder().keep("machine", new DesktopWindowBounds(0, 0, 176, 83), 0, 0).build();
    }
}
