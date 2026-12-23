package com.salts_inventory_update.compat.cyclops;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;

public final class EvilClient {
    private EvilClient() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> EvilMenus.bind());
        EvilMenus.MACHINES.forEach(name -> install(name, "machine"));
        EvilMenus.ITEMS.forEach(name -> install(name, "editor"));
    }

    private static void install(String name, String region) {
        NativeWindowPolish.installTemplate(EvilMenus.MOD, EvilMenus.MOD + ":" + name,
                () -> new CyclopsWindow(view -> layout(name, region)));
    }

    private static DesktopNativeLayout layout(String name, String region) {
        var plan = DesktopNativeLayout.builder();
        // The two chests paint armor sockets in different positions beside the
        // player grid. Leave those ownership surfaces to the desktop.
        var plate = switch (name) {
            case "origins_of_darkness" -> new DesktopWindowBounds(0, 0, 283, 180);
            case "primed_pendant" -> new DesktopWindowBounds(25, 16, 126, 58);
            case "exalted_crafter" -> new DesktopWindowBounds(4, 16, 168, 122);
            case "blood_chest" -> new DesktopWindowBounds(24, 13, 168, 67);
            case "colossal_blood_chest" -> new DesktopWindowBounds(4, 12, 228, 92);
            default -> new DesktopWindowBounds(4, 13, 168, 68);
        };
        plan.keep(region, plate, 0, 0);
        if (region.equals("machine") && !name.equals("blood_chest"))
            plan.exterior("upgrades", new DesktopWindowBounds(-28, 0, 28, 82), -28, 17);
        return plan.build();
    }
}
