package com.salts_inventory_update.compat.apotheosis;

import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

/** Original working rectangles and attachment positions, independent of game state. */
final class ApothLayout {
    static final DesktopInsets INSETS = new DesktopInsets(7, 26, 7, 7);

    private ApothLayout() {}

    static DesktopNativeLayout layout(ApothMenus route, int titleWidth, boolean info) {
        int content = route.bodyHeight > 0 ? 176 : route.table() ? 164 : 162;
        int width = Math.max(content, titleWidth + 47 - INSETS.horizontal());
        int offset = (width - content) / 2;
        var layout = DesktopNativeLayout.builder().canvas(width, route.bodyHeight > 0 ? route.bodyHeight :
            route.table() ? 93 : 60).scrollable(false);
        if (route.bodyHeight > 0) {
            layout.keep("workstation", new DesktopWindowBounds(0, 0, 176, route.bodyHeight), offset, 0);
            if (route == ApothMenus.GEM_CASE)
                layout.exterior("upgrade-materials", new DesktopWindowBounds(-65, 16, 65, 93), -65, INSETS.top() + 16);
        } else if (route.table()) {
            layout.keep("enchanting", new DesktopWindowBounds(7, 13, 163, 89), offset, 1);
            if (info) layout.exterior("information", new DesktopWindowBounds(145, -15, 27, 15),
                width + INSETS.horizontal() - 33, -15);
        } else {
            layout.keep("fletching", new DesktopWindowBounds(5, 14, 144, 58), offset + 9, 1);
        }
        return layout.build();
    }
}
