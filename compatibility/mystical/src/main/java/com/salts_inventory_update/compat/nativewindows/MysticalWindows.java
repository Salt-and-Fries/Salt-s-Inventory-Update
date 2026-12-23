package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.CompatibilityRegistrations;

public final class MysticalWindows {
    private MysticalWindows() {}

    public static void initializeClient() {
        String mod = MysticalMenus.AGRICULTURE;
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register(mod, MysticalMenus::install));
        for (String name : MysticalMenus.MACHINES)
            NativeWindowPolish.install(mod, mod + ":" + name, view -> layout(name));
    }

    static DesktopNativeLayout layout(String name) {
        return switch (name) {
            case "enchanter" -> DesktopNativeLayout.automatic(new DesktopWindowBounds(16, 36, 144, 26));
            case "tinkering_table" -> DesktopNativeLayout.automatic(new DesktopWindowBounds(18, 17, 140, 81));
            case "infusion_altarnator", "awakening_altarnator" -> powered(196, 118);
            case "crafter" -> powered(176, 118);
            case "infuser" -> powered(217, 95);
            case "enchanternator" -> powered(206, 95);
            default -> powered(176, 95);
        };
    }

    // The upgrade well sits on the same line as the native title. Remove the
    // title only, retaining the complete well and the original energy gauge.
    private static DesktopNativeLayout powered(int width, int bottom) {
        int upgradeLeft = width == 217 ? 191 : width - 25;
        return DesktopNativeLayout.builder()
                .keep("machine", new DesktopWindowBounds(7, 8, width - 14, bottom - 8), 0, 0)
                .hide(new DesktopWindowBounds(7, 8, upgradeLeft - 7, 8))
                .build();
    }
}
