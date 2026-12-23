package com.salts_inventory_update.compat.circuitry;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.nativewindows.CompactNativeTemplate;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;

public final class LogicWindows {
    private LogicWindows() {}

    public static void initializeClient() {
        NativeWindowPolish.installTemplate(LogicMenus.ID, LogicMenus.ARRAY, () -> new CompactNativeTemplate<>(
                view -> DesktopNativeLayout.builder()
                        .keep("machine", new DesktopWindowBounds(25, 17, 126, 72), 0, 0).build()));
        // The config preview lives to the left of the editor. Preserve both
        // the full preview and the controls through the bottom save row.
        NativeWindowPolish.installTemplate(LogicMenus.ID, LogicMenus.CONFIG, () -> new CompactNativeTemplate<>(
                view -> DesktopNativeLayout.builder()
                        .keep("preview", new DesktopWindowBounds(-62, 0, 62, 64), 0, 0)
                        .keep("machine", new DesktopWindowBounds(6, 6, 164, 184), 66, 0).build()));
        NativeWindowPolish.installTemplate(LogicMenus.ID, LogicMenus.BOARD, CircuitBoard::new);
    }
}
