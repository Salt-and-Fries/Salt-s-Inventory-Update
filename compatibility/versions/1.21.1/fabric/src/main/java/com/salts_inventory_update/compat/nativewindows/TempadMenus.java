package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class TempadMenus implements DesktopServerWindowHandler<AbstractContainerMenu, Void> {
    static final String MOD = "tempad";
    static final String WALLET = MOD + ":wallet";
    static final String METRONOME = MOD + ":metronome";
    private static final TempadMenus HANDLER = new TempadMenus();
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private TempadMenus() {}

    static void initialize() {
        if (DesktopEnvironment.isModLoaded(MOD))
            DesktopEnvironment.onServerStarting(server -> bind());
    }

    static void bind() {
        CompatibilityRegistrations.register(MOD, () -> {
            bind(WALLET, false);
            bind(METRONOME, true);
        });
    }

    private static void bind(String id, boolean openingData) {
        var type = NativeMenuSupport.type(id);
        if (type == null || !BOUND.add(type)) return;
        NativeMenuSupport.bindNative(type, openingData);
        // Only the two rows of programmed cards are storage. Neither bank of
        // the metronome can be sorted across the charge/discharge boundary.
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> WALLET.equals(id) && slot.index < 18);
        DesktopServerApi.registerWindow(type, HANDLER);
    }

    @Override public boolean usesNativeOpening() { return true; }
    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }
}
