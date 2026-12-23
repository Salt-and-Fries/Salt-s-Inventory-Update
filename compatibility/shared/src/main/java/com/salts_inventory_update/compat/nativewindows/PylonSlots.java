package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.compat.CompatibilityRegistrations;
import java.util.List;

/** In Pylons 4.x and 5.x both machine and player slots use loader wrappers. */
public final class PylonSlots {
    private PylonSlots() {}

    static final String MOD = "pylons";
    static final List<String> MENUS = List.of("pylons:harvester_pylon", "pylons:infusion_pylon",
            "pylons:interdiction_pylon", "pylons:expulsion_pylon", "pylons:protection_pylon");

    public static void bind(WrappedInventorySlots slots) {
        CompatibilityRegistrations.register(MOD, () -> {
            for (var id : MENUS) {
                var type = NativeMenuSupport.type(id);
                if (type != null) slots.bind(type);
            }
        });
    }

}
