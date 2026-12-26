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
        // The 5x5 table's narrow buttons reach into the left bevel. Keep
        // their exact hit boxes without bringing back the white border
        // between buttons or below the column.
        var column = view.widgets().stream().filter(w -> w.visible() && w.bounds().x() < 7
                && w.type().startsWith("net.blay09.mods.craftingtweaks.")).toList();
        int left = column.stream().mapToInt(w -> w.bounds().x()).min().orElse(7);
        int body = column.stream().mapToInt(w -> w.bounds().x() + w.bounds().width()).max().orElse(7);
        for (var widget : column) {
            var bounds = widget.bounds();
            builder.keep(widget.id(), bounds, bounds.x() - left, bounds.y() - 17);
        }
        return builder.keep("machine", new DesktopWindowBounds(body, 17, width - body - 7, bottom - 17),
                body - left, 0).build();
    }
}
