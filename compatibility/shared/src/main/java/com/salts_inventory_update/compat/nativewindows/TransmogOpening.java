package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;

/** Identify the server-owned preview for the paired client menu reconstruction. */
final class TransmogOpening {
    static final String MENU = "com.hidoni.transmog.inventory.TransmogMenu";
    static final int OUTPUT = 3;
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private TransmogOpening() {}

    static void initialize() {
        // NeoForge defers menu entries until after mod construction.
        DesktopEnvironment.onServerStarting(server -> register());
    }

    static void bind(MenuType<?> type) {
        if (!BOUND.add(type)) return;
        // Writing to the result slot rebuilds the preview. Only native quickMoveStack
        // can consume the base item and charge via onTake before resynchronizing it.
        DesktopMenuBindings.register(type, menu -> menu.slots.size(), true, null, null,
            new DesktopMenuBindings.GesturePolicy() {
                @Override public boolean useNativeQuickMove(AbstractContainerMenu menu) { return true; }
                @Override public boolean allowsTargetedQuickMoveSource(AbstractContainerMenu menu, Slot slot) {
                    return slot.index != OUTPUT;
                }
            });
    }

    private static synchronized void register() {
        var type = NativeMenuSupport.type("transmog:transmog");
        if (type == null) return;
        bind(type);
        if (DesktopServerApi.findOpeningDataWriter(type) != null) return;
        DesktopServerApi.registerOpeningData(type, (player, menu, buffer) -> {
            boolean preview = menu.getClass().getName().equals(MENU) && menu.slots.size() > OUTPUT
                && menu.getSlot(OUTPUT).container instanceof ResultContainer;
            buffer.writeByte(preview ? OUTPUT : -1);
        });
    }
}
