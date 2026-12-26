package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.world.inventory.MenuType;

/** Each publisher menu reconstructs its own block entity from the opening position. */
public enum AgritechMenus {
    BASIC("planter_block"),
    ADVANCED("advanced_planter_block"),
    COMPOSTER("composter"),
    BURNER("burner"),
    CAPACITOR("capacitor"),
    SILO("silo"),
    SPREADER("fertilizer_spreader");

    static final String MOD = "agritechevolved";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    final String id;

    AgritechMenus(String path) {
        id = MOD + ":" + path + "_menu";
    }

    static void initialize() {
        if (DesktopEnvironment.isModLoaded(MOD)) DesktopEnvironment.onServerStarting(server -> bind());
    }

    static void bind() {
        install(null);
    }

    /** On older loaders each device exposes a SlotItemHandler backed by a shared dummy container. */
    public static void install(WrappedInventorySlots slots) {
        if (!DesktopEnvironment.isModLoaded(MOD)) return;
        CompatibilityRegistrations.register(MOD, () -> {
            for (var machine : values()) {
                var type = NativeMenuSupport.type(machine.id);
                if (type == null || !BOUND.add(type)) continue;
                if (slots == null) NativeMenuSupport.bindNative(type, true);
                else slots.bind(type);
            }
        });
    }
}
