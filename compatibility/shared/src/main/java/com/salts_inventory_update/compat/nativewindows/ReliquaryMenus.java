package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.world.inventory.MenuType;

final class ReliquaryMenus {
    static final String MOD = "reliquary";
    // The upstream menu id really is mob_char_belt. The held item has a different id.
    static final String BELT = MOD + ":mob_char_belt";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private ReliquaryMenus() {}

    static String tome(boolean legacy) {
        return MOD + (legacy ? ":alkahest_tome" : ":alkahestry_tome");
    }

    static void initialize(boolean legacy) {
        if (DesktopEnvironment.isModLoaded(MOD))
            DesktopEnvironment.onServerStarting(server -> register(legacy));
    }

    static void register(boolean legacy) {
        DesktopEnvironment.registerIntegration(MOD, () -> {
            bind(BELT, true);
            bind(tome(legacy), false);
        });
    }

    private static void bind(String id, boolean openingData) {
        var type = NativeMenuSupport.type(id);
        if (type == null || !BOUND.add(type)) return;
        // The belt's hand and capacity arrive in the original opening buffer.
        // Its backing stack is a live menu field, so ordinary item ownership applies.
        NativeMenuSupport.bindNative(type, openingData);
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
    }
}
