package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Held and placed endpoints open the same storage. Keep the publisher's
 * opening bytes for the locked player slot or frequency and size. */
enum EnderMenus implements DesktopServerWindowHandler<AbstractContainerMenu, Void> {
    KEY("enderthing", "key"),
    FREQUENCY("enderstorage", "ender_item_storage");

    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    final String mod, id;

    EnderMenus(String mod, String path) {
        this.mod = mod;
        this.id = mod + ":" + path;
    }

    static void initialize() {
        for (var endpoint : values()) {
            if (DesktopEnvironment.isModLoaded(endpoint.mod))
                DesktopEnvironment.onServerStarting(server -> endpoint.bind());
        }
    }

    void bind() {
        CompatibilityRegistrations.register(mod, () -> {
            var type = NativeMenuSupport.type(id);
            if (type == null || !BOUND.add(type)) return;
            NativeMenuSupport.bindNative(type, true);
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> slot.index < menu.slots.size() - 36);
            DesktopServerApi.registerWindow(type, this);
        });
    }

    @Override public boolean usesNativeOpening() { return true; }
    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }
}
