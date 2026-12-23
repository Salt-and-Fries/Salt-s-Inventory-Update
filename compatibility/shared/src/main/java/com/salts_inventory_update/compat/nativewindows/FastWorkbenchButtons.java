package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopRecipeBookButtons;
import java.lang.invoke.MethodHandles;

/** FastWorkbench hides standard vanilla widgets at screen init. SIU draws its own three toggles. */
final class FastWorkbenchButtons {
    private FastWorkbenchButtons() {}

    static void initialize() {
        try {
            var type = Class.forName("dev.shadowsoffire.fastbench.FastBench");
            var setting = MethodHandles.publicLookup().findStaticVarHandle(type, "removeBookButton", boolean.class);
            DesktopRecipeBookButtons.suppressWhile(() -> (boolean) setting.get());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve FastWorkbench recipe book preference", failure);
        }
    }
}
