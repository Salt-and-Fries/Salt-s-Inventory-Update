package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import java.util.List;

/** Ice and Fire CE shares these menu IDs across elemental and wood variants. */
final class MythMenus {
    static final String MOD = "iceandfire";
    static final List<String> MENUS = List.of("dragon_forge", "iaf_lectern", "podium", "dragon", "hippocampus", "hippogryph");

    private MythMenus() {}

    static void initialize(boolean legacy) {
        if (DesktopEnvironment.isModLoaded(MOD)) DesktopEnvironment.onServerStarting(server -> bind(legacy));
    }

    static void bind(boolean legacy) {
        CompatibilityRegistrations.register(MOD, () -> {
            // 1.20.1 uses a property delegate. Newer forges read the
            // dragon type key from opening data before they can render.
            // Mounts follow the same split, passing their entity ID at
            // open on 1.21.1+ and synchronizing it through data on 1.20.1.
            for (String id : MENUS)
                NativeMenuSupport.bindNative(NativeMenuSupport.type(MOD + ":" + id),
                        !legacy && !id.equals("iaf_lectern") && !id.equals("podium"));
        });
    }
}
