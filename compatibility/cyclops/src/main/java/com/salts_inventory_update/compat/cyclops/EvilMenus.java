package com.salts_inventory_update.compat.cyclops;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** EvilCraft can run with Cyclops Core alone. Keep optional Dynamics types outside this path. */
public final class EvilMenus {
    static final String MOD = "evilcraft";
    static final List<String> MACHINES = List.of("blood_infuser", "blood_chest", "spirit_reanimator",
            "sanguinary_environmental_accumulator", "spirit_furnace", "colossal_blood_chest");
    static final List<String> ITEMS = List.of("primed_pendant", "exalted_crafter");
    static final String BOOK = "origins_of_darkness";

    private EvilMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> bind(true));
    }

    public static void initializeInventories() {
        DesktopEnvironment.onServerStarting(server -> bind(false));
    }

    static void bind(boolean hostBook) {
        CompatibilityRegistrations.register(MOD, () -> {
            MACHINES.forEach(name -> CyclopsMenus.bind(MOD + ":" + name, false, type -> {}));
            ITEMS.forEach(name -> CyclopsMenus.bind(MOD + ":" + name, true, type -> {}));
            if (hostBook) CyclopsMenus.bind(MOD + ":" + BOOK, true, type -> {});
            else {
                // Suppress automatic hosting even when a reader exposes an inventory-shaped menu.
                var type = NativeMenuSupport.type(MOD + ":" + BOOK);
                if (type != null && DesktopServerApi.findWindowHandler(type) == null)
                    DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
                        @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) { return false; }
                    });
            }
        });
    }
}
