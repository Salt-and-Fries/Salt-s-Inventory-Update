package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

/** Keep the publisher's machine face, including its active upgrades, without the attached inventory. */
final class ProductiveWindow {
    private ProductiveWindow() {}

    static void install() {
        ProductiveMenus.MENUS.forEach((mod, machines) -> {
            for (String name : machines)
                NativeWindowPolish.install(mod, mod + ":" + name, view -> layout(name, view));
        });
    }

    static DesktopNativeLayout layout(String name, DesktopNativeView view) {
        return switch (name) {
            case "gene_indexer", "feeding_trough", "feeder" -> NativeWindowPolish.slots(view);
            case "cryo_stasis" -> DesktopNativeLayout.builder()
                    .keep("catalogue", new DesktopWindowBounds(4, 17, 97, 142), 0, 0)
                    .keep("cages", new DesktopWindowBounds(107, 17, 18, 54), 103, 0).build();
            default -> machine(view);
        };
    }

    private static DesktopNativeLayout machine(DesktopNativeView view) {
        // An expanded or simulated hive includes four upgrade slots. Its plain
        // variant uses the same menu class and a narrower texture. Use the
        // actual rail, not the nominal width or the mod's default config.
        var upgrades = DesktopNativeView.union(view.slots().stream()
                .filter(slot -> !slot.player() && slot.active() && slot.bounds().x() >= 177)
                .map(DesktopNativeView.Slot::bounds).toList());
        var layout = DesktopNativeLayout.builder();
        // Gauges and animation sprites span the native face even when there
        // are no ingredients in the central area (generator, foundry, etc.).
        var face = new DesktopWindowBounds(7, 16, 162, 55);
        if (upgrades.isEmpty()) return layout.keep("machine", face, 0, 0).build();
        return layout.keep("machine", face, 0, 9)
                .keep("upgrades", upgrades.get(), 170, 0).build();
    }
}
