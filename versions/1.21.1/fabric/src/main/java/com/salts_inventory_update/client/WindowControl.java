package com.salts_inventory_update.client;

import net.minecraft.network.chat.Component;

/** Actions on the header and its More menu. Columns index 11px cells in window_controls_management.png. */
enum WindowControl {
    SORT_WINDOWS(10), SORT_INVENTORY(1), FOCUS(0), PIN(6), CLOSE(2), ELLIPSIS(3, "more"),
    LOCK(4), LINK(9), MAXIMIZE(12), FAVORITE(3), RESET(13);

    final int column;
    private final String tooltipKey;

    WindowControl(int column) {
        this(column, null);
    }

    WindowControl(int column, String key) {
        this.column = column;
        this.tooltipKey = "tooltip.salts_inventory_update.window_control." +
            (key == null ? name().toLowerCase(java.util.Locale.ROOT) : key);
    }

    Component tooltip() { return Component.translatable(tooltipKey); }
}
