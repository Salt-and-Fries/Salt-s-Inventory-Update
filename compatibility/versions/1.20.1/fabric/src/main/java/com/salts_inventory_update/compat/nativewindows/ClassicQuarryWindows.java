package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;

public final class ClassicQuarryWindows {
    private ClassicQuarryWindows() {}

    public static void initializeClient() {
        String mod = ClassicQuarryMenus.MOD;
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register(mod, ClassicQuarryMenus::install));
        boolean forge = DesktopEnvironment.isModLoaded("forge");
        for (String name : ClassicQuarryMenus.NAMES)
            NativeWindowPolish.install(mod, mod + ":gui_" + name, view -> layout(name, forge, name.equals("filter_module")
                    ? (int) view.slots().stream().filter(slot -> !slot.player()).count() / 9 : 0));
    }

    static DesktopNativeLayout layout(String name, boolean forge, int rows) {
        return switch (name) {
            case "placer_plus" -> readout(7, 162, 70, 114, 16);
            case "remote_placer" -> DesktopNativeLayout.builder()
                    .keep("placer", new DesktopWindowBounds(7, 6, 162, 75), 0, 0)
                    .hide(new DesktopWindowBounds(7, 6, 82, 10))
                    .hide(new DesktopWindowBounds(7, 71, 92, 10)).build();
            case "filler" -> DesktopNativeLayout.builder()
                    .keep("modes", new DesktopWindowBounds(91, 7, 78, 40), 42, 0)
                    .keep("materials", new DesktopWindowBounds(7, 71, 162, 54), 0, 46).build();
            case "adv_quarry" -> surface(7, 15, 162, forge ? 90 : 56);
            // Fabric uses 20px buttons. The Down row ends at y=126 and
            // its distance shares the next line with the inventory caption.
            case "flex_marker" -> forge ? readout(7, 203, 119, 90, 15)
                    : DesktopNativeLayout.builder()
                        .keep("machine", new DesktopWindowBounds(7, 6, 203, 120), 0, 0)
                        .hide(new DesktopWindowBounds(7, 6, 83, 9))
                        .keep("distance-down", new DesktopWindowBounds(84, 126, 48, 10), 77, 120)
                        .build();
            case "marker16" -> readout(37, 142, 69, 90, 15);
            case "y_setter" -> DesktopNativeLayout.builder().canvas(104, 53)
                    .keep("level", new DesktopWindowBounds(67, 15, 42, 53), 31, 0).build();
            case "quarry" -> surface(7, 19, 162, 12);
            case "mover" -> surface(7, 20, 162, 60);
            case "book_mover" -> surface(12, 30, 125, 26);
            case "solid_fuel_quarry" -> surface(7, 16, 162, 29);
            case "quarry_module" -> readout(7, 162, 45, 112, 16);
            case "workbench" -> DesktopNativeLayout.builder()
                    .keep("workbench", new DesktopWindowBounds(7, 17, 162, 120), 0, 0)
                    .hide(new DesktopWindowBounds(7, 127, 67, 10)).build();
            case "adv_pump" -> surface(8, 22, 160, 20);
            case "creative_generator" -> surface(7, 25, 132, 35);
            case "mini_quarry" -> surface(43, 26, 90, 44);
            case "filter_module" -> surface(7, 17, 162, rows * 18);
            default -> throw new IllegalArgumentException(name);
        };
    }

    private static DesktopNativeLayout surface(int x, int y, int width, int height) {
        return DesktopNativeLayout.automatic(new DesktopWindowBounds(x, y, width, height));
    }

    private static DesktopNativeLayout readout(int left, int width, int bottom, int readout, int firstRow) {
        return DesktopNativeLayout.builder()
                .keep("machine", new DesktopWindowBounds(left, 6, width, bottom - 6), 0, 0)
                .hide(new DesktopWindowBounds(left, 6, readout - left, firstRow - 6))
                .build();
    }
}
