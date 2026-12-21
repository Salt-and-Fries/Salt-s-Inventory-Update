package com.salts_inventory_update.compat.emi;

import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge;

/** Both loader plugins and conditional startup must publish and refresh the same provider. */
public final class EmiRecipeBrowserBootstrap {
    private static final RuntimeEmiRecipeBrowserAccess ACCESS = new RuntimeEmiRecipeBrowserAccess();

    private EmiRecipeBrowserBootstrap() { }

    public static void initialize() {
        RecipeBrowserBridge.install(ACCESS);
    }

    static void reload() {
        ACCESS.invalidateCaches();
        initialize();
    }
}
