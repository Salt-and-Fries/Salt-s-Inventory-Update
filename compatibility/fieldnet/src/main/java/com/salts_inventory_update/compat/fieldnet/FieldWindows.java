package com.salts_inventory_update.compat.fieldnet;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.nativewindows.CompactNativeTemplate;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;

public final class FieldWindows {
    private FieldWindows() {}

    public static void initializeClient() {
        // The biometric unit's fourth row reaches y=128. The player plate starts
        // at y=134 on all five screens. Keep the live mode switch at (6, 4).
        var plate = DesktopNativeLayout.builder()
                .keep("machine", new DesktopWindowBounds(4, 4, 168, 128), 0, 0)
                .hide(new DesktopWindowBounds(26, 4, 146, 12)).build();
        for (String id : FieldMenus.IDS) {
            NativeWindowPolish.installTemplate("mffs", id, () -> new CompactNativeTemplate<Void>(view -> plate) {
                @Override public boolean supportsGhostIngredients() { return true; }
            });
        }
    }
}
