package com.salts_inventory_update.client;

import net.minecraft.network.chat.Component;

enum WindowControl {
    SORT_WINDOWS("tooltip.salts_inventory_update.window_control.sort_windows"),
    SORT_INVENTORY("tooltip.salts_inventory_update.window_control.sort_inventory"),
    FOCUS("tooltip.salts_inventory_update.window_control.focus"),
    PIN("tooltip.salts_inventory_update.window_control.pin"),
    CLOSE("tooltip.salts_inventory_update.window_control.close"),
    ELLIPSIS("tooltip.salts_inventory_update.window_control.more"),
    LOCK("tooltip.salts_inventory_update.window_control.lock"),
    LINK("tooltip.salts_inventory_update.window_control.link");

    private final String tooltipKey;

    WindowControl(String tooltipKey) {
        this.tooltipKey = tooltipKey;
    }

    Component tooltip() {
        return Component.translatable(this.tooltipKey);
    }
}
