package com.salts_inventory_update.compat.titanium;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

final class SushiLayout {
    private SushiLayout() {}

    static DesktopNativeLayout compose(SushiDevice machine) {
        return switch (machine) {
            case COOLER -> panel(43, 19, 90, 72);
            case COOKER -> panel(16, 24, 140, 64);
            case BARREL -> panel(26, 43, 126, 26);
            // Food choices extend down the left side of the original
            // inventory. Keep their own strip beside the bamboo mat.
            case ROLLER -> DesktopNativeLayout.builder()
                    .keep("food", new DesktopWindowBounds(-22, 8, 22, 122), 0, 0)
                    .keep("roller", new DesktopWindowBounds(5, 15, 166, 82), 24, 20).build();
        };
    }

    private static DesktopNativeLayout panel(int x, int y, int w, int h) {
        return DesktopNativeLayout.builder().keep("machine", new DesktopWindowBounds(x, y, w, h), 0, 0).build();
    }
}
