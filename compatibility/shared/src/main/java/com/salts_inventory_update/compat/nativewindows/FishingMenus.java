package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** The bin is also published on its own. A tackle box may be held, placed or aboard a boat. */
final class FishingMenus implements DesktopServerWindowHandler<AbstractContainerMenu, Void> {
    static final String STAR = "starcatcher";
    static final String BOX = STAR + ":tackle_box.png";
    static final String SELLING = "selling_bin";
    static final String BIN = SELLING + ":selling_bin_menu";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    private static final FishingMenus HANDLER = new FishingMenus();

    private FishingMenus() {}

    static void initialize() {
        if (DesktopEnvironment.isModLoaded(SELLING) || DesktopEnvironment.isModLoaded(STAR))
            DesktopEnvironment.onServerStarting(server -> bind());
    }

    static void bind() {
        bind(STAR, BOX, false);
        bind(SELLING, BIN, true);
    }

    private static void bind(String mod, String id, boolean readsPosition) {
        if (!DesktopEnvironment.isModLoaded(mod)) return;
        CompatibilityRegistrations.register(mod, () -> {
            var type = NativeMenuSupport.type(id);
            if (type == null || !BOUND.add(type)) return;
            NativeMenuSupport.bindNative(type, readsPosition);
            // Fourteen equipment cells follow the rod, attachments and
            // infinite fish stack. The selling bin has no general storage.
            if (id.equals(BOX)) DesktopMenuBindings.registerStorage(type, (menu, slot) ->
                    slot.index >= 5 && slot.index < 19);
            else DesktopMenuBindings.registerManualStorage(type);
            DesktopServerApi.registerWindow(type, HANDLER);
        });
    }

    @Override public boolean usesNativeOpening() { return true; }
    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }
}
