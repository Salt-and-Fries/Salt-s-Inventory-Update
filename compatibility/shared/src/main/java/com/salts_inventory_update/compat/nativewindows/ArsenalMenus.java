package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class ArsenalMenus {
    static final String MOD = "hephaestus_tools";
    static final String CLASSIC = MOD + ":arsenal_table";
    static final String STORAGE = MOD + ":forge_storage";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private ArsenalMenus() {}

    static void initialize() {
        if (DesktopEnvironment.isModLoaded(MOD)) DesktopEnvironment.onServerStarting(server -> install());
    }

    static void install() {
        CompatibilityRegistrations.register(MOD, () -> {
            bind(CLASSIC);
            bind(STORAGE);
        });
    }

    private static void bind(String name) {
        var type = NativeMenuSupport.type(name);
        if (type == null || !BOUND.add(type)) return;
        // Both readers need the main half's position. The storage menu compacts
        // its own cells after a move and only activates the next free input.
        NativeMenuSupport.bindNative(type, true);
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
            @Override public boolean usesNativeOpening() { return true; }
            @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }
        });
    }
}
