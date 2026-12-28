package com.salts_inventory_update.compat.nativewindows;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopMouseFocus;
import net.minecraft.core.registries.BuiltInRegistries;

/** Allow Gateways to display rule changes instead of recapturing the camera on Alt. */
public final class GatePearlFocus {
    private GatePearlFocus() {}

    public static void initializeClient() {
        DesktopMouseFocus.register((key, mouse, stack) -> {
            if (mouse || key != InputConstants.KEY_LALT && key != InputConstants.KEY_RALT) return false;
            var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            return id.getNamespace().equals("gateways") && id.getPath().equals("gate_pearl");
        });
    }
}
