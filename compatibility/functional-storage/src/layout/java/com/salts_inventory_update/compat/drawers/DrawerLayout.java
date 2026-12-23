package com.salts_inventory_update.compat.drawers;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

/** Titanium's large painted front, live labels and actual upgrade wells. */
final class DrawerLayout {
    private DrawerLayout() {}

    static DesktopNativeLayout drawer() {
        return DesktopNativeLayout.builder()
                .keep("drawer", new DesktopWindowBounds(9, 16, 158, 71), 0, 0).build();
    }

    static DesktopNativeLayout ender(boolean preview, boolean priority) {
        // Ender drawers have only the utility bank. New releases omit the
        // previous front preview and older ones don't yet have priority.
        var layout = DesktopNativeLayout.builder();
        if (preview) layout.keep("front", new DesktopWindowBounds(64, 16, 48, 48), 0, priority ? 6 : 0);
        if (priority) layout.keep("priority", new DesktopWindowBounds(113, 19, 54, 28), preview ? 52 : 62, 0);
        return layout.keep("utility", new DesktopWindowBounds(113, 58, 54, 29),
                preview ? 52 : 0, preview ? priority ? 32 : 9 : 0).build();
    }

    static DesktopNativeLayout controller(boolean priority) {
        var layout = DesktopNativeLayout.builder().keep("upgrades", new DesktopWindowBounds(9, 58, 72, 29), 0, 0);
        if (priority) layout.keep("priority", new DesktopWindowBounds(113, 19, 54, 28), 80, 1);
        return layout.build();
    }

    static DesktopNativeLayout armory() {
        return DesktopNativeLayout.builder()
                .keep("filter", new DesktopWindowBounds(96, 4, 72, 12), 45, 0)
                .keep("cabinet", new DesktopWindowBounds(7, 18, 163, 72), 0, 14).build();
    }
}
