package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import java.util.List;

/** Both 27-slot menus use the same storage. A crate opens by position and an
 * ocular by channel name, each with its own publisher-provided opening data. */
final class AuraCrates {
    static final String MOD = "naturesaura";
    static final List<String> TYPES = List.of(MOD + ":ender_crate", MOD + ":ender_access");

    private AuraCrates() {}

    static void register() {
        DesktopEnvironment.registerIntegration(MOD, () -> {
            for (String id : TYPES) {
                var type = NativeMenuSupport.type(id);
                if (type == null) continue;
                NativeMenuSupport.bindNative(type, true);
                DesktopMenuBindings.registerStorage(type, (menu, slot) -> slot.index >= 0 && slot.index < 27);
            }
        });
    }
}
