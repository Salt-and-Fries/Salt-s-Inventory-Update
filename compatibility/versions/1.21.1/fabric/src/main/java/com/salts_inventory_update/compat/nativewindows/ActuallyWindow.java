package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopChromeMetrics;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The original screens draw a separate inventory texture below a centered
 * machine. Keep only the painted inner panel, including its animated gauges. */
record ActuallyWindow(String path) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    static void install() {
        if (!DesktopEnvironment.isModLoaded(ActuallyMenus.MOD)) return;
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register(ActuallyMenus.MOD, ActuallyMenus::bind));
        for (var path : ActuallyMenus.PATHS)
            NativeWindowPolish.installTemplate(ActuallyMenus.MOD, ActuallyMenus.id(path), () -> new ActuallyWindow(path));
    }

    @Override public boolean retainPlayerSlot(DesktopNativeContext<AbstractContainerMenu, Void> context, int slot) {
        // The charger has a second column specifically for equipped items.
        return (path.equals("energizer") || path.equals("enervator")) && slot >= 38 && slot < 43;
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        // Leave room for the title and compact title controls even on the 50 px
        // shared Fluid Collector/Placer surface. Cap custom names at a native panel.
        var chrome = DesktopChromeMetrics.SALT;
        int compact = chrome.titleLeftPadding() + 6 + chrome.controlsWidth(2) - DesktopInsets.SALT.horizontal();
        int minimum = Math.min(176, context.fontWidth(context.originalTitle()) + compact);
        return NativeBatchLayouts.center(layout(path, context.model().slots.size()), minimum);
    }

    static DesktopNativeLayout layout(String path, int slots) {
        // Coordinates in the native 176-wide screen. Several bottom buttons
        // extend two pixels into the inventory seam, above its first real slot.
        var panel = switch (path) {
            case "sack" -> plate(4, 4, 172, 86)
                    .exterior("insert", new DesktopWindowBounds(-21, 8, 20, 20), -20, 24);
            case "void_sack" -> DesktopNativeLayout.builder()
                    .keep("delete", new DesktopWindowBounds(8, 13, 26, 26), 0, 5)
                    .keep("filter", new DesktopWindowBounds(94, 3, 78, 36), 32, 0)
                    .exterior("insert", new DesktopWindowBounds(-17, 16, 20, 20), -20, 28);
            case "filter" -> plate(29, 4, 147, 86);
            case "drill" -> plate(29, 4, 147, 50);
            case "energizer", "enervator" -> plate(54, 4, 139, 90);
            case "feeder" -> plate(56, 4, 120, 67);
            case "fluid_collector" -> plate(62, 4, 112, 90);
            case "xpsolidifier" -> plate(58, 4, 118, 94);
            case "laser_relay_item_whitelist" -> plate(3, 4, 173, 95);
            case "ranged_collector" -> plate(3, 4, 172, 82);
            case "miner", "phantom_placer" -> plate(31, 4, 145, 95);
            case "directional_breaker", "breaker", "dropper", "farmer" -> plate(31, 4, 145, 90);
            case "coffee_machine" -> plate(15, 4, 161, 90)
                    .exterior("water", new DesktopWindowBounds(-30, 1, 26, 93), -26, 16);
            case "furnace_double" -> plate(27, 4, 145, 90)
                    .exterior("split", new DesktopWindowBounds(0, 5, 16, 16), -16, 21);
            case "grinder" -> slots == 42 ? plate(13, 4, 145, 90)
                    .exterior("split", new DesktopWindowBounds(-10, 0, 16, 16), -16, 20) : plate(41, 4, 135, 90);
            case "bioreactor", "canola_press", "coal_generator", "fermenting_barrel", "oil_generator" ->
                    plate(41, 4, 135, 90);
            default -> throw new IllegalArgumentException("Unknown Actually Additions panel " + path);
        };
        return panel.build();
    }

    private static DesktopNativeLayout.Builder plate(int left, int top, int right, int bottom) {
        return DesktopNativeLayout.builder().keep("machine",
                new DesktopWindowBounds(left, top, right - left, bottom - top), 0, 0);
    }
}
