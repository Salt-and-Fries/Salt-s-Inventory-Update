package com.salts_inventory_update.compat.drawers;

import com.buuz135.functionalstorage.inventory.ArmoryCabinetMenu;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class ArmoryActions {
    static final String MENU = "functionalstorage:armory_cabinet";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private ArmoryActions() {}

    static void install() {
        var type = NativeMenuSupport.type(MENU);
        if (type == null || !BOUND.add(type)) return;
        // These 32 cells change their backing indices with every filter or scroll.
        NativeMenuSupport.bindNative(type, false);
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        DesktopServerPayloadHandler.LatestValue<AbstractContainerMenu> query = context -> {
            byte[] data = context.data();
            if (!(context.menu() instanceof ArmoryCabinetMenu menu) || data.length > 150) {
                context.reject("Invalid Armory Cabinet search");
                return;
            }
            String value = new String(data, StandardCharsets.UTF_8);
            if (value.length() > 50) {
                context.reject("Armory Cabinet search exceeds 50 characters");
                return;
            }
            // Same operation as the final native search, including resetting the row.
            menu.setQuery(value);
            context.broadcastChanges();
        };
        DesktopServerPayloadHandler.LatestValue<AbstractContainerMenu> scroll = context -> {
            byte[] data = context.data();
            if (!(context.menu() instanceof ArmoryCabinetMenu menu) || data.length != Integer.BYTES) {
                context.reject("Invalid Armory Cabinet scroll");
                return;
            }
            // The native setter clamps against the server's current filtered list.
            menu.setScrollRow(ByteBuffer.wrap(data).getInt());
            context.broadcastChanges();
        };
        DesktopServerApi.registerNativePayload(type, DrawerVersion.FILTER, query);
        DesktopServerApi.registerNativePayload(type, DrawerVersion.SCROLL, scroll);
    }
}
