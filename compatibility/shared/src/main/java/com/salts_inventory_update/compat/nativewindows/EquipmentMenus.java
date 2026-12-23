package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;

/** Both devices reconstruct from an opening position and own their quick transfers. */
enum EquipmentMenus {
    TACKLE("aquaculture", "tackle_box"),
    CHARGER("charginggadgets", "charging_station_container");

    final String mod;
    final String menu;

    EquipmentMenus(String mod, String path) {
        this.mod = mod;
        this.menu = mod + ":" + path;
    }

    static void initialize() {
        for (var device : values()) {
            if (DesktopEnvironment.isModLoaded(device.mod))
                DesktopEnvironment.onServerStarting(server -> device.bind());
        }
    }

    void bind() {
        CompatibilityRegistrations.register(mod, () -> NativeMenuSupport.bindNative(NativeMenuSupport.type(menu), true));
    }
}
