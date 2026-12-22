package com.salts_inventory_update.compat.enderio;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** The 6.x line synchronizes machine settings on the block entity without EnderCore's slot packets. */
public final class ForgeMachines {
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    private static final List<String> STATIONS = List.of(
            "alloy_smelter", "primitive_alloy_smelter", "sag_mill", "stirling_generator", "wired_charger",
            "fluid_tank", "painting_machine", "slice_n_splice", "soul_binder", "soul_engine", "crafter",
            "powered_spawner", "enchanter", "impulse_hopper", "vacuum_chest", "xp_vacuum", "capacitor_bank",
            "drain", "aversion_obelisk", "xp_obelisk", "travel_anchor");

    private ForgeMachines() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server ->
                CompatibilityRegistrations.register("enderio", ForgeMachines::bind));
    }

    static Set<MenuType<?>> bind() {
        Set<MenuType<?>> types = new HashSet<>();
        for (String path : STATIONS) {
            var type = NativeMenuSupport.type("enderio:" + path);
            if (type == null) continue;
            types.add(type);
            if (!BOUND.add(type)) continue;
            NativeMenuSupport.bindNative(type, true);
            DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
                @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) {
                    return true;
                }
            });
        }
        return types;
    }
}
