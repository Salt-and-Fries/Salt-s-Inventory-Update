package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.CompatibilityRegistrations;

/** Keep the original machine surface, including state readouts on the title line. */
public final class QuarryWindows {
    private QuarryWindows() {}

    public static void initializeClient() {
        String mod = QuarryMenus.MOD;
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register(mod, QuarryMenus::install));
        for (String name : QuarryMenus.NAMES) {
            NativeWindowPolish.install(mod, mod + ":gui_" + name, view -> layout(name, name.equals("filter_module")
                    ? (int) view.slots().stream().filter(slot -> !slot.player()).count() / 9 : 0));
        }
    }

    static DesktopNativeLayout layout(String name, int filterRows) {
        return switch (name) {
            case "mover" -> surface(7, 37, 162, 47);
            case "placer_plus" -> withReadout(7, 162, 70, 114, 16);
            case "remote_placer" -> surface(7, 16, 162, 54);
            case "solid_fuel_quarry" -> withReadout(7, 162, 45, 99, 16);
            case "quarry_module" -> withReadout(7, 162, 45, 112, 16);
            case "quarry" -> surface(7, 19, 162, 27);
            case "adv_pump" -> surface(7, 19, 162, 50);
            case "adv_quarry" -> surface(7, 15, 162, 90);
            case "chunk_marker" -> withReadout(31, 154, 69, 90, 15);
            case "flexible_marker" -> withReadout(7, 203, 119, 90, 15);
            case "debug_storage" -> surface(6, 17, 205, 76);
            case "y_setter" -> DesktopNativeLayout.builder().canvas(104, 53)
                    .keep("level", new DesktopWindowBounds(67, 15, 42, 53), 31, 0).build();
            case "filter_module" -> surface(7, 17, 162, filterRows * 18);
            default -> throw new IllegalArgumentException(name);
        };
    }

    private static DesktopNativeLayout surface(int x, int y, int width, int height) {
        return DesktopNativeLayout.automatic(new DesktopWindowBounds(x, y, width, height));
    }

    private static DesktopNativeLayout withReadout(int left, int width, int bottom, int readout, int firstRow) {
        return DesktopNativeLayout.builder()
                .keep("machine", new DesktopWindowBounds(left, 6, width, bottom - 6), 0, 0)
                .hide(new DesktopWindowBounds(left, 6, readout - left, firstRow - 6))
                .build();
    }
}
