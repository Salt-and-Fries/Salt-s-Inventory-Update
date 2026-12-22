package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Register independently. Only a successfully installed launcher reserves space for later controls. */
final class CharacterLaunchers {
    private WaystoneBindings waystones;

    void waystones(Class<?> graphics, boolean balmEvent, Consumer<WaystoneBindings> register) {
        if (!DesktopEnvironment.isModLoaded("waystones")) return;
        CompatibilityRegistrations.register("waystones", () -> {
            var bindings = WaystoneBindings.bind(graphics, balmEvent);
            register.accept(bindings);
            waystones = bindings;
        });
    }

    void muffler(boolean legacy, BiConsumer<MufflerBindings, WaystoneBindings> register) {
        if (!DesktopEnvironment.isModLoaded("extremesoundmuffler")) return;
        CompatibilityRegistrations.register("extremesoundmuffler", () ->
            register.accept(MufflerBindings.bind(legacy), waystones));
    }
}
