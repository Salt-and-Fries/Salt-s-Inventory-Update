package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.world.inventory.MenuType;

/** Both publishers use identical input_output.png artwork. The menus, slots
 * and optional dependencies remain independent. */
public final class PiglinBarterer {
    private static final String MOD = "easy_piglins";
    private static final String MENU = MOD + ":barterer";
    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();
    private PiglinBarterer() {}

    private static synchronized void install() {
        var type = NativeMenuSupport.type(MENU);
        if (type == null || !INSTALLED.add(type)) return;
        NativeMenuSupport.bindNative(type, false);
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
    }

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> CompatibilityRegistrations.register(MOD, PiglinBarterer::install));
    }

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register(MOD, PiglinBarterer::install));
        NativeWindowPolish.install(MOD, MENU, view -> inputOutput());
    }

    static DesktopNativeLayout inputOutput() {
        return DesktopNativeLayout.builder().keep("machine", new DesktopWindowBounds(7, 7, 162, 61), 0, 0).build();
    }
}
