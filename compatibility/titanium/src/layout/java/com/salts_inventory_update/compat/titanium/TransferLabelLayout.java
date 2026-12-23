package com.salts_inventory_update.compat.titanium;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

/** Both flow directions share five columns of sample cells, two controls
 * on the left, and the original amount and speed upgrades on the right. */
final class TransferLabelLayout {
    static final DesktopNativeLayout EDITOR = DesktopNativeLayout.builder()
            .keep("label", new DesktopWindowBounds(5, 16, 166, 80), 0, 0)
            .build();

    private TransferLabelLayout() {}
}
