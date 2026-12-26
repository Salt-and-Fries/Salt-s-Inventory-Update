package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.world.inventory.MenuType;

/** Both devices reconstruct from an opening position and own their quick transfers. */
public enum EquipmentMenus {
    TACKLE("aquaculture", "tackle_box"),
    CHARGER("charginggadgets", "charging_station_container");

    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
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

    // Legacy SlotItemHandler uses one placeholder container for both the
    // rod's accessories and the box. Register the actual handlers at common setup.
    public static void install(WrappedInventorySlots slots) {
        for (var device : values()) {
            if (DesktopEnvironment.isModLoaded(device.mod)) device.bind(slots);
        }
    }

    void bind() { bind(null); }

    private void bind(WrappedInventorySlots slots) {
        CompatibilityRegistrations.register(mod, () -> {
            var type = NativeMenuSupport.type(menu);
            if (type == null || !BOUND.add(type)) return;
            if (slots == null) NativeMenuSupport.bindNative(type, true);
            else slots.bind(type);
            if (this == TACKLE) DesktopMenuBindings.registerStorage(type,
                    (box, slot) -> slot.index >= 5 && slot.index < 21);
        });
    }
}
