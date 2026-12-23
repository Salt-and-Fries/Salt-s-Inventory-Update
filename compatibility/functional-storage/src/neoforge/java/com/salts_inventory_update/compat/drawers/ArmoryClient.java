package com.salts_inventory_update.compat.drawers;

import com.buuz135.functionalstorage.client.gui.ArmoryCabinetScreen;
import com.buuz135.functionalstorage.inventory.ArmoryCabinetMenu;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativePayload;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Set;

public final class ArmoryClient implements DesktopNativeTemplate<ArmoryCabinetMenu, Void> {
    private static final DesktopNativeLayout LAYOUT = DrawerLayout.armory();

    private ArmoryClient() {}

    static void install() {
        var type = NativeMenuSupport.type(ArmoryActions.MENU);
        if (type != null) DesktopClientApi.registerNativeMatcher(DrawerVersion.ARMORY, 95, Set.of(type),
                lookup -> lookup.menu() instanceof ArmoryCabinetMenu, lookup -> new ArmoryClient());
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<ArmoryCabinetMenu, Void> context) {
        return LAYOUT;
    }

    public static boolean query(ArmoryCabinetScreen screen, String value) {
        return DesktopClientApi.routeNativePayload(screen, DrawerVersion.FILTER,
                value.getBytes(StandardCharsets.UTF_8)) != DesktopNativePayload.UNHOSTED;
    }

    public static boolean scroll(ArmoryCabinetScreen screen) {
        var data = ByteBuffer.allocate(Integer.BYTES).putInt(screen.getMenu().getScrollRow()).array();
        return DesktopClientApi.routeNativePayload(screen, DrawerVersion.SCROLL, data) != DesktopNativePayload.UNHOSTED;
    }
}
