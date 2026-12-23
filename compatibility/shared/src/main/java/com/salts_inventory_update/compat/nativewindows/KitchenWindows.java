package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

/** Cut at the native slot wells. Keep oven artwork and the original utensil rail. */
public final class KitchenWindows {
    private KitchenWindows() {}

    public static void initializeClient() {
        for (var appliance : KitchenAppliances.values()) {
            NativeWindowPolish.install(KitchenAppliances.MOD, appliance.menu, view -> compose(appliance, view));
        }
    }

    static DesktopNativeLayout compose(KitchenAppliances appliance, DesktopNativeView view) {
        var layout = DesktopNativeLayout.builder();
        if (appliance == KitchenAppliances.OVEN) {
            // The power upgrade shifts the food, fuel and processing cells five pixels left
            // and adds the energy meter at x=173. Keep both sets inside the same crop.
            layout.keep("oven", new DesktopWindowBounds(50, 18, 141, 76), 0, 0);
            layout.exterior("utensils", new DesktopWindowBounds(0, 10, 25, 87), -25, DesktopInsets.SALT.top() - 8);
        } else {
            // Derive the grid from the actual menu. Counter capacity is configurable and
            // a second fridge above or below combines both 27-cell inventories.
            var grid = DesktopNativeView.union(view.slots().stream().filter(slot -> !slot.player())
                    .map(DesktopNativeView.Slot::bounds).toList()).orElseThrow();
            int width = Math.max(144, grid.width());
            layout.canvas(width, grid.height()).keep("storage", grid, (width - grid.width()) / 2, 0);
        }
        return layout.build();
    }
}
