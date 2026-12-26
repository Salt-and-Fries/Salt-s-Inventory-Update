package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The manager consumes the card's UUID on insertion. Only AP can validate that transformation. */
public final class InventoryManagerMenus {
    private InventoryManagerMenus() {}

    public static void install(WrappedInventorySlots slots) {
        CompatibilityRegistrations.register("advancedperipherals", () -> {
            var type = NativeMenuSupport.type("advancedperipherals:memory_card_container");
            if (type == null) return;
            slots.bind(type);
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
                @Override public boolean usesNativeOpening() { return true; }
                @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }
            });
        });
    }
}
