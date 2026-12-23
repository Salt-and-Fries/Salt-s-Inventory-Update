package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;

/** BHC 1.20.1 saves from removed() on both logical sides. While hosted, the
 * constructor's stack remains the target even when the selected hand changes. */
public interface ClassicHeartSource extends DesktopNativeItemSource {
    void siu$hostHeartContainer();
    boolean siu$isHeartContainerHosted();
}
