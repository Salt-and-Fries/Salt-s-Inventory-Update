package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Physical MineColonies storage and the independently usable Architect's Cutter. */
final class ColonyMenus {
    static final String COLONY = "minecolonies", DOMUM = "domum_ornamentum";
    static final String RACK = COLONY + ":rack_inv", GRAVE = COLONY + ":grave_inv";
    static final String CUTTER = DOMUM + ":architects_cutter";
    private static final String CONTAINER = "com.minecolonies.api.inventory.container.Container";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private ColonyMenus() {}

    static void initialize() {
        if (DesktopEnvironment.isModLoaded(COLONY) || DesktopEnvironment.isModLoaded(DOMUM))
            DesktopEnvironment.onServerStarting(server -> install());
    }

    static void install() {
        CompatibilityRegistrations.register(COLONY, () -> {
            storage(RACK, "Rack");
            storage(GRAVE, "Grave");
        });
        CompatibilityRegistrations.register(DOMUM, () -> {
            var type = NativeMenuSupport.type(CUTTER);
            if (type == null || !BOUND.add(type)) return;
            NativeMenuSupport.bindNative(type, false);
            DesktopServerApi.registerWindow(type, new Owner("com.ldtteam.domumornamentum.container.ArchitectsCutterContainer"));
            // Dynamic component inputs and a recipe result are not a sortable inventory.
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        });
    }

    private static void storage(String name, String kind) {
        var type = NativeMenuSupport.type(name);
        if (type == null || !BOUND.add(type)) return;
        NativeMenuSupport.bindNative(type, true);
        DesktopServerApi.registerWindow(type, new Owner(CONTAINER + kind));
        // MineColonies appends the 36 player cells after either a single or joined rack.
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> slot.index < menu.slots.size() - 36);
    }

    // MineColonies creates client menus from the original station positions.
    // A standard MenuType.create(id, inventory) loses that buffer on both loaders.
    private record Owner(String className) implements DesktopServerWindowHandler<AbstractContainerMenu, Void> {
        @Override public boolean usesNativeOpening() { return true; }
        @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }
        @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
            return menu.getClass().getName().equals(className);
        }
    }
}
