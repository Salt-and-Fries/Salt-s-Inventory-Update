package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.CompatibilityRegistrations;

public final class ExtendedCraftingWindows {
    private ExtendedCraftingWindows() {}

    public static void initializeClient() {
        String mod = ExtendedCraftingMenus.MOD;
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register(
                mod, ExtendedCraftingMenus::install));
        for (String name : ExtendedCraftingMenus.MACHINES)
            NativeWindowPolish.install(mod, mod + ":" + name, view -> layout(name, view));
    }

    static DesktopNativeLayout layout(String name, DesktopNativeView view) {
        if (name.equals("flux_alternator")) {
            // Center the gauge in SIU's minimum 54px frame, including its 8px edges.
            return DesktopNativeLayout.builder().canvas(38, 78)
                    .keep("energy", new DesktopWindowBounds(7, 17, 14, 78), 12, 0).build();
        }
        // All four grid sizes end 13 pixels above the first player cell.
        // Preserve the original spacing between inputs, results, charge and progress.
        int width = view.imageBounds().width();
        int bottom = view.imageBounds().height() - 99;
        var builder = DesktopNativeLayout.builder().scrollable(true);
        if (name.contains("auto_")) {
            // Three memory buttons live alongside the publisher's caption.
            return builder.keep("machine", new DesktopWindowBounds(7, 7, width - 14, bottom - 7), 0, 0)
                    .hide(new DesktopWindowBounds(7, 7, width - 52, 10)).build();
        }
        return builder.keep("machine", new DesktopWindowBounds(7, 17, width - 14, bottom - 17), 0, 0).build();
    }
}
