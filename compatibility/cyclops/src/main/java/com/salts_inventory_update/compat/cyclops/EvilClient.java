package com.salts_inventory_update.compat.cyclops;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;

public final class EvilClient {
    private EvilClient() {}

    public static void initializeClient() {
        installInventories(true, () -> new CyclopsWindow(view -> layout("blood_chest", "machine")));
        install(EvilMenus.BOOK, "editor");
    }

    static void installInventories(boolean hostBook, java.util.function.Supplier<CyclopsWindow> chest) {
        DesktopClientApi.onClientStarted(client -> EvilMenus.bind(hostBook));
        EvilMenus.MACHINES.forEach(name -> {
            if (name.equals("blood_chest"))
                NativeWindowPolish.installTemplate(EvilMenus.MOD, EvilMenus.MOD + ":" + name, chest::get);
            else install(name, "machine");
        });
        EvilMenus.ITEMS.forEach(name -> install(name, "editor"));
    }

    private static void install(String name, String region) {
        NativeWindowPolish.installTemplate(EvilMenus.MOD, EvilMenus.MOD + ":" + name,
                () -> new CyclopsWindow(view -> layout(name, region)));
    }

    static DesktopNativeLayout layout(String name, String region) {
        var plan = DesktopNativeLayout.builder();
        // The two chests paint armor sockets in different positions beside the
        // player grid. Leave those ownership surfaces to the desktop.
        var plate = switch (name) {
            case "origins_of_darkness" -> new DesktopWindowBounds(0, 0, 283, 180);
            case "primed_pendant" -> new DesktopWindowBounds(25, 16, 124, 58);
            case "exalted_crafter" -> new DesktopWindowBounds(4, 16, 168, 122);
            case "blood_chest" -> new DesktopWindowBounds(24, 13, 168, 67);
            // ContainerScreenExtended shifts both slots and drawing by
            // offsetX during init. These five plates start after the rail.
            case "colossal_blood_chest" -> new DesktopWindowBounds(32, 12, 228, 92);
            default -> new DesktopWindowBounds(32, 13, 168, 68);
        };
        plan.keep(region, plate, 0, 0);
        if (region.equals("machine") && !name.equals("blood_chest"))
            plan.exterior("upgrades", new DesktopWindowBounds(0, 0, 28, 82), -28, 12);
        if (name.equals("exalted_crafter")) {
            plan.hide(new DesktopWindowBounds(4, 16, 21, 66))
                    .hide(new DesktopWindowBounds(148, 16, 24, 66));
        }
        return plan.build();
    }
}
