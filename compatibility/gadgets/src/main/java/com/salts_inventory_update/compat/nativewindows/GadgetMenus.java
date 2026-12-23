package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.world.inventory.MenuType;

public final class GadgetMenus {
    static final String MINING = "mininggadgets";
    static final String BUILDING = "buildinggadgets2";
    static final String FILTER = MINING + ":filter_container";
    static final String TABLE = MINING + ":modificationtable";
    static final String MANAGER = BUILDING + ":templatemanager";

    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();

    private GadgetMenus() {}

    public static void initializeMining() { initialize(MINING); }
    public static void initializeBuilding() { initialize(BUILDING); }

    private static void initialize(String mod) {
        DesktopEnvironment.onServerStarting(server -> install(mod));
    }

    static void install(String mod) {
        CompatibilityRegistrations.register(mod, () -> bind(mod));
    }

    private static synchronized void bind(String mod) {
        var type = NativeMenuSupport.type(mod.equals(MINING) ? TABLE : MANAGER);
        if (type == null || !INSTALLED.add(type)) return;
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        if (mod.equals(MINING)) {
            MiningControls.bind(type);
            var filter = NativeMenuSupport.type(FILTER);
            if (filter != null && INSTALLED.add(filter)) MiningControls.bindFilter(filter);
        } else {
            NativeMenuSupport.bindNative(type, true);
            BuildingControls.bind(type);
        }
    }
}
